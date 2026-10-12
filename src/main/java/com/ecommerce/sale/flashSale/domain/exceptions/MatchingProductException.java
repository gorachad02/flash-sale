package com.ecommerce.sale.flashSale.domain.exceptions;

import com.ecommerce.sale.common.exceptions.DomainException;

public class MatchingProductException extends DomainException {

    public MatchingProductException(String message) {
        super(message);
    }
}
