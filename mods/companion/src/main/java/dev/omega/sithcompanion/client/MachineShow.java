package dev.omega.sithcompanion.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.core.SectionPos;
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
import java.util.stream.IntStream;

/**
 * Plays the effects of the big machines from their files. Not complete: nothing. Complete: what is marked idle, and a dim, slow
 * version of the light. Working: everything. Light is drawn in the "eyes" layer, so it glows with and without shaders.
 * A shape is built once and stays on the graphics card, see {@link Mesh}. A frame only sends where it is and its color.
 */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class MachineShow {
    private static final int FULL = LightTexture.FULL_BRIGHT, FAR = 192, NEAR = 96;
    private static final int[][] DIR = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    /** The two directions along each face, so that its corners go around it the way the game wants. */
    private static final int[][] SIDE = {{0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {-1, 0, 0}}, RISE = {{0, 1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {0, 1, 0}, {0, 1, 0}};
    /** How bright and how fast the light of a machine is that waits. */
    private static final float IDLE = .2F;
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
        /** IDLE: waits, 1: at work. run: seconds of motion. rest: seconds without work. */
        float power, run, last, rest = 9;
        /** shown: 0 until the blocks around it are drawn, then up to 1. */
        float shown;
        /** The pieces of the world it stands in, how many are drawn, and since when that number is the same. */
        long[] parts;
        int drawn;
        long since;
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
        /** loops: how wide each loop of a field is. fly: height, speed, start, radius at the bottom and at the top. sway: how far around x and z, speed, and the point that stays. pts: a way, x y z in a row */
        final float[] loops, fly, sway, pts;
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
            boolean bolt = type.equals("bolt"), line = bolt || type.equals("pull");
            a3 = line ? arr(o, "a", null) : null;
            b3 = line ? arr(o, "b", null) : null;
            f = arr(o, "f", null);
            loops = arr(o, "L", null);
            fly = arr(o, "fly", null);
            sway = arr(o, "sway", null);
            pts = arr(o, "pts", null);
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
            a = line ? 1 : num(o, "a", type.equals("beam") ? .5F : .9F);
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
                // a fast machine waits a moment between two loads: that is still work
                s.rest = m.getRecipeLogic().isWorking() ? 0 : s.rest + dt;
                s.power = s.rest < 1.5F ? Math.min(1, s.power + dt / 2.5F) : s.power > IDLE ? Math.max(IDLE, s.power - dt / 2.5F) : Math.min(IDLE, s.power + dt / 2.5F);
                s.run += dt * s.power;
            }
            int look = m.look();
            Quaternionf turn = turn(m);
            Vector3f mid = new Vector3f(d.mid).rotate(turn);
            Vec3 heart = Vec3.atCenterOf(m.getPos());
            Vec3 middle = heart.add(mid.x, mid.y, mid.z);
            double far = middle.distanceTo(cam);
            if (look == 0 || far > FAR + d.reach || !e.getFrustum().isVisible(new AABB(middle, middle).inflate(d.reach))) return;
            if (s.shown == 0 && !built(mc, m, s, e, far, solid)) return;
            if (solid) s.shown = Math.min(1, s.shown + .02F);
            List<List<Fx>> all = Show.of(d.id).ready;
            PoseStack p = e.getPoseStack();
            p.pushPose();
            p.translate(heart.x - cam.x, heart.y - cam.y, heart.z - cam.z);
            p.mulPose(turn);
            Vector3f eye = cam.subtract(heart).toVector3f().rotate(new Quaternionf(turn).conjugate());
            for (Fx q : all.get(Math.min(look, all.size()) - 1)) {
                boolean strong = q.type.equals("vox") || q.type.equals("bolt") || q.type.equals("beam") || q.type.equals("jet") || q.type.equals("gem") || q.type.equals("pull");
                float k = q.idle ? 1 : strong ? (s.power - IDLE) / (1 - IDLE) : s.power; // these look broken when they are dim
                k *= s.shown;
                if (k > .01F) one(p, b, q, eye, now, s, k, solid, far > NEAR + d.reach, m);
            }
            p.popPose();
        });
        b.endBatch();
        if (solid && !mc.level.effects().constantAmbientLight()) Lighting.setupLevel(e.getPoseStack().last().pose());
    }

    /** The game draws blocks piece by piece. Light must not hang in the air before the piece it belongs to is there. */
    private static boolean built(Minecraft mc, BigMachine m, State s, RenderLevelStageEvent e, double far, boolean solid) {
        if (!solid || far > mc.options.getEffectiveRenderDistance() * 16) return false;
        if (s.parts == null) s.parts = m.design.roles.stream().flatMapToLong(r -> IntStream.range(0, r.p().length / 3).mapToLong(i -> SectionPos.asLong(m.place(r.p()[i * 3], r.p()[i * 3 + 1], r.p()[i * 3 + 2])))).distinct().toArray();
        int seen = 0, done = 0;
        for (long l : s.parts) {
            BlockPos at = SectionPos.of(l).origin();
            if (!e.getFrustum().isVisible(new AABB(at, at.offset(16, 16, 16)))) continue;
            seen++;
            if (mc.levelRenderer.isChunkCompiled(at)) done++;
        }
        if (done != s.drawn) {
            s.drawn = done;
            s.since = Util.getMillis();
        }
        return seen > 0 && done == seen || done > 0 && Util.getMillis() - s.since > 700; // the game leaves out a piece that something hides
    }

    /** How the machine is turned, from the same rule that places its blocks. */
    static Quaternionf turn(BigMachine m) {
        BlockPos o = m.getPos();
        Vec3i x = m.place(1, 0, 0).subtract(o), y = m.place(0, 1, 0).subtract(o), z = m.place(0, 0, 1).subtract(o);
        return new Quaternionf().setFromNormalized(new Matrix3f(x.getX(), x.getY(), x.getZ(), y.getX(), y.getY(), y.getZ(), z.getX(), z.getY(), z.getZ()));
    }

    private static void one(PoseStack p, MultiBufferSource b, Fx q, Vector3f eye, float now, State s, float k, boolean solid, boolean far, BigMachine m) {
        boolean both = q.type.equals("sphere") || q.type.equals("plasma") || q.type.equals("stars") || q.type.equals("gem") || q.type.equals("seed");
        if (!both && solid != q.type.equals("vox")) return;
        float spin = q.spin * s.run, glow = k * Config.MACHINE_LIGHT.get().floatValue();
        Quaternionf t = new Quaternionf().rotationXYZ(q.tilt[0], q.tilt[1] + spin, q.tilt[2]);
        float up = q.bob == 0 ? 0 : Mth.sin(now * 1.5F + q.at[1]) * q.bob * (q.idle ? s.power : 1);
        p.pushPose();
        if (q.sway != null) { // the pieces of one thing lean together around one point
            Quaternionf lean = new Quaternionf().rotationXYZ(q.sway[0] * Mth.sin(now * q.sway[2]), 0, q.sway[1] * Mth.sin(now * q.sway[2] * .73F + 1));
            p.translate(q.sway[3], q.sway[4], q.sway[5]);
            p.mulPose(lean);
            p.translate(-q.sway[3], -q.sway[4], -q.sway[5]);
            eye = new Vector3f(eye).sub(q.sway[3], q.sway[4], q.sway[5]).rotate(lean.conjugate()).add(q.sway[3], q.sway[4], q.sway[5]);
        }
        p.translate(q.at[0], q.at[1] + up, q.at[2]);
        p.mulPose(t);
        Vector3f e = new Vector3f(eye).sub(q.at[0], q.at[1] + up, q.at[2]).rotate(t.conjugate());
        switch (q.type) {
            case "vox" -> vox(p, q, now, s.run, k, m);
            case "stars" -> stars(p, b, q, e, now, solid ? 1 : glow, solid, far);
            case "lens" -> lens(p, b, q, e, s.run, glow);
            case "field" -> tint(p, mesh(q, 0, v -> field(v, q)), light("white"), q.c, q.a * glow);
            case "jet" -> jet(p, b, q, e, s.run, glow);
            case "stream" -> stream(p, b, q, e, s.run, glow);
            case "pull" -> pull(p, b, q, e, s.run, glow);
            case "rim" -> rim(p, b, q, e, now, glow);
            case "gem" -> gem(p, b, q, e, now, (.45F + .55F * s.power) * (solid ? 1 : glow), solid, m);
            case "seed" -> seed(p, b, q, e, now, s, solid ? 1 : glow, solid, far);
            case "glow" -> glow(p, q, now, glow);
            case "motes" -> { if (!far) motes(p, b, q, e, now, glow); }
            case "sphere" -> sphere(p, b, q, e, now, glow, solid);
            case "ring" -> ring(p, q, glow);
            case "beam" -> tint(p, mesh(q, 0, v -> tube(v, q.r, q.r, -q.h / 2, q.h / 2, 8, 1, 0, 0)), light("white"), q.c, q.a * glow);
            case "bolt" -> bolt(p, b, q, e, now, glow, s);
            case "band" -> band(p, q, glow);
            case "circle", "disc" -> flat(p, b.getBuffer(light(q.type.equals("disc") ? "white" : "circle_" + (int) q.star)), q.r, q.c, q.a * glow);
            case "disk" -> disk(p, q, s, glow);
            case "plasma" -> plasma(p, b, q, e, s.run, now, glow, solid, far);
            case "shell" -> shell(p, b, q, e, s.run, glow);
            default -> throw new IllegalStateException("No effect " + q.type);
        }
        p.popPose();
    }

    // ---- solid things

    private static void vox(PoseStack p, Fx q, float now, float run, float k, BigMachine m) {
        float grow = q.scale;
        if (q.fly != null) { // it rises along the middle and gets lost at the end
            float u = Mth.frac(run * q.fly[1] + q.fly[2]);
            p.translate(q.fly[3] + (q.fly[4] - q.fly[3]) * u, u * q.fly[0], 0);
            grow *= Math.min(1, Math.min(u, 1 - u) * 8) + .001F;
        }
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

    /** A wave that runs over blocks. It is a picture that slides, so it has no steps, and it lifts the colors of the block below instead of covering them. */
    private static void glow(PoseStack p, Fx q, float now, float k) {
        boolean pulse = q.mode.equals("pulse");
        Mesh m = mesh(q, 0, v -> wave(v, q, pulse ? 1 : q.n));
        String shape = pulse ? "run_sine" : q.len < .08F ? "run_1" : q.len < .2F ? "run_2" : "run_3";
        float at = pulse ? -now * q.speed / Mth.PI : -now * q.speed;
        if (q.min > .02F) tint(p, m, FACES, q.c, q.min * .6F * k);
        tint(p, m, Eyes.lift(shape, at), q.c, Math.min(1, q.max * 2.2F) * k);
        tint(p, m, Eyes.flow(shape, at, 0), q.c, q.max * .55F * k);
    }

    /** Where a corner is on the way of the wave: the middle of all blocks that share it. So the light bends smoothly from block to block. */
    private static void wave(VertexConsumer v, Fx q, float times) {
        Map<Long, List<Float>> near = new HashMap<>();
        for (int j = 0; j < q.f.length; j += 5)
            for (int c = 0; c < 8; c++) near.computeIfAbsent(spot(q.f[j] + (c & 1), q.f[j + 1] + (c >> 1 & 1), q.f[j + 2] + (c >> 2)), x -> new ArrayList<>()).add(q.f[j + 4]);
        for (int j = 0; j < q.f.length; j += 5) {
            float own = q.f[j + 4];
            for (int f = 0; f < 6; f++)
                if (((int) q.f[j + 3] >> f & 1) != 0)
                    for (int[] c : CORNER) {
                        float x = corner(f, c, 0), y = corner(f, c, 1), z = corner(f, c, 2), sum = 0;
                        List<Float> all = near.get(spot(q.f[j] + (x > 0 ? 1 : 0), q.f[j + 1] + (y > 0 ? 1 : 0), q.f[j + 2] + (z > 0 ? 1 : 0)));
                        for (float o : all) sum += o - own - Math.round(o - own); // a ring begins again at 0 where it ends at 1
                        vert(v, ONE, q.f[j] + x * .507F, q.f[j + 1] + y * .507F, q.f[j + 2] + z * .507F, (own + sum / all.size()) * times, .5F, 255, 255, 255);
                    }
        }
    }

    private static long spot(float x, float y, float z) {
        return BlockPos.asLong(Math.round(x), Math.round(y), Math.round(z));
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

    /** Hot gas. r: a ring, no r: a ball. The mana of Botania is a full drop. */
    private static void plasma(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float run, float now, float k, boolean solid, boolean far) {
        if (k < .02F) return;
        if (q.kind.equals("mana")) {
            for (int i = 0; i < (solid ? 1 : 2); i++) {
                float w = q.w * (i == 0 ? .99F : 1) * (solid ? .98F : 1);
                Mesh m = mesh(q, 9, v -> ball(v, 3, null));
                p.pushPose();
                p.scale(w, w, w);
                if (solid) tint(p, m, RenderType.entitySolid(tex("mana")), q.c, .55F + .45F * k);
                else if (i == 1) tint(p, m, Eyes.flow("mana_shine", run * q.speed, run * q.speed * .6F), q.c2, k);
                else tint(p, m, light("white"), q.c, .22F * k);
                p.popPose();
            }
            return;
        }
        fire(p, b, q, e, run, now, k, solid, far);
    }

    private static final float[] WHITE = {255, 255, 255};

    /** One skin of the fire around the ring. The picture goes around a whole number of times, so it has no seam. */
    private static void skin(PoseStack p, Fx q, int key, float size, float wide, RenderType type, float[] c, float k) {
        tint(p, mesh(q, key, v -> torus(v, q.r, q.w * size, 96, 12, Math.round(wide))), type, c, k);
    }

    /**
     * A picture on the side of a ball that you see. A map wrapped around a ball has a seam and two poles; this has none.
     * It turns with the ball when you walk around it. times: how often the picture fits, whole. rim: how bright the edge is.
     * pole: 1 for the top only, -1 for the bottom only.
     */
    private static void cap(PoseStack p, VertexConsumer v, Vector3f e, float r, int times, float du, float dv, float[] c, float k, float rim, int pole) {
        float D = e.length();
        if (D < r * 1.02F) return;
        Vector3f d = new Vector3f(e).div(D), side = new Vector3f(0, 1, 0).cross(d);
        if (side.length() < .01F) side = new Vector3f(1, 0, 0);
        side.normalize();
        Vector3f rise = new Vector3f(d).cross(side);
        float u0 = (float) Math.atan2(d.x, d.z) / Mth.TWO_PI * times + du, v0 = (float) Math.asin(Mth.clamp(d.y, -1, 1)) / Mth.PI * times + dv, most = (float) Math.acos(r / D);
        int rings = 10, n = 32;
        for (int i = 0; i < rings; i++)
            for (int j = 0; j < n; j++)
                for (int[] o : SQUARE) {
                    float x = (i + o[1]) / (float) rings, t = x * most, a = (j + o[0]) * Mth.TWO_PI / n, sx = Mth.cos(a), sy = Mth.sin(a), g = k * (1 + (rim - 1) * x * x * x);
                    Vector3f at = new Vector3f(d).mul(Mth.cos(t)).add(new Vector3f(side).mul(sx * Mth.sin(t))).add(new Vector3f(rise).mul(sy * Mth.sin(t))).mul(r);
                    if (pole != 0) g *= Mth.square(Mth.clamp((at.y / r * pole - .3F) / .6F, 0, 1));
                    vert(v, p.last().pose(), at.x, at.y, at.z, u0 + sx * t * times / Mth.TWO_PI, v0 + sy * t * times / Mth.PI, byt(c[0] * g), byt(c[1] * g), byt(c[2] * g));
                }
    }

    /** A place on the fire, high above its middle line. */
    private static Vector3f spot(Fx q, float a, float s, float high) {
        return q.r > 0 ? new Vector3f(Mth.cos(a) * (q.r + Mth.cos(s) * high), Mth.sin(s) * high, Mth.sin(a) * (q.r + Mth.cos(s) * high))
            : new Vector3f(Mth.cos(a) * Mth.cos(s) * high, Mth.sin(s) * high, Mth.sin(a) * Mth.cos(s) * high);
    }

    /** Hot gas. A ball: white cells that slide over a dark deep. A ring: torn skins around one white thread. */
    private static void fire(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float run, float now, float k, boolean solid, boolean far) {
        float beat = .94F + .04F * Mth.sin(now * 2.3F) + .02F * Mth.sin(now * 5.1F + 1), v = run * q.speed;
        boolean ring = q.r > 0;
        if (solid) { // the ball is dark below its cells, so the gaps between them stay deep. The ring is only light
            if (!ring) tint(sized(p, q.w * .9F), mesh(q, 8, m -> ball(m, 1, null)), RenderType.entitySolid(tex("white")), q.c, .16F + .36F * k);
            return;
        }
        float[] pale = mix(q.c2, WHITE, .7F);
        if (!ring) {
            cap(p, b.getBuffer(light("plasma_cell")), e, q.w * .91F, 2, v * .22F, v * .05F, mix(q.c2, WHITE, .72F), 1.2F * k * beat, .5F, 0);
            cap(p, b.getBuffer(light("plasma_cell")), e, q.w * .93F, 3, -v * .17F, -v * .08F, q.c2, .5F * k, .8F, 0);
            cap(p, b.getBuffer(light("plasma_hot")), e, q.w * .95F, 1, v * .12F, v * .1F, pale, .55F * k, 1.4F, 0);
        } else {
            skin(p, q, 2, .6F, q.n, Eyes.flow("plasma_web", v * 1.6F, -v * .33F), q.c2, .85F * k);
            skin(p, q, 1, .72F, q.n * .75F, Eyes.flow("plasma_web", v * .9F, v * .21F), q.c, .6F * k);
            skin(p, q, 3, .9F, q.n * .5F, Eyes.flow("plasma_hot", v * .25F, v * .12F), q.c, .28F * k * q.a);
        }
        if (far) return;
        VertexConsumer soft = b.getBuffer(light("blur"));
        if (ring) { // one hot thread that wanders inside the tube
            int n = 144;
            Vector3f last = null;
            float was = 0;
            for (int i = 0; i <= n; i++) {
                float a = i * Mth.TWO_PI / n, off = q.w * .2F, g = .7F + .3F * Mth.sin(a * 7 - run * 2.1F) * Mth.sin(a * 4 + run * 1.3F);
                float x = off * (Mth.sin(a * 9 - run * 1.7F) + .5F * Mth.sin(a * 23 + run * 2.9F)), y = off * (Mth.cos(a * 8 - run * 1.4F) + .5F * Mth.sin(a * 19 - run * 2.3F));
                Vector3f at = new Vector3f(Mth.cos(a) * (q.r + x), y, Mth.sin(a) * (q.r + x));
                if (last != null) {
                    soft(p, soft, e, last, at, q.w * .13F, pale, was * k, g * k);
                    soft(p, soft, e, last, at, q.w * .42F, q.c2, was * k * .6F, g * k * .6F);
                    if (i % 2 == 0) soft(p, soft, e, last, at, q.w * 1.2F, q.c, was * k * .22F, g * k * .22F);
                }
                last = at;
                was = g;
            }
            return;
        }
        sprite(p, soft, new Vector3f(), e, q.w * 2.4F * beat, q.c, .9F * k);
        sprite(p, soft, new Vector3f(), e, q.w * 1.45F, q.c2, .45F * k * beat);
        for (int i = 0; i < 9; i++) { // flames that lean out of the edge and fall back
            float t = now * (.12F + .1F * chance(i, 12.9)) + chance(i, 78.2), u = Mth.frac(t), light = Mth.sin(u * Mth.PI) * k;
            int seed = i * 131 + (int) t * 17;
            float a0 = chance(seed, 37.7) * Mth.TWO_PI, wide = .12F + .2F * chance(seed, 93.1), s0 = (float) Math.asin(chance(seed, 51.3) * 1.8F - .9F), high = q.w * (.1F + .14F * chance(seed, 23.7)) * Mth.sin(u * Mth.PI);
            Vector3f last = null;
            for (int j = 0; j <= 8; j++) {
                float x = j / 8F;
                Vector3f at = spot(q, a0 + (x - .5F) * wide * 2, s0 + (x - .5F) * .3F, q.w * .88F + high * Mth.sin(x * Mth.PI) * (.75F + .25F * Mth.sin(j * 2.4F + i)));
                if (last != null) {
                    soft(p, soft, e, last, at, q.w * .03F, pale, light, light);
                    soft(p, soft, e, last, at, q.w * .1F, q.c2, light * .7F, light * .7F);
                }
                last = at;
            }
        }
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** A band of light between two points that looks at you and fades to both sides. */
    private static void soft(PoseStack p, VertexConsumer v, Vector3f e, Vector3f a, Vector3f b, float half, float[] c, float ka, float kb) {
        Vector3f s = new Vector3f(b).sub(a).cross(new Vector3f(e).sub(a)).normalize(half);
        Matrix4f m = p.last().pose();
        vert(v, m, a.x - s.x, a.y - s.y, a.z - s.z, 0, .5F, byt(c[0] * ka), byt(c[1] * ka), byt(c[2] * ka));
        vert(v, m, a.x + s.x, a.y + s.y, a.z + s.z, 1, .5F, byt(c[0] * ka), byt(c[1] * ka), byt(c[2] * ka));
        vert(v, m, b.x + s.x, b.y + s.y, b.z + s.z, 1, .5F, byt(c[0] * kb), byt(c[1] * kb), byt(c[2] * kb));
        vert(v, m, b.x - s.x, b.y - s.y, b.z - s.z, 0, .5F, byt(c[0] * kb), byt(c[1] * kb), byt(c[2] * kb));
    }

    /** The light of the disk behind a black hole, bent over and under it. It always faces you. r0 and r: inner and outer edge. */
    private static void lens(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float run, float k) {
        float D = e.length();
        if (D < q.r * 1.05F) return;
        Vector3f d = new Vector3f(e).div(D), side = new Vector3f(0, 1, 0).cross(d);
        if (side.length() < .05F) side = new Vector3f(1, 0, 0);
        side.normalize();
        Vector3f rise = new Vector3f(d).cross(side);
        float flat = 1 - Math.abs(d.y); // from above the disk itself is the ring
        int n = 72, m = 6;
        for (int pass = 0; pass < 2; pass++) {
            VertexConsumer v = b.getBuffer(pass == 0 ? veil("white") : Eyes.flow("jet", run * .11F, 0));
            for (int i = 0; i < n; i++)
                for (int j = 0; j < m; j++)
                    for (int[] o : SQUARE) {
                        float u = (j + o[1]) / (float) m, a = (i + o[0]) * Mth.TWO_PI / n, arch = Math.abs(Mth.sin(a)), wide = q.r0 + (q.r - q.r0) * (.35F + .65F * arch * flat) * u;
                        float g = (1 - u) * (1 - u) * Mth.clamp(u * 9 + .35F, 0, 1) * (.4F + .6F * arch) * q.a * k * (pass == 0 ? .62F : .8F) * (.45F + .55F * flat);
                        float[] c = mix(q.c2, q.c, Math.min(1, u * 1.7F));
                        Vector3f at = new Vector3f(side).mul(Mth.cos(a) * wide).add(new Vector3f(rise).mul(Mth.sin(a) * wide));
                        vert(v, p.last().pose(), at.x, at.y, at.z, u * .7F, (i + o[0]) * 3F / n, pass == 0 ? byt(c[0]) : byt(c[0] * g), pass == 0 ? byt(c[1]) : byt(c[1] * g), pass == 0 ? byt(c[2]) : byt(c[2] * g), pass == 0 ? byt(255 * g) : 255);
                    }
        }
    }

    /** A thin edge of light around a black ball. It faces you and is broken here and there. mode poles: brightest above and below, under: brightest below. */
    private static void rim(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, float k) {
        float D = e.length();
        if (D < q.r * 1.05F) return;
        Vector3f d = new Vector3f(e).div(D), side = new Vector3f(0, 1, 0).cross(d);
        if (side.length() < .05F) side = new Vector3f(1, 0, 0);
        side.normalize();
        Vector3f rise = new Vector3f(d).cross(side);
        float r = q.r * D / Mth.sqrt(D * D - q.r * q.r), hot = q.w * .22F;
        boolean poles = q.mode.equals("poles");
        VertexConsumer v = b.getBuffer(veil("white"));
        int n = 96;
        if (q.halo != null) { // an aura in tongues that breathe and creep around the ball. hr: how far it reaches
            float wide = q.r * q.hr * (1 + .06F * Mth.sin(now * .9F));
            for (int i = 0; i < n; i++)
                for (int j = 0; j < 7; j++)
                    for (int[] o : SQUARE) {
                        float u = (j + o[1]) / 7F, a = (i + o[0]) * Mth.TWO_PI / n, x = Mth.cos(a), y = Mth.sin(a);
                        float tongue = .62F + .38F * Mth.sin(a * 5 + now * .5F + 1.5F * Mth.sin(a * 2 - now * .31F)) * Mth.sin(a * 3 - now * .37F);
                        float R = r * .985F + wide * u * tongue, g = .75F * (float) Math.pow(1 - u, 2.2) * (.6F + .4F * tongue) * q.a * k;
                        vert(v, p.last().pose(), (side.x * x + rise.x * y) * R, (side.y * x + rise.y * y) * R, (side.z * x + rise.z * y) * R, .5F, .5F, byt(q.halo[0]), byt(q.halo[1]), byt(q.halo[2]), byt(255 * g));
                    }
        }
        float[] at = {r - q.w * .12F, r + hot * .4F, r + hot, r + q.w * .5F, r + q.w}, lit = {0, 1, .45F, .13F, 0};
        for (int i = 0; i < n; i++)
            for (int j = 0; j < 4; j++)
                for (int[] o : SQUARE) {
                    float a = (i + o[0]) * Mth.TWO_PI / n, y = Mth.sin(a), x = Mth.cos(a);
                    float g = poles ? .06F + .94F * (float) Math.pow(Math.abs(y), 2.2) * (x > 0 ? 1 : .5F + .5F * (1 + x)) : .1F + .9F * (float) Math.pow(.5F - .5F * y, 1.7);
                    g *= .72F + .28F * Mth.sin(a * 5 + now * .23F) * Mth.sin(a * 3 - now * .17F);
                    g *= lit[j + o[1]] * q.a * k;
                    float[] c = mix(q.c2, q.c, (j + o[1]) / 4F);
                    float R = at[j + o[1]];
                    vert(v, p.last().pose(), (side.x * x + rise.x * y) * R, (side.y * x + rise.y * y) * R, (side.z * x + rise.z * y) * R, .5F, .5F, byt(c[0]), byt(c[1]), byt(c[2]), byt(255 * g));
                }
    }

    /** What drags at a star: a thin hollow funnel from a to b, and squares that slide down in it and get smaller. r and r2: half its width at a and at b. */
    private static void pull(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float run, float k) {
        Vector3f from = new Vector3f(q.a3), to = new Vector3f(q.b3), way = new Vector3f(to).sub(from), side = new Vector3f(way).cross(0, 1, 0);
        if (side.length() < .05F) side = new Vector3f(1, 0, 0);
        side.normalize();
        Vector3f rise = new Vector3f(side).cross(way).normalize();
        Matrix4f m = p.last().pose();
        VertexConsumer v = b.getBuffer(veil("white"));
        for (int i = 0; i < 4; i++)
            for (int[] o : SQUARE) {
                int[] c = CORNER[(i + o[0]) % 4];
                float r = o[1] == 0 ? q.r : q.r2, g = (o[1] == 0 ? .04F : .2F) * q.a * k;
                Vector3f at = new Vector3f(way).mul(o[1]).add(from).add(new Vector3f(side).mul(c[0] * r)).add(new Vector3f(rise).mul(c[1] * r));
                vert(v, m, at.x, at.y, at.z, .5F, .5F, byt(q.c[0]), byt(q.c[1]), byt(q.c[2]), byt(255 * g));
            }
        VertexConsumer soft = b.getBuffer(light("blur"));
        for (int i = 0; i < 3; i++) {
            float u = Mth.frac(run * q.speed + q.seed + i / 3F), r = q.r + (q.r2 - q.r) * u, g = edge(u) * q.a * k;
            Vector3f mid = new Vector3f(way).mul(u).add(from);
            for (int j = 0; j < 4; j++) {
                int[] c = CORNER[j], d = CORNER[(j + 1) % 4];
                Vector3f s0 = new Vector3f(mid).add(new Vector3f(side).mul(c[0] * r)).add(new Vector3f(rise).mul(c[1] * r)), s1 = new Vector3f(mid).add(new Vector3f(side).mul(d[0] * r)).add(new Vector3f(rise).mul(d[1] * r));
                soft(p, soft, e, s0, s1, .1F, q.c2, g, g);
                soft(p, soft, e, s0, s1, .3F, q.c, .7F * g, .7F * g);
            }
        }
    }

    // ---- the void

    /** A window into deep space, kind ball or disc. The stars lie far behind it, so they move when you walk around it. */
    private static void stars(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, float k, boolean solid, boolean far) {
        boolean disc = q.kind.equals("disc");
        if (solid) {
            float[] dark = mix(new float[] {2, 2, 4}, q.c, .03F);
            if (disc) tint(p, mesh(q, 0, v -> plate(v, q.r)), RenderType.entitySolid(tex("white")), dark, 1);
            else {
                p.pushPose();
                p.scale(q.r, q.r, q.r);
                tint(p, mesh(q, 0, v -> ball(v, 1, null)), RenderType.entitySolid(tex("white")), dark, 1);
                p.popPose();
            }
            return;
        }
        float D = e.length();
        if (disc ? e.y < .1F : D < q.r * 1.02F) return;
        Vector3f d = disc ? new Vector3f(0, 1, 0) : new Vector3f(e).div(D), side = disc ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0).cross(d).normalize(), rise = new Vector3f(d).cross(side);
        float yaw = disc ? 0 : (float) Math.atan2(d.x, d.z), pitch = disc ? 0 : (float) Math.asin(d.y), most = disc ? 1 : (float) Math.acos(q.r / D);
        if (!disc && !far) { // two torn clouds near the poles, they turn against each other
            VertexConsumer gas = b.getBuffer(light("plasma_hot"));
            cap(p, gas, e, q.r * 1.004F, 1, now * .008F, 0, q.c, .5F * k, .8F, 1);
            cap(p, gas, e, q.r * 1.004F, 1, -now * .008F, .4F, q.c, .5F * k, .8F, -1);
        }
        VertexConsumer v = b.getBuffer(light("stars"));
        int rings = 8, n = 28;
        for (int layer = 0; layer < (far ? 1 : 3); layer++) {
            float deep = q.r * (.6F + layer * 1.5F), size = q.r * (2.2F + layer * 1.1F), du = yaw * (.5F + layer * .35F) + now * (.012F - layer * .004F) + layer * .37F, dv = pitch * (.5F + layer * .35F) + now * .007F + layer * .61F;
            float[] c = mix(q.c, WHITE, .65F - layer * .3F);
            for (int i = 0; i < rings; i++)
                for (int j = 0; j < n; j++)
                    for (int[] o : SQUARE) {
                        float x = (i + o[1]) / (float) rings, a = (j + o[0]) * Mth.TWO_PI / n, sx = Mth.cos(a), sy = Mth.sin(a), g = (1 - x * x * x * x * .9F) * k * (1 - layer * .15F);
                        Vector3f at = disc ? new Vector3f(sx * x * q.r, .01F, sy * x * q.r) : new Vector3f(d).mul(Mth.cos(x * most)).add(new Vector3f(side).mul(sx * Mth.sin(x * most))).add(new Vector3f(rise).mul(sy * Mth.sin(x * most))).mul(q.r * 1.006F);
                        Vector3f w = new Vector3f(at).sub(e);
                        float far2 = (e.dot(d) + deep) / Math.max(.05F, -w.dot(d));
                        Vector3f hit = new Vector3f(w).mul(far2).add(e);
                        vert(v, p.last().pose(), at.x, at.y, at.z, hit.dot(side) / size + du, hit.dot(rise) / size + dv, byt(c[0] * g), byt(c[1] * g), byt(c[2] * g));
                    }
        }
    }

    private static void plate(VertexConsumer v, float r) {
        int n = 32;
        for (int i = 0; i < n; i++) {
            float a = i * Mth.TWO_PI / n, c = (i + 1) * Mth.TWO_PI / n;
            vert(v, ONE, 0, 0, 0, .5F, .5F, 255, 255, 255);
            vert(v, ONE, Mth.cos(c) * r, 0, Mth.sin(c) * r, .5F, .5F, 255, 255, 255);
            vert(v, ONE, Mth.cos(a) * r, 0, Mth.sin(a) * r, .5F, .5F, 255, 255, 255);
            vert(v, ONE, 0, 0, 0, .5F, .5F, 255, 255, 255);
        }
    }

    /** The loops of a magnetic field, from pole to pole. */
    private static void field(VertexConsumer v, Fx q) {
        for (float wide : q.loops)
            for (int i = 0; i < q.n; i++) {
                float a = i * Mth.TWO_PI / q.n + wide, from = (float) Math.asin(Math.sqrt(q.r0 / wide));
                List<Vector3f> way = new ArrayList<>();
                for (int j = 0; j <= 20; j++) {
                    float t = from + (Mth.PI - 2 * from) * j / 20, r = wide * Mth.square(Mth.sin(t));
                    way.add(new Vector3f(r * Mth.sin(t) * Mth.cos(a), r * Mth.cos(t), r * Mth.sin(t) * Mth.sin(a)));
                }
                pipe(v, way, u -> q.w, u -> 1F, 4, 0, 0);
            }
    }

    /** A tube along a way. wide and tall: how often the picture goes around it and along one block of it. */
    private static void pipe(VertexConsumer v, List<Vector3f> way, Function<Float, Float> thick, Function<Float, Float> bright, int m, float wide, float tall) {
        float gone = 0;
        Vector3f up = new Vector3f(.31F, .87F, .38F).normalize();
        List<Vector3f[]> frame = new ArrayList<>();
        for (int i = 0; i < way.size(); i++) {
            Vector3f t = new Vector3f(way.get(Math.min(i + 1, way.size() - 1))).sub(way.get(Math.max(i - 1, 0))).normalize(), s = new Vector3f(t).cross(up);
            if (s.length() < .05F) s = new Vector3f(t).cross(new Vector3f(1, 0, 0));
            s.normalize();
            up = new Vector3f(s).cross(t).normalize();
            frame.add(new Vector3f[] {s, up});
        }
        for (int i = 0; i + 1 < way.size(); i++) {
            float step = way.get(i).distance(way.get(i + 1));
            for (int j = 0; j < m; j++)
                for (int[] o : SQUARE) {
                    int k = i + o[1];
                    float u = k / (float) (way.size() - 1), a = (j + o[0]) * Mth.TWO_PI / m, r = thick.apply(u);
                    int g = byt(255 * bright.apply(u));
                    Vector3f at = new Vector3f(frame.get(k)[0]).mul(Mth.cos(a) * r).add(new Vector3f(frame.get(k)[1]).mul(Mth.sin(a) * r)).add(way.get(k));
                    vert(v, ONE, at.x, at.y, at.z, wide == 0 ? .5F : (j + o[0]) * wide / m, tall == 0 ? .5F : (gone + o[1] * step) * tall, g, g, g);
                }
            gone += step;
        }
    }

    /** What a pulsar throws from its pole. It starts at the place and goes up, or down with a height below zero. end: how bright it still is there. */
    private static void jet(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float run, float k) {
        List<Vector3f> way = new ArrayList<>();
        for (int i = 0; i <= 12; i++) way.add(new Vector3f(0, q.h * i / 12, 0));
        Function<Float, Float> fade = u -> 1 - (1 - q.min) * u * u;
        float tall = 1 / 7F;
        tint(p, mesh(q, 0, v -> pipe(v, way, u -> (q.r + (q.r2 - q.r) * u) * .13F, fade, 8, 0, 0)), light("white"), q.c2, .9F * k);
        tint(p, mesh(q, 1, v -> pipe(v, way, u -> (q.r + (q.r2 - q.r) * u) * .3F, fade, 10, 1, tall)), Eyes.flow("jet_knot", 0, -run * 1.7F), q.c2, .7F * k);
        tint(p, mesh(q, 2, v -> pipe(v, way, u -> q.r + (q.r2 - q.r) * u, fade, 14, 2, tall)), Eyes.flow("jet", run * .35F, -run * 1.1F), q.c, k);
        VertexConsumer v = b.getBuffer(light("blur"));
        for (int i = 0; i < 6; i++) soft(p, v, e, way.get(i * 2), way.get(i * 2 + 2), (q.r + (q.r2 - q.r) * i / 5) * 1.6F, q.c, .3F * k * fade.apply(i / 6F), .3F * k * fade.apply((i + 1) / 6F));
        sprite(p, v, new Vector3f(), e, q.r * 2, q.c, .6F * k);
    }

    /** Something that flows along a way: mana, source, blood. */
    private static void stream(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float run, float k) {
        List<Vector3f> way = new ArrayList<>();
        for (int i = 0; i < q.pts.length; i += 3) way.add(new Vector3f(q.pts[i], q.pts[i + 1], q.pts[i + 2]));
        if (q.mode.equals("cord")) { // a wet string, and drops that creep along it
            mesh(q, 0, v -> pipe(v, way, u -> q.r * (1.25F - .6F * u), u -> 1F, 6, 0, 0)).draw(p, veil("white"), q.c[0] / 255 * .3F, q.c[1] / 255 * .3F, q.c[2] / 255 * .3F, .9F * Math.min(1, k * 4));
            VertexConsumer v = b.getBuffer(light("blur"));
            for (int i = 0; i < 4; i++) {
                float u = Mth.frac(run * q.speed + q.seed + i / 4F), x = u * (way.size() - 1);
                int j = Math.min((int) x, way.size() - 2);
                sprite(p, v, new Vector3f(way.get(j)).lerp(way.get(j + 1), x - j), e, q.r * 2.6F, q.c2, .9F * edge(u) * k);
            }
            return;
        }
        Function<Float, Float> ends = u -> q.min + (1 - q.min) * Mth.clamp(Math.min(u, 1 - u) * 8, 0, 1);
        tint(p, mesh(q, 0, v -> pipe(v, way, u -> q.r * .45F, ends, 6, 0, 0)), light("white"), mix(q.c, q.c2, .6F), .45F * k);
        tint(p, mesh(q, 1, v -> pipe(v, way, u -> q.r * .7F, ends, 8, 1, .25F)), Eyes.flow("jet_knot", 0, -run * q.speed * 1.6F), q.c2, k);
        tint(p, mesh(q, 2, v -> pipe(v, way, u -> q.r, ends, 10, 2, .2F)), Eyes.flow("jet", run * q.speed * .3F, -run * q.speed), q.c, .9F * k);
    }

    /** A cut crystal with a light inside. r: half its width, h: its height, n: sides. It beats like a heart when beat says so. */
    private static void gem(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, float k, boolean solid, BigMachine m) {
        float u = Mth.frac(now * q.beat), hit = q.beat == 0 ? 0 : (float) (Math.exp(-u * 7) + .6 * Math.exp(-Math.abs(u - .24F) * 13)), grow = (1 + .05F * hit) * (solid ? 1 : 1.004F);
        p.pushPose();
        p.scale(grow, grow, grow);
        if (solid) mesh(q, 0, v -> cut(v, q, false)).draw(p, RenderType.entitySolid(tex(q.mode)), .7F + .3F * hit * k, .7F + .3F * hit * k, .7F + .3F * hit * k, 1);
        else {
            tint(p, mesh(q, 1, v -> cut(v, q, true)), light("gem_edge"), q.c2, (.05F + .16F * hit) * k);
            tint(p, mesh(q, 0, v -> cut(v, q, false)), light("gem_in"), q.c, (.12F + .5F * hit) * k);
        }
        p.popPose();
        if (solid) return;
        sprite(p, b.getBuffer(light("blur")), new Vector3f(), e, q.h * (.6F + .08F * hit), q.c, q.a * (.12F + .3F * hit) * k);
    }

    /** How wide the seed is at a height from 0 to 1. */
    private static Vector3f skin(Fx q, float u, float a) {
        float w = q.r * (float) Math.pow(Mth.sin(Mth.PI * (float) Math.pow(u, .82)), .8);
        return new Vector3f(Mth.cos(a) * w, (u - .5F) * q.h, Mth.sin(a) * w);
    }

    /**
     * A seed head. Its scales sit in the spirals of a sunflower and open from the foot to the top, wave after wave. Light comes out of the gaps, and pollen out of the top.
     * r: half its width, h: its height, n: scales, star: threads around it, c and c2: the two kinds of scale, halo: the light inside.
     */
    private static void seed(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, State s, float k, boolean solid, boolean far) {
        float wave = Mth.frac(s.run * q.speed) * 1.5F - .2F, golden = 2.3999632F;
        if (solid) mesh(q, 0, v -> pipe(v, java.util.stream.IntStream.rangeClosed(0, 14).mapToObj(i -> new Vector3f(0, (i / 14F - .5F) * q.h, 0)).toList(), u -> skin(q, Mth.clamp(u, .001F, .999F), 0).x * .93F, u -> 1F, 14, 3, .3F)).draw(p, RenderType.entityCutoutNoCull(tex("seed")), .1F, .09F, .13F, 1);
        VertexConsumer body = solid ? b.getBuffer(RenderType.entityCutoutNoCull(tex("seed"))) : null;
        for (int pass = 0; pass < (solid ? 1 : 2); pass++) {
            VertexConsumer v = solid ? body : b.getBuffer(light(pass == 0 ? "white" : "gem_edge"));
            for (int i = 0; i < q.n; i++) {
                float u = .03F + .92F * (i + .5F) / q.n, a = i * golden, d = (u - wave) / .13F, open = .07F + .03F * Mth.sin(now * .8F + u * 5) + .85F * s.power * (float) Math.exp(-d * d);
                Vector3f at = skin(q, u, a), rise = skin(q, u + .02F, a).sub(skin(q, u - .02F, a)).normalize(), side = new Vector3f(-Mth.sin(a), 0, Mth.cos(a)), out = new Vector3f(side).cross(rise).normalize();
                if (out.x * at.x + out.z * at.z < 0) out.negate();
                float o = .16F + open, len = 2.9F * Mth.sqrt(q.r * q.h / q.n) * (.55F + .45F * Mth.sin(Mth.PI * u)), half = len * .42F;
                Vector3f way = new Vector3f(rise).mul(Mth.cos(o)).add(new Vector3f(out).mul(Mth.sin(o))), top = new Vector3f(out).mul(Mth.cos(o)).sub(new Vector3f(rise).mul(Mth.sin(o)));
                at.sub(new Vector3f(rise).mul(len * .35F));
                Vector3f tip = new Vector3f(way).mul(len).add(at), mid = new Vector3f(way).mul(len * .42F).add(at), ridge = new Vector3f(top).mul(half * .32F).add(mid);
                float[] c = i % 2 == 0 ? q.c : q.c2;
                float lit = solid ? 1 : pass == 0 ? open * 1.1F - .1F : .3F + .7F * open;
                if (!solid && pass == 0) c = mix(q.halo, c, .35F);
                Vector3f off = new Vector3f(top).mul(solid ? 0 : pass == 0 ? -.03F : .015F);
                for (int w = -1; w < 2; w += 2) {
                    Vector3f edge = new Vector3f(side).mul(half * w).add(mid);
                    float sun = solid ? Mth.clamp(.5F + .4F * (top.y * .7F + (top.x - top.z) * .4F) + .1F * w * side.x, .16F, 1) : lit * k;
                    Vector3f[] f = {at, edge, tip, ridge};
                    float[] deep = solid ? new float[] {.16F, .7F, 1.15F, .58F} : pass == 0 ? new float[] {1, .7F, .12F, .8F} : new float[] {.3F, .8F, 1, .6F};
                    for (int j = 0; j < 4; j++) vert(v, p.last().pose(), f[j].x + off.x, f[j].y + off.y, f[j].z + off.z, j == 0 || j == 1 ? 0 : 1, j == 1 || j == 2 ? 0 : 1, byt(c[0] * sun * deep[j]), byt(c[1] * sun * deep[j]), byt(c[2] * sun * deep[j]));
                }
            }
        }
        for (int i = 0; i < q.star; i++) { // threads that grow from the foot, bend out and carry a grain each
            float a = (i + .5F) * Mth.TWO_PI / q.star, sway = Mth.sin(now * .55F + i * 2.1F) * .3F, R = q.r * (1.75F + .15F * (i % 2)), high = q.h * (.18F + .2F * (i % 2));
            float[] c = i % 2 == 0 ? q.c : q.c2;
            Vector3f foot = new Vector3f(Mth.cos(a) * .4F, -q.h * .56F, Mth.sin(a) * .4F), knee = new Vector3f(Mth.cos(a) * R * 1.15F, -q.h * .4F, Mth.sin(a) * R * 1.15F), end = new Vector3f(Mth.cos(a + sway * .3F) * R, high + sway * .5F, Mth.sin(a + sway * .3F) * R), last = foot;
            if (solid) for (int j = 1; j <= 10; j++) {
                float u = j / 10F, w = .085F - .045F * u;
                Vector3f now_ = new Vector3f(foot).mul((1 - u) * (1 - u)).add(new Vector3f(knee).mul(2 * u * (1 - u))).add(new Vector3f(end).mul(u * u));
                strip(p, body, e, last, now_, w, c, .25F + .4F * u);
                last = now_;
            }
            float ripe = s.power * (float) Math.exp(-Math.pow((wave - .95F) / .2F, 2));
            if (solid) for (int j = 0; j < 8; j++) {
                float g = .2F, x0 = j * Mth.HALF_PI + now * .4F + i, y = j < 4 ? .34F : -.34F, sun = (j < 4 ? .95F : .5F) * (j % 2 == 0 ? 1 : .8F);
                float[][] f = {{0, y, 0}, {Mth.cos(x0) * g, 0, Mth.sin(x0) * g}, {Mth.cos(x0 + Mth.HALF_PI) * g, 0, Mth.sin(x0 + Mth.HALF_PI) * g}, {0, y, 0}};
                for (float[] w : f) vert(body, p.last().pose(), end.x + w[0], end.y + w[1], end.z + w[2], w[1] == 0 ? .2F : .5F, .5F, byt(c[0] * sun), byt(c[1] * sun), byt(c[2] * sun));
            }
            else sprite(p, b.getBuffer(light("blur")), end, e, .75F, c, (.3F + .6F * ripe) * k);
        }
        if (solid) return;
        VertexConsumer blur = b.getBuffer(light("blur"));
        sprite(p, blur, new Vector3f(0, 0, 0), e, q.h * .85F, q.halo, .22F * k);
        sprite(p, blur, new Vector3f(0, (wave - .5F) * q.h, 0), e, q.r * 2.4F, q.halo, .4F * k * s.power * Mth.clamp(wave * 4, 0, 1) * Mth.clamp((1.15F - wave) * 4, 0, 1));
        if (far) return;
        VertexConsumer v = b.getBuffer(light("spark"));
        for (int i = 0; i < 90; i++) { // pollen: thrown out where the wave ends, then it sinks slowly onto the wide petals
            float s1 = chance(i, 12.9), s2 = chance(i, 78.2), t = Mth.frac(s.run * q.speed * .5F + i % 2 * .5F - .39F - .05F * s1), a = i * golden + t * (.6F + s2), go = 1 - (float) Math.exp(-t * 5), R = (2 + 11 * Mth.sqrt(s2)) * go;
            float y = q.h * .5F + (2 + 3 * s1) * go - 11 * t * t * (.6F + .4F * s2);
            sprite(p, v, new Vector3f(Mth.cos(a) * R, y, Mth.sin(a) * R), e, .09F + .06F * s1, mix(i % 3 == 0 ? q.halo : i % 3 == 1 ? q.c : q.c2, WHITE, .2F), Mth.clamp(t * 20, 0, 1) * Mth.clamp((1 - t) * 3, 0, 1) * k * s.power);
        }
    }

    /** The faces of the crystal. Each one keeps its own shade, so the light seems to come from one side. */
    private static void cut(VertexConsumer v, Fx q, boolean plain) {
        int n = (int) q.n;
        float[] y = {-q.h / 2, -q.h * (.18F + q.r0), q.h * (.12F - q.r0), q.h / 2};
        Vector3f[][] ring = new Vector3f[4][n + 1];
        for (int j = 0; j < 4; j++)
            for (int i = 0; i <= n; i++) {
                float a = (i % n) * Mth.TWO_PI / n + q.seed, w = q.r * (j == 0 || j == 3 ? .06F : j == 1 ? .82F : 1) * (.9F + .2F * chance((int) (i % n + q.seed * 10), 12.9));
                ring[j][i] = new Vector3f(Mth.cos(a) * w, y[j] + (j == 0 || j == 3 ? 0 : (chance((int) (i % n * 3 + j + q.seed * 10), 78.2) - .5F) * q.h * .12F), Mth.sin(a) * w);
            }
        for (int j = 0; j < 3; j++)
            for (int i = 0; i < n; i++) {
                Vector3f a = ring[j][i], c = ring[j][i + 1], d = ring[j + 1][i + 1], f = ring[j + 1][i], out = new Vector3f(f).sub(a).cross(new Vector3f(c).sub(a)).normalize();
                int g = plain ? 255 : byt(255 * Mth.clamp(.52F + .5F * (out.x * .45F + out.y * .75F + out.z * -.45F), .22F, 1));
                float tall = a.distance(f) / 2;
                vert(v, ONE, a.x, a.y, a.z, 0, plain ? 1 : tall, g, g, g);
                vert(v, ONE, f.x, f.y, f.z, 0, 0, g, g, g);
                vert(v, ONE, d.x, d.y, d.z, 1, 0, g, g, g);
                vert(v, ONE, c.x, c.y, c.z, 1, plain ? 1 : tall, g, g, g);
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

    /** Lightning. It takes a new way four times a second, and follows its front when it has one. */
    private static void bolt(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, float now, float k, State s) {
        if (q.ph >= 0 && Mth.positiveModulo(q.ph * q.fronts - now * q.speed, 1) < .38F) return;
        float beat = now * 4 + q.n * .37F, fade = 1 - .45F * Mth.frac(beat);
        int seed = (int) beat * 31 + (int) (q.n * 101) + (int) (q.a3[0] * 7 + q.b3[1] * 13);
        Vector3f from = new Vector3f(q.a3), to = new Vector3f(q.b3);
        List<Vector3f> way = arc(p, b, q, e, from, to, seed, 1.3F, 1, k * fade);
        Vector3f fork = way.get(3 + seed % 3), out = new Vector3f(fork).lerp(to, .55F).add((chance(seed, 5.1) - .5F) * 4, (chance(seed, 9.7) - .5F) * 5, (chance(seed, 3.3) - .5F) * 4);
        arc(p, b, q, e, fork, out, seed + 50, .7F, .55F, k * fade * .7F);
        VertexConsumer v = b.getBuffer(light("blur"));
        sprite(p, v, from, e, 1.1F, q.c, .8F * k * fade);
        sprite(p, v, to, e, 1.1F, q.c, .8F * k * fade);
    }

    /** One branch: a white line in a soft sleeve. wild: how far it leaves the straight way. */
    private static List<Vector3f> arc(PoseStack p, MultiBufferSource b, Fx q, Vector3f e, Vector3f from, Vector3f to, int seed, float wild, float thick, float k) {
        List<Vector3f> way = new ArrayList<>();
        for (int i = 0; i <= 9; i++) {
            float j = i % 9 == 0 ? 0 : wild;
            way.add(new Vector3f(from).lerp(to, i / 9F).add((chance(seed + i, 12.9) - .5F) * j, (chance(seed + i, 78.2) - .5F) * j, (chance(seed + i, 37.7) - .5F) * j));
        }
        VertexConsumer white = b.getBuffer(light("white"));
        for (int i = 0; i < 9; i++) strip(p, white, e, way.get(i), way.get(i + 1), .06F * thick, q.c, k);
        VertexConsumer soft = b.getBuffer(light("blur"));
        for (int i = 0; i < 9; i++) soft(p, soft, e, way.get(i), way.get(i + 1), .5F * thick, q.c, .5F * k, .5F * k);
        return way;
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
                            float x = .5F + .5F * Mth.sin(a * 3 + lg * 9), y = .5F + .5F * Mth.sin(a * 7 - lg * 15), f = (float) Math.pow(1 - u, 1.6) * Mth.clamp(u / .06F, .25F, 1), g = Math.min(1, 2.3F * f * (thin ? .75F * x * y : .45F + .35F * x) * q.a);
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
        /** Makes what lies below brighter in its own colors. */
        private static final TransparencyStateShard LIFT = new TransparencyStateShard("sith_lift", () -> {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE);
        }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        });

        static RenderType lift(String n, float u) {
            return flow(n, u, 0, LIFT);
        }

        static RenderType flow(String n, float u, float v) {
            return flow(n, u, v, ADDITIVE_TRANSPARENCY);
        }

        private static RenderType flow(String n, float u, float v, TransparencyStateShard how) {
            return create("sith_flow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true, CompositeState.builder()
                .setShaderState(RENDERTYPE_ENERGY_SWIRL_SHADER).setTextureState(new RenderStateShard.TextureStateShard(tex(n), false, false)).setTexturingState(new OffsetTexturingStateShard(u % 1, v % 1)).setTransparencyState(how).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        }
    }
}
