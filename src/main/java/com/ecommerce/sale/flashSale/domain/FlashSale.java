package com.ecommerce.sale.flashSale.domain;

import static com.ecommerce.sale.common.Validator.nullCheck;

import com.ecommerce.sale.common.exceptions.DomainException;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleClosedEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleCreatedEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleLiveEvent;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleUpdatedEvent;
import java.time.Instant;
import java.util.Objects;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.domain.AbstractAggregateRoot;
import org.springframework.data.relational.core.mapping.Embedded;
import org.springframework.data.relational.core.mapping.Embedded.OnEmpty;
import org.springframework.data.relational.core.mapping.Table;

@Table("flash_sale_products")
public final class FlashSale extends AbstractAggregateRoot<FlashSale> {

    @Id
    private final FlashSaleId id;
    private final ProductSku productSku;
    private final Instant createdAt;

    @Embedded(onEmpty = OnEmpty.USE_NULL)
    private TimeWindow timeWindow;

    private Boolean published;
    private Quantity totalQuantity;
    private FlashSaleStatus status;
    private Quantity orderLimit;
    private Money salePricePerUnit;
    private Instant updatedAt;

    @Version
    private Long version;

    public FlashSale(FlashSaleId id, ProductSku productSku, Instant createdAt, Boolean published, TimeWindow timeWindow,
            Quantity totalQuantity, FlashSaleStatus status, Quantity orderLimit, Money salePricePerUnit,
            Instant updatedAt, Long version) {
        this.id = id;
        this.productSku = productSku;
        this.createdAt = createdAt;
        this.published = published;
        this.timeWindow = timeWindow;
        this.totalQuantity = totalQuantity;
        this.status = status;
        this.orderLimit = orderLimit;
        this.salePricePerUnit = salePricePerUnit;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static FlashSale createItem(ProductSku productSku, TimeWindow timeWindow, Quantity productQty,
            Quantity orderLimit, Money amount) {
        nullCheck("Product sku", productSku);
        nullCheck("Flash sale time window", timeWindow);
        nullCheck("Product Quantity", productQty);
        nullCheck("Order limit", orderLimit);
        nullCheck("Price", amount);

        Instant now = Instant.now();
        var flashSale = new FlashSale(FlashSaleId.generate(),
                                      productSku,
                                      now,
                                      false,
                                      timeWindow,
                                      productQty,
                                      FlashSaleStatus.SCHEDULED,
                                      orderLimit,
                                      amount,
                                      now,
                                      null);

        flashSale.registerEvent(FlashSaleCreatedEvent.create(flashSale.id.value(), productSku, productQty));
        return flashSale;
    }

    public void update(TimeWindow timeWindow, Quantity productQty, Quantity orderLimit, Money pricePerUnit){
        nullCheck("Flash sale time window", timeWindow);
        nullCheck("Product Quantity", productQty);
        nullCheck("Order limit", orderLimit);
        nullCheck("Price", pricePerUnit);

        this.timeWindow = timeWindow;
        this.totalQuantity = productQty;
        this.orderLimit = orderLimit;
        this.salePricePerUnit = pricePerUnit;
        this.updatedAt = Instant.now();

        registerEvent(FlashSaleUpdatedEvent.create(this));
    }

    public void goLive() {
        if (this.status != FlashSaleStatus.SCHEDULED)
            throw new DomainException("Only scheduled product is eligible for going live");

        this.status = FlashSaleStatus.ACTIVE;
        this.updatedAt = Instant.now();
        registerEvent(FlashSaleLiveEvent.create(this));
        registerEvent(FlashSaleUpdatedEvent.create(this));
    }

    public void publish() {
        this.published = true;
        this.updatedAt = Instant.now();
    }

    public void closeFlashSale() {
        if (this.status != FlashSaleStatus.ACTIVE)
            throw new DomainException("Only currently active flash sales can be closed");

        this.status = FlashSaleStatus.CLOSED;
        this.updatedAt = Instant.now();
        registerEvent(FlashSaleClosedEvent.create(id.value()));
    }

    public FlashSaleId getId() {
        return id;
    }

    public ProductSku getProductSku() {
        return productSku;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public TimeWindow getTimeWindow() {
        return timeWindow;
    }

    public Quantity getOrderLimit() {
        return orderLimit;
    }

    public Quantity getTotalQuantity() {
        return totalQuantity;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public FlashSaleStatus getStatus() {
        return status;
    }

    public Boolean isPublished() {
        return published;
    }

    public Money getSalePricePerUnit() {
        return salePricePerUnit;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof FlashSale flashSale))
            return false;
        return Objects.equals(id, flashSale.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
