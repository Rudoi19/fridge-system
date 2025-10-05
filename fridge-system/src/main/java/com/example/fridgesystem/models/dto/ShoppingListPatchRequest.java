package com.example.fridgesystem.models.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ShoppingListPatchRequest(
        String title,
        List<ShoppingListItemRequest> items,
        LocalDateTime scheduledAt
) {}
