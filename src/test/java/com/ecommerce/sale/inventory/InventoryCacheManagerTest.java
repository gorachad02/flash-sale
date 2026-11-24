package com.ecommerce.sale.inventory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.inventory.domain.Inventory;
import com.ecommerce.sale.inventory.domain.InventoryId;
import com.ecommerce.sale.inventory.domain.InventoryStatus;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@TestInstance(Lifecycle.PER_CLASS)
@Import(TestContainerConfiguration.class)
@SpringBootTest
class InventoryCacheManagerTest {

    @MockitoBean
    private JDBCInventoryRepository repository;

    @Autowired
    private InventoryCacheManager inventoryCache;

    @Autowired
    private CacheManager cacheManager;

    @BeforeAll
    void beforeAll() {
        var inventory = new Inventory(new InventoryId(6549464894149893L),
                                      65494648941556093L,
                                      new ProductSku(654946485414123L),
                                      new Quantity(2000),
                                      Instant.now(),
                                      new Quantity(0),
                                      InventoryStatus.IN_STOCK,
                                      Instant.now(),
                                      null);

        when(repository.findById(new InventoryId(6549464894149893L))).thenReturn(Optional.of(inventory));
    }

    @Test
    void getInventoryTest() throws InterruptedException {
        var inventory = inventoryCache.getInventory(new InventoryId(6549464894149893L)).get();
        TimeUnit.SECONDS.sleep(2);
        var inventoryCached = cacheManager.getCache("inventoryCache").get(6549464894149893L, Inventory.class);

        assertThat(inventory).isNotNull();
        assertThat(inventory).isEqualTo(inventoryCached);

    }
}