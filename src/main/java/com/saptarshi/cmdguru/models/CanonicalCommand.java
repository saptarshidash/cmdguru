package com.saptarshi.cmdguru.models;

import java.util.List;

public record CanonicalCommand(
        String command,
        List<String> flags,
        List<ArgType> argumentTypes,
        SafetyLevel safety
) {}
