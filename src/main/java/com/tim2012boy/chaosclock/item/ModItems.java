package com.tim2012boy.chaosclock.item;

import com.tim2012boy.chaosclock.ChaosClockMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ChaosClockMod.MOD_ID);

    public static final RegistryObject<Item> LUCK_CATALYST =
            ITEMS.register("luck_catalyst", () -> new LuckCatalystItem(new Item.Properties().stacksTo(16), 1));

    public static final RegistryObject<Item> UPGRADED_CATALYST =
            ITEMS.register("upgraded_catalyst", () -> new LuckCatalystItem(new Item.Properties().stacksTo(16), 4));

    private ModItems() {}
}
