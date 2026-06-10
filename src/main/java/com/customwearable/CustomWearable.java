package com.customwearable;

import com.customwearable.capability.WearableCapability;
import com.customwearable.event.WearableClientEvents;
import com.customwearable.event.WearableEvents;
import com.customwearable.network.WearableNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CustomWearable.MODID)
public class CustomWearable {

    public static final String MODID = "customwearable";
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public CustomWearable() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();

        bus.addListener(this::commonSetup);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(this::clientSetup);
        }

        MinecraftForge.EVENT_BUS.register(new WearableEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            WearableNetwork.register();
            LOGGER.info("[CustomWearable] Rede registrada!");
        });
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        MinecraftForge.EVENT_BUS.register(new WearableClientEvents());
        LOGGER.info("[CustomWearable] Cliente configurado!");
    }
}
