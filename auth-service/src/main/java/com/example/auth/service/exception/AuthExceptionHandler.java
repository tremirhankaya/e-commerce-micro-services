package com.example.auth.service.exception;

import com.example.common.dto.ApiErrorResponse;
import com.example.common.error.dto.BusinessExceptionMessage;
import com.example.common.error.publisher.BusinessExceptionPublisher;
import com.example.common.logging.dto.LogMessage;
import com.example.common.logging.publisher.LogPublisher;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;

@RestControllerAdvice
public class AuthExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AuthExceptionHandler.class);
    private static final Locale LOCALE_TR = new Locale("tr", "TR");//

    private final BusinessExceptionPublisher businessExceptionPublisher;
    private final LogPublisher logPublisher;
    private final MessageSource messageSource;
    private final String serviceName;

    @Autowired
    public AuthExceptionHandler(BusinessExceptionPublisher businessExceptionPublisher,
                                LogPublisher logPublisher,
                                MessageSource messageSource,
                                @Value("${spring.application.name}") String serviceName) {
        this.businessExceptionPublisher = businessExceptionPublisher;
        this.logPublisher = logPublisher;
        this.messageSource = messageSource;
        this.serviceName = serviceName;
    }

    @ExceptionHandler(AuthServiceException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthException(AuthServiceException ex, HttpServletRequest request) {

        String businessCode = ex.getBusinessCode();
        Object[] args = ex.getArgs();
        HttpStatus status = mapStatus(ex);

        String resolvedMessage = resolveMessage(businessCode, args, ex.getMessage());

        ApiErrorResponse response = ApiErrorResponse.of(status.value(), status.getReasonPhrase(), resolvedMessage, request.getRequestURI());

        BusinessExceptionMessage errorMsg = BusinessExceptionMessage.create(
                serviceName, businessCode, resolvedMessage, ex
        );
        businessExceptionPublisher.publishException(errorMsg);

        String logLevel = status.is5xxServerError() ? "ERROR" : "WARN";
        LogMessage logMsg = LogMessage.create(serviceName, logLevel, log.getName(), resolvedMessage, ex);
        logPublisher.publishLog(logMsg);

        log.warn("Handled AuthServiceException: Code={}, Msg={}, URI={}", businessCode, resolvedMessage, request.getRequestURI());

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String businessCode = "SYS-ERR-500";
        String resolvedMessage = resolveMessage(businessCode, new Object[]{ex.getMessage()}, "Beklenmedik bir sunucu hatası oluştu.");

        ApiErrorResponse response = ApiErrorResponse.of(status.value(), status.getReasonPhrase(), resolvedMessage, request.getRequestURI());

        BusinessExceptionMessage errorMsg = BusinessExceptionMessage.create(
                serviceName, businessCode, resolvedMessage, ex
        );
        businessExceptionPublisher.publishException(errorMsg);

        LogMessage logMsg = LogMessage.create(serviceName, "ERROR", log.getName(), "Unexpected Exception: " + resolvedMessage, ex);
        logPublisher.publishLog(logMsg);

        log.error("Unhandled Exception: Code={}, Msg={}, URI={}", businessCode, resolvedMessage, request.getRequestURI(), ex);

        return ResponseEntity.status(status).body(response);
    }

    private String resolveMessage(String code, Object[] args, String defaultMessage) {
        try {
            return messageSource.getMessage(code, args, LOCALE_TR);
        } catch (NoSuchMessageException e) {
            log.warn("MessageSource'ta hata kodu bulunamadı: {}", code);
            return defaultMessage != null ? defaultMessage : code;
        }
    }

    private HttpStatus mapStatus(AuthServiceException ex) {
        if (ex instanceof InvalidCredentialsException) return HttpStatus.UNAUTHORIZED;
        if (ex instanceof RoleNotFoundException) return HttpStatus.BAD_REQUEST;
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}