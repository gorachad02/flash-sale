package com.ecommerce.sale.cart.api;

import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import java.time.Instant;

public record CartSnap(
        ProductSku productSku,
        UserId userId,
        Quantity qty,
        Instant timestamp
) {

}
