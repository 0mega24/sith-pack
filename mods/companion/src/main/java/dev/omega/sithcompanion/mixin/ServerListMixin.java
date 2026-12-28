package dev.omega.sithcompanion.mixin;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What a server shows in the server list: config/sithcompanion-list.json has a title and a list of lines, one of them at random
 * under it, and config/sithcompanion-list.png is the icon. A server-icon.png of the server itself wins. No files: as in vanilla.
 */
@Mixin(MinecraftServer.class)
public abstract class ServerListMixin {
    @Unique private JsonObject sithcompanion$list;
    @Unique private boolean sithcompanion$read;

    @Shadow
    public abstract boolean isDedicatedServer();

    @Redirect(method = "buildServerStatus", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;nullToEmpty(Ljava/lang/String;)Lnet/minecraft/network/chat/Component;"))
    private Component sithcompanion$message(String own) {
        if (!sithcompanion$read) sithcompanion$load();
        if (sithcompanion$list == null) return Component.nullToEmpty(own);
        JsonArray lines = sithcompanion$list.getAsJsonArray("lines");
        return Component.Serializer.fromJson(sithcompanion$list.get("title")).append("\n")
            .append(Component.Serializer.fromJson(lines.get(ThreadLocalRandom.current().nextInt(lines.size()))));
    }

    @Inject(method = "loadStatusIcon", at = @At("RETURN"), cancellable = true)
    private void sithcompanion$icon(CallbackInfoReturnable<Optional<ServerStatus.Favicon>> c) {
        Path file = FMLPaths.CONFIGDIR.get().resolve("sithcompanion-list.png");
        if (c.getReturnValue().isPresent() || !isDedicatedServer() || !Files.isRegularFile(file)) return;
        try {
            c.setReturnValue(Optional.of(new ServerStatus.Favicon(Files.readAllBytes(file))));
        } catch (IOException e) {
            LogManager.getLogger("Sith Companion").warn("Cannot read {}", file, e);
        }
    }

    @Unique
    private void sithcompanion$load() {
        sithcompanion$read = true;
        Path file = FMLPaths.CONFIGDIR.get().resolve("sithcompanion-list.json");
        if (!isDedicatedServer() || !Files.isRegularFile(file)) return;
        try (Reader in = Files.newBufferedReader(file)) {
            JsonObject o = GsonHelper.parse(in);
            Component.Serializer.fromJson(o.get("title"));
            for (var line : GsonHelper.getAsJsonArray(o, "lines")) Component.Serializer.fromJson(line);
            if (!o.getAsJsonArray("lines").isEmpty()) sithcompanion$list = o;
        } catch (IOException | RuntimeException e) {
            // A typo in this file must not keep the server from starting
            LogManager.getLogger("Sith Companion").warn("Cannot read {}", file, e);
        }
    }
}
