package com.ecommerce.sale.inventory.domain;

import com.ecommerce.sale.common.exceptions.ResourceNotFoundException;

public class InventoryNotFoundException extends ResourceNotFoundException {

    public InventoryNotFoundException(String message) {
        super(message);
    }

    public static InventoryNotFoundException inventoryNotFound(long value){
        return new InventoryNotFoundException("Inventory not found for flash sale product "+ value);
    }

    public static InventoryNotFoundException inventoryNotFound(String field ,long value){
        return new InventoryNotFoundException("Inventory not found for "+ field + value);
    }
}
