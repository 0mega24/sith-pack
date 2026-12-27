package dev.omega.sithcompanion;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import dev.omega.sithcompanion.item.BladeItem;
import dev.omega.sithcompanion.item.BladeItem.Kind;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** What a kyber weapon does to things that fly at it, its special move, and how it gets stronger. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Blades {
    static final String TAG = "Focus";

    public static int level(ItemStack blade) {
        return blade.hasTag() ? blade.getTag().getInt(TAG) : 0;
    }

    public static double damage(ItemStack blade) {
        return (Config.BLADE_DAMAGE.get() + level(blade) * Config.BLADE_STEP.get()) * ((BladeItem) blade.getItem()).kind.damage;
    }

    /** What the next level needs, or air at the top. */
    public static Item next(ItemStack blade) {
        return GunTuning.material(Config.BLADE_TIERS.get(), level(blade));
    }

    /** Holds the blade up, towards the place where something comes from. */
    private static boolean guards(Entity e, Vec3 from) {
        if (!(e instanceof LivingEntity l) || !l.isUsingItem() || !BladeItem.lit(l.getUseItem())) return false;
        Vec3 d = from.subtract(l.position());
        return new Vec3(d.x, 0, d.z).dot(l.getViewVector(1)) > 0;
    }

    @SubscribeEvent
    public static void deflect(ProjectileImpactEvent e) {
        Projectile shot = e.getProjectile();
        Vec3 way = shot.getDeltaMovement();
        if (!(e.getRayTraceResult() instanceof EntityHitResult hit) || !guards(hit.getEntity(), shot.position().subtract(way)) || shot.getOwner() == hit.getEntity() || shot instanceof FishingHook) return;
        e.setCanceled(true);
        LivingEntity by = (LivingEntity) hit.getEntity();
        if (by.level().isClientSide) return;
        Entity from = shot.getOwner();
        double speed = Math.max(way.length(), 0.5);
        Vec3 back = way.scale(-1);
        if (from != null) {
            back = from.position().add(0, from.getBbHeight() * 0.6, 0).subtract(shot.position());
            double ticks = back.length() / speed, fall = shot.isNoGravity() ? 0 : shot instanceof AbstractArrow ? 0.05 : shot instanceof ThrowableProjectile ? 0.03 : 0;
            back = back.add(0, fall * ticks * ticks / 2, 0);
        }
        boolean friend = by instanceof Player p && from != null && Force.friend(p, from);
        shot.setDeltaMovement(friend ? way.scale(-0.1) : back.normalize().scale(speed));
        if (shot instanceof AbstractHurtingProjectile f) {
            Vec3 push = friend ? Vec3.ZERO : back.normalize().scale(0.1);
            f.xPower = push.x;
            f.yPower = push.y;
            f.zPower = push.z;
        }
        shot.setOwner(by);
        shot.hurtMarked = true;
        spark(by);
    }

    /** A bullet is gone when it hits, so the shooter takes what it would have done. */
    @SubscribeEvent
    public static void bullet(EntityHurtByGunEvent.Pre e) {
        LivingEntity from = e.getAttacker();
        if (from == null || !guards(e.getHurtEntity(), from.position())) return;
        e.setCanceled(true);
        if (e.getLogicalSide().isClient()) return;
        LivingEntity by = (LivingEntity) e.getHurtEntity();
        spark(by);
        if (!(by instanceof Player p && Force.friend(p, from)) && by.hasLineOfSight(from)) from.hurt(by.damageSources().thrown(e.getBullet(), by), e.getAmount());
    }

    private static void spark(LivingEntity by) {
        Vec3 at = by.getEyePosition().add(by.getLookAngle().scale(1.3));
        ((net.minecraft.server.level.ServerLevel) by.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y - 0.2, at.z, 6, 0.25, 0.25, 0.25, 0.5);
        by.level().playSound(null, by.blockPosition(), Companion.BLADE_CLASH.get(), SoundSource.PLAYERS, 0.9F, 1.2F + by.getRandom().nextFloat() * 0.3F);
    }

    // ---- special moves

    /** Client to server: the player attacks while the blade is up. */
    private record Ask() {}

    /** The picture of a move that somebody near makes. target: the one that the chain holds, or 0. */
    public record Did(Kind kind, int player, int target) {}

    static void register(SimpleChannel net) {
        net.registerMessage(4, Ask.class, (m, b) -> {}, b -> new Ask(), (m, c) -> Force.on(c, () -> move(c.get().getSender())));
        net.registerMessage(5, Did.class, (m, b) -> b.writeEnum(m.kind).writeVarInt(m.player).writeVarInt(m.target), b -> new Did(b.readEnum(Kind.class), b.readVarInt(), b.readVarInt()),
            (m, c) -> Force.on(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> dev.omega.sithcompanion.client.BladeLook.show(m))));
    }

    public static void ask() {
        HighFive.NET.sendToServer(new Ask());
    }

    static void move(ServerPlayer p) {
        if (p == null || !p.isAlive() || !p.isUsingItem() || !BladeItem.lit(p.getUseItem()) || p.getCooldowns().isOnCooldown(p.getUseItem().getItem())) return;
        ItemStack s = p.getUseItem();
        Kind kind = ((BladeItem) s.getItem()).kind;
        Vec3 look = p.getLookAngle();
        int target = 0;
        switch (kind) {
            case FAULTLINE -> {
                for (Entity e : Force.ahead(p, 8, 0.8, e -> e instanceof LivingEntity)) {
                    strike(p, s, e, 1);
                    Force.move(e, new Vec3(look.x * 0.2, 0.7, look.z * 0.2));
                }
            }
            case DUSKREAPER -> {
                int hits = 0;
                for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5, 1.5, 5), e -> foe(p, e) && p.hasLineOfSight(e))) {
                    if (!strike(p, s, e, 0.8)) continue;
                    Force.move(e, p.position().subtract(e.position()).multiply(0.15, 0, 0.15).add(0, 0.2, 0));
                    hits++;
                }
                p.heal(Math.min(hits, 5));
            }
            case COMETLANCE -> {
                Comet c = new Comet(p, s);
                s.getOrCreateTag().putLong(BladeItem.AWAY, p.level().getGameTime() + kind.rest);
                p.level().addFreshEntity(c);
            }
            case TWINFANG -> {
                for (Entity e : Force.ahead(p, 6.5, 0.85, e -> e instanceof LivingEntity)) strike(p, s, e, 1.2);
                p.setDeltaMovement(look.x * 1.5, Mth.clamp(look.y, 0, 0.4) + 0.2, look.z * 1.5);
                p.hurtMarked = true;
                Force.softLanding(p);
            }
            case STARCHAIN -> {
                Vec3 eye = p.getEyePosition(), to = eye.add(look.scale(12));
                EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, to, p.getBoundingBox().inflate(12), e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && !Force.friend(p, e) && p.hasLineOfSight(e), 0.4F);
                if (hit != null) {
                    Entity e = hit.getEntity();
                    target = e.getId();
                    strike(p, s, e, 0.7);
                    Vec3 d = p.position().subtract(e.position());
                    Force.move(e, d.normalize().scale(Math.min(1.8, d.length() * 0.2)).add(0, 0.25, 0));
                }
            }
        }
        InteractionHand hand = p.getUsedItemHand();
        p.stopUsingItem();
        p.getCooldowns().addCooldown(s.getItem(), kind.rest);
        p.swing(hand, true);
        p.level().playSound(null, p.blockPosition(), Companion.BLADE_MOVE.get(), SoundSource.PLAYERS, 1, kind.pitch());
        Did did = new Did(kind, p.getId(), target);
        HighFive.NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), did);
    }

    /** A sweep all round must not cost the player the cows. */
    private static boolean foe(Player p, LivingEntity e) {
        return !Force.friend(p, e) && (e instanceof Enemy || e instanceof Player || e instanceof Mob m && m.getTarget() == p);
    }

    static boolean strike(ServerPlayer p, ItemStack s, Entity e, double share) {
        float more = EnchantmentHelper.getDamageBonus(s, e instanceof LivingEntity l ? l.getMobType() : MobType.UNDEFINED);
        if (!e.hurt(p.damageSources().playerAttack(p), (float) (damage(s) * share) + more)) return false;
        int fire = s.getEnchantmentLevel(Enchantments.FIRE_ASPECT);
        if (fire > 0) e.setSecondsOnFire(fire * 4);
        return true;
    }

    private Blades() {}
}
