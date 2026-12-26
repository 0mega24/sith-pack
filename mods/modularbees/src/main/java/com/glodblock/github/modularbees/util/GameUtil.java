package com.glodblock.github.modularbees.util;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveAlveary;
import cy.jdkdigital.productivebees.init.ModItems;
import it.unimi.dsi.fastutil.Hash;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class GameUtil {

    public static final DecimalFormat NUMBER_F = new DecimalFormat("#,###.##");
    // Network format of one bee: entity NBT, ticks in hive, min occupation ticks, link flag
    public static final DirtyFieldMap.FieldCodec<List<TileBeehiveAlveary.AlvearyBee>> BEES_CODEC = new DirtyFieldMap.FieldCodec<>() {
        @Override
        public void encode(FriendlyByteBuf buf, List<TileBeehiveAlveary.AlvearyBee> list) {
            buf.writeInt(list.size());
            for (var bee : list) {
                var data = bee.getBeeData();
                buf.writeNbt(data.entityData);
                buf.writeInt(data.ticksInHive);
                buf.writeInt(data.minOccupationTicks);
                buf.writeBoolean(bee.getLink());
            }
        }

        @Override
        public List<TileBeehiveAlveary.AlvearyBee> decode(FriendlyByteBuf buf) {
            List<TileBeehiveAlveary.AlvearyBee> list = new ArrayList<>();
            int size = buf.readInt();
            for (int i = 0; i < size; i ++) {
                var data = new BeehiveBlockEntity.BeeData(buf.readNbt(), buf.readInt(), buf.readInt());
                list.add(new TileBeehiveAlveary.AlvearyBee(data, buf.readBoolean()));
            }
            return list;
        }
    };
    public static final Hash.Strategy<ItemStack> ITEM_HASH = new Hash.Strategy<>() {
        @Override
        public int hashCode(@Nullable ItemStack stack) {
            if (stack == null) {
                return 0;
            }
            var tag = stack.getTag();
            return 31 * stack.getItem().hashCode() + (tag == null ? 0 : tag.hashCode());
        }

        @Override
        public boolean equals(@Nullable ItemStack s1, @Nullable ItemStack s2) {
            if (s1 == s2) {
                return true;
            }
            if (s1 == null || s2 == null) {
                return false;
            }
            return ItemStack.isSameItemSameTags(s1, s2);
        }
    };

    public static void spawnDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        if (!level.isClientSide()) {
            for (var i : drops) {
                if (!i.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), i);
                }
            }
        }
    }

    public static BlockState getBlockFromItem(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem bi) {
            return bi.getBlock().defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }

    public static FluidStack getFluidFromItem(ItemStack stack) {
        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).map(tank -> {
            for (int x = 0; x < tank.getTanks(); x ++) {
                if (!tank.getFluidInTank(x).isEmpty()) {
                    return tank.getFluidInTank(x);
                }
            }
            return FluidStack.EMPTY;
        }).orElse(FluidStack.EMPTY);
    }

    // Unlike vanilla's byte "Count", the count is an int: stacks in big inventories exceed 127
    public static CompoundTag saveItem(ItemStack stack) {
        var tag = new CompoundTag();
        tag.putString("id", String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem())));
        tag.putInt("count", stack.getCount());
        if (stack.getTag() != null) {
            tag.put("tag", stack.getTag().copy());
        }
        return tag;
    }

    public static ItemStack loadItem(CompoundTag tag) {
        var item = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(tag.getString("id")));
        if (item == null || item == Items.AIR) {
            ModularBees.LOGGER.error("Tried to load invalid item: '{}'", tag);
            return ItemStack.EMPTY;
        }
        var stack = new ItemStack(item, tag.contains("count") ? tag.getInt("count") : 1);
        if (tag.contains("tag")) {
            stack.setTag(tag.getCompound("tag").copy());
        }
        return stack;
    }

    public static ListTag saveItemList(List<ItemStack> items) {
        var tag = new ListTag();
        for (var stack : items) {
            if (!stack.isEmpty()) {
                tag.add(saveItem(stack));
            }
        }
        return tag;
    }

    public static void loadItemList(ListTag tag, List<ItemStack> list) {
        list.clear();
        for (var stack : tag) {
            var item = loadItem((CompoundTag) stack);
            if (!item.isEmpty()) {
                list.add(item);
            }
        }
    }

    public static ListTag saveFluidList(List<FluidStack> fluids) {
        var tag = new ListTag();
        for (var stack : fluids) {
            if (!stack.isEmpty()) {
                tag.add(stack.writeToNBT(new CompoundTag()));
            }
        }
        return tag;
    }

    public static void loadFluidList(ListTag tag, List<FluidStack> list) {
        list.clear();
        for (var stack : tag) {
            var fluid = FluidStack.loadFluidStackFromNBT((CompoundTag) stack);
            if (!fluid.isEmpty()) {
                list.add(fluid);
            }
        }
    }

    public static String readableCount(int count) {
        if (count < 1000) {
            return Integer.toString(count);
        }
        if (count < 10_000) {
            float k = count / 1000f;
            return String.format("%.1f", k) + "k";
        }
        int k = count / 1000;
        return k + "k";
    }

    public static ItemStack emptyCage(ItemStack cage) {
        if (cage.getItem() == ModItems.STURDY_BEE_CAGE.get()) {
            return new ItemStack(ModItems.STURDY_BEE_CAGE.get());
        } else {
            return ItemStack.EMPTY;
        }
    }

    public static boolean fastDamage(ItemStack stack, int damage) {
        if (stack.isDamageableItem()) {
            var dmg = stack.getDamageValue() + damage;
            if (dmg >= stack.getMaxDamage()) {
                return true;
            } else {
                stack.setDamageValue(dmg);
            }
        }
        return false;
    }

    @SafeVarargs
    public static <T> T coalesce(T... values) {
        for (var value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

}
