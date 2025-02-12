package guro.spring.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import guro.spring.admin.entity.Coupon;

public interface CouponRepo extends JpaRepository<Coupon, Long> {
    
}
