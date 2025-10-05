package com.example.fridgesystem.models.dto;

import java.time.LocalDate;

public record InventoryItemDto(
        Long id,
        String productName,
        LocalDate expiresAt
) {}
