package com.example.fridgesystem.services;

public interface LlmClient {
    String completeJson(String systemPrompt, String userPrompt);
}
