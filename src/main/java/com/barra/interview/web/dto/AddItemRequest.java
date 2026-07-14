package com.barra.interview.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddItemRequest(
        @NotNull Long productId,
        @Positive int quantity
) {
}
