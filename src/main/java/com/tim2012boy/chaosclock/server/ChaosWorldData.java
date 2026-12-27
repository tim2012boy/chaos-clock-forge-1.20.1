package com.tim2012boy.chaosclock.server;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.game.ChaosDifficulty;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ChaosWorldData extends SavedData {
    private static final String DATA_NAME = "chaos_clock";
    private static final int RECENT_EVENT_LIMIT = 5;

    private int eventCount = 0;
    private int ticksRemaining = 200;
    private int catalystCharges = 0;
    private int catalystLevel = 0;
    private String difficultyName = ChaosDifficulty.NORMAL.name();
    private String lastEvent = "Ожидание запуска";
    private boolean lastGood = true;
    private boolean clockStarted = false;
    private boolean infinityRewardClaimed = false;
    private final List<String> recentEventIds = new ArrayList<>();

    public static ChaosWorldData get(MinecraftServer server) {
        return get(server.overworld());
    }

    public static ChaosWorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(ChaosWorldData::load, ChaosWorldData::new, DATA_NAME);
    }

    public static ChaosWorldData load(CompoundTag tag) {
        ChaosWorldData data = new ChaosWorldData();
        data.eventCount = Math.max(0, tag.getInt("EventCount"));
        data.ticksRemaining = tag.contains("TicksRemaining") ? Math.max(0, tag.getInt("TicksRemaining")) : 200;
        data.catalystCharges = Math.max(0, tag.getInt("CatalystCharges"));
        data.catalystLevel = Math.max(0, tag.getInt("CatalystLevel"));
        data.difficultyName = tag.getString("Difficulty");
        if (data.difficultyName.isBlank()) data.difficultyName = ChaosDifficulty.NORMAL.name();
        data.lastEvent = tag.contains("LastEvent") ? tag.getString("LastEvent") : "Ожидание запуска";
        data.lastGood = !tag.contains("LastGood") || tag.getBoolean("LastGood");
        data.clockStarted = tag.contains("ClockStarted")
                ? tag.getBoolean("ClockStarted") : data.eventCount > 0;
        data.infinityRewardClaimed = tag.getBoolean("InfinityRewardClaimed");

        String recent = tag.getString("RecentEventIds");
        if (!recent.isBlank()) {
            data.recentEventIds.addAll(Arrays.asList(recent.split(",")));
            while (data.recentEventIds.size() > RECENT_EVENT_LIMIT) data.recentEventIds.remove(0);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("EventCount", eventCount);
        tag.putInt("TicksRemaining", ticksRemaining);
        tag.putInt("CatalystCharges", catalystCharges);
        tag.putInt("CatalystLevel", catalystLevel);
        tag.putString("Difficulty", difficultyName);
        tag.putString("LastEvent", lastEvent);
        tag.putBoolean("LastGood", lastGood);
        tag.putBoolean("ClockStarted", clockStarted);
        tag.putBoolean("InfinityRewardClaimed", infinityRewardClaimed);
        tag.putString("RecentEventIds", String.join(",", recentEventIds));
        return tag;
    }

    public boolean tick() {
        if (!clockStarted) return false;
        if (ticksRemaining > 0) ticksRemaining--;
        setDirty();
        return ticksRemaining <= 0;
    }

    public boolean startClock() {
        if (clockStarted) return false;
        clockStarted = true;
        lastEvent = "Начало веселья — таймер запущен!";
        lastGood = true;
        resetTimer();
        setDirty();
        return true;
    }

    public boolean isClockStarted() {
        return clockStarted;
    }

    public void resetTimer() {
        ticksRemaining = Math.max(1, ChaosConfig.EVENT_INTERVAL_SECONDS.get()) * 20;
        setDirty();
    }

    public void resetAfterDeath() {
        eventCount = 0;
        catalystCharges = 0;
        catalystLevel = 0;
        infinityRewardClaimed = false;
        recentEventIds.clear();
        lastEvent = "Игрок погиб — счётчик сброшен";
        lastGood = false;
        resetTimer();
        setDirty();
    }

    public void incrementEvents() {
        eventCount++;
        setDirty();
    }

    public void setEventCount(int count) {
        eventCount = Math.max(0, count);
        setDirty();
    }

    public boolean claimInfinityReward() {
        if (eventCount < 500 || infinityRewardClaimed) return false;
        infinityRewardClaimed = true;
        setDirty();
        return true;
    }

    public int getEventCount() { return eventCount; }
    public int getTicksRemaining() { return ticksRemaining; }
    public int getCatalystCharges() { return catalystCharges; }
    public int getCatalystLevel() { return catalystLevel; }

    public int getScaledCount() {
        int cap = getDifficulty().scaleCap();
        return cap == Integer.MAX_VALUE ? eventCount : Math.min(eventCount, cap);
    }

    public ChaosDifficulty getDifficulty() { return ChaosDifficulty.byName(difficultyName); }

    public void setDifficulty(ChaosDifficulty difficulty) {
        difficultyName = difficulty.name();
        setDirty();
    }

    public void activateCatalyst(int charges, int level) {
        catalystCharges = Math.max(1, charges);
        catalystLevel = level >= 4 ? 4 : 1;
        setDirty();
    }

    public void consumeCatalystCharge() {
        if (catalystCharges > 0) catalystCharges--;
        if (catalystCharges == 0) catalystLevel = 0;
        setDirty();
    }

    public boolean wasRecentlyUsed(String eventId) {
        return recentEventIds.contains(eventId);
    }

    public void rememberEvent(String eventId) {
        recentEventIds.remove(eventId);
        recentEventIds.add(eventId);
        while (recentEventIds.size() > RECENT_EVENT_LIMIT) recentEventIds.remove(0);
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
