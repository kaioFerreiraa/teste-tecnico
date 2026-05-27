package com.coupon.entity;

import com.coupon.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@SQLRestriction("deleted = false")
public class Coupon {

    @Id
    private UUID id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private LocalDateTime expirationDate;

    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private boolean published;

    @Column(nullable = false)
    private boolean redeemed;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean deleted;

    @PrePersist
    private void setCreatedAt() {
        createdAt = LocalDateTime.now();
    }

    public void deleteCoupon() {
        deleted = true;
    }

    private static Coupon create(
            String code,
            String description,
            BigDecimal discountValue,
            LocalDateTime expirationDate,
            boolean published
    ) {
        String sanitizedCode = code.replaceAll("[^a-zA-Z0-9]", "");

        validateDiscountValue(discountValue);
        validateExpirationDate(expirationDate);
        validateCode(sanitizedCode);

        Coupon coupon = new Coupon();

        coupon.id = UUID.randomUUID();
        coupon.code = sanitizedCode;
        coupon.description = description;
        coupon.discountValue = discountValue;
        coupon.expirationDate = expirationDate;
        coupon.status = Status.ACTIVE;
        coupon.published = published;
        coupon.redeemed = false;

        return coupon;
    }

    private static void validateDiscountValue(BigDecimal discountValue) {
        if (discountValue.compareTo(BigDecimal.valueOf(0.5)) < 0)
            throw new BusinessException("Discount value must be >= 0.5");
    }

    private static void validateExpirationDate(LocalDateTime expirationDate) {
        if (expirationDate.isBefore(LocalDateTime.now()))
            throw new BusinessException("Expiration date cannot be in the past");
    }

    private static void validateCode(String code) {
        if (code.length() != 6)
            throw new BusinessException("The code must contain 6 alphanumeric characters");
    }

    public interface CodeStep {
        DescriptionStep code(String code);
    }

    public interface DescriptionStep {
        DiscountValueStep description(String description);
    }

    public interface DiscountValueStep {
        ExpirationDateStep discountValue(BigDecimal discountValue);
    }

    public interface ExpirationDateStep {
        PublishedStep expirationDate(LocalDateTime expirationDate);
    }

    public interface PublishedStep {
        BuildStep published(boolean published);
    }

    public interface BuildStep {
        Coupon build();
    }

    public static CodeStep builder() {
        return code -> description -> discountValue -> expirationDate -> published -> () ->
                create(code, description, discountValue, expirationDate, published);
    }
}