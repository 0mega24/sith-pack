package dev.omega.devkit;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Takes a list of pictures as fast as the game can draw them. It reads devkit-shoot.json from the game folder:
 * {"n": 1, "shots": [{"name", "x", "y", "z", "yaw", "pitch", "lens", "run": ["time set 1500"], "wait": 10}]}
 * A shot with "film": {"x", "y", "z", "frames": 150, "turn": 60, "near": 1} becomes NAME_000.png and so on, 30 a second, while the camera
 * goes around that point. near: how far away it is at the end, 1 is as far as at the start.
 * It writes the number to devkit-shot.txt at the end. No fixed sleep: a shot waits until every chunk in view is built.
 */
@Mod.EventBusSubscriber(modid = Devkit.ID, value = Dist.CLIENT)
final class Shooter {
    private static final Path IN = Path.of("devkit-shoot.json"), OUT = Path.of("devkit-shot.txt");
    private static JsonArray shots = new JsonArray();
    private static int number, at, age, quiet, clock;
    private static float lens;
    private static int frame = -1;
    private static long due;
    private static RenderTarget small;

    private Shooter() {}

    @SubscribeEvent
    static void tick(TickEvent.ClientTickEvent e) {
        var mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.player == null || mc.level == null) return;
        if (at >= shots.size()) {
            if (++clock % 4 == 0) load(mc);
            return;
        }
        JsonObject s = shots.get(at).getAsJsonObject();
        if (frame >= 0) return;
        if (age++ == 0) {
            for (JsonElement c : s.has("run") ? s.getAsJsonArray("run") : new JsonArray()) command(mc, c.getAsString());
            command(mc, "tp @s %s %s %s %s %s".formatted(s.get("x"), s.get("y"), s.get("z"), s.get("yaw"), s.get("pitch")));
            lens = s.has("lens") ? s.get("lens").getAsFloat() : 50;
            mc.options.hideGui = true;
            quiet = 0;
            return;
        }
        quiet = age > 4 && mc.levelRenderer.hasRenderedAllChunks() ? quiet + 1 : 0;
        if (quiet < (s.has("wait") ? s.get("wait").getAsInt() : 10) && age < 200) return;
        if (s.has("film")) {
            frame = 0;
            due = System.nanoTime() + 500_000_000L;
            return;
        }
        if (s.has("name")) save(mc.getMainRenderTarget(), s.get("name").getAsString());
        next();
    }

    private static void save(RenderTarget from, String name) {
        var image = Screenshot.takeScreenshot(from);
        net.minecraft.Util.ioPool().execute(() -> {
            try (image) {
                Picture.write("shots/" + name, image);
            }
        });
    }

    @SubscribeEvent
    static void film(TickEvent.RenderTickEvent e) {
        var mc = Minecraft.getInstance();
        if (frame < 0 || mc.player == null || at >= shots.size()) return;
        JsonObject s = shots.get(at).getAsJsonObject(), f = s.getAsJsonObject("film");
        int all = f.get("frames").getAsInt();
        if (e.phase == TickEvent.Phase.START) {
            double u = (frame + Math.min(0, (System.nanoTime() - due) / 33_333_333.0)) / all, turn = Math.toRadians(f.get("turn").getAsDouble() * Math.max(0, u));
            double x = f.get("x").getAsDouble(), y = f.get("y").getAsDouble(), z = f.get("z").getAsDouble(), near = 1 + (f.get("near").getAsDouble() - 1) * Math.max(0, u);
            double dx = (s.get("x").getAsDouble() - x) * near, dy = (s.get("y").getAsDouble() + mc.player.getEyeHeight() - y) * near, dz = (s.get("z").getAsDouble() - z) * near;
            double ax = dx * Math.cos(turn) - dz * Math.sin(turn), az = dx * Math.sin(turn) + dz * Math.cos(turn);
            mc.player.moveTo(x + ax, y + dy - mc.player.getEyeHeight(), z + az, (float) Math.toDegrees(Math.atan2(ax, -az)), (float) Math.toDegrees(Math.atan2(dy, Math.hypot(ax, az))));
            return;
        }
        if (System.nanoTime() < due) return;
        due += 33_333_333;
        // half the size, made on the graphics card: the whole picture takes too long to read 30 times a second
        RenderTarget from = mc.getMainRenderTarget();
        if (small == null) small = new TextureTarget(from.width / 2, from.height / 2, false, Minecraft.ON_OSX);
        GlStateManager._glBindFramebuffer(36008, from.frameBufferId);
        GlStateManager._glBindFramebuffer(36009, small.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, from.width, from.height, 0, 0, small.width, small.height, 16384, 9729);
        save(small, "%s_%03d".formatted(s.get("name").getAsString(), frame));
        from.bindWrite(true);
        if (++frame < all) return;
        frame = -1;
        small.destroyBuffers();
        small = null;
        next();
    }

    private static void next() {
        at++;
        age = 0;
        if (at < shots.size()) return;
        try {
            Files.writeString(OUT, "" + number);
        } catch (IOException x) {
            Devkit.say("cannot write " + OUT);
        }
    }

    /** On the server itself: a player who sends this many commands is kicked for spam. */
    private static void command(Minecraft mc, String text) {
        var server = mc.getSingleplayerServer();
        if (server == null) {
            mc.player.connection.sendCommand(text);
            return;
        }
        var id = mc.player.getUUID();
        server.execute(() -> {
            var player = server.getPlayerList().getPlayer(id);
            if (player != null) server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4).withSuppressedOutput(), text);
        });
    }

    private static void load(Minecraft mc) {
        try {
            if (!Files.exists(IN)) return;
            JsonObject o = JsonParser.parseString(Files.readString(IN)).getAsJsonObject();
            if (o.get("n").getAsInt() == number) return;
            number = o.get("n").getAsInt();
            shots = o.getAsJsonArray("shots");
            at = age = 0;
            if (shots.isEmpty()) {
                lens = 0;
                mc.options.hideGui = false;
            }
        } catch (IOException | RuntimeException x) { // half written: the next look gets it
            return;
        }
    }

    @SubscribeEvent
    static void lens(ViewportEvent.ComputeFov e) {
        if (lens > 0) e.setFOV(lens);
    }
}
