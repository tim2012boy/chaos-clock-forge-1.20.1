package com.tim2012boy.chaosclock.item;

import com.tim2012boy.chaosclock.config.ChaosConfig;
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

public class LuckCatalystItem extends Item {
    private final int power;

    public LuckCatalystItem(Properties properties, int power) {
        super(properties);
        this.power = power;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverPlayer.getServer();
            if (server != null) {
                ChaosWorldData data = ChaosWorldData.get(server);
                int duration = ChaosConfig.CATALYST_EVENT_COUNT.get() * power;
                data.activateCatalyst(duration, power);
                String kind = power == 4 ? "Усиленный катализатор" : "Катализатор удачи";
                serverPlayer.sendSystemMessage(Component.literal(kind + " активирован на "
                        + duration + " событий!").withStyle(ChatFormatting.LIGHT_PURPLE));
                ModNetwork.syncAll(server, data);
                if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        if (power == 4) {
            tooltip.add(Component.literal("УСИЛЕННЫЙ КАТАЛИЗАТОР").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.literal("Действует в 4 раза дольше: 20 событий").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("+100 процентных пунктов к хорошему исходу").withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("x8 к шансу редкой награды").withStyle(ChatFormatting.GOLD));
        } else {
            tooltip.add(Component.literal("Следующие 5 событий:").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("+25 процентных пунктов к хорошему исходу").withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("x2 к шансу редкой награды").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.add(Component.literal("Эффект общий для всего мира").withStyle(ChatFormatting.DARK_GRAY));
    }
}
