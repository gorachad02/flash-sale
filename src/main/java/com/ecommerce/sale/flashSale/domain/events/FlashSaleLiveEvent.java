package com.ecommerce.sale.flashSale.domain.events;

import com.ecommerce.sale.flashSale.domain.FlashSale;
import java.time.Instant;
import java.time.LocalTime;

public record FlashSaleLiveEvent(
        long flashSaleId,
        Instant timestamp,
        LocalTime startTime,
        LocalTime endTime,
        String body
) implements FlashSaleProductEvent {

    public static FlashSaleLiveEvent create(FlashSale flashSale) {
        return new FlashSaleLiveEvent(flashSale.getId().value(),
                                      Instant.now(),
                                      flashSale.getTimeWindow().startTime(),
                                      flashSale.getTimeWindow().endTime(),
                                      "Product is now live");
    }
}
