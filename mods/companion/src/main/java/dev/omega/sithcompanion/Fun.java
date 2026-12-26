package dev.omega.sithcompanion;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Small joys: high fives, pats, pets that come home and parties. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Fun {
    private static final String LOVED = "SithPatted";

    private record Offer(UUID to, long at) {}

    private static final Map<Player, Offer> HANDS_UP = new WeakHashMap<>();
    /** Day of the last high five with a present, for each pair. */
    private static final Map<String, Long> LAST_FIVE = new HashMap<>();

    @SubscribeEvent
    public static void touch(PlayerInteractEvent.EntityInteract e) {
        Player p = e.getEntity();
        if (e.getHand() != InteractionHand.MAIN_HAND || !p.getMainHandItem().isEmpty() || !(e.getLevel() instanceof ServerLevel level)) return;
        if (e.getTarget() instanceof Player other && Config.HIGH_FIVES.get()) {
            five(level, p, other);
        } else if (p.isShiftKeyDown() && e.getTarget() instanceof Animal a) {
            pat(level, p, a);
        } else {
            return;
        }
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    /** Who crouches with an empty hand and looks at a friend holds that hand up. */
    static void greet(ServerPlayer p) {
        if (!Config.HIGH_FIVES.get() || !p.getMainHandItem().isEmpty()) return;
        Vec3 eye = p.getEyePosition();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, eye.add(p.getLookAngle().scale(4)), p.getBoundingBox().inflate(4), e -> e instanceof Player && !e.isSpectator());
        if (hit != null && p.hasLineOfSight(hit.getEntity())) five(p.serverLevel(), p, (Player) hit.getEntity());
    }

    static void five(ServerLevel level, Player a, Player b) {
        long now = level.getGameTime();
        Offer theirs = HANDS_UP.get(b);
        if (theirs == null || !theirs.to.equals(a.getUUID()) || now - theirs.at > HighFive.WAIT) {
            HANDS_UP.put(a, new Offer(b.getUUID(), now));
            if (a instanceof ServerPlayer p) HighFive.send(p, false);
            b.displayClientMessage(Component.translatable("sithcompanion.five.offer", a.getDisplayName()), true);
            return;
        }
        HANDS_UP.remove(b);
        for (Player p : new Player[] {a, b}) if (p instanceof ServerPlayer s) HighFive.send(s, true);
        Vec3 at = a.getEyePosition().add(b.getEyePosition()).scale(0.5);
        level.sendParticles(ParticleTypes.FIREWORK, at.x, at.y, at.z, 30, 0.1, 0.1, 0.1, 0.15);
        level.playSound(null, BlockPos.containing(at), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.5F, 1.4F);
        String pair = a.getUUID().compareTo(b.getUUID()) < 0 ? a.getUUID() + "" + b.getUUID() : b.getUUID() + "" + a.getUUID();
        long day = level.getDayTime() / 24000;
        if (Objects.equals(LAST_FIVE.put(pair, day), day)) return;
        for (Player p : new Player[] {a, b}) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6000, 1));
            p.addEffect(new MobEffectInstance(MobEffects.LUCK, 6000, 1));
        }
        Scrapbook.of(level).once("five" + pair, a, Scrapbook.Kind.FRIEND, "face:" + b.getGameProfile().getName(), Component.translatable("sithcompanion.scrap.five", a.getName(), b.getName()));
    }

    static void pat(ServerLevel level, Player p, Animal a) {
        level.sendParticles(ParticleTypes.HEART, a.getX(), a.getY() + a.getBbHeight() + 0.2, a.getZ(), 3, 0.3, 0.1, 0.3, 0);
        level.playSound(null, a.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 1, 1.5F);
        a.heal(1);
        if (a instanceof OwnableEntity o && o.getOwnerUUID() != null && Config.PETS_GO_HOME.get() && !a.getPersistentData().getBoolean(LOVED)) {
            a.getPersistentData().putBoolean(LOVED, true);
            p.displayClientMessage(Component.translatable("sithcompanion.pet.loved", a.getDisplayName()), true);
        }
    }

    /** A pet that somebody patted goes home when it would die. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void petDies(LivingDeathEvent e) {
        LivingEntity pet = e.getEntity();
        if (!(pet.level() instanceof ServerLevel level) || !(pet instanceof OwnableEntity o) || o.getOwnerUUID() == null) return;
        if (!Config.PETS_GO_HOME.get() || !pet.getPersistentData().getBoolean(LOVED)) return;
        e.setCanceled(true);
        pet.setHealth(pet.getMaxHealth());
        pet.clearFire();
        pet.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 4));
        pet.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200));
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(o.getOwnerUUID());
        ServerLevel home = level.getServer().overworld();
        BlockPos bed = home.getSharedSpawnPos();
        if (owner != null) {
            owner.displayClientMessage(Component.translatable("sithcompanion.pet.home", pet.getDisplayName()), false);
            ServerLevel there = level.getServer().getLevel(owner.getRespawnDimension());
            if (owner.getRespawnPosition() != null && there != null) {
                home = there;
                bed = owner.getRespawnPosition();
            }
        }
        ServerLevel to = home;
        BlockPos at = bed.above();
        // a move to another dimension replaces the entity, which must not happen while it takes damage
        level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> {
            if (!pet.isRemoved()) pet.teleportTo(to, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, java.util.Set.of(), pet.getYRot(), 0);
        }));
    }

    /** Called every tick by a jukebox that plays. */
    static void party(ServerLevel level, BlockPos pos) {
        if (level.getGameTime() % 10 != 0 || !Config.PARTIES.get()) return;
        for (Animal a : level.getEntitiesOfClass(Animal.class, new AABB(pos).inflate(8))) {
            a.setYRot(a.getYRot() + 45);
            a.setYBodyRot(a.getYRot());
            if (a.onGround()) {
                a.setDeltaMovement(a.getDeltaMovement().add(0, 0.25, 0));
                a.hurtMarked = true;
            }
        }
        for (int i = 0; i < 6; i++) {
            BlockPos at = pos.offset(level.random.nextInt(17) - 8, level.random.nextInt(5) - 2, level.random.nextInt(17) - 8);
            BlockState s = level.getBlockState(at);
            if (s.getBlock() instanceof CropBlock c && c.isValidBonemealTarget(level, at, s, false)) {
                s.randomTick(level, at, level.random);
                level.sendParticles(ParticleTypes.NOTE, at.getX() + 0.5, at.getY() + 0.8, at.getZ() + 0.5, 1, 0.2, 0.1, 0.2, 1);
            }
        }
    }

    private Fun() {}
}
