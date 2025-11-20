package com.example.auth.service.exception;

public abstract class AuthServiceException extends RuntimeException {

    private final String businessCode;
    private final Object[] args;

    protected AuthServiceException(String businessCode, Object... args) {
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