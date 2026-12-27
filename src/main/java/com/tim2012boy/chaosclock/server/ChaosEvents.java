package com.tim2012boy.chaosclock.server;

import com.tim2012boy.chaosclock.config.ChaosConfig;
import com.tim2012boy.chaosclock.game.ChaosDifficulty;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;
import java.util.Random;

public final class ChaosEvents {
    private ChaosEvents() {}

    public static void fire(MinecraftServer server, ChaosWorldData data) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;

        if (!ChaosConfig.GOOD_EVENTS_ENABLED.get() && !ChaosConfig.BAD_EVENTS_ENABLED.get()) {
            data.setLastEvent("События отключены в конфиге", true);
            data.resetTimer();
            return;
        }

        data.incrementEvents();
        int count = data.getEventCount();
        int scale = data.getScaledCount();
        boolean catalyst = data.getCatalystCharges() > 0;

        double goodChance = data.getDifficulty().goodChance();
        if (catalyst) goodChance = Math.min(0.95D, goodChance + 0.25D);
        if (!ChaosConfig.GOOD_EVENTS_ENABLED.get()) goodChance = 0.0D;
        if (!ChaosConfig.BAD_EVENTS_ENABLED.get()) goodChance = 1.0D;

        Random random = new Random(server.overworld().getRandom().nextLong());
        boolean good = random.nextDouble() < goodChance;
        boolean rare = good && random.nextDouble() < (catalyst ? 0.10D : 0.05D);

        if (catalyst) data.consumeCatalystCharge();

        if (good) {
            if (count == 100) {
                giveNetheriteSet(players);
                announce(players, "Сотое событие: полный комплект незеритовой брони!", true);
                data.setLastEvent("Королевский подарок — незеритовый комплект", true);
            } else if (rare && data.getDifficulty() == ChaosDifficulty.ENDLESS && count >= 500) {
                giveEndlessReward(players);
                announce(players, "ЛЕГЕНДАРНАЯ НАГРАДА: доспехи бесконечности!", true);
                data.setLastEvent("Доспехи бесконечности получены", true);
            } else if (rare) {
                giveAll(players, new ItemStack(Items.TOTEM_OF_UNDYING));
                announce(players, "Редкая награда: тотем бессмертия!", true);
                data.setLastEvent("Редкая награда — тотем бессмертия", true);
            } else {
                giveGoodReward(players, scale);
                String message = goodEventName(scale);
                announce(players, message, true);
                data.setLastEvent(message, true);
            }
        } else {
            applyBadEvent(players, scale, random);
            String message = badEventName(scale);
            announce(players, message, false);
            data.setLastEvent(message, false);
        }

        data.resetTimer();
    }

    private static void giveGoodReward(List<ServerPlayer> players, int scale) {
        if (scale <= 20) {
            giveAll(players, new ItemStack(Items.BREAD, 2));
        } else if (scale <= 60) {
            giveAll(players, new ItemStack(Items.IRON_INGOT, 6));
        } else if (scale <= 120) {
            giveAll(players, new ItemStack(Items.DIAMOND, 2));
        } else if (scale <= 250) {
            for (ServerPlayer player : players) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 20, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 20, 0));
            }
        } else {
            giveAll(players, new ItemStack(Items.DIAMOND_BLOCK, 2));
        }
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

    private static void giveAll(List<ServerPlayer> players, ItemStack stack) {
        for (ServerPlayer player : players) give(player, stack.copy());
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static void applyBadEvent(List<ServerPlayer> players, int scale, Random random) {
        for (ServerPlayer player : players) {
            if (scale <= 20) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 20 * 5, 0));
            } else if (scale <= 80) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 15, 0));
                if (random.nextBoolean()) player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 10, 0));
            } else if (scale <= 250) {
                spawnMob(player, random, EntityType.ZOMBIE);
                if (random.nextBoolean()) player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * 5, 0));
            } else {
                int mobs = Math.min(6, 2 + scale / 150);
                for (int i = 0; i < mobs; i++) spawnMob(player, random,
                        random.nextBoolean() ? EntityType.HUSK : EntityType.SKELETON);
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * 20, 1));
            }
        }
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

    private static String goodEventName(int scale) {
        if (scale <= 20) return "Хлеб насущный — каждый получил хлеб.";
        if (scale <= 60) return "Железная удача — получены слитки железа.";
        if (scale <= 120) return "Алмазная лихорадка — получены алмазы.";
        if (scale <= 250) return "Божественная защита — регенерация и сопротивление.";
        return "Сокровища хаоса — получены алмазные блоки.";
    }

    private static String badEventName(int scale) {
        if (scale <= 20) return "Лёгкая неприятность — тошнота.";
        if (scale <= 80) return "Проклятие слабости.";
        if (scale <= 250) return "Незваный гость — рядом появился зомби.";
        return "Нашествие — рядом появились опасные мобы.";
    }
}
