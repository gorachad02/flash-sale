package com.ecommerce.sale.orders.domain;

import com.ecommerce.sale.common.exceptions.DomainException;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import java.time.Instant;
import java.util.Objects;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.domain.AbstractAggregateRoot;
import org.springframework.data.relational.core.mapping.Table;

@Table("flash_sale_orders")
public final class Order extends AbstractAggregateRoot<Order> {

    @Id
    private final OrderId id;
    private final Long flashSaleId;
    private final UserId userId;
    private final Instant createdAt;
    private final Quantity quantity;
    private final Money finalPrice;
    private OrderStatus status;

    @Version
    private Long version;

    public Order(OrderId id, Long flashSaleId, UserId userId, Instant createdAt, OrderStatus status,
            Quantity quantity, Money finalPrice, Long version) {
        this.id = id;
        this.flashSaleId = flashSaleId;
        this.userId = userId;
        this.createdAt = createdAt;
        this.status = status;
        this.quantity = quantity;
        this.finalPrice = finalPrice;
        this.version = version;
    }

    public static Order create(Long flashSaleId, UserId userId, Quantity quantity, Money pricePerUnit) {
        return new Order(OrderId.generate(),
                         flashSaleId,
                         userId,
                         Instant.now(),
                         OrderStatus.RESERVED,
                         quantity,
                         pricePerUnit.multiply(quantity.value()),
                         null);
    }

    public void confirmOrder() {
        if (status != OrderStatus.RESERVED)
            throw new DomainException("Only reserved products cab be confirmed for booking");

        this.status = OrderStatus.CONFIRMED;
    }

    public void cancel() {
        if (status != OrderStatus.RESERVED)
            throw new DomainException("Only reserved products can be cancelled");

        this.status = OrderStatus.CANCELLED;
    }

    public void expire() {
        if (status != OrderStatus.RESERVED)
            throw new DomainException("Only reserved products can be cancelled");

        this.status = OrderStatus.EXPIRED;
    }

    public OrderId getId() {
        return id;
    }

    public Long getFlashSaleId() {
        return flashSaleId;
    }

    public UserId getUserId() {
        return userId;
    }


    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public Money getFinalPrice() {
        return finalPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Order order)) {
            return false;
        }
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
