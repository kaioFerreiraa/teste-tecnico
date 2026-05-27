package com.coupon.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponRequest(
       @NotBlank(message = "The code field is required.")
       String code,

       @NotBlank(message = "The description field is required.")
       String description,

       @NotNull(message = "The discount value field is required.")
       BigDecimal discountValue,

       @NotNull(message = "The expiration date field is required.")
       LocalDateTime expirationDate,

       Boolean published
) {
}