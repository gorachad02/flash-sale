package com.ecommerce.sale.payment;

import com.ecommerce.sale.payment.events.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

record PaymentResponse(
        UUID paymentId,
        UUID userId,
        Long orderId,
        Long saleId,
        BigDecimal amount,
        PaymentStatus status,
        Instant timestamp
) { }
