package com.ecommerce.sale.orders.api;

import com.ecommerce.sale.common.vo.UserId;

public interface OrderApi {

    OrderSnap getOrderSnap(Long orderId, UserId userId);

}
