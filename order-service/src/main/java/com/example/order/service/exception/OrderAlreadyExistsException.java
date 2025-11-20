package com.example.order.service.exception;

public class OrderAlreadyExistsException extends OrderServiceException {
    public OrderAlreadyExistsException(String identifier) {
        super("ORD-CNFL-409", identifier);
    }
}