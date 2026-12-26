package dev.omega.sithcompanion.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** With a block of TNT on top, each redstone pulse drops a lit copy below. The block on top stays. */
public class DuplicatorBlock extends Block {
    public DuplicatorBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BlockStateProperties.POWERED);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block from, BlockPos at, boolean moved) {
        boolean on = level.hasNeighborSignal(pos);
        if (level.isClientSide || on == state.getValue(BlockStateProperties.POWERED)) return;
        level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, on), 2);
        if (!on || !level.getBlockState(pos.above()).is(Blocks.TNT)) return;
        level.addFreshEntity(new PrimedTnt(level, pos.getX() + 0.5, pos.getY() - 1, pos.getZ() + 0.5, null));
        level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
    }
}
