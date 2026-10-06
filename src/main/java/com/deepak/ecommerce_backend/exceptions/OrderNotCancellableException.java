package com.deepak.ecommerce_backend.exceptions;

import com.deepak.ecommerce_backend.enums.OrderStatus;

public class OrderNotCancellableException extends RuntimeException {
    public OrderNotCancellableException(String name, OrderStatus value) {
        super(String.format("Order %s cannot be cancelled because it is %s", name, value));
    }
}
