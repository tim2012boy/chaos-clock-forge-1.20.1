package com.tim2012boy.chaosclock.client;

import com.tim2012boy.chaosclock.game.ChaosDifficulty;
import com.tim2012boy.chaosclock.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DifficultyScreen extends Screen {
    public DifficultyScreen() {
        super(Component.literal("Chaos Clock"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 75;
        addRenderableWidget(Button.builder(Component.literal("Лёгкая"), b -> select(ChaosDifficulty.EASY))
                .bounds(center - 100, top, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Средняя"), b -> select(ChaosDifficulty.NORMAL))
                .bounds(center - 100, top + 25, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Сложная"), b -> select(ChaosDifficulty.HARD))
                .bounds(center - 100, top + 50, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Бесконечная"), b -> select(ChaosDifficulty.ENDLESS))
                .bounds(center - 100, top + 75, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Настройки мода"), b ->
                        minecraft.setScreen(new ChaosSettingsScreen(this)))
                .bounds(center - 100, top + 105, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(center - 100, top + 130, 200, 20).build());
    }

    private void select(ChaosDifficulty difficulty) {
        ModNetwork.chooseDifficulty(difficulty);
        onClose();
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        gui.drawCenteredString(font, "CHAOS CLOCK — СЛОЖНОСТЬ", width / 2, height / 2 - 104, 0xFFD7AEFF);
        gui.drawCenteredString(font, "Текущий режим: " + ChaosClientData.difficulty.displayName(),
                width / 2, height / 2 + 76, 0xFFFFFFFF);
        super.render(gui, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
