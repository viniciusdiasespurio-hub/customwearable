package com.customwearable.event;

import com.customwearable.CustomWearable;
import com.customwearable.capability.WearableCapability;
import com.customwearable.network.SyncWearablePacket;
import com.customwearable.network.WearableNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

public class WearableEvents {

    private static final ResourceLocation CAP_KEY =
            new ResourceLocation(CustomWearable.MODID, "wearable");

    // Anexa a capability a todo jogador
    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(WearableCapability.CAPABILITY).isPresent()) {
                event.addCapability(CAP_KEY, new WearableCapability());
            }
        }
    }

    // Copia os dados ao morrer e respawnar
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;

        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(WearableCapability.CAPABILITY).ifPresent(oldCap ->
                event.getEntity().getCapability(WearableCapability.CAPABILITY)
                        .ifPresent(newCap -> newCap.copyFrom(oldCap))
        );
        event.getOriginal().invalidateCaps();
    }

    // Sincroniza para o cliente ao entrar no servidor
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        sp.getCapability(WearableCapability.CAPABILITY).ifPresent(cap -> {
            SyncWearablePacket pkt = new SyncWearablePacket(sp.getUUID(), cap.serializeNBT());
            WearableNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), pkt);
        });
    }

    // Sincroniza ao mudar de dimensão
    @SubscribeEvent
    public void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        sp.getCapability(WearableCapability.CAPABILITY).ifPresent(cap -> {
            SyncWearablePacket pkt = new SyncWearablePacket(sp.getUUID(), cap.serializeNBT());
            WearableNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp), pkt);
        });
    }
}
