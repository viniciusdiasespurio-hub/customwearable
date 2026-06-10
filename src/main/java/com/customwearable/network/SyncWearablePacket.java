package com.customwearable.network;

import com.customwearable.capability.WearableCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Enviado pelo SERVIDOR para o CLIENTE para manter a capability sincronizada.
 */
public class SyncWearablePacket {

    private final UUID        playerUUID;
    private final CompoundTag data;

    public SyncWearablePacket(UUID playerUUID, CompoundTag data) {
        this.playerUUID = playerUUID;
        this.data       = data;
    }

    public static void encode(SyncWearablePacket pkt, FriendlyByteBuf buf) {
        buf.writeUUID(pkt.playerUUID);
        buf.writeNbt(pkt.data);
    }

    public static SyncWearablePacket decode(FriendlyByteBuf buf) {
        return new SyncWearablePacket(buf.readUUID(), buf.readNbt());
    }

    public static void handle(SyncWearablePacket pkt,
                              Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> handleClient(pkt));
        ctx.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleClient(SyncWearablePacket pkt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Player player = mc.level.getPlayerByUUID(pkt.playerUUID);
        if (player == null) return;

        player.getCapability(WearableCapability.CAPABILITY)
                .ifPresent(cap -> cap.deserializeNBT(pkt.data));
    }
}
