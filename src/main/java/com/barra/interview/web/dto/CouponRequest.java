package com.barra.interview.web.dto;

public record CouponRequest(
        String code,
        double discountPercent,
        int maxRedemptions
) {
}
