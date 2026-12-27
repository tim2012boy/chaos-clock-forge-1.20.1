package com.tim2012boy.chaosclock.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ChaosConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue EVENT_INTERVAL_SECONDS;
    public static final ForgeConfigSpec.BooleanValue GOOD_EVENTS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue BAD_EVENTS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue RESET_ON_DEATH;
    public static final ForgeConfigSpec.IntValue CATALYST_EVENT_COUNT;

    static {
        BUILDER.push("general");
        EVENT_INTERVAL_SECONDS = BUILDER
                .comment("Seconds between random events.")
                .defineInRange("eventIntervalSeconds", 10, 1, 3600);
        GOOD_EVENTS_ENABLED = BUILDER
                .comment("Allow beneficial event outcomes.")
                .define("goodEventsEnabled", true);
        BAD_EVENTS_ENABLED = BUILDER
                .comment("Allow negative event outcomes.")
                .define("badEventsEnabled", true);
        RESET_ON_DEATH = BUILDER
                .comment("Reset the shared event counter when a player dies.")
                .define("resetOnDeath", true);
        CATALYST_EVENT_COUNT = BUILDER
                .comment("Base number of event rolls improved by one Luck Catalyst.")
                .defineInRange("catalystEventCount", 5, 1, 100);
        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ChaosConfig() {}
}
