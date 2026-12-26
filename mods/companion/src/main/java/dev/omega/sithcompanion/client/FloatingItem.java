package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;

/** The pack's own items turn and float in the quest book, like an item on the ground. */
public final class FloatingItem {
    private static final float TURN = 6000; // ms for one turn

    public static boolean isOurs(ItemStack stack) {
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && (id.getNamespace().equals("kubejs") || id.getNamespace().equals("sithcompanion"));
    }

    public static void draw(GuiGraphics g, ItemStack stack, int w, int h, long seed) {
        var mc = Minecraft.getInstance();
        double turn = ((Util.getMillis() + Math.floorMod(seed, 6000L)) % (long) TURN) / TURN;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(w / 2.0, h * (1.0 + 0.04 * Math.sin(turn * 2 * Math.PI)), 100);
        pose.scale(1, 1, pose.last().pose().m00()); // the book stretches only x and y, which bends the light
        pose.mulPoseMatrix(new Matrix4f().scaling(1, -1, 1)); // the matrix alone, so the light still comes from above
        pose.scale(h * 3, h * 3, h * 3); // an item on the ground is drawn at a third of its size, above the middle
        pose.mulPose(Axis.XP.rotationDegrees(18));
        pose.mulPose(Axis.YP.rotationDegrees((float) (turn * 360)));
        Lighting.setupFor3DItems();
        mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
            pose, g.bufferSource(), mc.level, 0);
        g.flush();
        pose.popPose();
    }

    private FloatingItem() {}
}
