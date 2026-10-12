package com.ecommerce.sale.orders.domain;

import com.ecommerce.sale.common.exceptions.ResourceNotFoundException;

public class OrderNotFoundException extends ResourceNotFoundException {

    public OrderNotFoundException(String message) {
        super(message);
    }

    public static OrderNotFoundException orderNotFound(String field, long value){
        return new OrderNotFoundException("Order not found for "+ field+ value);
    }
}
