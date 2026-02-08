package com.saptarshi.cmdguru.clients;

import java.util.List;

public interface AIClient<T> {

    T buildAIClient();

    String processPrompt(String prompt);

}
