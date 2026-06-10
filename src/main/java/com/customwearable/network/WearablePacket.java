package com.customwearable.network;

import com.customwearable.capability.WearableCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/**
 * Enviado pelo CLIENTE para o SERVIDOR quando o jogador
 * adiciona ou remove um item no menu de wearables.
 */
public class WearablePacket {

    private final int     slot;
    private final int     index;
    private final ItemStack stack;
    private final float   scale;
    private final boolean remove;

    public WearablePacket(int slot, int index, ItemStack stack,
                          float scale, boolean remove) {
        this.slot   = slot;
        this.index  = index;
        this.stack  = stack;
        this.scale  = scale;
        this.remove = remove;
    }

    // ─── Serialização ─────────────────────────────────────────────────────────
    public static void encode(WearablePacket pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.slot);
        buf.writeInt(pkt.index);
        buf.writeItem(pkt.stack);
        buf.writeFloat(pkt.scale);
        buf.writeBoolean(pkt.remove);
    }

    public static WearablePacket decode(FriendlyByteBuf buf) {
        return new WearablePacket(
                buf.readInt(),
                buf.readInt(),
                buf.readItem(),
                buf.readFloat(),
                buf.readBoolean()
        );
    }

    // ─── Handler (executa no servidor) ────────────────────────────────────────
    public static void handle(WearablePacket pkt,
                              Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            player.getCapability(WearableCapability.CAPABILITY).ifPresent(cap -> {
                if (pkt.remove) {
                    cap.removeFromSlot(pkt.slot, pkt.index);
                } else {
                    cap.addToSlot(pkt.slot, pkt.stack, pkt.scale);
                }

                // Sincroniza de volta para o cliente após a mudança
                SyncWearablePacket sync = new SyncWearablePacket(
                        player.getUUID(), cap.serializeNBT()
                );
                WearableNetwork.CHANNEL.send(
                        PacketDistributor.PLAYER.with(() -> player), sync
                );
            });
        });
        ctx.get().setPacketHandled(true);
    }
}
