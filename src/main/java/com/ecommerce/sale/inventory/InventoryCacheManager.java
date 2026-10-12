package com.ecommerce.sale.inventory;

import com.ecommerce.sale.inventory.domain.Inventory;
import com.ecommerce.sale.inventory.domain.InventoryId;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
class InventoryCacheManager {

    private final JDBCInventoryRepository inventoryRepo;

    InventoryCacheManager(JDBCInventoryRepository inventoryRepo) {
        this.inventoryRepo = inventoryRepo;
    }

    @Cacheable(value = "inventoryCache", key = "#id.value()")
    public Optional<Inventory> getInventory(InventoryId id){
        return inventoryRepo.findById(id);
    }

    @Cacheable(value = "inventoryCache", key = "#flashSaleId")
    public Optional<Inventory> findByFlashSaleId(Long flashSaleId){
        return inventoryRepo.findByFlashSaleId(flashSaleId);
    }

}
