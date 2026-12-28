package dev.omega.sithcompanion.compat;

import com.hollingsworth.arsnouveau.common.block.tile.SourceJarTile;
import dev.omega.sithcompanion.machine.Tank;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import vazkii.botania.api.BotaniaForgeCapabilities;
import vazkii.botania.api.mana.ManaPool;
import vazkii.botania.api.mana.spark.ManaSpark;
import vazkii.botania.api.mana.spark.SparkAttachable;

/**
 * Hatches for mana and source. For Botania one is a pool: spreaders and sparks work with it. For Ars Nouveau one is a
 * jar: relays and every machine near it work with it. Only loaded when both mods are there.
 */
public final class Hatches {
    /** What a small and a large one hold: pools of a million mana, jars of ten thousand source. */
    private static final int[] SIZE = {4, 64};

    public static void register(DeferredRegister<Block> blocks, DeferredRegister<Item> items, DeferredRegister<BlockEntityType<?>> tiles) {
        for (boolean mana : new boolean[] {true, false})
            for (boolean out : new boolean[] {false, true})
                for (int size : SIZE) {
                    String id = (size == SIZE[0] ? "" : "large_") + (mana ? "mana_" : "source_") + (out ? "output" : "input") + "_hatch";
                    int most = size * (mana ? 1_000_000 : 10_000);
                    RegistryObject<BlockEntityType<?>>[] type = new RegistryObject[1];
                    BiFunction<BlockPos, BlockState, BlockEntity> make = (p, s) -> mana ? new Mana(type[0].get(), p, s, out, most) : new Source((BlockEntityType<? extends SourceJarTile>) type[0].get(), p, s, out, most);
                    RegistryObject<Block> block = blocks.register(id, () -> new Hatch(make, mana ? "mana" : "source", out, most));
                    items.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
                    type[0] = tiles.register(id, () -> BlockEntityType.Builder.of(make::apply, block.get()).build(null));
                }
    }

    private static final class Hatch extends BaseEntityBlock {
        private final BiFunction<BlockPos, BlockState, BlockEntity> make;
        private final String kind;
        private final boolean out;
        private final int most;

        private Hatch(BiFunction<BlockPos, BlockState, BlockEntity> make, String kind, boolean out, int most) {
            super(BlockBehaviour.Properties.of().strength(2, 6).sound(SoundType.STONE).lightLevel(s -> 6));
            this.make = make;
            this.kind = kind;
            this.out = out;
            this.most = most;
            registerDefaultState(defaultBlockState().setValue(Tank.CASING, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(Tank.CASING);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
            return make.apply(p, s);
        }

        @Override
        public RenderShape getRenderShape(BlockState s) {
            return RenderShape.MODEL;
        }

        /** An empty hand reads how full it is. */
        @Override
        public InteractionResult use(BlockState s, Level level, BlockPos p, Player by, InteractionHand hand, BlockHitResult hit) {
            if (!by.getItemInHand(hand).isEmpty() || !(level.getBlockEntity(p) instanceof Tank t)) return InteractionResult.PASS;
            if (!level.isClientSide) by.displayClientMessage(Component.translatable("sithcompanion.hatch.held", name(), number(t.held()), number(t.most())), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        private Component name() {
            return Component.translatable("sithcompanion.hatch." + kind);
        }

        @Override
        public void appendHoverText(ItemStack s, @Nullable BlockGetter level, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.translatable("sithcompanion.hatch." + kind + (out ? ".out" : ".in")).withStyle(ChatFormatting.GRAY));
            tip.add(Component.translatable("sithcompanion.hatch.most", number(most), name()).withStyle(ChatFormatting.AQUA));
        }

        private static String number(long n) {
            return String.format(Locale.ROOT, "%,d", n);
        }

        @Override
        public boolean hasAnalogOutputSignal(BlockState s) {
            return true;
        }

        @Override
        public int getAnalogOutputSignal(BlockState s, Level level, BlockPos p) {
            return level.getBlockEntity(p) instanceof Tank t ? (int) Math.ceil(15.0 * t.held() / t.most()) : 0;
        }
    }

    private static final class Mana extends BlockEntity implements ManaPool, SparkAttachable, Tank {
        private final boolean out;
        private final int most;
        private final LazyOptional<Mana> self = LazyOptional.of(() -> this);
        private int mana;

        private Mana(BlockEntityType<?> type, BlockPos p, BlockState s, boolean out, int most) {
            super(type, p, s);
            this.out = out;
            this.most = most;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
            return c == BotaniaForgeCapabilities.MANA_RECEIVER || c == BotaniaForgeCapabilities.SPARK_ATTACHABLE ? self.cast() : super.getCapability(c, side);
        }

        @Override
        public void invalidateCaps() {
            super.invalidateCaps();
            self.invalidate();
        }

        @Override
        public Level getManaReceiverLevel() {
            return level;
        }

        @Override
        public BlockPos getManaReceiverPos() {
            return worldPosition;
        }

        @Override
        public int getCurrentMana() {
            return mana;
        }

        @Override
        public boolean isFull() {
            return out || mana >= most;
        }

        @Override
        public void receiveMana(int n) {
            if (n > 0 && out) return; // only the machine fills this one
            change(n);
        }

        @Override
        public void change(int n) {
            int now = (int) Math.max(0, Math.min((long) mana + n, most));
            if (now == mana) return;
            mana = now;
            setChanged();
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            return !out;
        }

        @Override
        public boolean isOutputtingPower() {
            return out;
        }

        @Override
        public int getMaxMana() {
            return most;
        }

        @Override
        public Optional<DyeColor> getColor() {
            return Optional.empty();
        }

        @Override
        public void setColor(Optional<DyeColor> c) {}

        @Override
        public boolean canAttachSpark(ItemStack s) {
            return true;
        }

        @Override
        public int getAvailableSpaceForMana() {
            return out ? 0 : most - mana;
        }

        @Override
        public ManaSpark getAttachedSpark() {
            List<Entity> l = level.getEntitiesOfClass(Entity.class, new AABB(worldPosition.above()), e -> e instanceof ManaSpark);
            return l.size() == 1 ? (ManaSpark) l.get(0) : null;
        }

        @Override
        public boolean areIncomingTranfersDone() {
            return false;
        }

        @Override
        public String kind() {
            return "mana";
        }

        @Override
        public boolean output() {
            return out;
        }

        @Override
        public long held() {
            return mana;
        }

        @Override
        public long most() {
            return most;
        }

        @Override
        public void load(CompoundTag t) {
            super.load(t);
            mana = t.getInt("mana");
        }

        @Override
        protected void saveAdditional(CompoundTag t) {
            super.saveAdditional(t);
            t.putInt("mana", mana);
        }
    }

    private static final class Source extends SourceJarTile implements Tank {
        private final boolean out;
        private final int most;

        private Source(BlockEntityType<? extends SourceJarTile> type, BlockPos p, BlockState s, boolean out, int most) {
            super(type, p, s);
            this.out = out;
            this.most = most;
        }

        @Override
        public int getMaxSource() {
            return most;
        }

        @Override
        public boolean canAcceptSource() {
            return !out && super.canAcceptSource();
        }

        @Override
        public boolean canAcceptSource(int n) {
            return !out && super.canAcceptSource(n);
        }

        /** Relays ask only for the room that is left. */
        @Override
        public int addSource(int n) {
            return out && n > 0 ? getSource() : super.addSource(n);
        }

        @Override
        public void change(int n) {
            setSource((int) Math.max(0, Math.min((long) getSource() + n, most)));
            setChanged();
        }

        @Override
        public String kind() {
            return "source";
        }

        @Override
        public boolean output() {
            return out;
        }

        @Override
        public long held() {
            return getSource();
        }

        @Override
        public long most() {
            return most;
        }
    }

    private Hatches() {}
}
