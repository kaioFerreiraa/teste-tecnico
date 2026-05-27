package com.coupon.repository;

import com.coupon.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CouponRepository extends JpaRepository<Coupon, UUID> {

    @Query(value = "SELECT * FROM coupon WHERE id = :id", nativeQuery = true)
    Optional<Coupon> findByIdIgnoringFilter(@Param("id") UUID id);
}
