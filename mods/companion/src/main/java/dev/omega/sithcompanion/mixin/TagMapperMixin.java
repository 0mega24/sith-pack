package dev.omega.sithcompanion.mixin;

import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cucumber reads and rewrites cucumber-tags.json from many recipe threads at once; a half-written file lost recipes. */
@Pseudo
@Mixin(targets = "com.blakebr0.cucumber.crafting.TagMapper", remap = false)
public class TagMapperMixin {
    @Unique private static final ReentrantLock sith$lock = new ReentrantLock();

    @Inject(method = "getItemForTag", at = @At("HEAD"), remap = false)
    private static void sith$lock(String tag, CallbackInfoReturnable<Item> cir) {
        sith$lock.lock();
    }

    @Inject(method = "getItemForTag", at = @At("RETURN"), remap = false)
    private static void sith$unlock(String tag, CallbackInfoReturnable<Item> cir) {
        sith$lock.unlock();
    }
}
