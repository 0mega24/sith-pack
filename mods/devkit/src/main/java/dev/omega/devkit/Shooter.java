package dev.omega.devkit;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
 * and writes the number to devkit-shot.txt at the end. No fixed sleep: a shot waits until every chunk in view is built.
 */
@Mod.EventBusSubscriber(modid = Devkit.ID, value = Dist.CLIENT)
final class Shooter {
    private static final Path IN = Path.of("devkit-shoot.json"), OUT = Path.of("devkit-shot.txt");
    private static JsonArray shots = new JsonArray();
    private static int number, at, age, quiet, clock;
    private static float lens;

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
        if (s.has("name")) {
            var image = Screenshot.takeScreenshot(mc.getMainRenderTarget());
            String name = s.get("name").getAsString();
            net.minecraft.Util.ioPool().execute(() -> {
                try (image) {
                    Picture.write("shots/" + name, image);
                }
            });
        }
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
