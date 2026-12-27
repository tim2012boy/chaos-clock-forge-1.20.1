package com.tim2012boy.chaosclock.client;

import com.tim2012boy.chaosclock.ChaosClockMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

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
        if (ChaosClientData.started && ChaosClientData.ticksRemaining > 0) {
            ChaosClientData.ticksRemaining--;
        }
    }

    @SubscribeEvent
    public static void onHud(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        GuiGraphics gui = event.getGuiGraphics();
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int panelWidth = Math.max(1, Math.min(205, screenWidth - 16));
        int x = 8;
        int y = 8;
        int textWidth = Math.max(1, panelWidth - 14);

        int seconds = Math.max(0, ChaosClientData.ticksRemaining) / 20;
        String timer = ChaosClientData.started
                ? String.format("%02d:%02d", seconds / 60, seconds % 60)
                : "ОЖИДАЕТ ЗАПУСКА";

        List<FormattedCharSequence> eventLines = minecraft.font.split(
                Component.literal("Последнее: " + ChaosClientData.lastEvent), textWidth);
        int visibleLines = Math.max(1, Math.min(2, eventLines.size()));
        List<FormattedCharSequence> startLines = ChaosClientData.started
                ? List.of()
                : minecraft.font.split(Component.literal("Используй предмет «Начало веселья»"), textWidth);
        int startLineCount = Math.min(2, startLines.size());
        int catalystHeight = ChaosClientData.catalystCharges > 0 ? 12 : 0;
        int eventStartY = 55 + startLineCount * 9;
        int panelHeight = eventStartY + visibleLines * 9 + catalystHeight + 4;

        gui.fill(x, y, x + panelWidth, y + panelHeight, 0xAA100D1C);
        gui.fill(x, y, x + panelWidth, y + 2, 0xFF9B4DFF);
        gui.drawString(minecraft.font, "CHAOS CLOCK", x + 7, y + 6, 0xFFD8B8FF, false);
        gui.drawString(minecraft.font, "События: " + ChaosClientData.eventCount,
                x + 7, y + 19, 0xFFFFFFFF, false);
        gui.drawString(minecraft.font, "Таймер: " + timer,
                x + 7, y + 31, ChaosClientData.started ? 0xFFFFD86B : 0xFFE0A6FF, false);
        gui.drawString(minecraft.font, "Режим: " + ChaosClientData.difficulty.displayName(),
                x + 7, y + 43, 0xFFBDB4CA, false);

        for (int i = 0; i < startLineCount; i++) {
            gui.drawString(minecraft.font, startLines.get(i), x + 7, y + 55 + i * 9, 0xFFFFD86B, false);
        }

        for (int i = 0; i < visibleLines; i++) {
            gui.drawString(minecraft.font, eventLines.get(i), x + 7, y + eventStartY + i * 9,
                    ChaosClientData.lastGood ? 0xFF83E29A : 0xFFFF8585, false);
        }

        if (ChaosClientData.catalystCharges > 0) {
            String label = ChaosClientData.catalystLevel == 4 ? "Усиленный катализатор: " : "Катализатор: ";
            gui.drawString(minecraft.font, label + ChaosClientData.catalystCharges + " событий",
                    x + 7, y + eventStartY + visibleLines * 9, 0xFFE0A6FF, false);
        }
    }
}
