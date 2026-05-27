package com.coupon.service;

import com.coupon.controller.request.CouponRequest;
import com.coupon.entity.Coupon;
import com.coupon.exception.BusinessException;
import com.coupon.exception.ResourceNotFoundException;
import com.coupon.repository.CouponRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository repository;

    @InjectMocks
    private CouponService service;

    @Test
    void shouldCreateACoupon() {
        var couponRequest = builderCouponRequest();

        when(repository.save(any())).thenReturn(builderCoupon());
        var coupon = service.create(couponRequest);

        Assertions.assertNotNull(coupon.id());
        Mockito.verify(repository, times(1)).save(any());
    }

    @Test
    void shouldReturnCouponById() {
        var id = UUID.randomUUID();
        var coupon = builderCoupon();

        when(repository.findById(id)).thenReturn(Optional.of(coupon));
        var couponResponse = service.getById(id.toString());

        Assertions.assertEquals(couponResponse.code(), coupon.getCode());
        Assertions.assertEquals(couponResponse.description(), coupon.getDescription());
        Mockito.verify(repository, times(1)).findById(id);
    }

    @Test
    void shouldReturnResourceNotFoundException() {
        var id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());
        Assertions.assertThrows(ResourceNotFoundException.class, () ->
                service.getById(id.toString()));
        Mockito.verify(repository, times(1)).findById(id);
    }

    @Test
    void shouldDeleteCouponById() {
        var id = UUID.randomUUID();

        when(repository.findByIdIgnoringFilter(id)).thenReturn(Optional.of(builderCoupon()));
        service.deleteById(id.toString());
        Mockito.verify(repository, times(1)).findByIdIgnoringFilter(id);
        Mockito.verify(repository, times(1)).save(any());
    }

    @Test
    void shouldReturnResourceNotFoundExceptionWhenTryDeleteById() {
        var id = UUID.randomUUID();

        when(repository.findByIdIgnoringFilter(id)).thenReturn(Optional.empty());
        Assertions.assertThrows(ResourceNotFoundException.class, () ->
                service.deleteById(id.toString()));
        Mockito.verify(repository, times(1)).findByIdIgnoringFilter(id);
        Mockito.verify(repository, times(0)).save(any());
    }

    @Test
    void shouldReturnBusinessException() {
        var id = UUID.randomUUID();
        var coupon = builderCoupon();
        coupon.deleteCoupon();

        when(repository.findByIdIgnoringFilter(id)).thenReturn(Optional.of(coupon));
        Assertions.assertThrows(BusinessException.class, () ->
                service.deleteById(id.toString()));
        Mockito.verify(repository, times(1)).findByIdIgnoringFilter(id);
        Mockito.verify(repository, times(0)).save(any());
    }

    CouponRequest builderCouponRequest() {
        return new CouponRequest(
                "XXX123",
                "TEXT",
                BigDecimal.valueOf(0.5),
                LocalDateTime.now().plusDays(5),
                true
        );
    }

    Coupon builderCoupon() {
        return Coupon
                .builder()
                .code("XXX123")
                .description("TEXT")
                .discountValue(BigDecimal.valueOf(0.5))
                .expirationDate(LocalDateTime.now().plusDays(5))
                .published(true)
                .build();
    }
}