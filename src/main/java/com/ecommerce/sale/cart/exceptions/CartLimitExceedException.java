package com.ecommerce.sale.cart.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class CartLimitExceedException extends DomainException {

    public CartLimitExceedException(String message) {
        super(message);
    }

}
