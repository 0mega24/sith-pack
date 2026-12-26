package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.items.PolymorphicWand;
import com.direwolf20.justdirethings.common.items.PolymorphicWandV2;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.PoweredItem;
import com.direwolf20.justdirethings.common.items.interfaces.PoweredTool;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import static com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool.getInstantRFCost;
import static com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool.getToolValue;

public class PlayerEvents {
    public static final AttributeModifier stepHeight = modifier("justdirestepassist");
    public static final AttributeModifier phase = modifier("justdirephase");
    private static final String FLIGHT_GRANTED = JustDireThings.MODID + ":flight_granted"; //Player persistent data

    private static AttributeModifier modifier(String path) {
        String name = JustDireThings.MODID + ":" + path;
        return new AttributeModifier(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)), name, 1.0, AttributeModifier.Operation.ADDITION);
    }

    @SubscribeEvent
    public static void PlayerDestroyItem(PlayerDestroyItemEvent event) {
        ItemStack itemStack = event.getOriginal();
        if (itemStack.getItem() instanceof ToggleableTool toggleableTool) {
            EnumSet<Ability> abilities = toggleableTool.getAbilities();
            for (Ability ability : abilities) {
                if (ToggleableTool.hasUpgrade(itemStack, ability) && ability.requiresUpgrade() && itemStack.getMaxDamage() - itemStack.getDamageValue() <= 1) {
                    ItemStack upgradeStack = new ItemStack(ability.getUpgradeItem());
                    event.getEntity().drop(upgradeStack, true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void ItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack itemStack = event.getItemStack();
        if (itemStack.getItem() instanceof ToggleableTool toggleableTool) {
            if (event.getSlotType() == EquipmentSlot.FEET && toggleableTool.canUseAbility(itemStack, Ability.STEPHEIGHT))
                event.addModifier(ForgeMod.STEP_HEIGHT_ADDITION.get(), stepHeight);
            if (event.getSlotType() == EquipmentSlot.LEGS && toggleableTool.canUseAbility(itemStack, Ability.PHASE))
                event.addModifier(Registration.PHASE.get(), phase);
        }
        //A catch all for unpowered itemse
        if (itemStack.getItem() instanceof PoweredTool poweredTool && PoweredItem.getAvailableEnergy(itemStack) < poweredTool.getBlockBreakFECost()) {
            event.clearModifiers();
        }
    }


    //Forge 1.20.1 has no creative flight attribute: grant mayfly, and take back only what this granted
    @SubscribeEvent
    public static void creativeFlight(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ItemStack chestPlate = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean canFly = chestPlate.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.canUseAbilityAndDurability(chestPlate, Ability.FLIGHT);
        CompoundTag data = player.getPersistentData();
        if (canFly) {
            if (!player.getAbilities().mayfly) {
                data.putBoolean(FLIGHT_GRANTED, true);
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        } else if (data.getBoolean(FLIGHT_GRANTED)) {
            data.remove(FLIGHT_GRANTED);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }
    }

    @SubscribeEvent
    public static void BreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        float targetSpeed = event.getNewSpeed();
        if (player.getAbilities().flying && event.getNewSpeed() < event.getOriginalSpeed() * 5.0F) { //Prevent this combining with other mods like Apotheosis
            ItemStack chestPlate = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chestPlate.getItem() instanceof ToggleableTool toggleableTool && toggleableTool.canUseAbilityAndDurability(chestPlate, Ability.FLIGHT))
                targetSpeed = targetSpeed * 5; //Vanilla divides by 5 if you're flying
        }
        ItemStack stack = player.getMainHandItem(); // Assuming the tool is in the main hand
        int rfCost = 0;
        if (stack.getItem() instanceof ToggleableTool toggleableTool && stack.isCorrectToolForDrops(event.getState())) {
            if (stack.getItem() instanceof PoweredTool poweredTool) {
                if (PoweredItem.getAvailableEnergy(stack) < poweredTool.getBlockBreakFECost()) {
                    event.setNewSpeed(0.1f);
                    return;
                }
            }
            Level level = player.level();
            BlockPos originalPos = event.getPosition().get();
            BlockState originalState = level.getBlockState(event.getPosition().get());
            float originalDestroySpeed = originalState.getDestroySpeed(level, originalPos);
            float cumulativeDestroy = 0;
            if (originalDestroySpeed <= 0) return;
            Set<BlockPos> breakBlockPositions = toggleableTool.getBreakBlockPositions(stack, level, originalPos, player, originalState);
            if (!breakBlockPositions.isEmpty()) { //Avoid potential divide by zero
                int radius = toggleableTool.canUseAbility(stack, Ability.HAMMER) ? getToolValue(stack, Ability.HAMMER.getName()) : 1;
                for (BlockPos pos : breakBlockPositions) {
                    BlockState blockState = level.getBlockState(pos);
                    float destroySpeedTarget = blockState.getDestroySpeed(level, pos);
                    cumulativeDestroy = cumulativeDestroy + destroySpeedTarget;
                }
                rfCost = getInstantRFCost(cumulativeDestroy, level, stack);
                float modifier = ((float) breakBlockPositions.size() / radius) < 1 ? 1 : ((float) breakBlockPositions.size() / radius);
                cumulativeDestroy = (cumulativeDestroy / breakBlockPositions.size()) * modifier; //Up to 3 times slower
                float relative = originalDestroySpeed / cumulativeDestroy;
                targetSpeed = targetSpeed * relative;
            }
            if (toggleableTool.canUseAbility(stack, Ability.INSTABREAK) && stack.getItem() instanceof PoweredItem && PoweredItem.getAvailableEnergy(stack) >= rfCost) {
                targetSpeed = 10000f;
            }
        }
        if (targetSpeed != event.getNewSpeed())
            event.setNewSpeed(targetSpeed);
    }

    @SubscribeEvent
    public static void CancelEntityInteraction(PlayerInteractEvent.EntityInteract event) {
        ItemStack itemStack = event.getItemStack();
        if (itemStack.getItem() instanceof PolymorphicWand || itemStack.getItem() instanceof PolymorphicWandV2)
            event.setCanceled(true);
    }
}