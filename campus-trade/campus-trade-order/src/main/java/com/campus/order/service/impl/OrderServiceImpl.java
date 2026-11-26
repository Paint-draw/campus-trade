package com.campus.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
import com.campus.order.service.OutboxService;
import com.campus.order.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final GoodsFeignClient goodsFeignClient;
    private final OrderMessageProducer messageProducer;
    private final com.campus.order.service.SeckillService seckillService;
    private final com.campus.order.feign.UserFeignClient userFeignClient;
    private final OutboxService outboxService;

    private static final String[] STATUS_DESC = {
            "待确认", "待付款", "待收货", "已完成", "已取消"
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrderFromReservation(Long buyerId, CreateOrderDTO dto, Long remaining) {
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

        long existCount = count(new LambdaQueryWrapper<Order>()
                .eq(Order::getBuyerId, buyerId)
                .eq(Order::getGoodsId, dto.getGoodsId())
                .in(Order::getStatus, 0, 1));
        if (existCount > 0) {
            throw new BusinessException("您已对该商品下单，请先处理已有订单");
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

        Map<String, Object> stockPayload = new HashMap<>();
        stockPayload.put("goodsId", dto.getGoodsId());
        stockPayload.put("orderId", order.getId());
        stockPayload.put("orderNo", order.getOrderNo());
        stockPayload.put("userId", buyerId);
        stockPayload.put("quantity", 1);
        stockPayload.put("remaining", remaining);
        stockPayload.put("type", "deduct");
        outboxService.savePending(order.getOrderNo(), "STOCK_SYNC", stockPayload);

        Map<String, Object> notifyPayload = new HashMap<>();
        notifyPayload.put("buyerId", buyerId);
        notifyPayload.put("sellerId", sellerId);
        notifyPayload.put("goodsTitle", order.getGoodsTitle());
        notifyPayload.put("orderNo", order.getOrderNo());
        outboxService.savePending(order.getOrderNo(), "ORDER_NOTIFY", notifyPayload);

        log.info("订单创建成功，Outbox 待投递: orderNo={}", order.getOrderNo());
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

        // 注意：不在这里标记商品为已售出，因为商品可能有多个库存
        // 商品状态由库存服务管理，当库存为0时会自动下架
        
        // 使用事务同步机制，确保事务提交后才发送MQ消息
        final Order finalOrder = order;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                messageProducer.sendOrderPay(finalOrder);
            }
        });
        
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

        order.setStatus(4);
        updateById(order);

        // 释放秒杀预扣（解锁用户+归还库存）
        try { seckillService.releaseSeckill(userId, order.getGoodsId()); } catch (Exception e) { log.error("释放秒杀锁失败", e); }
        // 同步库存到MySQL
        try { goodsFeignClient.syncStock(order.getGoodsId()); } catch (Exception e) { log.error("同步库存失败", e); }
        log.info("订单已取消，库存已回滚: {}", order.getOrderNo());

        // 使用事务同步机制，确保事务提交后才发送MQ消息
        final Order finalOrder = order;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                messageProducer.sendOrderCancel(finalOrder);
            }
        });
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
        // 标记商品已售出 + Redis售出数+1
        try { goodsFeignClient.markSold(order.getGoodsId()); } catch (Exception e) { log.error("标记售出失败", e); }
        // 订单完成，只删除用户锁（不归还库存！归还只在取消订单时做）
        try { seckillService.deleteUserLock(buyerId, order.getGoodsId()); } catch (Exception e) { log.error("释放锁失败", e); }
        log.info("买家确认收货，订单完成: {}", order.getOrderNo());
    }

    @Override
    public PageResult<OrderVO> getBuyerOrders(Long buyerId, Integer status, Integer page, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getBuyerId, buyerId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> p = page(new Page<>(page, size), wrapper);
        Map<Long, String> buyerNameMap = loadBuyerNameMap(p.getRecords());
        List<OrderVO> records = p.getRecords().stream()
                .map(o -> toVO(o, buyerNameMap))
                .collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    @Override
    public PageResult<OrderVO> getSellerOrders(Long sellerId, Integer status, Integer page, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getSellerId, sellerId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        Page<Order> p = page(new Page<>(page, size), wrapper);
        Map<Long, String> buyerNameMap = loadBuyerNameMap(p.getRecords());
        List<OrderVO> records = p.getRecords().stream()
                .map(o -> toVO(o, buyerNameMap))
                .collect(Collectors.toList());
        return PageResult.of(p.getCurrent(), p.getSize(), p.getTotal(), records);
    }

    /** 批量加载买家昵称，避免 N+1 */
    private Map<Long, String> loadBuyerNameMap(List<Order> orders) {
        try {
            List<Long> userIds = orders.stream()
                    .map(Order::getBuyerId)
                    .distinct()
                    .collect(Collectors.toList());
            if (userIds.isEmpty()) return Collections.emptyMap();
            var result = userFeignClient.batchGetUserInfo(userIds);
            if (result != null && result.getData() != null) {
                Map<Long, String> nameMap = new HashMap<>();
                result.getData().forEach((uid, info) -> {
                    if (info != null && info.get("nickname") != null) {
                        nameMap.put(uid, info.get("nickname").toString());
                    }
                });
                return nameMap;
            }
        } catch (Exception e) {
            log.warn("批量获取买家昵称失败，将降级为空: {}", e.getMessage());
        }
        return Collections.emptyMap();
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null) throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return toVO(order, null);
    }

    private OrderVO toVO(Order order, Map<Long, String> buyerNameMap) {
        OrderVO vo = new OrderVO();
        BeanUtil.copyProperties(order, vo);
        if (order.getStatus() != null && order.getStatus() < STATUS_DESC.length) {
            vo.setStatusDesc(STATUS_DESC[order.getStatus()]);
        }
        // 优先从批量缓存获取，缺失时单个查询降级
        if (buyerNameMap != null && buyerNameMap.containsKey(order.getBuyerId())) {
            vo.setBuyerName(buyerNameMap.get(order.getBuyerId()));
        } else {
            try {
                var res = userFeignClient.getUserInfo(order.getBuyerId());
                if (res != null && res.getData() != null) {
                    vo.setBuyerName((String) res.getData().get("nickname"));
                }
            } catch (Exception e) {
                log.warn("获取买家昵称失败: buyerId={}", order.getBuyerId());
            }
        }
        return vo;
    }
}
