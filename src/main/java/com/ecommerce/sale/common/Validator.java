package com.ecommerce.sale.common;

import com.ecommerce.sale.common.exceptions.InvalidConstraintException;
import org.jspecify.annotations.Nullable;

public class Validator {

    public static void notNull(Object obj){
        if (obj == null) throw new NullPointerException(obj.getClass().getSimpleName() + " can not be null");
    }

    public static void nullCheck(String field, @Nullable Object value){
        if (value == null)
            throw error(field + " cannot be null");
    }

    public static void blankCheck(String field, String value){
        nullCheck(field,value);
        if (value.isBlank())
            throw error(field + " cannot be blank");
    }

    private static InvalidConstraintException error(String message){
        return new InvalidConstraintException(message);
    }
}
