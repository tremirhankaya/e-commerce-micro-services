package com.example.customer.service.exception;

public class CustomerNotFoundException extends CustomerServiceException {
    public CustomerNotFoundException(Long id) {
        super("CUS-2001", id);
    }
}