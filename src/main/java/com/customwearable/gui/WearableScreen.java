package com.customwearable.gui;

import com.customwearable.capability.WearableCapability;
import com.customwearable.network.WearableNetwork;
import com.customwearable.network.WearablePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class WearableScreen extends Screen {

    // ─── Estado ───────────────────────────────────────────────────────────────
    private int   selectedSlot = 0;
    private EditBox scaleInput;

    private static final String[] SLOT_NAMES  = { "Cabeça", "Peitoral", "Calças", "Botas" };
    private static final int[]    SLOT_COLORS = { 0xFFADD8E6, 0xFFFFA07A, 0xFF98FB98, 0xFFDDA0DD };

    // Dimensões do painel central
    private static final int PANEL_W = 340;
    private static final int PANEL_H = 220;

    public WearableScreen() {
        super(Component.literal("Custom Wearable"));
    }

    // ─── Init ─────────────────────────────────────────────────────────────────
    @Override
    protected void init() {
        int cx = (width  - PANEL_W) / 2;
        int cy = (height - PANEL_H) / 2;

        // Botões de seleção de slot (coluna esquerda)
        for (int i = 0; i < 4; i++) {
            final int si = i;
            addRenderableWidget(
                Button.builder(Component.literal(SLOT_NAMES[i]),
                        btn -> selectedSlot = si)
                    .pos(cx + 8, cy + 30 + i * 26)
                    .size(90, 22)
                    .build()
            );
        }

        // Campo de escala
        addRenderableWidget(
            Button.builder(Component.literal("?"),
                    btn -> showScaleHelp())
                .pos(cx + 108 + 64, cy + 30)
                .size(20, 20)
                .build()
        );

        scaleInput = new EditBox(font,
                cx + 108, cy + 30, 62, 20,
                Component.literal("Escala (0.1 ~ 3.0)"));
        scaleInput.setMaxLength(6);
        scaleInput.setValue("1.0");
        addRenderableWidget(scaleInput);

        // Botão: adicionar item da mão
        addRenderableWidget(
            Button.builder(Component.literal("+ Adicionar item da mão"),
                    btn -> addItemFromHand())
                .pos(cx + 108, cy + 58)
                .size(180, 20)
                .build()
        );

        // Botões remover (3 slots por linha)
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            addRenderableWidget(
                Button.builder(Component.literal("Remover #" + (i + 1)),
                        btn -> removeItem(idx))
                    .pos(cx + 108, cy + 86 + i * 24)
                    .size(120, 20)
                    .build()
            );
        }

        // Botão: ajustar escala do item selecionado
        addRenderableWidget(
            Button.builder(Component.literal("Aplicar escala"),
                    btn -> applyScale())
                .pos(cx + 238, cy + 86)
                .size(90, 20)
                .build()
        );

        // Fechar
        addRenderableWidget(
            Button.builder(Component.literal("Fechar"),
                    btn -> onClose())
                .pos(cx + PANEL_W - 70, cy + PANEL_H - 28)
                .size(62, 20)
                .build()
        );
    }

    // ─── Render ───────────────────────────────────────────────────────────────
    @Override
    public void render(GuiGraphics g, int mx, int my, float partialTick) {
        renderBackground(g, mx, my, partialTick);

        int cx = (width  - PANEL_W) / 2;
        int cy = (height - PANEL_H) / 2;

        // Fundo do painel
        g.fill(cx, cy, cx + PANEL_W, cy + PANEL_H, 0xCC1A1A2E);
        g.renderOutline(cx, cy, PANEL_W, PANEL_H, 0xFF4A90D9);

        // Título
        g.drawCenteredString(font,
                "✦ Custom Wearable ✦",
                cx + PANEL_W / 2, cy + 8, 0xFFFFD700);

        // Separator
        g.fill(cx + 4, cy + 20, cx + PANEL_W - 4, cy + 21, 0xFF4A90D9);

        // Rótulo escala
        g.drawString(font, "Escala:", cx + 108, cy + 18, 0xFFAAAAFF);

        // Slot atual destacado
        g.fill(cx + 6, cy + 28 + selectedSlot * 26,
               cx + 100, cy + 52 + selectedSlot * 26,
               SLOT_COLORS[selectedSlot] & 0x33FFFFFF | 0x44000000);

        // Lista de itens no slot selecionado
        renderSlotItems(g, cx, cy);

        super.render(g, mx, my, partialTick);
    }

    private void renderSlotItems(GuiGraphics g, int cx, int cy) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        g.drawString(font,
                "Itens no slot '" + SLOT_NAMES[selectedSlot] + "':",
                cx + 108, cy + 162, 0xFFCCCCCC);

        player.getCapability(WearableCapability.CAPABILITY).ifPresent(cap -> {
            List<WearableCapability.WearableEntry> entries = cap.getSlot(selectedSlot);

            if (entries.isEmpty()) {
                g.drawString(font, "(vazio)", cx + 108, cy + 174, 0xFF666666);
                return;
            }

            for (int i = 0; i < entries.size(); i++) {
                WearableCapability.WearableEntry e = entries.get(i);
                // Ícone do item
                g.renderItem(e.stack, cx + 108 + i * 80, cy + 172);
                // Nome curto + escala
                String label = "#" + (i + 1) + " x" + String.format("%.1f", e.scale);
                g.drawString(font, label, cx + 128 + i * 80, cy + 176, 0xFFFFFFFF);
            }
        });
    }

    // ─── Ações ────────────────────────────────────────────────────────────────
    private void addItemFromHand() {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            // feedback visual simples
            setTitle(Component.literal("Segure um item na mão!"));
            return;
        }

        float scale = parseScale();
        WearableNetwork.CHANNEL.sendToServer(
                new WearablePacket(selectedSlot, 0, held, scale, false)
        );
    }

    private void removeItem(int index) {
        WearableNetwork.CHANNEL.sendToServer(
                new WearablePacket(selectedSlot, index, ItemStack.EMPTY, 1.0f, true)
        );
    }

    private void applyScale() {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        float scale = parseScale();
        player.getCapability(WearableCapability.CAPABILITY).ifPresent(cap -> {
            List<WearableCapability.WearableEntry> entries = cap.getSlot(selectedSlot);
            for (int i = 0; i < entries.size(); i++) {
                // Envia pacote para atualizar a escala (remove e readiciona)
                WearableCapability.WearableEntry e = entries.get(i);
                WearableNetwork.CHANNEL.sendToServer(
                        new WearablePacket(selectedSlot, i, e.stack, scale, false)
                );
            }
        });
    }

    private float parseScale() {
        try {
            float v = Float.parseFloat(scaleInput.getValue().replace(",", "."));
            return Math.max(0.1f, Math.min(3.0f, v));
        } catch (NumberFormatException e) {
            return 1.0f;
        }
    }

    private void showScaleHelp() {
        // Simplesmente coloca um exemplo no campo
        scaleInput.setValue("1.0");
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
