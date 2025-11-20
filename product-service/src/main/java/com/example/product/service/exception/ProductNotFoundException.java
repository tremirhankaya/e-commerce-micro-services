package com.example.product.service.exception;

public class ProductNotFoundException extends ProductServiceException {
    public ProductNotFoundException(Long productId) {
        super("PROD-ERR-404", productId);
    }
}