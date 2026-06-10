package com.customwearable.renderer;

import com.customwearable.capability.WearableCapability;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.List;

public class WearableRenderLayer<T extends LivingEntity,
        M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public WearableRenderLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack,
                       MultiBufferSource bufferSource,
                       int packedLight,
                       T entity,
                       float limbSwing,
                       float limbSwingAmount,
                       float partialTick,
                       float ageInTicks,
                       float netHeadYaw,
                       float headPitch) {

        entity.getCapability(WearableCapability.CAPABILITY).ifPresent(cap -> {
            for (int slot = 0; slot < 4; slot++) {
                List<WearableCapability.WearableEntry> entries = cap.getSlot(slot);
                for (int i = 0; i < entries.size(); i++) {
                    renderEntry(poseStack, bufferSource, packedLight,
                            entity, entries.get(i), slot, i);
                }
            }
        });
    }

    private void renderEntry(PoseStack poseStack,
                             MultiBufferSource bufferSource,
                             int packedLight,
                             T entity,
                             WearableCapability.WearableEntry entry,
                             int slot,
                             int itemIndex) {

        poseStack.pushPose();

        // Posição base por slot (em unidades de bloco, y=0 é o chão do jogador)
        // O modelo humanoide padrão: cabeça ~1.5, peito ~1.0, cintura ~0.5, pés ~0
        switch (slot) {
            case 0 -> { // Cabeça
                poseStack.translate(0.0, 1.45 + (itemIndex * 0.05), 0.0);
                poseStack.mulPose(Axis.YP.rotationDegrees(entity.yBodyRot));
            }
            case 1 -> { // Peitoral
                poseStack.translate(0.0, 1.05 + (itemIndex * 0.05), 0.0);
                poseStack.mulPose(Axis.YP.rotationDegrees(entity.yBodyRot));
            }
            case 2 -> { // Calças
                poseStack.translate(0.0, 0.6 + (itemIndex * 0.05), 0.0);
                poseStack.mulPose(Axis.YP.rotationDegrees(entity.yBodyRot));
            }
            case 3 -> { // Botas
                poseStack.translate(0.0, 0.1 + (itemIndex * 0.05), 0.0);
                poseStack.mulPose(Axis.YP.rotationDegrees(entity.yBodyRot));
            }
        }

        // Offset personalizado do usuário
        poseStack.translate(entry.offsetX, entry.offsetY, entry.offsetZ);

        // Aplica a escala configurada
        poseStack.scale(entry.scale, entry.scale, entry.scale);

        // Renderiza o item no contexto de cabeça (HEAD) para aparência adequada
        Minecraft.getInstance().getItemRenderer().renderStatic(
                entry.stack,
                ItemDisplayContext.HEAD,
                packedLight,
                0xF000F0,
                poseStack,
                bufferSource,
                entity.level(),
                entity.getId() + slot * 100 + itemIndex
        );

        poseStack.popPose();
    }
}
