package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.omega.sithcompanion.Blades;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.Force;
import dev.omega.sithcompanion.Force.Power;
import dev.omega.sithcompanion.item.BladeItem;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Random;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The two keys of the Force, its small meter, and how the powers look. Also the hum of a lit kyber weapon. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class ForceClient {
    static final KeyMapping USE = key("force_use", InputConstants.KEY_Y);
    static final KeyMapping WHEEL = key("force_wheel", InputConstants.KEY_I);

    static Force.State state = new Force.State(0, 0, 0, 0, 1, 0, new int[Power.values().length], false);
    static Power chosen;
    private static long stateAt, shownUntil;

    private record Look(Power power, Entity by, Vec3 at, Vec3 way, List<Entity> targets, long start) {}

    private record Find(AABB box, int rgb) {}

    private static final RenderType LIGHT = RenderType.eyes(Companion.id("textures/effect/glow.png"));
    private static final List<Look> LOOKS = new ArrayList<>();
    private static List<Find> finds = List.of();
    private static long findsUntil;
    private static Hum hum;

    private static KeyMapping key(String name, int key) {
        return new KeyMapping("key.sithcompanion." + name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, key, "key.categories.sithcompanion");
    }

    @Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ForceSetup { // not "Setup": Forge mixes up handlers of two classes with one simple name in a package
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            e.register(USE);
            e.register(WHEEL);
        }

        @SubscribeEvent
        public static void overlay(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("force", (gui, g, part, w, h) -> {
                if (Minecraft.getInstance().screen == null && !Minecraft.getInstance().options.hideGui && now() < shownUntil) meter(g, w / 2 - 36, h / 2 + 22);
            });
        }

        private ForceSetup() {}
    }

    static long now() {
        var level = Minecraft.getInstance().level;
        return level == null ? 0 : level.getGameTime();
    }

    // ---- news from the server

    public static void state(Force.State s) {
        state = s;
        stateAt = now();
        if (chosen == null || !knows(chosen)) chosen = List.of(Power.values()).stream().filter(ForceClient::knows).findFirst().orElse(null);
        shownUntil = s.used() ? stateAt + 80 : 0;
    }

    public static void show(Force.Show s) {
        var level = Minecraft.getInstance().level;
        Entity by = level == null ? null : level.getEntity(s.player());
        if (by == null) return;
        if (s.power() == Power.SENSE) {
            sense(by.blockPosition(), s.targets()[1]);
            findsUntil = now() + s.targets()[0];
            return;
        }
        List<Entity> l = new ArrayList<>();
        for (int id : s.targets()) if (level.getEntity(id) != null) l.add(level.getEntity(id));
        LOOKS.add(new Look(s.power(), by, by.position(), by.getLookAngle(), l, now()));
    }

    static boolean knows(Power p) {
        return (state.known() >> p.ordinal() & 1) != 0;
    }

    static float meterNow() {
        return Mth.clamp(state.meter() + (now() - stateAt) / 20F * state.regen(), 0, state.max());
    }

    /** Ticks until the power is ready. */
    static int wait(Power p) {
        return (int) Math.max(0, state.waits()[p.ordinal()] - (now() - stateAt));
    }

    static void icon(GuiGraphics g, Power p, int x, int y, int size, boolean bright) {
        float c = bright ? 1 : 0.35F;
        g.setColor(c, c, c, 1);
        g.blit(Companion.id("textures/gui/force/" + p.id() + ".png"), x, y, size, size, 0, 0, 16, 16, 16, 16);
        g.setColor(1, 1, 1, 1);
    }

    static void meter(GuiGraphics g, int x, int y) {
        g.fill(x + 19, y + 5, x + 73, y + 12, 0xC0101018);
        g.fill(x + 20, y + 6, x + 20 + Math.round(52 * meterNow() / state.max()), y + 9, 0xFF6FC8FF);
        g.fill(x + 20, y + 10, x + 20 + Math.round(52 * state.progress()), y + 11, 0xFFFFD75E);
        if (chosen != null) icon(g, chosen, x, y, 16, wait(chosen) == 0);
        g.drawString(Minecraft.getInstance().font, String.valueOf(state.level()), x + 76, y + 5, 0xFFD75E);
    }

    // ---- every tick

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (e.phase == TickEvent.Phase.START) { // later in the tick the game throws away the clicks of a player who blocks
            LocalPlayer p = mc.player;
            if (p.isUsingItem() && BladeItem.lit(p.getUseItem()) && !p.getCooldowns().isOnCooldown(p.getUseItem().getItem()) && mc.options.keyAttack.consumeClick()) {
                Blades.ask();
                mc.gameMode.releaseUsingItem(p);
            }
            return;
        }
        while (WHEEL.consumeClick()) if (mc.screen == null) mc.setScreen(new ForceWheel());
        while (USE.consumeClick()) {
            if (chosen == null) mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("sithcompanion.force.unknown"), true);
            else Force.ask(chosen);
        }
        LOOKS.removeIf(l -> now() - l.start > 14 || now() < l.start);
        if (now() > findsUntil) finds = List.of();
        if (Config.BLADE_HUM.get() && (hum == null || hum.isStopped()) && lit(mc.player)) mc.getSoundManager().play(hum = new Hum(mc.player));
    }

    private static boolean lit(LocalPlayer p) {
        return BladeItem.lit(p.getMainHandItem()) || BladeItem.lit(p.getOffhandItem());
    }

    private static final class Hum extends AbstractTickableSoundInstance {
        private final LocalPlayer by;

        Hum(LocalPlayer by) {
            super(Companion.BLADE_HUM.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.by = by;
            looping = true;
            volume = 0.12F;
            relative = true;
        }

        @Override
        public void tick() {
            if (by.isRemoved() || !lit(by)) stop();
        }
    }

    // ---- sense

    private static void sense(BlockPos mid, int range) {
        var level = Minecraft.getInstance().level;
        List<Find> l = new ArrayList<>();
        for (BlockPos p : BlockPos.withinManhattan(mid, range, range, range)) { // the nearest first
            BlockState s = level.getBlockState(p);
            if (s.isAir() || p.distSqr(mid) > range * range) continue;
            boolean chest = s.is(Tags.Blocks.CHESTS) || s.is(Tags.Blocks.BARRELS);
            if (chest || s.is(Tags.Blocks.ORES)) l.add(new Find(new AABB(p).deflate(chest ? 0.05 : 0.12), chest ? 0xFFC83C : 0x5AD7FF));
            if (l.size() == 400) break;
        }
        finds = l;
    }

    private static final class Lines extends RenderType {
        static final RenderType THROUGH_WALLS = create("sithcompanion_sense", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536, false, false,
            CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER).setLineState(new LineStateShard(OptionalDouble.of(2))).setDepthTestState(NO_DEPTH_TEST)
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

        private Lines() {
            super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.LINES, 0, false, false, () -> {}, () -> {});
        }
    }

    // ---- the picture

    @SubscribeEvent
    public static void draw(RenderLevelStageEvent e) {
        boolean powers = e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES && !LOOKS.isEmpty();
        boolean sense = e.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL && !finds.isEmpty();
        if (!powers && !sense) return;
        PoseStack pose = e.getPoseStack();
        Vec3 cam = e.getCamera().getPosition();
        MultiBufferSource.BufferSource to = Minecraft.getInstance().renderBuffers().bufferSource();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        if (sense) {
            float a = Mth.clamp((findsUntil - now() - e.getPartialTick()) / 20, 0, 1) * 0.8F;
            VertexConsumer v = to.getBuffer(Lines.THROUGH_WALLS);
            for (Find f : finds) LevelRenderer.renderLineBox(pose, v, f.box, (f.rgb >> 16 & 255) / 255F, (f.rgb >> 8 & 255) / 255F, (f.rgb & 255) / 255F, a);
            to.endBatch(Lines.THROUGH_WALLS);
        } else {
            VertexConsumer v = to.getBuffer(LIGHT);
            for (Look l : LOOKS) look(v, pose.last().pose(), l, now() - l.start + e.getPartialTick(), e.getPartialTick());
            to.endBatch(LIGHT);
        }
        pose.popPose();
    }

    private static void look(VertexConsumer v, Matrix4f m, Look l, float age, float part) {
        Vec3 chest = l.at.add(0, l.by.getBbHeight() * 0.75, 0), up = new Vec3(0, 1, 0);
        switch (l.power) {
            case PUSH, PULL -> {
                for (int i = 0; i < 3; i++) {
                    float t = (age - i * 2) / 9;
                    if (t <= 0 || t >= 1) continue;
                    float d = l.power == Power.PUSH ? t : 1 - t;
                    ring(v, m, chest.add(l.way.scale(1 + d * 8)), l.way, 0.4F + d * 2.2F, 0.22F, 0x9FD8FF, (float) Math.sin(t * Math.PI) * 0.8F);
                }
            }
            case LEAP -> ring(v, m, l.at.add(0, 0.1, 0), up, 0.4F + age * 0.25F, 0.25F, 0xB8FFC8, Math.max(0, 1 - age / 9));
            case HEAL -> {
                List<Entity> all = l.targets.isEmpty() ? List.of(l.by) : l.targets;
                for (Entity x : all) for (int i = 0; i < 3; i++) {
                    float t = (age - i * 2.5F) / 9;
                    if (t > 0 && t < 1) ring(v, m, x.getPosition(part).add(0, t * x.getBbHeight(), 0), up, x.getBbWidth() * 0.9F, 0.14F, 0x59C8FF, (float) Math.sin(t * Math.PI));
                }
            }
            case LIGHTNING -> {
                if (age > 11) return;
                Vec3 look = l.by.getViewVector(part), right = look.cross(up).normalize();
                Vec3 hand = l.by.getEyePosition(part).add(look.scale(0.6)).add(right.scale(-0.45)).add(0, -0.4, 0);
                Random r = new Random((long) (age / 2) * 31 + l.start);
                List<Vec3> ends = new ArrayList<>(l.targets.stream().map(x -> x.getPosition(part).add(0, x.getBbHeight() * 0.6, 0)).toList());
                if (ends.isEmpty()) for (int i = 0; i < 3; i++) ends.add(hand.add(look.scale(5)).add(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()));
                for (Vec3 end : ends) for (int i = 0; i < 2; i++) bolt(v, m, hand, end, r, 1 - age / 14);
            }
            default -> {}
        }
    }

    /** A round band of light: flat like a coin when the eye looks through it, upright like a hoop when the eye looks at its edge. */
    private static void ring(VertexConsumer v, Matrix4f m, Vec3 mid, Vec3 axis, float radius, float width, int rgb, float strength) {
        Vec3 a = axis.cross(Math.abs(axis.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), b = axis.cross(a).normalize();
        Vector3f center = m.transformPosition(mid.toVector3f()), up = m.transformDirection(axis.toVector3f());
        boolean coin = Math.abs(center.normalize(new Vector3f()).dot(up)) > 0.5F;
        Vector3f p = null, side = null;
        for (int i = 0; i <= 32; i++) {
            double t = Math.PI * 2 * i / 32;
            Vector3f q = m.transformPosition(mid.add(a.scale(Math.cos(t) * radius)).add(b.scale(Math.sin(t) * radius)).toVector3f());
            Vector3f out = coin ? q.sub(center, new Vector3f()).normalize(width) : up.normalize(width, new Vector3f());
            if (p != null) {
                band(v, p, side, q, out, rgb, strength); // both sides, one of them is never drawn
                band(v, q, out, p, side, rgb, strength);
            }
            p = q;
            side = out;
        }
    }

    private static void bolt(VertexConsumer v, Matrix4f m, Vec3 from, Vec3 to, Random r, float strength) {
        int n = Math.max(3, (int) (from.distanceTo(to) * 1.8));
        Vector3f last = m.transformPosition(from.toVector3f());
        for (int i = 1; i <= n; i++) {
            double wild = 0.05 + 0.2 * Math.sin(Math.PI * i / n);
            Vector3f p = m.transformPosition(from.lerp(to, i / (double) n).add(r.nextGaussian() * wild, r.nextGaussian() * wild, r.nextGaussian() * wild).toVector3f());
            ribbon(v, last, p, 0.11F, 0x5A30FF, strength * 0.8F);
            ribbon(v, last, p, 0.028F, 0xE8E0FF, strength);
            last = p;
        }
    }

    /** A soft bar of light between two points of the view, round at both ends, that always faces the eye. */
    private static void ribbon(VertexConsumer v, Vector3f a, Vector3f b, float r, int rgb, float strength) {
        boolean flat = RenderSystem.getProjectionMatrix().m33() == 1; // a screen has no vanishing point
        Vector3f eye = flat ? new Vector3f(0, 0, 1) : a.add(b, new Vector3f()).normalize();
        Vector3f side = b.sub(a, new Vector3f()).cross(eye);
        if (side.lengthSquared() < 1e-9F) side.set(1, 0, 0);
        side.normalize(r);
        Vector3f along = eye.cross(side, new Vector3f()).normalize(r);
        quad(v, a.sub(along, new Vector3f()), side, 0, a, side, 0.5F, rgb, strength);
        band(v, a, side, b, side, rgb, strength);
        quad(v, b, side, 0.5F, b.add(along, new Vector3f()), side, 1, rgb, strength);
    }

    /** The straight part: the middle row of the picture, stretched. */
    private static void band(VertexConsumer v, Vector3f a, Vector3f sideA, Vector3f b, Vector3f sideB, int rgb, float strength) {
        quad(v, a, sideA, 0.5F, b, sideB, 0.5F, rgb, strength);
    }

    private static void quad(VertexConsumer v, Vector3f a, Vector3f sideA, float ta, Vector3f b, Vector3f sideB, float tb, int rgb, float strength) {
        corner(v, a, sideA, -1, ta, rgb, strength);
        corner(v, b, sideB, -1, tb, rgb, strength);
        corner(v, b, sideB, 1, tb, rgb, strength);
        corner(v, a, sideA, 1, ta, rgb, strength);
    }

    private static void corner(VertexConsumer v, Vector3f p, Vector3f side, int s, float t, int rgb, float strength) {
        v.vertex(p.x + side.x * s, p.y + side.y * s, p.z + side.z * s).color((int) ((rgb >> 16 & 255) * strength), (int) ((rgb >> 8 & 255) * strength), (int) ((rgb & 255) * strength), 255)
            .uv(s < 0 ? 0 : 1, t).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0, 1, 0).endVertex();
    }

    private ForceClient() {}
}
