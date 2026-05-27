package com.coupon.controller.response;

import com.coupon.entity.Coupon;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponResponse(
        String id,
        String code,
        String description,
        BigDecimal discountValue,
        LocalDateTime expirationDate,
        String status,
        boolean published,
        boolean redeemed
) {
    public static CouponResponse of(Coupon coupon) {
        return new CouponResponse(
                coupon.getId().toString(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountValue(),
                coupon.getExpirationDate(),
                coupon.getStatus().name(),
                coupon.isPublished(),
                coupon.isRedeemed()
        );
    }
}