package com.tim2012boy.chaosclock.server;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.game.ChaosDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class ChaosWorldData extends SavedData {
    private static final String DATA_NAME = "chaos_clock";
    private int eventCount = 0;
    private int ticksRemaining = 200;
    private int catalystCharges = 0;
    private String difficultyName = ChaosDifficulty.NORMAL.name();
    private String lastEvent = "Ожидание первого события";
    private boolean lastGood = true;

    public static ChaosWorldData get(MinecraftServer server) {
        return get(server.overworld());
    }

    public static ChaosWorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(ChaosWorldData::load, ChaosWorldData::new, DATA_NAME);
    }

    public static ChaosWorldData load(CompoundTag tag) {
        ChaosWorldData data = new ChaosWorldData();
        data.eventCount = tag.getInt("EventCount");
        data.ticksRemaining = tag.contains("TicksRemaining") ? tag.getInt("TicksRemaining") : 200;
        data.catalystCharges = tag.getInt("CatalystCharges");
        data.difficultyName = tag.getString("Difficulty");
        if (data.difficultyName.isBlank()) data.difficultyName = ChaosDifficulty.NORMAL.name();
        data.lastEvent = tag.contains("LastEvent") ? tag.getString("LastEvent") : "Ожидание первого события";
        data.lastGood = !tag.contains("LastGood") || tag.getBoolean("LastGood");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("EventCount", eventCount);
        tag.putInt("TicksRemaining", ticksRemaining);
        tag.putInt("CatalystCharges", catalystCharges);
        tag.putString("Difficulty", difficultyName);
        tag.putString("LastEvent", lastEvent);
        tag.putBoolean("LastGood", lastGood);
        return tag;
    }

    public boolean tick() {
        if (ticksRemaining > 0) ticksRemaining--;
        setDirty();
        return ticksRemaining <= 0;
    }

    public void resetTimer() {
        ticksRemaining = Math.max(1, ChaosConfig.EVENT_INTERVAL_SECONDS.get()) * 20;
        setDirty();
    }

    public void resetAfterDeath() {
        eventCount = 0;
        catalystCharges = 0;
        lastEvent = "Игрок погиб — счётчик сброшен";
        lastGood = false;
        resetTimer();
        setDirty();
    }

    public void incrementEvents() {
        eventCount++;
        setDirty();
    }

    public int getEventCount() { return eventCount; }
    public int getTicksRemaining() { return ticksRemaining; }
    public int getCatalystCharges() { return catalystCharges; }
    public int getScaledCount() {
        int cap = getDifficulty().scaleCap();
        return cap == Integer.MAX_VALUE ? eventCount : Math.min(eventCount, cap);
    }
    public ChaosDifficulty getDifficulty() { return ChaosDifficulty.byName(difficultyName); }
    public void setDifficulty(ChaosDifficulty difficulty) {
        difficultyName = difficulty.name();
        setDirty();
    }
    public void activateCatalyst(int charges) {
        catalystCharges = Math.max(1, charges);
        setDirty();
    }
    public void consumeCatalystCharge() {
        if (catalystCharges > 0) catalystCharges--;
        setDirty();
    }
    public String getLastEvent() { return lastEvent; }
    public boolean wasLastGood() { return lastGood; }
    public void setLastEvent(String message, boolean good) {
        lastEvent = message;
        lastGood = good;
        setDirty();
    }
}
