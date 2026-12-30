package dev.omega.sithcompanion.curio;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.Force;
import dev.omega.sithcompanion.compat.CurioMods;
import dev.omega.sithcompanion.curio.CurioAffix.Effect;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

/** Which curios a player wears, and who pays for an ability. The list is kept, because every hit and every tick asks. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class Worn {
    static final double SHARE_RANGE = 8;

    /** What the abilities have to remember about one player. */
    static final class State {
        final EnumMap<Kind, ItemStack> worn = new EnumMap<>(Kind.class);
        final float[] rest = new float[Kind.values().length];
        boolean old = true;
        int hits, target, spells;
        long lastHit;
        float ahead, over;
        final List<Debt> debts = new ArrayList<>();
        final Map<AbstractArrow, Long> arrows = new WeakHashMap<>();
    }

    static final class Debt {
        final DamageSource from;
        final float piece;
        int left;

        Debt(DamageSource from, float piece, int left) {
            this.from = from;
            this.piece = piece;
            this.left = left;
        }
    }

    interface Each {
        void see(String slot, int index, ItemStack s);
    }

    private record Source(Player owner, ItemStack stack, float part) {}

    private static final Map<Player, State> SERVER = new WeakHashMap<>(), CLIENT = new WeakHashMap<>();

    static void each(Player p, Each what) {
        CuriosApi.getCuriosInventory(p).ifPresent(h -> h.getCurios().forEach((slot, l) -> {
            IItemHandlerModifiable in = l.getStacks();
            for (int i = 0; i < in.getSlots(); i++) if (in.getStackInSlot(i).getItem() instanceof CurioItem) what.see(slot, i, in.getStackInSlot(i));
        }));
    }

    static State state(Player p) {
        State s = (p.level().isClientSide ? CLIENT : SERVER).computeIfAbsent(p, x -> new State());
        if (s.old) {
            s.old = false;
            s.worn.clear();
            each(p, (slot, i, c) -> {
                if (s.worn.size() < Config.CURIO_LIMIT.get()) s.worn.putIfAbsent(((CurioItem) c.getItem()).kind, c);
            });
        }
        return s;
    }

    @SubscribeEvent
    public static void change(CurioChangeEvent e) {
        if (e.getEntity() instanceof Player p) state(p).old = true;
    }

    static ItemStack stack(Player p, Kind k) {
        return state(p).worn.getOrDefault(k, ItemStack.EMPTY);
    }

    private static Source source(Player p, Kind k) {
        ItemStack own = state(p).worn.get(k);
        if (own != null) return new Source(p, own, 1);
        if (!k.shared() || p.level().isClientSide) return null;
        for (Player o : p.level().players()) {
            if (o == p || o.distanceToSqr(p) > SHARE_RANGE * SHARE_RANGE || !Force.friend(o, p)) continue;
            ItemStack s = state(o).worn.get(k);
            float part = s == null ? 0 : CurioAffix.of(s, Effect.SHARE) / 100;
            if (part > 0) return new Source(o, s, part);
        }
        return null;
    }

    private static float cost(Kind k, ItemStack s, float times) {
        return k.cost * times * (k.tech() ? CurioItem.grade(s) : 1) * (1 - CurioAffix.of(s, Effect.CHEAP) / 100) * (CurioAffix.of(s, Effect.STRONG) > 0 ? 1.5F : 1);
    }

    /** Pays for the ability, or only looks whether that would work. */
    private static boolean pay(Source w, Kind k, float cost, boolean really) {
        if (cost <= 0) return true;
        if (really && w.owner.getRandom().nextFloat() * 100 < CurioAffix.of(w.stack, Effect.FREE)) return true;
        float borrow = CurioAffix.of(w.stack, Effect.BORROW);
        if (k.tech()) {
            int fe = Math.max(1, Math.round(cost)), has = CurioItem.energy(w.stack);
            if (has >= fe) {
                if (really) CurioItem.setEnergy(w.stack, has - fe);
                return true;
            }
            if (borrow > 0) for (ItemStack o : state(w.owner).worn.values()) {
                int more = Math.round(fe / (1 - borrow / 100));
                if (o == w.stack || !((CurioItem) o.getItem()).kind.tech() || CurioItem.energy(o) < more) continue;
                if (really) CurioItem.setEnergy(o, CurioItem.energy(o) - more);
                return true;
            }
            return false;
        }
        if (CurioMods.mana(w.owner) >= cost) {
            if (really) CurioMods.spend(w.owner, cost);
            return true;
        }
        if (borrow > 0 && w.owner.getHealth() > borrow + 1) {
            if (really) w.owner.setHealth(w.owner.getHealth() - borrow);
            return true;
        }
        return false;
    }

    private static float power(Player p, Kind k, float times, boolean really) {
        Source w = source(p, k);
        if (w == null || state(w.owner).rest[k.ordinal()] > 0) return 0;
        float part = w.part;
        if (!pay(w, k, cost(k, w.stack, times), really)) part *= CurioAffix.of(w.stack, Effect.EMPTY) / 100;
        if (part <= 0) return 0;
        float v = k.value(CurioItem.grade(w.stack)), strong = CurioAffix.of(w.stack, Effect.STRONG) / 100;
        if (really && k.cost == 0 && !k.less() && w.owner.getRandom().nextFloat() * 100 < CurioAffix.of(w.stack, Effect.FREE)) v *= 2;
        if (really && k.rest > 0) state(w.owner).rest[k.ordinal()] = k.rest * (1 - CurioAffix.of(w.stack, Effect.REST) / 100);
        return k.less() ? v * (1 - strong) / part : v * (1 + strong) * part;
    }

    /** The number of the ability, or 0: not worn, resting, or nothing to pay with. */
    static float look(Player p, Kind k) {
        return power(p, k, 1, false);
    }

    /** The same, and it is paid. */
    static float use(Player p, Kind k) {
        return power(p, k, 1, true);
    }

    static float use(Player p, Kind k, float times) {
        return power(p, k, times, true);
    }

    static boolean wears(Player p, Kind k) {
        return state(p).worn.containsKey(k);
    }

    /** Fills this curio first, then the others, then what the player carries. Returns what did not fit. */
    static int charge(Player p, Kind first, int fe) {
        State st = state(p);
        ItemStack one = st.worn.get(first);
        if (one != null) fe -= CurioItem.fill(one, fe);
        for (ItemStack s : st.worn.values()) if (fe > 0 && ((CurioItem) s.getItem()).kind.tech()) fe -= CurioItem.fill(s, fe);
        for (int i = 0; i < p.getInventory().getContainerSize() && fe > 0; i++) {
            ItemStack s = p.getInventory().getItem(i);
            int f = fe;
            if (!s.isEmpty()) fe -= s.getCapability(ForgeCapabilities.ENERGY).map(c -> c.canReceive() ? c.receiveEnergy(f, false) : 0).orElse(0);
        }
        return fe;
    }

    private Worn() {}
}
