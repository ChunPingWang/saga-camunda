package com.example.common.dto;

import java.time.LocalDateTime;

/**
 * 標準化錯誤回應 DTO.
 */
public record ErrorResponse(
    String code,
    String message,
    Object details,
    LocalDateTime timestamp
) {
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, null, LocalDateTime.now());
    }

    public static ErrorResponse of(String code, String message, Object details) {
        return new ErrorResponse(code, message, details, LocalDateTime.now());
    }
}
