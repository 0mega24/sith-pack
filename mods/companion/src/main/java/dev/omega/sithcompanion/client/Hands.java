package dev.omega.sithcompanion.client;

import com.mojang.math.Axis;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.HighFive;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The arms of players in a high five. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class Hands {
    private static final int CLAP = 12;

    private record Pose(long from, boolean clap) {}

    private static final Map<Integer, Pose> POSES = new HashMap<>();

    public static void show(HighFive m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) POSES.put(m.player(), new Pose(mc.level.getGameTime(), m.clap()));
    }

    /** How far the hand is up, 0 to 1, and how far it leans into the clap, 0 to 1. Null when it is down. */
    private static float[] at(LivingEntity e, float part) {
        Pose p = POSES.get(e.getId());
        if (p == null) return null;
        float t = e.level().getGameTime() - p.from + part;
        if (t < 0 || t > (p.clap ? CLAP : HighFive.WAIT)) {
            POSES.remove(e.getId());
            return null;
        }
        if (!p.clap) return new float[] {Mth.clamp(Math.min(t / 5, (HighFive.WAIT - t) / 5), 0, 1), 0};
        return new float[] {t < 6 ? 1 : 1 - (t - 6) / 6, t < 3 ? t / 3 : Math.max(0, 1 - (t - 3) / 4)};
    }

    /** Called when the model has its normal pose. */
    public static void pose(LivingEntity e, ModelPart arm, ModelPart head) {
        float[] h = at(e, Minecraft.getInstance().getFrameTime());
        if (h == null) return;
        arm.xRot = Mth.lerp(h[0], arm.xRot, -2.75F + h[1] * 1.1F + head.xRot * 0.4F);
        arm.yRot = Mth.lerp(h[0], arm.yRot, head.yRot * 0.4F);
        arm.zRot = Mth.lerp(h[0], arm.zRot, -0.22F * (1 - h[1]));
    }

    /** Your own hand, in front of you. */
    @SubscribeEvent
    public static void hand(RenderHandEvent e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !e.getItemStack().isEmpty() || Minecraft.getInstance().player == null) return;
        float[] h = at(Minecraft.getInstance().player, e.getPartialTick());
        if (h == null) return;
        e.getPoseStack().translate(-0.25F * h[0], 0.35F * h[0], -0.35F * h[1]);
        e.getPoseStack().mulPose(Axis.XP.rotationDegrees(18 * h[0] - 30 * h[1]));
    }

    private Hands() {}
}
