package com.ecommerce.sale.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

record PaymentApiRequest(
    String idempotencyKey,
    UUID userId,
    Long orderId,
    Long saleId,
    BigDecimal amount,
    Instant timestamp
) {

}
