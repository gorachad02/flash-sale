package com.ecommerce.sale.inventory.domain;

import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import java.time.Instant;
import java.util.Objects;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.domain.AbstractAggregateRoot;
import org.springframework.data.relational.core.mapping.Table;

@Table("flash_sale_inventory")
public final class Inventory extends AbstractAggregateRoot<Inventory> {

    @Id
    private final InventoryId id;
    private final Long flashSaleId;
    private final ProductSku productSku;
    private final Instant createdAt;
    private Quantity total;
    private Quantity sold;
    private InventoryStatus status;
    private Instant updatedAt;

    @Version
    private Long version;

    public Inventory(InventoryId id, Long flashSaleId, ProductSku productSku, Quantity total, Instant createdAt,
            Quantity sold, InventoryStatus status, Instant updatedAt,Long version) {
        this.id = id;
        this.flashSaleId = flashSaleId;
        this.productSku = productSku;
        this.total = total;
        this.createdAt = createdAt;
        this.sold = sold;
        this.status = status;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Inventory create(Long flashSaleId, ProductSku productSku, Quantity total) {
        Objects.requireNonNull(flashSaleId, "Flash sale id required");
        Objects.requireNonNull(productSku, "Product Sku required");
        Objects.requireNonNull(total);
        Instant now = Instant.now();
        return new Inventory(
                InventoryId.generate(),
                flashSaleId,
                productSku,
                total,
                now,
                Quantity.zero(),
                InventoryStatus.IN_STOCK,
                now,
                null
        );
    }

    public Quantity availableStock() {
        return total.subtract(sold);
    }

    public void updateStock(Quantity totalQuantity){
        this.total = totalQuantity;
        this.updatedAt = Instant.now();
    }

    public void confirmSold(Quantity qty) {
        if (sold.compare(total) >= 0) {
            status = InventoryStatus.STOCK_OUT;
            registerEvent(StockOutEvent.create(productSku));
        }

        sold = sold.add(qty);
        this.updatedAt = Instant.now();
    }

    public ProductSku getProductSku() {
        return productSku;
    }

    public Quantity getTotal() {
        return total;
    }

    public Quantity getSold() {
        return sold;
    }

    public InventoryStatus getStockStatus() {
        return status;
    }

    public InventoryId getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getFlashSaleId() {
        return flashSaleId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Inventory inventory))
            return false;
        return Objects.equals(id, inventory.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
