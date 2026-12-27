package com.tim2012boy.chaosclock.server;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.network.ModNetwork;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "chaosclock", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ChaosServerEvents {
    private ChaosServerEvents() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        if (server.getPlayerList().getPlayers().isEmpty()) return;

        ChaosWorldData data = ChaosWorldData.get(server);
        if (!data.isClockStarted()) return;

        boolean due = data.tick();
        if (due) {
            ChaosEvents.fire(server, data);
            ModNetwork.syncAll(server, data);
        } else if (data.getTicksRemaining() % 20 == 0) {
            ModNetwork.syncAll(server, data);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getServer() != null) {
            ModNetwork.syncPlayer(player, ChaosWorldData.get(player.getServer()));
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath() || event.getEntity().level().isClientSide) return;
        if (ChaosConfig.RESET_ON_DEATH.get() && event.getEntity().getServer() != null) {
            MinecraftServer server = event.getEntity().getServer();
            ChaosWorldData data = ChaosWorldData.get(server);
            data.resetAfterDeath();
            ModNetwork.syncAll(server, data);
            event.getEntity().sendSystemMessage(Component.literal("Смерть! Счётчик Chaos Clock сброшен.")
                    .withStyle(ChatFormatting.RED));
        }
    }
}
