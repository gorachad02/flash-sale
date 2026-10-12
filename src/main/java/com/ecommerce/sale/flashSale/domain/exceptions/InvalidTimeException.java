package com.ecommerce.sale.flashSale.domain.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class InvalidTimeException extends DomainException {

    public InvalidTimeException(String message) {
        super(message);
    }
}
