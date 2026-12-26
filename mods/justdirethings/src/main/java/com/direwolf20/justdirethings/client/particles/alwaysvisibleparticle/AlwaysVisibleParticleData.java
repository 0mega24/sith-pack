package com.direwolf20.justdirethings.client.particles.alwaysvisibleparticle;

import com.direwolf20.justdirethings.client.particles.ModParticles;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class AlwaysVisibleParticleData implements ParticleOptions {
    public static final Codec<AlwaysVisibleParticleData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                            ResourceLocation.CODEC.fieldOf("resourceLocation").forGetter(AlwaysVisibleParticleData::getResourceLocation)
                    )
                    .apply(instance, AlwaysVisibleParticleData::new)
    );

    ResourceLocation resourceLocation;

    public AlwaysVisibleParticleData(ResourceLocation resourceLocation) {
        this.resourceLocation = resourceLocation;
    }

    public ResourceLocation getResourceLocation() {
        return resourceLocation;
    }

    @Override
    public ParticleType<?> getType() {
        return ModParticles.ALWAYSVISIBLEPARTICLE.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(resourceLocation);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()) + " " + resourceLocation;
    }

    public static final ParticleOptions.Deserializer<AlwaysVisibleParticleData> DESERIALIZER = new ParticleOptions.Deserializer<AlwaysVisibleParticleData>() {
        @Override
        public AlwaysVisibleParticleData fromCommand(ParticleType<AlwaysVisibleParticleData> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            String resourceLocation = reader.readString();
            return new AlwaysVisibleParticleData(new ResourceLocation(resourceLocation));
        }

        @Override
        public AlwaysVisibleParticleData fromNetwork(ParticleType<AlwaysVisibleParticleData> particleTypeIn, FriendlyByteBuf buffer) {
            return new AlwaysVisibleParticleData(buffer.readResourceLocation());
        }
    };
}
