package dev.omega.sithcompanion.block;

import dev.omega.sithcompanion.Companion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A dispenser that throws its contents far, with confetti and without harm. An egg comes out as a chicken. */
public class CannonBlock extends DispenserBlock {
    public CannonBlock(Properties p) {
        super(p);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return new Tile(p, s);
    }

    @Override
    protected void dispenseFrom(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Tile t)) return;
        int slot = t.getRandomSlot(level.random);
        if (slot < 0) {
            level.levelEvent(1001, pos, 0);
            return;
        }
        Direction d = level.getBlockState(pos).getValue(FACING);
        Vec3 dir = Vec3.atLowerCornerOf(d.getNormal());
        Vec3 out = Vec3.atCenterOf(pos).add(dir.scale(0.8));
        ItemStack one = t.removeItem(slot, 1);
        Entity e;
        Chicken bird = one.is(Items.EGG) ? EntityType.CHICKEN.create(level) : null;
        if (bird != null) {
            bird.moveTo(out.x, out.y - 0.3, out.z, d.toYRot(), 0);
            e = bird;
        } else {
            e = new ItemEntity(level, out.x, out.y - 0.1, out.z, one);
        }
        Vec3 push = dir.scale(1.6).add((level.random.nextDouble() - 0.5) * 0.3, d.getAxis().isHorizontal() ? 0.5 : 0, (level.random.nextDouble() - 0.5) * 0.3);
        e.setDeltaMovement(push);
        level.addFreshEntity(e);
        level.sendParticles(ParticleTypes.FIREWORK, out.x, out.y, out.z, 25, 0.15, 0.15, 0.15, 0.2);
        level.sendParticles(ParticleTypes.NOTE, out.x, out.y, out.z, 8, 0.6, 0.6, 0.6, 1);
        level.playSound(null, pos, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, 1.5F, 0.8F + level.random.nextFloat() * 0.6F);
    }

    public static class Tile extends DispenserBlockEntity {
        public Tile(BlockPos p, BlockState s) {
            super(Companion.CANNON_TILE.get(), p, s);
        }

        @Override
        protected Component getDefaultName() {
            return Component.translatable("block.sithcompanion.party_cannon");
        }
    }
}
