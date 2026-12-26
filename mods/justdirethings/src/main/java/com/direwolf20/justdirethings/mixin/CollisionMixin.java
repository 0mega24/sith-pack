package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.datagen.JustDireBlockTags;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Mixin 0.8.5 cannot inject into the default methods of CollisionGetter, so Level overrides them.
 * The bodies copy the vanilla 1.20.1 defaults: CollisionGetter.super is illegal here, because
 * CollisionGetter is not a direct superinterface of Level (IncompatibleClassChangeError at runtime).
 */
@Mixin(Level.class)
public abstract class CollisionMixin implements CollisionGetter {

    @Override
    public boolean collidesWithSuffocatingBlock(Entity entity, AABB box) {
        if (entity instanceof Player && shouldPassThroughWalls((Player) entity)) {
            return false;
        }
        BlockCollisions<VoxelShape> blockcollisions = new BlockCollisions<>(this, entity, box, true, (pos, shape) -> shape);
        while (blockcollisions.hasNext()) {
            if (!blockcollisions.next().isEmpty()) return true;
        }
        return false;
    }

    @Override
    public Iterable<VoxelShape> getBlockCollisions(Entity entity, AABB collisionBox) {
        Iterable<VoxelShape> originalBlockCollisions = () -> new BlockCollisions<>(this, entity, collisionBox, false, (pos, shape) -> shape);
        if (entity instanceof Player player && shouldPassThroughWalls(player)) {
            List<VoxelShape> filteredBlockCollisions = StreamSupport.stream(originalBlockCollisions.spliterator(), false)
                    .filter(shape -> isVerticalCollision(shape, collisionBox, player))
                    .collect(Collectors.toList());

            return filteredBlockCollisions;
        }
        return originalBlockCollisions;
    }

    private boolean isVerticalCollision(VoxelShape shape, AABB collisionBox, Player player) {
        Level level = player.level();
        BlockPos blockPos = new BlockPos((int) shape.min(Direction.Axis.X), (int) shape.min(Direction.Axis.Y), (int) shape.min(Direction.Axis.Z));
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.getDestroySpeed(level, blockPos) < 0 || blockState.is(JustDireBlockTags.PHASEDENY))
            return true;
        double maxY = shape.max(Direction.Axis.Y);
        double minY = collisionBox.minY;

        boolean isDifferenceLessThanPointTwo = Math.abs(maxY - minY) < 0.75;
        return isDifferenceLessThanPointTwo; // Ignore vertical collisions
    }

    private boolean shouldPassThroughWalls(Player player) {
        return player.getAttributeValue(Registration.PHASE.get()) > 0;
    }
}
