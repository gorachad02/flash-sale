package com.ecommerce.sale.common.vo;

public record Quantity(int value) {

    public Quantity {
        if (value < 0)
            throw new IllegalArgumentException("Quantity must be positive");
    }

    public static Quantity zero() {
        return new Quantity(0);
    }

    public Quantity add(Quantity other) {
        return new Quantity(value() + other.value);
    }

    public Quantity subtract(Quantity other) {
        return new Quantity(value() - other.value());
    }

    public Quantity subtractAll(Quantity... others) {
        int subtractedVal = this.value;
        for (Quantity other : others)
            subtractedVal -= other.value;

        return new Quantity(subtractedVal);
    }

    public boolean isZero() {
        return value == 0;
    }

    public Integer compare(Quantity other) {
        return Integer.compare(value, other.value());
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
