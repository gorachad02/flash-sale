package com.ecommerce.sale.inventory.api;

import com.ecommerce.sale.common.vo.Quantity;

public record InventorySnap(
        Long inventoryId,
        Long flashSaleId,
        Quantity total,
        Quantity sold
) {
    public InventorySnap withNewSoldQty(Quantity sold){
        return new InventorySnap(this.inventoryId, this.flashSaleId, this.total, sold);
    }
}
