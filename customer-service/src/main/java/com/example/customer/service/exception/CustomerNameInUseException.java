package com.example.customer.service.exception;

public class CustomerNameInUseException extends CustomerServiceException {
    public CustomerNameInUseException(String email) {
        super("CUS-2002", email);
    }
}