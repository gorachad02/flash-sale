package com.ecommerce.sale.orders.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(

        @NotNull @Positive
        Long flashSaleId,

        @NotNull @Positive
        Long productSku,

        @NotNull @Positive
        Integer quantity
) {

}
