package com.deepak.ecommerce_backend.exceptions;

public class NoItemsInCartException extends RuntimeException {
    public NoItemsInCartException() {
        super("Cart is empty. Add at least one item in cart before checkout");
    }
}
