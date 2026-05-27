package com.coupon.controller;

import com.coupon.controller.request.CouponRequest;
import com.coupon.entity.Coupon;
import com.coupon.repository.CouponRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CouponIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CouponRepository couponRepository;

    @BeforeEach
    void cleanUp() {
        couponRepository.deleteAll();
    }

    @Test
    void shouldCreateCoupon() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest("ABD-125"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.code").value("ABD125"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.redeemed").value(false));
    }

    @Test
    void shouldSanitizeCodeOnCreate() throws Exception {
        var request = new CouponRequest(
                "ABD-123", "desc", BigDecimal.valueOf(1.0),
                LocalDateTime.now().plusDays(1), false
        );

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("ABD123"));
    }

    @Test
    void shouldReturn400WhenDiscountInvalid() throws Exception {
        var request = new CouponRequest(
                "ABE123", "desc", BigDecimal.valueOf(0.4),
                LocalDateTime.now().plusDays(1), false
        );

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenExpirationInPast() throws Exception {
        var request = new CouponRequest(
                "ABF123", "desc", BigDecimal.valueOf(1.0),
                LocalDateTime.now().minusDays(1), false
        );

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCodeInvalidLength() throws Exception {
        var request = new CouponRequest(
                "AB@#1", "desc", BigDecimal.valueOf(1.0),
                LocalDateTime.now().plusDays(1), false
        );

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn409WhenCodeDuplicated() throws Exception {
        String body = objectMapper.writeValueAsString(validRequest("ABD-126"));

        mockMvc.perform(post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnCouponById() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest("ABD-127"))))
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(responseBody).get("id").asText();

        mockMvc.perform(get("/api/v1/coupons/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.code").value("ABD127"));
    }

    @Test
    void shouldReturn404WhenCouponNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/coupons/" + java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSoftDeleteCoupon() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest("ABD-128"))))
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(responseBody).get("id").asText();

        mockMvc.perform(delete("/api/v1/coupons/" + id))
                .andExpect(status().isNoContent());

        Coupon deleted = couponRepository.findByIdIgnoringFilter(UUID.fromString(id)).stream()
                .filter(c -> c.getId().toString().equals(id))
                .findFirst()
                .orElseThrow();

        org.junit.jupiter.api.Assertions.assertTrue(deleted.isDeleted());
    }

    @Test
    void shouldReturn404OnGetAfterDelete() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest("ABD-129"))))
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(responseBody).get("id").asText();

        mockMvc.perform(delete("/api/v1/coupons/" + id));

        mockMvc.perform(get("/api/v1/coupons/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistent() throws Exception {
        mockMvc.perform(delete("/api/v1/coupons/" + java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    private CouponRequest validRequest(String code) {
        return new CouponRequest(
                code,
                "test coupon",
                BigDecimal.valueOf(10.0),
                LocalDateTime.now().plusDays(5),
                false
        );
    }
}
