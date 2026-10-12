package com.ecommerce.sale.flashSale.domain.events;

import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import java.time.Instant;

public record FlashSaleCreatedEvent(
        long flashSaleId,
        ProductSku productSku,
        Quantity qty,
        Instant timestamp
) implements FlashSaleProductEvent {

    public static FlashSaleCreatedEvent create(long flashSaleId, ProductSku productSku, Quantity qty) {
        return new FlashSaleCreatedEvent(flashSaleId, productSku, qty, Instant.now());
    }
}
