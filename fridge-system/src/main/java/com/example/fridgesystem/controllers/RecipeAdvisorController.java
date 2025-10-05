package com.example.fridgesystem.controllers;

import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.dto.RecipeSuggestionsResponse;
import com.example.fridgesystem.services.RecipeAdvisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/recipes")
public class RecipeAdvisorController {

    private final RecipeAdvisorService advisor;

    @GetMapping("/suggest")
    public ResponseEntity<RecipeSuggestionsResponse> suggest(@AuthenticationPrincipal Users me,
                                                             @RequestParam(defaultValue = "1") int limit) {
        if (limit <= 0 || limit > 5) limit = 1;
        return ResponseEntity.ok(advisor.suggestForCurrentMoment(me.getId(), limit));
    }
}