package com.example.auth.service.security;


public final class JwtUtils {
    private JwtUtils() {}

    public static String toUnsigned(String jwt) {
        String[] parts = jwt.split("\\.");
        if (parts.length != 3) throw new IllegalArgumentException("Invalid JWT");
        return parts[0] + "." + parts[1] + ".";
    }


}
