package dev.omega.sithcompanion.client;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.curio.Abilities;
import dev.omega.sithcompanion.curio.Kind;
import dev.omega.sithcompanion.mixin.ClickDelay;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The abilities that only the player's own game can do. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class CurioClient {
    private static float ahead;

    /** The game cuts the walk to a fifth right after this. */
    @SubscribeEvent
    public static void walk(MovementInputUpdateEvent e) {
        if (!e.getEntity().isUsingItem() || e.getEntity().isPassenger()) return;
        float more = Math.min(100, Abilities.look(e.getEntity(), Kind.GYRO)) / 20;
        if (more <= 1) return;
        e.getInput().leftImpulse *= more;
        e.getInput().forwardImpulse *= more;
    }

    @SubscribeEvent
    public static void place(TickEvent.ClientTickEvent e) {
        Minecraft m = Minecraft.getInstance();
        ClickDelay c = (ClickDelay) m;
        if (e.phase != TickEvent.Phase.START || m.player == null || m.isPaused() || c.sithcompanion$delay() <= 0) return;
        if (!(m.player.getMainHandItem().getItem() instanceof BlockItem) && !(m.player.getOffhandItem().getItem() instanceof BlockItem)) return;
        ahead = Math.min(4, ahead + Math.max(0, Abilities.look(m.player, Kind.OVERCLOCK) - 1));
        for (; ahead >= 1 && c.sithcompanion$delay() > 0; ahead--) c.sithcompanion$delay(c.sithcompanion$delay() - 1);
    }

    @SubscribeEvent
    public static void click(PlayerInteractEvent.RightClickEmpty e) {
        if (e.getHand() == InteractionHand.MAIN_HAND && e.getEntity().isShiftKeyDown() && Abilities.look(e.getEntity(), Kind.SORTER) > 0) Abilities.askSort();
    }

    private CurioClient() {}
}
