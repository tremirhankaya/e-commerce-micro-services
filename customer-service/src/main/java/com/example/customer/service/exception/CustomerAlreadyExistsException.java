package com.example.customer.service.exception;

public class CustomerAlreadyExistsException extends CustomerServiceException {
    public CustomerAlreadyExistsException(String email) {
        super("CUS-2002", email);
    }
}