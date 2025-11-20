package com.example.customer.service.exception;

public class CustomerValidationException extends CustomerServiceException {
    public CustomerValidationException(String businessCode) {
        super(businessCode);
    }

    public CustomerValidationException(String businessCode, Object... args) {
        super(businessCode, args);
    }
}