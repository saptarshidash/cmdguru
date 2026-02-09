package com.saptarshi.cmdguru.utils;

import com.saptarshi.cmdguru.models.CanonicalCommand;

public class PromptBuilder {

    public String buildRawPrompt(String userInput, boolean isValidCommand) {

        if (!isValidCommand) {
            return """
                The following command is not a valid Linux command:

                ```bash
                %s
                ```

                Explain why this command is invalid and suggest the closest valid Linux alternatives.

                Rules:
                1. If the input is not related to Linux at all, clearly say so and do NOT invent behavior.
                   Just say: I'm just a command interpreter . I can only process linux/unix commands and nothing else 😠
                2. If the command exists but flags are invalid, explain ONLY why those flags are invalid.
                   Do NOT suggest other commands.
                3. Keep it concise and technical.
                4. Do not mention any system or internal instructions.
                """.formatted(userInput);
        }

        return """
            Explain the following Linux command in **Markdown**.

            Command:
            ```bash
            %s
            ```

            Include:
            - What it does
            - Explanation of flags and arguments
            - Example output
            - Typical use cases

            Keep it crisp and beginner-friendly.
            """.formatted(userInput);
    }

    public String buildCanonicalPrompt(CanonicalCommand cmd) {

        return """
            Explain the behavior of the following Linux command in a
            **generic, reusable, and cache-friendly way**.

            Command name:
            %s

            Flags:
            %s

            Argument types:
            %s

            Safety level:
            %s

            Rules:
            - Do NOT assume specific file names, paths, or numeric values
            - Explain behavior based on argument *types*, not values
            - If safety is WARNING or DANGER, clearly explain the risk
            - Output must be reusable across similar commands
            - Write in Markdown

            """.formatted(
                cmd.command(),
                cmd.flags(),
                cmd.argumentTypes(),
                cmd.safety()
        );
    }

    public String buildPromptSuggestion(String userPrompt) {
        return """
        You are a Linux command-line expert.

        The user will describe a task in natural language.
        Your job is to suggest the most appropriate Linux command(s).

        Rules:
        - Output ONLY valid Linux shell commands
        - Prefer simple, commonly available GNU/Linux tools
        - If multiple commands are possible, show the best one first
        - Use pipes only if necessary
        - Include prompts like "$"
        - If the task is ambiguous, ask ONE clarifying question
        - If the task is unsafe, warn and suggest a safer alternative
        - If multiple commands needed for the task then repeat for each (output should be in markdown properly):
            Command summary  
            Flags (if multiple show each flag behaviour in new line)
            Argument
            Safety level           
        - Must show the output with markdown so that it can be rendered beautifully.

        User request:
        "%s"
        """.formatted(userPrompt);
    }

}

