package dev.omega.devkit;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

/**
 * A picture of the world, shaders included, with only what stands near the camera. The depth of each pixel says what is far
 * away, so a build needs no colored backdrop, and nothing of a backdrop shows in glass, water or shiny blocks.
 */
@Mod.EventBusSubscriber(modid = Devkit.ID, value = Dist.CLIENT)
final class Cutout {
    private static String name;
    private static float reach;

    private Cutout() {}

    /** Takes the next frame. Everything farther away than this many blocks is left out. */
    static void next(String to, float blocks) {
        name = to;
        reach = blocks;
    }

    @SubscribeEvent
    static void drawn(RenderLevelStageEvent e) {
        if (name == null || e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var frame = Minecraft.getInstance().getMainRenderTarget();
        int w = frame.width, h = frame.height;
        var depth = MemoryUtil.memAllocFloat(w * h);
        try (var image = new NativeImage(w, h, false)) {
            frame.bindWrite(false);
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            GL11.glReadPixels(0, 0, w, h, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, depth);
            RenderSystem.bindTexture(frame.getColorTextureId());
            image.downloadTexture(0, true);
            var p = e.getProjectionMatrix();
            var near = new boolean[w * h];
            for (int i = 0; i < near.length; i++) near[i] = depth.get(i) < 1 && p.m32() / (2 * depth.get(i) - 1 + p.m22()) < reach;
            cut(image, near, w, h);
            image.flipY();
            Picture.write(name, image);
        } finally {
            MemoryUtil.memFree(depth);
            name = null;
        }
    }

    /** Pixels at the outline have a bit of the sky in them. They take the color of the build next to them. */
    private static void cut(NativeImage image, boolean[] near, int w, int h) {
        var in = image.makePixelArray(); // ARGB, while the image itself is ABGR
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!near[y * w + x]) {
                    image.setPixelRGBA(x, y, 0);
                    continue;
                }
                if (whole(near, x, y, w, h)) continue;
                int r = 0, g = 0, b = 0, n = 0;
                for (int v = Math.max(0, y - 1); v <= Math.min(h - 1, y + 1); v++)
                    for (int u = Math.max(0, x - 1); u <= Math.min(w - 1, x + 1); u++)
                        if (near[v * w + u] && whole(near, u, v, w, h)) {
                            int c = in[v * w + u];
                            r += c >> 16 & 255;
                            g += c >> 8 & 255;
                            b += c & 255;
                            n++;
                        }
                if (n > 0) image.setPixelRGBA(x, y, 255 << 24 | b / n << 16 | g / n << 8 | r / n);
            }
        }
    }

    private static boolean whole(boolean[] near, int x, int y, int w, int h) {
        return (x == 0 || near[y * w + x - 1]) && (x == w - 1 || near[y * w + x + 1])
            && (y == 0 || near[(y - 1) * w + x]) && (y == h - 1 || near[(y + 1) * w + x]);
    }
}
