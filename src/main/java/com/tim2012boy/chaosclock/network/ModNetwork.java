package com.tim2012boy.chaosclock.network;

import com.tim2012boy.chaosclock.ChaosClockMod;
import com.tim2012boy.chaosclock.game.ChaosDifficulty;
import com.tim2012boy.chaosclock.server.ChaosWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChaosClockMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static boolean registered = false;

    private ModNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, SetDifficultyMessage.class,
                SetDifficultyMessage::encode, SetDifficultyMessage::decode, SetDifficultyMessage::handle);
        CHANNEL.registerMessage(1, SyncMessage.class,
                SyncMessage::encode, SyncMessage::decode, SyncMessage::handle);
    }

    public static void syncAll(MinecraftServer server, ChaosWorldData data) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), SyncMessage.from(data));
    }

    public static void syncPlayer(ServerPlayer player, ChaosWorldData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), SyncMessage.from(data));
    }

    public static void chooseDifficulty(ChaosDifficulty difficulty) {
        CHANNEL.sendToServer(new SetDifficultyMessage(difficulty.ordinal()));
    }

    public static class SetDifficultyMessage {
        private final int id;
        public SetDifficultyMessage(int id) { this.id = id; }
        public static void encode(SetDifficultyMessage msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.id); }
        public static SetDifficultyMessage decode(FriendlyByteBuf buf) { return new SetDifficultyMessage(buf.readVarInt()); }
        public static void handle(SetDifficultyMessage msg, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender != null && sender.getServer() != null) {
                    ChaosWorldData data = ChaosWorldData.get(sender.getServer());
                    data.setDifficulty(ChaosDifficulty.byId(msg.id));
                    syncAll(sender.getServer(), data);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class SyncMessage {
        private final int count;
        private final int ticks;
        private final int difficulty;
        private final int catalyst;
        private final String lastEvent;
        private final boolean lastGood;

        public SyncMessage(int count, int ticks, int difficulty, int catalyst, String lastEvent, boolean lastGood) {
            this.count = count;
            this.ticks = ticks;
            this.difficulty = difficulty;
            this.catalyst = catalyst;
            this.lastEvent = lastEvent;
            this.lastGood = lastGood;
        }

        public static SyncMessage from(ChaosWorldData data) {
            return new SyncMessage(data.getEventCount(), data.getTicksRemaining(),
                    data.getDifficulty().ordinal(), data.getCatalystCharges(),
                    data.getLastEvent(), data.wasLastGood());
        }

        public static void encode(SyncMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.count);
            buf.writeVarInt(msg.ticks);
            buf.writeVarInt(msg.difficulty);
            buf.writeVarInt(msg.catalyst);
            buf.writeUtf(msg.lastEvent, 256);
            buf.writeBoolean(msg.lastGood);
        }

        public static SyncMessage decode(FriendlyByteBuf buf) {
            return new SyncMessage(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readUtf(256), buf.readBoolean());
        }

        public static void handle(SyncMessage msg, Supplier<NetworkEvent.Context> context) {
            NetworkEvent.Context ctx = context.get();
            ctx.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.tim2012boy.chaosclock.client.ChaosClientData.apply(msg.count, msg.ticks,
                            msg.difficulty, msg.catalyst, msg.lastEvent, msg.lastGood)));
            ctx.setPacketHandled(true);
        }
    }
}
