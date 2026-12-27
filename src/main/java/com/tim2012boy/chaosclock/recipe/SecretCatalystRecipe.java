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

public class SecretCatalystRecipe extends CustomRecipe {
    public SecretCatalystRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        if (container.getContainerSize() != 9) return false;

        int dirt = 0;
        int sticks = 0;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) return false;

            if (stack.is(Items.DIRT)) {
                dirt++;
            } else if (stack.is(Items.STICK)) {
                sticks++;
            } else {
                return false;
            }
        }

        return dirt == 3 && sticks == 6;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        return new ItemStack(ModItems.LUCK_CATALYST.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height == 9;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return new ItemStack(ModItems.LUCK_CATALYST.get());
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeSerializer<?> getSerializer() {
        return ModRecipes.SECRET_CATALYST.get();
    }
}
