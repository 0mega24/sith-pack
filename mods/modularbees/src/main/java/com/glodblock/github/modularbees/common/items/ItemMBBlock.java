package com.glodblock.github.modularbees.common.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ItemMBBlock extends BlockItem {

    private final Block blockType;

    public ItemMBBlock(Block block, Properties properties) {
        super(block, properties);
        this.blockType = block;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public final void appendHoverText(@NotNull ItemStack itemStack, @Nullable Level level, @NotNull List<Component> toolTip, @NotNull TooltipFlag advancedTooltips) {
        this.addCheckedInformation(itemStack, level, toolTip, advancedTooltips);
    }

    @OnlyIn(Dist.CLIENT)
    public void addCheckedInformation(ItemStack itemStack, Level level, List<Component> toolTip, TooltipFlag advancedTooltips) {
        this.blockType.appendHoverText(itemStack, level, toolTip, advancedTooltips);
    }

    @Override
    public boolean isBookEnchantable(@NotNull ItemStack stack, @NotNull ItemStack book) {
        return false;
    }

    @Override
    public @NotNull String getDescriptionId(@NotNull ItemStack is) {
        return this.blockType.getDescriptionId();
    }

}
