package com.tim2012boy.chaosclock.server;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.tim2012boy.chaosclock.network.ModNetwork;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "chaosclock", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ChaosCommands {
    private ChaosCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("skip")
                        .then(Commands.literal("events")
                                .then(Commands.literal("to")
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 1_000_000_000))
                                                .requires(source -> source.hasPermission(2))
                                                .executes(context -> {
                                                    int target = IntegerArgumentType.getInteger(context, "count");
                                                    ChaosWorldData data = ChaosWorldData.get(context.getSource().getServer());
                                                    int current = data.getEventCount();
                                                    if (target <= current) {
                                                        context.getSource().sendFailure(Component.literal(
                                                                "Укажи число больше текущего счётчика (" + current + ")."));
                                                        return 0;
                                                    }

                                                    data.setEventCount(target);
                                                    data.setLastEvent("Счётчик событий пропущен до " + target, true);
                                                    boolean infinityGranted = ChaosEvents.grantInfinityMilestoneForSkip(
                                                            context.getSource().getServer(), data);
                                                    data.resetTimer();
                                                    ModNetwork.syncAll(context.getSource().getServer(), data);
                                                    String rewardText = infinityGranted
                                                            ? " Оружие Бесконечности выпало!"
                                                            : "";
                                                    context.getSource().sendSuccess(() -> Component.literal(
                                                            "Chaos Clock: пропущено " + (target - current)
                                                                    + " событий. Текущий счётчик: " + target + "."
                                                                    + rewardText), true);
                                                    return target - current;
                                                })))));
    }
}
