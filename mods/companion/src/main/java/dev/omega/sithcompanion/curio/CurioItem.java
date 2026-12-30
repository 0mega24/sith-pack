package dev.omega.sithcompanion.curio;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.curio.CurioAffix.Effect;
import dev.shadowsoffire.apotheosis.adventure.loot.LootCategory;
import dev.shadowsoffire.apotheosis.adventure.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.adventure.socket.gem.GemInstance;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** One worn curio. The grade, the energy and what the tables of Apotheosis added are in its tag. */
public class CurioItem extends Item implements ICurioItem {
    /** No slots: Apotheosis looks at the hands and the armor, and the numbers for a curio slot are added here. */
    public static final LootCategory TECH = LootCategory.register(null, "tech_curio", s -> s.getItem() instanceof CurioItem i && i.kind.tech(), new EquipmentSlot[0]);
    public static final LootCategory MAGIC = LootCategory.register(null, "magic_curio", s -> s.getItem() instanceof CurioItem i && !i.kind.tech(), new EquipmentSlot[0]);

    public final Kind kind;

    public CurioItem(Kind kind) {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.UNCOMMON));
        this.kind = kind;
    }

    public static int grade(ItemStack s) {
        return s.hasTag() ? Math.max(1, Math.min(Kind.GRADES, s.getTag().getInt("Grade"))) : 1;
    }

    /** The part for the next grade, or air. */
    public static Item next(ItemStack s) {
        if (!(s.getItem() instanceof CurioItem i) || grade(s) >= Kind.GRADES) return Items.AIR;
        Item part = ForgeRegistries.ITEMS.getValue(new ResourceLocation(i.kind.parts.items.get(grade(s) - 1)));
        return part == null ? Items.AIR : part;
    }

    public static void raise(ItemStack s) {
        s.getOrCreateTag().putInt("Grade", grade(s) + 1);
    }

    // ---- energy

    public static int energy(ItemStack s) {
        return s.hasTag() ? Math.min(s.getTag().getInt("Energy"), room(s)) : 0;
    }

    public static int room(ItemStack s) {
        return (int) ((1_000_000L << grade(s) - 1) * (1 + CurioAffix.of(s, Effect.STORE) / 100));
    }

    public static void setEnergy(ItemStack s, int fe) {
        s.getOrCreateTag().putInt("Energy", Math.max(0, Math.min(room(s), fe)));
    }

    /** Returns what went in. */
    static int fill(ItemStack s, int fe) {
        int had = energy(s), in = Math.min(fe, room(s) - had);
        if (in > 0) setEnergy(s, had + in);
        return Math.max(0, in);
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack s, @Nullable CompoundTag nbt) {
        return kind.tech() ? new Battery(s) : null;
    }

    /** Takes energy from every charger and gives none back. */
    private static final class Battery implements ICapabilityProvider, IEnergyStorage {
        private final ItemStack stack;
        private final LazyOptional<IEnergyStorage> me = LazyOptional.of(() -> this);

        Battery(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
            return ForgeCapabilities.ENERGY.orEmpty(c, me);
        }

        @Override
        public int receiveEnergy(int fe, boolean simulate) {
            int in = Math.min(fe, Math.min(room(stack) / 100, room(stack) - energy(stack)));
            return in <= 0 ? 0 : simulate ? in : fill(stack, in);
        }

        @Override
        public int extractEnergy(int fe, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return energy(stack);
        }

        @Override
        public int getMaxEnergyStored() {
            return room(stack);
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    }

    // ---- wearing

    /** Not the same one twice, and not more than the limit. */
    @Override
    public boolean canEquip(SlotContext c, ItemStack s) {
        if (!(c.entity() instanceof Player p)) return false;
        int[] others = {0};
        boolean[] same = {false};
        Worn.each(p, (slot, index, o) -> {
            if (slot.equals(c.identifier()) && index == c.index()) return;
            others[0]++;
            same[0] |= o.getItem() == this;
        });
        return !same[0] && others[0] < Config.CURIO_LIMIT.get();
    }

    @Override
    public boolean canEquipFromUse(SlotContext c, ItemStack s) {
        return true;
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext c, ItemStack s) {
        return new ICurio.SoundInfo(kind.tech() ? net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON : net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GOLD, 1, 1);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext c, UUID id, ItemStack s) {
        Multimap<Attribute, AttributeModifier> m = HashMultimap.create();
        String at = "sithcompanion:" + kind.id() + c.identifier() + c.index();
        int[] n = {0};
        // the same id each time, or the game could not take a number off again
        BiConsumer<Attribute, AttributeModifier> put = (a, o) -> m.put(a, new AttributeModifier(UUID.nameUUIDFromBytes((at + n[0]++).getBytes(StandardCharsets.UTF_8)), o.getName(), o.getAmount(), o.getOperation()));
        add(put, kind.stat, kind.step * grade(s) * (1 + CurioAffix.of(s, Effect.STAT) / 100), kind.how);
        if (!kind.tech()) {
            add(put, "ars_nouveau:ars_nouveau.perk.max_mana", CurioAffix.of(s, Effect.STORE), AttributeModifier.Operation.ADDITION);
            add(put, "ars_nouveau:ars_nouveau.perk.mana_regen", CurioAffix.of(s, Effect.GAIN), AttributeModifier.Operation.ADDITION);
        }
        for (GemInstance g : SocketHelper.getGems(s)) if (g.isValid()) g.gem().get().getBonus(g.cat(), g.rarity().get()).ifPresent(b -> b.addModifiers(g.gemStack(), g.rarity().get(), put));
        return m;
    }

    private static void add(BiConsumer<Attribute, AttributeModifier> put, String id, double n, AttributeModifier.Operation how) {
        Attribute a = n == 0 ? null : ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(id));
        if (a != null) put.accept(a, new AttributeModifier("Curio", n, how));
    }

    // ---- looks

    static String number(float v) {
        return v == (int) v ? String.valueOf((int) v) : String.format("%.2f", v).replaceAll("0+$", "");
    }

    /** The stat and the ability at this grade. */
    public List<Component> facts(ItemStack s) {
        int g = grade(s);
        Attribute a = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(kind.stat));
        double n = kind.step * g * (1 + CurioAffix.of(s, Effect.STAT) / 100);
        boolean percent = kind.how != AttributeModifier.Operation.ADDITION || kind.step < 0.2;
        Component stat = Component.literal("+" + number((float) (percent ? n * 100 : n)) + (percent ? "% " : " ")).append(Component.translatable(a == null ? kind.stat : a.getDescriptionId()));
        Component does = Component.translatable(getDescriptionId() + ".about", number(kind.value(g)), Balance.seconds(g));
        return kind.tech() ? List.of(stat, does, Component.translatable("sithcompanion.curio.energy", String.format("%,d", energy(s)), String.format("%,d", room(s)))) : List.of(stat, does);
    }

    @Override
    public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> t, TooltipFlag f) {
        int g = grade(s);
        t.add(Component.translatable("sithcompanion.curio.grade", g, Kind.GRADES).withStyle(ChatFormatting.GOLD));
        t.add(Component.translatable(getDescriptionId() + ".about", number(kind.value(g)), Balance.seconds(g)).withStyle(ChatFormatting.GRAY));
        if (kind.tech()) t.add(Component.translatable("sithcompanion.curio.energy", String.format("%,d", energy(s)), String.format("%,d", room(s))).withStyle(ChatFormatting.AQUA));
        else if (kind.cost > 0) t.add(Component.translatable("sithcompanion.curio.mana", kind.cost).withStyle(ChatFormatting.AQUA));
        Item next = next(s);
        if (next != Items.AIR) t.add(Component.translatable("sithcompanion.curio.next", next.getDescription()).withStyle(ChatFormatting.DARK_GRAY));
        if (kind == Kind.RESTOCK && (!s.hasTag() || !s.getTag().contains("Link"))) t.add(Component.translatable("sithcompanion.curio.unlinked").withStyle(ChatFormatting.RED));
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return kind.tech() && energy(s) < room(s);
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return Math.round(13F * energy(s) / room(s));
    }

    @Override
    public int getBarColor(ItemStack s) {
        return 0x45D6C8;
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return grade(s) == Kind.GRADES;
    }

    @Override
    public boolean isEnchantable(ItemStack s) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slot) {
        return slot || a.getItem() != b.getItem();
    }

    /** The one number that needs two: over how long the big hits are spread. */
    static final class Balance {
        static int seconds(int grade) {
            return new int[] {3, 4, 5, 6, 8}[grade - 1];
        }
    }
}
