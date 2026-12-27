package dev.omega.devkit;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Queue;

/** A screenshot of every page of the quest book, as a player sees it. */
final class Book {
    private static final int WAIT = 12; // ticks: the page loads its picture and moves to the middle

    private Book() {}

    static int shoot(Queue<Runnable> jobs) {
        var chapters = ClientQuestFile.INSTANCE.getAllChapters();
        int n = 0;
        for (var chapter : chapters) {
            String name = "%03d_%s".formatted(++n, chapter.getFilename());
            jobs.add(() -> ClientQuestFile.openBookToQuestObject(chapter.id));
            for (int i = 0; i < WAIT; i++) jobs.add(() -> {});
            jobs.add(() -> save(name));
        }
        return n;
    }

    private static void save(String name) {
        var mc = Minecraft.getInstance();
        var file = mc.gameDirectory.toPath().resolve("screenshots/devkit/book/" + name + ".png");
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            Files.createDirectories(file.getParent());
            image.writeToFile(file);
        } catch (IOException e) {
            Devkit.say("cannot write " + file + ": " + e.getMessage());
        }
    }
}
