package com.glodblock.github.modularbees.common.items;

import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.tileentities.base.LinkTile;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeLink;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveLink;
import com.glodblock.github.modularbees.util.LinkMath;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ItemLinkWand extends ItemMB {

    public ItemLinkWand() {
        super(new Properties().stacksTo(1));
    }

    // onItemUseFirst, not useOn: a plain right-click reaches the block's use() before useOn, and the
    // link blocks answer it with their pairing status, so useOn would never run.
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        var player = ctx.getPlayer();
        var level = ctx.getLevel();
        var be = level.getBlockEntity(ctx.getClickedPos());
        if (player == null || !(be instanceof TileBeehiveLink || be instanceof TileCentrifugeLink)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        var here = GlobalPos.of(level.dimension(), ctx.getClickedPos());
        var tag = stack.getOrCreateTag();
        if (be instanceof TileBeehiveLink) {
            LinkTile.save(here, tag);
            player.sendSystemMessage(Component.translatable("modularbees.link.stored"));
        } else {
            this.pair(level, player, (TileCentrifugeLink) be, here, LinkTile.load(tag));
            LinkTile.save(null, tag);
        }
        return InteractionResult.SUCCESS;
    }

    private void pair(Level level, Player player, TileCentrifugeLink centrifuge, GlobalPos here, GlobalPos stored) {
        if (stored == null) {
            player.sendSystemMessage(Component.translatable("modularbees.link.no_hive"));
        } else if (!(LinkTile.resolve(level, stored) instanceof TileBeehiveLink hive)) {
            player.sendSystemMessage(Component.translatable("modularbees.link.hive_missing"));
        } else if (!LinkMath.inRange(stored.dimension().location().toString(), stored.pos().getX(), stored.pos().getY(), stored.pos().getZ(),
                here.dimension().location().toString(), here.pos().getX(), here.pos().getY(), here.pos().getZ(), MBConfig.LINK_RANGE.get())) {
            player.sendSystemMessage(Component.translatable("modularbees.link.out_of_range", MBConfig.LINK_RANGE.get()));
        } else {
            hive.setPartner(here);
            centrifuge.setPartner(stored);
            player.sendSystemMessage(Component.translatable("modularbees.link.success"));
        }
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            LinkTile.save(null, stack.getOrCreateTag());
            player.sendSystemMessage(Component.translatable("modularbees.link.cleared"));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

}
