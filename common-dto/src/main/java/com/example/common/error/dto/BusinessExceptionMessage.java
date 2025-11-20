package com.example.common.error.dto;

import java.time.LocalDateTime;

public record BusinessExceptionMessage(
        LocalDateTime timestamp,
        String serviceName,
        String businessCode,
        String resolvedMessage,
        String stackTrace
) {
    public static BusinessExceptionMessage create(String serviceName, String businessCode, String resolvedMessage, Throwable t) {
        String stack = null;
        if (t != null) {
            java.io.StringWriter sw = new java.io.StringWriter();
            java.io.PrintWriter pw = new java.io.PrintWriter(sw);
            t.printStackTrace(pw);
            stack = sw.toString();
        }
        return new BusinessExceptionMessage(LocalDateTime.now(), serviceName, businessCode, resolvedMessage, stack);
    }
}