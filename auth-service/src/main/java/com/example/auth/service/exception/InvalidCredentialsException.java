package com.example.auth.service.exception;

public class InvalidCredentialsException extends AuthServiceException {
    public InvalidCredentialsException() {
        super("AUTH-ERR-401");
    }
}