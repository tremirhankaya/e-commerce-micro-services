package com.example.product.service.exception;

public class InsufficientStockException extends ProductServiceException {
    public InsufficientStockException(Long id) {
        super("PROD-CNFL-1003", id);
    }
}