package com.ecommerce.sale.flashSale.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlashSaleUpdateRequest(

        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal pricePerUnit,

        @Min(5)
        Integer quantity,

        @Min(1) @Max(50)
        Integer orderLimit
) {

}
