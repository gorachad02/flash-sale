package com.ecommerce.sale.inventory.domain;

import com.ecommerce.sale.common.vo.ProductSku;
import java.time.Instant;

public record StockOutEvent(
        ProductSku productSku,
        String status,
        Instant timestamp
) {

    public static StockOutEvent create(ProductSku productSku) {
        return new StockOutEvent(productSku, "STOCK_OUT", Instant.now());
    }
}
