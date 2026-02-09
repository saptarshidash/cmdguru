package com.saptarshi.cmdguru;

import com.google.genai.Client;
import com.saptarshi.cmdguru.cache.CacheStore;
import com.saptarshi.cmdguru.cache.CmdGuruCacheImpl;
import com.saptarshi.cmdguru.clients.AIClient;
import com.saptarshi.cmdguru.clients.GoogleAI;
import com.saptarshi.cmdguru.config.ConfigManager;
import com.saptarshi.cmdguru.responses.CmdGuruResponse;
import com.saptarshi.cmdguru.service.CommandExecutionService;
import com.saptarshi.cmdguru.service.PromptExecutionService;
import com.saptarshi.cmdguru.utils.ApiKeyValidator;
import com.saptarshi.cmdguru.utils.PromptBuilder;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        CacheStore cacheStore = new CmdGuruCacheImpl("165.22.219.172", 6379);

        if (args.length == 1 && args[0].equalsIgnoreCase("configure")) {
            Configurator.run();
            return;
        }

        ApiKeyValidator.validateGoogleApiKey();

        boolean promptMode = List.of(args).contains("--prompt");

        AIClient<Client> aiClient = new GoogleAI(ConfigManager.getActiveModel());
        aiClient.buildAIClient();

        if (promptMode) {
            String userPrompt = String.join(" ", args)
                    .replace("--prompt", "")
                    .trim();

            PromptExecutionService promptService =
                    new PromptExecutionService(
                            cacheStore,
                            aiClient,
                            new PromptBuilder()
                    );

            CmdGuruResponse response =
                    promptService.execute(userPrompt);

            System.out.println(response.message());
            return;
        }

        List<String> input = List.of(args);
        boolean rawMode = input.contains("--raw");

        String userInput = resolveUserInput(args);
        if (StringUtils.isBlank(userInput)) {
            return;
        }

        String baseCommand = userInput.split("\\s+")[0];
        boolean isValidCommand = commandExists(baseCommand);

        CommandExecutionService service =
                new CommandExecutionService(
                        cacheStore,
                        aiClient,
                        new PromptBuilder()
                );

        CmdGuruResponse response =
                service.execute(userInput, rawMode, isValidCommand);

        print(response);
    }

    private static void print(CmdGuruResponse response) {
        if ("CACHE".equals(response.source())) {
            System.out.println("⚠ Safety Level: " + response.safety());
            System.out.println(
                    "\nℹ️ This is a generalized explanation. " +
                            "Run with --raw for a personalized explanation.\n"
            );
        }
        System.out.println(response.message());
    }

    private static String resolveUserInput(String[] args) throws Exception {
        if (args.length > 0) {
            return String.join(" ", args)
                    .replace("--raw", "")
                    .trim();
        } else if (System.console() == null) {
            return readStdin();
        } else {
            System.err.println("""
                Usage:
                  cmdguru "ls -al"
                  echo "ls -al" | cmdguru
                """);
            System.exit(1);
        }
        return null;
    }

    private static boolean commandExists(String command) {
        try {
            Process process = new ProcessBuilder(
                    "bash", "-lc", "command -v " + command
            ).redirectErrorStream(true).start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static String readStdin() throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br =
                     new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString().trim();
    }
}