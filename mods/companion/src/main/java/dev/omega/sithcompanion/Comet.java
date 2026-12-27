package dev.omega.sithcompanion;

import dev.omega.sithcompanion.item.BladeItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** The picture of a thrown Cometlance: out, through everything, and back to the hand. The real one stays with the player. */
public final class Comet extends Projectile {
    private static final EntityDataAccessor<ItemStack> LANCE = SynchedEntityData.defineId(Comet.class, EntityDataSerializers.ITEM_STACK);
    private static final int OUT = 12;
    private static final double SPEED = 1.6;

    private final Set<Entity> hit = new HashSet<>();
    private boolean back;

    public Comet(EntityType<Comet> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    Comet(ServerPlayer by, ItemStack lance) {
        this(Companion.COMET.get(), by.level());
        setOwner(by);
        entityData.set(LANCE, lance.copy());
        setPos(by.getEyePosition().subtract(0, 0.2, 0));
        setDeltaMovement(by.getLookAngle().scale(SPEED));
        updateRotation();
    }

    public ItemStack lance() {
        return entityData.get(LANCE);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(LANCE, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (!(getOwner() instanceof ServerPlayer p) || !p.isAlive() || p.level() != level() || tickCount > ((BladeItem) lance().getItem()).kind.rest) {
            discard();
            return;
        }
        Vec3 from = position();
        if (back) {
            Vec3 home = p.getEyePosition().subtract(0, 0.4, 0).subtract(from);
            if (home.length() < SPEED) {
                level().playSound(null, p.blockPosition(), Companion.BLADE_CLASH.get(), SoundSource.PLAYERS, 0.6F, 1.5F);
                p.getCooldowns().addCooldown(lance().getItem(), 10);
                discard();
                return;
            }
            setDeltaMovement(home.normalize().scale(SPEED));
        }
        Vec3 to = from.add(getDeltaMovement());
        if (!back) {
            HitResult wall = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            to = wall.getLocation();
            if (wall.getType() != HitResult.Type.MISS || tickCount >= OUT) turnBack();
        }
        for (Entity e : level().getEntities(p, getBoundingBox().expandTowards(to.subtract(from)).inflate(0.4), e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator())) {
            if (!Force.friend(p, e) && hit.add(e)) Blades.strike(p, lance(), e, 1);
        }
        setPos(to);
        updateRotation();
    }

    private void turnBack() {
        back = true;
        hit.clear();
    }

    @Override
    public void remove(RemovalReason why) {
        super.remove(why);
        if (!(getOwner() instanceof ServerPlayer p)) return;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (BladeItem.away(s)) s.removeTagKey(BladeItem.AWAY);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
