package dev.omega.sithcompanion.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.machine.BigMachine;
import dev.omega.sithcompanion.machine.Design;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Plays the effects of the big machines from their files. Not complete: nothing. Complete: only what is marked idle, and it does
 * not turn. Working: everything. Light is drawn in the "eyes" layer, so it glows with and without shaders.
 * A shape is built once and stays on the graphics card, see {@link Mesh}. A frame only sends where it is and its color.
 */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class MachineShow {
    private static final int FULL = LightTexture.FULL_BRIGHT, FAR = 192, NEAR = 96;
    private static final int[][] DIR = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    /** The two directions along each face, so that its corners go around it the way the game wants. */
    private static final int[][] SIDE = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {-1, 0, 0}}, RISE = {{0, 1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {0, 1, 0}, {0, 1, 0}};
    private static final int STEPS = 12;
    private static final Matrix4f ONE = new Matrix4f();
    private static final int[][] SQUARE = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
    private static final int[][] CORNER = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
    private static final Map<BigMachine, State> SEEN = new WeakHashMap<>();
    private static final Map<String, Show> SHOWS = new HashMap<>();

    private MachineShow() {}

    /** A machine in the world tells that it is there. */
    public static void see(BigMachine m) {
        State s = SEEN.computeIfAbsent(m, k -> new State());
        s.told = m.getLevel().getGameTime();
        MachineSound.tick(m);
    }

    private static final class State {
        /** 0: asleep, 1: at work. run: seconds of motion. */
        float power, run, last;
        long told;
    }

    // ---- the files

    private static final class Paint {
        String s, k;
        int g;
    }

    private static final class Show {
        Map<String, Paint> mats;
        List<List<JsonObject>> fx;
        transient List<List<Fx>> ready;

        static Show of(String id) {
            return SHOWS.computeIfAbsent(id, n -> {
                Show s = Design.json("/assets/sithcompanion/machines/" + n + ".json", Show.class);
                s.ready = s.fx.stream().map(l -> l.stream().map(o -> new Fx(o, s)).toList()).toList();
                return s;
            });
        }
    }

    private static final class Fx {
        final String type, mode, kind;
        final boolean idle;
        final float[] at, tilt, a3, b3, f, c, c2, halo;
        final float r, r0, r2, w, h, a, spin, bob, beat, scale, speed, min, max, len, n, size, turns, hr, breathe, gap, seed, star, sy, cells, ph, fronts;
        /** vox: x y z faces material, five numbers for each block */
        final float[] blocks;
        final Paint[] paints;
        final Quaternionf turn;
        /** The shapes of this effect that are on the graphics card. */
        final Map<Integer, Mesh> made = new HashMap<>();

        Fx(JsonObject o, Show show) {
            type = o.get("type").getAsString();
            mode = o.has("mode") ? o.get("mode").getAsString() : "";
            kind = o.has("kind") ? o.get("kind").getAsString() : "rune";
            idle = o.has("idle") && num(o, "idle", 0) > 0;
            at = arr(o, "at", new float[3]);
            tilt = arr(o, "tilt", new float[3]);
            boolean bolt = type.equals("bolt");
            a3 = bolt ? arr(o, "a", null) : null;
            b3 = bolt ? arr(o, "b", null) : null;
            f = arr(o, "f", null);
            c = color(o, "c", "#ffffff");
            c2 = color(o, "c2", "#ffffff");
            halo = o.has("halo") ? color(o, "halo", "") : null;
            float[] rot = arr(o, "rot", null);
            turn = rot == null ? null : new Quaternionf().rotationXYZ(rot[0] - Mth.HALF_PI, rot[1], rot[2]);
            r = num(o, "r", 1);
            r0 = num(o, "r0", 0);
            r2 = num(o, "r2", r);
            w = num(o, "w", type.equals("ring") ? .12F : 1);
            h = num(o, "h", 1);
            a = bolt ? 1 : num(o, "a", type.equals("beam") ? .5F : .9F);
            spin = num(o, "spin", 0);
            bob = num(o, "bob", 0);
            beat = num(o, "beat", 0);
            scale = num(o, "scale", 1);
            speed = num(o, "speed", type.equals("motes") ? .12F : mode.equals("pulse") ? 1 : .4F);
            min = num(o, "min", .12F);
            max = num(o, "max", 1);
            len = num(o, "len", .15F);
            n = num(o, "n", type.equals("motes") ? 60 : type.equals("band") ? 24 : bolt ? 0 : 1);
            size = num(o, "size", .9F);
            turns = num(o, "turns", 2);
            hr = num(o, "hr", 5);
            breathe = num(o, "breathe", 0);
            gap = num(o, "gap", 0);
            seed = num(o, "seed", 0);
            star = num(o, "star", 7);
            sy = num(o, "sy", 1);
            cells = num(o, "cells", 9);
            ph = num(o, "ph", -1);
            fronts = num(o, "fronts", 1);
            if (type.equals("vox")) {
                List<JsonElement> b = o.getAsJsonArray("b").asList();
                blocks = new float[b.size() * 5];
                for (int i = 0; i < b.size(); i++) for (int k = 0; k < 5; k++) blocks[i * 5 + k] = b.get(i).getAsJsonArray().get(k).getAsFloat();
                paints = o.getAsJsonArray("m").asList().stream().map(m -> show.mats.get(m.getAsString())).toArray(Paint[]::new);
            } else {
                blocks = null;
                paints = null;
            }
        }

        private static float num(JsonObject o, String k, float def) {
            return o.has(k) ? o.get(k).getAsFloat() : def;
        }

        private static float[] arr(JsonObject o, String k, float[] def) {
            if (!o.has(k)) return def;
            List<Float> out = new ArrayList<>();
            for (JsonElement e : o.getAsJsonArray(k)) {
                if (e.isJsonArray()) for (JsonElement i : e.getAsJsonArray()) out.add(i.getAsFloat());
                else out.add(e.getAsFloat());
            }
            float[] f = new float[out.size()];
            for (int i = 0; i < f.length; i++) f[i] = out.get(i);
            return f;
        }

        private static float[] color(JsonObject o, String k, String def) {
            int i = Integer.parseInt((o.has(k) ? o.get(k).getAsString() : def).substring(1), 16);
            return new float[] {i >> 16 & 255, i >> 8 & 255, i & 255};
        }
    }

    // ---- shapes on the graphics card

    private static VertexFormat format;
    private static boolean stale;

    /** One shape. Shaders use a longer kind of vertex, so all shapes are built again when somebody turns them on or off. */
    private static final class Mesh {
        final VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);

        Mesh(Consumer<VertexConsumer> fill) {
            BufferBuilder b = new BufferBuilder(1 << 12);
            b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
            fill.accept(b);
            buffer.bind();
            buffer.upload(b.end());
            VertexBuffer.unbind();
        }

        void draw(PoseStack p, RenderType type, float r, float g, float b, float a) {
            type.setupRenderState();
            RenderSystem.setShaderColor(Math.min(1, r), Math.min(1, g), Math.min(1, b), Math.min(1, a));
            buffer.bind();
            buffer.drawWithShader(new Matrix4f(RenderSystem.getModelViewMatrix()).mul(p.last().pose()), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            type.clearRenderState();
        }
    }

    private static Mesh mesh(Fx q, int key, Consumer<VertexConsumer> fill) {
        return q.made.computeIfAbsent(key, k -> new Mesh(fill));
    }

    /** Draws a shape in one color. k: how bright. */
    private static void tint(PoseStack p, Mesh m, RenderType type, float[] c, float k) {
        m.draw(p, type, c[0] / 255 * k, c[1] / 255 * k, c[2] / 255 * k, 1);
    }

    private static void refresh() {
        BufferBuilder probe = new BufferBuilder(256);
        probe.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
        BufferBuilder.RenderedBuffer now = probe.end();
        VertexFormat f = now.drawState().format();
        now.release();
        if (f == format && !stale) return;
        format = f;
        stale = false;
        for (Show s : SHOWS.values()) for (List<Fx> l : s.ready) for (Fx q : l) {
            q.made.values().forEach(m -> m.buffer.close());
            q.made.clear();
        }
    }

    /** A resource pack moves the pictures on the atlas. */
    @Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    static final class Atlas {
        @SubscribeEvent
        static void stitched(TextureStitchEvent.Post e) {
            stale = true;
        }
    }

    // ---- the two passes

    @SubscribeEvent
    public static void draw(RenderLevelStageEvent e) {
        boolean solid = e.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        // light has no depth, so clouds and water would cover it: it comes after them
        if (!solid && e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || SEEN.isEmpty()) return;
        // Shaders draw the world once more from the sun, without perspective. Light has no shadow
        if (e.getProjectionMatrix().m33() == 1) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 cam = e.getCamera().getPosition();
        long time = mc.level.getGameTime();
        if (solid) {
            if (stale || time % 20 == 0) refresh();
            if (!mc.level.effects().constantAmbientLight()) Lighting.setupLevel(new Matrix4f()); // the shapes do not turn with the camera
        }
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        SEEN.entrySet().removeIf(x -> x.getKey().getLevel() != mc.level || Math.abs(time - x.getValue().told) > 40 || x.getKey().isInValid());
        SEEN.forEach((m, s) -> {
            Design d = m.design;
            float now = (time % 72000 + e.getPartialTick()) / 20;
            if (solid) {
                float dt = Mth.clamp(now - s.last, 0, .25F);
                s.last = now;
                s.power = Mth.clamp(s.power + (m.getRecipeLogic().isWorking() ? dt : -dt) / 2.5F, 0, 1);
                s.run += dt * s.power;
            }
            int look = m.look();
            Quaternionf turn = turn(m);
            Vector3f mid = new Vector3f(d.mid).rotate(turn);
            Vec3 heart = Vec3.atCenterOf(m.getPos());
            Vec3 middle = heart.add(mid.x, mid.y, mid.z);
            double far = middle.distanceTo(cam);
            if (look == 0 || far > FAR + d.reach || !e.getFrustum().isVisible(new AABB(middle, middle).inflate(d.reach))) return;
            List<List<Fx>> all = Show.of(d.id).ready;
            PoseStack p = e.getPoseStack();
            p.pushPose();
            p.translate(heart.x - cam.x, heart.y - cam.y, heart.z - cam.z);
            p.mulPose(turn);
            Vector3f eye = cam.subtract(heart).toVector3f().rotate(new Quaternionf(turn).conjugate());
            for (Fx q : all.get(Math.min(look, all.size()) - 1)) {
                float k = q.idle ? 1 : s.power;
                if (k > .01F) one(p, b, q, eye, now, s, k, solid, far > NEAR + d.reach, m);
            }
            p.popPose();
        });
        b.endBatch();
        if (solid && !mc.level.effects().constantAmbientLight()) Lighting.setupLevel(e.getPoseStack().last().pose());
    }

    /** How the machine is turned, from the same rule that places its blocks. */
    static Quaternionf turn(BigMachine m) {
        BlockPos o = m.getPos();
        Vec3i x = m.place(1, 0, 0).subtract(o), y = m.place(0, 1, 0).subtract(o), z = m.place(0, 0, 1).subtract(o);
        return new Quaternionf().setFromNormalized(new Matrix3f(x.getX(), x.getY(), x.getZ(), y.getX(), y.getY(), y.getZ(), z.getX(), z.getY(), z.getZ()));
    }

    private static void one(PoseStack p, MultiBufferSource b, Fx q, Vector3f eye, float now, State s, float k, boolean solid, boolean far, BigMachine m) {
        boolean both = q.type.equals("sphere") || q.type.equals("plasma");
        if (!both && solid != q.type.equals("vox")) return;
        float spin = q.spin * s.run, glow = k * Config.MACHINE_LIGHT.get().floatValue();
        Quaternionf t = new Quaternionf().rotationXYZ(q.tilt[0], q.tilt[1] + spin, q.tilt[2]);
        float up = q.bob == 0 ? 0 : Mth.sin(now * 1.5F + q.at[1]) * q.bob * (q.idle ? s.power : 1);
        p.pushPose();
        p.translate(q.at[0], q.at[1] + up, q.at[2]);
        p.mulPose(t);
        Vector3f e = new Vector3f(eye).sub(q.at[0], q.at[1] + up, q.at[2]).rotate(t.conjugate());
        switch (q.type) {
            case "vox" -> vox(p, q, now, k, m);
            case "glow" -> glow(p, q, now, glow);
            case "motes" -> { if (!far) motes(p, b, q, e, now, glow); }
            case "sphere" -> sphere(p, b, q, e, now, glow, solid);
            case "ring" -> ring(p, q, glow);
            case "beam" -> tint(p, mesh(q, 0, v -> tube(v, q.r, q.r, -q.h / 2, q.h / 2, 8, 1, 0, 0)), light("white"), q.c, q.a * glow);
            case "bolt" -> bolt(p, b, q, e, now, glow, s);
            case "band" -> band(p, q, glow);
            case "circle", "disc" -> flat(p, b.getBuffer(light(q.type.equals("disc") ? "white" : "circle_" + (int) q.star)), q.r, q.c, q.a * glow);
            case "disk" -> disk(p, q, s, glow);
            case "plasma" -> plasma(p, q, s.run, glow, solid);
            case "shell" -> shell(p, b, q, e, s.run, glow);
            default -> throw new IllegalStateException("No effect " + q.type);
        }
        p.popPose();
    }

    // ---- solid things

    private static void vox(PoseStack p, Fx q, float now, float k, BigMachine m) {
        float grow = q.scale;
        if (q.beat != 0) {
            float u = now * q.beat % 1;
            grow *= 1 + .1F * (float) Math.exp(-u * 9) + .06F * (float) Math.exp(-Math.abs(u - .22F) * 14);
        }
        p.scale(grow, grow, grow);
        int day = Math.max(LevelRenderer.getLightColor(m.getLevel(), m.place(Math.round(q.at[0]), Math.round(q.at[1]), Math.round(q.at[2]))), LevelRenderer.getLightColor(m.getLevel(), m.getPos().relative(m.getFrontFacing())));
        mesh(q, day, v -> {
            Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
            for (int i = 0; i < q.blocks.length; i += 5) {
                float x = q.blocks[i], y = q.blocks[i + 1], z = q.blocks[i + 2];
                int bits = (int) q.blocks[i + 3];
                Paint paint = q.paints[(int) q.blocks[i + 4]];
                TextureAtlasSprite s = atlas.apply(new ResourceLocation(paint.s));
                for (int f = 0; f < 6; f++) {
                    if ((bits >> f & 1) == 0) continue;
                    for (int[] c : CORNER)
                        v.vertex(x + corner(f, c, 0) * .5F, y + corner(f, c, 1) * .5F, z + corner(f, c, 2) * .5F).color(255, 255, 255, 255)
                            .uv(s.getU(8 + 8 * c[0]), s.getV(8 - 8 * c[1])).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(paint.g > 0 ? FULL : day).normal(DIR[f][0], DIR[f][1], DIR[f][2]).endVertex();
                }
            }
        }).draw(p, k < .99F ? RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS) : RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS), 1, 1, 1, k);
    }

    private static int corner(int f, int[] c, int axis) {
        return DIR[f][axis] + SIDE[f][axis] * c[0] + RISE[f][axis] * c[1];
    }

    private static void sphere(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, float k, boolean solid) {
        float r = q.r * Math.min(1, k + .001F) * (solid ? 1 : 1.01F);
        p.pushPose();
        p.scale(r, r, r);
        tint(p, mesh(q, 0, v -> ball(v, 1, null)), solid ? RenderType.entitySolid(tex("white")) : light("white"), q.c, solid ? 1 : .6F * k); // it shines by itself, whatever the sun does
        p.popPose();
        if (solid || q.halo == null) return;
        float size = q.r * q.hr / 2 * (q.breathe == 0 ? 1 : 1 + .16F * Mth.sin(now * q.breathe));
        sprite(p, b.getBuffer(light("blur")), new Vector3f(), e, size, q.halo, k);
    }

    // ---- light

    /** The blocks of a light that runs share twelve steps, each step is one shape. */
    private static void glow(PoseStack p, Fx q, float now, float k) {
        boolean pulse = q.mode.equals("pulse");
        for (int i = 0; i < STEPS; i++) {
            int step = i;
            float ph = (i + .5F) / STEPS, u = pulse ? .5F + .5F * Mth.sin(now * q.speed * 2 - ph * Mth.TWO_PI) : (float) Math.pow(Mth.positiveModulo(ph - now * q.speed, 1), 1 / q.len);
            float g = Math.min(1.2F, q.min + u * q.max) * k;
            if (g < .02F) continue;
            Mesh m = mesh(q, i, v -> {
                for (int j = 0; j < q.f.length; j += 5) {
                    if ((int) (Mth.positiveModulo(q.f[j + 4] * (pulse ? 1 : q.n), 1) * STEPS) % STEPS != step) continue;
                    for (int f = 0; f < 6; f++)
                        if (((int) q.f[j + 3] >> f & 1) != 0)
                            for (int[] c : CORNER) vert(v, ONE, q.f[j] + corner(f, c, 0) * .515F, q.f[j + 1] + corner(f, c, 1) * .515F, q.f[j + 2] + corner(f, c, 2) * .515F, .5F, .5F, 255, 255, 255);
                }
            });
            tint(p, m, FACES, q.c, g);
        }
    }

    private static float chance(int i, double k) {
        return (float) Mth.frac(Math.sin(i * k + k) * 43758.5);
    }

    private static void motes(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float t, float k) {
        VertexConsumer v = b.getBuffer(light("spark"));
        for (int i = 0; i < q.n; i++) {
            float s0 = chance(i, 12.9), s1 = chance(i, 78.2), s2 = chance(i, 37.7), s3 = chance(i, 93.1);
            float w = q.speed * (.5F + s3), u = s1, a = s0 * Mth.TWO_PI, r = q.r0 + (q.r - q.r0) * Mth.sqrt(s2), g = 1;
            switch (q.mode) {
                case "rise" -> g = edge(u = (u + t * w) % 1);
                case "fall" -> g = edge(u = 1 - (u + t * w) % 1);
                case "spiral" -> {
                    g = edge(u = (u + t * w) % 1);
                    a += u * q.turns * Mth.TWO_PI;
                    r *= 1 - u * .45F;
                }
                case "in" -> {
                    float y = (u + t * w) % 1;
                    g = edge(y);
                    r = q.r * (1 - y) + q.r0 * y;
                    a += y * 2.5F;
                    u = .5F + (s2 - .5F) * (1 - y);
                }
                default -> {
                    a += Mth.sin(t * .2F + s1 * 6) * .5F;
                    r += Mth.sin(t * .5F + s0 * 9) * .8F;
                    u += Mth.sin(t * .35F + s2 * 9) * .07F;
                }
            }
            sprite(p, v, new Vector3f(Mth.cos(a) * r, (u - .5F) * q.h, Mth.sin(a) * r), e, q.size / 2, q.c, q.a * k * g);
        }
    }

    /** A spark fades in where it starts and out where it ends. */
    private static float edge(float u) {
        return Mth.clamp(Math.min(u, 1 - u) * 6, 0, 1);
    }

    /** A square that looks at you. */
    private static void sprite(PoseStack p, VertexConsumer v, Vector3f at, Vector3f e, float half, float[] c, float k) {
        sprite(p, v, at, e, half, c, k, 1);
    }

    private static void sprite(PoseStack p, VertexConsumer v, Vector3f at, Vector3f e, float half, float[] c, float k, float alpha) {
        Vector3f to = new Vector3f(e).sub(at).normalize(), side = Math.abs(to.y) > .99F ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0).cross(to).normalize(), rise = new Vector3f(to).cross(side);
        int r = byt(c[0] * k), g = byt(c[1] * k), b = byt(c[2] * k);
        for (int[] o : CORNER)
            vert(v, p.last().pose(), at.x + (side.x * o[0] + rise.x * o[1]) * half, at.y + (side.y * o[0] + rise.y * o[1]) * half, at.z + (side.z * o[0] + rise.z * o[1]) * half, .5F + .5F * o[0], .5F + .5F * o[1], r, g, b, byt(255 * alpha));
    }

    private static void ring(PoseStack p, Fx q, float k) {
        if (q.turn != null) p.mulPose(q.turn);
        tint(p, mesh(q, 0, v -> torus(v, q.r, q.w, 64, 4, 0)), light("white"), q.c, q.a * k);
    }

    /** wide: how often a picture goes around the ring. It goes once around the tube. */
    private static void torus(VertexConsumer v, float r, float w, int n, int m, float wide) {
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                for (int[] o : SQUARE) {
                    float a = (i + o[0]) * Mth.TWO_PI / n, s = (j + o[1]) * Mth.TWO_PI / m, d = r + Mth.cos(s) * w;
                    vert(v, ONE, Mth.cos(a) * d, Mth.sin(s) * w, Mth.sin(a) * d, wide == 0 ? .5F : (i + o[0]) * wide / n, wide == 0 ? .5F : (j + o[1]) / (float) m, 255, 255, 255);
                }
    }

    /** Hot gas: a core, and two skins of bright streaks that run through each other. r: a ring. No r: a ball. */
    private static void plasma(PoseStack p, Fx q, float run, float k, boolean solid) {
        boolean mana = q.kind.equals("mana"); // a full drop, not a cloud: the liquid mana of Botania
        float[] size = {mana ? .99F : .62F, mana ? 1 : .72F, 1};
        if (k < .02F) return;
        for (int i = 0; i < (solid ? 1 : mana ? 2 : 3); i++) {
            float w = q.w * size[i] * (solid ? .98F : 1);
            Mesh m = q.r > 0 ? mesh(q, solid ? 8 : i, v -> torus(v, q.r, w, 96, 12, q.n)) : mesh(q, 9, v -> ball(v, 3, null));
            p.pushPose();
            if (q.r <= 0) p.scale(w, w, w);
            if (mana && solid) tint(p, m, RenderType.entitySolid(tex("mana")), q.c, .55F + .45F * k);
            else if (mana && i == 1) tint(p, m, Eyes.flow("mana_shine", run * q.speed, run * q.speed * .6F), q.c2, k);
            else if (i == 0) tint(p, m, solid ? RenderType.entitySolid(tex("white")) : light("white"), q.c, (solid ? .5F : .22F) * k);
            else tint(p, m, Eyes.flow("plasma", run * q.speed * (i == 1 ? 1 : 1.7F), run * (i == 1 ? .11F : -.17F)), i == 1 ? q.c2 : q.c, (i == 1 ? 1 : .85F) * q.a * k);
            p.popPose();
        }
    }

    /** An open cylinder. wide: how often the picture goes around it, from: where it starts. */
    private static void tube(VertexConsumer v, float top, float foot, float y0, float y1, int n, float part, float wide, float from) {
        for (int i = 0; i < n; i++)
            for (int[] o : SQUARE) {
                float u = (i + o[0]) / (float) n, a = u * part * Mth.TWO_PI, d = o[1] == 1 ? top : foot;
                vert(v, ONE, Mth.sin(a) * d, o[1] == 1 ? y1 : y0, Mth.cos(a) * d, wide == 0 ? .5F : from + u * wide, 1 - o[1], 255, 255, 255);
            }
    }

    private static void band(PoseStack p, Fx q, float k) {
        int runes = q.kind.equals("rune") ? 24 : q.kind.equals("tick") ? 4 : 1;
        tint(p, mesh(q, 0, v -> tube(v, q.r, q.r2, -q.w / 2, q.w / 2, 72, 1 - q.gap, q.n / runes, q.seed / runes)), light("band_" + q.kind), q.c, q.a * k);
    }

    private static void flat(PoseStack p, VertexConsumer v, float r, float[] c, float k) {
        for (int[] o : CORNER) vert(v, p.last().pose(), o[0] * r, 0, o[1] * r, .5F + .5F * o[0], .5F + .5F * o[1], byt(c[0] * k), byt(c[1] * k), byt(c[2] * k));
    }

    /** Lightning. It takes a new way two times a second, and follows its front when it has one. */
    private static void bolt(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, float k, State s) {
        if (q.ph >= 0 && Mth.positiveModulo(q.ph * q.fronts - now * q.speed, 1) < .68F) return;
        float beat = now * 2 + q.n * .37F, fade = 1 - .5F * Mth.frac(beat);
        int seed = (int) beat * 31 + (int) (q.n * 101) + (int) (q.a3[0] * 7 + q.b3[1] * 13);
        VertexConsumer v = b.getBuffer(light("white"));
        Vector3f last = null;
        for (int i = 0; i <= 8; i++) {
            float u = i / 8F, j = i % 8 == 0 ? 0 : 1.1F;
            Vector3f at = new Vector3f(q.a3[0] + (q.b3[0] - q.a3[0]) * u + (chance(seed + i, 12.9) - .5F) * j, q.a3[1] + (q.b3[1] - q.a3[1]) * u + (chance(seed + i, 78.2) - .5F) * j, q.a3[2] + (q.b3[2] - q.a3[2]) * u + (chance(seed + i, 37.7) - .5F) * j);
            if (last != null) {
                strip(p, v, e, last, at, .26F, q.c, .25F * k * fade);
                strip(p, v, e, last, at, .09F, q.c, k * fade);
            }
            last = at;
        }
    }

    private static void strip(PoseStack p, VertexConsumer v, Vector3f e, Vector3f a, Vector3f b, float half, float[] c, float k) {
        Vector3f s = new Vector3f(b).sub(a).cross(new Vector3f(e).sub(a)).normalize(half);
        Matrix4f m = p.last().pose();
        int r = byt(c[0] * k), g = byt(c[1] * k), bl = byt(c[2] * k);
        vert(v, m, a.x - s.x, a.y - s.y, a.z - s.z, .5F, .5F, r, g, bl);
        vert(v, m, a.x + s.x, a.y + s.y, a.z + s.z, .5F, .5F, r, g, bl);
        vert(v, m, b.x + s.x, b.y + s.y, b.z + s.z, .5F, .5F, r, g, bl);
        vert(v, m, b.x - s.x, b.y - s.y, b.z - s.z, .5F, .5F, r, g, bl);
    }

    /** A flat whirl from r0 to r: two layers of arms, the thin ones slower than the wide ones. */
    private static void disk(PoseStack p, Fx q, State s, float k) {
        for (int layer = 0; layer < 2; layer++) {
            boolean thin = layer == 1;
            p.pushPose();
            p.mulPose(new Quaternionf().rotationY(s.run * (thin ? .29F : .5F)));
            mesh(q, layer, v -> {
                int n = 96, m = 9;
                for (int i = 0; i < n; i++)
                    for (int j = 0; j < m; j++)
                        for (int[] o : SQUARE) {
                            float u = Mth.square((j + o[1]) / (float) m), r = q.r0 + (q.r - q.r0) * u, a = (i + o[0]) * Mth.TWO_PI / n, lg = (float) Math.log(r);
                            float x = .5F + .5F * Mth.sin(a * 3 + lg * 9), y = .5F + .5F * Mth.sin(a * 7 - lg * 15), f = (float) Math.pow(1 - u, 1.6) * Mth.clamp(u / .06F, .25F, 1), g = Math.min(1, 1.5F * f * (thin ? .6F * x * y : .45F + .25F * x) * q.a);
                            vert(v, ONE, Mth.cos(a) * r, 0, -Mth.sin(a) * r, .5F, .5F, byt(q.c[0] + (q.c2[0] - q.c[0]) * f * x), byt(q.c[1] + (q.c2[1] - q.c[1]) * f * x), byt(q.c[2] + (q.c2[2] - q.c[2]) * f * x), byt(255 * g));
                        }
            }).draw(p, veil("white"), 1, 1, 1, k);
            p.popPose();
        }
    }

    /** A field: bright at its edge, with a net of hexagons and slow waves over it. */
    private static void shell(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float t, float k) {
        p.scale(1, q.sy, 1);
        Vector3f eye = new Vector3f(e.x, e.y / q.sy, e.z);
        float far = eye.length();
        // the edge of a ball is a circle that looks at you, a little larger than the ball when you are near
        if (far > q.r * 1.02F) sprite(p, b.getBuffer(veil("rim")), new Vector3f(), eye, q.r * far / Mth.sqrt(far * far - q.r * q.r), q.c, 1, Math.min(1, q.a) * k);
        if (q.cells < 1) return;
        for (int i = 0; i < 3; i++) { // a wave that runs is three waves that stand and take turns
            float shift = i * Mth.TWO_PI / 3, g = (1 + 2 * Mth.cos(t * .8F - shift)) / 3;
            if (g < .02F) continue;
            mesh(q, i, v -> ball(v, q.cells, (x, y, z) -> .12F + .88F * (float) Math.pow(.5F + .5F * Mth.sin(y * 7 + x * 3 - shift), 6))).draw(sized(p, q.r), veil("hex"), q.c[0] / 255, q.c[1] / 255, q.c[2] / 255, g * q.a * k);
        }
    }

    private static PoseStack sized(PoseStack p, float r) {
        PoseStack out = new PoseStack();
        out.mulPoseMatrix(p.last().pose());
        out.scale(r, r, r);
        return out;
    }

    private interface Fade {
        float at(float x, float y, float z);
    }

    /** A ball from the six sides of a cube, so a flat pattern fits on it. */
    private static void ball(VertexConsumer v, float cells, Fade fade) {
        int n = 14;
        for (int f = 0; f < 6; f++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    for (int[] o : SQUARE) {
                        float a = (float) Math.tan(((i + o[0]) * 2F / n - 1) * Mth.PI / 4), h = (float) Math.tan(((j + o[1]) * 2F / n - 1) * Mth.PI / 4);
                        Vector3f w = new Vector3f(DIR[f][0] + SIDE[f][0] * a + RISE[f][0] * h, DIR[f][1] + SIDE[f][1] * a + RISE[f][1] * h, DIR[f][2] + SIDE[f][2] * a + RISE[f][2] * h).normalize();
                        vert(v, ONE, w.x, w.y, w.z, a * cells, h * cells / 1.7320508F, 255, 255, 255, fade == null ? 255 : byt(255 * fade.at(w.x, w.y, w.z)));
                    }
    }

    private static int byt(float x) {
        return Mth.clamp((int) x, 0, 255);
    }

    private static void vert(VertexConsumer v, Matrix4f m, float x, float y, float z, float u, float w, int r, int g, int b) {
        vert(v, m, x, y, z, u, w, r, g, b, 255);
    }

    private static void vert(VertexConsumer v, Matrix4f m, float x, float y, float z, float u, float w, int r, int g, int b, int a) {
        // all at once: the game has a short way for that
        v.vertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(),
            r / 255F, g / 255F, b / 255F, a / 255F, u, w, OverlayTexture.NO_OVERLAY, FULL, 0, 1, 0);
    }

    private static ResourceLocation tex(String n) {
        return Companion.id("textures/show/" + n + ".png");
    }

    private static final Function<String, RenderType> LIGHT = Util.memoize(n -> Eyes.make(n, false));
    private static final RenderType FACES = Eyes.make("white", true);

    private static RenderType light(String n) {
        return LIGHT.apply(n);
    }

    private static final Function<String, RenderType> VEIL = Util.memoize(n -> RenderType.entityTranslucentEmissive(tex("veil_" + n), false));

    /** Light alone is lost in front of a bright sky. This covers a little too. */
    private static RenderType veil(String n) {
        return VEIL.apply(n);
    }

    /** The eyes of a spider, seen from both sides. */
    private static final class Eyes extends RenderType {
        private Eyes() {
            super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
        }

        static RenderType make(String n, boolean front) {
            return create("sith_light", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1 << 16, false, true, CompositeState.builder()
                .setShaderState(RENDERTYPE_EYES_SHADER).setTextureState(new RenderStateShard.TextureStateShard(tex(n), false, false)).setTransparencyState(ADDITIVE_TRANSPARENCY).setCullState(front ? CULL : NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        }

        /** A picture that runs over its shape. */
        static RenderType flow(String n, float u, float v) {
            return create("sith_flow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true, CompositeState.builder()
                .setShaderState(RENDERTYPE_ENERGY_SWIRL_SHADER).setTextureState(new RenderStateShard.TextureStateShard(tex(n), false, false)).setTexturingState(new OffsetTexturingStateShard(u % 1, v % 1)).setTransparencyState(ADDITIVE_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        }
    }
}
