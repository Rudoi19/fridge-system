package com.example.fridgesystem.models.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public record ShoppingListCreateRequest(
        @Size(max=160)
        String title,
        List<ShoppingListItemRequest> items,
        LocalDateTime scheduledAt
) {}
