package com.ecommerce.sale.inventory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.inventory.domain.InventoryId;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;


@TestInstance(Lifecycle.PER_CLASS)
@Import(TestContainerConfiguration.class)
@SpringBootTest
class InventoryTest {

    private static InventoryId inventoryId = new InventoryId(6549464894149893L);

    @Autowired
    private InventoryCounter inventoryCounter;

    @Autowired
    private InventoryService inventoryService;

    @BeforeAll
    void beforeAll() {
        inventoryCounter.initialize(inventoryId, new Quantity(2000));
    }

    @Test
    void testCounter() {
        inventoryCounter.confirmedPurchase(inventoryId, new Quantity(20));
        var count = inventoryCounter.getSoldCount(inventoryId);

        assertThat(20).isEqualTo(count.value());
    }
}