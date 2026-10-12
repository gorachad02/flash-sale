package com.ecommerce.sale.flashSale.dto;

import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlashSaleResponse(
        long flashSaleId,
        long productSku,
        FlashSaleStatus status,
        boolean published,
        BigDecimal price,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        int quantity,
        int orderLimit
) {

}
