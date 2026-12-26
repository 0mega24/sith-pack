package com.direwolf20.justdirethings.client.particles.gooexplodeparticle;

import com.direwolf20.justdirethings.client.particles.ModParticles;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class GooExplodeParticleData implements ParticleOptions {
    public static final Codec<GooExplodeParticleData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ItemStack.CODEC.fieldOf("itemStack").forGetter(GooExplodeParticleData::getItemStack)
            ).apply(instance, GooExplodeParticleData::new));

    private final ItemStack itemStack;

    public GooExplodeParticleData(ItemStack itemStack) {
        this.itemStack = itemStack.copy(); //Forge: Fix stack updating after the fact causing particle changes.
    }

    @Nonnull
    @Override
    public ParticleType<GooExplodeParticleData> getType() {
        return ModParticles.GOOEXPLODEPARTICLE.get();
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeItem(this.itemStack);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()) + " " + new ItemInput(this.itemStack.getItem().builtInRegistryHolder(), this.itemStack.getTag()).serialize();
    }

    public static final ParticleOptions.Deserializer<GooExplodeParticleData> DESERIALIZER = new ParticleOptions.Deserializer<GooExplodeParticleData>() {
        @Override
        public GooExplodeParticleData fromCommand(ParticleType<GooExplodeParticleData> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            ItemParser.ItemResult itemResult = ItemParser.parseForItem(BuiltInRegistries.ITEM.asLookup(), reader);
            ItemStack itemStack = new ItemInput(itemResult.item(), itemResult.nbt()).createItemStack(1, false);
            return new GooExplodeParticleData(itemStack);
        }

        @Override
        public GooExplodeParticleData fromNetwork(ParticleType<GooExplodeParticleData> particleTypeIn, FriendlyByteBuf buffer) {
            return new GooExplodeParticleData(buffer.readItem());
        }
    };
}
