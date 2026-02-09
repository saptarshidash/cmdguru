package com.saptarshi.cmdguru.utils;

import com.saptarshi.cmdguru.models.ArgType;

import java.util.Set;

public final class ArgumentClassifier {

    private static final Set<String> SYSTEM_PATH_PREFIXES =
            Set.of("/bin", "/etc", "/usr", "/var", "/lib", "/sbin");

    private ArgumentClassifier() {}

    public static ArgType classify(String token) {

        if ("/".equals(token)) return ArgType.ROOT_PATH;

        if (token.startsWith("/dev/")) return ArgType.DEVICE;

        for (String prefix : SYSTEM_PATH_PREFIXES) {
            if (token.equals(prefix) || token.startsWith(prefix + "/")) {
                return ArgType.SYSTEM_PATH;
            }
        }

        if (token.matches("\\d+")) return ArgType.NUMBER;

        if (token.contains("*") || token.contains("?")) return ArgType.GLOB;

        if (token.contains("/")) return ArgType.USER_PATH;

        if (token.contains(".")) return ArgType.FILE;

        return ArgType.UNKNOWN;
    }
}
