package com.example.product.service.exception;

public class ProductValidationException extends ProductServiceException {
    public ProductValidationException(String businessCode) {
        super(businessCode);
    }

    public ProductValidationException(String businessCode, Object... args) {
        super(businessCode, args);
    }
}