package com.crystalmacro;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    boolean enabled = false, holdMode = true, autoPlace = true, autoBreak = true;\n    boolean allowAllServers = true;
    int placeDelay = 2, breakDelay = 2;
    float stopHealth = 8;
    List<String> allowedServers = new ArrayList<>();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("crystalmacro.json");
    }

    static Config load() {
        Config c = null;
        try {
            if (Files.exists(path())) c = new GsonBuilder().create().fromJson(Files.readString(path()), Config.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("Crystal Macro: config not loaded: " + e);
        }
        if (c == null) c = new Config();
        if (c.allowedServers == null) c.allowedServers = new ArrayList<>();
        c.placeDelay = Math.clamp(c.placeDelay, 1, 20);
        c.breakDelay = Math.clamp(c.breakDelay, 1, 20);
        return c;
    }

    void save() {
        try {
            Files.writeString(path(), new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (IOException e) {
            System.err.println("Crystal Macro: config not saved: " + e);
        }
    }
}
