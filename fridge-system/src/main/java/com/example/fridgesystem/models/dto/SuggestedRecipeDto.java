package com.example.fridgesystem.models.dto;

import com.example.fridgesystem.models.enums.MealType;
import java.util.List;

public record SuggestedRecipeDto(
        String title,
        MealType mealType,
        List<String> ingredients,
        List<String> steps,
        List<String> usesExpiring,
        String note
) {}
