package com.example.product.service.exception;

public abstract class ProductServiceException extends RuntimeException {

    private final String businessCode;
    private final Object[] args;

    protected ProductServiceException(String businessCode, Object... args) {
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