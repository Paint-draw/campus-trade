package com.campus.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.common.constant.CommonConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.order.dto.CreateOrderDTO;
import com.campus.order.entity.Order;
import com.campus.order.feign.GoodsFeignClient;
import com.campus.order.mapper.OrderMapper;
import com.campus.order.mq.OrderMessageProducer;
import com.campus.order.service.OrderService;
import com.campus.order.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final GoodsFeignClient goodsFeignClient;
    private final OrderMessageProducer messageProducer;

    private static final String[] STATUS_DESC = {
            "待确认", "待付款", "待收货", "已完成", "已取消"
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long buyerId, CreateOrderDTO dto) {
        // 通过Feign获取商品信息
        Result<Map<String, Object>> goodsResult = goodsFeignClient.getGoodsDetail(dto.getGoodsId());
        if (!goodsResult.isSuccess() || goodsResult.getData() == null) {
            throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        }
        Map<String, Object> goods = goodsResult.getData();
        Integer status = (Integer) goods.get("status");
        if (status == null || status != 1) {
            throw new BusinessException(ResultCode.GOODS_SOLD_OUT);
        }
        Long sellerId = Long.valueOf(goods.get("userId").toString());
        if (buyerId.equals(sellerId)) {
            throw new BusinessException("不能购买自己发布的商品");
        }

        Order order = new Order();
        order.setOrderNo(UUID.fastUUID().toString(true));
        order.setBuyerId(buyerId);
        order.setSellerId(sellerId);
        order.setGoodsId(dto.getGoodsId());
        order.setGoodsTitle((String) goods.get("title"));
        List<?> imgList = (List<?>) goods.get("imageList");
        if (imgList != null && !imgList.isEmpty()) {
            order.setGoodsImage(imgList.get(0).toString());
        }
        order.setAmount(new BigDecimal(goods.get("price").toString()));
        order.setStatus(0);
        order.setRemark(dto.getRemark());
        save(order);

        // 发送订单创建消息
        messageProducer.sendOrderCreate(order);
        log.info("订单创建成功: {}", order.getOrderNo());
        return order.getOrderNo();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long buyerId, Long orderId) {
        Order order = getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(buyerId)) throw new BusinessException(ResultCode.FORBIDDEN);
        if (order.getStatus() != 1) throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);

        order.setStatus(2);
        order.setPayTime(LocalDateTime.now());
        updateById(order);

        // 通知商品服务标记为已售出
        goodsFeignClient.markSold(order.getGoodsId());
        // 发送支付消息
        messageProducer.sendOrderPay(order);
        log.info("买家付款成功: {}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (order.getStatus() != 0) throw new BusinessException(ResultCode.ORDER_CANNOT_CANCEL);

        order.setStatus(3);
        updateById(order);
        messageProducer.sendOrderCancel(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long sellerId, Long orderId) {
        Order order = getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!order.getSellerId().equals(sellerId)) throw new BusinessException(ResultCode.FORBIDDEN);
        if (order.getStatus() != 0) throw new BusinessException(ResultCode.ORDER_CANNOT_CONFIRM);

        order.setStatus(1);
        order.setConfirmTime(LocalDateTime.now());
        updateById(order);
        log.info("卖家确认交易，订单进入待付款: {}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long buyerId, Long orderId) {
        Order order = getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(buyerId)) throw new BusinessException(ResultCode.FORBIDDEN);
        if (order.getStatus() != 2) throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);

        order.setStatus(3);
        updateById(order);
        log.info("买家确认收货，订单完成: {}", order.getOrderNo());
    }

    @Override
    public PageResult<OrderVO> getBuyerOrders(Long buyerId, Integer status, Integer page, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getBuyerId, buyerId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> p = page(new Page<>(page, size), wrapper);
        List<OrderVO> records = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public PageResult<OrderVO> getSellerOrders(Long sellerId, Integer status, Integer page, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getSellerId, sellerId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> p = page(new Page<>(page, size), wrapper);
        List<OrderVO> records = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return toVO(order);
    }

    private OrderVO toVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtil.copyProperties(order, vo);
        if (order.getStatus() != null && order.getStatus() < STATUS_DESC.length) {
            vo.setStatusDesc(STATUS_DESC[order.getStatus()]);
        }
        return vo;
    }
}
