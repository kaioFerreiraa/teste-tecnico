package com.coupon.controller.apidoc;

import com.coupon.controller.request.CouponRequest;
import com.coupon.controller.response.CouponResponse;
import com.coupon.exception.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Coupons", description = "Endpoints for managing discount coupons")
public interface CouponControllerApiDoc {

    @Operation(summary = "Create a new coupon", description = "Registers a new coupon in the system with validation rules")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Coupon created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error or invalid state",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Coupon code already exists",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    CouponResponse create(CouponRequest couponRequest);

    @Operation(summary = "Get coupon by ID", description = "Returns the details of a specific coupon")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coupon found"),
            @ApiResponse(responseCode = "404", description = "Coupon not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    CouponResponse getById(String id);

    @Operation(summary = "Delete coupon by ID", description = "Removes a coupon from the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Coupon deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Coupon not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    void deleteById(String id);
}
