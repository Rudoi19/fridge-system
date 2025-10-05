package com.example.fridgesystem.models.dto;

import java.util.List;

public record RecipeSuggestionsResponse(
        String generatedForSlot,
        List<SuggestedRecipeDto> recipes
) {}
