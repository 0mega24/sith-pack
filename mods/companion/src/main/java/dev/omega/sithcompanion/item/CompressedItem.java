package dev.omega.sithcompanion.item;

import dev.omega.sithcompanion.Compression.Chain;
import dev.omega.sithcompanion.PressRecipe;
import dev.omega.sithcompanion.compat.Glint;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** Many items in one. It looks like the item it was made of, with a glint in the colour of its tier. */
public class CompressedItem extends Item {
    private final Chain chain;
    public final int tier;
    /** How many of the first item are in here. */
    public final long total;

    public CompressedItem(Chain chain, int tier, long total) {
        super(new Properties());
        this.chain = chain;
        this.tier = tier;
        this.total = total;
    }

    public Item base() {
        return BuiltInRegistries.ITEM.get(new ResourceLocation(chain.base()));
    }

    /** Experience points in an Experience Fountain. */
    public long points() {
        return total / chain.ratios()[0] * chain.xp();
    }

    @Override
    public Component getName(ItemStack s) {
        return getDescription();
    }

    @Override
    public Component getDescription() {
        return Component.translatable("sithcompanion.tier." + Math.min(tier, 3), base().getDescription());
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return true;
    }

    @Override
    @Nullable
    public ICapabilityProvider initCapabilities(ItemStack s, @Nullable CompoundTag tag) {
        return ModList.get().isLoaded("quark") ? Glint.of(tier) : null;
    }

    @Override
    public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("sithcompanion.press.total", String.format("%,d", total), base().getDescription()).withStyle(ChatFormatting.GRAY));
        if (l != null) out.add(Component.translatable(PressRecipe.unpack(l, new ItemStack(this)) == null ? "sithcompanion.press.final" : "sithcompanion.press.open").withStyle(ChatFormatting.DARK_GRAY));
        if (points() > 0) out.add(Component.translatable("sithcompanion.press.xp", String.format("%,d", points())).withStyle(ChatFormatting.DARK_GREEN));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        PressRecipe r = PressRecipe.unpack(l, new ItemStack(this));
        if (r == null) return InteractionResultHolder.pass(s);
        if (!l.isClientSide) {
            s.shrink(1);
            give(p, r.back());
            l.playSound(null, p.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, p.getSoundSource(), 1, 0.8F);
        }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    /** Hands out more than a stack in whole stacks. */
    public static void give(Player p, ItemStack s) {
        for (int n = s.getCount(); n > 0; n -= s.getMaxStackSize()) ItemHandlerHelper.giveItemToPlayer(p, s.copyWithCount(Math.min(n, s.getMaxStackSize())));
    }
}
