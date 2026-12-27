package dev.omega.sithcompanion.machine;

import com.gregtechceu.gtceu.api.block.ActiveBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * A block of a big machine that looks dull until the machine is complete, and then shows its tier.
 * GregTech ignores changes of an ActiveBlock inside a complete machine: that is why this is one.
 */
public class FrameBlock extends ActiveBlock {
    /** 0: not part of a complete machine. Else one of its pictures: the plan of the machine says which one in which tier. */
    public static final IntegerProperty LOOK = IntegerProperty.create("look", 0, 20);
    private final boolean clear;

    public FrameBlock(Properties p, boolean clear) {
        super(p);
        this.clear = clear;
        registerDefaultState(defaultBlockState().setValue(LOOK, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(LOOK);
    }

    @Override
    public boolean skipRendering(BlockState s, BlockState next, Direction side) {
        return clear && next.is(this) || super.skipRendering(s, next, side);
    }
}
