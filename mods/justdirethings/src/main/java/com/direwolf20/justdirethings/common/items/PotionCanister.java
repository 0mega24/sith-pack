package com.direwolf20.justdirethings.common.items;

import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.server.level.ServerPlayer;
import com.direwolf20.justdirethings.common.capabilities.ItemCapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import com.direwolf20.justdirethings.common.containers.PotionCanisterContainer;
import com.direwolf20.justdirethings.common.containers.handlers.PotionCanisterHandler;
import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.util.MagicHelpers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

public class PotionCanister extends Item {
    public PotionCanister() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ItemCapabilityProvider(() -> new PotionCanisterHandler(stack, JustDireDataComponents.TOOL_CONTENTS, 1), null, null);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (level.isClientSide()) return new InteractionResultHolder<>(InteractionResult.PASS, itemstack);

        NetworkHooks.openScreen((ServerPlayer) player, new SimpleMenuProvider(
                (windowId, playerInventory, playerEntity) -> new PotionCanisterContainer(windowId, playerInventory, player, itemstack), Component.translatable("")), (buf -> {
            buf.writeItem(itemstack);
        }));

        return new InteractionResultHolder<>(InteractionResult.PASS, itemstack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, level, tooltip, flagIn);
        if (level == null) {
            return;
        }

        CompoundTag potionContents = PotionCanister.getPotionContents(stack);
        int potionAmt = PotionCanister.getPotionAmount(stack);
        if (potionAmt == 0 || potionContents == null) return;

        tooltip.add(Component.literal(MagicHelpers.formatted(potionAmt) + "/" + MagicHelpers.formatted(PotionCanister.getMaxMB())));
        PotionUtils.addPotionTooltip(PotionUtils.getAllEffects(potionContents), tooltip, 1.0F);
    }

    public static int getMaxMB() {
        return 1000;
    }

    /** The vanilla potion NBT of the canister; null means empty (1.21 PotionContents.EMPTY). */
    @Nullable
    public static CompoundTag getPotionContents(ItemStack itemStack) {
        return JustDireDataComponents.POTION_CONTENTS.get(itemStack);
    }

    public static void setPotionContents(ItemStack itemStack, @Nullable CompoundTag potionContents) {
        JustDireDataComponents.POTION_CONTENTS.set(itemStack, potionContents);
    }

    /** Copies the potion NBT of a potion item; null if the item has none. */
    @Nullable
    private static CompoundTag readPotion(ItemStack potion) {
        CompoundTag result = new CompoundTag();
        CompoundTag tag = potion.getTag();
        if (tag != null) {
            for (String key : new String[]{PotionUtils.TAG_POTION, PotionUtils.TAG_CUSTOM_POTION_EFFECTS, PotionUtils.TAG_CUSTOM_POTION_COLOR}) {
                if (tag.contains(key))
                    result.put(key, tag.get(key).copy());
            }
        }
        return result.isEmpty() ? null : result;
    }

    public static void attemptFill(ItemStack canister) {
        if (!(canister.getItem() instanceof PotionCanister)) return;
        PotionCanisterHandler handler = new PotionCanisterHandler(canister, JustDireDataComponents.TOOL_CONTENTS, 1);
        ItemStack potion = handler.getStackInSlot(0);
        if (potion.isEmpty() || !(potion.getItem() instanceof PotionItem)) return;
        CompoundTag currentContents = getPotionContents(canister);
        CompoundTag newContents = readPotion(potion);
        if (currentContents == null || currentContents.equals(newContents)) {
            int currentAmt = getPotionAmount(canister);
            if (currentAmt + 250 <= getMaxMB()) {
                setPotionContents(canister, newContents);
                addPotionAmount(canister, 250);
                handler.setStackInSlot(0, new ItemStack(Items.GLASS_BOTTLE));
            }
        }
    }

    public static int getPotionAmount(ItemStack itemStack) {
        return JustDireDataComponents.POTION_AMOUNT.getOrDefault(itemStack, 0);
    }

    public static void addPotionAmount(ItemStack itemStack, int amt) {
        setPotionAmount(itemStack, getPotionAmount(itemStack) + amt);
    }

    public static void setPotionAmount(ItemStack itemStack, int amt) {
        JustDireDataComponents.POTION_AMOUNT.set(itemStack, Math.max(0, Math.min(getMaxMB(), amt)));
        if (getPotionAmount(itemStack) == 0)
            setPotionContents(itemStack, null);
    }

    public static void reducePotionAmount(ItemStack itemStack, int amt) {
        setPotionAmount(itemStack, getPotionAmount(itemStack) - amt);
    }

    public static int getFullness(ItemStack itemStack) {
        int potionAmt = getPotionAmount(itemStack);
        if (potionAmt == 0) return 0;
        if (potionAmt > 0 && potionAmt <= 250) return 1;
        if (potionAmt > 250 && potionAmt <= 500) return 2;
        if (potionAmt > 500 && potionAmt <= 750) return 3;
        return 4;
    }

    public static int getPotionColor(ItemStack itemStack) {
        CompoundTag potionContents = getPotionContents(itemStack);
        if (potionContents != null && potionContents.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR))
            return potionContents.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR);
        return PotionUtils.getColor(PotionUtils.getAllEffects(potionContents));
    }
}
