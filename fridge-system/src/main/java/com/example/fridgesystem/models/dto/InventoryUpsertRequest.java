package com.example.fridgesystem.models.dto;

import io.swagger.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InventoryUpsertRequest(
        @Schema(example = "Молоко 2.5%")
        @NotBlank @Size(max = 160) String productName,

        @Schema(example = "2025-10-07", description = "Опційно. Якщо не вказано — без дати")
        LocalDate expiresAt
) {}
