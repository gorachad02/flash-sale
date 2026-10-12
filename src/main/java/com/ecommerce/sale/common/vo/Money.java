package com.ecommerce.sale.common.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal value) {

    public static final Money ZERO = new Money(BigDecimal.ZERO);
    private static final BigDecimal ONE_HUNDRED = new BigDecimal(100);

    public Money {
        Objects.requireNonNull(value, "Amount must not be null");

        if (value.signum() < 0) {
            throw new IllegalArgumentException("Money value must be non-negative: " + value);
        }
        value = value.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(BigDecimal amount) {
        return new Money(amount);
    }

    public static Money of(double amount) {
        return new Money(BigDecimal.valueOf(amount));
    }

    public Money percentageOf(double percentage, Money money) {
        BigDecimal percent = BigDecimal.valueOf(percentage);
        return new Money(percent.divide(money.value, 4, RoundingMode.HALF_UP).multiply(ONE_HUNDRED));
    }

    public Money add(Money other) {
        return new Money(this.value.add(other.value));
    }

    public Money multiply(int quantity) {
        return new Money(this.value.multiply(BigDecimal.valueOf(quantity)));
    }

    public boolean isZero() {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

}
