package com.example.fridgesystem.services.impl;

import com.example.fridgesystem.services.LlmClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class OpenAiChatClient implements LlmClient {

    private final WebClient client;
    private final String model;

    public OpenAiChatClient(WebClient openAIWebClient,
                            @Value("${openai.model:gpt-4o-mini}") String model) {
        this.client = openAIWebClient;
        this.model = model;
    }

    public String completeJson(String systemPrompt, String userPrompt) {
        Map<String, Object> body = Map.of(
                "model", model,
                "response_format", Map.of("type", "json_object"),
                "temperature", 0.6,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        Map<?, ?> resp = client.post()
                .uri("/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchangeToMono(r -> {
                    if (r.statusCode().is2xxSuccessful()) return r.bodyToMono(Map.class);
                    return r.bodyToMono(String.class).flatMap(b -> {
                        String retryAfter = r.headers().asHttpHeaders().getFirst("retry-after");
                        return reactor.core.publisher.Mono.error(
                                new IllegalStateException("OpenAI error " + r.statusCode() + ": " + b +
                                        (retryAfter != null ? " (retry-after="+retryAfter+")" : "")));
                    });
                })
                .retryWhen(reactor.util.retry.Retry.backoff(3, java.time.Duration.ofSeconds(1))
                        .filter(ex -> isRateLimit(ex)) // см. функцию ниже
                        .onRetryExhaustedThrow((spec, sig) -> sig.failure()))
                .block();

        var choices = (java.util.List<java.util.Map<String, Object>>) resp.get("choices");
        if (choices == null || choices.isEmpty()) throw new IllegalStateException("LLM: empty choices");
        var msg = (java.util.Map<String, Object>) choices.get(0).get("message");
        String content = (String) msg.get("content");
        if (content == null || content.isBlank()) throw new IllegalStateException("LLM: empty content");
        return content;
    }

    private boolean isRateLimit(Throwable ex) {
        String s = String.valueOf(ex.getMessage()).toLowerCase();
        return s.contains("\"code\":\"rate_limit") || s.contains("rate limit");
    }
}
