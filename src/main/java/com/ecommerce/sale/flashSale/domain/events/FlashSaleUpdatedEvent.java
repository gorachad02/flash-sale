package com.ecommerce.sale.flashSale.domain.events;

import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.flashSale.domain.FlashSale;
import java.time.Instant;

public record FlashSaleUpdatedEvent(
        Long flashSaleId,
        Quantity newStock,
        Instant timestamp
) {

    public static FlashSaleUpdatedEvent create(FlashSale flashSale){
        return new FlashSaleUpdatedEvent(flashSale.getId().value(), flashSale.getTotalQuantity(), Instant.now());
    }
}
