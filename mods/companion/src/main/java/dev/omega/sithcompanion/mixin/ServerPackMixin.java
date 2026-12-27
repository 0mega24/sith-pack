package dev.omega.sithcompanion.mixin;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.DownloadedPackSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The pack of the server stays loaded: the game starts with the last one, and joining or leaving loads everything again only
 * when the pack is another one. The game does it on every join and leave, which takes 15 to 30 seconds with this many mods.
 */
@Mixin(DownloadedPackSource.class)
public abstract class ServerPackMixin {
    @Shadow @Final private static Component SERVER_NAME;
    @Shadow @Final private File serverPackDir;
    @Shadow private Pack serverPack;
    /** The hash of the server pack that is loaded, null for none. A pack inside a world does not count and goes with its world. */
    @Unique private volatile String sithcompanion$loaded;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sithcompanion$start(File dir, CallbackInfo c) {
        File note = sithcompanion$note();
        if (!note.isFile()) return;
        try {
            String[] last = Files.asCharSource(note, StandardCharsets.UTF_8).read().split(" ");
            // The next join writes it again. So a pack that breaks the start does so only once.
            note.delete();
            File file = new File(dir, last[1]);
            if (!file.isFile() || !last[0].equals(sithcompanion$hash(file))) return;
            Pack.ResourcesSupplier open = id -> new FilePackResources(id, file, false);
            Pack.Info info = Pack.readPackInfo("server", open);
            if (info == null) return;
            serverPack = Pack.create("server", SERVER_NAME, true, open, info, PackType.CLIENT_RESOURCES, Pack.Position.TOP, true, PackSource.SERVER);
            sithcompanion$loaded = last[0];
        } catch (IOException | IndexOutOfBoundsException e) {
            // No pack then, the next join brings it.
        }
    }

    @Inject(method = "setServerPack", at = @At("HEAD"), cancellable = true)
    private void sithcompanion$same(File file, PackSource source, CallbackInfoReturnable<CompletableFuture<Void>> c) {
        String hash = source == PackSource.SERVER ? sithcompanion$hash(file) : null;
        if (hash != null && hash.equals(sithcompanion$loaded)) {
            sithcompanion$write(file, hash);
            c.setReturnValue(CompletableFuture.completedFuture(null));
            return;
        }
        sithcompanion$loaded = null;
    }

    @Inject(method = "setServerPack", at = @At("RETURN"))
    private void sithcompanion$after(File file, PackSource source, CallbackInfoReturnable<CompletableFuture<Void>> c) {
        if (source != PackSource.SERVER || sithcompanion$loaded != null) return;
        c.getReturnValue().thenRun(() -> {
            sithcompanion$loaded = sithcompanion$hash(file);
            sithcompanion$write(file, sithcompanion$loaded);
        });
    }

    /** Leaving a server asks whether there is a pack to unload. */
    @Redirect(method = "clearServerPack", at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/DownloadedPackSource;serverPack:Lnet/minecraft/server/packs/repository/Pack;", opcode = Opcodes.GETFIELD))
    private Pack sithcompanion$keep(DownloadedPackSource self) {
        return sithcompanion$loaded == null ? serverPack : null;
    }

    @Unique
    private File sithcompanion$note() {
        return new File(serverPackDir, "loaded.txt");
    }

    @Unique
    private void sithcompanion$write(File file, String hash) {
        try {
            Files.asCharSink(sithcompanion$note(), StandardCharsets.UTF_8).write(hash + " " + file.getName());
        } catch (IOException e) {
            // Only the next start is slower.
        }
    }

    @Unique
    private static String sithcompanion$hash(File file) {
        try {
            return Files.asByteSource(file).hash(Hashing.sha1()).toString();
        } catch (IOException e) {
            return null;
        }
    }
}
