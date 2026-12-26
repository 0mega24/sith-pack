package dev.omega.sithcompanion.item;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.PressRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;

/** Presses chosen items while it is carried or worn. Right-click it with an item to choose that item. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public class CompactorItem extends Item {
    /** What stays loose, for building. */
    public static final int KEEP = 64;
    private final int filters;
    private final int tiers;

    public CompactorItem(int filters, int tiers) {
        super(new Properties().stacksTo(1));
        this.filters = filters;
        this.tiers = tiers;
    }

    public static List<Item> chosen(ItemStack s) {
        List<Item> l = new ArrayList<>();
        if (s.hasTag()) for (Tag t : s.getTag().getList("Filter", Tag.TAG_STRING)) l.add(BuiltInRegistries.ITEM.get(new ResourceLocation(t.getAsString())));
        return l;
    }

    /** Adds the item, or removes it when it is there. False when it does not fit or no step wants it. */
    public boolean choose(ItemStack compactor, Level level, ItemStack what) {
        List<Item> l = chosen(compactor);
        if (!l.remove(what.getItem())) {
            if (l.size() >= filters || step(level, new ItemStack(what.getItem())) == null) return false;
            l.add(what.getItem());
        }
        save(compactor, l);
        return true;
    }

    private static void save(ItemStack compactor, List<Item> l) {
        ListTag t = new ListTag();
        for (Item i : l) t.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(i).toString()));
        compactor.getOrCreateTag().put("Filter", t);
    }

    /** One-way steps are left to a press, where nobody makes them by accident. */
    @Nullable
    private PressRecipe step(Level level, ItemStack s) {
        PressRecipe r = PressRecipe.pack(level, s);
        return r == null || r.back().isEmpty() || !(r.result().getItem() instanceof CompressedItem c) || c.tier > tiers ? null : r;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack me, ItemStack other, Slot slot, ClickAction action, Player p, SlotAccess cursor) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(p)) return false;
        List<Item> l = chosen(me);
        if (other.isEmpty()) {
            if (l.isEmpty()) return false;
            l.remove(l.size() - 1);
            save(me, l);
            p.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1);
        } else {
            p.playSound(choose(me, p.level(), other) ? SoundEvents.BUNDLE_INSERT : SoundEvents.VILLAGER_NO, 0.8F, 1);
        }
        return true;
    }

    public void run(Player p, ItemStack me) {
        for (Item i : chosen(me)) {
            ItemStack s = new ItemStack(i);
            int keep = KEEP;
            for (PressRecipe r = step(p.level(), s); r != null; r = step(p.level(), s)) {
                Inventory inv = p.getInventory();
                int have = 0;
                for (int k = 0; k < inv.items.size(); k++) if (r.item().test(inv.items.get(k)) && !inv.items.get(k).hasTag()) have += inv.items.get(k).getCount();
                int n = (have - keep) / r.count();
                if (n > 0) {
                    int need = n * r.count();
                    for (int k = 0; k < inv.items.size() && need > 0; k++) {
                        ItemStack x = inv.items.get(k);
                        if (!r.item().test(x) || x.hasTag()) continue;
                        int take = Math.min(need, x.getCount());
                        x.shrink(take);
                        need -= take;
                    }
                    CompressedItem.give(p, r.result().copyWithCount(n));
                }
                s = r.result();
                keep = 0;
            }
        }
    }

    // shortcut: looks once a second, use inventory change events when many players carry one
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER || e.player.tickCount % 20 != 0 || e.player.isSpectator()) return;
        List<ItemStack> found = new ArrayList<>();
        for (int i = 0; i < e.player.getInventory().getContainerSize(); i++) found.add(e.player.getInventory().getItem(i));
        CuriosApi.getCuriosInventory(e.player).ifPresent(c -> c.findCurios(x -> x.getItem() instanceof CompactorItem).forEach(r -> found.add(r.stack())));
        for (ItemStack s : found) if (s.getItem() instanceof CompactorItem c) c.run(e.player, s);
    }

    @Override
    public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> out, TooltipFlag f) {
        List<Item> c = chosen(s);
        out.add(Component.translatable("sithcompanion.compactor.about", KEEP).withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable("sithcompanion.compactor.slots", c.size(), filters).withStyle(ChatFormatting.GOLD));
        for (Item i : c) out.add(Component.literal(" ").append(i.getDescription()).withStyle(ChatFormatting.YELLOW));
        out.add(Component.translatable("sithcompanion.compactor.how").withStyle(ChatFormatting.DARK_GRAY));
    }
}
