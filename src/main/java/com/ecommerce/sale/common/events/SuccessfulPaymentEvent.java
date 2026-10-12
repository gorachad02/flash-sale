package com.ecommerce.sale.common.events;

public record SuccessfulPaymentEvent(
        Long orderId,
        PaymentStatus paymentStatus
) {

}
