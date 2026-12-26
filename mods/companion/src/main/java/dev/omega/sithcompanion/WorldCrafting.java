package dev.omega.sithcompanion;

import dev.omega.sithcompanion.WorldRecipe.How;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What has to happen to items on the ground, one method for each {@link How}. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class WorldCrafting {
    /** Times of the last crouches of a player, newest last. */
    private static final Map<Player, Deque<Long>> CROUCHES = new WeakHashMap<>();
    private static final Map<Player, Boolean> WAS_DOWN = new WeakHashMap<>();
    private static final int CROUCHES_NEEDED = 5, CROUCH_TICKS = 80;

    /** Crafts with every item in the box. Returns true when something was made. */
    public static boolean at(ServerLevel level, How how, AABB box, Vec3 out, String animal, int times, int limit) {
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box);
        if (items.isEmpty()) return false;
        List<ItemStack> made = WorldRecipe.craft(level, how, items, animal, times, limit);
        for (ItemStack s : made) {
            ItemEntity e = new ItemEntity(level, out.x, out.y, out.z, s, 0, 0.15, 0);
            e.setInvulnerable(true); // the lightning or the blast that made it must not burn it
            e.setPickUpDelay(10);
            level.addFreshEntity(e);
        }
        if (made.isEmpty()) return false;
        level.sendParticles(ParticleTypes.END_ROD, out.x, out.y + 0.3, out.z, 12, 0.2, 0.2, 0.2, 0.05);
        level.playSound(null, BlockPos.containing(out), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 1);
        return true;
    }

    @SubscribeEvent
    public static void lightning(EntityJoinLevelEvent e) {
        if (e.getEntity() instanceof LightningBolt bolt && e.getLevel() instanceof ServerLevel level) {
            // what is left over must not burn in the fire of the strike
            level.getEntitiesOfClass(ItemEntity.class, bolt.getBoundingBox().inflate(3)).forEach(i -> i.setInvulnerable(true));
            at(level, How.LIGHTNING, bolt.getBoundingBox().inflate(3), bolt.position().add(0, 0.5, 0), "", 1, Integer.MAX_VALUE);
        }
    }

    /** Items near a strike would burn before the next one. */
    @SubscribeEvent
    public static void struck(EntityStruckByLightningEvent e) {
        if (e.getEntity() instanceof ItemEntity) e.setCanceled(true);
    }

    public static void anvil(ServerLevel level, BlockPos pos) {
        at(level, How.ANVIL, new AABB(pos).inflate(0.4), Vec3.atBottomCenterOf(pos.above()).add(0, 0.1, 0), "", 1, Integer.MAX_VALUE);
    }

    /** Items between a piston and obsidian. The head moves in after this, so it happens before the push. */
    @SubscribeEvent
    public static void piston(PistonEvent.Pre e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !e.getPistonMoveType().isExtend) return;
        Direction d = e.getDirection();
        BlockPos gap = e.getPos().relative(d);
        if (!level.getBlockState(gap.relative(d)).is(Companion.SQUISH) || !level.getBlockState(gap).isAir()) return;
        Vec3 side = Vec3.atCenterOf(gap.relative(d.getAxis().isVertical() ? Direction.NORTH : d.getClockWise()));
        at(level, How.PISTON, new AABB(gap), side.subtract(0, 0.3, 0), "", 1, Integer.MAX_VALUE);
    }

    /** Items below the world come back on the nearest lodestone, or to the nearest player. */
    public static void fellOut(ItemEntity item) {
        if (!(item.level() instanceof ServerLevel level)) return;
        BlockPos at = item.blockPosition();
        Vec3 out = level.getPoiManager().getInSquare(t -> t.is(PoiTypes.LODESTONE), at, 48, PoiManager.Occupancy.ANY)
            .map(PoiRecord::getPos).min(Comparator.comparingDouble(p -> p.atY(at.getY()).distSqr(at)))
            .map(p -> Vec3.atBottomCenterOf(p.above())).orElse(null);
        if (out == null) {
            Player p = level.getNearestPlayer(at.getX(), 64, at.getZ(), 128, false);
            if (p == null) return;
            out = p.position();
        }
        at(level, How.VOID, item.getBoundingBox().inflate(6, 16, 6), out, "", 1, Integer.MAX_VALUE);
    }

    @SubscribeEvent
    public static void feed(LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof Animal animal) || !(animal.level() instanceof ServerLevel level)) return;
        if ((animal.tickCount + animal.getId()) % 40 != 0) return;
        String type = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).toString();
        if (at(level, How.FEED, animal.getBoundingBox().inflate(1), animal.position().add(0, 0.3, 0), type, 1, 4)) {
            level.playSound(null, animal.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 1, 1);
        }
    }

    @SubscribeEvent
    public static void dance(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        boolean down = p.isShiftKeyDown();
        if (Boolean.valueOf(down).equals(WAS_DOWN.put(p, down)) || !down) return;
        crouched(p, p.level().getGameTime());
        Fun.greet(p);
    }

    static void crouched(ServerPlayer p, long now) {
        Deque<Long> mine = CROUCHES.computeIfAbsent(p, k -> new ArrayDeque<>());
        mine.addLast(now);
        while (now - mine.peekFirst() > CROUCH_TICKS) mine.removeFirst();
        if (mine.size() < CROUCHES_NEEDED) return;
        mine.clear();
        ServerLevel level = p.serverLevel();
        int dancers = 1;
        for (Player o : level.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(6))) {
            Deque<Long> q = CROUCHES.get(o);
            if (o != p && q != null && !q.isEmpty() && now - q.peekLast() < CROUCH_TICKS) dancers++;
        }
        at(level, How.DANCE, p.getBoundingBox().inflate(3), p.position().add(0, 0.5, 0), "", dancers, 16);
    }

    /** A jukebox that plays dances by itself, a little every five seconds. */
    public static void jukebox(ServerLevel level, BlockPos pos) {
        if (level.getGameTime() % 100 == 0) {
            at(level, How.DANCE, new AABB(pos).inflate(3), Vec3.atCenterOf(pos).add(0, 0.8, 0), "", 1, 4);
        }
        Fun.party(level, pos);
    }

    private WorldCrafting() {}
}
