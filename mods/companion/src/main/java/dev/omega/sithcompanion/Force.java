package dev.omega.sithcompanion;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Six powers that a holocron teaches. The server decides about everything; the numbers are in the config. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Force {
    public enum Power {
        PUSH(20, 1.5, 1.3, 10, "Throws everything in front of you away", () -> Companion.FORCE_PUSH.get()),
        PULL(20, 1.5, 1.0, 18, "Pulls creatures and dropped items to you", () -> Companion.FORCE_PULL.get()),
        LEAP(15, 1, 1.25, 0, "A long jump. The landing does not hurt", () -> Companion.FORCE_PUSH.get()),
        SENSE(25, 6, 10, 24, "Shows creatures, ores and chests through walls. strength: seconds", () -> Companion.FORCE_SENSE.get()),
        HEAL(40, 12, 8, 6, "Heals you, your team and your pets. strength: health points", () -> Companion.FORCE_HEAL.get()),
        LIGHTNING(35, 2.5, 8, 18, "Strikes what you look at and monsters near it. strength: damage", () -> Companion.FORCE_LIGHTNING.get());

        final int cost;
        final double cooldown;
        final double strength;
        final double range;
        final String about;
        final Supplier<SoundEvent> sound;

        Power(int cost, double cooldown, double strength, double range, String about, Supplier<SoundEvent> sound) {
            this.cost = cost;
            this.cooldown = cooldown;
            this.strength = strength;
            this.range = range;
            this.about = about;
            this.sound = sound;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component title() {
            return Component.translatable("sithcompanion.force." + id());
        }
    }

    /** Client to server: do it. */
    private record Use(Power power) {}

    /** What the screen of a player has to know. waits: ticks until each power is ready. used: the meter shows up. */
    public record State(int known, int level, float progress, float meter, float max, float regen, int[] waits, boolean used) {}

    /** The picture of a power that somebody near uses. */
    public record Show(Power power, int player, int[] targets) {}

    static void register(SimpleChannel net) {
        net.registerMessage(1, Use.class, (m, b) -> b.writeEnum(m.power), b -> new Use(b.readEnum(Power.class)), (m, c) -> on(c, () -> use(c.get().getSender(), m.power)));
        net.registerMessage(2, State.class, Force::write, b -> new State(b.readVarInt(), b.readVarInt(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readVarIntArray(), b.readBoolean()),
            (m, c) -> on(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> dev.omega.sithcompanion.client.ForceClient.state(m))));
        net.registerMessage(3, Show.class, (m, b) -> b.writeEnum(m.power).writeVarInt(m.player).writeVarIntArray(m.targets), b -> new Show(b.readEnum(Power.class), b.readVarInt(), b.readVarIntArray()),
            (m, c) -> on(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> dev.omega.sithcompanion.client.ForceClient.show(m))));
    }

    public static void on(Supplier<NetworkEvent.Context> c, Runnable what) {
        c.get().enqueueWork(what);
        c.get().setPacketHandled(true);
    }

    private static void write(State m, FriendlyByteBuf b) {
        b.writeVarInt(m.known).writeVarInt(m.level);
        b.writeFloat(m.progress).writeFloat(m.meter).writeFloat(m.max).writeFloat(m.regen);
        b.writeVarIntArray(m.waits).writeBoolean(m.used);
    }

    public static void ask(Power p) {
        HighFive.NET.sendToServer(new Use(p));
    }

    // ---- what a player knows

    /** Lives in the part of the player data that a death does not clear. */
    static CompoundTag data(Player p) {
        CompoundTag keep = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, keep);
        CompoundTag f = keep.getCompound("SithForce");
        keep.put("SithForce", f);
        return f;
    }

    static boolean knows(CompoundTag f, Power p) {
        return (f.getInt("Known") >> p.ordinal() & 1) != 0;
    }

    static int level(CompoundTag f) {
        return Math.min(Config.FORCE_MAX_LEVEL.get(), (int) Math.sqrt(f.getInt("Spent") / (double) Config.FORCE_XP.get()));
    }

    private static float max(CompoundTag f) {
        return Config.FORCE_METER.get() + level(f) * Config.FORCE_METER_STEP.get();
    }

    static float meter(CompoundTag f, long now) {
        float left = f.contains("Meter") ? f.getFloat("Meter") : max(f);
        return Mth.clamp(left + (now - f.getLong("At")) / 20F * Config.FORCE_REGEN.get().floatValue(), 0, max(f));
    }

    /** Is a power not ready yet? Only the server knows. */
    public static boolean waits(Player p) {
        if (p.level().isClientSide) return false;
        CompoundTag f = data(p);
        for (Power w : Power.values()) if (f.getLong(w.id()) > p.level().getGameTime()) return true;
        return false;
    }

    /** Every power is ready one tick earlier. */
    public static void hurry(ServerPlayer p) {
        if (!waits(p)) return;
        for (Power w : Power.values()) if (data(p).getLong(w.id()) > p.level().getGameTime()) data(p).putLong(w.id(), data(p).getLong(w.id()) - 1);
        send(p, false);
    }

    private static void send(ServerPlayer p, boolean used) {
        CompoundTag f = data(p);
        long now = p.level().getGameTime();
        int[] waits = new int[Power.values().length];
        for (Power w : Power.values()) waits[w.ordinal()] = (int) Math.max(0, f.getLong(w.id()) - now);
        int l = level(f), one = Config.FORCE_XP.get();
        float progress = l >= Config.FORCE_MAX_LEVEL.get() ? 1 : (f.getInt("Spent") - one * l * l) / (float) (one * (2 * l + 1));
        HighFive.NET.send(PacketDistributor.PLAYER.with(() -> p), new State(f.getInt("Known"), l, progress, meter(f, now), max(f), Config.FORCE_REGEN.get().floatValue(), waits, used));
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) send(p, false);
    }

    /** The next power on the list, or null when the player knows them all. */
    public static Power learn(ServerPlayer p, List<Power> list) {
        CompoundTag f = data(p);
        Power next = list.stream().filter(w -> !knows(f, w)).findFirst().orElse(null);
        if (next == null) f.putInt("Spent", f.getInt("Spent") + 200);
        else f.putInt("Known", f.getInt("Known") | 1 << next.ordinal());
        send(p, true);
        return next;
    }

    // ---- friends

    /** The player, the team of the player, and the pets of all of them. */
    public static boolean friend(Player p, Entity e) {
        if (e == p || p.isAlliedTo(e) || e instanceof Player o && !p.canHarmPlayer(o)) return true;
        UUID id = e instanceof Player ? e.getUUID() : e instanceof OwnableEntity o ? o.getOwnerUUID() : null;
        return id != null && (id.equals(p.getUUID()) || FTBTeamsAPI.api().isManagerLoaded() && FTBTeamsAPI.api().getManager().arePlayersInSameTeam(p.getUUID(), id));
    }

    /** What stands in front of the player and is no friend, the nearest first. wide: 1 is a line, 0 a half circle. */
    static List<Entity> ahead(ServerPlayer p, double range, double wide, Predicate<Entity> what) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        List<Entity> l = new ArrayList<>(p.level().getEntities(p, p.getBoundingBox().inflate(range), e -> what.test(e) && !e.isSpectator() && e.distanceTo(p) <= range
            && (e.distanceTo(p) < 1.5 || e.getBoundingBox().getCenter().subtract(eye).normalize().dot(look) > wide) && !friend(p, e) && p.hasLineOfSight(e)));
        l.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        return l;
    }

    // ---- the powers

    /** False: nothing happened and nothing was paid. */
    static boolean use(ServerPlayer p, Power w) {
        if (p == null || !p.isAlive() || p.isSpectator()) return false;
        CompoundTag f = data(p);
        long now = p.level().getGameTime();
        Config.Numbers n = Config.POWERS.get(w);
        float left = meter(f, now);
        String no = !knows(f, w) ? "unknown" : now < f.getLong(w.id()) ? "wait" : left < n.cost().get() ? "tired" : act(p, w, n, 1 + level(f) * Config.FORCE_GROWTH.get()) ? null : w.id() + ".none";
        if (no != null) {
            if (!no.equals("wait")) p.displayClientMessage(Component.translatable("sithcompanion.force." + no), true);
            send(p, true);
            return false;
        }
        int before = level(f);
        f.putInt("Spent", f.getInt("Spent") + n.cost().get());
        f.putFloat("Meter", left - n.cost().get());
        f.putLong("At", now);
        f.putLong(w.id(), now + Math.round(n.cooldown().get() * 20));
        p.level().playSound(null, p.blockPosition(), w.sound.get(), SoundSource.PLAYERS, 0.8F, w == Power.LEAP ? 1.4F : 0.95F + p.getRandom().nextFloat() * 0.1F);
        if (!p.isUsingItem()) p.swing(InteractionHand.OFF_HAND, true);
        if (level(f) > before) {
            p.displayClientMessage(Component.translatable("sithcompanion.force.level", level(f)), true);
            p.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.3F);
        }
        send(p, true);
        return true;
    }

    private static boolean act(ServerPlayer p, Power w, Config.Numbers n, double more) {
        double strength = n.strength().get() * more, range = n.range().get();
        ServerLevel level = p.serverLevel();
        int[] targets = {};
        switch (w) {
            case PUSH -> {
                for (Entity e : ahead(p, range, 0.5, e -> e instanceof LivingEntity || e instanceof ItemEntity)) move(e, e.position().subtract(p.position()).normalize().scale(strength).add(0, 0.35, 0));
            }
            case PULL -> {
                for (Entity e : ahead(p, range, 0.8, e -> e instanceof LivingEntity || e instanceof ItemEntity)) {
                    Vec3 d = p.position().subtract(e.position());
                    move(e, d.normalize().scale(Math.min(strength * 1.6, d.length() * 0.18)).add(0, 0.25, 0)); // no further than the player
                }
            }
            case LEAP -> {
                Vec3 look = p.getLookAngle();
                p.setDeltaMovement(new Vec3(look.x, Math.max(0.35, look.y * 0.8 + 0.35), look.z).scale(strength));
                p.hurtMarked = true;
                p.fallDistance = 0;
                softLanding(p);
            }
            case SENSE -> {
                int ticks = (int) (strength * 20);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), e -> e != p)) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
                HighFive.NET.send(PacketDistributor.PLAYER.with(() -> p), new Show(w, p.getId(), new int[] {ticks, (int) range}));
                return true;
            }
            case HEAL -> {
                List<LivingEntity> hurt = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), e -> e.getHealth() < e.getMaxHealth() && healed(p, e));
                if (hurt.isEmpty()) return false;
                for (LivingEntity e : hurt) {
                    e.heal((float) strength);
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 14, 0.4, 0.5, 0.4, 0);
                }
                targets = hurt.stream().mapToInt(Entity::getId).toArray();
            }
            case LIGHTNING -> {
                List<Entity> hit = struck(p, range);
                for (Entity e : hit) {
                    e.hurt(level.damageSources().indirectMagic(p, p), (float) strength);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 16, 0.3, 0.4, 0.3, 0.3);
                }
                targets = hit.stream().mapToInt(Entity::getId).toArray();
            }
        }
        int[] to = targets;
        HighFive.NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new Show(w, p.getId(), to));
        return true;
    }

    /** Other players only when they are on the team: friend() also says yes to a stranger where fights are off. */
    private static boolean healed(Player p, LivingEntity e) {
        return e == p || (e instanceof Player || e instanceof OwnableEntity o && o.getOwnerUUID() != null) && friend(p, e);
    }

    /** What the player looks at, or the nearest monster ahead, and up to three more monsters near that one. */
    private static List<Entity> struck(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), to = eye.add(p.getLookAngle().scale(range));
        EntityHitResult look = ProjectileUtil.getEntityHitResult(p.level(), p, eye, to, p.getBoundingBox().inflate(range), e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && !friend(p, e) && p.hasLineOfSight(e), 0.4F);
        List<Entity> near = ahead(p, range, 0.75, e -> e.isAlive() && (e instanceof Enemy || e instanceof Mob m && m.getTarget() == p));
        Entity first = look != null ? look.getEntity() : near.isEmpty() ? null : near.get(0);
        if (first == null) return List.of();
        List<Entity> l = new ArrayList<>(List.of(first));
        near.stream().filter(e -> e != first && e.distanceTo(first) < 7).limit(3).forEach(l::add);
        return l;
    }

    static void move(Entity e, Vec3 v) {
        double hold = e instanceof LivingEntity l && l.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null ? l.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 0;
        if (hold >= 1) return;
        e.setDeltaMovement(v.scale(1 - hold));
        e.hurtMarked = true;
        e.fallDistance = 0;
    }

    /** The next fall does not hurt. */
    static void softLanding(ServerPlayer p) {
        data(p).putLong("SoftLanding", p.level().getGameTime() + 200);
    }

    @SubscribeEvent
    public static void land(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().getGameTime() > data(p).getLong("SoftLanding")) return;
        data(p).remove("SoftLanding");
        e.setCanceled(true);
    }

    private Force() {}
}
