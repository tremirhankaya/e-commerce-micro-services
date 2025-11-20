package com.example.auth.service.exception;

public class RoleNotFoundException extends AuthServiceException {
    public RoleNotFoundException(String roleName) {
        super("AUTH-ERR-400", roleName);
    }
}