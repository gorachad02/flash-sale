package com.ecommerce.sale.common.vo;

import io.hypersistence.tsid.TSID;

public interface DomainId {

    long MIN_VALUE = 1_000_000L;

    static long generateLong() {
        return TSID.Factory.getTsid().toLong();
    }

    long value();

    default void validate(long value) {
        if (value < MIN_VALUE)
            throw new IllegalArgumentException("Invalid id for %s %s".formatted(getClass().getSimpleName() , value));
    }
}
