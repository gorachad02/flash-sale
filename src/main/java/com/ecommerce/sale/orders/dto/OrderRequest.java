package com.ecommerce.sale.orders.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record OrderRequest(

        @NotNull @Positive
        Long flashSaleId,

        @NotNull @Positive
        Long productSku,

        @NotNull
        UUID userId,

        @NotNull @Positive
        Integer quantity
) {

}
