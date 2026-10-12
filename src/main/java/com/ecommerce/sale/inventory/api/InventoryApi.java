package com.ecommerce.sale.inventory.api;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface InventoryApi {

    boolean isProductOutOfStock(Long flashSaleRef);
    InventorySnap getInventorySnap(Long flashSaleId);
    Long getInventoryId(Long flashSaleRef);
}
