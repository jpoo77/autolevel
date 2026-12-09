package com.autolevel;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class AutoLevelCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("autolevel")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("on").executes(ctx -> setSelf(ctx.getSource(), true)))
                .then(Commands.literal("off").executes(ctx -> setSelf(ctx.getSource(), false)))
                .then(Commands.literal("reload").requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            AutoLevelMod.config = AutoLevelConfig.load();
                            ctx.getSource().sendSuccess(() -> Component.literal("[AutoLevel] Config recargada."), true);
                            return 1;
                        }))
                .then(Commands.literal("server").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("on").executes(ctx -> setServer(ctx.getSource(), true)))
                        .then(Commands.literal("off").executes(ctx -> setServer(ctx.getSource(), false)))));
    }

    private static int status(CommandSourceStack src) {
        AutoLevelConfig c = AutoLevelMod.config;
        boolean self = true;
        if (src.getEntity() != null) {
            self = !c.disabledPlayers.contains(src.getEntity().getUUID().toString());
        }
        String msg = "[AutoLevel] Servidor: " + (c.enabled ? "ACTIVO" : "DESACTIVADO")
                + " | Tú: " + (self ? "activo" : "desactivado")
                + " | " + c.xpPerInterval + " XP cada " + c.intervalSeconds + " s por Pokémon"
                + " | Party: " + c.applyToParty + ", PC: " + c.applyToPC;
        src.sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    private static int setSelf(CommandSourceStack src, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        String id = src.getPlayerOrException().getUUID().toString();
        if (on) AutoLevelMod.config.disabledPlayers.remove(id);
        else if (!AutoLevelMod.config.disabledPlayers.contains(id)) AutoLevelMod.config.disabledPlayers.add(id);
        AutoLevelMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoLevel] Para ti: " + (on ? "ACTIVADO" : "DESACTIVADO")), false);
        return 1;
    }

    private static int setServer(CommandSourceStack src, boolean on) {
        AutoLevelMod.config.enabled = on;
        AutoLevelMod.config.save();
        src.sendSuccess(() -> Component.literal("[AutoLevel] Sistema global: " + (on ? "ACTIVADO" : "DESACTIVADO")), true);
        return 1;
    }
}
