package com.ecommerce.sale.common.vo;

public record ProductSku(long value) {

    public ProductSku {
        if (value < 0)
            throw new IllegalArgumentException("Product id must be positive");
    }

}
