package com.ecommerce.sale.payment.events;

public record PaymentEvent(
        Long flashSaleId,
        Long orderId,
        PaymentStatus status
) {}
