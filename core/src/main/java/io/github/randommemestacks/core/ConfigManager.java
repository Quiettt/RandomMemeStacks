package io.github.randommemestacks.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Loads, saves, and hot-reloads config/random_meme_stacks.json across all loaders and versions.
 */
public final class ConfigManager {
    public static final String CONFIG_FILE_NAME = "random_meme_stacks.json";
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static volatile Path configPath;
    private static volatile RandomStackConfig current = new RandomStackConfig();
    private static volatile Consumer<String> logger = System.out::println;

    private ConfigManager() {
    }

    public static void setLogger(Consumer<String> logConsumer) {
        if (logConsumer != null) {
            logger = logConsumer;
        }
    }

    public static synchronized RandomStackConfig init(Path configDirectory) {
        Objects.requireNonNull(configDirectory, "configDirectory");
        configPath = configDirectory.resolve(CONFIG_FILE_NAME);
        return reload();
    }

    public static RandomStackConfig get() {
        return current;
    }

    public static Path getConfigPath() {
        return configPath;
    }

    public static synchronized RandomStackConfig reload() {
        if (configPath == null) {
            current.sanitize();
            return current;
        }
        try {
            if (Files.exists(configPath)) {
                String json = Files.readString(configPath, StandardCharsets.UTF_8);
                RandomStackConfig loaded = GSON.fromJson(json, RandomStackConfig.class);
                if (loaded == null) {
                    loaded = new RandomStackConfig();
                }
                loaded.sanitize();
                current = loaded;
                // Re-write cleanly so newly added config fields appear for the user
                save();
                logger.accept("[RandomMemeStacks] Loaded config from " + configPath + " (" + current.memeNumbers.size() + " meme numbers)");
            } else {
                RandomStackConfig defaults = new RandomStackConfig();
                defaults.sanitize();
                current = defaults;
                save();
                logger.accept("[RandomMemeStacks] Created default config at " + configPath);
            }
        } catch (IOException | JsonParseException ex) {
            logger.accept("[RandomMemeStacks] Failed to load config (" + ex.getMessage() + "), keeping safe defaults");
            RandomStackConfig fallback = new RandomStackConfig();
            fallback.sanitize();
            current = fallback;
        }
        return current;
    }

    public static synchronized boolean save() {
        if (configPath == null) {
            return false;
        }
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            current.sanitize();
            Files.writeString(configPath, GSON.toJson(current), StandardCharsets.UTF_8);
            return true;
        } catch (IOException ex) {
            logger.accept("[RandomMemeStacks] Failed to save config: " + ex.getMessage());
            return false;
        }
    }

    public static String toJson(RandomStackConfig cfg) {
        return GSON.toJson(cfg);
    }

    public static RandomStackConfig fromJson(String json) {
        RandomStackConfig cfg = GSON.fromJson(json, RandomStackConfig.class);
        if (cfg == null) {
            cfg = new RandomStackConfig();
        }
        cfg.sanitize();
        return cfg;
    }
}
