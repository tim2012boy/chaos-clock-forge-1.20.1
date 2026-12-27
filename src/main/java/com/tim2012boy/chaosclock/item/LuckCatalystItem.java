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
    public LuckCatalystItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverPlayer.getServer();
            if (server != null) {
                ChaosWorldData data = ChaosWorldData.get(server);
                data.activateCatalyst(ChaosConfig.CATALYST_EVENT_COUNT.get());
                serverPlayer.sendSystemMessage(Component.literal("Катализатор удачи активирован на "
                        + data.getCatalystCharges() + " событий!").withStyle(ChatFormatting.LIGHT_PURPLE));
                ModNetwork.syncAll(server, data);
                if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Следующие 5 событий:").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("+25% к шансу хорошего исхода").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("x2 к шансу редкой награды").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("Эффект общий для всего мира").withStyle(ChatFormatting.DARK_GRAY));
    }
}
