package com.ecommerce.sale.inventory.domain;

import com.ecommerce.sale.common.exceptions.DomainException;

public class InsufficientStockException extends DomainException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
