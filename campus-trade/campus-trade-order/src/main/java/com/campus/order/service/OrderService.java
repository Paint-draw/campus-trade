package com.campus.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.order.dto.CreateOrderDTO;
import com.campus.order.entity.Order;
import com.campus.order.vo.OrderVO;

public interface OrderService extends IService<Order> {

    String createOrderFromReservation(Long buyerId, CreateOrderDTO dto, Long remaining);

    void payOrder(Long buyerId, Long orderId);

    void cancelOrder(Long userId, Long orderId);

    void confirmOrder(Long sellerId, Long orderId);

    void completeOrder(Long buyerId, Long orderId);

    PageResult<OrderVO> getBuyerOrders(Long buyerId, Integer status, Integer page, Integer size);

    PageResult<OrderVO> getSellerOrders(Long sellerId, Integer status, Integer page, Integer size);

    OrderVO getOrderDetail(Long userId, Long orderId);
}
