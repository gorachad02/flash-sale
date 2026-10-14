package com.ecommerce.sale.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

record PaymentRequest(
        @NotNull Long orderId,
        @NotNull Long flashSaleId,

        @NotNull @PositiveOrZero(message = "Price cannot be negative")
        BigDecimal amount
) {

}
