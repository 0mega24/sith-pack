package com.direwolf20.justdirethings.common.items.tools.basetools;

import java.util.ArrayList;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.nbt.CompoundTag;
import com.direwolf20.justdirethings.common.capabilities.ComponentItemHandler;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import com.direwolf20.justdirethings.common.entities.JustDireArrow;
import com.direwolf20.justdirethings.common.items.PotionCanister;
import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.items.interfaces.*;
import com.direwolf20.justdirethings.setup.Config;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.direwolf20.justdirethings.util.TooltipHelpers.*;

public class BaseBow extends BowItem implements ToggleableTool, LeftClickableTool {
    protected final EnumSet<Ability> abilities = EnumSet.noneOf(Ability.class);
    protected final Map<Ability, AbilityParams> abilityParams = new EnumMap<>(Ability.class);

    public BaseBow(Properties properties) {
        super(properties);
    }

    public float getMaxDraw() {
        return 20;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.pass(stack);
        if (player.isShiftKeyDown()) {
            openSettings(player);
            return InteractionResultHolder.success(player.getItemInHand(hand));
        }
        if (stack.getItem() instanceof PoweredTool poweredTool && PoweredItem.getAvailableEnergy(stack) < poweredTool.getBlockBreakFECost())
            return InteractionResultHolder.pass(stack);
        return super.use(level, player, hand);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack itemStack, @NotNull Level level, @NotNull Entity entity, int itemSlot, boolean isSelected) {
        if ((!getPassiveTickAbilities(itemStack).isEmpty() || !getCooldownAbilities().isEmpty()) && entity instanceof Player player) {
            ToggleableTool.tickCooldowns(level, itemStack, player);
        }
    }

    /**
     * 1.20.1 has no createProjectile: BowItem.releaseUsing calls this with the vanilla arrow, then sets crit and
     * enchantments on the arrow that this returns. The bow is still the item in use at this point.
     */
    @Override
    public AbstractArrow customArrow(AbstractArrow arrow) {
        if (!(arrow.getOwner() instanceof Player livingEntity)) return arrow;
        ItemStack itemStack = livingEntity.getUseItem();
        if (itemStack.getItem() != this) return arrow;
        ItemStack stack = livingEntity.getProjectile(itemStack);
        if (stack.isEmpty()) stack = new ItemStack(Items.ARROW);
        ArrowItem arrowitem = stack.getItem() instanceof ArrowItem arrowitem1 ? arrowitem1 : (ArrowItem) Items.ARROW;
        ToggleableTool toggleableTool = (ToggleableTool) itemStack.getItem();
        if (arrowitem.equals(Items.ARROW)) {
            JustDireArrow justDireArrow = new JustDireArrow(livingEntity.level(), livingEntity, stack, itemStack);
            if (JustDireDataComponents.EPIC_ARROW.getOrDefault(itemStack, false)) {
                justDireArrow.setEpicArrow(true);
                justDireArrow.setBaseDamage(20d);
                AbilityParams abilityParams = toggleableTool.getAbilityParams(Ability.EPICARROW);
                ToggleableTool.addCooldown(itemStack, Ability.EPICARROW, abilityParams.cooldown, false);
                JustDireDataComponents.EPIC_ARROW.set(itemStack, false);
            }

            if (!toggleableTool.getEnabled(itemStack))
                return justDireArrow;

            if (canUseAbilityAndDurability(itemStack, Ability.PHASE)) {
                justDireArrow.setPhase(true);
                Helpers.damageTool(itemStack, livingEntity, Ability.PHASE);
            }

            if (canUseAbilityAndDurability(itemStack, Ability.HOMING)) {
                justDireArrow.setHoming(true);
                Helpers.damageTool(itemStack, livingEntity, Ability.HOMING);
                boolean hostileOnly = ToggleableTool.getCustomSetting(itemStack, Ability.HOMING.getName()) == 0;
                LivingEntity aimedAtEntity = findAimedAtEntity(livingEntity, hostileOnly, justDireArrow);
                if (aimedAtEntity != null)
                    justDireArrow.setTargetEntity(aimedAtEntity);
                justDireArrow.setHostileOnly(hostileOnly);
            }

            if (noPotionAbilitiesActive(itemStack))
                return justDireArrow;

            IItemHandler itemHandler = itemStack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
            if (itemHandler instanceof ComponentItemHandler componentItemHandler) {
                List<MobEffectInstance> potionEffects = new ArrayList<>();
                for (int slot = 0; slot < componentItemHandler.getSlots(); slot++) {
                    ItemStack potionCanister = componentItemHandler.getStackInSlot(slot);
                    if (potionCanister.getItem() instanceof PotionCanister) {
                        int potionAmt = PotionCanister.getPotionAmount(potionCanister);
                        CompoundTag slotPotionContents = PotionCanister.getPotionContents(potionCanister);
                        if (slotPotionContents != null) {
                            int neededAmt = 0;
                            if (canUseAbilityAndDurability(itemStack, Ability.POTIONARROW))
                                neededAmt = neededAmt + 25;
                            if (canUseAbilityAndDurability(itemStack, Ability.SPLASH))
                                neededAmt = neededAmt + 25;
                            if (canUseAbilityAndDurability(itemStack, Ability.LINGERING))
                                neededAmt = neededAmt + 50;
                            if (potionAmt >= neededAmt) {
                                for (MobEffectInstance mobEffectInstance : PotionUtils.getAllEffects(slotPotionContents))
                                    potionEffects.add(new MobEffectInstance(mobEffectInstance));
                                PotionCanister.setPotionAmount(potionCanister, potionAmt - neededAmt);
                                componentItemHandler.setStackInSlot(slot, potionCanister);
                            }
                        }
                    }
                }
                if (!potionEffects.isEmpty()) {
                    potionEffects.forEach(justDireArrow::addEffect);
                    if (canUseAbilityAndDurability(itemStack, Ability.POTIONARROW)) {
                        justDireArrow.setPotionArrow(true);
                        Helpers.damageTool(itemStack, livingEntity, Ability.POTIONARROW);
                    }
                    if (canUseAbilityAndDurability(itemStack, Ability.SPLASH)) {
                        justDireArrow.setSplash(true);
                        Helpers.damageTool(itemStack, livingEntity, Ability.SPLASH);
                    }
                    if (canUseAbilityAndDurability(itemStack, Ability.LINGERING)) {
                        justDireArrow.setLingering(true);
                        Helpers.damageTool(itemStack, livingEntity, Ability.LINGERING);
                    }
                }
            }

            return justDireArrow;
        }
        return arrow;
    }

    public LivingEntity findAimedAtEntity(LivingEntity livingEntity, boolean onlyHostile, JustDireArrow justDireArrow) {
        double range = 50;
        Vec3 startVec = livingEntity.getEyePosition(1.0F);
        Vec3 lookVec = livingEntity.getViewVector(1.0F);
        Vec3 endVec = startVec.add(lookVec.scale(range));

        // Perform the ray trace
        HitResult hitResult = livingEntity.level().clip(new ClipContext(startVec, endVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, livingEntity));

        if (hitResult.getType() != HitResult.Type.MISS) {
            endVec = hitResult.getLocation();
        }

        AABB boundingBox = new AABB(startVec, endVec).inflate(1.0D);
        List<Entity> entities = livingEntity.level().getEntities(livingEntity, boundingBox, EntitySelector.LIVING_ENTITY_STILL_ALIVE);

        LivingEntity closestEntity = null;
        double closestDistance = range * range;

        for (Entity entity : entities) {
            if (entity instanceof LivingEntity livingEntity1) {
                if (onlyHostile && !justDireArrow.isHostileEntity(livingEntity1)) {
                    continue;  // Skip non-hostile entities if onlyHostile is true
                }
                AABB entityBoundingBox = entity.getBoundingBox().inflate(entity.getPickRadius());
                Vec3 entityHitVec = entityBoundingBox.clip(startVec, endVec).orElse(null);

                if (entityBoundingBox.contains(startVec)) {
                    if (closestDistance >= 0.0D) {
                        closestEntity = livingEntity1;
                        closestDistance = 0.0D;
                    }
                } else if (entityHitVec != null) {
                    double distanceToHit = startVec.distanceToSqr(entityHitVec);

                    if (distanceToHit < closestDistance) {
                        closestEntity = livingEntity1;
                        closestDistance = distanceToHit;
                    }
                }
            }
        }
        return closestEntity;
    }

    public boolean noPotionAbilitiesActive(ItemStack itemStack) {
        if (canUseAbilityAndDurability(itemStack, Ability.POTIONARROW))
            return false;
        if (canUseAbilityAndDurability(itemStack, Ability.SPLASH))
            return false;
        if (canUseAbilityAndDurability(itemStack, Ability.LINGERING))
            return false;
        return true;

    }

    @Override
    public EnumSet<Ability> getAllAbilities() {
        return abilities;
    }

    @Override
    public EnumSet<Ability> getAbilities() {
        return abilities.stream()
                .filter(ability -> Config.AVAILABLE_ABILITY_MAP.get(ability).get())
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Ability.class)));
    }

    @Override
    public Map<Ability, AbilityParams> getAbilityParamsMap() {
        return abilityParams;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, level, tooltip, flagIn);
        if (level == null) {
            return;
        }

        boolean sneakPressed = Screen.hasShiftDown();
        appendFEText(stack, tooltip);
        if (sneakPressed) {
            appendToolEnabled(stack, tooltip);
            appendAbilityList(stack, tooltip);
        } else {
            appendToolEnabled(stack, tooltip);
            appendShiftForInfo(stack, tooltip);
        }
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
        if (stack.getItem() instanceof PoweredTool poweredTool) {
            IEnergyStorage energyStorage = stack.getCapability(ForgeCapabilities.ENERGY).orElse(null);
            if (energyStorage == null) return amount;
            //1.20.1 BowItem damages the bow by 1 for each shot (1.21 used getDurabilityUse); no ability costs 1 FE
            if (amount == 1) amount = poweredTool.getBlockBreakFECost();
            int unbreakingLevel = stack.getEnchantmentLevel(Enchantments.UNBREAKING);
            double reductionFactor = Math.min(1.0, unbreakingLevel * 0.1);
            int finalEnergyCost = (int) Math.max(0, amount - (amount * reductionFactor));
            energyStorage.extractEnergy(finalEnergyCost, false);
            return 0;
        }
        return amount;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        if (stack.getItem() instanceof PoweredTool)
            return super.isBookEnchantable(stack, book) && canAcceptEnchantments(book);
        return super.isBookEnchantable(stack, book);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        if (stack.getItem() instanceof PoweredTool)
            return super.canApplyAtEnchantingTable(stack, enchantment) && canAcceptEnchantments(enchantment);
        return super.canApplyAtEnchantingTable(stack, enchantment);
    }

    private boolean canAcceptEnchantments(ItemStack book) {
        return !EnchantmentHelper.getEnchantments(book).containsKey(Enchantments.MENDING);
    }

    private boolean canAcceptEnchantments(Enchantment enchantment) {
        return enchantment != Enchantments.MENDING;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return false;
    }
}
