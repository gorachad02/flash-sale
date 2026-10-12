package com.ecommerce.sale.inventory;

import com.ecommerce.sale.inventory.domain.Inventory;
import com.ecommerce.sale.inventory.domain.InventoryId;
import com.ecommerce.sale.inventory.domain.InventoryStatus;
import com.ecommerce.sale.common.vo.ProductSku;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.ListCrudRepository;


interface JDBCInventoryRepository extends ListCrudRepository<Inventory, InventoryId> {

    Optional<Inventory> findByFlashSaleId(Long flashSleRef);
    List<Inventory> findByProductSku(ProductSku productSku);
    List<Inventory> findByStatus(InventoryStatus status);
}
