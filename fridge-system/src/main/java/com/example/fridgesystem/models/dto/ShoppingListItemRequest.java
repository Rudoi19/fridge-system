package com.example.fridgesystem.models.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShoppingListItemRequest(
        @NotBlank @Size(max=160) String name,
        Double qty,
        @Size(max=16) String unit
) {}
