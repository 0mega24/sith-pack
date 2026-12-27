package dev.omega.sithcompanion.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.Kyber;
import dev.omega.sithcompanion.Blades;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.joml.Vector3f;

/** A weapon with a kyber crystal in it. Without one it is only its metal parts. It never breaks. */
public class BladeItem extends SwordItem {
    /** Ticks until the blade is all the way out or in. */
    private static final float SLIDE = 6;
    private static final UUID REACH = UUID.fromString("6a3f3b0e-1f0c-4c0f-8a2e-6d1f6b0d7a12");
    private static final UUID SECOND_BLADE = UUID.fromString("6a3f3b0e-1f0c-4c0f-8a2e-6d1f6b0d7a11");

    /** The time until which a thrown weapon is on its way. It never leaves the inventory, so nothing can lose it. */
    public static final String AWAY = "Away";

    public enum Kind {
        /** A greatsword of floating shards. */ FAULTLINE(1.12, 1.0, 0.5, 80, 5),
        /** A scythe. */ DUSKREAPER(1, 1.2, 1, 100, 4),
        /** A spear that comes back. */ COMETLANCE(0.95, 1.4, 1, 70, 4),
        /** A dagger with two fangs, the only one that also works in the off hand. */ TWINFANG(0.6, 2.2, 0, 40, 3),
        /** A whip of light links. */ STARCHAIN(0.8, 1.5, 2, 50, 2);

        /** Part of the damage in the config. */
        public final double damage;
        /** Hits in a second. */
        public final double speed;
        /** Blocks further than a sword. */
        public final double reach;
        /** Ticks after the special move. */
        public final int rest;
        /** How many models its light has. */
        public final int parts;

        Kind(double damage, double speed, double reach, int rest, int parts) {
            this.damage = damage;
            this.speed = speed;
            this.reach = reach;
            this.rest = rest;
            this.parts = parts;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** The large ones sound lower. */
        public float pitch() {
            return 0.75F + ordinal() * 0.12F;
        }
    }

    public final Kind kind;

    public BladeItem(Kind kind) {
        super(new ForgeTier(4, 0, 9, 0, 18, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.EMPTY), 0, 0, new Properties().rarity(Rarity.RARE).fireResistant());
        this.kind = kind;
    }

    public static boolean lit(ItemStack s) {
        return s.getItem() instanceof BladeItem && s.hasTag() && s.getTag().getBoolean("On") && !away(s);
    }

    public static boolean away(ItemStack s) {
        return s.hasTag() && s.getTag().contains(AWAY);
    }

    /** How far the blade is out, from 0 to 1. */
    public static float length(ItemStack s, float now) {
        CompoundTag t = s.getTag();
        if (t == null || !t.contains("At")) return lit(s) ? 1 : 0;
        float gone = now - t.getLong("At"); // a clock that runs behind belongs to another world
        float p = gone < -1 ? 1 : Mth.clamp(gone / SLIDE, 0, 1);
        return lit(s) ? 1 - (1 - p) * (1 - p) : 1 - p;
    }

    private static void turn(ItemStack s, Level level, boolean on) {
        s.getOrCreateTag().putBoolean("On", on);
        s.getOrCreateTag().putLong("At", level.getGameTime());
    }

    private static void sound(Entity e, SoundEvent what, float loud, float pitch) {
        if (!e.level().isClientSide) e.level().playSound(null, e.getX(), e.getY() + 1, e.getZ(), what, SoundSource.PLAYERS, loud, pitch);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (Kyber.in(s) == null) {
            if (level.isClientSide) p.displayClientMessage(Component.translatable("sithcompanion.blade.empty"), true);
            return InteractionResultHolder.pass(s);
        }
        if (away(s)) return InteractionResultHolder.pass(s);
        if (lit(s) && !p.isSecondaryUseActive()) {
            p.startUsingItem(hand);
            return InteractionResultHolder.consume(s);
        }
        boolean on = !lit(s);
        for (InteractionHand h : InteractionHand.values()) { // both hands go on and off together
            ItemStack x = p.getItemInHand(h);
            if (x.getItem() instanceof BladeItem && Kyber.in(x) != null && lit(x) != on) turn(x, level, on);
        }
        sound(p, on ? Companion.BLADE_ON.get() : Companion.BLADE_OFF.get(), 0.8F, kind.pitch());
        return InteractionResultHolder.consume(s);
    }

    /** A blade does not burn in a pocket. */
    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int slot, boolean selected) {
        if (away(s) && level.getGameTime() > s.getTag().getLong(AWAY)) s.removeTagKey(AWAY);
        if (level.isClientSide || !lit(s) || !(e instanceof LivingEntity l) || l.getMainHandItem() == s || l.getOffhandItem() == s) return;
        turn(s, level, false);
        sound(e, Companion.BLADE_OFF.get(), 0.6F, 1);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack s) {
        if (!lit(s)) return ImmutableMultimap.of();
        double damage = Blades.damage(s);
        if (slot == EquipmentSlot.MAINHAND) {
            return ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Kyber weapon", damage - 1, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Kyber weapon", kind.speed - 4, AttributeModifier.Operation.ADDITION),
                ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH, "Kyber weapon", kind.reach, AttributeModifier.Operation.ADDITION));
        }
        if (slot != EquipmentSlot.OFFHAND || kind != Kind.TWINFANG) return ImmutableMultimap.of();
        return ImmutableMultimap.of(Attributes.ATTACK_DAMAGE, new AttributeModifier(SECOND_BLADE, "Second dagger", damage * Config.BLADE_SECOND.get(), AttributeModifier.Operation.ADDITION));
    }

    @Override
    public boolean hurtEnemy(ItemStack s, LivingEntity target, LivingEntity by) {
        if (lit(s)) sound(target, Companion.BLADE_CLASH.get(), 0.5F, 0.9F + by.getRandom().nextFloat() * 0.3F);
        return true;
    }

    /** With two daggers the hands take turns. */
    @Override
    public boolean onEntitySwing(ItemStack s, LivingEntity e) {
        if (!lit(s)) return false;
        boolean main = s == e.getMainHandItem();
        ItemStack off = e.getOffhandItem();
        if (main && lit(off) && ((BladeItem) off.getItem()).kind == Kind.TWINFANG) {
            if (e.level().isClientSide) {
                if (e.swingingArm == InteractionHand.MAIN_HAND && !e.swinging) {
                    e.swing(InteractionHand.OFF_HAND);
                    return true;
                }
            } else if (e.swinging && e.swingingArm == InteractionHand.OFF_HAND && e.swingTime <= 0) {
                return true; // the client sends the main hand as well, right after the other one
            }
        }
        if (!e.swinging) sound(e, Companion.BLADE_SWING.get(), 0.4F, kind.pitch() + e.getRandom().nextFloat() * 0.2F);
        return false;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack s) {
        return 72000;
    }

    @Override
    public boolean canPerformAction(ItemStack s, ToolAction a) {
        return a == ToolActions.SHIELD_BLOCK ? lit(s) : super.canPerformAction(s, a);
    }

    @Override
    public boolean isEnchantable(ItemStack s) {
        return true;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) {
        return slotChanged || !old.is(now.getItem());
    }

    @Override
    public void appendHoverText(ItemStack s, Level level, List<Component> tip, TooltipFlag flag) {
        Kyber k = Kyber.in(s);
        if (k == null) {
            tip.add(Component.translatable("sithcompanion.blade.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        tip.add(Component.translatable("sithcompanion.blade.crystal", k.text()).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("sithcompanion.blade.on").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("sithcompanion.blade.off").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("sithcompanion.blade.move", Component.translatable("sithcompanion.blade." + kind.id())).withStyle(ChatFormatting.AQUA));
        if (Blades.level(s) > 0) tip.add(Component.translatable("sithcompanion.blade.level", Blades.level(s), String.format("%.1f", Blades.damage(s))).withStyle(ChatFormatting.GOLD));
        Item next = Blades.next(s);
        if (next != Items.AIR) tip.add(Component.translatable("sithcompanion.blade.next", next.getDescription().copy().withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.WHITE));
    }

    // Iris and Oculus look for these two on every item, so the hand lights the cave in the color of the blade. No link to their classes is needed.
    public int getLightEmission(Player p, ItemStack s) {
        return lit(s) ? 14 : 0;
    }

    public Vector3f getLightColor(Player p, ItemStack s) {
        Kyber k = Kyber.in(s);
        return k == null ? new Vector3f(1) : new Vector3f((k.rgb >> 16 & 255) / 255F, (k.rgb >> 8 & 255) / 255F, (k.rgb & 255) / 255F);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> out) {
        out.accept(dev.omega.sithcompanion.client.BladeLook.EXTENSION);
    }
}
