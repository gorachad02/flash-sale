package com.ecommerce.sale.flashSale.api;

import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;

public record FlashSaleSnap(
        long saleId,
        boolean isLive,
        ProductSku productSku,
        Money discountedPrice,
        Quantity quantity,
        Quantity orderLimit
) {

}
