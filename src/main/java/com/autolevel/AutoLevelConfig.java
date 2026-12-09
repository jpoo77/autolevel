package com.autolevel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Configuración guardada en config/autolevel.json */
public class AutoLevelConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autolevel.json");

    /** Interruptor global del sistema (solo ops lo cambian con /autolevel server on|off). */
    public boolean enabled = true;
    /** Cada cuántos segundos se reparte experiencia. */
    public int intervalSeconds = 60;
    /** Experiencia (XP de Cobblemon) que recibe CADA Pokémon en cada intervalo. */
    public int xpPerInterval = 100;
    /** Aplicar a los Pokémon del equipo (party). */
    public boolean applyToParty = true;
    /** Aplicar a los Pokémon guardados en el PC. */
    public boolean applyToPC = true;
    /** UUID de jugadores que desactivaron el sistema para sí mismos (/autolevel off). */
    public List<String> disabledPlayers = new ArrayList<>();

    public static AutoLevelConfig load() {
        AutoLevelConfig cfg = null;
        try {
            if (Files.exists(FILE)) {
                cfg = GSON.fromJson(Files.readString(FILE), AutoLevelConfig.class);
            }
        } catch (Exception e) {
            AutoLevelMod.LOGGER.error("[AutoLevel] No se pudo leer la config, uso valores por defecto", e);
        }
        if (cfg == null) cfg = new AutoLevelConfig();
        if (cfg.disabledPlayers == null) cfg.disabledPlayers = new ArrayList<>();
        if (cfg.intervalSeconds < 1) cfg.intervalSeconds = 1;
        if (cfg.xpPerInterval < 0) cfg.xpPerInterval = 0;
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            AutoLevelMod.LOGGER.error("[AutoLevel] No se pudo guardar la config", e);
        }
    }
}
