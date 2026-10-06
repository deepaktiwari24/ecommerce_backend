package com.deepak.ecommerce_backend.exceptions;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String name, int requestedQuantity, int currentQuantity) {
        super(String.format("Insufficient stock for product %s : requested %s , available %s", name, requestedQuantity, currentQuantity));
    }
}
