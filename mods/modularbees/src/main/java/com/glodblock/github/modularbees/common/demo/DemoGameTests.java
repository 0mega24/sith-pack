package com.glodblock.github.modularbees.common.demo;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileCentrifugeLink;
import com.glodblock.github.modularbees.common.tileentities.centrifuge.TileModularCentrifuge;
import com.glodblock.github.modularbees.common.tileentities.hive.TileBeehiveLink;
import com.glodblock.github.modularbees.common.tileentities.hive.TileModularBeehive;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEDemo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ModularBees.MODID)
@PrefixGameTestTemplate(false)
public class DemoGameTests {

    // Hive runs on the demo's own speed upgrades, so 3000 ticks is far above the first output.
    @GameTest(template = "empty", timeoutTicks = 3000)
    public static void demo_structures_form(GameTestHelper helper) {
        var result = DemoBuilder.build(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 3)), Direction.EAST);
        var hive = (TileModularBeehive) helper.getLevel().getBlockEntity(result.hive());
        var centrifuge = (TileModularCentrifuge) helper.getLevel().getBlockEntity(result.centrifuge());
        helper.succeedWhen(() -> {
            helper.assertTrue(hive != null && hive.isFormed(), "hive not formed");
            helper.assertTrue(centrifuge != null && centrifuge.isFormed(), "centrifuge not formed");
            boolean honey = hive.getFluidInventory().getFluidAmount() > 0;
            boolean items = false;
            for (int i = 0; i < hive.getItemInventory().getSlots(); i++) {
                items |= !hive.getItemInventory().getStackInSlot(i).isEmpty();
            }
            helper.assertTrue(honey || items, "hive made no output yet");
        });
    }

    // The ME hatches move hive and centrifuge output into the chest's cell; the hive stocks the cell with inputs only.
    @GameTest(template = "empty", timeoutTicks = 3000)
    public static void demo_me_network(GameTestHelper helper) {
        if (!ModList.get().isLoaded(ModIDs.AE2)) {
            helper.succeed();
            return;
        }
        var result = DemoBuilder.build(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 3)), Direction.EAST);
        helper.succeedWhen(() -> {
            helper.assertTrue(result.meChest() != null, "no ME chest built");
            helper.assertTrue(AEDemo.cellHoldsOutput(helper.getLevel(), result.meChest()), "ME cell holds no output yet");
        });
    }

    // Max hive: 7 alvearies of 5 bees each, one ME import keeps it running; output shows within 400 ticks.
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void demo_max_forms(GameTestHelper helper) {
        var result = DemoMaxBuilder.build(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 3)), Direction.EAST);
        var hive = result.hive() == null ? null : (TileModularBeehive) helper.getLevel().getBlockEntity(result.hive());
        helper.succeedWhen(() -> {
            helper.assertTrue(hive != null && hive.isFormed(), "hive not formed");
            helper.assertTrue(hive.getAlvearies().stream().mapToInt(a -> a.getBees().size()).sum() == 35, "hive has not 35 bees");
            boolean items = false;
            for (int i = 0; i < hive.getItemInventory().getSlots(); i++) {
                items |= !hive.getItemInventory().getStackInSlot(i).isEmpty();
            }
            boolean me = result.meChest() != null && AEDemo.maxCellHoldsOutput(helper.getLevel(), result.meChest());
            helper.assertTrue(items || me, "hive made no output yet");
        });
    }

    // A real right-click goes to the block before the item; the wand must still win on both link blocks.
    @GameTest(template = "empty")
    public static void link_wand_pairs(GameTestHelper helper) {
        var level = helper.getLevel();
        var hivePos = helper.absolutePos(new BlockPos(1, 1, 1));
        var centrifugePos = helper.absolutePos(new BlockPos(3, 1, 1));
        level.setBlockAndUpdate(hivePos, MBSingletons.MODULAR_BEEHIVE_LINK.defaultBlockState());
        level.setBlockAndUpdate(centrifugePos, MBSingletons.MODULAR_CENTRIFUGE_LINK.defaultBlockState());
        var player = FakePlayerFactory.getMinecraft(level);
        var wand = new ItemStack(MBSingletons.LINK_WAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        for (var pos : new BlockPos[] {hivePos, centrifugePos}) {
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            player.gameMode.useItemOn(player, level, wand, InteractionHand.MAIN_HAND, hit);
        }
        var hive = (TileBeehiveLink) level.getBlockEntity(hivePos);
        var centrifuge = (TileCentrifugeLink) level.getBlockEntity(centrifugePos);
        helper.assertTrue(GlobalPos.of(level.dimension(), centrifugePos).equals(hive.getPartner()), "hive link not paired");
        helper.assertTrue(GlobalPos.of(level.dimension(), hivePos).equals(centrifuge.getPartner()), "centrifuge link not paired");
        helper.succeed();
    }

}
