package com.saptarshi.cmdguru.utils;

import com.saptarshi.cmdguru.models.ArgType;
import com.saptarshi.cmdguru.models.CanonicalCommand;
import com.saptarshi.cmdguru.models.SafetyLevel;

import java.util.List;
import java.util.Optional;

public class CommandGeneralizer {

    public static Optional<CanonicalCommand> canonicalize(String input) {

        List<String> tokens = Tokenizer.tokenize(input);
        if (tokens.isEmpty()) return Optional.empty();

        String command = tokens.getFirst().toLowerCase();

        List<String> flags = FlagExtractor.extract(tokens);

        List<ArgType> argTypes = tokens.stream()
                .skip(1)
                .filter(t -> !t.startsWith("-"))
                .map(ArgumentClassifier::classify)
                .toList();

        SafetyLevel safety = SafetyEvaluator.evaluate(flags, argTypes);

        return Optional.of(
                new CanonicalCommand(command, flags, argTypes, safety)
        );
    }
}
