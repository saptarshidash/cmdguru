package com.saptarshi.cmdguru.utils;

import java.util.Arrays;
import java.util.List;

public final class Tokenizer {

    private Tokenizer() {}

    public static List<String> tokenize(String input) {
        if (input == null || input.isBlank()) {
            return List.of();
        }
        return Arrays.stream(input.trim().split("\\s+"))
                .toList();
    }
}