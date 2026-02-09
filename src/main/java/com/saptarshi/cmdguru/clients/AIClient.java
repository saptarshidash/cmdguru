package com.saptarshi.cmdguru.clients;

import com.saptarshi.cmdguru.responses.LLMResponse;

import java.util.List;

public interface AIClient<T> {

    T buildAIClient();

    LLMResponse processPrompt(String prompt);

}
