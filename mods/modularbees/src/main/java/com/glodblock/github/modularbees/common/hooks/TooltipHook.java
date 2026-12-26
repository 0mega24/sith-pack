package com.glodblock.github.modularbees.common.hooks;

import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.recipe.ElectrodeRecipe;
import com.glodblock.github.modularbees.util.GameUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.IdentityHashMap;

public class TooltipHook {

    public static final TooltipHook INSTANCE = new TooltipHook();
    private static final IdentityHashMap<Item, Float> CACHE = new IdentityHashMap<>();

    private TooltipHook() {
        assert INSTANCE == null;
    }

    @SubscribeEvent
    public void onTooltipEvent(ItemTooltipEvent event) {
        var item = event.getItemStack().getItem();
        if (CACHE.containsKey(item)) {
            event.getToolTip().add(Component.translatable("modularbees.tooltip.electrode_power", GameUtil.NUMBER_F.format(CACHE.get(item))).withStyle(ChatFormatting.GOLD));
        } else if (item == MBSingletons.UPGRADE_TIME_2) {
            event.getToolTip().add(Component.translatable("modularbees.tooltip.upgrade_time_2").withStyle(ChatFormatting.GOLD));
        } else if (item == MBSingletons.UPGRADE_STABILITY) {
            event.getToolTip().add(Component.translatable("modularbees.tooltip.upgrade_stability",
                    GameUtil.NUMBER_F.format(MBConfig.STABILITY_CHANCE_INCREASE.get() * 100)).withStyle(ChatFormatting.GOLD));
        }
    }

    @SubscribeEvent
    public void onRecipeUpdate(RecipesUpdatedEvent event) {
        CACHE.clear();
        var recipes = event.getRecipeManager().byType(ElectrodeRecipe.TYPE).values();
        for (var recipe : recipes) {
            CACHE.put(recipe.electrode().getItem(), recipe.power());
        }
    }

}
