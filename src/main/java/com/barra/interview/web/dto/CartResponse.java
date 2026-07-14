package com.barra.interview.web.dto;

import com.barra.interview.domain.Cart;
import com.barra.interview.domain.CartStatus;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long id,
        CartStatus status,
        List<CartItemResponse> items,
        BigDecimal total,
        Double discountedTotal
) {

    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(CartItemResponse::from)
                .toList();
        return new CartResponse(cart.getId(), cart.getStatus(), items, cart.getTotal(), cart.getDiscountedTotal());
    }
}
