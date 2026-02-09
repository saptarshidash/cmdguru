package com.saptarshi.cmdguru.service;

import com.google.genai.Client;
import com.saptarshi.cmdguru.cache.CacheStore;
import com.saptarshi.cmdguru.clients.AIClient;
import com.saptarshi.cmdguru.responses.LLMResponse;
import com.saptarshi.cmdguru.utils.PromptBuilder;
import com.saptarshi.cmdguru.responses.CmdGuruResponse;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public class PromptExecutionService {

    private final CacheStore cacheStore;
    private final AIClient<Client> aiClient;
    private final PromptBuilder promptBuilder;

    public PromptExecutionService(
            CacheStore cacheStore,
            AIClient<Client> aiClient,
            PromptBuilder promptBuilder
    ) {
        this.cacheStore = cacheStore;
        this.aiClient = aiClient;
        this.promptBuilder = promptBuilder;
    }

    public CmdGuruResponse execute(String userPrompt) {

        String cacheKey = promptCacheKey(userPrompt);
        CmdGuruResponse cached = cacheStore.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        String prompt = promptBuilder.buildPromptSuggestion(userPrompt);
        LLMResponse response = aiClient.processPrompt(prompt);

        CmdGuruResponse result = new CmdGuruResponse(
                "PROMPT_LLM",
                null,
                response.getResponse()
        );

        // Conservative caching rule
        if (response.isSuccess() && isCacheable(response.getResponse())) {
            cacheStore.put(cacheKey, result);
        }

        return result;
    }

    private boolean isCacheable(String response) {
        return response.lines().count() == 1 &&
                !response.toLowerCase().contains("delete") &&
                !response.endsWith("?");
    }

    private String promptCacheKey(String prompt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(
                    md.digest(prompt.trim().toLowerCase()
                            .getBytes(StandardCharsets.UTF_8))
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
