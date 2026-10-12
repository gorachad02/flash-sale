package com.ecommerce.sale.flashSale.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlashSaleRequest(

        @NotNull @Positive Long productSku,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotNull BigDecimal amount,

        @NotNull @Positive
        Integer quantity,

        @NotNull @Min(1) @Max(50)
        Integer orderLimit
) {

}
