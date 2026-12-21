package dev.ticksync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen in config/ticksync.json. Der Trigger-Key liegt in der Minecraft-Tastenbelegung. */
public final class MacroConfig {
    static final Logger LOG = LoggerFactory.getLogger("ticksync");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;
    public String firstKey = "key.keyboard.4";
    public String lastKey = "key.keyboard.4";
    public int slot = 6;
    public boolean rightClick = false;
    public int delayMs = 1;
    public int lastDelayTicks = 1;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("ticksync.json");
    }

    static MacroConfig load() {
        MacroConfig config = null;
        if (Files.exists(file())) {
            try {
                config = GSON.fromJson(Files.readString(file()), MacroConfig.class);
            } catch (IOException | RuntimeException e) {
                LOG.warn("Konfiguration unlesbar, verwende Standardwerte", e);
            }
        }
        if (config == null) config = new MacroConfig();
        config.slot = Math.clamp(config.slot, 1, 9);
        config.delayMs = Math.clamp(config.delayMs, 0, 5);
        config.lastDelayTicks = Math.clamp(config.lastDelayTicks, 0, 5);
        if (config.firstKey == null) config.firstKey = "key.keyboard.4";
        if (config.lastKey == null) config.lastKey = "key.keyboard.4";
        return config;
    }

    void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException e) {
            LOG.warn("Konfiguration konnte nicht gespeichert werden", e);
        }
    }
}
