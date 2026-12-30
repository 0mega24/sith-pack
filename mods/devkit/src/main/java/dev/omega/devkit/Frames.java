package dev.omega.devkit;

import com.sun.management.ThreadMXBean;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.util.concurrent.locks.LockSupport;

/**
 * Records every frame for a while: bench/NAME.csv has one line a frame with its length, the processor time and the new
 * memory of the render thread, and the length of the client ticks in it. The first line is the time since the start of
 * Java in seconds, so a long frame can be found in the log of the garbage collector. bench/NAME.stacks.txt says what the
 * render thread did in each frame of over 12 ms, looked at every 2 ms from then on.
 */
@Mod.EventBusSubscriber(modid = Devkit.ID, value = Dist.CLIENT)
final class Frames {
    enum Move { STILL, SPIN, FLY }

    private static final ThreadMXBean THREAD = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static final int WIDTH = 4;
    private static long[] log;
    private static int used;
    private static final int LONG_MS = 12;
    private static long begin, end, cpu, memory, tick, tickStart;
    private static volatile long last;
    private static double uptime, speed;
    private static float yaw;
    private static Move move;
    private static String name;

    private Frames() {}

    static void start(String file, int seconds, Move how, double blocksPerSecond) {
        name = file;
        move = how;
        speed = blocksPerSecond / 20;
        yaw = Minecraft.getInstance().player.getYRot();
        log = new long[WIDTH * 2000 * seconds];
        used = 0;
        last = 0;
        begin = System.nanoTime();
        end = begin + seconds * 1_000_000_000L;
        uptime = ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0;
        Thread game = Thread.currentThread();
        Thread watcher = new Thread(() -> watch(game, file, begin, end), "devkit frames");
        watcher.setDaemon(true);
        watcher.start();
    }

    private static void watch(Thread render, String file, long from, long to) {
        var text = new StringBuilder();
        while (System.nanoTime() < to) {
            long frame = last, ms = (System.nanoTime() - frame) / 1_000_000;
            if (frame != 0 && ms >= LONG_MS) {
                StackTraceElement[] stack = render.getStackTrace();
                if (last == frame) {
                    text.append(String.format("== %.2f s, %d ms into it%n", (frame - from) / 1e9, ms));
                    for (int i = 0; i < Math.min(stack.length, 40); i++) text.append("  ").append(stack[i].getClassName()).append('.').append(stack[i].getMethodName()).append(':').append(stack[i].getLineNumber()).append('\n');
                }
            }
            LockSupport.parkNanos(2_000_000);
        }
        write(file + ".stacks.txt", text);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void frame(TickEvent.RenderTickEvent e) {
        if (log == null || e.phase != TickEvent.Phase.START) return;
        long now = System.nanoTime(), c = THREAD.getCurrentThreadCpuTime(), m = THREAD.getCurrentThreadAllocatedBytes();
        if (last != 0 && used + WIDTH <= log.length) {
            log[used++] = now - last;
            log[used++] = c - cpu;
            log[used++] = m - memory;
            log[used++] = tick;
        }
        tick = 0;
        last = now;
        cpu = c;
        memory = m;
        var player = Minecraft.getInstance().player;
        if (now > end || player == null) {
            save();
        } else if (move == Move.SPIN) {
            player.setYRot(yaw + (now - begin) / 1e9f * 45);
            player.yRotO = player.getYRot();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void tick(TickEvent.ClientTickEvent e) {
        if (log == null) return;
        if (e.phase == TickEvent.Phase.START) {
            tickStart = System.nanoTime();
            return;
        }
        tick += System.nanoTime() - tickStart;
        var player = Minecraft.getInstance().player;
        if (move == Move.FLY && player != null) player.setPos(player.getX() + speed, player.getY(), player.getZ());
    }

    private static void save() {
        var text = new StringBuilder().append(uptime).append('\n');
        for (int i = 0; i < used; i += WIDTH)
            text.append(log[i]).append(',').append(log[i + 1]).append(',').append(log[i + 2]).append(',').append(log[i + 3]).append('\n');
        log = null;
        write(name + ".csv", text);
    }

    private static void write(String name, CharSequence text) {
        var file = Minecraft.getInstance().gameDirectory.toPath().resolve("bench/" + name);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
        } catch (IOException e) {
            Devkit.say("cannot write " + file + ": " + e.getMessage());
        }
    }
}
