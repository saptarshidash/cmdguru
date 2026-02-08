package com.saptarshi.cmdguru.clients;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.ListModelsConfig;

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
    public String processPrompt(String prompt) {
        GenerateContentResponse response =
                client.models.generateContent(
                        model,
                        prompt,
                        null);

        return response.text();
    }



}
