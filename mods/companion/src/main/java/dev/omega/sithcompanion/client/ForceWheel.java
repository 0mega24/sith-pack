package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.omega.sithcompanion.Force.Power;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

/** Hold the key, move the mouse to a power, let go. A click or 1 to 6 does the same. */
public class ForceWheel extends Screen {
    private static final int IN = 42, OUT = 112;

    public ForceWheel() {
        super(Component.translatable("key.sithcompanion.force_wheel"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private Power at(double x, double y) {
        double dx = x - width / 2.0, dy = y - height / 2.0;
        int n = Power.values().length;
        return dx * dx + dy * dy < 18 * 18 ? null : Power.values()[(int) Math.floor((Math.atan2(dx, -dy) / (2 * Math.PI) + 1) * n + 0.5) % n];
    }

    private boolean choose(Power p) {
        if (p != null && ForceClient.knows(p)) ForceClient.chosen = p;
        onClose();
        return true;
    }

    private Power mouse() {
        var w = minecraft.getWindow();
        return at(minecraft.mouseHandler.xpos() * w.getGuiScaledWidth() / w.getScreenWidth(), minecraft.mouseHandler.ypos() * w.getGuiScaledHeight() / w.getScreenHeight());
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        return ForceClient.WHEEL.matches(key, scan) ? choose(mouse()) : super.keyReleased(key, scan, mods);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        int i = key - InputConstants.KEY_1;
        return i >= 0 && i < Power.values().length ? choose(Power.values()[i]) : super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return choose(at(x, y));
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        return ForceClient.WHEEL.matchesMouse(button) && choose(at(x, y));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float part) {
        Power over = at(mx, my), shown = over == null ? ForceClient.chosen : over;
        int n = Power.values().length, cx = width / 2, cy = height / 2;
        for (Power p : Power.values()) {
            boolean known = ForceClient.knows(p);
            double mid = 2 * Math.PI * p.ordinal() / n, half = Math.PI / n - 0.025;
            int color = p == over && known ? 0xF02F78C8 : p == ForceClient.chosen ? 0xE0234E80 : known ? 0xD81C2436 : 0xC0121218;
            slice(g, cx, cy, mid - half, mid + half, IN, p == over ? OUT + 4 : OUT, color);
            if (p == ForceClient.chosen) slice(g, cx, cy, mid - half, mid + half, IN - 4, IN - 1, 0xFF6FC8FF);
            int x = cx + (int) Math.round(Math.sin(mid) * 79), y = cy - (int) Math.round(Math.cos(mid) * 79);
            ForceClient.icon(g, p, x - 16, y - 23, 32, known);
            g.drawCenteredString(font, p.title(), x, y + 11, known ? 0xFFFFFF : 0x707078);
            int wait = ForceClient.wait(p);
            if (known && wait > 0) g.drawCenteredString(font, String.format("%.0f s", Math.ceil(wait / 20.0)), x, y + 21, 0xFF9A7A);
        }
        slice(g, cx, cy, 0, 2 * Math.PI, 0, IN - 6, 0xD8101420);
        g.drawCenteredString(font, Component.translatable("sithcompanion.force.meter", (int) ForceClient.meterNow(), (int) ForceClient.state.max()), cx, cy - 9, 0x6FC8FF);
        g.drawCenteredString(font, Component.translatable("sithcompanion.force.rank", ForceClient.state.level()), cx, cy + 2, 0xFFD75E);
        Component line = shown == null || !ForceClient.knows(shown) ? Component.translatable("sithcompanion.force.find") : Component.translatable("sithcompanion.force." + shown.id() + ".about");
        int w = font.width(line) / 2 + 5;
        g.fill(cx - w, cy + OUT + 9, cx + w, cy + OUT + 23, 0xC0101014);
        g.drawCenteredString(font, line, cx, cy + OUT + 12, 0xFFFFFF);
    }

    /** A piece of a ring. The angles start at the top and go with the clock. */
    private static void slice(GuiGraphics g, int cx, int cy, double from, double to, float in, float out, int argb) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= 24; i++) {
            double t = from + (to - from) * i / 24;
            for (float r : new float[] {in, out}) b.vertex(m, cx + (float) Math.sin(t) * r, cy - (float) Math.cos(t) * r, 0).color(argb).endVertex();
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
