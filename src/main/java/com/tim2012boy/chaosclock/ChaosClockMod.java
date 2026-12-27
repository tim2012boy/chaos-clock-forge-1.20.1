package com.tim2012boy.chaosclock;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.item.ModItems;
import com.tim2012boy.chaosclock.recipe.ModRecipes;
import com.tim2012boy.chaosclock.network.ModNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ChaosClockMod.MOD_ID)
public class ChaosClockMod {
    public static final String MOD_ID = "chaosclock";

    public ChaosClockMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ChaosConfig.SPEC);
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(com.tim2012boy.chaosclock.server.ChaosServerEvents.class);
    }
}
