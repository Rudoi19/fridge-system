package com.example.fridgesystem.models.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ShoppingListDto(
        Long id,
        String title,
        LocalDateTime scheduledAt,
        LocalDateTime messageSentAt,
        List<ShoppingListItemDto> items
) {}
