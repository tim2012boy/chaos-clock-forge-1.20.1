package com.tim2012boy.chaosclock.game;

public enum ChaosDifficulty {
    EASY("Лёгкая", 0.65D, 100),
    NORMAL("Средняя", 0.50D, 250),
    HARD("Сложная", 0.40D, 500),
    ENDLESS("Бесконечная", 0.40D, Integer.MAX_VALUE);

    private final String displayName;
    private final double goodChance;
    private final int scaleCap;

    ChaosDifficulty(String displayName, double goodChance, int scaleCap) {
        this.displayName = displayName;
        this.goodChance = goodChance;
        this.scaleCap = scaleCap;
    }

    public String displayName() { return displayName; }
    public double goodChance() { return goodChance; }
    public int scaleCap() { return scaleCap; }

    public static ChaosDifficulty byId(int id) {
        ChaosDifficulty[] values = values();
        return id < 0 || id >= values.length ? NORMAL : values[id];
    }

    public static ChaosDifficulty byName(String name) {
        try {
            return valueOf(name);
        } catch (Exception ignored) {
            return NORMAL;
        }
    }
}
