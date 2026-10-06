package com.deepak.ecommerce_backend.exceptions;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String resource, String field, String value) {
        super(String.format("%s already exists with %s: %s", resource, field, value));
    }
}
