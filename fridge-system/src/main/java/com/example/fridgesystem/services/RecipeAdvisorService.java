package com.example.fridgesystem.services;

import com.example.fridgesystem.models.dto.RecipeSuggestionsResponse;

public interface RecipeAdvisorService {
    RecipeSuggestionsResponse suggestForCurrentMoment(Long userId, int limit);
}
