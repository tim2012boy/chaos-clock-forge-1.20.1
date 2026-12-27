package com.tim2012boy.chaosclock.client;

import com.tim2012boy.chaosclock.ChaosClockMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChaosClockMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ChaosClientForgeEvents {
    private ChaosClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (ChaosClientModEvents.OPEN_MENU.consumeClick() && minecraft.screen == null) {
            minecraft.setScreen(new DifficultyScreen());
        }
        if (ChaosClientData.ticksRemaining > 0) ChaosClientData.ticksRemaining--;
    }

    @SubscribeEvent
    public static void onHud(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        GuiGraphics gui = event.getGuiGraphics();
        int x = 8;
        int y = 8;
        int width = 250;
        int height = ChaosClientData.catalystCharges > 0 ? 73 : 60;
        gui.fill(x, y, x + width, y + height, 0xAA100D1C);
        gui.fill(x, y, x + width, y + 2, 0xFF9B4DFF);
        int seconds = Math.max(0, (ChaosClientData.ticksRemaining + 19) / 20);
        String timer = String.format("%02d:%02d", seconds / 60, seconds % 60);
        gui.drawString(minecraft.font, "CHAOS CLOCK", x + 7, y + 6, 0xFFD8B8FF, false);
        gui.drawString(minecraft.font, "Событий: " + ChaosClientData.eventCount, x + 7, y + 19, 0xFFFFFFFF, false);
        gui.drawString(minecraft.font, "Следующее: " + timer, x + 145, y + 19, 0xFFFFD86B, false);
        gui.drawString(minecraft.font, "Режим: " + ChaosClientData.difficulty.displayName(),
                x + 7, y + 32, 0xFFBDB4CA, false);
        String last = ChaosClientData.lastEvent;
        if (last.length() > 39) last = last.substring(0, 36) + "...";
        gui.drawString(minecraft.font, "Последнее: " + last, x + 7, y + 45,
                ChaosClientData.lastGood ? 0xFF83E29A : 0xFFFF8585, false);
        if (ChaosClientData.catalystCharges > 0) {
            gui.drawString(minecraft.font, "Катализатор: " + ChaosClientData.catalystCharges + " событий",
                    x + 7, y + 58, 0xFFE0A6FF, false);
        }
    }
}
