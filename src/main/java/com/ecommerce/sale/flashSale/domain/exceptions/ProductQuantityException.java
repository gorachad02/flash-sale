package com.ecommerce.sale.flashSale.domain.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class ProductQuantityException extends DomainException {

    public ProductQuantityException(String message) {
        super(message);
    }
}
