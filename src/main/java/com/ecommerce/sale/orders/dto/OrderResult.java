package com.ecommerce.sale.orders.dto;

public sealed interface OrderResult permits OrderResult.Accepted, OrderResult.Rejected {

    record Accepted(Long orderId) implements OrderResult {

    }

    record Rejected(String reason) implements OrderResult {

    }
}