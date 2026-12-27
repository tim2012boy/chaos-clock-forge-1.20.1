package com.tim2012boy.chaosclock.server;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.game.ChaosDifficulty;
import com.tim2012boy.chaosclock.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ChaosEvents {
    private interface EventAction {
        void run(List<ServerPlayer> players, Random random, int scale);
    }

    private record EventOption(String id, String name, int minScale, EventAction action) {}

    private static final List<EventOption> GOOD_EVENTS = List.of(
            new EventOption("bread_delivery", "Хлебная удача — всем выдан свежий хлеб.", 1,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.BREAD, Math.min(16, 2 + s / 20)))),
            new EventOption("apple_rain", "Яблочный дождь — игроки получили яблоки.", 1,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.APPLE, Math.min(16, 2 + s / 25)))),
            new EventOption("experience_burst", "Всплеск опыта — всем начислен опыт.", 1,
                    (p, r, s) -> p.forEach(player -> player.giveExperiencePoints(Math.min(100, 8 + s / 3)))),
            new EventOption("healing_wave", "Волна исцеления — здоровье восстановлено.", 1,
                    (p, r, s) -> p.forEach(player -> player.heal(4.0F))),
            new EventOption("swift_wind", "Попутный ветер — ускорение на 20 секунд.", 1,
                    (p, r, s) -> applyEffect(p, MobEffects.MOVEMENT_SPEED, 20 * 20, Math.min(2, s / 150))),
            new EventOption("cooked_food", "Запас провизии — выдана приготовленная еда.", 1,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.COOKED_BEEF, Math.min(16, 3 + s / 30)))),
            new EventOption("iron_sword", "Оружейный тайник — получен железный меч.", 20,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.IRON_SWORD))),
            new EventOption("iron_cache", "Железный тайник — получены слитки железа.", 20,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.IRON_INGOT, Math.min(32, 4 + s / 10)))),
            new EventOption("emerald_pouch", "Изумрудный кошель — получены изумруды.", 30,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.EMERALD, Math.min(16, 2 + s / 40)))),
            new EventOption("golden_blessing", "Золотое благословение — выданы золотые яблоки.", 40,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.GOLDEN_APPLE, Math.min(8, 1 + s / 100)))),
            new EventOption("diamond_cache", "Алмазный тайник — получены алмазы.", 60,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.DIAMOND, Math.min(12, 1 + s / 80)))),
            new EventOption("regeneration_aura", "Аура регенерации — восстановление на 30 секунд.", 100,
                    (p, r, s) -> applyEffect(p, MobEffects.REGENERATION, 20 * 30, Math.min(2, s / 250))),
            new EventOption("stone_skin", "Каменная кожа — сопротивление на 30 секунд.", 120,
                    (p, r, s) -> applyEffect(p, MobEffects.DAMAGE_RESISTANCE, 20 * 30, Math.min(2, s / 300))),
            new EventOption("haste_boost", "Ускорение добычи — эффект спешки.", 160,
                    (p, r, s) -> applyEffect(p, MobEffects.DIG_SPEED, 20 * 45, Math.min(2, s / 300))),
            new EventOption("water_blessing", "Дыхание глубин — водное дыхание на 45 секунд.", 200,
                    (p, r, s) -> applyEffect(p, MobEffects.WATER_BREATHING, 20 * 45, 0)),
            new EventOption("rare_totem", "Редкая находка — каждый получил тотем бессмертия.", 260,
                    (p, r, s) -> giveAll(p, new ItemStack(Items.TOTEM_OF_UNDYING)))
    );

    private static final List<EventOption> BAD_EVENTS = List.of(
            new EventOption("nausea", "Мутный мир — тошнота на несколько секунд.", 1,
                    (p, r, s) -> applyEffect(p, MobEffects.CONFUSION, 20 * Math.min(20, 5 + s / 20), 0)),
            new EventOption("slowness", "Тяжёлые ноги — замедление.", 1,
                    (p, r, s) -> applyEffect(p, MobEffects.MOVEMENT_SLOWDOWN, 20 * 12, Math.min(2, s / 150))),
            new EventOption("weakness", "Проклятие слабости.", 1,
                    (p, r, s) -> applyEffect(p, MobEffects.WEAKNESS, 20 * 15, Math.min(2, s / 200))),
            new EventOption("hunger", "Внезапный голод — запас сил быстро уходит.", 1,
                    (p, r, s) -> applyEffect(p, MobEffects.HUNGER, 20 * 15, Math.min(2, s / 200))),
            new EventOption("fog", "Густой туман — зрение временно ухудшилось.", 1,
                    (p, r, s) -> applyEffect(p, MobEffects.BLINDNESS, 20 * 5, 0)),
            new EventOption("mining_fatigue", "Тяжёлые инструменты — усталость.", 20,
                    (p, r, s) -> applyEffect(p, MobEffects.DIG_SLOWDOWN, 20 * 18, Math.min(2, s / 180))),
            new EventOption("poison_cloud", "Ядовитый туман — осторожнее!", 40,
                    (p, r, s) -> applyEffect(p, MobEffects.POISON, 20 * 8, Math.min(1, s / 250))),
            new EventOption("zombie_visit", "Незваный гость — неподалёку появился зомби.", 20,
                    (p, r, s) -> p.forEach(player -> spawnMob(player, r, EntityType.ZOMBIE))),
            new EventOption("spider_visit", "Шорох в темноте — неподалёку появился паук.", 40,
                    (p, r, s) -> p.forEach(player -> spawnMob(player, r, EntityType.SPIDER))),
            new EventOption("skeleton_visit", "Ночной дозор — неподалёку появился скелет.", 60,
                    (p, r, s) -> p.forEach(player -> spawnMob(player, r, EntityType.SKELETON))),
            new EventOption("darkness", "Погасший свет — эффект темноты.", 100,
                    (p, r, s) -> applyEffect(p, MobEffects.DARKNESS, 20 * 8, 0)),
            new EventOption("witch_visit", "Непрошеная гостья — рядом появилась ведьма.", 140,
                    (p, r, s) -> p.forEach(player -> spawnMob(player, r, EntityType.WITCH))),
            new EventOption("creeper_visit", "Тихий шорох — рядом появился крипер.", 220,
                    (p, r, s) -> p.forEach(player -> spawnMob(player, r, EntityType.CREEPER))),
            new EventOption("levitation", "Невесомость — игроки ненадолго взлетели.", 280,
                    (p, r, s) -> applyEffect(p, MobEffects.LEVITATION, 20 * 4, 0))
    );

    private ChaosEvents() {}

    public static void fire(MinecraftServer server, ChaosWorldData data) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty() || !data.isClockStarted()) return;

        if (!ChaosConfig.GOOD_EVENTS_ENABLED.get() && !ChaosConfig.BAD_EVENTS_ENABLED.get()) {
            data.setLastEvent("События отключены в настройках.", true);
            data.resetTimer();
            return;
        }

        data.incrementEvents();
        int count = data.getEventCount();
        int scale = Math.max(1, data.getScaledCount());
        int catalystLevel = data.getCatalystLevel();
        boolean catalystActive = data.getCatalystCharges() > 0;
        boolean infinityDrop = data.claimInfinityReward();

        if (infinityDrop) {
            dropInfinityBlade(players);
        }

        double goodChance = data.getDifficulty().goodChance();
        if (catalystActive) {
            goodChance = Math.min(0.99D, goodChance + (catalystLevel == 4 ? 1.0D : 0.25D));
        }
        if (!ChaosConfig.GOOD_EVENTS_ENABLED.get()) goodChance = 0.0D;
        if (!ChaosConfig.BAD_EVENTS_ENABLED.get()) goodChance = 1.0D;

        Random random = new Random(server.overworld().getRandom().nextLong());
        boolean good = random.nextDouble() < goodChance;
        double rareMultiplier = catalystActive ? (catalystLevel == 4 ? 8.0D : 2.0D) : 1.0D;
        boolean rare = good && random.nextDouble() < Math.min(0.75D, 0.05D * rareMultiplier);

        if (catalystActive) data.consumeCatalystCharge();

        if (good && count == 100) {
            giveNetheriteSet(players);
            data.rememberEvent("hundredth_gift");
            String message = "Сотое событие: полный комплект незеритовой брони!";
            if (infinityDrop) message += " Выпало Оружие Бесконечности!";
            announce(players, message, true);
            data.setLastEvent(message, true);
        } else {
            EventOption selected = chooseEvent(good ? GOOD_EVENTS : BAD_EVENTS, data, scale, random);
            selected.action().run(players, random, scale);
            data.rememberEvent(selected.id());

            String message = selected.name();
            if (rare) {
                if (data.getDifficulty() == ChaosDifficulty.ENDLESS && count >= 500) {
                    giveEndlessReward(players);
                    message += " Легендарная награда!";
                } else {
                    giveAll(players, new ItemStack(Items.TOTEM_OF_UNDYING));
                    message += " Редкая награда: тотем бессмертия!";
                }
            }
            if (infinityDrop) message += " Выпало Оружие Бесконечности!";

            announce(players, message, good);
            data.setLastEvent(message, good);
        }

        data.resetTimer();
    }

    public static boolean grantInfinityMilestoneForSkip(MinecraftServer server, ChaosWorldData data) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty() || !data.claimInfinityReward()) return false;
        dropInfinityBlade(players);
        String message = "500 событий! Оружие Бесконечности выпало игрокам.";
        announce(players, message, true);
        data.setLastEvent(message, true);
        return true;
    }

    private static void dropInfinityBlade(List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            player.drop(new ItemStack(ModItems.INFINITY_BLADE.get()), false);
        }
    }

    private static EventOption chooseEvent(List<EventOption> source, ChaosWorldData data, int scale, Random random) {
        List<EventOption> available = new ArrayList<>();
        for (EventOption option : source) {
            if (scale >= option.minScale() && !data.wasRecentlyUsed(option.id())) {
                available.add(option);
            }
        }
        if (available.isEmpty()) {
            for (EventOption option : source) {
                if (scale >= option.minScale()) available.add(option);
            }
        }
        if (available.isEmpty()) available.addAll(source);
        return available.get(random.nextInt(available.size()));
    }

    private static void giveNetheriteSet(List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            give(player, enchanted(Items.NETHERITE_HELMET, "Шлем короля хаоса", 4));
            give(player, enchanted(Items.NETHERITE_CHESTPLATE, "Нагрудник короля хаоса", 4));
            give(player, enchanted(Items.NETHERITE_LEGGINGS, "Поножи короля хаоса", 4));
            give(player, enchanted(Items.NETHERITE_BOOTS, "Сапоги короля хаоса", 4));
        }
    }

    private static void giveEndlessReward(List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            give(player, enchanted(Items.NETHERITE_HELMET, "Шлем бесконечности", 10));
            give(player, enchanted(Items.NETHERITE_CHESTPLATE, "Нагрудник бесконечности", 10));
            give(player, enchanted(Items.NETHERITE_LEGGINGS, "Поножи бесконечности", 10));
            give(player, enchanted(Items.NETHERITE_BOOTS, "Сапоги бесконечности", 10));
            give(player, new ItemStack(Items.TOTEM_OF_UNDYING, 2));
            give(player, new ItemStack(Items.GOLDEN_APPLE, 8));
        }
    }

    private static ItemStack enchanted(net.minecraft.world.item.Item item, String name, int level) {
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(Component.literal(name).withStyle(ChatFormatting.LIGHT_PURPLE));
        stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, level);
        stack.enchant(Enchantments.UNBREAKING, 10);
        stack.enchant(Enchantments.MENDING, 1);
        return stack;
    }

    private static void applyEffect(List<ServerPlayer> players, MobEffect effect, int duration, int amplifier) {
        for (ServerPlayer player : players) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier));
        }
    }

    private static void giveAll(List<ServerPlayer> players, ItemStack stack) {
        for (ServerPlayer player : players) give(player, stack.copy());
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static void spawnMob(ServerPlayer player, Random random, EntityType<? extends Mob> type) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int dx = (random.nextBoolean() ? 1 : -1) * (4 + random.nextInt(4));
        int dz = (random.nextBoolean() ? 1 : -1) * (4 + random.nextInt(4));
        BlockPos pos = origin.offset(dx, 0, dz);
        Mob mob = type.create(level);
        if (mob != null) {
            mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360F, 0F);
            level.addFreshEntity(mob);
        }
    }

    private static void announce(List<ServerPlayer> players, String text, boolean good) {
        Component message = Component.literal("[CHAOS] " + text)
                .withStyle(good ? ChatFormatting.GREEN : ChatFormatting.RED);
        for (ServerPlayer player : players) player.sendSystemMessage(message);
    }
}
