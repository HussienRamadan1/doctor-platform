package com.medcare.doctor_platform.exception;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(String code, String message, List<FieldError> fieldErrors, Instant timestamp) {

    public record FieldError(String field, String message) {
    }

    public static ApiErrorResponse of(String code, String message) {
        return new ApiErrorResponse(code, message, List.of(), Instant.now());
    }

    public static ApiErrorResponse of(String code, String message, List<FieldError> fieldErrors) {
        return new ApiErrorResponse(code, message, fieldErrors == null ? List.of() : fieldErrors, Instant.now());
    }
}
