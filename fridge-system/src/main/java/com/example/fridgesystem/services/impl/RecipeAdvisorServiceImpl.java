package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.models.InventoryItem;
import com.example.fridgesystem.models.UserProfile;
import com.example.fridgesystem.models.Users;
import com.example.fridgesystem.models.dto.RecipeSuggestionsResponse;
import com.example.fridgesystem.models.dto.SuggestedRecipeDto;
import com.example.fridgesystem.models.enums.MealType;
import com.example.fridgesystem.repos.InventoryItemRepository;
import com.example.fridgesystem.repos.UserProfileRepository;
import com.example.fridgesystem.repos.UserRepository;
import com.example.fridgesystem.services.RecipeAdvisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecipeAdvisorServiceImpl implements RecipeAdvisorService {

    private final WebClient openAIWebClient;
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final InventoryItemRepository inventory;

    @Value("${openai.model:gpt-4.1-mini}")
    private String model;

    @Value("${openai.systemPrompt:}")
    private String systemPrompt;

    private static final ZoneId KYIV = ZoneId.of("Europe/Kyiv");

    @Override
    public RecipeSuggestionsResponse suggestForCurrentMoment(Long userId, int ignoreLimit) {
        Users u = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "user_not_found"));
        UserProfile p = profiles.findById(userId).orElse(null);

        MealType slot = resolveMealSlot(LocalTime.now(KYIV));

        var items = inventory.findByUser_IdOrderByCreatedAtDesc(userId);
        LocalDate today = LocalDate.now(KYIV);
        LocalDate soon = today.plusDays(3);

        List<String> pantry = items.stream()
                .map(i -> i.getProductName() == null ? "" : i.getProductName().trim())
                .filter(s -> !s.isBlank())
                .distinct()
                .limit(40)
                .toList();

        List<String> expiringSoon = items.stream()
                .filter(i -> i.getExpiresAt() != null &&
                        !i.getExpiresAt().isBefore(today) &&
                        !i.getExpiresAt().isAfter(soon))
                .map(i -> i.getProductName() == null ? "" : i.getProductName().trim())
                .filter(s -> !s.isBlank())
                .distinct()
                .limit(12)
                .toList();

        if (pantry.isEmpty() && expiringSoon.isEmpty()) {
            return new RecipeSuggestionsResponse(slot.name().toLowerCase(Locale.ROOT), List.of());
        }

        String sys = (systemPrompt != null && !systemPrompt.isBlank())
                ? systemPrompt
                : "Ти кулінарний помічник. Відповідай українською, стисло і практично.";

        String userText = new StringBuilder()
                .append("Зроби один простий рецепт для ").append(slot.name().toLowerCase(Locale.ROOT)).append(". ")
                .append("За можливості використай продукти, що швидко псуються. ")
                .append("Інгредієнти, які є під рукою: ").append(String.join(", ", pantry)).append(". ")
                .append(expiringSoon.isEmpty() ? "" : "Пріоритетні (швидко псуються): " + String.join(", ", expiringSoon) + ". ")
                .append("Дай назву страви, короткий список інгредієнтів і кілька кроків приготування.")
                .toString();

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", (model == null || model.isBlank()) ? "gpt-4.1-mini" : model);
        payload.put("temperature", 0.4);
        payload.put("max_tokens", 400);
        payload.put("messages", List.of(
                Map.of("role", "system", "content", sys),
                Map.of("role", "user", "content", userText)
        ));

        Map<?, ?> resp = openAIWebClient.post()
                .uri("/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .onErrorResume(ex -> Mono.error(new IllegalStateException("OpenAI transport error: " + ex.getMessage(), ex)))
                .block();

        String answer = extractContent(resp);
        if (answer == null || answer.isBlank()) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "llm_empty_content");
        }

        String title = deriveTitle(answer);
        SuggestedRecipeDto dto = new SuggestedRecipeDto(
                title,
                slot,
                List.of(),
                List.of(),
                expiringSoon,
                answer.trim()
        );

        return new RecipeSuggestionsResponse(slot.name().toLowerCase(Locale.ROOT), List.of(dto));
    }

    private MealType resolveMealSlot(LocalTime now) {
        int h = now.getHour();
        if (h >= 5 && h <= 10) return MealType.BREAKFAST;
        if (h >= 11 && h <= 15) return MealType.LUNCH;
        if (h >= 16 && h <= 21) return MealType.DINNER;
        return MealType.BREAKFAST;
    }

    private static String extractContent(Map<?, ?> resp) {
        if (resp == null) return null;
        Object choicesObj = resp.get("choices");
        if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) return null;
        Object first = choices.get(0);
        if (!(first instanceof Map<?, ?> m)) return null;
        Object msg = m.get("message");
        if (!(msg instanceof Map<?, ?> mm)) return null;
        Object content = mm.get("content");
        return (content instanceof String s) ? s : null;
    }

    private static String deriveTitle(String text) {
        if (text == null) return "Рецепт";
        for (String line : text.split("\\R")) {
            String s = line.trim();
            if (s.isEmpty()) continue;
            // прибираємо можливі префікси
            s = s.replaceFirst("^(Рецепт|Назва|Страва)[:：]\\s*", "");
            if (s.length() > 80) s = s.substring(0, 80) + "…";
            return s;
        }
        return "Рецепт";
    }
}