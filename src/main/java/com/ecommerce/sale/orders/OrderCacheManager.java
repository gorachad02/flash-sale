package com.ecommerce.sale.orders;

import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.orders.OrderService.OrderStateChanged;
import com.ecommerce.sale.orders.domain.Order;
import com.ecommerce.sale.orders.domain.OrderId;
import com.ecommerce.sale.orders.dto.OrderResponse;
import java.util.Optional;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class OrderCacheManager {

    private final OrderRepository orderRepository;
    private final CacheManager cacheManager;

    OrderCacheManager(OrderRepository orderRepository, CacheManager cacheManager) {
        this.orderRepository = orderRepository;
        this.cacheManager = cacheManager;
    }

    @Cacheable(value = "orderResponse", key = "#orderId.value() + ':' + #userId.value()", unless="#result == null")
    public Optional<OrderResponse> findByOrderIdAndUserId(OrderId orderId, UserId userId) {
        return orderRepository.findByIdAndUserId(orderId, userId).map(OrderCacheManager::toOrderResponse);
    }

    @ApplicationModuleListener
    public void clearCache(OrderStateChanged event){
        Cache orderCache = cacheManager.getCache("orderResponse");
        if (orderCache != null) orderCache.evict(event.orderId());
    }

    static OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(order.getId().value(),
                                 order.getFlashSaleId(),
                                 order.getUserId().value(),
                                 order.getQuantity().value(),
                                 order.getCreatedAt(),
                                 order.getFinalPrice().value());
    }
    
}
