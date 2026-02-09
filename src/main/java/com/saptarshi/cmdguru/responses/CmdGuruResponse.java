package com.saptarshi.cmdguru.responses;

import com.saptarshi.cmdguru.models.SafetyLevel;

public record CmdGuruResponse(
        String source,   // CACHE or RAW_LLM or GENERIC_LLM
        SafetyLevel safety,
        String message
) {}
