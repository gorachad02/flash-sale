package com.ecommerce.sale.orders.domain.events;

import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import java.time.Instant;

public record OrderPlacedEvent(
        Long bookingId,
        UserId userId,
        Long flashSaleId,
        Quantity qty,
        Instant timestamp
) {

}
