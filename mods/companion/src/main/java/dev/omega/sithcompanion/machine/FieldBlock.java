package dev.omega.sithcompanion.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Makes the parts of a machine solid that are only drawn: a black hole, a ball full of stars. The machine puts it there and takes it away. */
public class FieldBlock extends Block {
    public FieldBlock() {
        super(Properties.of().strength(-1, 3600000).noLootTable().noOcclusion().randomTicks().pushReaction(PushReaction.BLOCK)
            .isValidSpawn((s, l, p, t) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false));
    }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return RenderShape.INVISIBLE;
    }

    /** No outline: a click goes through to what is behind. */
    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return Shapes.block();
    }

    @Override
    public boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) {
        return true;
    }

    /** For a machine that went away while this chunk was not loaded. */
    @Override
    public void randomTick(BlockState s, ServerLevel level, BlockPos p, RandomSource random) {
        if (level.hasChunksAt(p.offset(-96, 0, -96), p.offset(96, 0, 96)) && !BigMachine.holds(level, p)) level.removeBlock(p, false);
    }
}
