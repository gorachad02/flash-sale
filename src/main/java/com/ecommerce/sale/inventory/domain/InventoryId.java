package com.ecommerce.sale.inventory.domain;

import com.ecommerce.sale.common.vo.DomainId;

public record InventoryId(long value) implements DomainId {

    public InventoryId {
        validate(value);
    }

    public static InventoryId generate() {
        return new InventoryId(DomainId.generateLong());
    }
}
