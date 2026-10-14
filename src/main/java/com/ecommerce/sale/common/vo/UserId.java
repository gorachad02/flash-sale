package com.ecommerce.sale.common.vo;

import java.util.UUID;

public record UserId(UUID value) {

    public UserId(String value) {
        this(UUID.fromString(value));
    }

}
