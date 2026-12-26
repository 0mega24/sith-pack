package com.direwolf20.justdirethings.common.events;

import com.direwolf20.justdirethings.common.items.interfaces.AbilityMethods;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableItem;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.common.items.tools.BlazegoldHoe;
import com.direwolf20.justdirethings.common.items.tools.CelestigemHoe;
import com.direwolf20.justdirethings.common.items.tools.EclipseAlloyHoe;
import com.direwolf20.justdirethings.common.items.tools.FerricoreHoe;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BlockEvents {
    public static boolean alreadyBreaking = false;
    public static BlockPos spawnDropsAtPos = BlockPos.ZERO;
    private static List<ItemStack> capturedDrops = null; //Not null while playerDestroy captures the drops of a block

    @SubscribeEvent
    public static void BlockToolModificationEvent(BlockEvent.BlockToolModificationEvent event) {
        ItemStack heldItem = event.getHeldItemStack();
        if (event.getToolAction().equals(ToolActions.HOE_TILL) && heldItem.getItem() instanceof ToggleableItem toggleableItem) {
            if (heldItem.getItem() instanceof FerricoreHoe && toggleableItem.getEnabled(heldItem)) {
                BlockState modifiedState = event.getState().getBlock().getToolModifiedState(event.getState(), event.getContext(), event.getToolAction(), true);
                if (modifiedState != null && modifiedState.is(Blocks.FARMLAND))
                    event.setFinalState(Registration.GooSoil_Tier1.get().defaultBlockState());
            } else if (heldItem.getItem() instanceof BlazegoldHoe && toggleableItem.getEnabled(heldItem)) {
                BlockState modifiedState = event.getState().getBlock().getToolModifiedState(event.getState(), event.getContext(), event.getToolAction(), true);
                if (modifiedState != null && modifiedState.is(Blocks.FARMLAND))
                    event.setFinalState(Registration.GooSoil_Tier2.get().defaultBlockState());
            } else if (heldItem.getItem() instanceof CelestigemHoe && toggleableItem.getEnabled(heldItem)) {
                BlockState modifiedState = event.getState().getBlock().getToolModifiedState(event.getState(), event.getContext(), event.getToolAction(), true);
                if (modifiedState != null && modifiedState.is(Blocks.FARMLAND))
                    event.setFinalState(Registration.GooSoil_Tier3.get().defaultBlockState());
            } else if (heldItem.getItem() instanceof EclipseAlloyHoe && toggleableItem.getEnabled(heldItem)) {
                BlockState modifiedState = event.getState().getBlock().getToolModifiedState(event.getState(), event.getContext(), event.getToolAction(), true);
                if (modifiedState != null && modifiedState.is(Blocks.FARMLAND))
                    event.setFinalState(Registration.GooSoil_Tier4.get().defaultBlockState());
            }
        }
    }

    @SubscribeEvent
    public static void BlockBreakEvent(BlockEvent.BreakEvent event) {
        ItemStack itemStack = event.getPlayer().getMainHandItem();
        if (!alreadyBreaking && itemStack.getItem() instanceof ToggleableTool toggleableTool && itemStack.isCorrectToolForDrops(event.getState())) {
            alreadyBreaking = true;
            toggleableTool.mineBlocksAbility(itemStack, event.getPlayer().level(), event.getPos(), event.getPlayer());
            alreadyBreaking = false;
            spawnDropsAtPos = BlockPos.ZERO;
            event.setCanceled(true); //Cancel the original block broken, since its handled in the mineBlocksAbility
        }
    }

    /**
     * Use in place of Block.playerDestroy. Forge 1.20.1 has no BlockDropsEvent, so this captures the item
     * entities that the block spawns and gives them to the tool.
     *
     * @param exp The result of ForgeHooks.onBlockBreakEvent: Block.playerDestroy drops no experience.
     */
    public static void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool, int exp) {
        if (!alreadyBreaking || !(tool.getItem() instanceof ToggleableTool)) {
            state.getBlock().playerDestroy(level, player, pos, state, blockEntity, tool);
            if (exp > 0)
                state.getBlock().popExperience(level, pos, exp);
            return;
        }
        List<ItemStack> newDrops = new ArrayList<>();
        capturedDrops = newDrops;
        try {
            state.getBlock().playerDestroy(level, player, pos, state, blockEntity, tool);
        } finally {
            capturedDrops = null;
        }
        BlockPos spawnAt = spawnDropsAtPos == null || spawnDropsAtPos.equals(BlockPos.ZERO) ? player.blockPosition() : spawnDropsAtPos;
        AbilityMethods.handleDrops(tool, level, spawnAt, player, pos, newDrops, state, exp);
    }

    @SubscribeEvent
    public static void captureDrops(EntityJoinLevelEvent event) {
        if (capturedDrops != null && !event.getLevel().isClientSide() && event.getEntity() instanceof ItemEntity itemEntity) {
            capturedDrops.add(itemEntity.getItem());
            event.setCanceled(true);
        }
    }
}
