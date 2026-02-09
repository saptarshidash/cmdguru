package com.saptarshi.cmdguru.clients;

import com.google.genai.Client;
import com.google.genai.errors.ClientException;
import com.google.genai.errors.ServerException;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.ListModelsConfig;
import com.saptarshi.cmdguru.responses.LLMResponse;
import com.saptarshi.cmdguru.utils.Spinner;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

public class GoogleAI implements AIClient<Client> {

    private Client client;
    private String model;


    public GoogleAI(String model) {
        this.model = model;
    }

    @Override
    public Client buildAIClient() {
        client = new Client();
        return client;
    }

    @Override
    public LLMResponse processPrompt(String prompt) {
        Spinner spinner = new Spinner();
        try {
            spinner.start("🤔 Thinking");
            GenerateContentResponse response =
                    client.models.generateContent(
                            model,
                            prompt,
                            null);

            return new LLMResponse(response.text(), !StringUtils.isBlank(response.text()));
        } catch (Exception e) {
            return new LLMResponse(e.getMessage(), false);
        } finally {
            spinner.stop();
        }
    }



}
