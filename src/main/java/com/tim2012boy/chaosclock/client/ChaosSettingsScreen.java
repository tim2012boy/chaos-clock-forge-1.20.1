package com.tim2012boy.chaosclock.client;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ChaosSettingsScreen extends Screen {
    private static final int[] INTERVALS = {5, 10, 15, 20, 30, 60};

    private final Screen parent;
    private int interval;
    private boolean goodEvents;
    private boolean badEvents;
    private boolean resetOnDeath;

    public ChaosSettingsScreen(Screen parent) {
        super(Component.literal("Настройки Chaos Clock"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        interval = ChaosConfig.EVENT_INTERVAL_SECONDS.get();
        goodEvents = ChaosConfig.GOOD_EVENTS_ENABLED.get();
        badEvents = ChaosConfig.BAD_EVENTS_ENABLED.get();
        resetOnDeath = ChaosConfig.RESET_ON_DEATH.get();

        int center = width / 2;
        int top = height / 2 - 60;

        addRenderableWidget(Button.builder(intervalLabel(), button -> {
            int index = 0;
            for (int i = 0; i < INTERVALS.length; i++) {
                if (INTERVALS[i] == interval) index = i;
            }
            interval = INTERVALS[(index + 1) % INTERVALS.length];
            button.setMessage(intervalLabel());
        }).bounds(center - 105, top, 210, 20).build());

        addRenderableWidget(Button.builder(toggleLabel("Хорошие события", goodEvents), button -> {
            goodEvents = !goodEvents;
            button.setMessage(toggleLabel("Хорошие события", goodEvents));
        }).bounds(center - 105, top + 26, 210, 20).build());

        addRenderableWidget(Button.builder(toggleLabel("Плохие события", badEvents), button -> {
            badEvents = !badEvents;
            button.setMessage(toggleLabel("Плохие события", badEvents));
        }).bounds(center - 105, top + 52, 210, 20).build());

        addRenderableWidget(Button.builder(toggleLabel("Сброс после смерти", resetOnDeath), button -> {
            resetOnDeath = !resetOnDeath;
            button.setMessage(toggleLabel("Сброс после смерти", resetOnDeath));
        }).bounds(center - 105, top + 78, 210, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Сохранить настройки"), button -> {
            ModNetwork.updateSettings(interval, goodEvents, badEvents, resetOnDeath);
            minecraft.setScreen(parent);
        }).bounds(center - 105, top + 112, 210, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Назад"), button -> minecraft.setScreen(parent))
                .bounds(center - 105, top + 138, 210, 20).build());
    }

    private Component intervalLabel() {
        return Component.literal("Интервал событий: " + interval + " сек.");
    }

    private Component toggleLabel(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        gui.drawCenteredString(font, "НАСТРОЙКИ CHAOS CLOCK", width / 2, height / 2 - 91, 0xFFD7AEFF);
        gui.drawCenteredString(font, "Изменения применяются к текущему миру.", width / 2,
                height / 2 + 94, 0xFFBDB4CA);
        gui.drawCenteredString(font, "Редактировать настройки может оператор.", width / 2,
                height / 2 + 106, 0xFFBDB4CA);
        super.render(gui, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
