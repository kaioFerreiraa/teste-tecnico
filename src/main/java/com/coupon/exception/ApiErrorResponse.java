package com.coupon.exception;

import java.time.LocalDateTime;

public record ApiErrorResponse(
        LocalDateTime timestamp,
        String message,
        int status,
        String path
) {
}
