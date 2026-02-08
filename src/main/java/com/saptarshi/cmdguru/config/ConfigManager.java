package com.saptarshi.cmdguru.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.nio.file.*;
import java.util.*;

public class ConfigManager {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static final List<String> DEFAULT_MODELS = List.of(
            "gemini-3-flash-preview",
            "gemini-3-pro-preview",
            "gemini-2.5-flash"
    );

    private static Path configPath() {
        return Paths.get(
                System.getProperty("user.home"),
                ".config",
                "cmdguru",
                "config.json"
        );
    }


    public static CmdGuruConfig load() {
        try {
            Path path = configPath();
            if (!Files.exists(path)) {
                return createDefaultConfig();
            }

            CmdGuruConfig config = MAPPER.readValue(path.toFile(), CmdGuruConfig.class);
            return normalize(config);

        } catch (Exception e) {
            return createDefaultConfig();
        }
    }

    public static void save(CmdGuruConfig config) {
        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            MAPPER.writeValue(path.toFile(), config);
        } catch (Exception ignored) {}
    }

    public static String getActiveModel() {
        CmdGuruConfig config = load();
        return config.models.stream()
                .filter(m -> m.enabled)
                .map(m -> m.name)
                .findFirst()
                .orElse(DEFAULT_MODELS.get(0));
    }

    public static List<String> getAllModels() {
        CmdGuruConfig config = load();
        List<String> models = new ArrayList<>();

        for (ModelConfig m : config.models) {
            models.add(m.name);
        }
        return models;
    }

    public static void activateModel(String modelName) {
        CmdGuruConfig config = load();

        boolean found = false;
        for (ModelConfig m : config.models) {
            if (m.name.equals(modelName)) {
                m.enabled = true;
                found = true;
            } else {
                m.enabled = false;
            }
        }

        if (!found) {
            config.models.add(new ModelConfig() {{
                name = modelName;
                enabled = true;
            }});
        }

        save(config);
    }


    private static CmdGuruConfig createDefaultConfig() {
        CmdGuruConfig cfg = new CmdGuruConfig();
        cfg.models = new ArrayList<>();

        for (int i = 0; i < DEFAULT_MODELS.size(); i++) {
            ModelConfig m = new ModelConfig();
            m.name = DEFAULT_MODELS.get(i);
            m.enabled = (i == 0);
            cfg.models.add(m);
        }

        save(cfg);
        return cfg;
    }


    private static CmdGuruConfig normalize(CmdGuruConfig cfg) {

        Set<String> seen = new LinkedHashSet<>();
        List<ModelConfig> merged = new ArrayList<>();

        for (String def : DEFAULT_MODELS) {
            seen.add(def);
            merged.add(new ModelConfig() {{
                name = def;
                enabled = false;
            }});
        }

        for (ModelConfig m : cfg.models) {
            if (seen.add(m.name)) {
                merged.add(m);
            }
        }

        cfg.models = merged;

        ModelConfig active = null;
        for (ModelConfig m : cfg.models) {
            if (m.enabled) {
                if (active == null) {
                    active = m;
                } else {
                    m.enabled = false;
                }
            }
        }

        if (active == null && !cfg.models.isEmpty()) {
            cfg.models.get(0).enabled = true;
        }

        save(cfg);
        return cfg;
    }
}
