package com.tim2012boy.chaosclock.recipe;

import com.tim2012boy.chaosclock.item.ModItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.level.Level;

public class LuckCatalystUpgradeRecipe extends CustomRecipe {
    public LuckCatalystUpgradeRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        if (container.getContainerSize() != 9) return false;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) return false;
            if (i == 4) {
                if (!stack.is(ModItems.LUCK_CATALYST.get())) return false;
            } else if (!stack.is(Items.STONE)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        return new ItemStack(ModItems.UPGRADED_CATALYST.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height == 9;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return new ItemStack(ModItems.UPGRADED_CATALYST.get());
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeSerializer<?> getSerializer() {
        return ModRecipes.SECRET_UPGRADE.get();
    }
}
