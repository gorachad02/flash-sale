package com.ecommerce.sale.payment;

import jakarta.validation.constraints.NotNull;

record PaymentRequest(
        @NotNull Long orderId,
        @NotNull Long flashSaleId
) {

}
