package com.ecommerce.sale.payment;

import com.ecommerce.sale.common.exceptions.DomainException;

public class PaymentException extends DomainException {

    public PaymentException(String message) {
        super(message);
    }
}
