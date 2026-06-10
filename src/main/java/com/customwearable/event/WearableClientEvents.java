package com.customwearable.event;

import com.customwearable.gui.WearableScreen;
import com.customwearable.renderer.WearableRenderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public class WearableClientEvents {

    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.customwearable.openmenu",
            GLFW.GLFW_KEY_V,
            "key.categories.customwearable"
    );

    public WearableClientEvents() {
        FMLJavaModLoadingContext.get().getModEventBus()
                .addListener(this::registerKeys);
        FMLJavaModLoadingContext.get().getModEventBus()
                .addListener(this::addRenderLayers);
    }

    public void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
    }

    @SuppressWarnings("unchecked")
    public void addRenderLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            LivingEntityRenderer<Player, ?> renderer = event.getSkin(skin);
            if (renderer instanceof PlayerRenderer pr) {
                pr.addLayer(new WearableRenderLayer<>(pr));
            }
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.Key event) {
        if (OPEN_MENU.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null) {
                mc.setScreen(new WearableScreen());
            }
        }
    }
}
