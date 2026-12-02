package com.ecommerce.sale.orders.api;

import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.UserId;

public record OrderSnap(long orderId, UserId userId, Money finalPrice) {

}
