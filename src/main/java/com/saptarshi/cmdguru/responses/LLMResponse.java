package com.saptarshi.cmdguru.responses;

public class LLMResponse {
    private String response;
    private boolean isSuccess;

    public LLMResponse(String response, boolean isSuccess) {
        this.response = response;
        this.isSuccess = isSuccess;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public boolean isSuccess() {
        return isSuccess;
    }
}
