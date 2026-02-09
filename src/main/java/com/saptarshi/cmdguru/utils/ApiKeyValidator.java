package com.saptarshi.cmdguru.utils;


public final class ApiKeyValidator {

    private ApiKeyValidator() {}

    public static void validateGoogleApiKey() {
        String apiKey = System.getenv("GOOGLE_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("""
                ❌ GOOGLE_API_KEY environment variable is not set.

                To set it:
                  export GOOGLE_API_KEY=<YOUR_API_KEY>

                cmdguru requires this key to talk to the LLM.
                """);
            System.exit(1);
        }
    }
}

