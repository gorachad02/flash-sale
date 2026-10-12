package com.ecommerce.sale.orders.domain;

import com.ecommerce.sale.common.vo.DomainId;

public record OrderId(long value) implements DomainId {

    public OrderId {
        validate(value);
    }

    public static OrderId generate() {
        return new OrderId(DomainId.generateLong());
    }
}
