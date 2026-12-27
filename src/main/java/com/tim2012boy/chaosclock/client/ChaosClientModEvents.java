package com.tim2012boy.chaosclock.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tim2012boy.chaosclock.ChaosClockMod;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ChaosClockMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ChaosClientModEvents {
    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.chaosclock.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O,
            "key.categories.chaosclock");

    private ChaosClientModEvents() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
    }
}
