package dev.omega.sithcompanion.block;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.item.CompressedItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** A bank of experience points. Stand on it to get them, crouch and click to put yours in. It also eats compressed items. */
public class FountainBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 8, 15);
    private static final TagKey<Fluid> EXPERIENCE = TagKey.create(Registries.FLUID, new ResourceLocation("forge", "experience"));
    /** The rate that nearly every mod uses. */
    public static final int MB_PER_POINT = 20;

    public FountainBlock(Properties p) {
        super(p);
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState s) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof Tile t)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack held = player.getItemInHand(hand);
        if (worth(held) > 0) {
            t.add(worth(held) * held.getCount());
            if (!player.getAbilities().instabuild) held.setCount(0);
        } else if (player.isShiftKeyDown() && held.isEmpty()) {
            t.add(points(player));
            player.giveExperienceLevels(-player.experienceLevel - 1);
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1, 1.4F);
        }
        player.displayClientMessage(Component.translatable("sithcompanion.fountain.stored", String.format("%,d", t.points)), true);
        return InteractionResult.CONSUME;
    }

    /** Points for one of these, or 0. */
    private static long worth(ItemStack s) {
        return s.is(Items.EXPERIENCE_BOTTLE) ? 7 : s.getItem() instanceof CompressedItem c ? c.points() : 0;
    }

    /** What the levels of a player are worth, by the same rule that hands them out. */
    public static long points(Player p) {
        int from = Config.FLAT_XP_FROM.get();
        long sum = 0;
        for (int l = 0; l < p.experienceLevel; l++) sum += Config.levelCost(from >= 0 ? Math.min(l, from) : l);
        return sum + Mth.floor(p.experienceProgress * p.getXpNeededForNextLevel());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return new Tile(p, s);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Companion.FOUNTAIN_TILE.get(), (l, p, s, t) -> t.tick());
    }

    public static class Tile extends BlockEntity {
        private long points;
        private final LazyOptional<IFluidHandler> fluid = LazyOptional.of(() -> new IFluidHandler() {
            @Override
            public int getTanks() {
                return 1;
            }

            @Override
            public FluidStack getFluidInTank(int tank) {
                return FluidStack.EMPTY; // one way: any experience goes in, none comes out
            }

            @Override
            public int getTankCapacity(int tank) {
                return Integer.MAX_VALUE;
            }

            @Override
            public boolean isFluidValid(int tank, FluidStack s) {
                return s.getFluid().is(EXPERIENCE);
            }

            @Override
            public int fill(FluidStack s, FluidAction action) {
                if (!isFluidValid(0, s)) return 0;
                int n = s.getAmount() / MB_PER_POINT;
                if (action.execute()) add(n);
                return n * MB_PER_POINT;
            }

            @Override
            public FluidStack drain(FluidStack s, FluidAction action) {
                return FluidStack.EMPTY;
            }

            @Override
            public FluidStack drain(int max, FluidAction action) {
                return FluidStack.EMPTY;
            }
        });

        private final LazyOptional<IItemHandler> items = LazyOptional.of(() -> new ItemStackHandler(1) {
            @Override
            public ItemStack insertItem(int slot, ItemStack s, boolean simulate) {
                if (worth(s) <= 0) return s;
                if (!simulate) add(worth(s) * s.getCount());
                return ItemStack.EMPTY;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack s) {
                return worth(s) > 0;
            }
        });

        public Tile(BlockPos p, BlockState s) {
            super(Companion.FOUNTAIN_TILE.get(), p, s);
        }

        public long points() {
            return points;
        }

        public void add(long n) {
            points += n;
            setChanged();
        }

        void tick() {
            if (points <= 0 || level.getGameTime() % 5 != 0) return;
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(worldPosition).setMaxY(worldPosition.getY() + 1.5))) {
                if (p.isShiftKeyDown() || p.isSpectator()) continue;
                int n = (int) Math.min(points, Math.max(1, Config.FOUNTAIN_RATE.get() / 4));
                add(-n);
                p.giveExperiencePoints(n);
                level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.2F, 0.8F + level.random.nextFloat() * 0.6F);
                ((ServerLevel) level).sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 0.5, p.getZ(), 4, 0.4, 0.5, 0.4, 0);
            }
        }

        @Override
        protected void saveAdditional(CompoundTag t) {
            super.saveAdditional(t);
            if (points > 0) t.putLong("Points", points); // the drop of an empty one has no data, so it stacks
        }

        @Override
        public void load(CompoundTag t) {
            super.load(t);
            points = t.getLong("Points");
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
            return cap == ForgeCapabilities.FLUID_HANDLER ? fluid.cast() : cap == ForgeCapabilities.ITEM_HANDLER ? items.cast() : super.getCapability(cap, side);
        }

        @Override
        public void invalidateCaps() {
            super.invalidateCaps();
            fluid.invalidate();
            items.invalidate();
        }
    }
}
