package dev.omega.sithcompanion.compat;

import appeng.api.config.Actionable;
import appeng.api.features.GridLinkables;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.blockentity.networking.WirelessAccessPointBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.hollingsworth.arsnouveau.api.event.SpellCastEvent;
import com.hollingsworth.arsnouveau.api.event.SpellCostCalcEvent;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import dev.shadowsoffire.hostilenetworks.HostileEvents;
import dev.shadowsoffire.hostilenetworks.item.DeepLearnerItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;
import wayoftime.bloodmagic.will.PlayerDemonWillHandler;

/** Where the worn curios touch other mods. Each mod has its own class, so a missing one is never loaded. */
public final class CurioMods {
    private static boolean has(String mod) {
        return ModList.get().isLoaded(mod);
    }

    private static final boolean ARS = has("ars_nouveau"), BLOOD = has("bloodmagic"), AE = has("ae2"), GT = has("gtceu"), HNN = has("hostilenetworks");

    /** spells: counts the casts of a player and says how many make one free, or 0 */
    public static void setup(Item cuff, ToIntFunction<Player> every, java.util.function.ToIntBiFunction<Player, Integer> count) {
        if (AE) Ae.link(cuff);
        if (ARS) Ars.listen(every, count);
    }

    public static double mana(Player p) {
        return ARS ? Ars.mana(p) : Double.MAX_VALUE;
    }

    public static void spend(Player p, double n) {
        if (ARS) Ars.spend(p, n);
    }

    public static void transfuse(ServerPlayer p, float mana) {
        if (ARS && BLOOD && mana > 0 && Ars.low(p)) Ars.give(p, Blood.pay(p, Math.round(mana) * 20) / 20);
    }

    public static void bleed(ServerPlayer p, int lp) {
        if (BLOOD && lp > 0) Blood.add(p, lp);
    }

    public static void will(ServerPlayer p, float n) {
        if (BLOOD && n > 0) Blood.will(p, n);
    }

    public static int takeFromNetwork(ServerPlayer p, ItemStack cuff, ItemStack what, int n) {
        return AE ? Ae.take(p, cuff, what, n) : 0;
    }

    public static boolean broken(Level l, BlockPos p) {
        return GT && Gt.fix(l, p, 0);
    }

    public static boolean fix(Level l, BlockPos p, int n) {
        return GT && Gt.fix(l, p, n);
    }

    public static boolean learns(ServerPlayer p, LivingEntity dead) {
        return HNN && !Hnn.learners(p).isEmpty();
    }

    public static void learn(ServerPlayer p, LivingEntity dead, int more) {
        if (HNN) for (ItemStack s : Hnn.learners(p)) for (int i = 0; i < more; i++) HostileEvents.updateModels(s, dead.getType(), 0);
    }

    private static final class Ars {
        static void listen(ToIntFunction<Player> every, java.util.function.ToIntBiFunction<Player, Integer> count) {
            MinecraftForge.EVENT_BUS.addListener((SpellCostCalcEvent e) -> {
                if (e.context == null || !(e.context.getUnwrappedCaster() instanceof Player p) || p.level().isClientSide) return;
                int n = every.applyAsInt(p);
                if (n > 0 && count.applyAsInt(p, 0) + 1 >= n) e.currentCost = 0;
            });
            MinecraftForge.EVENT_BUS.addListener((SpellCastEvent e) -> {
                if (!(e.getEntity() instanceof Player p) || p.level().isClientSide) return;
                int n = every.applyAsInt(p);
                if (n > 0) count.applyAsInt(p, n);
            });
        }

        static double mana(Player p) {
            return CapabilityRegistry.getMana(p).map(m -> m.getCurrentMana()).orElse(0D);
        }

        static boolean low(Player p) {
            return CapabilityRegistry.getMana(p).map(m -> m.getCurrentMana() < m.getMaxMana() / 2D).orElse(false);
        }

        static void spend(Player p, double n) {
            CapabilityRegistry.getMana(p).ifPresent(m -> m.removeMana(n));
        }

        static void give(Player p, double n) {
            CapabilityRegistry.getMana(p).ifPresent(m -> m.addMana(n));
        }
    }

    private static final class Blood {
        static int pay(ServerPlayer p, int lp) {
            SoulNetwork n = NetworkHelper.getSoulNetwork(p);
            return n.getCurrentEssence() < lp ? 0 : n.syphon(new SoulTicket(lp));
        }

        static void add(ServerPlayer p, int lp) {
            SoulNetwork n = NetworkHelper.getSoulNetwork(p);
            n.add(new SoulTicket(lp), NetworkHelper.getMaximumForTier(n.getOrbTier()));
        }

        static void will(ServerPlayer p, float n) {
            PlayerDemonWillHandler.addDemonWill(EnumDemonWillType.DEFAULT, p, n);
        }
    }

    private static final class Ae {
        static void link(Item cuff) {
            GridLinkables.register(cuff, new IGridLinkableHandler() {
                @Override
                public boolean canLink(ItemStack s) {
                    return s.is(cuff);
                }

                @Override
                public void link(ItemStack s, GlobalPos at) {
                    GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, at).result().ifPresent(t -> s.getOrCreateTag().put("Link", t));
                }

                @Override
                public void unlink(ItemStack s) {
                    s.removeTagKey("Link");
                }
            });
        }

        static int take(ServerPlayer p, ItemStack cuff, ItemStack what, int n) {
            GlobalPos at = cuff.hasTag() ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, cuff.getTag().get("Link")).result().orElse(null) : null;
            ServerLevel l = at == null ? null : p.server.getLevel(at.dimension());
            if (l == null || !l.isLoaded(at.pos()) || !(l.getBlockEntity(at.pos()) instanceof IWirelessAccessPoint w)) return 0;
            IGrid g = w.getGrid();
            if (g == null || !g.getEnergyService().isNetworkPowered() || !near(g, p)) return 0;
            return (int) g.getStorageService().getInventory().extract(AEItemKey.of(what), n, Actionable.MODULATE, IActionSource.ofPlayer(p));
        }

        private static boolean near(IGrid g, ServerPlayer p) {
            for (WirelessAccessPointBlockEntity w : g.getMachines(WirelessAccessPointBlockEntity.class)) {
                if (w.isActive() && w.getLevel() == p.level() && w.getBlockPos().distToCenterSqr(p.position()) < w.getRange() * w.getRange()) return true;
            }
            return false;
        }
    }

    private static final class Gt {
        /** Repairs up to n faults of the machine at this block. With 0 it only looks for one. */
        static boolean fix(Level l, BlockPos at, int n) {
            MetaMachine m = MetaMachine.getMachine(l, at);
            List<IMaintenanceMachine> hatches = new ArrayList<>();
            if (m instanceof IMaintenanceMachine h) hatches.add(h);
            if (m instanceof IMultiController c && c.isFormed()) c.getParts().forEach(x -> {
                if (x instanceof IMaintenanceMachine h) hatches.add(h);
            });
            boolean any = false;
            for (IMaintenanceMachine h : hatches) for (int i = 0; i < 6; i++) {
                if ((h.getMaintenanceProblems() >> i & 1) != 0) continue; // a set bit is a part that works
                if (n == 0) return true;
                if (n-- < 1) return any;
                h.setMaintenanceFixed(i);
                any = true;
                if (n == 0) return true;
            }
            return any;
        }
    }

    private static final class Hnn {
        static List<ItemStack> learners(ServerPlayer p) {
            List<ItemStack> l = new ArrayList<>();
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).getItem() instanceof DeepLearnerItem) l.add(p.getInventory().getItem(i));
            CuriosApi.getCuriosInventory(p).ifPresent(h -> h.findCurios(s -> s.getItem() instanceof DeepLearnerItem).forEach(r -> l.add(r.stack())));
            return l;
        }
    }

    private CurioMods() {}
}
