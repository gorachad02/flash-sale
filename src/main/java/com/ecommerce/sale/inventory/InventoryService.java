package com.ecommerce.sale.inventory;

import static com.ecommerce.sale.inventory.domain.InventoryNotFoundException.inventoryNotFound;

import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleClosedEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleCreatedEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleLiveEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleUpdatedEvent;
import com.ecommerce.sale.inventory.api.InventorySnap;
import com.ecommerce.sale.inventory.api.InventoryApi;
import com.ecommerce.sale.inventory.domain.Inventory;
import com.ecommerce.sale.inventory.domain.InventoryStatus;
import com.ecommerce.sale.orders.domain.events.OrderSuccessfulEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
class InventoryService implements InventoryApi {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final JDBCInventoryRepository inventoryRepo;
    private final InventoryCounter inventoryCounter;
    private final InventoryCacheManager inventoryCacheManager;
    private final SaleApi saleApi;

    InventoryService(JDBCInventoryRepository inventoryRepo, SaleApi saleApi,
            InventoryCounter inventoryCounter, InventoryCacheManager inventoryCacheManager) {
        this.inventoryRepo = inventoryRepo;
        this.inventoryCounter = inventoryCounter;
        this.inventoryCacheManager = inventoryCacheManager;
        this.saleApi = saleApi;
    }

    @ApplicationModuleListener
    public void initializeStock(FlashSaleCreatedEvent event) {
        inventoryRepo.save(Inventory.create(event.flashSaleId(), event.productSku(), event.qty()));
        log.info("Inventory created for flash sale of id: {}", event.flashSaleId());
    }

    @ApplicationModuleListener
    public void updateInventory(FlashSaleUpdatedEvent event){
        var savedInventory = inventoryCacheManager.findByFlashSaleId(event.flashSaleId())
                                                  .orElseThrow(() -> inventoryNotFound("flash sale id", event.flashSaleId()));;
        savedInventory.updateStock(event.newStock());
        inventoryRepo.save(savedInventory);
        log.info("Inventory stock updated for flash sale {}", event.flashSaleId());
    }

    @ApplicationModuleListener
    public void warmupInventory(FlashSaleLiveEvent event) {
        var savedInventory = inventoryRepo.findByFlashSaleId(event.flashSaleId())
                                          .orElseThrow(() -> inventoryNotFound("flash sale id", event.flashSaleId()));

        inventoryCounter.initialize(savedInventory.getId(), savedInventory.getTotal());
    }

    @ApplicationModuleListener
    public void confirmOrderBooking(OrderSuccessfulEvent orderEvent) {
        var inventory = inventoryCacheManager.findByFlashSaleId(orderEvent.flashSaleId())
                                             .orElseThrow(() -> inventoryNotFound("order id", orderEvent.bookingId() ));
        inventoryCounter.confirmedPurchase(inventory.getId(), orderEvent.quantity());
    }

    @ApplicationModuleListener
    public void closeInventory(FlashSaleClosedEvent event) {
        var savedInventory = inventoryRepo.findByFlashSaleId(event.flashSaleId())
                                          .orElseThrow(() -> inventoryNotFound("flash sale id", event.flashSaleId()));

        savedInventory.confirmSold(inventoryCounter.getSoldCount(savedInventory.getId()));
        inventoryRepo.save(savedInventory);
        inventoryCounter.closeCounter(savedInventory.getId());
    }


    @Scheduled(fixedRate = 20_000L)
    synchronized void scheduleUpdateInventoryDb() {
        var activeFlashSales = saleApi.getActiveFlashSales();

        if (activeFlashSales.isEmpty()) {
            log.info("No active flash sales found for data sync");
            return;
        }

        activeFlashSales.forEach(activeFlashSale -> {
            var savedInventory = inventoryRepo.findByFlashSaleId(activeFlashSale.saleId());
            if (savedInventory.isPresent()) {
                var savedData = savedInventory.get();
                savedData.confirmSold(inventoryCounter.getSoldCount(savedData.getId()));
                inventoryRepo.save(savedData);
            } else
                log.warn("Inventory not found for flash sale id: {}", activeFlashSale.saleId());
        });
    }

    @Override
    public boolean isProductOutOfStock(Long flashSaleId) {
        var inventory = inventoryRepo.findByFlashSaleId(flashSaleId)
                                     .orElseThrow(() -> inventoryNotFound("flash sale Id", flashSaleId));
        return inventory.getStockStatus() == InventoryStatus.STOCK_OUT;
    }
    
    @Override
    public InventorySnap getInventorySnap(Long flashSaleId) {

        var inventory = inventoryCacheManager.findByFlashSaleId(flashSaleId)
                                             .orElseThrow(() -> inventoryNotFound("flash sale id", flashSaleId));
        return new InventorySnap(inventory.getId().value(),
                                 flashSaleId,
                                 inventory.getTotal(),
                                 inventoryCounter.getSoldCount(inventory.getId())
                                 );
    }

    @Override
    public Long getInventoryId(Long flashSaleId) {
        return inventoryRepo.findByFlashSaleId(flashSaleId).map(item -> item.getId().value())
                            .orElseThrow(() -> inventoryNotFound("flash sale id",flashSaleId ));
    }

}
