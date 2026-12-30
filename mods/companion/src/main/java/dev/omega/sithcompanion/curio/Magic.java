package dev.omega.sithcompanion.curio;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.compat.CurioMods;
import dev.omega.sithcompanion.curio.Worn.State;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.GemRegistry;
import dev.shadowsoffire.placebo.reload.WeightedDynamicRegistry.IDimensional;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** What the 19 curios of the magic mods do. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Magic {
    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bosses"));
    private static boolean busy;

    static void tick(ServerPlayer p, State st) {
        if (p.tickCount % 20 == 0) CurioMods.transfuse(p, Worn.use(p, Kind.TRANSFUSION));
        long now = p.level().getGameTime();
        for (Iterator<Map.Entry<AbstractArrow, Long>> i = st.arrows.entrySet().iterator(); i.hasNext(); ) {
            Map.Entry<AbstractArrow, Long> a = i.next();
            if (now < a.getValue()) continue;
            i.remove();
            if (a.getKey().isAlive() && a.getKey().level() == p.level()) a.getKey().playerTouch(p);
        }
    }

    static void death(ServerPlayer p, LivingEntity dead) {
        if (dead instanceof Enemy && Worn.wears(p, Kind.WILL)) CurioMods.will(p, Worn.use(p, Kind.WILL));
    }

    // ---- damage

    private static Player owner(Entity e) {
        return e instanceof OwnableEntity o && o.getOwner() instanceof Player p ? p : null;
    }

    @SubscribeEvent
    public static void attack(LivingAttackEvent e) {
        LivingEntity hurt = e.getEntity();
        if (hurt.level().isClientSide || e.getSource().getEntity() == null) return;
        if (e.getSource().getEntity() instanceof Player p && owner(hurt) == p && Worn.wears(p, Kind.PACK)) e.setCanceled(true);
        if (hurt instanceof Player p && p.isSprinting() && Worn.wears(p, Kind.FAERIE) && p.invulnerableTime <= 10 && p.getRandom().nextFloat() * 100 < Worn.look(p, Kind.FAERIE)) {
            Worn.use(p, Kind.FAERIE);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 1, 1.6F);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        LivingEntity hurt = e.getEntity();
        Level l = hurt.level();
        if (l.isClientSide) return;
        Entity by = e.getSource().getEntity();
        float n = e.getAmount();
        if (by instanceof Player p && p != hurt) {
            float moon = Worn.use(p, Kind.MOON);
            if (moon > 0) n *= 1 + moon / 100 * (l.isNight() ? 0.25F + 0.75F * l.getMoonBrightness() : 0.25F);
            if (hurt.getHealth() >= hurt.getMaxHealth()) n *= 1 + Worn.use(p, Kind.AMBUSH) / 100;
            if (Worn.wears(p, Kind.STILLNESS)) {
                State st = Worn.state(p);
                long now = l.getGameTime(), waited = Math.min(5, (now - st.lastHit) / 20);
                if (waited > 0) n *= 1 + waited * Worn.use(p, Kind.STILLNESS) / 100;
                st.lastHit = now;
            }
        }
        Player master = by == null ? null : owner(by);
        if (master != null && Worn.wears(master, Kind.PACK)) n += (float) master.getAttributeValue(Attributes.ATTACK_DAMAGE) * Worn.use(master, Kind.PACK) / 100;
        if (hurt instanceof Player p) {
            float each = Worn.look(p, Kind.CROWD);
            int near = each <= 0 ? 0 : Math.min(5, l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(8), o -> o instanceof Enemy && o.isAlive()).size());
            if (near > 0) n *= 1 - Math.min(0.8F, near * Worn.use(p, Kind.CROWD) / 100);
            if (!busy) n -= friend(p, e, n);
        }
        e.setAmount(n);
    }

    /** What somebody near takes for this player. */
    private static float friend(Player p, LivingHurtEvent e, float n) {
        for (Player o : p.level().players()) {
            if (o == p || !o.isAlive() || o.isCreative() || o.isSpectator() || o == e.getSource().getEntity() || o.distanceToSqr(p) > 144 || !Worn.wears(o, Kind.BOND)) continue;
            float mine = n * Math.min(90, Worn.use(o, Kind.BOND)) / 100;
            if (mine <= 0) continue;
            busy = true;
            o.hurt(e.getSource(), mine / 2);
            busy = false;
            return mine;
        }
        return 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && Worn.wears(p, Kind.MARTYR)) CurioMods.bleed(p, Math.round(Math.min(e.getAmount(), p.getHealth()) * Worn.use(p, Kind.MARTYR, Math.max(1, e.getAmount()))));
    }

    @SubscribeEvent
    public static void see(LivingEvent.LivingVisibilityEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.level().isClientSide || !(e.getLookingEntity() instanceof Enemy)) return;
        float v = p.tickCount % 100 == 0 ? Worn.use(p, Kind.VEIL) : Worn.look(p, Kind.VEIL);
        if (v > 0) e.modifyVisibility(1 - Math.min(90, v) / 100);
    }

    // ---- loot

    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !(dead instanceof Enemy) || dead.getType().is(BOSSES) || !Worn.wears(p, Kind.TITHE) || p.getRandom().nextFloat() * 100 >= Worn.look(p, Kind.TITHE)) return;
        Worn.use(p, Kind.TITHE);
        ServerLevel l = p.serverLevel();
        LootParams with = new LootParams.Builder(l).withParameter(LootContextParams.THIS_ENTITY, dead).withParameter(LootContextParams.ORIGIN, dead.position()).withParameter(LootContextParams.DAMAGE_SOURCE, e.getSource())
            .withOptionalParameter(LootContextParams.KILLER_ENTITY, p).withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, e.getSource().getDirectEntity()).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, p)
            .withLuck(p.getLuck()).create(LootContextParamSets.ENTITY);
        l.getServer().getLootData().getLootTable(dead.getLootTable()).getRandomItems(with, s -> e.getDrops().add(new ItemEntity(l, dead.getX(), dead.getY() + 0.5, dead.getZ(), s)));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void ore(BlockEvent.BreakEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || !e.getState().is(Tags.Blocks.ORES) || p.isCreative() || !Worn.wears(p, Kind.LOUPE)) return;
        if (!p.hasCorrectToolForDrops(e.getState()) || p.getMainHandItem().getEnchantmentLevel(Enchantments.SILK_TOUCH) > 0 || p.getRandom().nextFloat() * 100 >= Worn.look(p, Kind.LOUPE)) return;
        ItemStack gem = GemRegistry.createRandomGemStack(p.getRandom(), p.serverLevel(), p.getLuck(), IDimensional.matches(p.level()));
        if (gem.isEmpty()) return;
        Worn.use(p, Kind.LOUPE);
        Block.popResource(p.level(), e.getPos(), gem);
    }

    @SubscribeEvent
    public static void arrow(ProjectileImpactEvent e) {
        if (!(e.getProjectile() instanceof AbstractArrow a) || !(a.getOwner() instanceof ServerPlayer p) || !(e.getRayTraceResult() instanceof BlockHitResult) || a.pickup != AbstractArrow.Pickup.ALLOWED) return;
        if (Worn.wears(p, Kind.QUIVER) && !Worn.state(p).arrows.containsKey(a) && p.getRandom().nextFloat() * 100 < Worn.look(p, Kind.QUIVER)) {
            Worn.use(p, Kind.QUIVER);
            Worn.state(p).arrows.put(a, p.level().getGameTime() + 15);
        }
    }

    // ---- the world

    /** Up through the ceiling. */
    @SubscribeEvent
    public static void jump(LivingEvent.LivingJumpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isShiftKeyDown() || p.getXRot() > -70 || !Worn.wears(p, Kind.ASCEND)) return;
        int thick = Math.round(Worn.look(p, Kind.ASCEND));
        if (thick <= 0) return;
        Level l = p.level();
        BlockPos.MutableBlockPos at = p.blockPosition().above(2).mutable();
        for (int i = 0; i < 6 && open(l, at); i++) at.move(0, 1, 0);
        if (open(l, at)) return;
        for (int i = 0; i <= thick && at.getY() < l.getMaxBuildHeight(); i++, at.move(0, 1, 0)) {
            BlockState b = l.getBlockState(at);
            if (open(l, at) && open(l, at.above())) {
                if (!l.getFluidState(at).isEmpty()) return;
                Worn.use(p, Kind.ASCEND);
                p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
                p.fallDistance = 0;
                l.playSound(null, at, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.4F);
                return;
            }
            if (b.getDestroySpeed(l, at) < 0) return; // bedrock stays the end of the world
        }
    }

    private static boolean open(Level l, BlockPos p) {
        return l.getBlockState(p).getCollisionShape(l, p).isEmpty();
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void harvest(PlayerInteractEvent.RightClickBlock e) {
        Player p = e.getEntity();
        Level l = e.getLevel();
        BlockState first = l.getBlockState(e.getPos());
        if (e.getHand() != InteractionHand.MAIN_HAND || p.isShiftKeyDown() || !(first.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(first) || !Worn.wears(p, Kind.HARVEST)) return;
        int r = Math.round(Worn.look(p, Kind.HARVEST)), n = 0;
        if (r <= 0) return;
        if (p instanceof ServerPlayer s) {
            for (BlockPos at : BlockPos.betweenClosed(e.getPos().offset(-r, -1, -r), e.getPos().offset(r, 1, r))) {
                BlockState b = l.getBlockState(at);
                if (b.getBlock() != crop || !crop.isMaxAge(b) || ForgeHooks.onBlockBreakEvent(l, s.gameMode.getGameModeForPlayer(), s, at) < 0) continue;
                List<ItemStack> drops = Block.getDrops(b, (ServerLevel) l, at, null, p, p.getMainHandItem());
                ItemStack seed = crop.getCloneItemStack(l, at, b);
                for (ItemStack d : drops) if (d.is(seed.getItem())) {
                    d.shrink(1);
                    break;
                }
                l.setBlock(at, crop.getStateForAge(0), 2);
                for (ItemStack d : drops) Block.popResource(l, at, d);
                n++;
            }
            if (n > 0) Worn.use(p, Kind.HARVEST, n);
            l.playSound(null, e.getPos(), SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1, 1);
        }
        e.setCancellationResult(InteractionResult.sidedSuccess(l.isClientSide));
        e.setCanceled(true);
    }

    // ---- levels and food

    /** Fewer levels for a table. At least one is paid. */
    public static int levels(Player p, int cost) {
        if (p.level().isClientSide || cost <= 1 || !Worn.wears(p, Kind.TABLES)) return cost;
        return Math.max(1, Math.round(cost * (1 - Math.min(90, Worn.use(p, Kind.TABLES)) / 100)));
    }

    @SubscribeEvent
    public static void pays(PlayerXpEvent.LevelChange e) {
        if (e.getLevels() >= 0 || e.getEntity().containerMenu == e.getEntity().inventoryMenu) return;
        String menu = e.getEntity().containerMenu.getClass().getName();
        if (menu.contains("AnvilMenu") || menu.startsWith("dev.shadowsoffire.apotheosis")) e.setLevels(-levels(e.getEntity(), -e.getLevels()));
    }

    @SubscribeEvent
    public static void eat(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !Worn.wears(p, Kind.FEAST)) return;
        FoodProperties f = e.getItem().getFoodProperties(p);
        if (f == null) return;
        List<ServerPlayer> near = p.serverLevel().getPlayers(o -> o != p && o.isAlive() && !o.isSpectator() && o.distanceToSqr(p) < 256 && o.getFoodData().needsFood());
        float v = near.isEmpty() ? 0 : Worn.use(p, Kind.FEAST) / 100;
        if (v > 0) for (ServerPlayer o : near) o.getFoodData().eat(Math.max(1, Math.round(f.getNutrition() * v)), f.getSaturationModifier());
    }

    private Magic() {}
}
