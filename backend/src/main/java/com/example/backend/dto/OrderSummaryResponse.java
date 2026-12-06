package com.example.backend.dto;

import java.time.LocalDateTime;

public record OrderSummaryResponse(
        Long orderId,
        Integer totalPrice,
        String status,
        LocalDateTime orderedAt
) {
}
