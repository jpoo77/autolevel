package com.autolevel;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokemon.experience.SidemodExperienceSource;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class AutoLevelMod implements ModInitializer {
    public static final String MOD_ID = "autolevel";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static AutoLevelConfig config;
    private static final SidemodExperienceSource SOURCE = new SidemodExperienceSource(MOD_ID);
    private int tickCounter = 0;

    @Override
    public void onInitialize() {
        config = AutoLevelConfig.load();
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> AutoLevelCommand.register(dispatcher));
        LOGGER.info("[AutoLevel] Cargado: {} XP cada {} s por Pokémon", config.xpPerInterval, config.intervalSeconds);
    }

    private void onServerTick(MinecraftServer server) {
        if (!config.enabled) return;
        tickCounter++;
        if (tickCounter < config.intervalSeconds * 20) return;
        tickCounter = 0;

        for (ServerPlayer player : new ArrayList<>(server.getPlayerList().getPlayers())) {
            if (config.disabledPlayers.contains(player.getUUID().toString())) continue;
            try {
                grantExperience(player);
            } catch (Throwable t) {
                // Nunca tumbar el servidor por un error de este mod
                LOGGER.error("[AutoLevel] Error dando experiencia a {}", player.getGameProfile().getName(), t);
            }
        }
    }

    /** Solo recorre el party y el PC del propio jugador: nunca entidades salvajes ni de otros jugadores. */
    private void grantExperience(ServerPlayer player) {
        if (config.xpPerInterval <= 0) return;
        List<Pokemon> targets = new ArrayList<>();
        if (config.applyToParty) {
            for (Pokemon p : Cobblemon.INSTANCE.getStorage().getParty(player)) targets.add(p);
        }
        if (config.applyToPC) {
            for (Pokemon p : Cobblemon.INSTANCE.getStorage().getPC(player)) targets.add(p);
        }
        // Se copia a una lista antes de dar XP por si una subida de nivel modifica el almacenamiento
        for (Pokemon pokemon : targets) {
            // addExperienceWithPlayer respeta el nivel máximo y dispara nuevos movimientos / evoluciones de forma normal
            pokemon.addExperienceWithPlayer(player, SOURCE, config.xpPerInterval);
        }
    }
}
