package com.customwearable.network;

import com.customwearable.CustomWearable;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class WearableNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CustomWearable.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int nextId = 0;

    public static void register() {
        // Pacote: adicionar/remover item de slot
        CHANNEL.registerMessage(nextId++,
                WearablePacket.class,
                WearablePacket::encode,
                WearablePacket::decode,
                WearablePacket::handle
        );

        // Pacote: sincronizar capability do servidor para cliente
        CHANNEL.registerMessage(nextId++,
                SyncWearablePacket.class,
                SyncWearablePacket::encode,
                SyncWearablePacket::decode,
                SyncWearablePacket::handle
        );

        CustomWearable.LOGGER.info("[CustomWearable] Pacotes de rede registrados.");
    }
}
