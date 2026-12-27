package com.tim2012boy.chaosclock.item;

import com.tim2012boy.chaosclock.network.ModNetwork;
import com.tim2012boy.chaosclock.server.ChaosWorldData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class StartOfFunItem extends Item {
    public StartOfFunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverPlayer.getServer();
            if (server != null) {
                ChaosWorldData data = ChaosWorldData.get(server);
                if (data.startClock()) {
                    if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
                    Component message = Component.literal("Начало веселья! Таймер Chaos Clock запущен.")
                            .withStyle(ChatFormatting.LIGHT_PURPLE);
                    for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                        online.sendSystemMessage(message);
                    }
                    ModNetwork.syncAll(server, data);
                } else {
                    serverPlayer.sendSystemMessage(Component.literal("Chaos Clock уже запущен.")
                            .withStyle(ChatFormatting.YELLOW));
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Используй, чтобы запустить события Chaos Clock.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("Запускает общий таймер для всего мира.")
                .withStyle(ChatFormatting.GRAY));
    }
}
