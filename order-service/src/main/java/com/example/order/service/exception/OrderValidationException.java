package com.example.order.service.exception;

public class OrderValidationException extends OrderServiceException {
    public OrderValidationException(String businessCode) {
        super(businessCode);
    }

    public OrderValidationException(String businessCode, Object... args) {
        super(businessCode, args);
    }
}