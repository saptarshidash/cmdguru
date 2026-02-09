package com.saptarshi.cmdguru.service;

import com.google.genai.Client;
import com.saptarshi.cmdguru.cache.CacheStore;
import com.saptarshi.cmdguru.clients.AIClient;
import com.saptarshi.cmdguru.models.CanonicalCommand;
import com.saptarshi.cmdguru.responses.LLMResponse;
import com.saptarshi.cmdguru.utils.PromptBuilder;
import com.saptarshi.cmdguru.responses.CmdGuruResponse;
import com.saptarshi.cmdguru.utils.CacheKeyGen;
import com.saptarshi.cmdguru.utils.CommandGeneralizer;


public class CommandExecutionService {

    private final CacheStore cacheStore;
    private final AIClient<Client> aiClient;
    private final PromptBuilder promptBuilder;

    public CommandExecutionService(
            CacheStore cacheStore,
            AIClient<Client> aiClient,
            PromptBuilder promptBuilder
    ) {
        this.cacheStore = cacheStore;
        this.aiClient = aiClient;
        this.promptBuilder = promptBuilder;
    }

    public CmdGuruResponse execute(
            String userInput,
            boolean rawMode,
            boolean isValidCommand
    ) {

        if (!isValidCommand) {
            rawMode = true;
        }

        LLMResponse response;
        if (rawMode) {
            String rawPrompt =
                    promptBuilder.buildRawPrompt(userInput, isValidCommand);

            response = aiClient.processPrompt(rawPrompt);

            return new CmdGuruResponse(
                    "RAW_LLM",
                    null,
                    response.getResponse()
            );
        }


        CanonicalCommand canonical = CommandGeneralizer
                .canonicalize(userInput)
                .orElseThrow(() -> new RuntimeException("Invalid command"));

        String cacheKey = CacheKeyGen.generate(canonical);
        CmdGuruResponse cached = cacheStore.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        String canonicalPrompt =
                promptBuilder.buildCanonicalPrompt(canonical);

        response = aiClient.processPrompt(canonicalPrompt);

        CmdGuruResponse finalResponse = new CmdGuruResponse(
                "CACHE",
                canonical.safety(),
                response.getResponse()
        );

        if(response.isSuccess())
            cacheStore.put(cacheKey, finalResponse);

        return finalResponse;
    }
}
