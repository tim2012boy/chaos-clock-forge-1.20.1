package com.tim2012boy.chaosclock.recipe;

import com.tim2012boy.chaosclock.ChaosClockMod;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ChaosClockMod.MOD_ID);

    public static final RegistryObject<RecipeSerializer<SecretCatalystRecipe>> SECRET_CATALYST =
            SERIALIZERS.register("secret_catalyst",
                    () -> new SimpleCraftingRecipeSerializer<>(SecretCatalystRecipe::new));

    public static final RegistryObject<RecipeSerializer<LuckCatalystUpgradeRecipe>> SECRET_UPGRADE =
            SERIALIZERS.register("secret_catalyst_upgrade",
                    () -> new SimpleCraftingRecipeSerializer<>(LuckCatalystUpgradeRecipe::new));

    private ModRecipes() {}
}
