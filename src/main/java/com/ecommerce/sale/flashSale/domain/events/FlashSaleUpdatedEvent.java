package com.ecommerce.sale.flashSale.domain.events;

import com.ecommerce.sale.common.vo.Quantity;
import java.time.Instant;

public record FlashSaleUpdatedEvent(
        Long flashSaleId,
        Quantity newStock,
        Instant timestamp
) {

}
