package dev.omega.sithcompanion;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.item.IGun;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** A gun gets stronger at a smithing table, one material of the pack at a time. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public final class GunTuning {
    static final String TAG = "SithTuning";

    public static int level(ItemStack gun) {
        return gun.hasTag() ? gun.getTag().getInt(TAG) : 0;
    }

    /** What the next level needs, or air at the top. */
    public static Item next(ItemStack gun) {
        return material(Config.GUN_TIERS.get(), level(gun));
    }

    static Item material(List<? extends String> tiers, int level) {
        Item i = level < tiers.size() ? ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(tiers.get(level))) : null;
        return i == null ? Items.AIR : i;
    }

    public static float power(ItemStack gun) {
        return (float) Math.pow(Config.GUN_TIER_POWER.get(), level(gun));
    }

    @SubscribeEvent
    public static void hit(EntityHurtByGunEvent.Pre e) {
        LivingEntity by = e.getAttacker();
        if (by == null || e.getLogicalSide().isClient()) return;
        ItemStack gun = by.getMainHandItem();
        if (level(gun) > 0) e.setBaseAmount(e.getBaseAmount() * power(gun));
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        ItemStack gun = e.getItemStack();
        if (IGun.getIGunOrNull(gun) == null) return;
        int l = level(gun);
        if (l > 0) e.getToolTip().add(Component.translatable("sithcompanion.gun.level", l, String.format("%.1f", power(gun))).withStyle(ChatFormatting.GOLD));
        Item next = next(gun);
        if (next != Items.AIR) e.getToolTip().add(Component.translatable("sithcompanion.gun.next", next.getDescription().copy().withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.WHITE));
    }

    private GunTuning() {}
}
