package com.coupon.controller;

import com.coupon.controller.apidoc.CouponControllerApiDoc;
import com.coupon.controller.request.CouponRequest;
import com.coupon.controller.response.CouponResponse;
import com.coupon.service.CouponService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/v1/coupons")
@AllArgsConstructor
public class CouponController implements CouponControllerApiDoc {

    private final CouponService couponService;

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CouponResponse create(@RequestBody @Valid CouponRequest couponRequest) {
        return couponService.create(couponRequest);
    }

    @Override
    @GetMapping(path = "{id}")
    @ResponseStatus(HttpStatus.OK)
    public CouponResponse getById(@PathVariable("id") String id) {
        return couponService.getById(id);
    }

    @Override
    @DeleteMapping(path = "{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") String id) {
        couponService.deleteById(id);
    }
}
