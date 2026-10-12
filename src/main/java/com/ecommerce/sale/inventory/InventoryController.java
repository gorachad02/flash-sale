package com.ecommerce.sale.inventory;

import com.ecommerce.sale.inventory.api.InventoryApi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/flashsale")
class InventoryController {

    private final InventoryApi inventoryApi;

    public InventoryController(InventoryApi inventoryApi) {
        this.inventoryApi = inventoryApi;
    }

    @GetMapping("{flashSaleId}")
    public InventoryResponse get(@PathVariable long flashSaleId){
        var snap = inventoryApi.getInventorySnap(flashSaleId);
        return new InventoryResponse(snap.inventoryId(), snap.flashSaleId(), snap.total().value(), snap.sold().value());
    }

    record InventoryResponse(long inventoryId, long flashSaleId, long total, long sold){}

}
