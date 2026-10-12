package com.ecommerce.sale.flashSale.domain;

import com.ecommerce.sale.common.vo.DomainId;

public record FlashSaleId(long value) implements DomainId {

    public FlashSaleId {
        validate(value);
    }

    public static FlashSaleId generate() {
        return new FlashSaleId(DomainId.generateLong());
    }
}
