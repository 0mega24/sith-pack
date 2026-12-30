package dev.omega.sithcompanion.curio;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Force;
import dev.omega.sithcompanion.compat.CurioMods;
import dev.omega.sithcompanion.curio.Worn.Debt;
import dev.omega.sithcompanion.curio.Worn.State;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/** What the 19 curios of the tech mods do. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Tech {
    private static final TagKey<Item> JUNK = TagKey.create(Registries.ITEM, Companion.id("condensed"));
    private static final Set<String> CHEST_MODS = Set.of("sophisticatedstorage", "storagedrawers", "ironchest");
    private static boolean busy;

    // ---- each tick

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Player p = e.player;
        State st = Worn.state(p);
        if (p.tickCount % 20 == 0) st.old = true; // a slot can change without an event
        for (int i = 0; i < st.rest.length; i++) if (st.rest[i] > 0) st.rest[i]--;
        if (Worn.wears(p, Kind.HOURGLASS)) hurry(p, st);
        if (p.level().isClientSide || !p.isAlive()) return;
        if (p.tickCount % 20 == 0) second((ServerPlayer) p, st);
        if (Worn.wears(p, Kind.COIL)) slow(p);
        if (p.tickCount % 10 == 0 && !st.debts.isEmpty()) owe(p, st);
        Magic.tick((ServerPlayer) p, st);
        if (Worn.wears(p, Kind.RESTOCK)) restock((ServerPlayer) p, st);
        if (Worn.wears(p, Kind.GYRO) && p.isUsingItem() && p.getDeltaMovement().horizontalDistanceSqr() > 1e-4) Worn.use(p, Kind.GYRO);
    }

    private static void second(ServerPlayer p, State st) {
        for (ItemStack s : st.worn.values()) {
            float sun = ((CurioItem) s.getItem()).kind.tech() ? CurioAffix.of(s, CurioAffix.Effect.GAIN) : 0;
            if (sun > 0 && p.level().isDay() && p.level().getBrightness(LightLayer.SKY, p.blockPosition()) > 13 && p.level().canSeeSky(p.blockPosition())) CurioItem.fill(s, Math.round(sun * 20));
        }
    }

    /** Ticks what is waiting a bit more often. Both sides do it, or the picture on the item would be wrong. */
    private static void hurry(Player p, State st) {
        boolean waits = Force.waits(p);
        for (float r : st.rest) waits |= r > 0;
        for (int i = 0; i < 9 && !waits; i++) waits = p.getCooldowns().isOnCooldown(p.getInventory().getItem(i).getItem());
        waits |= p.getCooldowns().isOnCooldown(p.getOffhandItem().getItem());
        if (!waits) return;
        st.ahead += (p.level().isClientSide ? Worn.look(p, Kind.HOURGLASS) : Worn.use(p, Kind.HOURGLASS)) / 100;
        for (; st.ahead >= 1; st.ahead--) {
            p.getCooldowns().tick();
            for (int i = 0; i < st.rest.length; i++) if (st.rest[i] > 0) st.rest[i]--;
            if (p instanceof ServerPlayer s) Force.hurry(s);
        }
    }

    private static void slow(Player p) {
        for (Projectile a : p.level().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(5), a -> a.getOwner() != p && !a.getTags().contains("SithSlowed"))) {
            Vec3 v = a.getDeltaMovement();
            if (v.lengthSqr() < 0.01 || v.dot(p.getEyePosition().subtract(a.position())) <= 0 || a.getOwner() instanceof Player o && Force.friend(p, o)) continue;
            float n = Worn.use(p, Kind.COIL);
            if (n <= 0) return;
            a.addTag("SithSlowed");
            a.setDeltaMovement(v.scale(1 - Math.min(90, n) / 100));
            a.hurtMarked = true;
        }
    }

    private static void restock(ServerPlayer p, State st) {
        ItemStack hand = p.getMainHandItem();
        int need = hand.getMaxStackSize() - hand.getCount();
        if (hand.isEmpty() || need <= 0 || hand.getMaxStackSize() == 1 || st.rest[Kind.RESTOCK.ordinal()] > 0) return;
        ItemStack cuff = Worn.stack(p, Kind.RESTOCK);
        float seconds = Worn.look(p, Kind.RESTOCK);
        if (seconds <= 0) return;
        int got = CurioMods.takeFromNetwork(p, cuff, hand, need);
        if (got > 0) {
            Worn.use(p, Kind.RESTOCK);
            hand.grow(got);
        }
        st.rest[Kind.RESTOCK.ordinal()] = seconds * 20 * (1 - CurioAffix.of(cuff, CurioAffix.Effect.REST) / 100);
    }

    // ---- damage

    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (e.getEntity().level().isClientSide) return;
        if (e.getEntity() instanceof Player p && (e.getSource().is(DamageTypes.MAGIC) || e.getSource().is(DamageTypes.INDIRECT_MAGIC) || e.getSource().is(DamageTypes.WITHER))) {
            float v = Math.min(90, Worn.use(p, Kind.BADGE)) / 100;
            if (v > 0) {
                Worn.charge(p, Kind.BADGE, Math.round(e.getAmount() * v * 2000));
                e.setAmount(e.getAmount() * (1 - v));
            }
        }
        if (e.getEntity() instanceof Player p && e.getSource().is(DamageTypeTags.IS_FALL)) {
            float v = Math.min(100, Worn.use(p, Kind.PIEZO)) / 100;
            if (v > 0) {
                Worn.charge(p, Kind.PIEZO, Math.round(e.getAmount() * v * 2000));
                e.setAmount(e.getAmount() * (1 - v));
            }
        }
        if (e.getSource().getEntity() instanceof Player p && p != e.getEntity() && e.getSource().getDirectEntity() instanceof Projectile) {
            float v = Worn.use(p, Kind.RANGE);
            if (v > 0) e.setAmount(e.getAmount() * (1 + Math.min(v, p.distanceTo(e.getEntity())) / 100));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent e) {
        LivingEntity hurt = e.getEntity();
        if (hurt.level().isClientSide) return;
        if (e.getSource().getEntity() instanceof Player p && p != hurt) Worn.state(p).over = Math.max(0, e.getAmount() - hurt.getHealth());
        if (busy || !(hurt instanceof Player p) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        float v = Worn.look(p, Kind.BALANCER), keep = p.getMaxHealth() * v / 100, rest = e.getAmount() - keep;
        if (v <= 0 || rest <= 0) return;
        Worn.use(p, Kind.BALANCER);
        int pieces = CurioItem.Balance.seconds(CurioItem.grade(Worn.stack(p, Kind.BALANCER))) * 2;
        Worn.state(p).debts.add(new Debt(e.getSource(), rest / pieces, pieces));
        e.setAmount(keep);
    }

    /** The armor counted already, so each piece goes straight to the health. The first cause still gets the kill. */
    private static void owe(Player p, State st) {
        for (Iterator<Debt> i = st.debts.iterator(); i.hasNext() && p.isAlive(); ) {
            Debt d = i.next();
            if (--d.left <= 0) i.remove();
            if (p.getAbilities().invulnerable) continue;
            if (p.getHealth() > d.piece) p.setHealth(p.getHealth() - d.piece);
            else {
                busy = true;
                p.invulnerableTime = 0;
                p.hurt(d.from, 1000 * (d.piece + p.getMaxHealth()));
                busy = false;
            }
        }
        if (!p.isAlive()) st.debts.clear();
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead instanceof Player p) Worn.state(p).debts.clear();
        if (dead.level().isClientSide || !(e.getSource().getEntity() instanceof ServerPlayer p) || dead == p) return;
        float v = Worn.use(p, Kind.DYNAMO);
        if (v > 0) Worn.charge(p, Kind.DYNAMO, Math.round(Math.min(v * dead.getMaxHealth(), 100_000_000)));
        if (Worn.wears(p, Kind.HEADSET) && CurioMods.learns(p, dead)) CurioMods.learn(p, dead, Math.round(Worn.use(p, Kind.HEADSET)) - 1);
        Magic.death(p, dead);
        arc(p, dead);
    }

    private static void arc(ServerPlayer p, LivingEntity dead) {
        float left = Worn.state(p).over;
        if (busy || left < 1 || !Worn.wears(p, Kind.ARC)) return;
        List<LivingEntity> near = dead.level().getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(6), o -> o != dead && o.isAlive() && o instanceof Enemy && !Force.friend(p, o));
        if (near.isEmpty()) return;
        int n = Math.round(Worn.use(p, Kind.ARC));
        near.sort(Comparator.comparingDouble(dead::distanceToSqr));
        busy = true;
        for (LivingEntity o : near) {
            if (n-- <= 0 || left < 1) break;
            float had = o.getHealth();
            o.invulnerableTime = 0;
            o.hurt(p.damageSources().indirectMagic(p, p), left);
            left -= had;
        }
        busy = false;
        p.level().playSound(null, dead.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.6F, 1.6F);
    }

    @SubscribeEvent
    public static void crit(CriticalHitEvent e) {
        Player p = e.getEntity();
        if (p.level().isClientSide || !Worn.wears(p, Kind.PENDANT) || p.getAttackStrengthScale(0.5F) < 0.9F) return;
        State st = Worn.state(p);
        if (st.target != e.getTarget().getId()) st.hits = 0;
        st.target = e.getTarget().getId();
        float v = Worn.look(p, Kind.PENDANT);
        if (++st.hits < Math.round(v) || v <= 0) return;
        Worn.use(p, Kind.PENDANT);
        st.hits = 0;
        e.setDamageModifier(Math.max(1.5F, e.getDamageModifier()));
        e.setResult(Event.Result.ALLOW);
    }

    @SubscribeEvent
    public static void explode(ExplosionEvent.Detonate e) {
        if (e.getLevel().isClientSide || e.getAffectedBlocks().isEmpty()) return;
        for (Player p : e.getLevel().players()) {
            float v = Worn.look(p, Kind.HANDLER);
            if (v <= 0 || p.position().distanceToSqr(e.getExplosion().getPosition()) > v * v) continue;
            Worn.use(p, Kind.HANDLER);
            Worn.state(p).rest[Kind.HANDLER.ordinal()] = 0; // two at once are both caught
            e.getAffectedBlocks().clear();
            return;
        }
    }

    // ---- hands

    /** A block in the air, where the player looks. Crouching puts it close. */
    @SubscribeEvent
    public static void lens(PlayerInteractEvent.RightClickItem e) {
        Player p = e.getEntity();
        ItemStack s = e.getItemStack();
        if (!(s.getItem() instanceof BlockItem) || !Worn.wears(p, Kind.LENS) || p.isSpectator()) return;
        if (p.pick(p.getAttributeValue(ForgeMod.BLOCK_REACH.get()), 1, false).getType() != HitResult.Type.MISS) return;
        float v = Worn.look(p, Kind.LENS);
        if (v <= 0) return;
        if (!p.level().isClientSide) {
            BlockPos at = BlockPos.containing(p.getEyePosition().add(p.getLookAngle().scale(p.isShiftKeyDown() ? 2 : v)));
            if (!p.level().getBlockState(at).canBeReplaced()) return;
            if (s.useOn(new UseOnContext(p, e.getHand(), new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false))).consumesAction()) Worn.use(p, Kind.LENS);
        }
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && Worn.wears(p, Kind.OVERCLOCK)) Worn.use(p, Kind.OVERCLOCK);
    }

    @SubscribeEvent
    public static void maintain(PlayerInteractEvent.RightClickBlock e) {
        Player p = e.getEntity();
        if (e.getHand() != InteractionHand.MAIN_HAND || !Worn.wears(p, Kind.MAINT) || p.level().isClientSide || !CurioMods.broken(p.level(), e.getPos())) return;
        int n = Math.round(Worn.use(p, Kind.MAINT));
        if (n <= 0 || !CurioMods.fix(p.level(), e.getPos(), n)) return;
        p.level().playSound(null, e.getPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4F, 1.4F);
        p.swing(InteractionHand.MAIN_HAND, true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
    }

    /** The clicked animal is last in line, so one piece of food stays for it. */
    @SubscribeEvent
    public static void herd(PlayerInteractEvent.EntityInteract e) {
        Player p = e.getEntity();
        ItemStack s = e.getItemStack();
        if (busy || p.level().isClientSide || !(e.getTarget() instanceof Animal first) || !Worn.wears(p, Kind.HERDER)) return;
        if (!first.isFood(s) && !s.is(Items.BUCKET) && !(s.getItem() instanceof ShearsItem)) return;
        float v = Worn.look(p, Kind.HERDER);
        if (v <= 0) return;
        Item tool = s.getItem();
        int done = 0;
        busy = true;
        for (Animal a : p.level().getEntitiesOfClass(Animal.class, first.getBoundingBox().inflate(v), a -> a != first && a.getType() == first.getType())) {
            ItemStack now = p.getItemInHand(e.getHand());
            if (done >= 32 || now.getItem() != tool || now.getMaxStackSize() > 1 && now.getCount() < 2) break;
            if (p.interactOn(a, e.getHand()).consumesAction()) done++;
        }
        busy = false;
        if (done > 0) Worn.use(p, Kind.HERDER, done);
    }

    /** From the client: an empty hand clicked the air while crouching. */
    public static void sort(ServerPlayer p) {
        if (p == null || !p.isShiftKeyDown() || !p.getMainHandItem().isEmpty() || p.isSpectator()) return;
        float v = Worn.look(p, Kind.SORTER);
        if (v <= 0) return;
        int moved = 0;
        ChunkPos a = new ChunkPos(p.blockPosition().offset((int) -v, 0, (int) -v)), b = new ChunkPos(p.blockPosition().offset((int) v, 0, (int) v));
        for (int x = a.x; x <= b.x; x++) for (int z = a.z; z <= b.z; z++) {
            if (!p.level().hasChunk(x, z)) continue;
            for (BlockEntity t : List.copyOf(p.level().getChunk(x, z).getBlockEntities().values())) if (t.getBlockPos().distToCenterSqr(p.position()) <= v * v && chest(t)) moved += put(p, t);
        }
        if (moved == 0) return;
        Worn.use(p, Kind.SORTER, 1 + moved / 64F);
        p.inventoryMenu.broadcastChanges();
        p.displayClientMessage(net.minecraft.network.chat.Component.translatable("sithcompanion.curio.sorted", moved), true);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 0.8F);
    }

    /** A chest that nobody opened keeps its treasure for the one who does. */
    private static boolean chest(BlockEntity t) {
        if (t instanceof RandomizableContainerBlockEntity r && r.saveWithoutMetadata().contains("LootTable")) return false;
        String mod = BuiltInRegistries.BLOCK.getKey(t.getBlockState().getBlock()).getNamespace();
        return !mod.equals("lootr") && (CHEST_MODS.contains(mod) || t.getBlockState().is(Tags.Blocks.CHESTS) || t.getBlockState().is(Tags.Blocks.BARRELS));
    }

    private static int put(ServerPlayer p, BlockEntity t) {
        IItemHandler to = t.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (to == null) return 0;
        Boolean may = null;
        int moved = 0;
        for (int i = 9; i < 36; i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.isEmpty() || !holds(to, s)) continue;
            if (may == null) {
                PlayerInteractEvent.RightClickBlock ask = ForgeHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, t.getBlockPos(), new BlockHitResult(Vec3.atCenterOf(t.getBlockPos()), Direction.UP, t.getBlockPos(), false));
                may = !ask.isCanceled() && ask.getUseBlock() != Event.Result.DENY; // claimed land says no here
            }
            if (!may) return 0;
            ItemStack left = ItemHandlerHelper.insertItemStacked(to, s.copy(), false);
            moved += s.getCount() - left.getCount();
            p.getInventory().setItem(i, left);
        }
        return moved;
    }

    private static boolean holds(IItemHandler h, ItemStack s) {
        for (int i = 0; i < Math.min(h.getSlots(), 2000); i++) if (ItemHandlerHelper.canItemStacksStack(h.getStackInSlot(i), s) || h.getStackInSlot(i).getMaxStackSize() == 1 && ItemStack.isSameItemSameTags(h.getStackInSlot(i), s)) return true;
        return false;
    }

    /** Stone and dirt that a player mines turn into energy. Called for every block that drops something. */
    public static void condense(Player p, List<ItemStack> loot) {
        if (p.level().isClientSide || p.isShiftKeyDown() || loot.stream().noneMatch(s -> s.is(JUNK))) return;
        float v = Worn.use(p, Kind.CONDENSER);
        if (v <= 0) return;
        loot.removeIf(s -> s.is(JUNK) && Worn.charge(p, Kind.CONDENSER, Math.round(v * s.getCount())) < v * s.getCount());
    }

    private Tech() {}
}
