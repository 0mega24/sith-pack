package com.direwolf20.justdirethings.common.items.datacomponents;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

/**
 * Replaces a 1.21 DataComponentType: one typed value under one key of the item stack tag.
 * Reads and writes go to the stack tag directly, without copies or caches.
 */
public final class NBTComponent<T> {
    @FunctionalInterface
    public interface Writer<T> {
        void write(CompoundTag tag, String key, T value);
    }

    private final String key;
    private final BiFunction<CompoundTag, String, T> reader;
    private final Writer<T> writer;

    public NBTComponent(String key, BiFunction<CompoundTag, String, T> reader, Writer<T> writer) {
        this.key = key;
        this.reader = reader;
        this.writer = writer;
    }

    public String key() {
        return key;
    }

    public boolean has(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(key);
    }

    @Nullable
    public T get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(key) ? reader.apply(tag, key) : null;
    }

    public T getOrDefault(ItemStack stack, T defaultValue) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(key) ? reader.apply(tag, key) : defaultValue;
    }

    /** A null value removes the key, as stack.set(component, null) did. */
    public void set(ItemStack stack, @Nullable T value) {
        if (value == null) {
            remove(stack);
            return;
        }
        writer.write(stack.getOrCreateTag(), key, value);
    }

    /** removeTagKey drops an empty tag, so the stack still stacks with a new one. */
    public void remove(ItemStack stack) {
        stack.removeTagKey(key);
    }
}
