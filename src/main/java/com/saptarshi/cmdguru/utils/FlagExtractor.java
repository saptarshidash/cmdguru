package com.saptarshi.cmdguru.utils;


import java.util.ArrayList;
import java.util.List;

public final class FlagExtractor {

    private FlagExtractor() {}

    public static List<String> extract(List<String> tokens) {
        List<String> flags = new ArrayList<>();

        for (int i = 1; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (!token.startsWith("-")) break;

            // Expand combined flags (-rf)
            if (!token.startsWith("--") && token.length() > 2) {
                for (char c : token.substring(1).toCharArray()) {
                    flags.add("-" + c);
                }
            } else {
                flags.add(token);
            }
        }

        return flags.stream()
                .distinct()
                .sorted()
                .toList();
    }
}
