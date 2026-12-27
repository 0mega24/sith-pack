package dev.omega.sithcompanion.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A snack with a line of text and a small good effect. */
public class CookieItem extends Item {
    /** Lines sithcompanion.cookie.0 and up in the language file. */
    public static final int LINES = 40;
    private static final List<MobEffect> GOOD = List.of(MobEffects.MOVEMENT_SPEED, MobEffects.JUMP, MobEffects.LUCK, MobEffects.DIG_SPEED,
        MobEffects.NIGHT_VISION, MobEffects.REGENERATION, MobEffects.SLOW_FALLING, MobEffects.HERO_OF_THE_VILLAGE);

    public CookieItem() {
        super(new Properties().food(new FoodProperties.Builder().nutrition(3).saturationMod(0.4F).alwaysEat().fast().build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity by) {
        if (!level.isClientSide && by instanceof Player p) {
            p.addEffect(new MobEffectInstance(GOOD.get(level.random.nextInt(GOOD.size())), 2400));
            p.displayClientMessage(Component.translatable("sithcompanion.cookie." + level.random.nextInt(LINES), Component.keybind("key.sithcompanion.explain")), false);
        }
        return super.finishUsingItem(stack, level, by);
    }
}
