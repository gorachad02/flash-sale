package com.ecommerce.sale.orders;

import com.ecommerce.sale.orders.domain.Order;
import com.ecommerce.sale.orders.domain.OrderId;
import com.ecommerce.sale.orders.domain.OrderStatus;
import com.ecommerce.sale.common.vo.UserId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.ListCrudRepository;

interface OrderRepository extends ListCrudRepository<Order, OrderId> {

    Optional<Order> findByIdAndUserId(OrderId orderId, UserId userId);
    List<Order> findByUserId(UserId userId);
    List<Order> findByFlashSaleId(long flashSaleId);
    List<Order> findByStatus(OrderStatus status);
}
