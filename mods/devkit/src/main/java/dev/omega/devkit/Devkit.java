package dev.omega.devkit;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.runtime.EmiDrawContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

/** The commands. A batch is a queue with one picture per tick, so the game stays usable. */
@Mod(Devkit.ID)
@Mod.EventBusSubscriber(modid = Devkit.ID, value = Dist.CLIENT)
public class Devkit {
    public static final String ID = "devkit";
    private static final Queue<Runnable> JOBS = new ArrayDeque<>();
    private static final Map<KeyMapping, Integer> HELD = new HashMap<>();
    private static Orbit orbit;
    private static float lens;

    /** A camera path: a circle around a block, from the place where the player stands. */
    private record Orbit(Vec3 center, double radius, double height, double start, int ticks, int[] age) {}

    @SubscribeEvent
    static void commands(RegisterClientCommandsEvent e) {
        var id = Commands.argument("id", ResourceLocationArgument.id());
        var name = Commands.argument("name", StringArgumentType.word());
        e.getDispatcher().register(Commands.literal(ID)
            .then(Commands.literal("item").then(id.executes(c -> items(c, List.of(ResourceLocationArgument.getId(c, "id"))))))
            .then(Commands.literal("items").then(Commands.argument("namespace", StringArgumentType.word()).executes(c -> {
                String ns = StringArgumentType.getString(c, "namespace");
                return items(c, BuiltInRegistries.ITEM.keySet().stream().filter(k -> k.getNamespace().equals(ns)).toList());
            })))
            .then(Commands.literal("recipe").then(Commands.argument("id", ResourceLocationArgument.id()).executes(Devkit::recipe)))
            .then(Commands.literal("recipesfor").then(Commands.argument("id", ResourceLocationArgument.id()).executes(Devkit::recipesFor)))
            .then(Commands.literal("scene").then(name.then(Commands.argument("from", BlockPosArgument.blockPos())
                .then(Commands.argument("to", BlockPosArgument.blockPos())
                    .then(Commands.argument("yaw", FloatArgumentType.floatArg()).then(Commands.argument("pitch", FloatArgumentType.floatArg())
                        .executes(Devkit::scene)))))))
            .then(Commands.literal("book").executes(c -> Book.shoot(JOBS)))
            .then(Commands.literal("frames").then(Commands.argument("name", StringArgumentType.word())
                .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 600))
                    .executes(c -> frames(c, Frames.Move.STILL, 0))
                    .then(Commands.literal("spin").executes(c -> frames(c, Frames.Move.SPIN, 0)))
                    .then(Commands.literal("fly").then(Commands.argument("speed", FloatArgumentType.floatArg(0, 200))
                        .executes(c -> frames(c, Frames.Move.FLY, FloatArgumentType.getFloat(c, "speed"))))))))
            .then(Commands.literal("missing").executes(c -> Missing.list()))
            .then(Commands.literal("sheet").executes(c -> Sheet.show()))
            .then(Commands.literal("day").then(Commands.argument("date", StringArgumentType.greedyString()).executes(Devkit::day)))
            .then(Commands.literal("cut").then(Commands.argument("name", StringArgumentType.word())
                .then(Commands.argument("blocks", FloatArgumentType.floatArg(1)).executes(c -> {
                    Cutout.next("cut/" + StringArgumentType.getString(c, "name"), FloatArgumentType.getFloat(c, "blocks"));
                    return 1;
                }))))
            .then(Commands.literal("lens").then(Commands.argument("degrees", FloatArgumentType.floatArg(0, 120)).executes(c -> {
                lens = FloatArgumentType.getFloat(c, "degrees");
                return 1;
            })))
            .then(Commands.literal("key").then(Commands.argument("name", StringArgumentType.word()).then(Commands.argument("ticks", IntegerArgumentType.integer(1, 600)).executes(Devkit::key))))
            .then(Commands.literal("click").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("y", IntegerArgumentType.integer()).executes(Devkit::click))))
            .then(Commands.literal("orbit").then(Commands.argument("seconds", IntegerArgumentType.integer(1, 600)).executes(Devkit::orbit))));
    }

    @SubscribeEvent
    static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END) HELD.entrySet().removeIf(h -> {
            h.getKey().setDown(h.getValue() > 1);
            return h.setValue(h.getValue() - 1) <= 1;
        });
        if (e.phase == TickEvent.Phase.END && !JOBS.isEmpty()) {
            JOBS.poll().run();
            if (JOBS.isEmpty()) say("pictures done");
        }
    }

    /** Holds a key of the game for a player without a keyboard, such as key.sneak. */
    private static int key(CommandContext<CommandSourceStack> c) {
        String name = StringArgumentType.getString(c, "name");
        for (KeyMapping k : Minecraft.getInstance().options.keyMappings) {
            if (!k.getName().equals(name)) continue;
            k.setDown(true);
            HELD.put(k, IntegerArgumentType.getInteger(c, "ticks"));
            ObfuscationReflectionHelper.setPrivateValue(KeyMapping.class, k, 1, "f_90818_"); // KeyMapping.click would miss one with Alt
            // a window without a mouse does not count as grabbed, and then nothing gets mined
            if (Minecraft.getInstance().screen == null) ObfuscationReflectionHelper.setPrivateValue(MouseHandler.class, Minecraft.getInstance().mouseHandler, true, "f_91520_");
            return 1;
        }
        return fail(c, "no key " + name);
    }

    /** A left click on the open screen, in its own coordinates from the middle. */
    private static int click(CommandContext<CommandSourceStack> c) {
        var s = Minecraft.getInstance().screen;
        if (s == null) return fail(c, "no screen");
        double x = s.width / 2 + IntegerArgumentType.getInteger(c, "x"), y = s.height / 2 + IntegerArgumentType.getInteger(c, "y");
        var mc = Minecraft.getInstance(); // the pointer goes there too, so tooltips follow
        double size = mc.getWindow().getGuiScale();
        ObfuscationReflectionHelper.setPrivateValue(MouseHandler.class, mc.mouseHandler, x * size, "f_91507_");
        ObfuscationReflectionHelper.setPrivateValue(MouseHandler.class, mc.mouseHandler, y * size, "f_91508_");
        s.mouseClicked(x, y, 0);
        s.mouseReleased(x, y, 0);
        return 1;
    }

    /** A long lens from far away takes the perspective out of a picture. 0: the setting of the game. */
    @SubscribeEvent
    static void lens(ViewportEvent.ComputeFov e) {
        if (lens > 0) e.setFOV(lens);
    }

    @SubscribeEvent
    static void frame(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START || orbit == null) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null) { orbit = null; return; }
        double t = (mc.level.getGameTime() - orbit.age[0] + (mc.isPaused() ? 0 : e.renderTickTime)) / orbit.ticks;
        if (t >= 1) { orbit = null; mc.options.hideGui = false; return; }
        double a = orbit.start + t * 2 * Math.PI;
        var eye = orbit.center.add(orbit.radius * Math.cos(a), orbit.height, orbit.radius * Math.sin(a));
        var p = mc.player;
        p.moveTo(eye.x, eye.y - p.getEyeHeight(), eye.z, (float) Math.toDegrees(a) + 90,
            (float) Math.toDegrees(Math.atan2(orbit.height, orbit.radius)));
        p.setDeltaMovement(Vec3.ZERO);
    }

    private static int frames(CommandContext<CommandSourceStack> c, Frames.Move move, double speed) {
        Frames.start(StringArgumentType.getString(c, "name"), IntegerArgumentType.getInteger(c, "seconds"), move, speed);
        return 1;
    }

    private static int items(CommandContext<CommandSourceStack> c, List<ResourceLocation> ids) {
        for (var id : ids) {
            var item = BuiltInRegistries.ITEM.getOptional(id);
            if (item.isEmpty()) return fail(c, "no item " + id);
            JOBS.add(() -> Picture.spin("items/" + file(id), item.get().getDefaultInstance()));
        }
        return ids.size();
    }

    private static int recipe(CommandContext<CommandSourceStack> c) {
        var id = ResourceLocationArgument.getId(c, "id");
        var recipe = EmiApi.getRecipeManager().getRecipe(id);
        // Some mods show their recipes under another id, so the recipe itself is the second key.
        if (recipe == null) recipe = EmiApi.getRecipeManager().getRecipes().stream()
            .filter(r -> r.getBackingRecipe() != null && r.getBackingRecipe().getId().equals(id)
                || r.getId() != null && r.getId().getPath().endsWith(id.getPath())).findFirst().orElse(null);
        if (recipe == null) return fail(c, "no recipe " + id);
        add(recipe, file(id));
        return 1;
    }

    private static int recipesFor(CommandContext<CommandSourceStack> c) {
        var id = ResourceLocationArgument.getId(c, "id");
        int n = 0;
        for (var r : EmiApi.getRecipeManager().getRecipes())
            if (r.getOutputs().stream().anyMatch(o -> id.equals(o.getId()))) add(r, file(id) + "_" + n++);
        return n > 0 ? n : fail(c, "nothing makes " + id);
    }

    private static void add(EmiRecipe r, String name) {
        // EMI draws a panel with a border of 4 around the recipe.
        JOBS.add(() -> Picture.save("recipes/" + name, r.getDisplayWidth() + 8, r.getDisplayHeight() + 8, 4,
            g -> EmiRenderHelper.renderRecipe(r, EmiDrawContext.wrap(g), 0, 0, false, -1)));
    }

    private static int scene(CommandContext<CommandSourceStack> c) {
        BlockPos a = c.getArgument("from", net.minecraft.commands.arguments.coordinates.Coordinates.class).getBlockPos(c.getSource());
        BlockPos b = c.getArgument("to", net.minecraft.commands.arguments.coordinates.Coordinates.class).getBlockPos(c.getSource());
        float yaw = FloatArgumentType.getFloat(c, "yaw"), pitch = FloatArgumentType.getFloat(c, "pitch");
        String name = StringArgumentType.getString(c, "name");
        JOBS.add(() -> Picture.scene("scenes/" + name, a, b, yaw, pitch));
        return 1;
    }

    /** Sith Companion dresses its chests as on this date, until tomorrow. */
    private static int day(CommandContext<CommandSourceStack> c) {
        try {
            var season = Class.forName("dev.omega.sithcompanion.Season");
            Object look = season.getMethod("of", LocalDate.class).invoke(null, LocalDate.parse(StringArgumentType.getString(c, "date")));
            for (var entry : java.util.Map.of("read", LocalDate.now(), "look", Optional.ofNullable(look)).entrySet()) {
                var field = season.getDeclaredField(entry.getKey());
                field.setAccessible(true);
                field.set(null, entry.getValue() instanceof Optional<?> o ? o.orElse(null) : entry.getValue());
            }
            return 1;
        } catch (ReflectiveOperationException | DateTimeException e) {
            return fail(c, e.toString());
        }
    }

    private static int orbit(CommandContext<CommandSourceStack> c) {
        var mc = Minecraft.getInstance();
        HitResult hit = mc.player.pick(64, 0, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() == HitResult.Type.MISS) return fail(c, "look at a block first");
        var center = Vec3.atCenterOf(block.getBlockPos());
        var d = mc.player.getEyePosition().subtract(center);
        orbit = new Orbit(center, Math.hypot(d.x, d.z), d.y, Math.atan2(d.z, d.x),
            IntegerArgumentType.getInteger(c, "seconds") * 20, new int[] {(int) mc.level.getGameTime()});
        mc.options.hideGui = true;
        return 1;
    }

    static String file(ResourceLocation id) {
        return (id.getNamespace() + "_" + id.getPath()).replace('/', '_');
    }

    static void say(String text) {
        Minecraft.getInstance().gui.getChat().addMessage(Component.literal(text));
    }

    private static int fail(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendFailure(Component.literal(text));
        return 0;
    }
}
