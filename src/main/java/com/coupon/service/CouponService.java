package com.coupon.service;

import com.coupon.controller.request.CouponRequest;
import com.coupon.controller.response.CouponResponse;
import com.coupon.entity.Coupon;
import com.coupon.exception.BusinessException;
import com.coupon.exception.ResourceNotFoundException;
import com.coupon.repository.CouponRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponResponse create(CouponRequest couponRequest) {
        final var couponSaved = couponRepository.save(Coupon
                .builder()
                .code(couponRequest.code())
                .description(couponRequest.description())
                .discountValue(couponRequest.discountValue())
                .expirationDate(couponRequest.expirationDate())
                .published(couponRequest.published() != null && couponRequest.published())
                .build());

        return CouponResponse.of(couponSaved);
    }

    public CouponResponse getById(String id) {
        var coupon = couponRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResourceNotFoundException("Coupon " + id + " not found."));

        return CouponResponse.of(coupon);
    }

    public void deleteById(String id) {
        var coupon = couponRepository.findByIdIgnoringFilter(UUID.fromString(id))
                .orElseThrow(() -> new ResourceNotFoundException("Coupon " + id + " not found."));

        if (coupon.isDeleted()) {
            throw new BusinessException("Coupon " + id + " already deleted.");
        } else {
            coupon.deleteCoupon();
            couponRepository.save(coupon);
        }
    }
}