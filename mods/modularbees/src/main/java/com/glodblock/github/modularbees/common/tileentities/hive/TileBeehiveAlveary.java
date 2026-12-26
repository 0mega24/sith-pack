package com.glodblock.github.modularbees.common.tileentities.hive;

import com.glodblock.github.glodium.util.GlodUtil;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.caps.ItemHandlerHost;
import com.glodblock.github.modularbees.common.inventory.MBItemInventory;
import com.glodblock.github.modularbees.util.GameUtil;
import com.glodblock.github.modularbees.util.ServerTickTile;
import com.glodblock.github.modularbees.util.TryResult;
import com.glodblock.github.modularbees.xmod.mek.CardboxWrap;
import cy.jdkdigital.productivebees.common.entity.bee.SolitaryBee;
import cy.jdkdigital.productivebees.common.item.BeeCage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class TileBeehiveAlveary extends TileBeehivePart implements ServerTickTile, ItemHandlerHost, CardboxWrap {

    public static int MAX_BEES = 5;
    private static final int MIN_TICKS_IN_HIVE = 600;
    protected final List<AlvearyBee> bees = new ArrayList<>();
    protected final MBItemInventory cageIn = new MBItemInventory(this, 1, BeeCage::isFilled).setSlotLimit(1);
    protected final MBItemInventory cageOut = new MBItemInventory(this, 1, this::isEmptyCage).setSlotLimit(1);
    private final IItemHandler exposed = new CombinedInvWrapper(this.cageIn, this.cageOut);
    private boolean wrap = false;

    public TileBeehiveAlveary(BlockPos pos, BlockState state) {
        super(GlodUtil.getTileType(TileBeehiveAlveary.class, TileBeehiveAlveary::new, MBSingletons.MODULAR_ALVEARY), pos, state);
    }

    public boolean isEmptyCage(ItemStack stack) {
        return stack.getItem() instanceof BeeCage && !BeeCage.isFilled(stack);
    }

    public void collectBees(Consumer<AlvearyBee> collector) {
        this.bees.forEach(collector);
    }

    public List<AlvearyBee> getBees() {
        return this.bees;
    }

    @Nullable
    public AlvearyBee getBee(int x) {
        if (x >= this.bees.size()) {
            return null;
        }
        return this.bees.get(x);
    }

    public void setBees(List<AlvearyBee> bees) {
        this.bees.clear();
        this.bees.addAll(bees);
        this.markDirty();
    }

    public void loadBees(List<AlvearyBee> loaded) {
        this.bees.clear();
        this.bees.addAll(loaded);
        this.notifyCore();
    }

    public boolean hasRoom() {
        return this.bees.size() < MAX_BEES;
    }

    public void addBee(Level world, Bee bee) {
        bee.stopRiding();
        bee.ejectPassengers();
        world.playSound(null, this.getBlockPos(), SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0F, 1.0F);
        this.bees.add(AlvearyBee.of(bee));
        bee.discard();
        this.markDirty();
    }

    @Override
    public void saveTag(CompoundTag data) {
        super.saveTag(data);
        var list = new ListTag();
        for (var bee : this.bees) {
            var tag = new CompoundTag();
            var beeData = bee.getBeeData();
            tag.put("entity_data", beeData.entityData.copy());
            tag.putInt("ticks_in_hive", beeData.ticksInHive);
            tag.putInt("min_ticks_in_hive", beeData.minOccupationTicks);
            list.add(tag);
        }
        data.put("bees", list);
        data.put("cageIn", this.cageIn.serializeNBT());
        data.put("cageOut", this.cageOut.serializeNBT());
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);
        var list = data.getList("bees", Tag.TAG_COMPOUND);
        var loaded = new ArrayList<AlvearyBee>(list.size());
        for (int i = 0; i < list.size(); i++) {
            var tag = list.getCompound(i);
            loaded.add(new AlvearyBee(new BeehiveBlockEntity.BeeData(
                    tag.getCompound("entity_data"), tag.getInt("ticks_in_hive"), tag.getInt("min_ticks_in_hive")), false));
        }
        this.loadBees(loaded);
        this.cageIn.deserializeNBT(data.getCompound("cageIn"));
        this.cageOut.deserializeNBT(data.getCompound("cageOut"));
    }

    @Override
    public MBItemInventory getHandlerByName(String name) {
        return switch (name) {
            case "in" -> this.cageIn;
            case "out" -> this.cageOut;
            default -> null;
        };
    }

    @Override
    public void tickServer(Level world, BlockState state) {
        var in = this.cageIn.getStackInSlot(0);
        var out = this.cageOut.getStackInSlot(0);
        if (in.isEmpty() && out.isEmpty()) {
            return;
        }
        if (BeeCage.isFilled(in)) {
            if (this.hasRoom()) {
                var bee = BeeCage.getEntityFromStack(in, world, true);
                if (bee != null && !(bee instanceof SolitaryBee) && bee.getAge() >= 0) {
                    this.addBee(world, bee);
                    var empty = GameUtil.emptyCage(in);
                    // Move the emptied cage to the hive output so the next bee can go in; keep it here if full
                    if (!empty.isEmpty() && this.isActive() && this.core instanceof TileModularBeehive hive) {
                        empty = hive.insertOutput(empty, false);
                    }
                    this.cageIn.setStackInSlot(0, empty);
                    this.notifyCore();
                }
            }
        }
        if (this.isEmptyCage(out)) {
            if (!this.bees.isEmpty()) {
                var entity = this.bees.get(this.bees.size() - 1).createEntity(world, this.getBlockPos());
                if (entity instanceof Bee bee) {
                    bee.hivePos = this.getBlockPos();
                    BeeCage.captureEntity(bee, out);
                    this.bees.remove(this.bees.size() - 1);
                    this.cageOut.setStackInSlot(0, out);
                    this.markDirty();
                    this.notifyCore();
                }
            }
        }
    }

    public void notifyCore() {
        if (this.isActive() && this.core instanceof TileModularBeehive hive) {
            hive.onBeeChange();
        }
    }

    public void relink() {
        if (this.isActive() && this.core instanceof TileModularBeehive hive) {
            var table = hive.getBeeTable();
            for (var bee : table.getData()) {
                if (bee.needLookup()) {
                    table.link(bee);
                }
            }
        }
    }

    @Override
    public IItemHandler getItemInventory() {
        return this.exposed;
    }

    @Override
    public void addInventoryDrops(Level world, @NotNull BlockPos pos, List<ItemStack> drops) {
        if (this.wrap) {
            return;
        }
        drops.addAll(this.cageIn.toList());
        drops.addAll(this.cageOut.toList());
        var releasePos = this.getBlockPos();
        for (var dir : Direction.values()) {
            var checkPos = pos.relative(dir);
            if (world.getBlockState(checkPos).getCollisionShape(world, checkPos).isEmpty()) {
                releasePos = checkPos;
                break;
            }
        }
        for (var data : this.bees) {
            var entity = data.createEntity(world, releasePos);
            if (entity != null) {
                entity.setPos(releasePos.getCenter());
                world.addFreshEntity(entity);
            }
        }
    }

    @Override
    public void onWrap() {
        this.wrap = true;
    }

    public static class AlvearyBee {

        private static final TryResult FAIL = TryResult.fail(Component.translatable("modularbees.gui.modular_beehive_alveary.no_food").withStyle(ChatFormatting.RED));
        // Same list as vanilla BeehiveBlockEntity (private there): per-entity state that must not be stored.
        private static final List<String> IGNORED_BEE_TAGS = List.of(
                "Air", "ArmorDropChances", "ArmorItems", "Brain", "CanPickUpLoot", "DeathTime", "FallDistance",
                "FallFlying", "Fire", "HandDropChances", "HandItems", "HurtByTimestamp", "HurtTime", "LeftHanded",
                "Motion", "NoGravity", "OnGround", "PortalCooldown", "Pos", "Rotation", "CannotEnterHiveTicks",
                "TicksSincePollination", "CropsGrownSincePollination", "HivePos", "Passengers", "Leash", "UUID"
        );
        private final BeehiveBlockEntity.BeeData bee;
        private TryResult linkStatus = FAIL;

        public AlvearyBee(BeehiveBlockEntity.BeeData bee) {
            this.bee = bee;
        }

        public AlvearyBee(BeehiveBlockEntity.BeeData bee, boolean link) {
            this(bee);
            this.linkStatus = link ? TryResult.SUCCESS : FAIL;
        }

        public static AlvearyBee of(Bee bee) {
            var tag = new CompoundTag();
            bee.save(tag);
            IGNORED_BEE_TAGS.forEach(tag::remove);
            return new AlvearyBee(new BeehiveBlockEntity.BeeData(tag, 0, MIN_TICKS_IN_HIVE));
        }

        public BeehiveBlockEntity.BeeData getBeeData() {
            return this.bee;
        }

        @Nullable
        public Entity createEntity(Level world, BlockPos pos) {
            var entity = EntityType.loadEntityRecursive(this.bee.entityData.copy(), world, e -> e);
            if (entity != null && entity.getType().is(EntityTypeTags.BEEHIVE_INHABITORS)) {
                entity.setNoGravity(true);
                if (entity instanceof Bee b) {
                    b.hivePos = pos;
                }
                return entity;
            }
            return null;
        }

        public void updateLink(boolean success) {
            if (success) {
                this.linkStatus = TryResult.SUCCESS;
            } else {
                this.linkStatus = FAIL;
            }
        }

        public TryResult getLinkStatus() {
            return this.linkStatus;
        }

        public boolean getLink() {
            return this.linkStatus.ok();
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (obj.getClass() ==  AlvearyBee.class) {
                AlvearyBee other = (AlvearyBee) obj;
                return Objects.equals(this.bee.entityData, other.bee.entityData);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(this.bee.entityData);
        }

        @Override
        public String toString() {
            return "AlvearyBee[" + "bee=" + this.bee.entityData + ",status=" + this.linkStatus + ']';
        }

    }

}
