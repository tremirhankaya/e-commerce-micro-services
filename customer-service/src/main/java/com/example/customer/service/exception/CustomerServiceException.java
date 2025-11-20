package com.example.customer.service.exception;

public abstract class CustomerServiceException extends RuntimeException {

    private final String businessCode;
    private final Object[] args;

    protected CustomerServiceException(String businessCode, Object... args) {
        super((String) null);
        this.businessCode = businessCode;
        this.args = args;
    }

    public String getBusinessCode() {
        return businessCode;
    }

    public Object[] getArgs() {
        return args;
    }
}