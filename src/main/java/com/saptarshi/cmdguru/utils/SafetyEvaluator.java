package com.saptarshi.cmdguru.utils;

import com.saptarshi.cmdguru.models.ArgType;
import com.saptarshi.cmdguru.models.SafetyLevel;

import java.util.List;

public final class SafetyEvaluator {

    private SafetyEvaluator() {}

    public static SafetyLevel evaluate(List<String> flags, List<ArgType> args) {

        boolean recursive = flags.contains("-R") || flags.contains("-r");
        boolean hasRoot = args.contains(ArgType.ROOT_PATH);
        boolean hasSystem = args.contains(ArgType.SYSTEM_PATH);
        boolean hasDevice = args.contains(ArgType.DEVICE);

        // add more rules later if needed
        if (hasDevice) return SafetyLevel.DANGER;
        if (recursive && hasRoot) return SafetyLevel.DANGER;
        if (recursive && hasSystem) return SafetyLevel.WARNING;

        return SafetyLevel.NORMAL;
    }
}
