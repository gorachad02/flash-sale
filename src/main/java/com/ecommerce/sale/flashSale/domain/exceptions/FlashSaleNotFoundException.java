package com.ecommerce.sale.flashSale.domain.exceptions;

import com.ecommerce.sale.common.exceptions.ResourceNotFoundException;

public class FlashSaleNotFoundException extends ResourceNotFoundException {

    public FlashSaleNotFoundException(String message) {
        super(message);
    }

    public static FlashSaleNotFoundException flashSaleNotFound( String field,long value){
        return new FlashSaleNotFoundException("Flash sale not found for "+ field + " " + value);
    }
}
