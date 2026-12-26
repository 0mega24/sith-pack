package dev.omega.sithcompanion.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Points to the nearest other player, or home while you crouch. A click waves at them. */
public class CompassItem extends Item {
    private static final String[] ARROWS = {"\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"};

    public CompassItem() {
        super(new Properties().stacksTo(1));
    }

    /** The arrow to a place, seen from somebody who looks along yaw. */
    public static String arrow(Vec3 from, float yaw, Vec3 to) {
        double angle = Math.toDegrees(Math.atan2(from.x - to.x, to.z - from.z)) - yaw;
        return ARROWS[Math.floorMod(Math.round((float) (angle / 45)), 8)];
    }

    private static ServerPlayer friend(ServerPlayer p) {
        ServerPlayer best = null;
        for (ServerPlayer o : p.server.getPlayerList().getPlayers()) {
            if (o == p || o.isSpectator()) continue;
            if (best == null || o.level() == p.level() && (best.level() != p.level() || o.distanceToSqr(p) < best.distanceToSqr(p))) best = o;
        }
        return best;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity e, int slot, boolean selected) {
        if (level.getGameTime() % 5 != 0 || !(e instanceof ServerPlayer p) || !selected && p.getOffhandItem() != stack) return;
        Component text;
        if (p.isShiftKeyDown()) {
            BlockPos home = p.getRespawnPosition();
            boolean here = home != null && p.getRespawnDimension() == level.dimension();
            text = here ? line(p, Component.translatable("sithcompanion.compass.home"), Vec3.atCenterOf(home)) : Component.translatable("sithcompanion.compass.nohome");
        } else {
            ServerPlayer o = friend(p);
            text = o == null ? Component.translatable("sithcompanion.compass.alone")
                : o.level() != level ? Component.translatable("sithcompanion.compass.far", o.getName(), o.level().dimension().location().getPath())
                : line(p, o.getName(), o.position());
        }
        p.displayClientMessage(text, true);
    }

    private static Component line(Player p, Component name, Vec3 to) {
        return Component.translatable("sithcompanion.compass.line", arrow(p.position(), p.getYRot(), to), name, Mth.floor(p.position().distanceTo(to)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player by, InteractionHand hand) {
        if (by instanceof ServerPlayer p) {
            ServerPlayer o = friend(p);
            if (o != null) {
                o.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1, 1.2F);
                o.displayClientMessage(Component.translatable("sithcompanion.compass.wave", p.getName()), false);
                p.getCooldowns().addCooldown(this, 60);
            }
        }
        return InteractionResultHolder.sidedSuccess(by.getItemInHand(hand), level.isClientSide);
    }
}
