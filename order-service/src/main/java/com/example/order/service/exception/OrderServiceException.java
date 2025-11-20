package com.example.order.service.exception;

public abstract class OrderServiceException extends RuntimeException {

    private final String businessCode;
    private final Object[] args;

    protected OrderServiceException(String businessCode, Object... args) {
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