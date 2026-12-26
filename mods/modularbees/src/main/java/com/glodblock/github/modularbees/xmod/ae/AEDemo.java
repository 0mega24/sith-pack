package com.glodblock.github.modularbees.xmod.ae;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.orientation.IOrientationStrategy;
import appeng.api.parts.PartHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.StorageCells;
import appeng.api.util.AEColor;
import appeng.blockentity.storage.ChestBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.blocks.base.BlockMBBase;
import com.glodblock.github.modularbees.common.demo.DemoBuilder;
import com.glodblock.github.modularbees.xmod.ae.tileentities.TileMECentrifugeImport;
import com.glodblock.github.modularbees.xmod.ae.tileentities.TileMEHiveImport;
import cy.jdkdigital.productivebees.common.item.BeeCage;
import cy.jdkdigital.productivebees.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * The AE2 part of the demo: the four ME hatches and a small ME network next to them. Positions are (depth, lateral,
 * height) as in {@link DemoBuilder}. The hatches sit on the back faces at height 2 and face away from the cores; one
 * cable line behind them (depth 3, height 2) joins them to a creative energy cell and an ME Chest. Four devices need no
 * controller, because a glass cable carries 8 channels.
 */
public final class AEDemo {

    private static final int CELL_LATERAL = 2;
    private static final int CHEST_LATERAL = 3;

    private AEDemo() {
    }

    private static List<ItemStack> hiveStock() {
        return List.of(new ItemStack(ModItems.BEE_CAGE.get(), 16), new ItemStack(Items.POPPY, 64), new ItemStack(Items.DANDELION, 64),
                new ItemStack(Items.OXEYE_DAISY, 64), new ItemStack(ModItems.HONEY_TREAT.get(), 64), new ItemStack(MBSingletons.HONEY_JELLY, 64),
                new ItemStack(MBSingletons.ELECTRODE_IRON, 4));
    }

    private static ItemStack combStock() {
        return new ItemStack(ModItems.SUGARBAG_HONEYCOMB.get(), 64);
    }

    public static List<Block> hatches() {
        return List.of(AEXSingletons.ME_BEEHIVE_EXPORT, AEXSingletons.ME_BEEHIVE_IMPORT,
                AEXSingletons.ME_CENTRIFUGE_EXPORT, AEXSingletons.ME_CENTRIFUGE_IMPORT);
    }

    // The max hive lives on soul treats and netherite electrodes only.
    private static List<ItemStack> maxStock() {
        return List.of(new ItemStack(MBSingletons.SOUL_TREAT, 4096), new ItemStack(MBSingletons.ELECTRODE_NETHERITE, 64));
    }

    private static BlockPos pos(BlockPos origin, Direction dir, int depth, int lateral, int height) {
        return DemoBuilder.pos(origin, dir, depth, lateral, height);
    }

    /** Replaces four plain structure blocks, so call it before the cores form. */
    public static void placeHatches(ServerLevel level, BlockPos origin, Direction dir, int centrifugeLateral) {
        hatch(level, pos(origin, dir, 2, -1, 2), AEXSingletons.ME_BEEHIVE_EXPORT, dir);
        hatch(level, pos(origin, dir, 2, 1, 2), AEXSingletons.ME_BEEHIVE_IMPORT, dir);
        hatch(level, pos(origin, dir, 2, centrifugeLateral - 1, 2), AEXSingletons.ME_CENTRIFUGE_EXPORT, dir);
        hatch(level, pos(origin, dir, 2, centrifugeLateral + 1, 2), AEXSingletons.ME_CENTRIFUGE_IMPORT, dir);
    }

    private static void hatch(ServerLevel level, BlockPos at, Block block, Direction facing) {
        var rotor = ((BlockMBBase) block).getRotorStrategy();
        level.setBlock(at, block.defaultBlockState().setValue(rotor.property(), facing), 3);
    }

    /** Builds the network, fills the import configs and stocks the cell. Returns the ME Chest position. */
    public static BlockPos buildNetwork(ServerLevel level, BlockPos origin, Direction dir, int centrifugeLateral) {
        var chestPos = layNetwork(level, origin, dir, -1, centrifugeLateral + 1, 2);
        var hiveImport = (TileMEHiveImport) level.getBlockEntity(pos(origin, dir, 2, 1, 2));
        var stock = hiveStock();
        for (int i = 0; i < stock.size(); i++) {
            hiveImport.getConfig().setStackInSlot(i, stock.get(i).copyWithCount(1));
        }
        var centrifugeImport = (TileMECentrifugeImport) level.getBlockEntity(pos(origin, dir, 2, centrifugeLateral + 1, 2));
        centrifugeImport.getConfig().setStackInSlot(0, combStock().copyWithCount(1));
        stockCell(level, chestPos, List.of(stock, List.of(combStock())));
        return chestPos;
    }

    /** The max hive: import and export hatches on the back face at (2, 0, 1) and (2, 1, 1). Call before the core forms. */
    public static BlockPos buildMaxNetwork(ServerLevel level, BlockPos origin, Direction dir) {
        hatch(level, pos(origin, dir, 2, 0, 1), AEXSingletons.ME_BEEHIVE_EXPORT, dir);
        hatch(level, pos(origin, dir, 2, 1, 1), AEXSingletons.ME_BEEHIVE_IMPORT, dir);
        var chestPos = layNetwork(level, origin, dir, 0, 1, 1);
        var hiveImport = (TileMEHiveImport) level.getBlockEntity(pos(origin, dir, 2, 1, 1));
        var stock = maxStock();
        for (int i = 0; i < stock.size(); i++) {
            hiveImport.getConfig().setStackInSlot(i, stock.get(i).copyWithCount(1));
        }
        stockCell(level, chestPos, List.of(stock));
        return chestPos;
    }

    // Glass cable from lateral lo to hi behind the hatches at the given height, then a creative energy cell and the chest.
    private static BlockPos layNetwork(ServerLevel level, BlockPos origin, Direction dir, int lo, int hi, int height) {
        var cable = AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT);
        for (int l = lo; l <= hi; l++) {
            if (l != CELL_LATERAL && l != CHEST_LATERAL) {
                PartHelper.setPart(level, pos(origin, dir, 3, l, height), null, null, cable);
            }
        }
        level.setBlock(pos(origin, dir, 3, CELL_LATERAL, height), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState(), 3);
        var chestPos = pos(origin, dir, 3, CHEST_LATERAL, height);
        var chestState = AEBlocks.CHEST.block().defaultBlockState();
        // The terminal face looks at the player.
        chestState = IOrientationStrategy.get(chestState).setOrientation(chestState, dir.getOpposite(), Direction.UP);
        level.setBlock(chestPos, chestState, 3);
        return chestPos;
    }

    // Fill the cell before it goes into the chest, so no powered network is needed for the insert.
    private static void stockCell(ServerLevel level, BlockPos chestPos, List<List<ItemStack>> stacks) {
        var cell = new ItemStack(AEItems.ITEM_CELL_64K.asItem());
        var inv = StorageCells.getCellInventory(cell, null);
        for (var s : stacks.stream().flatMap(List::stream).toList()) {
            inv.insert(AEItemKey.of(s), s.getCount(), Actionable.MODULATE, IActionSource.empty());
        }
        inv.persist();
        ((ChestBlockEntity) level.getBlockEntity(chestPos)).setCell(cell);
    }

    /** True when the cell holds something the hatches brought in: a filled cage or an item that was not stocked. */
    public static boolean cellHoldsOutput(ServerLevel level, BlockPos chest) {
        var stocked = new ArrayList<>(hiveStock().stream().map(ItemStack::getItem).toList());
        stocked.add(combStock().getItem());
        return holdsOutput(level, chest, stocked);
    }

    /** Same for the max hive: anything but soul treats and electrodes. */
    public static boolean maxCellHoldsOutput(ServerLevel level, BlockPos chest) {
        return holdsOutput(level, chest, maxStock().stream().map(ItemStack::getItem).toList());
    }

    private static boolean holdsOutput(ServerLevel level, BlockPos chest, List<Item> stocked) {
        if (!(level.getBlockEntity(chest) instanceof ChestBlockEntity be)) {
            return false;
        }
        var inv = StorageCells.getCellInventory(be.getCell(), null);
        var counter = new KeyCounter();
        inv.getAvailableStacks(counter);
        for (var entry : counter) {
            if (entry.getKey() instanceof AEItemKey key && (BeeCage.isFilled(key.toStack()) || !stocked.contains(key.getItem()))) {
                return true;
            }
        }
        return false;
    }

    public static void chat(ServerPlayer player) {
        for (var hatch : hatches()) {
            player.sendSystemMessage(Component.translatable("modularbees.demo.line", hatch.getName(),
                    Component.translatable("modularbees.demo." + ForgeRegistries.BLOCKS.getKey(hatch).getPath())));
        }
        player.sendSystemMessage(Component.translatable("modularbees.demo.me_open"));
    }

}
