package com.ecommerce.sale.cart.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class CartExpiredException extends DomainException {

    public CartExpiredException(String message) {
        super(message);
    }
}
