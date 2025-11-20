package com.example.product.service.exception;

public class ProductNameInUseException extends ProductServiceException {
    public ProductNameInUseException(String name) {
        super("PROD-CNFL-1002", name);
    }
}