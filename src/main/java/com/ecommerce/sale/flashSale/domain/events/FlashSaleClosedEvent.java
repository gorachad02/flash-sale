package com.ecommerce.sale.flashSale.domain.events;

import java.time.Instant;

public record FlashSaleClosedEvent(
        long flashSaleId,
        Instant timestamp,
        String body

) implements FlashSaleProductEvent {

    public static FlashSaleClosedEvent create(long flashSaleId) {
        return new FlashSaleClosedEvent(flashSaleId, Instant.now(), "Sale Closed");
    }
}
