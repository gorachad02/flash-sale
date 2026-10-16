package com.ecommerce.sale.payment.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class DuplicateIdempotencyKeyException extends DomainException {

    public DuplicateIdempotencyKeyException(String message) {
        super(message);
    }
}
