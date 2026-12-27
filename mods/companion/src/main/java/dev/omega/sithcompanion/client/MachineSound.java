package dev.omega.sithcompanion.client;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.machine.BigMachine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Two loops for each big machine: one while it waits, one while it works. They fade into each other. */
final class MachineSound {
    private static final int FAR = 40;
    private static final Map<BigMachine, Loop[]> PLAYING = new WeakHashMap<>();

    private MachineSound() {}

    static void tick(BigMachine m) {
        List<RegistryObject<SoundEvent>> sounds = Companion.MACHINE_SOUNDS.get(m.design.id); // a tree is quiet
        Minecraft mc = Minecraft.getInstance();
        if (sounds == null || !Config.MACHINE_SOUNDS.get() || mc.player == null || m.getLevel() != mc.level || mc.level.getGameTime() % 10 != 0 || mc.player.distanceToSqr(middle(m)) > FAR * FAR) return;
        Loop[] l = PLAYING.computeIfAbsent(m, k -> new Loop[2]);
        for (int i = 0; i < 2; i++)
            if (l[i] == null || l[i].isStopped() || !mc.getSoundManager().isActive(l[i])) mc.getSoundManager().play(l[i] = new Loop(m, sounds.get(i).get(), i == 1));
    }

    private static Vec3 middle(BigMachine m) {
        Vector3f v = new Vector3f(m.design.mid).rotate(MachineShow.turn(m));
        return Vec3.atCenterOf(m.getPos()).add(v.x, v.y, v.z);
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final BigMachine machine;
        private final boolean work;
        private float power;

        private Loop(BigMachine m, SoundEvent sound, boolean work) {
            super(sound, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            machine = m;
            this.work = work;
            looping = true;
            delay = 0;
            attenuation = Attenuation.NONE; // the volume is set here: these machines are far larger than one block
            Vec3 at = middle(m);
            x = at.x;
            y = at.y;
            z = at.z;
            volume = .001F;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            float far = mc.player == null ? 999 : (float) Math.sqrt(mc.player.distanceToSqr(x, y, z));
            if (machine.isInValid() || machine.look() == 0 || machine.getLevel() != mc.level || far > FAR + 8 || !Config.MACHINE_SOUNDS.get()) {
                stop();
                return;
            }
            power = Mth.clamp(power + (machine.getRecipeLogic().isWorking() ? .025F : -.02F), 0, 1);
            volume = Mth.square(Mth.clamp(1.1F - far / FAR, 0, 1)) * (work ? .7F * power : .45F * (1 - .7F * power));
            pitch = work ? .85F + .15F * power : 1;
        }
    }
}
