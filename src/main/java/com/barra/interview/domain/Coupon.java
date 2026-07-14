package com.barra.interview.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    private Long id;

    public String code;

    public double discountPercent;

    public int maxRedemptions;

    public int timesRedeemed;

    public Instant createdAt;

    public Instant expiresAt;

    public Coupon() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
