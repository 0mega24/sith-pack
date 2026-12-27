package dev.omega.devkit;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Consumer;

/** Draws into its own frame with an empty background, so the picture has real transparency. */
final class Picture {
    private static final int FRAMES = 48;
    private static final int SIZE = 44;

    private Picture() {}

    /** Writes screenshots/devkit/NAME.png. The width and height are in GUI pixels. */
    static void save(String name, int w, int h, int scale, Consumer<GuiGraphics> draw) {
        var mc = Minecraft.getInstance();
        var target = new TextureTarget(w * scale, h * scale, true, Minecraft.ON_OSX);
        target.setClearColor(0, 0, 0, 0);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        var view = RenderSystem.getModelViewStack();
        var projection = RenderSystem.getProjectionMatrix();
        var sorting = RenderSystem.getVertexSorting();
        view.pushPose();
        view.setIdentity();
        view.translate(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, w, h, 0, 1000, 21000), VertexSorting.ORTHOGRAPHIC_Z);
        try {
            var g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            draw.accept(g);
            g.flush();
            write(name, target);
        } finally {
            view.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection, sorting);
            target.destroyBuffers();
            mc.getMainRenderTarget().bindWrite(true);
        }
    }

    private static void write(String name, TextureTarget target) {
        try (var image = new NativeImage(target.width, target.height, false)) {
            RenderSystem.bindTexture(target.getColorTextureId());
            image.downloadTexture(0, false);
            image.flipY();
            write(name, image);
        }
    }

    static void write(String name, NativeImage image) {
        var file = Minecraft.getInstance().gameDirectory.toPath().resolve("screenshots/devkit/" + name + ".png");
        try {
            Files.createDirectories(file.getParent());
            image.writeToFile(file);
        } catch (IOException e) {
            Devkit.say("cannot write " + file + ": " + e.getMessage());
        }
    }

    /** One full turn of an item in a row of frames. The last frame leads into the first, so it loops. */
    static void spin(String name, ItemStack stack) {
        var mc = Minecraft.getInstance();
        save(name, SIZE * FRAMES, SIZE, 4, g -> {
            Lighting.setupFor3DItems();
            for (int i = 0; i < FRAMES; i++) {
                var pose = g.pose();
                pose.pushPose();
                pose.translate(SIZE * (i + .5), SIZE * .6, 200);
                flip(pose, 54);
                pose.mulPose(Axis.XP.rotationDegrees(18));
                pose.mulPose(Axis.YP.rotationDegrees(360f * i / FRAMES));
                mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY, pose, g.bufferSource(), mc.level, 0);
                pose.popPose();
            }
        });
    }

    /** GUI space has Y down. The matrix alone is flipped, so the light still comes from above. */
    private static void flip(PoseStack pose, float scale) {
        pose.mulPoseMatrix(new Matrix4f().scaling(1, -1, 1));
        pose.scale(scale, scale, scale);
    }

    /** The blocks between two corners, as in a guide book. Shader packs must be off. */
    static void scene(String name, BlockPos a, BlockPos b, float yaw, float pitch) {
        double x = (a.getX() + b.getX() + 1) / 2.0, y = (a.getY() + b.getY() + 1) / 2.0, z = (a.getZ() + b.getZ() + 1) / 2.0;
        double reach = Math.sqrt(a.distSqr(b)) + 2;
        float scale = (float) (400 / reach);
        save(name, 400, 400, 4, g -> {
            var pose = g.pose();
            pose.translate(200, 200, 5000);
            flip(pose, scale);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.translate(-x, -y, -z);
            Lighting.setupLevel(new Matrix4f());
            for (var pos : BlockPos.betweenClosed(a, b)) block(pos.immutable(), pose, g.bufferSource());
        });
    }

    private static void block(BlockPos pos, PoseStack pose, MultiBufferSource.BufferSource buffers) {
        var mc = Minecraft.getInstance();
        var state = mc.level.getBlockState(pos);
        BlockEntity entity = mc.level.getBlockEntity(pos);
        pose.pushPose();
        pose.translate(pos.getX(), pos.getY(), pos.getZ());
        if (state.getRenderShape() == RenderShape.MODEL) {
            var model = mc.getBlockRenderer().getBlockModel(state);
            var data = entity == null ? ModelData.EMPTY : entity.getModelData();
            data = model.getModelData(mc.level, pos, state, data);
            var random = RandomSource.create(state.getSeed(pos));
            for (var type : model.getRenderTypes(state, random, data))
                mc.getBlockRenderer().renderBatched(state, pos, mc.level, pose, buffers.getBuffer(RenderTypeHelper.getMovingBlockRenderType(type)),
                    true, RandomSource.create(state.getSeed(pos)), data, type);
        }
        if (entity != null) renderEntity(entity, pose, buffers);
        pose.popPose();
    }

    private static <T extends BlockEntity> void renderEntity(T entity, PoseStack pose, MultiBufferSource buffers) {
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity);
        if (renderer != null) renderer.render(entity, 0, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }
}
