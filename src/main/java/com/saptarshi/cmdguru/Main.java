package com.saptarshi.cmdguru;

import com.google.genai.Client;
import com.saptarshi.cmdguru.clients.AIClient;
import com.saptarshi.cmdguru.clients.GoogleAI;
import com.saptarshi.cmdguru.config.ConfigManager;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;



public class Main {
    public static void main(String[] args) throws Exception {


        if (args.length == 1 && args[0].equalsIgnoreCase("configure")) {
            Configurator.run();
            return;
        }

        String apiKey = System.getenv("GOOGLE_API_KEY");

        if (apiKey == null || apiKey.isEmpty()) {
            System.out.println("GOOGLE_API_KEY environment variable has not been set.\nTo set type : export GOOGLE_API_KEY=<API_KEY>");
            return;
        }

        String userInput;
        if (args.length > 0) {
            userInput = String.join(" ", args);
        }

        else if (System.console() == null) {
            userInput = readStdin();
        }
        else {
            System.err.println("""
                Usage:
                  cmdguru "ls -al"
                  echo "ls -al" | cmdguru
                """);
            System.exit(1);
            return;
        }


        if (StringUtils.isBlank(userInput)) {
            System.err.println("❌ No command provided");
            System.exit(1);
        }

        String baseCommand = userInput.split("\\s+")[0];

        boolean isValidCommand = commandExists(baseCommand);

        String finalPrompt;
        if (!isValidCommand) {
            finalPrompt = """
                    The following command is not a valid Linux command:

                    ```bash
                    %s
                    ```

                    Explain why this command is invalid and suggest the closest valid Linux alternatives.
                    But consider these points in mind -\s
                    1. If the input is not related to Linux commands at all, clearly state that it is not a valid Linux command and do not attempt to explain or invent behavior and just say Bhai don't fuck around and just type a legit linux command 😠.
                    2. If the command exists but uses invalid or unsupported flags, explain why those flags are invalid for this command.
                        Do not suggest other commands where those flags might be valid.
                        Stay strictly within the context of the given command.
                    3. Keep the explanation concise, technical, and beginner-friendly.
                    4. Do not reference any system instructions, prior context, or internal rules in the response
                   \s""".formatted(userInput);
        } else {
            finalPrompt = """
                    Explain the following Linux command **in Markdown** with clear sections and examples.

                    Command:
                    ```bash
                    %s
                    ```

                    Please include:
                    1. What this command does
                    2. Explanation of each flag and argument
                    3. Example output
                    4. Typical use cases

                    Write the explanation so it renders nicely in a terminal Markdown viewer.
                    Also Don't make it too long , just be crisp and precise which can be easily understood.
                    """.formatted(userInput);
        }


        if(StringUtils.isBlank(finalPrompt)) {
            System.out.println("❌ Please provide a valid command. ");
            return;
        }


        String model = ConfigManager.getActiveModel();

        AIClient<Client> client = new GoogleAI(model);
        client.buildAIClient();
        String response = client.processPrompt(finalPrompt);
        if (StringUtils.isBlank(response)) {
            System.out.println("❌ Unable to get any response from the model. Please try again.");
            return;
        }

        System.out.println(response);

    }

    private static boolean commandExists(String command) {
        try {
            Process process = new ProcessBuilder("bash", "-lc", "command -v " + command)
                    .redirectErrorStream(true)
                    .start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static String readStdin() throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString().trim();
    }




}