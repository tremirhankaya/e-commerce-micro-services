package com.example.common.logging.dto;

import java.io.PrintWriter; // Stack trace için
import java.io.StringWriter; // Stack trace için
import java.time.LocalDateTime;

public record LogMessage(
        LocalDateTime timestamp,
        String serviceName,
        String logLevel,
        String loggerName,
        String message,
        String stackTrace
) {
    public static LogMessage create(String serviceName, String level, String logger, String msg, Throwable throwable) {
        String stack = null;
        if (throwable != null) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            stack = sw.toString();
        }
        return new LogMessage(LocalDateTime.now(), serviceName, level, logger, msg, stack);
    }
}