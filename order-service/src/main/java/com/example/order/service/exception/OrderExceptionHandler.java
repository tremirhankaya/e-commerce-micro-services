package com.example.order.service.exception;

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
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Locale;
import java.util.stream.Collectors;

@RestControllerAdvice
public class OrderExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(OrderExceptionHandler.class);
    private static final Locale LOCALE_TR = new Locale("tr", "TR");

    private final LogPublisher logPublisher;
    private final BusinessExceptionPublisher businessExceptionPublisher;
    private final MessageSource messageSource;
    private final String serviceName;

    @Autowired
    public OrderExceptionHandler(LogPublisher logPublisher,
                                 BusinessExceptionPublisher businessExceptionPublisher,
                                 MessageSource messageSource,
                                 @Value("${spring.application.name}") String serviceName) {
        this.logPublisher = logPublisher;
        this.businessExceptionPublisher = businessExceptionPublisher;
        this.messageSource = messageSource;
        this.serviceName = serviceName;
    }

    @ExceptionHandler(OrderServiceException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderException(OrderServiceException ex, HttpServletRequest request) {

        String businessCode = ex.getBusinessCode();
        Object[] args = ex.getArgs();
        HttpStatus status = mapStatus(ex);

        String resolvedMessage = resolveMessage(businessCode, args, ex.getMessage());

        ApiErrorResponse response = ApiErrorResponse.of(status.value(), status.getReasonPhrase(), resolvedMessage, request.getRequestURI());

        BusinessExceptionMessage errorMsg = BusinessExceptionMessage.create(
                serviceName,
                businessCode,
                resolvedMessage,
                ex
        );
        businessExceptionPublisher.publishException(errorMsg);

        String logLevel = status.is5xxServerError() ? "ERROR" : "WARN";
        LogMessage logMsg = LogMessage.create(serviceName, logLevel, log.getName(), resolvedMessage, ex);
        logPublisher.publishLog(logMsg);

        if (status.is5xxServerError()) {
            log.error("Unhandled OrderServiceException: Code={}, Msg={}, URI={}", businessCode, resolvedMessage, request.getRequestURI(), ex);
        } else {
            log.warn("Handled OrderServiceException: Code={}, Msg={}, URI={}", businessCode, resolvedMessage, request.getRequestURI());
        }

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(WebClientResponseException.class)
    public ResponseEntity<ApiErrorResponse> handleWebClientException(WebClientResponseException ex, HttpServletRequest request) {
        HttpStatusCode status = ex.getStatusCode();
        String responseBody = ex.getResponseBodyAsString();

        String resolvedMessage = String.format("Dış servis hatası: %s - Yanıt: %s", status.toString(), responseBody);
        String businessCode = "SYS-WEB-" + status.value();

        log.error("WebClient Exception at {}: {}", request.getRequestURI(), resolvedMessage, ex);

        logPublisher.publishLog(LogMessage.create(serviceName, "ERROR", log.getName(), resolvedMessage, ex));

        businessExceptionPublisher.publishException(BusinessExceptionMessage.create(
                serviceName, businessCode, resolvedMessage, ex));

        ApiErrorResponse response = ApiErrorResponse.of(status.value(), status.toString(), resolvedMessage, request.getRequestURI());
        return ResponseEntity.status(status).body(response);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String validationErrors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        String businessCode = "ORD-VAL-400";
        String resolvedMessage = resolveMessage(businessCode, new Object[]{validationErrors}, validationErrors);

        ApiErrorResponse response = ApiErrorResponse.of(status.value(), status.getReasonPhrase(), resolvedMessage, request.getRequestURI());

        BusinessExceptionMessage errorMsg = BusinessExceptionMessage.create(
                serviceName,
                businessCode,
                resolvedMessage,
                ex
        );
        businessExceptionPublisher.publishException(errorMsg);

        LogMessage logMsg = LogMessage.create(serviceName, "WARN", log.getName(), "Validation Error: " + resolvedMessage, ex);
        logPublisher.publishLog(logMsg);

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String businessCode = "SYS-ERR-500";
        String resolvedMessage = resolveMessage(businessCode, new Object[]{ex.getMessage()}, "Beklenmedik bir sunucu hatası oluştu.");

        ApiErrorResponse response = ApiErrorResponse.of(status.value(), status.getReasonPhrase(), resolvedMessage, request.getRequestURI());

        BusinessExceptionMessage errorMsg = BusinessExceptionMessage.create(
                serviceName,
                businessCode,
                resolvedMessage,
                ex
        );
        businessExceptionPublisher.publishException(errorMsg);

        LogMessage logMsg = LogMessage.create(serviceName, "ERROR", log.getName(), "Unexpected Exception: " + resolvedMessage, ex);
        logPublisher.publishLog(logMsg);

        return ResponseEntity.status(status).body(response);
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

    private HttpStatus mapStatus(OrderServiceException ex) {
        if (ex instanceof OrderNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (ex instanceof OrderValidationException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (ex instanceof OrderAlreadyExistsException || ex instanceof OrderNameInUseException) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}