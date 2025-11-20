package com.example.order.service.exception;

public class OrderNotFoundException extends OrderServiceException {
    public OrderNotFoundException(Long id) {
        super("ORD-ERR-404", id);
    }
}