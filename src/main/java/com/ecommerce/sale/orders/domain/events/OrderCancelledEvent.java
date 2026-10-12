package com.ecommerce.sale.orders.domain.events;

import java.time.Instant;

public record OrderCancelledEvent(
        long orderId,
        String body,
        Instant timestamp
) {

    public static OrderCancelledEvent create(long orderId) {
        return new OrderCancelledEvent(orderId, "Order cancelled", Instant.now());
    }

}
