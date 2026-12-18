package com.kent.soundblocker;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SoundBlockerConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("soundblocker.properties");
    private static final Properties PROPS = new Properties();
    
    public static boolean enabled = true;
    public static final Set<String> blockedSounds = new HashSet<>();

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (var in = Files.newInputStream(CONFIG_PATH)) {
                PROPS.load(in);
            } catch (IOException e) { e.printStackTrace(); }
        }
        enabled = Boolean.parseBoolean(PROPS.getProperty("enabled", "true"));
        String sounds = PROPS.getProperty("blockedSounds", "");
        if (!sounds.isEmpty()) {
            blockedSounds.addAll(Arrays.asList(sounds.split(",")));
        }
    }

    public static void save() {
        PROPS.setProperty("enabled", String.valueOf(enabled));
        PROPS.setProperty("blockedSounds", String.join(",", blockedSounds));
        try (var out = Files.newOutputStream(CONFIG_PATH)) {
            PROPS.store(out, "Sound Blocker Config");
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static boolean isBlocked(String soundId) {
        return enabled && blockedSounds.contains(soundId);
    }
}