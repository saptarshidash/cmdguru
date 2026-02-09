package com.saptarshi.cmdguru.utils;

import com.saptarshi.cmdguru.models.CanonicalCommand;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public class CacheKeyGen {

    private CacheKeyGen() {}

    public static String generate(CanonicalCommand cmd) {
        String raw = cmd.command()
                + "|" + cmd.flags()
                + "|" + cmd.argumentTypes()
                + "|" + cmd.safety();
        return sha256(raw);
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of()
                    .formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
