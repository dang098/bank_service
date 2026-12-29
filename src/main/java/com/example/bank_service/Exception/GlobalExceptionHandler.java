package com.example.bank_service.Exception;

import com.example.bank_service.DTO.response.ApiResponse;
import jakarta.validation.ConstraintViolation;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    private static final String MIN_ATTRIBUTE = "min";

    @ExceptionHandler(Exception.class) // bat loi ko xac dinh 500
    public ResponseEntity<ApiResponse<String>> handlerEx(Exception e) {
        log.error("UNCATEGORIZED_EXCEPTION", e);
        ErrorCode errorCode = ErrorCode.UNCATEGORIZED_EXCEPTION;

        return ResponseEntity.status(errorCode.getHttpStatusCode())
                .body(ApiResponse.<String>builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) // bat validate
    public ResponseEntity<ApiResponse<String>> handlerMethodArgumentNotValidEx(MethodArgumentNotValidException e) {
        String enumKey = e.getFieldError().getDefaultMessage();
        ErrorCode errorCode = ErrorCode.valueOf(enumKey);

        var message = errorCode.getMessage();
        try {
            var constraintViolation =
                    e.getBindingResult().getAllErrors().getFirst().unwrap(ConstraintViolation.class);
            var attributes = constraintViolation.getConstraintDescriptor().getAttributes();
            message = mapAttribute(errorCode.getMessage(), attributes);
        } catch (Exception ex) {
            log.warn("Failed to map validation attributes", ex);
        }

        return ResponseEntity.status(errorCode.getHttpStatusCode())
                .body(ApiResponse.<String>builder()
                        .code(errorCode.getCode())
                        .message(message)
                        .build());
    }

    private String mapAttribute(String message, Map<String, Object> attributes) {
        var minValue = attributes.get(MIN_ATTRIBUTE);
        if (minValue == null) {
            return message;
        }
        return message.replace("{" + MIN_ATTRIBUTE + "}", String.valueOf(minValue));
    }

    @ExceptionHandler(AppException.class) // bat loi o service
    public ResponseEntity<ApiResponse<String>> handlerAppEx(AppException e) {
        ErrorCode errorCode = e.getErrorCode();

        return ResponseEntity.status(errorCode.getHttpStatusCode())
                .body(ApiResponse.<String>builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class) // bat loi phan quyen 403
    public ResponseEntity<ApiResponse<String>> handlerAccessDeniedExceptionEx(
            org.springframework.security.access.AccessDeniedException e) {
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;

        return ResponseEntity.status(errorCode.getHttpStatusCode())
                .body(ApiResponse.<String>builder()
                        .code(errorCode.getCode())
                        .message(errorCode.getMessage())
                        .build());
    }
}
