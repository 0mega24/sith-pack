package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBConfig;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.blocks.hive.Hive;
import com.glodblock.github.modularbees.common.caps.FluidHandlerHost;
import com.glodblock.github.modularbees.common.caps.ItemHandlerHost;
import com.glodblock.github.modularbees.common.inventory.IO;
import com.glodblock.github.modularbees.common.inventory.MBBigItemInventory;
import com.glodblock.github.modularbees.common.inventory.MBFluidInventory;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.common.inventory.SlotListener;
import com.glodblock.github.modularbees.common.tileentities.base.TileMBModularComponent;
import com.glodblock.github.modularbees.common.tileentities.base.TileMBModularCore;
import com.glodblock.github.modularbees.common.tileentities.base.UpgradeRack;
import com.glodblock.github.modularbees.util.BeeTable;
import com.glodblock.github.modularbees.common.items.ItemFrame;
import com.glodblock.github.modularbees.util.FrameEffects;
import com.glodblock.github.modularbees.util.GameConstants;
import com.glodblock.github.modularbees.util.GameUtil;
import com.glodblock.github.modularbees.util.StackCacheMap;
import com.glodblock.github.modularbees.util.TryResult;
import com.glodblock.github.modularbees.util.UpgradeMath;
import com.glodblock.github.modularbees.xmod.ae.expose.MEExportAction;
import cy.jdkdigital.productivebees.ProductiveBeesConfig;
import cy.jdkdigital.productivebees.init.ModFluids;
import cy.jdkdigital.productivebees.init.ModItems;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class TileModularBeehive extends TileMBModularCore implements ItemHandlerHost, FluidHandlerHost, SlotListener {

    // Follow villain hive behavior
    private static final int WAITING_TICKS_FULL = ProductiveBeesConfig.GENERAL.timeInHive.get() + 450;
    private static final int WAITING_TICKS_HALF = ProductiveBeesConfig.GENERAL.timeInHive.get() / 2 + 450;
    @Nullable
    private ObjectSet<BlockPos> allPos;
    @Nullable
    private ObjectSet<ChunkPos> allChunk;
    public static final Set<Item> ACCEPT_UPGRADES = Set.of(
            ModItems.UPGRADE_TIME.get(), ModItems.UPGRADE_COMB_BLOCK.get(), ModItems.UPGRADE_PRODUCTIVITY.get(),
            ModItems.UPGRADE_PRODUCTIVITY_2.get(), ModItems.UPGRADE_PRODUCTIVITY_3.get(), ModItems.UPGRADE_PRODUCTIVITY_4.get(),
            ModItems.UPGRADE_BEE_SAMPLER.get(), MBSingletons.UPGRADE_TIME_2
    );
    protected final MBBigItemInventory outputs = (MBBigItemInventory) new MBBigItemInventory(this, 18).outputOnly();
    protected final MBItemInventory upgrade = new MBItemInventory(this, 4, s -> ACCEPT_UPGRADES.contains(s.getItem())).setSlotLimit(1);
    protected final MBItemInventory bottle = new MBItemInventory(this, 2, MBItemInventory.ItemFilter.of(Items.GLASS_BOTTLE)).setIO(0, IO.IN).setIO(1, IO.OUT);
    protected final MBFluidInventory honey = new MBFluidInventory(this, 8 * GameConstants.BUCKET).outputOnly();
    private final IItemHandler exposed = new CombinedInvWrapper(this.outputs, this.bottle);
    private final BeeTable table = new BeeTable(this, this::lookup);
    private float process = 0;
    private float tickSpeed = 1;
    private final List<ItemStack> sending = new ArrayList<>();
    private boolean stuck = false;
    private boolean blockMode = false;
    private float upgradeMultiplier = 1;
    // Cached: the overclocker and treater read them every tick / cycle.
    private double wearMultiplier = 1;
    private double powerMultiplier = 1;
    private double foodMultiplier = 1;
    private float geneDropChance = 0;
    private int waitingTicks = WAITING_TICKS_FULL;

    public TileModularBeehive(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileModularBeehive.class, TileModularBeehive::new, MBSingletons.MODULAR_BEEHIVE_CORE), pos, state);
    }

    public BeeTable getBeeTable() {
        return table;
    }

    @Override
    protected void logicTick(@NotNull Level world, BlockState state, List<TileMBModularComponent> components) {
        if (this.isLoaded()) {
            this.fillBottle();
            // No Bees
            if (this.table.getBeeCount() <= 0) {
                return;
            }
            float overclock = 1;
            var meExports = this.getComponents(MEExportAction.class);
            if (!this.stuck) {
                for (var component : components) {
                    if (component instanceof TileBeehiveOverclocker overclocker) {
                        overclock += overclocker.getBoostAndConsume(this.table.getBeeCount());
                    }
                }
                overclock = Math.max(1, overclock);
                this.addTick(overclock);
            }
            if (!this.sending.isEmpty() && !this.stuck) {
                for (var component : meExports) {
                    component.sendToMENetwork(this.sending);
                    this.sending.removeIf(ItemStack::isEmpty);
                }
                for (int i = 0; i < this.sending.size(); ++i) {
                    var stack = this.sending.get(i).copy();
                    for (int x = 0; x < this.outputs.getSlots(); ++x) {
                        if (stack.isEmpty()) {
                            break;
                        }
                        stack = this.outputs.forceInsertItem(x, stack.copy(), false);
                    }
                    this.sending.set(i, stack);
                }
                this.sending.removeIf(ItemStack::isEmpty);
                if (!this.sending.isEmpty()) {
                    this.stuck = true;
                }
                this.markDirty();
            }
            if (this.sending.isEmpty()) {
                if (this.process >= this.waitingTicks) {
                    this.process = 0;
                    this.waitingTicks = WAITING_TICKS_HALF;
                    var outputs = new StackCacheMap(world.getRandom());
                    var frames = this.collectFrames(components);
                    this.table.collectOutput(world, outputs::add, frames);
                    if (this.geneDropChance > 0) {
                        this.table.collectGene(world, this.geneDropChance, this.sending::add);
                    }
                    float treaterMultiplier = 1;
                    int working = this.table.getWorkingBee();
                    TileBeehiveDragon dragonHive = null;
                    for (var component : components) {
                        if (component instanceof TileBeehiveTreater treater) {
                            treaterMultiplier += treater.getBoostAndConsume(working);
                        } else if (dragonHive == null && component instanceof TileBeehiveDragon dragon) {
                            dragonHive = dragon;
                        }
                    }
                    treaterMultiplier = Math.max(1, treaterMultiplier);
                    this.sending.addAll(outputs.getItems(this.blockMode, this.upgradeMultiplier * treaterMultiplier * (float) frames.combs()));
                    var honeyAmt = world.getRandom().nextInt(working / 2, working + 1) * MBConfig.HONEY_PRODUCE_BASE.get();
                    honeyAmt = (int) (honeyAmt * frames.honey());
                    if (honeyAmt > 0) {
                        this.honey.forceFill(new FluidStack(ModFluids.HONEY.get(), honeyAmt), IFluidHandler.FluidAction.EXECUTE);
                    }
                    if (dragonHive != null && this.table.getDragonBee() > 0) {
                        dragonHive.addDragonBreath(this.table.getDragonBee(), world);
                    }
                    this.markDirty();
                }
            }
        }
    }

    private FrameEffects collectFrames(List<TileMBModularComponent> components) {
        var counts = new int[ItemFrame.Kind.values().length];
        var housings = new ArrayList<TileBeehiveFrameHousing>();
        for (var component : components) {
            if (component instanceof TileBeehiveFrameHousing housing) {
                housing.countFrames(counts);
                housings.add(housing);
            }
        }
        housings.forEach(TileBeehiveFrameHousing::wearFrames);
        return FrameEffects.of(counts[ItemFrame.Kind.HONEY.ordinal()], counts[ItemFrame.Kind.RESILIENT.ordinal()], counts[ItemFrame.Kind.MUTATION.ordinal()],
                MBConfig.FRAME_HONEY_COMB_MULTIPLIER.get(), MBConfig.FRAME_HONEY_MULTIPLIER.get(),
                MBConfig.FRAME_RESILIENT_UNBOUND.get(), MBConfig.FRAME_MUTATION_CHANCE.get());
    }

    public void addOutput(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.sending.add(stack);
            this.markDirty();
        }
    }

    /** Puts a stack into the output inventory (same place as combs). Returns what did not fit. */
    public ItemStack insertOutput(ItemStack stack, boolean simulate) {
        for (int i = 0; i < this.outputs.getSlots() && !stack.isEmpty(); i++) {
            stack = this.outputs.forceInsertItem(i, stack, simulate);
        }
        return stack;
    }

    public void fillBottle() {
        if (this.honey.getFluidAmount() >= GameConstants.BOTTLE && this.bottle.getStackInSlot(0).getItem() == Items.GLASS_BOTTLE) {
            var left = this.bottle.forceInsertItem(1,  new ItemStack(Items.HONEY_BOTTLE), false);
            if (left.isEmpty()) {
                this.honey.drain(GameConstants.BOTTLE, IFluidHandler.FluidAction.EXECUTE);
                this.bottle.forceExtractItem(0, 1, false);
            }
        }
    }

    public void addTick(float overclock) {
        this.process += this.tickSpeed * overclock;
    }

    public void onFeederChange(IItemHandler inv, int slot) {
        this.table.feederUpdate(inv, slot);
    }

    public List<TileBeehiveAlveary> getAlvearies() {
        return this.getComponents(TileBeehiveAlveary.class);
    }

    public List<TileBeehiveBreeder> getBreeders() {
        return this.getComponents(TileBeehiveBreeder.class);
    }

    public List<TileBeehiveTreater> getTreaters() {
        return this.getComponents(TileBeehiveTreater.class);
    }

    public List<TileBeehiveOverclocker> getOverclockers() {
        return this.getComponents(TileBeehiveOverclocker.class);
    }

    public void onBeeChange() {
        this.table.clear();
        for (var alveary : this.getComponents(TileBeehiveAlveary.class)) {
            alveary.collectBees(this.table::loadBee);
        }
    }

    private TileBeehiveFeeder.FeedSlot lookup(TileBeehiveAlveary.AlvearyBee data) {
        if (this.getLevel() != null) {
            var entity = data.createEntity(this.getLevel(), this.getBlockPos());
            if (entity instanceof Bee bee) {
                var feeders = new ArrayList<>(this.getComponents(TileBeehiveFeeder.class));
                Collections.shuffle(feeders);
                for (var feeder : feeders) {
                    var result = feeder.checkFlower(bee);
                    if (result.isSuccess()) {
                        data.updateLink(true);
                        return result;
                    }
                }
            }
        }
        data.updateLink(false);
        return TileBeehiveFeeder.FeedSlot.FAIL;
    }

    @NotNull
    public Collection<ChunkPos> getChunks() {
        if (this.allChunk == null) {
            this.allChunk = new ObjectOpenHashSet<>();
            for (var pos : this.getPoses()) {
                this.allChunk.add(new ChunkPos(pos));
            }
        }
        return this.allChunk;
    }

    @NotNull
    public Collection<BlockPos> getPoses() {
        if (this.allPos == null) {
            this.allPos = new ObjectOpenHashSet<>();
            var face = MBSingletons.MODULAR_BEEHIVE_CORE.getFacing(this.getBlockState());
            if (face == null) {
                return this.allPos;
            }
            var corePos = this.getBlockPos();
            for (int y = corePos.getY() - 1; y <= corePos.getY() + 1; y ++) {
                int upperZ, lowerZ, upperX, lowerX;
                if (face.getAxis() == Direction.Axis.X) {
                    upperZ = corePos.getZ() + 1;
                    lowerZ = corePos.getZ() - 1;
                    upperX = corePos.getX() + (-face.getStepX() + 1);
                    lowerX = corePos.getX() - (face.getStepX() + 1);
                } else if (face.getAxis() == Direction.Axis.Z) {
                    upperZ = corePos.getZ() + (-face.getStepZ() + 1);
                    lowerZ = corePos.getZ() - (face.getStepZ() + 1);
                    upperX = corePos.getX() + 1;
                    lowerX = corePos.getX() - 1;
                } else {
                    return this.allPos;
                }
                for (int x = lowerX; x <= upperX; x ++) {
                    for (int z = lowerZ; z <= upperZ; z ++) {
                        this.allPos.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        return this.allPos;
    }

    @Override
    public void onStateChange() {
        this.allChunk = null;
        this.allPos = null;
        this.table.clear();
        this.outputs.setMultiplier(1);
        super.onStateChange();
    }

    @Override
    public boolean isStructurePos(BlockPos pos) {
        // 3x3x3 cube
        var face = MBSingletons.MODULAR_BEEHIVE_CORE.getFacing(this.getBlockState());
        if (face == null) {
            return false;
        }
        return this.getPoses().contains(pos);
    }

    @Override
    public boolean isStructurePos(ChunkPos pos) {
        var face = MBSingletons.MODULAR_BEEHIVE_CORE.getFacing(this.getBlockState());
        if (face == null) {
            return false;
        }
        return this.getChunks().contains(pos);
    }

    @Override
    protected TryResult buildStructure(Consumer<TileMBModularComponent> collector, Level world) {
        var face = MBSingletons.MODULAR_BEEHIVE_CORE.getFacing(this.getBlockState());
        if (face == null) {
            return TryResult.fail("modularbees.chat.data_corrupted");
        }
        var poses = this.getPoses();
        if (poses.isEmpty()) {
            return TryResult.fail("modularbees.chat.data_corrupted");
        }
        int racks = 0;
        for (var pos : poses) {
            if (pos.equals(this.getBlockPos())) {
                continue;
            }
            var te = world.getBlockEntity(pos);
            // Each hive part belongs to one hive core
            if (te instanceof TileMBModularComponent hivePart && !hivePart.isActive()) {
                var block = te.getBlockState().getBlock();
                if (!(block instanceof Hive)) {
                    return TryResult.fail("modularbees.chat.block_invalid", pos, pos.getX(), pos.getY(), pos.getZ());
                }
                if (te instanceof TileBeehiveRack && ++racks > MBConfig.RACK_STRENGTH.get().size()) {
                    return TryResult.fail("modularbees.chat.too_many_racks");
                }
                collector.accept(hivePart);
            } else {
                return TryResult.fail("modularbees.chat.block_invalid", pos, pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return TryResult.SUCCESS;
    }

    @Override
    public void formStructure() {
        super.formStructure();
        if (this.isFormed()) {
            this.onBeeChange();
            var stacker = this.getComponents(TileBeehiveStacker.class).size();
            this.outputs.setMultiplier(stacker * MBConfig.STACKER_MULTIPLIER.get());
            this.updateUpgrade();
            this.updateCostFrames();
        }
    }

    @Override
    public void saveTag(CompoundTag data) {
        super.saveTag(data);
        data.put("outputs", this.outputs.serializeNBT());
        data.put("upgrade", this.upgrade.serializeNBT());
        data.put("bottle", this.bottle.serializeNBT());
        var tank = new CompoundTag();
        this.honey.writeToNBT(tank);
        data.put("honey", tank);
        var tag = GameUtil.saveItemList(this.sending);
        if (!tag.isEmpty()) {
            data.put("sending", tag);
        }
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        this.outputs.deserializeNBT(data.getCompound("outputs"));
        this.upgrade.deserializeNBT(data.getCompound("upgrade"));
        this.bottle.deserializeNBT(data.getCompound("bottle"));
        this.honey.readFromNBT(data.getCompound("honey"));
        if (data.contains("sending")) {
            var tag = data.getList("sending", Tag.TAG_COMPOUND);
            GameUtil.loadItemList(tag, this.sending);
        }
    }

    @Override
    public MBItemInventory getHandlerByName(String name) {
        return switch (name) {
            case "outputs" -> this.outputs;
            case "upgrade" -> this.upgrade;
            case "bottle" -> this.bottle;
            default -> null;
        };
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.updateUpgrade();
    }

    @Override
    public void addInventoryDrops(Level level, @NotNull BlockPos pos, List<ItemStack> drops) {
        drops.addAll(this.outputs.toList());
        drops.addAll(this.upgrade.toList());
        drops.addAll(this.bottle.toList());
    }

    @Override
    public MBFluidInventory getFluidInventory() {
        return this.honey;
    }

    @Override
    public IItemHandler getItemInventory() {
        return this.exposed;
    }

    @Override
    public void onChange(IItemHandler inv, int slot) {
        if (inv == this.upgrade) {
            this.updateUpgrade();
        } else if (inv == this.outputs) {
            this.stuck = false;
        }
    }

    public double getWearMultiplier() {
        return this.wearMultiplier;
    }

    public double getPowerMultiplier() {
        return this.powerMultiplier;
    }

    public double getFoodMultiplier() {
        return this.foodMultiplier;
    }

    /** Called when the structure forms and when a frame housing changes. */
    void updateCostFrames() {
        var counts = new int[ItemFrame.Kind.values().length];
        for (var housing : this.getComponents(TileBeehiveFrameHousing.class)) {
            housing.countFrames(counts);
        }
        this.wearMultiplier = FrameEffects.costMultiplier(counts[ItemFrame.Kind.INSULATED.ordinal()],
                MBConfig.FRAME_INSULATED_WEAR.get(), MBConfig.FRAME_INSULATED_FLOOR.get());
        this.powerMultiplier = FrameEffects.costMultiplier(counts[ItemFrame.Kind.EFFICIENT.ordinal()],
                MBConfig.FRAME_EFFICIENT_POWER.get(), MBConfig.FRAME_EFFICIENT_FLOOR.get());
        this.foodMultiplier = FrameEffects.costMultiplier(counts[ItemFrame.Kind.THRIFTY.ordinal()],
                MBConfig.FRAME_THRIFTY_FOOD.get(), MBConfig.FRAME_THRIFTY_FLOOR.get());
    }

    void updateUpgrade() {
        var racks = UpgradeRack.sorted(this.getComponents(UpgradeRack.class));
        this.blockMode = UpgradeRack.contains(this.upgrade, racks, stack ->
                stack.getItem() == ModItems.UPGRADE_COMB_BLOCK.get() ||
                stack.getItem() == ModItems.UPGRADE_PRODUCTIVITY_4.get());
        double amt = UpgradeRack.weighted(this.upgrade, racks, ModItems.UPGRADE_TIME.get())
                + 2 * UpgradeRack.weighted(this.upgrade, racks, MBSingletons.UPGRADE_TIME_2);
        this.tickSpeed = (float) UpgradeMath.tickSpeed(ProductiveBeesConfig.UPGRADES.timeBonus.get(), amt);
        this.upgradeMultiplier = 1;
        this.upgradeMultiplier += (float) (UpgradeRack.weighted(this.upgrade, racks, ModItems.UPGRADE_PRODUCTIVITY.get()) * ProductiveBeesConfig.UPGRADES.productivityMultiplier.get());
        this.upgradeMultiplier += (float) (UpgradeRack.weighted(this.upgrade, racks, ModItems.UPGRADE_PRODUCTIVITY_2.get()) * ProductiveBeesConfig.UPGRADES.productivityMultiplier2.get());
        this.upgradeMultiplier += (float) (UpgradeRack.weighted(this.upgrade, racks, ModItems.UPGRADE_PRODUCTIVITY_3.get()) * ProductiveBeesConfig.UPGRADES.productivityMultiplier3.get());
        this.upgradeMultiplier += (float) (UpgradeRack.weighted(this.upgrade, racks, ModItems.UPGRADE_PRODUCTIVITY_4.get()) * ProductiveBeesConfig.UPGRADES.productivityMultiplier4.get());
        this.geneDropChance = (float) (UpgradeRack.weighted(this.upgrade, racks, ModItems.UPGRADE_BEE_SAMPLER.get()) * ProductiveBeesConfig.UPGRADES.samplerChance.get());
    }

}
