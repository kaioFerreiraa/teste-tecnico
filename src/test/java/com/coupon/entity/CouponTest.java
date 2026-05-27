package com.coupon.entity;

import com.coupon.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CouponTest {

    @Test
    void shouldCreateAndSanitizeCode() {
        Coupon coupon = build("ABC-123", BigDecimal.valueOf(1.0), LocalDateTime.now().plusDays(1));

        assertEquals("ABC123", coupon.getCode());
        assertNotNull(coupon.getId());
        assertEquals(Status.ACTIVE, coupon.getStatus());
        assertFalse(coupon.isRedeemed());
        assertFalse(coupon.isDeleted());
    }

    @Test
    void shouldThrowWhenCodeInvalidAfterSanitize() {
        assertThrows(BusinessException.class, () ->
                build("AB@#1", BigDecimal.valueOf(1.0), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void shouldThrowWhenDiscountValueBelowMinimum() {
        assertThrows(BusinessException.class, () ->
                build("ABC123", BigDecimal.valueOf(0.4), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void shouldThrowWhenExpirationDateInPast() {
        assertThrows(BusinessException.class, () ->
                build("ABC123", BigDecimal.valueOf(1.0), LocalDateTime.now().minusDays(1)));
    }

    @Test
    void shouldMarkAsDeleted() {
        Coupon coupon = build("ABC123", BigDecimal.valueOf(1.0), LocalDateTime.now().plusDays(1));
        assertFalse(coupon.isDeleted());

        coupon.deleteCoupon();

        assertTrue(coupon.isDeleted());
    }

    private Coupon build(String code, BigDecimal discount, LocalDateTime expiration) {
        return Coupon.builder()
                .code(code)
                .description("Test description")
                .discountValue(discount)
                .expirationDate(expiration)
                .published(false)
                .build();
    }
}
