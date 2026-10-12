package com.ecommerce.sale.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record CartRequest(
        @NotNull @Positive
        Long flashSaleId,

        @NotNull @Positive
        Long productSku,

        @NotNull UUID userId,

        @NotNull @Positive
        Integer quantity
) {

}
