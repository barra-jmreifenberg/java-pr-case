package com.barra.interview.web.dto;

import jakarta.validation.constraints.Positive;

public record UpdateItemRequest(
        @Positive int quantity
) {
}
