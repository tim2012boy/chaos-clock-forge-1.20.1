package com.tim2012boy.chaosclock.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class InfinityBladeItem extends SwordItem {
    public InfinityBladeItem() {
        super(Tiers.NETHERITE, 1_000_000, 100.0F,
                new Item.Properties().durability(999_999).rarity(Rarity.EPIC));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        stack.setDamageValue(0);
        return result;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        boolean result = super.mineBlock(stack, level, state, pos, entity);
        stack.setDamageValue(0);
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("ОРУЖИЕ БЕСКОНЕЧНОСТИ").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("Урон: 1 000 000").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("Скорость атаки: 100").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Прочность практически бесконечна").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Награда за 500 событий").withStyle(ChatFormatting.GRAY));
    }
}
