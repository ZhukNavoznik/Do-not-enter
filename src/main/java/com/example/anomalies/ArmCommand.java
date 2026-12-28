package com.example.anomalies;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Anomalies.ID)
public class ArmCommand {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("anomaly")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("arm")
                .then(action("off", true))
                .then(action("on", false))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> action(String name, boolean dead) {
        return Commands.literal(name)
            .executes(c -> apply(c.getSource(), c.getSource().getPlayerOrException(), dead))
            .then(Commands.argument("player", EntityArgument.player())
                .executes(c -> apply(c.getSource(), EntityArgument.getPlayer(c, "player"), dead)));
    }

    private static int apply(CommandSourceStack source, ServerPlayer player, boolean dead) {
        ArmEvents.setDead(player, dead);
        source.sendSuccess(() -> Component.translatable(
            dead ? "command.anomalies.arm_off" : "command.anomalies.arm_on",
            player.getDisplayName()), true);
        return 1;
    }
}
