package com.ecommerce.sale.inventory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.common.vo.DomainId;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleCreatedEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleLiveEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleUpdatedEvent;
import com.ecommerce.sale.inventory.domain.Inventory;
import com.ecommerce.sale.inventory.domain.InventoryId;
import com.ecommerce.sale.inventory.domain.InventoryStatus;
import com.ecommerce.sale.orders.domain.events.OrderSuccessfulEvent;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.bean.override.mockito.MockitoBean;


@Import(TestContainerConfiguration.class)
@ApplicationModuleTest(extraIncludes = {"common", "config"})
class InventoryTest {

    @Autowired
    private InventoryCounter inventoryCounter;

    @Autowired
    private JDBCInventoryRepository inventoryRepository;

    @MockitoBean
    private SaleApi saleApi;


    @Test
    void checkInventoryInitialization(Scenario scenario) {

        long flashSaleId = DomainId.generateLong();
        var productSku = new ProductSku(56535613163L);
        var quantity = new Quantity(1500);

        scenario.publish(FlashSaleCreatedEvent.create(flashSaleId, productSku, quantity))
                .andCleanup(() -> inventoryRepository.deleteAll())
                .forStateChange(() -> inventoryRepository.findByFlashSaleId(flashSaleId))
                .andVerify(inventory -> assertThat(inventory).isPresent().get()
                                                             .satisfies(item -> {
                                                                 assertThat(item.getFlashSaleId()).isEqualTo(flashSaleId);
                                                                 assertThat(item.getProductSku()).isEqualTo(productSku);
                                                                 assertThat(item.getTotal()).isEqualTo(quantity);
                                                                 assertThat(item.getSold()).isEqualTo(Quantity.zero());
                                                             }));
    }

    @Test
    void checkInventoryStockUpdate(Scenario scenario) throws InterruptedException {

        long flashSaleId = DomainId.generateLong();
        var newQuantity = new Quantity(2500);

        var inventory = new Inventory(new InventoryId(6549464894149893L),
                                      flashSaleId,
                                      new ProductSku(654946485414123L),
                                      new Quantity(1500),
                                      Instant.now(),
                                      new Quantity(0),
                                      InventoryStatus.IN_STOCK,
                                      Instant.now(),
                                      null);

        inventoryRepository.save(inventory);

        TimeUnit.SECONDS.sleep(3);

        scenario.publish(new FlashSaleUpdatedEvent(flashSaleId, newQuantity, Instant.now()))
                .andCleanup(() -> inventoryRepository.deleteById(inventory.getId()))
                .forStateChange(() -> inventoryRepository.findByFlashSaleId(flashSaleId),
                                state -> state.isPresent() && state.get().getTotal().compare(inventory.getTotal()) == 1)
                .andVerify(newInventory -> assertThat(newInventory).isPresent().get()
                                                                   .satisfies(item -> {
                                                                       assertThat(item.getFlashSaleId()).isEqualTo(flashSaleId);
                                                                       assertThat(item.getTotal()).isEqualTo(newQuantity);
                                                                       assertThat(item.getSold()).isEqualTo(Quantity.zero());
                                                                   }));

    }

    @Test
    void inventoryWarmupTest(Scenario scenario) {

        long flashSaleId = DomainId.generateLong();
        InventoryId inventoryId = InventoryId.generate();
        var inventory = new Inventory(inventoryId,
                                      flashSaleId,
                                      new ProductSku(654946485414123L),
                                      new Quantity(1500),
                                      Instant.now(),
                                      Quantity.zero(),
                                      InventoryStatus.IN_STOCK,
                                      Instant.now(),
                                      null);

        inventoryRepository.save(inventory);

        scenario.publish(new FlashSaleLiveEvent(flashSaleId,
                                                Instant.now(),
                                                LocalTime.of(10, 30, 34),
                                                LocalTime.of(14, 0, 0), ""))
                .andCleanup(() -> {
                    inventoryCounter.closeCounter(inventory.getId());
                    inventoryRepository.deleteById(inventoryId);
                })
                .forStateChange(() -> new InventoryCounterSnap(
                        inventoryCounter.getTotalCount(inventoryId),
                        inventoryCounter.getSoldCount(inventoryId)
                ))
                .andVerify(snap -> {
                    assertThat(snap.totalCount()).isEqualTo(inventory.getTotal());
                    assertThat(snap.sold()).isEqualTo(inventory.getSold());
                });
    }

    @Test
    void afterConfirmedOrderEvent(Scenario scenario) {

        long flashSaleId = DomainId.generateLong();
        InventoryId inventoryId = InventoryId.generate();
        var inventory = new Inventory(inventoryId,
                                      flashSaleId,
                                      new ProductSku(654946485414123L),
                                      new Quantity(1500),
                                      Instant.now(),
                                      Quantity.zero(),
                                      InventoryStatus.IN_STOCK,
                                      Instant.now(),
                                      null);

        inventoryRepository.save(inventory);
        inventoryCounter.initialize(inventoryId, new Quantity(1500));

        var orderQty = new Quantity(2);
        scenario.publish(new OrderSuccessfulEvent(52989770654876L,
                                                  new UserId(UUID.randomUUID()),
                                                  flashSaleId,
                                                  Instant.now(),
                                                  orderQty,
                                                  new Money(BigDecimal.valueOf(800)),
                                                  "Order successful"))
                .andCleanup(() -> {
                    inventoryCounter.closeCounter(inventory.getId());
                    inventoryRepository.deleteById(inventoryId);
                })
                .forStateChange(() -> inventoryCounter.getSoldCount(inventoryId),
                                counterSold -> counterSold.compare(orderQty) == 0 )
                .andVerify(sold -> assertThat(sold).isEqualTo(orderQty));

    }

    @Test
    void testCounter() {
        InventoryId inventoryId = InventoryId.generate();

        var sold = new Quantity(20);

        inventoryCounter.initialize(inventoryId, new Quantity(2000));
        inventoryCounter.confirmedPurchase(inventoryId, sold);
        assertThat(inventoryCounter.getSoldCount(inventoryId)).isEqualTo(sold);
        inventoryCounter.closeCounter(inventoryId);
    }

    private record InventoryCounterSnap(Quantity totalCount, Quantity sold) {
    }
}