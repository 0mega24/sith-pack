package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.omega.sithcompanion.Blades;
import dev.omega.sithcompanion.Comet;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Kyber;
import dev.omega.sithcompanion.item.BladeItem;
import dev.omega.sithcompanion.item.BladeItem.Kind;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The kyber weapons: metal parts from a model, and parts of flat light that move. One pixel is 1/16 of a block, like on every other item. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BladeLook extends BlockEntityWithoutLevelRenderer {
    private static final float PX = 1 / 16F;
    /** Shader packs treat it as a thing that shines. */
    private static final RenderType LIGHT = RenderType.beaconBeam(Companion.id("textures/effect/white.png"), false);
    private static final Vector3f UP = new Vector3f(0, 1, 0);
    private static final RandomSource RANDOM = RandomSource.create();

    private record Move(Blades.Did did, long start, Vec3 at, float yaw) {}

    private static final Map<Integer, Move> MOVES = new HashMap<>();
    /** Whose hand is drawn right now, outside of the first person. */
    private static LivingEntity holder;

    public static final IClientItemExtensions EXTENSION = new IClientItemExtensions() {
        private BladeLook look;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (look == null) look = new BladeLook();
            return look;
        }

        /** The weapon lies across the view while it blocks. The two heavy ones have a swing of their own for the special move. */
        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer p, HumanoidArm arm, ItemStack s, float part, float equip, float swing) {
            int side = arm == HumanoidArm.RIGHT ? 1 : -1;
            Kind kind = ((BladeItem) s.getItem()).kind;
            if (p.isUsingItem() && p.getUseItem() == s) {
                pose.translate(side * 0.42F, -0.42F, -0.8F);
                pose.mulPose(Axis.ZP.rotationDegrees(side * 58));
                pose.mulPose(Axis.XP.rotationDegrees(12));
                return true;
            }
            float age = age(p, kind);
            if (age < 0 || age > 12 || kind != Kind.FAULTLINE && kind != Kind.DUSKREAPER) return false;
            float t = Mth.clamp(age / 6, 0, 1), e = t * t * (3 - 2 * t);
            pose.translate(side * 0.4F, -0.35F, -0.85F);
            if (kind == Kind.FAULTLINE) pose.mulPose(Axis.XP.rotationDegrees(50 - 125 * e));
            else {
                pose.mulPose(Axis.YP.rotationDegrees(side * (-70 + 170 * e)));
                pose.mulPose(Axis.XP.rotationDegrees(-45));
            }
            return true;
        }
    };

    private BladeLook() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static ResourceLocation model(String what) {
        return Companion.id("item/" + what);
    }

    private static ResourceLocation part(Kind k, int i) {
        return model("blade/" + k.id() + "_" + i);
    }

    @SubscribeEvent
    public static void models(ModelEvent.RegisterAdditional e) {
        for (Kind k : Kind.values()) {
            for (String s : new String[] {"blade/" + k.id(), "icon/" + k.id(), "icon/" + k.id() + "_on"}) e.register(model(s));
            for (int i = 0; i < k.parts; i++) e.register(part(k, i));
        }
    }

    /** Tint: a tone of the crystal. A weapon without one has a dark hole there. */
    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item e) {
        Companion.BLADES.forEach(b -> e.register((s, tone) -> tone < 0 ? -1 : Kyber.in(s) == null ? 0x1A1B22 : Kyber.in(s).tones[tone], b.get()));
    }

    @SubscribeEvent
    public static void entity(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Companion.COMET.get(), Flying::new);
    }

    public static void show(Blades.Did d) {
        Entity by = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(d.player());
        if (by != null) MOVES.put(d.player(), new Move(d, ForceClient.now(), by.position(), by.getYRot()));
    }

    /** Ticks since this one began a special move with this weapon, or -1. */
    private static float age(LivingEntity by, Kind kind) {
        Move m = by == null ? null : MOVES.get(by.getId());
        float age = m == null || m.did.kind() != kind ? -1 : ForceClient.now() - m.start + Minecraft.getInstance().getFrameTime();
        return age > 20 ? -1 : age;
    }

    @Override
    public void renderByItem(ItemStack s, ItemDisplayContext how, PoseStack pose, MultiBufferSource to, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        Kind kind = ((BladeItem) s.getItem()).kind;
        Kyber k = Kyber.in(s);
        float now = mc.level == null ? 0 : mc.level.getGameTime() % 24000 + mc.getFrameTime();
        float out = mc.level == null || k == null ? 0 : BladeItem.length(s, mc.level.getGameTime() + mc.getFrameTime());
        if (how == ItemDisplayContext.GUI || how == ItemDisplayContext.GROUND || how == ItemDisplayContext.FIXED) {
            metal(model("icon/" + kind.id() + (out > 0 ? "_on" : "")), s, pose, to, out > 0 ? LightTexture.FULL_BRIGHT : light, overlay);
            return;
        }
        if (BladeItem.away(s)) return;
        LivingEntity by = how.firstPerson() ? mc.player : holder;
        pose.pushPose();
        pose.translate(0, 0.5F, 0);
        weapon(s, kind, k, out, now, age(by, kind), pose, to, light, overlay);
        if (kind == Kind.STARCHAIN && out > 0) chain(k, out, now, by, how.firstPerson(), pose, to);
        pose.popPose();
    }

    private static void metal(ResourceLocation model, ItemStack s, PoseStack pose, MultiBufferSource to, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderModelLists(mc.getModelManager().getModel(model), s, light, overlay, pose, ItemRenderer.getFoilBufferDirect(to, Sheets.cutoutBlockSheet(), true, s.hasFoil()));
    }

    /** Everything but the chain. The parts of the light come out one after the other. age: of the special move, or -1. */
    private static void weapon(ItemStack s, Kind kind, Kyber k, float out, float now, float age, PoseStack pose, MultiBufferSource to, int light, int overlay) {
        metal(model("blade/" + kind.id()), s, pose, to, light, overlay);
        if (k == null || kind == Kind.STARCHAIN) return;
        for (int i = 0; i < kind.parts; i++) {
            float in = Mth.clamp(out * kind.parts - i, 0, 1);
            if (kind != Kind.FAULTLINE || i == kind.parts - 1) {
                if (in > 0 && (kind != Kind.FAULTLINE || age < 0)) light(part(kind, i), k, 1, pose, to);
                continue;
            }
            // the shards drift while the blade is off, and burst apart in the special move
            float apart = 1 - in + (age < 0 ? 0 : 2.5F * (float) Math.sin(Math.PI * age / 20)), side = i % 2 == 0 ? 1 : -1;
            pose.pushPose();
            pose.translate(apart * side * (1.2F + i * 0.4F) * PX, apart * (1 + i * 1.1F + 0.5F * (float) Math.sin(now * 0.08 + i * 2)) * PX, apart * (float) Math.sin(now * 0.05 + i) * PX);
            if (out > 0) light(part(kind, i), k, 1, pose, to);
            else metal(part(kind, i), s, pose, to, light, overlay);
            pose.popPose();
        }
    }

    // ---- the chain

    /** From the world to the view of the camera. */
    private static Quaternionf view() {
        var c = Minecraft.getInstance().gameRenderer.getMainCamera();
        return new Quaternionf().rotationX(c.getXRot() * Mth.DEG_TO_RAD).rotateY((c.getYRot() + 180) * Mth.DEG_TO_RAD);
    }

    /** Hangs down from the handle, flies ahead with a swing, and reaches for the target in the special move. */
    private static void chain(Kyber k, float out, float now, LivingEntity by, boolean first, PoseStack pose, MultiBufferSource to) {
        boolean flat = RenderSystem.getProjectionMatrix().m33() == 1; // the player in the inventory: down is up there
        Matrix3f back = new Matrix3f(pose.last().pose()).invert();
        Vector3f down = new Vector3f(0, flat ? 1 : -1, 0), ahead = by == null || flat ? new Vector3f(UP) : first ? new Vector3f(0, 0.05F, -1) : by.getViewVector(1).toVector3f();
        if (!flat && !first) {
            view().transform(down);
            view().transform(ahead);
        }
        back.transform(down).normalize();
        if (!flat) back.transform(ahead).normalize();
        Vector3f at = new Vector3f(8, 5, 8).mul(PX);
        float swing = by == null ? 0 : (float) Math.sin(by.getAttackAnim(Minecraft.getInstance().getFrameTime()) * Math.PI), age = age(by, Kind.STARCHAIN), step = 3.6F;
        int n = 7;
        if (age >= 0 && age < 12) {
            swing = (float) Math.sin(Math.PI * (age + 1) / 13);
            float far = 9;
            Entity target = by.level().getEntity(MOVES.get(by.getId()).did.target());
            if (target != null) {
                Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                Vector3f p = view().transform(target.getPosition(Minecraft.getInstance().getFrameTime()).add(0, target.getBbHeight() * 0.6, 0).subtract(cam).toVector3f());
                pose.last().pose().invert(new org.joml.Matrix4f()).transformPosition(p).sub(at);
                far = p.length();
                ahead.set(p.normalize());
            }
            n = Math.max(n, (int) (far * 16 / step * swing));
            swing = Math.min(1, swing * 3);
        }
        for (int i = 0; i <= n * out; i++) {
            float t = Math.min(1, (i + 1) / 5F);
            Vector3f d = new Vector3f(UP).lerp(down, t * t * (3 - 2 * t)).add((float) Math.sin(now * 0.12 + i * 0.7) * 0.12F, 0, (float) Math.cos(now * 0.09 + i * 0.6) * 0.12F);
            d.lerp(ahead, swing * Math.min(1, i / 2F + 0.3F)).normalize();
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            pose.mulPose(new Quaternionf().rotationTo(UP, d));
            boolean tip = i + 1 > n * out;
            pose.mulPose(Axis.YP.rotationDegrees(tip ? 0 : i * 90));
            pose.translate(-0.5F, tip ? 0 : 1.8F * PX, -0.5F);
            light(part(Kind.STARCHAIN, tip ? 1 : 0), k, 1, pose, to);
            pose.popPose();
            at.add(d.mul(step * PX));
        }
    }

    // ---- light

    /** The tint of a face is the number of its tone. The sides are darker, so the shape reads. */
    private static void light(ResourceLocation model, Kyber k, float bright, PoseStack pose, MultiBufferSource to) {
        BakedModel m = Minecraft.getInstance().getModelManager().getModel(model);
        VertexConsumer v = to.getBuffer(LIGHT);
        for (BakedQuad q : m.getQuads(null, null, RANDOM)) {
            int[] d = q.getVertices();
            int rgb = tone(k, Math.max(0, q.getTintIndex()), bright * shade(q.getDirection()));
            for (int i = 0; i < 4; i++) dot(v, pose, Float.intBitsToFloat(d[i * 8]), Float.intBitsToFloat(d[i * 8 + 1]), Float.intBitsToFloat(d[i * 8 + 2]), rgb);
        }
    }

    private static float shade(Direction d) {
        return d.getAxis() == Direction.Axis.Z ? 1 : d.getAxis() == Direction.Axis.Y ? 0.85F : 0.7F;
    }

    private static int tone(Kyber k, int tone, float bright) {
        int rgb = shell(k.tones[tone], tone == 4 ? 0.7F : 0.55F);
        return (int) ((rgb >> 16 & 255) * bright) << 16 | (int) ((rgb >> 8 & 255) * bright) << 8 | (int) ((rgb & 255) * bright);
    }

    private static BooleanSupplier shaders;

    /** dim: how much of it a shader pack gets. Packs multiply this kind of light until every color turns white, so they need a darker one. */
    private static int shell(int rgb, float dim) {
        if (shaders == null) shaders = shaderSwitch();
        if (!shaders.getAsBoolean()) return rgb;
        float[] c = {rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255};
        int out = 0;
        for (float x : c) out = out << 8 | (int) (Math.pow(x / 255, 1.4) * 255 * dim);
        return out;
    }

    /** Iris and Oculus share this class. The mod does not need either of them. */
    private static BooleanSupplier shaderSwitch() {
        try {
            Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object api = c.getMethod("getInstance").invoke(null);
            var on = c.getMethod("isShaderPackInUse");
            return () -> {
                try {
                    return (boolean) on.invoke(api);
                } catch (ReflectiveOperationException e) {
                    return false;
                }
            };
        } catch (ReflectiveOperationException e) {
            return () -> false;
        }
    }

    private static void dot(VertexConsumer v, PoseStack pose, float x, float y, float z, int rgb) {
        v.vertex(pose.last().pose(), x, y, z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255).uv(0.5F, 0.5F).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
            .normal(pose.last().normal(), 0, 1, 0).endVertex();
    }

    /** A bar of w x h x d pixels with its middle at the origin of the pose. */
    private static void bar(VertexConsumer v, PoseStack pose, float w, float h, float d, Kyber k, int tone) {
        for (Direction f : Direction.values()) {
            Vector3f n = f.step(), a = new Vector3f(n.y, n.z, n.x), b = n.cross(a, new Vector3f());
            for (int i = 0; i < 4; i++) {
                float s = i == 0 || i == 3 ? -1 : 1, t = i < 2 ? -1 : 1;
                dot(v, pose, (n.x + a.x * s + b.x * t) * w / 2 * PX, (n.y + a.y * s + b.y * t) * h / 2 * PX, (n.z + a.z * s + b.z * t) * d / 2 * PX, tone(k, tone, shade(f)));
            }
        }
    }

    // ---- what a move does to the world around it

    @Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
    public static final class World {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void before(RenderLivingEvent.Pre<?, ?> e) {
            holder = e.getEntity();
        }

        @SubscribeEvent
        public static void after(RenderLivingEvent.Post<?, ?> e) {
            holder = null;
        }

        @SubscribeEvent
        public static void draw(RenderLevelStageEvent e) {
            if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || MOVES.isEmpty()) return;
            Minecraft mc = Minecraft.getInstance();
            long now = ForceClient.now();
            MOVES.values().removeIf(m -> now - m.start > 24 || now < m.start);
            Vec3 cam = e.getCamera().getPosition();
            PoseStack pose = e.getPoseStack();
            MultiBufferSource.BufferSource to = mc.renderBuffers().bufferSource();
            for (Move m : MOVES.values()) {
                if (!(mc.level.getEntity(m.did.player()) instanceof LivingEntity by)) continue;
                Kyber k = Kyber.in(by.getMainHandItem().getItem() instanceof BladeItem ? by.getMainHandItem() : by.getOffhandItem());
                if (k == null) continue;
                Vec3 at = (m.did.kind() == Kind.DUSKREAPER ? by.getPosition(e.getPartialTick()) : m.at).subtract(cam);
                pose.pushPose();
                pose.translate(at.x, at.y, at.z);
                pose.mulPose(Axis.YP.rotationDegrees(-m.yaw));
                trace(m.did.kind(), k, now - m.start + e.getPartialTick(), pose, to);
                pose.popPose();
            }
            to.endBatch(LIGHT);
        }

        private World() {}
    }

    /** z is ahead of the player. */
    private static void trace(Kind kind, Kyber k, float age, PoseStack pose, MultiBufferSource to) {
        VertexConsumer v = to.getBuffer(LIGHT);
        switch (kind) {
            case FAULTLINE -> { // blades of crystal break out of the ground, one after the other
                for (int i = 0; i < 7; i++) {
                    float t = (age - i) / 15;
                    if (t <= 0 || t >= 1) continue;
                    float up = Math.min(1, Math.min(t * 6, (1 - t) * 4));
                    pose.pushPose();
                    pose.translate((i % 2 == 0 ? 0.12F : -0.12F) * i, (up - 1) * 1.6F, 1.8F + i);
                    pose.mulPose(Axis.YP.rotationDegrees(i % 2 == 0 ? 25 : -25));
                    pose.mulPose(Axis.ZP.rotationDegrees(i % 2 == 0 ? -14 : 14));
                    pose.translate(-0.5F, -9 * PX - (i < 2 ? 0.5F : 0), -0.5F);
                    for (int j = 0; j < kind.parts - 1; j++) light(part(kind, j), k, 1, pose, to);
                    pose.popPose();
                }
            }
            case DUSKREAPER -> { // a sickle of light goes once all the way round
                float head = Math.min(age / 9, 1) * 400, gone = Mth.clamp((age - 9) / 5, 0, 1);
                for (int i = 0; i < 34; i++) {
                    float w = (1 - gone) * (1 - i / 34F);
                    if (head - i * 5 < 0 || w <= 0) continue;
                    pose.pushPose();
                    pose.translate(0, 0.75F, 0);
                    pose.mulPose(Axis.ZP.rotationDegrees(14));
                    pose.mulPose(Axis.YP.rotationDegrees(-60 + head - i * 5));
                    pose.translate(0, 0, 4);
                    float z = 0;
                    for (int tone = 4; tone > 0; tone--) {
                        int px = Math.round(w * (tone == 4 ? 2 : 3));
                        if (px == 0) continue;
                        pose.translate(0, 0, -(z + px) / 2 * PX);
                        bar(v, pose, 6, 1 + tone / 3, px, k, tone);
                        z = px;
                    }
                    pose.popPose();
                }
            }
            case TWINFANG -> { // two scratches in the air
                for (int i = 0; i < 24; i++) {
                    float t = age / 9 - i / 24F;
                    if (t < 0 || t > 0.6F) continue;
                    int px = Math.round(3 * (1 - t / 0.6F) * (float) Math.sin(Math.PI * (i + 2) / 27));
                    if (px > 0) for (int side = -1; side < 2; side += 2) {
                        pose.pushPose();
                        pose.translate(side * 0.35F, 1.1F + side * (0.45F - i * 0.03F), 1.4F + i * 0.25F);
                        bar(v, pose, 1, px, 4, k, 4);
                        bar(v, pose, 0.9F, px + 2, 3.9F, k, 2);
                        pose.popPose();
                    }
                }
            }
            default -> {}
        }
    }

    /** A thrown Cometlance with a tail. */
    private static final class Flying extends EntityRenderer<Comet> {
        Flying(EntityRendererProvider.Context c) {
            super(c);
        }

        @Override
        public void render(Comet c, float yaw, float part, PoseStack pose, MultiBufferSource to, int light) {
            ItemStack s = c.lance();
            Kyber k = Kyber.in(s);
            if (k == null || c.tickCount < 2) return; // it starts at the eye
            float now = c.tickCount + part;
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(part, c.yRotO, c.getYRot())));
            pose.mulPose(Axis.XP.rotationDegrees(90 - Mth.lerp(part, c.xRotO, c.getXRot())));
            pose.mulPose(Axis.YP.rotationDegrees(now * 30));
            for (int i = 0; i < Math.min(7, c.tickCount * 2 - 4); i++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(i * 40));
                pose.translate((2 + i % 2) * PX, (-14 - i * 5) * PX, 0);
                bar(to.getBuffer(LIGHT), pose, i < 4 ? 2 : 1, 6 - i / 2, i < 4 ? 2 : 1, k, 4 - i / 2);
                pose.popPose();
            }
            pose.translate(-0.5F, -0.5F, -0.5F);
            weapon(s, Kind.COMETLANCE, k, 1, now, -1, pose, to, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(Comet c) {
            return InventoryMenu.BLOCK_ATLAS;
        }
    }
}
