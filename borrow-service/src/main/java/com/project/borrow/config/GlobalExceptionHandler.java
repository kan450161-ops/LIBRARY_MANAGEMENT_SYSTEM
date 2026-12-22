package com.project.borrow.config;

import com.project.borrow.dto.ApiErrorResponse;
import feign.FeignException;
import feign.RetryableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException ex) {
        return buildError(HttpStatus.BAD_REQUEST, "Business Rule Violation", ex.getMessage());
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ApiErrorResponse> handleServiceUnavailable(RetryableException ex) {
        return buildError(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service Unavailable",
                "Không thể kết nối tới service liên quan (timeout hoặc service đang tắt): " + ex.getMessage()
        );
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ApiErrorResponse> handleFeignNotFound(FeignException.NotFound ex) {
        return buildError(
                HttpStatus.NOT_FOUND,
                "External Resource Not Found",
                "Không tìm thấy dữ liệu từ service liên quan: " + ex.getMessage()
        );
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiErrorResponse> handleFeignError(FeignException ex) {
        HttpStatus status = HttpStatus.resolve(ex.status());
        if (status == null || status.is5xxServerError()) {
            return buildError(
                    HttpStatus.BAD_GATEWAY,
                    "External Service Error",
                    "Lỗi khi gọi service liên quan: " + ex.getMessage()
            );
        }
        return buildError(status, "External Service Request Failed", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return buildError(HttpStatus.BAD_REQUEST, "Validation Failed", message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage());
    }

    private ResponseEntity<ApiErrorResponse> buildError(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(status.value(), error, message, LocalDateTime.now()));
    }
}
