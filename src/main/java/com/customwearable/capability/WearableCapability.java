package com.customwearable.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;

import java.util.*;

@AutoRegisterCapability
public class WearableCapability implements ICapabilitySerializable<CompoundTag> {

    public static final Capability<WearableCapability> CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {});

    // 4 slots: 0=cabeça, 1=peitoral, 2=calças, 3=botas
    private final Map<Integer, List<WearableEntry>> slots = new HashMap<>();
    private final LazyOptional<WearableCapability> optional = LazyOptional.of(() -> this);

    // ─── Entry ────────────────────────────────────────────────────────────────
    public static class WearableEntry {
        public ItemStack stack;
        public float scale;
        public float offsetX, offsetY, offsetZ;

        public WearableEntry(ItemStack stack, float scale) {
            this.stack   = stack.copy();
            this.scale   = clampScale(scale);
            this.offsetX = 0f;
            this.offsetY = 0f;
            this.offsetZ = 0f;
        }

        private static float clampScale(float v) {
            return Math.max(0.1f, Math.min(3.0f, v));
        }

        public CompoundTag toNBT() {
            CompoundTag tag = new CompoundTag();
            tag.put("item",    stack.save(new CompoundTag()));
            tag.putFloat("scale",   scale);
            tag.putFloat("offsetX", offsetX);
            tag.putFloat("offsetY", offsetY);
            tag.putFloat("offsetZ", offsetZ);
            return tag;
        }

        public static WearableEntry fromNBT(CompoundTag tag) {
            ItemStack stack = ItemStack.of(tag.getCompound("item"));
            WearableEntry e = new WearableEntry(stack, tag.getFloat("scale"));
            e.offsetX = tag.getFloat("offsetX");
            e.offsetY = tag.getFloat("offsetY");
            e.offsetZ = tag.getFloat("offsetZ");
            return e;
        }
    }

    // ─── API pública ──────────────────────────────────────────────────────────
    public List<WearableEntry> getSlot(int slot) {
        return slots.computeIfAbsent(slot, k -> new ArrayList<>());
    }

    /** Retorna true se adicionou com sucesso (limite = 3 por slot). */
    public boolean addToSlot(int slot, ItemStack stack, float scale) {
        List<WearableEntry> list = getSlot(slot);
        if (list.size() >= 3) return false;
        list.add(new WearableEntry(stack, scale));
        return true;
    }

    /** Retorna true se removeu com sucesso. */
    public boolean removeFromSlot(int slot, int index) {
        List<WearableEntry> list = getSlot(slot);
        if (index < 0 || index >= list.size()) return false;
        list.remove(index);
        return true;
    }

    public void setScale(int slot, int index, float scale) {
        List<WearableEntry> list = getSlot(slot);
        if (index >= 0 && index < list.size()) {
            list.get(index).scale = Math.max(0.1f, Math.min(3.0f, scale));
        }
    }

    public void copyFrom(WearableCapability other) {
        slots.clear();
        for (int i = 0; i < 4; i++) {
            List<WearableEntry> src = other.getSlot(i);
            if (!src.isEmpty()) {
                List<WearableEntry> dst = new ArrayList<>();
                for (WearableEntry e : src) dst.add(WearableEntry.fromNBT(e.toNBT()));
                slots.put(i, dst);
            }
        }
    }

    // ─── Capability ───────────────────────────────────────────────────────────
    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return CAPABILITY.orEmpty(cap, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag root = new CompoundTag();
        for (int i = 0; i < 4; i++) {
            List<WearableEntry> list = slots.getOrDefault(i, Collections.emptyList());
            if (!list.isEmpty()) {
                ListTag lt = new ListTag();
                for (WearableEntry e : list) lt.add(e.toNBT());
                root.put("slot_" + i, lt);
            }
        }
        return root;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        slots.clear();
        for (int i = 0; i < 4; i++) {
            String key = "slot_" + i;
            if (tag.contains(key, Tag.TAG_LIST)) {
                ListTag lt = tag.getList(key, Tag.TAG_COMPOUND);
                List<WearableEntry> list = new ArrayList<>();
                for (int j = 0; j < lt.size(); j++) {
                    list.add(WearableEntry.fromNBT(lt.getCompound(j)));
                }
                slots.put(i, list);
            }
        }
    }
}
