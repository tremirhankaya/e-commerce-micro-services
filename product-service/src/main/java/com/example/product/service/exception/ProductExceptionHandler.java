package com.example.product.service.exception;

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
import org.springframework.context.MessageSource; // <-- YENİ IMPORT
import org.springframework.context.NoSuchMessageException; // <-- YENİ IMPORT
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ProductExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ProductExceptionHandler.class);
    private static final Locale LOCALE_TR = new Locale("tr", "TR");

    private final LogPublisher logPublisher;
    private final BusinessExceptionPublisher businessExceptionPublisher;
    private final MessageSource messageSource;
    private final String serviceName;

    @Autowired
    public ProductExceptionHandler(LogPublisher logPublisher,
                                   BusinessExceptionPublisher businessExceptionPublisher,
                                   MessageSource messageSource, // <-- YENİ PARAMETRE
                                   @Value("${spring.application.name}") String serviceName) {
        this.logPublisher = logPublisher;
        this.businessExceptionPublisher = businessExceptionPublisher;
        this.messageSource = messageSource;
        this.serviceName = serviceName;
    }

    @ExceptionHandler(ProductServiceException.class)
    public ResponseEntity<ApiErrorResponse> handleProductServiceException(ProductServiceException ex, HttpServletRequest req) {

        String businessCode = ex.getBusinessCode();
        Object[] args = ex.getArgs();

        HttpStatus status = mapStatusByBusinessCode(businessCode);

        String resolvedMessage = resolveMessage(businessCode, args, ex.getMessage());

        log.warn("Handled ProductServiceException: Code={}, Msg={}, URI={}", businessCode, resolvedMessage, req.getRequestURI());

        logPublisher.publishLog(LogMessage.create(
                serviceName, "WARN", log.getName(), resolvedMessage, ex));

        businessExceptionPublisher.publishException(BusinessExceptionMessage.create(
                serviceName, businessCode, resolvedMessage, ex));

        return resp(status, resolvedMessage, req);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> beanValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));

        String businessCode = "PROD-VAL-400"; // properties'teki genel kod
        String resolvedMessage = resolveMessage(businessCode, new Object[]{msg}, msg);

        log.warn("Validation Exception: {} at {}", resolvedMessage, req.getRequestURI());

        logPublisher.publishLog(LogMessage.create(serviceName, "WARN", log.getName(), resolvedMessage, ex));

        businessExceptionPublisher.publishException(BusinessExceptionMessage.create(
                serviceName, businessCode, resolvedMessage, ex));

        return resp(HttpStatus.BAD_REQUEST, resolvedMessage, req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> generic(Exception ex, HttpServletRequest req) {
        String businessCode = "SYS-ERR-500";
        String resolvedMessage = resolveMessage(businessCode, new Object[]{ex.getMessage()}, ex.getMessage());

        log.error("Unexpected Exception at {}: {}", req.getRequestURI(), resolvedMessage, ex);

        logPublisher.publishLog(LogMessage.create(serviceName, "ERROR", log.getName(), "Unexpected Exception: " + resolvedMessage, ex));

        businessExceptionPublisher.publishException(BusinessExceptionMessage.create(
                serviceName, businessCode, resolvedMessage, ex));

        return resp(HttpStatus.INTERNAL_SERVER_ERROR, resolvedMessage, req);
    }


    private HttpStatus mapStatusByBusinessCode(String businessCode) {
        if (businessCode == null) return HttpStatus.INTERNAL_SERVER_ERROR;
        if (businessCode.startsWith("PROD-ERR-")) return HttpStatus.NOT_FOUND; // 404
        if (businessCode.startsWith("PROD-VAL-")) return HttpStatus.BAD_REQUEST; // 400
        if (businessCode.startsWith("PROD-CNFL-")) return HttpStatus.CONFLICT; // 409
        return HttpStatus.INTERNAL_SERVER_ERROR; // 500 (Varsayılan)
    }

    private String resolveMessage(String code, Object[] args, String defaultMessage) {
        if (code == null) return defaultMessage;
        try {
            return messageSource.getMessage(code, args, LOCALE_TR);
        } catch (NoSuchMessageException e) {
            log.warn("MessageSource'ta hata kodu bulunamadı: {}", code);
            return defaultMessage != null ? defaultMessage : code;
        }
    }

    private ResponseEntity<ApiErrorResponse> resp(HttpStatus s, String msg, HttpServletRequest req) {
        ApiErrorResponse body = ApiErrorResponse.of(s.value(), s.getReasonPhrase(), msg, req.getRequestURI());
        return ResponseEntity.status(s).body(body);
    }
}