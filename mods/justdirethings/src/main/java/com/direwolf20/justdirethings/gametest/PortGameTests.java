package com.direwolf20.justdirethings.gametest;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.blockentities.BlockBreakerT2BE;
import com.direwolf20.justdirethings.common.blockentities.GeneratorT1BE;
import com.direwolf20.justdirethings.common.blockentities.basebe.GooBlockBE_Base;
import com.direwolf20.justdirethings.common.blockentities.basebe.PoweredMachineBE;
import com.direwolf20.justdirethings.common.blockentities.gooblocks.GooBlockBE_Tier1;
import com.direwolf20.justdirethings.common.blocks.gooblocks.GooBlock_Base;
import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.ToolRecords;
import com.direwolf20.justdirethings.datagen.recipes.GooSpreadRecipe;
import com.direwolf20.justdirethings.datagen.recipes.GooSpreadRecipeTag;
import com.direwolf20.justdirethings.setup.Registration;
import com.direwolf20.justdirethings.util.MiscHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;

@GameTestHolder(JustDireThings.MODID)
@PrefixGameTestTemplate(false)
public class PortGameTests {
    private static final BlockPos CENTER = new BlockPos(1, 2, 1);

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void generator_makes_energy(GameTestHelper helper) {
        helper.setBlock(CENTER, Registration.GeneratorT1.get());
        GeneratorT1BE generator = (GeneratorT1BE) helper.getBlockEntity(CENTER);
        IItemHandler items = generator.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(() -> new IllegalStateException("no item handler"));
        IEnergyStorage energy = generator.getCapability(ForgeCapabilities.ENERGY).orElseThrow(() -> new IllegalStateException("no energy storage"));

        helper.assertTrue(!items.insertItem(0, new ItemStack(Items.STONE), true).isEmpty(), "fuel slot accepts stone");
        helper.assertTrue(items.insertItem(0, new ItemStack(Items.COAL), false).isEmpty(), "fuel slot rejects coal");
        int coalFE = 1600 * generator.getFePerFuelTick(); //Vanilla coal burns for 1600 ticks

        helper.succeedWhen(() -> {
            int stored = energy.getEnergyStored();
            helper.assertTrue(stored >= 10 * generator.fePerTick(), "energy stored: " + stored);
            helper.assertTrue(items.getStackInSlot(0).isEmpty(), "coal not consumed");
            helper.assertTrue(stored + generator.feRemaining == coalFE, "stored " + stored + " + remaining " + generator.feRemaining + " != " + coalFE);
        });
    }

    /** Recipe raw_ferricore_ore-goospread: tier 1 goo turns an iron block into raw ferricore ore in 2400 ticks. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void goo_spreads_to_iron_block(GameTestHelper helper) {
        BlockPos target = CENTER.east();
        helper.setBlock(target, Blocks.IRON_BLOCK);
        helper.setBlock(CENTER, Registration.GooBlock_Tier1.get().defaultBlockState().setValue(GooBlock_Base.ALIVE, true));
        GooBlockBE_Tier1 goo = (GooBlockBE_Tier1) helper.getBlockEntity(CENTER);

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(goo.getCraftingDuration(Direction.EAST) == 2400, "recipe duration: " + goo.getCraftingDuration(Direction.EAST)))
                .thenExecute(() -> goo.sidedCounters.put(Direction.EAST, 1)) //Skip the 2400 ticks
                .thenWaitUntil(() -> {
                    helper.assertBlockPresent(Registration.RawFerricoreOre.get(), target);
                    Direction facing = helper.getBlockState(target).getValue(BlockStateProperties.FACING);
                    helper.assertTrue(facing == Direction.EAST, "ore facing: " + facing);
                })
                .thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void smelter_pickaxe_toggle_changes_drops(GameTestHelper helper) {
        FakePlayer player = FakePlayerFactory.getMinecraft(helper.getLevel());
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        ItemStack pickaxe = new ItemStack(Registration.BlazegoldPickaxe.get());
        JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(Ability.SMELTER).set(pickaxe, true);
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        try {
            JustDireDataComponents.ABILITY_TOGGLES.get(Ability.SMELTER).set(pickaxe, false);
            mineIronOre(helper, player, Items.RAW_IRON, Items.IRON_INGOT);
            JustDireDataComponents.ABILITY_TOGGLES.get(Ability.SMELTER).set(pickaxe, true);
            mineIronOre(helper, player, Items.IRON_INGOT, Items.RAW_IRON);
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        helper.succeed();
    }

    private static void mineIronOre(GameTestHelper helper, FakePlayer player, Item expected, Item unexpected) {
        helper.setBlock(CENTER, Blocks.IRON_ORE);
        BlockPos pos = helper.absolutePos(CENTER);
        player.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        player.gameMode.destroyBlock(pos); //Returns false: the mod cancels the break event and breaks the block itself
        helper.assertBlockPresent(Blocks.AIR, CENTER);
        AABB area = new AABB(pos).inflate(1);
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area);
        List<ItemStack> stacks = drops.stream().map(ItemEntity::getItem).toList();
        helper.assertTrue(stacks.stream().anyMatch(s -> s.is(expected)), "missing " + expected + " in " + stacks);
        helper.assertTrue(stacks.stream().noneMatch(s -> s.is(unexpected)), "found " + unexpected + " in " + stacks);
        drops.forEach(ItemEntity::discard);
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void block_breaker_save_load_round_trip(GameTestHelper helper) {
        helper.setBlock(CENTER, Registration.BlockBreakerT2.get());
        BlockBreakerT2BE saved = (BlockBreakerT2BE) helper.getBlockEntity(CENTER);
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        tool.enchant(Enchantments.BLOCK_EFFICIENCY, 3);
        saved.getMachineHandler().setStackInSlot(0, tool);
        saved.getFilterHandler().setStackInSlot(4, new ItemStack(Items.COBBLESTONE));
        saved.getFilterData().allowlist = true;
        saved.getFilterData().compareNBT = true;
        saved.getFilterData().blockItemFilter = 1;
        saved.setAreaSettings(2, 1, 3, 1, -2, 3, true);
        saved.setRedstoneSettings(MiscHelpers.RedstoneMode.HIGH.ordinal());
        saved.setTickSpeed(7);
        saved.setDirection(Direction.WEST.ordinal());
        saved.setBreakerSettings(true);
        UUID placedBy = UUID.randomUUID();
        saved.setPlacedBy(placedBy);
        saved.getEnergyStorage().setEnergy(1234);

        CompoundTag tag = saved.saveWithoutMetadata();
        BlockBreakerT2BE loaded = new BlockBreakerT2BE(saved.getBlockPos(), saved.getBlockState());
        loaded.load(tag);

        helper.assertTrue(ItemStack.matches(tool, loaded.getMachineHandler().getStackInSlot(0)), "tool: " + loaded.getMachineHandler().getStackInSlot(0));
        helper.assertTrue(loaded.getFilterHandler().getStackInSlot(4).is(Items.COBBLESTONE), "filter item lost");
        helper.assertTrue(loaded.getFilterData().equals(saved.getFilterData()), "filter settings differ");
        helper.assertTrue(loaded.getAreaAffectingData().equals(saved.getAreaAffectingData()), "area settings differ");
        helper.assertTrue(loaded.getRedstoneControlData().redstoneMode == MiscHelpers.RedstoneMode.HIGH, "redstone mode differs");
        helper.assertTrue(loaded.getTickSpeed() == 7, "tick speed: " + loaded.getTickSpeed());
        helper.assertTrue(loaded.getDirectionValue() == Direction.WEST, "direction: " + loaded.getDirectionValue());
        helper.assertTrue(loaded.sneaking, "sneaking lost");
        helper.assertTrue(placedBy.equals(loaded.placedByUUID), "placedBy: " + loaded.placedByUUID);
        helper.assertTrue(loaded.getEnergyStorage().getEnergyStored() == 1234, "energy: " + loaded.getEnergyStorage().getEnergyStored());
        CompoundTag resaved = loaded.saveWithoutMetadata();
        helper.assertTrue(tag.equals(resaved), "saved NBT differs: " + tag + " vs " + resaved);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void tool_stack_save_load_round_trip(GameTestHelper helper) {
        ItemStack stack = new ItemStack(Registration.BlazegoldPickaxe.get());
        List<ToolRecords.AbilityBinding> bindings = List.of(new ToolRecords.AbilityBinding(Ability.SMELTER.getName(), 71, false, true));
        JustDireDataComponents.TOOL_ENABLED.set(stack, false);
        JustDireDataComponents.ABILITY_TOGGLES.get(Ability.SMELTER).set(stack, false);
        JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(Ability.OREMINER).set(stack, true);
        JustDireDataComponents.ABILITY_VALUES.get(Ability.HAMMER).set(stack, 3);
        JustDireDataComponents.ABILITY_BINDINGS.set(stack, bindings);
        JustDireDataComponents.LEFT_CLICK_ABILITIES.set(stack, List.of(Ability.ORESCANNER.getName()));

        ItemStack loaded = ItemStack.of(stack.save(new CompoundTag()));

        helper.assertTrue(ItemStack.matches(stack, loaded), "stack differs: " + loaded.getTag());
        helper.assertTrue(Boolean.FALSE.equals(JustDireDataComponents.TOOL_ENABLED.get(loaded)), "tool enabled differs");
        helper.assertTrue(Boolean.FALSE.equals(JustDireDataComponents.ABILITY_TOGGLES.get(Ability.SMELTER).get(loaded)), "smelter toggle differs");
        helper.assertTrue(Boolean.TRUE.equals(JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(Ability.OREMINER).get(loaded)), "ore miner upgrade lost");
        helper.assertTrue(Integer.valueOf(3).equals(JustDireDataComponents.ABILITY_VALUES.get(Ability.HAMMER).get(loaded)), "hammer value differs");
        helper.assertTrue(bindings.equals(JustDireDataComponents.ABILITY_BINDINGS.get(loaded)), "bindings: " + JustDireDataComponents.ABILITY_BINDINGS.get(loaded));
        helper.assertTrue(List.of(Ability.ORESCANNER.getName()).equals(JustDireDataComponents.LEFT_CLICK_ABILITIES.get(loaded)), "left click abilities differ");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void smoke_area_builds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO).above(20); //The areas are larger than the template: build above all test structures
        BoundingBox machines = SmokeArea.machines(level, origin);
        BoundingBox goo = SmokeArea.goo(level, origin.south(8), true);

        Set<Block> found = new HashSet<>();
        BlockPos.betweenClosedStream(machines).forEach(pos -> {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) return;
            found.add(be.getBlockState().getBlock());
            if (be instanceof PoweredMachineBE powered)
                helper.assertTrue(powered.getEnergyStored() == powered.getMaxEnergy(), "energy of " + be.getBlockState() + ": " + powered.getEnergyStored());
        });
        Stream.of(Registration.BlockBreakerT1, Registration.BlockBreakerT2, Registration.BlockPlacerT1, Registration.BlockPlacerT2,
                        Registration.ClickerT1, Registration.ClickerT2, Registration.SensorT1, Registration.SensorT2,
                        Registration.DropperT1, Registration.DropperT2, Registration.FluidPlacerT1, Registration.FluidPlacerT2,
                        Registration.FluidCollectorT1, Registration.FluidCollectorT2, Registration.GeneratorT1, Registration.GeneratorFluidT1,
                        Registration.EnergyTransmitter, Registration.ItemCollector, Registration.InventoryHolder, Registration.ExperienceHolder,
                        Registration.PlayerAccessor, Registration.BlockSwapperT1, Registration.BlockSwapperT2, Registration.ParadoxMachine,
                        Registration.EclipseGateBlock)
                .forEach(block -> helper.assertTrue(found.contains(block.get()), "missing machine " + block.getId()));

        List<GooBlockBE_Base> goos = new ArrayList<>();
        BlockPos.betweenClosedStream(goo).forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof GooBlockBE_Base be) goos.add(be);
        });
        List<GooSpreadRecipe> recipes = level.getRecipeManager().getAllRecipesFor(Registration.GOO_SPREAD_RECIPE_TYPE.get());
        List<GooSpreadRecipeTag> tagRecipes = level.getRecipeManager().getAllRecipesFor(Registration.GOO_SPREAD_RECIPE_TYPE_TAG.get());
        helper.assertTrue(!recipes.isEmpty() && !tagRecipes.isEmpty(), "no goo recipes");
        recipes.forEach(r -> helper.assertTrue(goos.stream().anyMatch(g -> g.getTier() == r.getTierRequirement()
                && hasNearDoneInput(g, state -> r.matches(g, state))), "missing goo input: " + r.getId()));
        tagRecipes.forEach(r -> helper.assertTrue(goos.stream().anyMatch(g -> g.getTier() == r.getTierRequirement()
                && hasNearDoneInput(g, state -> r.matches(g, state))), "missing goo input: " + r.getId()));

        SmokeArea.clear(level, machines);
        SmokeArea.clear(level, goo);
        helper.succeed();
    }

    private static boolean hasNearDoneInput(GooBlockBE_Base goo, Predicate<BlockState> input) {
        return Direction.stream().anyMatch(side -> input.test(goo.getLevel().getBlockState(goo.getBlockPos().relative(side)))
                && goo.getRemainingTimeFor(side) == SmokeArea.NEAR_DONE);
    }
}
