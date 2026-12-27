package com.tim2012boy.chaosclock.client;

import com.tim2012boy.chaosclock.game.ChaosDifficulty;

public final class ChaosClientData {
    public static int eventCount = 0;
    public static int ticksRemaining = 200;
    public static int catalystCharges = 0;
    public static int catalystLevel = 0;
    public static boolean started = false;
    public static ChaosDifficulty difficulty = ChaosDifficulty.NORMAL;
    public static String lastEvent = "Ожидание запуска";
    public static boolean lastGood = true;

    private ChaosClientData() {}

    public static void apply(int count, int ticks, int difficultyId, int catalyst, int catalystStrength,
                             boolean clockStarted, String event, boolean good) {
        eventCount = count;
        ticksRemaining = Math.max(0, ticks);
        difficulty = ChaosDifficulty.byId(difficultyId);
        catalystCharges = catalyst;
        catalystLevel = catalystStrength;
        started = clockStarted;
        lastEvent = event;
        lastGood = good;
    }
}
