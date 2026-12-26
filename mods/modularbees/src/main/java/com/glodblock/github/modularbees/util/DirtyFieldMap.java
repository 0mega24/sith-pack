package com.glodblock.github.modularbees.util;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.network.SMBFieldAutoUpdate;
import it.unimi.dsi.fastutil.shorts.Short2ReferenceMap;
import it.unimi.dsi.fastutil.shorts.Short2ReferenceOpenHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class DirtyFieldMap {

    private static final FieldCodec<Integer> INT = codec(FriendlyByteBuf::writeInt, FriendlyByteBuf::readInt);
    private static final FieldCodec<Double> DOUBLE = codec(FriendlyByteBuf::writeDouble, FriendlyByteBuf::readDouble);
    private static final FieldCodec<Boolean> BOOL = codec(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    private static final FieldCodec<String> STRING = codec(FriendlyByteBuf::writeUtf, FriendlyByteBuf::readUtf);
    private static final FieldCodec<ItemStack> ITEM = codec(FriendlyByteBuf::writeItem, FriendlyByteBuf::readItem);
    private static final FieldCodec<FluidStack> FLUID = codec((b, f) -> f.writeToPacket(b), FluidStack::readFromPacket);
    private final Short2ReferenceMap<RemoteField<?>> fields = new Short2ReferenceOpenHashMap<>();

    public interface FieldCodec<X> {

        void encode(FriendlyByteBuf buf, X value);

        X decode(FriendlyByteBuf buf);

    }

    private static <X> FieldCodec<X> codec(BiConsumer<FriendlyByteBuf, X> writer, Function<FriendlyByteBuf, X> reader) {
        return new FieldCodec<>() {
            @Override
            public void encode(FriendlyByteBuf buf, X value) {
                writer.accept(buf, value);
            }

            @Override
            public X decode(FriendlyByteBuf buf) {
                return reader.apply(buf);
            }
        };
    }

    public boolean isEmpty() {
        return this.fields.isEmpty();
    }

    public boolean needSync() {
        if (this.isEmpty()) {
            return false;
        }
        for (var field : this.fields.values()) {
            if (field.needSync()) {
                return true;
            }
        }
        return false;
    }

    public <X> DirtyFieldMap add(int intID, Supplier<X> getter, Consumer<X> setter, FieldCodec<X> codec) {
        short id = (short) intID;
        if (id <= 0) {
            throw new IllegalArgumentException("Find invalid id: %s.".formatted(id));
        }
        if (this.fields.containsKey(id)) {
            throw new IllegalArgumentException("Find duplicate id: %s.".formatted(id));
        }
        this.fields.put(id, new RemoteField<>(getter, setter, codec));
        return this;
    }

    public SMBFieldAutoUpdate sendFullPacket(int id) {
        return new SMBFieldAutoUpdate(buf -> this.fieldUpdate(buf, true), id);
    }

    public SMBFieldAutoUpdate sendDeltaPacket(int id) {
        return new SMBFieldAutoUpdate(buf -> this.fieldUpdate(buf, false), id);
    }

    public void fieldSync(FriendlyByteBuf buf) {
        while (true) {
            var id = buf.readShort();
            if (id <= 0) {
                break;
            }
            var field = this.fields.get(id);
            if (field == null) {
                ModularBees.LOGGER.warn("Find invalid sync id: %s".formatted(id));
                break;
            }
            field.sync(buf);
        }
    }

    public void fieldUpdate(FriendlyByteBuf buf, boolean fullUpdate) {
        for (var e : this.fields.short2ReferenceEntrySet()) {
            var field = e.getValue();
            if (!fullUpdate && !field.needSync()) {
                continue;
            }
            buf.writeShort(e.getShortKey());
            field.sendUpdate(buf);
        }
        buf.writeShort(-1);
    }

    // Basic types
    public DirtyFieldMap addInt(int id, Supplier<Integer> getter, Consumer<Integer> setter) {
        return this.add(id, getter, setter, INT);
    }

    public DirtyFieldMap addDouble(int id, Supplier<Double> getter, Consumer<Double> setter) {
        return this.add(id, getter, setter, DOUBLE);
    }

    public DirtyFieldMap addBool(int id, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return this.add(id, getter, setter, BOOL);
    }

    public DirtyFieldMap addString(int id, Supplier<String> getter, Consumer<String> setter) {
        return this.add(id, getter, setter, STRING);
    }

    public <E extends Enum<E>> DirtyFieldMap addEnum(int id, Class<E> type, Supplier<E> getter, Consumer<E> setter) {
        return this.add(id, getter, setter, EnumStreamCodec.of(type));
    }

    // Minecraft types
    public DirtyFieldMap addItem(int id, Supplier<ItemStack> getter, Consumer<ItemStack> setter) {
        return this.add(id, getter, setter, ITEM);
    }

    public DirtyFieldMap addFluid(int id, Supplier<FluidStack> getter, Consumer<FluidStack> setter) {
        return this.add(id, getter, setter, FLUID);
    }

    private static class RemoteField<X> {

        private X remoteValue;
        private final Supplier<X> getter;
        private final Consumer<X> setter;
        private final FieldCodec<X> codec;

        RemoteField(Supplier<X> getter, Consumer<X> setter, FieldCodec<X> codec) {
            this.getter = getter;
            this.setter = setter;
            this.codec = codec;
        }

        boolean needSync() {
            return !Objects.equals(this.getter.get(), this.remoteValue);
        }

        void sync(FriendlyByteBuf buf) {
            this.remoteValue = this.codec.decode(buf);
            this.setter.accept(this.remoteValue);
        }

        void sendUpdate(FriendlyByteBuf buf) {
            this.codec.encode(buf, this.getter.get());
        }

    }

    private static class EnumStreamCodec<E extends Enum<E>> implements FieldCodec<E> {

        private E[] values;
        private static final IdentityHashMap<Class<?>, EnumStreamCodec<? extends Enum<?>>> CACHE = new IdentityHashMap<>();

        @SuppressWarnings("unchecked")
        static <E extends Enum<E>> EnumStreamCodec<E> of(Class<E> clazz) {
            if (CACHE.containsKey(clazz)) {
                return (EnumStreamCodec<E>) CACHE.get(clazz);
            }
            EnumStreamCodec<E> codec = new EnumStreamCodec<>();
            codec.values = clazz.getEnumConstants();
            CACHE.put(clazz, codec);
            return codec;
        }

        @Override
        public E decode(FriendlyByteBuf buf) {
            return this.values[buf.readShort()];
        }

        @Override
        public void encode(FriendlyByteBuf buf, E value) {
            buf.writeShort(value.ordinal());
        }

    }

}
