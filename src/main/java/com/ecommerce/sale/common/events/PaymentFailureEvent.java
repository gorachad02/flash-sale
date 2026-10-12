package com.ecommerce.sale.common.events;

public record PaymentFailureEvent(
        Long orderId,
        PaymentStatus paymentStatus
) {

}
