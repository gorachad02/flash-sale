package com.ecommerce.sale.cart.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class CartException extends DomainException {

    public CartException(String message) {
        super(message);
    }
}
