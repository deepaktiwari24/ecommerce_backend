package com.deepak.ecommerce_backend.exceptions;

public class DuplicateCategoryException extends RuntimeException {
    public DuplicateCategoryException(String value) {
        super(String.format("Category with name %s already exists",value));
    }
}
