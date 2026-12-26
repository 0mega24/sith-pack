package com.direwolf20.justdirethings.client.particles.glitterparticle;

import com.direwolf20.justdirethings.client.particles.ModParticles;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

import javax.annotation.Nonnull;

public class GlitterParticleData implements ParticleOptions {
    public static final Codec<GlitterParticleData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("partType").forGetter(p -> p.partType),
                    Codec.DOUBLE.fieldOf("targetX").forGetter(p -> p.targetX),
                    Codec.DOUBLE.fieldOf("targetY").forGetter(p -> p.targetY),
                    Codec.DOUBLE.fieldOf("targetZ").forGetter(p -> p.targetZ),
                    Codec.FLOAT.fieldOf("size").forGetter(p -> p.size),
                    Codec.FLOAT.fieldOf("r").forGetter(p -> p.r),
                    Codec.FLOAT.fieldOf("g").forGetter(p -> p.g),
                    Codec.FLOAT.fieldOf("b").forGetter(p -> p.b),
                    Codec.FLOAT.fieldOf("a").forGetter(p -> p.a),
                    Codec.FLOAT.fieldOf("maxAgeMul").forGetter(p -> p.maxAgeMul),
                    Codec.BOOL.fieldOf("depthTest").forGetter(p -> p.depthTest)
            ).apply(instance, GlitterParticleData::new));

    public final float size;
    public final float r, g, b, a;
    public final float maxAgeMul;
    public final boolean depthTest;
    public final double targetX;
    public final double targetY;
    public final double targetZ;
    public final String partType;

    public static GlitterParticleData playerparticle(String type, double targetX, double targetY, double targetZ, float size, float r, float g, float b) {
        return playerparticle(type, targetX, targetY, targetZ, size, r, g, b, 1);
    }

    public static GlitterParticleData playerparticle(String type, double targetX, double targetY, double targetZ, float size, float r, float g, float b, float maxAgeMul) {
        return playerparticle(type, targetX, targetY, targetZ, size, r, g, b, 1f, maxAgeMul, true);
    }

    public static GlitterParticleData playerparticle(String type, double targetX, double targetY, double targetZ, float size, float r, float g, float b, boolean depth) {
        return playerparticle(type, targetX, targetY, targetZ, size, r, g, b, 1f, 1, depth);
    }

    public static GlitterParticleData playerparticle(String type, double targetX, double targetY, double targetZ, float size, float r, float g, float b, float a, float maxAgeMul, boolean depthTest) {
        return new GlitterParticleData(type, targetX, targetY, targetZ, size, r, g, b, a, maxAgeMul, depthTest);
    }

    private GlitterParticleData(String type, double targetX, double targetY, double targetZ, float size, float r, float g, float b, float a, float maxAgeMul, boolean depthTest) {
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.size = size;
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        this.maxAgeMul = maxAgeMul;
        this.depthTest = depthTest;
        this.partType = type;
    }


    @Nonnull
    @Override
    public ParticleType<GlitterParticleData> getType() {
        return ModParticles.GLITTERPARTICLE.get();
    }

    public float getSize() {
        return size;
    }

    public float getR() {
        return r;
    }

    public float getG() {
        return g;
    }

    public float getB() {
        return b;
    }

    public float getA() {
        return a;
    }

    public float getMaxAgeMul() {
        return maxAgeMul;
    }

    public boolean isDepthTest() {
        return depthTest;
    }

    public double getTargetX() {
        return targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public double getTargetZ() {
        return targetZ;
    }

    public String getPartType() {
        return partType;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.partType);
        buffer.writeDouble(this.targetX);
        buffer.writeDouble(this.targetY);
        buffer.writeDouble(this.targetZ);
        buffer.writeFloat(this.size);
        buffer.writeFloat(this.r);
        buffer.writeFloat(this.g);
        buffer.writeFloat(this.b);
        buffer.writeFloat(this.a);
        buffer.writeFloat(this.maxAgeMul);
        buffer.writeBoolean(this.depthTest);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()) + " " + this.partType + " " + this.targetX + " " + this.targetY + " " + this.targetZ
                + " " + this.size + " " + this.r + " " + this.g + " " + this.b + " " + this.a + " " + this.maxAgeMul + " " + this.depthTest;
    }

    public static final ParticleOptions.Deserializer<GlitterParticleData> DESERIALIZER = new ParticleOptions.Deserializer<GlitterParticleData>() {
        @Override
        public GlitterParticleData fromCommand(ParticleType<GlitterParticleData> particleTypeIn, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            String partType = reader.readString();
            reader.expect(' ');
            double targetX = reader.readDouble();
            reader.expect(' ');
            double targetY = reader.readDouble();
            reader.expect(' ');
            double targetZ = reader.readDouble();
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            float r = reader.readFloat();
            reader.expect(' ');
            float g = reader.readFloat();
            reader.expect(' ');
            float b = reader.readFloat();
            reader.expect(' ');
            float a = reader.readFloat();
            reader.expect(' ');
            float maxAgeMul = reader.readFloat();
            reader.expect(' ');
            boolean depthTest = reader.readBoolean();
            return new GlitterParticleData(partType, targetX, targetY, targetZ, size, r, g, b, a, maxAgeMul, depthTest);
        }

        @Override
        public GlitterParticleData fromNetwork(ParticleType<GlitterParticleData> particleTypeIn, FriendlyByteBuf buffer) {
            return new GlitterParticleData(buffer.readUtf(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readBoolean());
        }
    };
}
