package com.example.order.service.exception;

public class OrderNameInUseException extends OrderServiceException {
    public OrderNameInUseException(String name) {
        super("ORD-CNFL-409", name);
    }
}