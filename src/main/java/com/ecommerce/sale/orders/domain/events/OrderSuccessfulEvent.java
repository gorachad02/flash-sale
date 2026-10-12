package com.ecommerce.sale.orders.domain.events;

import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import java.time.Instant;

public record OrderSuccessfulEvent(
        Long bookingId,
        UserId userId,
        Long flashSaleId,
        Instant timeStamp,
        Quantity quantity,
        Money finalAmount,
        String body
) {

}
