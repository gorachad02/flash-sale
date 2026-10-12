package com.ecommerce.sale.cart.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class CartNotFoundException extends DomainException {

    public CartNotFoundException(String message) {
        super(message);
    }

    public static CartNotFoundException notFoundException(String field, long value){
        return new CartNotFoundException("Cart not found for " + field + " "+ value);
    }
}
