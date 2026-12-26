package com.direwolf20.justdirethings.gametest;

import com.direwolf20.justdirethings.JustDireThings;
import com.direwolf20.justdirethings.common.blockentities.BlockBreakerT1BE;
import com.direwolf20.justdirethings.common.blockentities.BlockPlacerT1BE;
import com.direwolf20.justdirethings.common.blockentities.BlockSwapperT1BE;
import com.direwolf20.justdirethings.common.blockentities.ClickerT1BE;
import com.direwolf20.justdirethings.common.blockentities.DropperT1BE;
import com.direwolf20.justdirethings.common.blockentities.EclipseGateBE;
import com.direwolf20.justdirethings.common.blockentities.FluidCollectorT1BE;
import com.direwolf20.justdirethings.common.blockentities.FluidPlacerT1BE;
import com.direwolf20.justdirethings.common.blockentities.GeneratorFluidT1BE;
import com.direwolf20.justdirethings.common.blockentities.GeneratorT1BE;
import com.direwolf20.justdirethings.common.blockentities.ParadoxMachineBE;
import com.direwolf20.justdirethings.common.blockentities.SensorT1BE;
import com.direwolf20.justdirethings.common.blockentities.basebe.BaseMachineBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.FluidMachineBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.GooBlockBE_Base;
import com.direwolf20.justdirethings.common.blockentities.basebe.PoweredMachineBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.RedstoneControlledBE;
import com.direwolf20.justdirethings.common.blocks.gooblocks.GooBlock_Base;
import com.direwolf20.justdirethings.common.capabilities.EnergyStorageItemstack;
import com.direwolf20.justdirethings.common.items.PotionCanister;
import com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents;
import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.setup.Registration;
import com.direwolf20.justdirethings.util.MiscHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.RegistryObject;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Builds the test areas of /jdtsmoke. An area starts at its origin and extends east and south. The origin
 * layer is the first air layer: the builder places the floor below it and clears {@link #HEIGHT} layers.
 */
public final class SmokeArea {
    /** Ticks left on a goo side in fast mode. */
    static final int NEAR_DONE = 100;

    private static final int HEIGHT = 6;
    private static final int MACHINE_SPACING = 3;
    private static final int GOO_SPACING = 5;

    /** One chest per tool tier, an ore vein, a tree and a lava source. */
    public static BoundingBox tools(ServerLevel level, BlockPos origin) {
        BoundingBox area = prepare(level, origin, 21, 5);

        ItemStack damagedPickaxe = ready(Registration.BlazegoldPickaxe);
        damagedPickaxe.setDamageValue(damagedPickaxe.getMaxDamage() / 2);
        chest(level, origin.offset(0, 0, 2), "Ferricore", tier(
                Registration.FerricoreSword, Registration.FerricorePickaxe, Registration.FerricoreShovel, Registration.FerricoreAxe,
                Registration.FerricoreHoe, Registration.FerricoreBow, Registration.FerricoreHelmet, Registration.FerricoreChestplate,
                Registration.FerricoreLeggings, Registration.FerricoreBoots));
        List<ItemStack> blazegold = tier(
                Registration.BlazegoldSword, Registration.BlazegoldPickaxe, Registration.BlazegoldShovel, Registration.BlazegoldAxe,
                Registration.BlazegoldHoe, Registration.BlazegoldBow, Registration.BlazegoldHelmet, Registration.BlazegoldChestplate,
                Registration.BlazegoldLeggings, Registration.BlazegoldBoots);
        blazegold.add(damagedPickaxe); //For the lava repair
        chest(level, origin.offset(2, 0, 2), "Blazegold", blazegold);
        chest(level, origin.offset(4, 0, 2), "Celestigem", tier(
                Registration.CelestigemSword, Registration.CelestigemPickaxe, Registration.CelestigemShovel, Registration.CelestigemAxe,
                Registration.CelestigemHoe, Registration.CelestigemPaxel, Registration.CelestigemBow, Registration.CelestigemHelmet,
                Registration.CelestigemChestplate, Registration.CelestigemLeggings, Registration.CelestigemBoots));
        chest(level, origin.offset(6, 0, 2), "Eclipse Alloy", tier(
                Registration.EclipseAlloySword, Registration.EclipseAlloyPickaxe, Registration.EclipseAlloyShovel, Registration.EclipseAlloyAxe,
                Registration.EclipseAlloyHoe, Registration.EclipseAlloyPaxel, Registration.EclipseAlloyBow, Registration.EclipseAlloyHelmet,
                Registration.EclipseAlloyChestplate, Registration.EclipseAlloyLeggings, Registration.EclipseAlloyBoots));

        sign(level, origin.offset(10, 0, 0), "Iron Vein");
        BlockPos.betweenClosed(origin.offset(9, 0, 2), origin.offset(11, 2, 2))
                .forEach(pos -> level.setBlockAndUpdate(pos, Blocks.IRON_ORE.defaultBlockState()));
        sign(level, origin.offset(14, 0, 0), "Tree");
        BlockPos.betweenClosed(origin.offset(14, 0, 2), origin.offset(14, 4, 2))
                .forEach(pos -> level.setBlockAndUpdate(pos, Blocks.OAK_LOG.defaultBlockState()));
        sign(level, origin.offset(19, 0, 0), "Lava");
        hole(level, origin.offset(19, -1, 2), Blocks.LAVA);
        return area;
    }

    /** A row with each machine: sign, lever or lamp, machine, target (from north to south). */
    public static BoundingBox machines(ServerLevel level, BlockPos origin) {
        List<RegistryObject<? extends Block>> machines = List.of(
                Registration.BlockBreakerT1, Registration.BlockBreakerT2, Registration.BlockPlacerT1, Registration.BlockPlacerT2,
                Registration.ClickerT1, Registration.ClickerT2, Registration.SensorT1, Registration.SensorT2,
                Registration.DropperT1, Registration.DropperT2, Registration.FluidPlacerT1, Registration.FluidPlacerT2,
                Registration.FluidCollectorT1, Registration.FluidCollectorT2, Registration.GeneratorT1, Registration.GeneratorFluidT1,
                Registration.EnergyTransmitter, Registration.ItemCollector, Registration.InventoryHolder, Registration.ExperienceHolder,
                Registration.PlayerAccessor,
                Registration.BlockSwapperT1, Registration.BlockSwapperT1, Registration.BlockSwapperT2, Registration.BlockSwapperT2, //Pairs
                Registration.ParadoxMachine, Registration.EclipseGateBlock);
        BoundingBox area = prepare(level, origin, machines.size() * MACHINE_SPACING, 5);

        BlockSwapperT1BE unboundSwapper = null;
        for (int i = 0; i < machines.size(); i++) {
            Block block = machines.get(i).get();
            BlockPos pos = origin.offset(1 + i * MACHINE_SPACING, 0, 2);
            //These sit on the floor or work into a hole in it; the others face their target to the south
            boolean down = Stream.of(Registration.FluidPlacerT1, Registration.FluidPlacerT2, Registration.FluidCollectorT1,
                            Registration.FluidCollectorT2, Registration.EnergyTransmitter, Registration.ItemCollector, Registration.ExperienceHolder)
                    .anyMatch(b -> b.get() == block);
            BlockState state = block.defaultBlockState();
            if (state.hasProperty(BlockStateProperties.FACING))
                state = state.setValue(BlockStateProperties.FACING, down ? Direction.DOWN : Direction.SOUTH);
            level.setBlockAndUpdate(pos, state);
            sign(level, pos.north(2), block.getClass().getSimpleName().replaceAll("(?<=[a-z])(?=[A-Z])", " "));

            BlockEntity be = level.getBlockEntity(pos);
            BlockPos front = pos.south();
            if (be instanceof BlockBreakerT1BE) {
                level.setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
            } else if (be instanceof BlockPlacerT1BE placer) {
                placer.getMachineHandler().setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64));
            } else if (be instanceof ClickerT1BE) {
                level.setBlockAndUpdate(front, Blocks.NOTE_BLOCK.defaultBlockState());
            } else if (be instanceof SensorT1BE) {
                level.setBlockAndUpdate(pos.north(), Blocks.REDSTONE_LAMP.defaultBlockState());
                level.setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
            } else if (be instanceof DropperT1BE dropper) {
                dropper.getMachineHandler().setStackInSlot(0, new ItemStack(Items.APPLE, 64));
            } else if (be instanceof FluidPlacerT1BE) {
                hole(level, pos.below(), Blocks.AIR);
                fillTank((FluidMachineBE) be, Fluids.WATER);
            } else if (be instanceof FluidCollectorT1BE) {
                hole(level, pos.below(), Blocks.WATER);
            } else if (be instanceof GeneratorT1BE generator) {
                generator.getMachineHandler().setStackInSlot(0, new ItemStack(Items.COAL, 64));
            } else if (be instanceof GeneratorFluidT1BE generator) {
                fillTank(generator, Registration.REFINED_T2_FLUID_SOURCE.get());
            } else if (be instanceof ParadoxMachineBE paradox) {
                level.setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
                fillTank(paradox, Registration.TIME_FLUID_SOURCE.get());
            } else if (be instanceof BlockSwapperT1BE swapper) {
                level.setBlockAndUpdate(front, (unboundSwapper == null ? Blocks.GOLD_BLOCK : Blocks.IRON_BLOCK).defaultBlockState());
                if (unboundSwapper == null) {
                    unboundSwapper = swapper;
                } else {
                    unboundSwapper.addPartnerConnection(swapper.getGlobalPos(), swapper);
                    unboundSwapper = null;
                }
            } else if (be instanceof EclipseGateBE gate) {
                gate.setSourceBlock(Blocks.OAK_PLANKS.defaultBlockState()); //Without a source block the gate turns into air
            }

            if (be instanceof PoweredMachineBE powered)
                powered.getEnergyStorage().setEnergy(powered.getMaxEnergy());
            if (be instanceof RedstoneControlledBE controlled) {
                //A machine that ignores redstone would run before the user looks at it
                if (controlled.getRedstoneControlData().redstoneMode == MiscHelpers.RedstoneMode.IGNORED)
                    controlled.setRedstoneSettings(MiscHelpers.RedstoneMode.HIGH.ordinal());
                level.setBlockAndUpdate(pos.north(), Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR));
            }
            if (be instanceof BaseMachineBE machine)
                machine.markDirtyClient();
        }
        return area;
    }

    /** Goo blocks of each tier with the inputs of that tier's recipes on their sides. */
    public static BoundingBox goo(ServerLevel level, BlockPos origin, boolean fast) {
        List<Block> gooBlocks = new ArrayList<>();
        List<List<BlockState>> gooInputs = new ArrayList<>();
        List<RegistryObject<? extends Block>> tiers = List.of(Registration.GooBlock_Tier1, Registration.GooBlock_Tier2,
                Registration.GooBlock_Tier3, Registration.GooBlock_Tier4);
        for (int tier = 1; tier <= tiers.size(); tier++) {
            List<BlockState> inputs = gooInputs(level, tier);
            for (int i = 0; i < inputs.size(); i += 6) {
                gooBlocks.add(tiers.get(tier - 1).get());
                gooInputs.add(inputs.subList(i, Math.min(i + 6, inputs.size())));
            }
        }
        BoundingBox area = prepare(level, origin, gooBlocks.size() * GOO_SPACING, 6);

        //Horizontal sides first: they are the easiest to see
        List<Direction> sides = List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP, Direction.DOWN);
        for (int i = 0; i < gooBlocks.size(); i++) {
            BlockPos pos = origin.offset(2 + i * GOO_SPACING, 1, 3);
            List<BlockState> inputs = gooInputs.get(i);
            sign(level, pos.offset(0, -1, -3), gooBlocks.get(i).getClass().getSimpleName().replace('_', ' '));
            for (int side = 0; side < inputs.size(); side++) {
                BlockPos inputPos = pos.relative(sides.get(side));
                level.setBlockAndUpdate(inputPos, inputs.get(side));
                if (inputs.get(side).getFluidState().isEmpty()) continue;
                for (Direction wall : Direction.values()) { //Glass keeps a fluid input in place
                    if (level.getBlockState(inputPos.relative(wall)).isAir() && !inputPos.relative(wall).equals(pos))
                        level.setBlockAndUpdate(inputPos.relative(wall), Blocks.GLASS.defaultBlockState());
                }
            }
            //The goo comes last, so that no glass check sees its position as free
            level.setBlockAndUpdate(pos, gooBlocks.get(i).defaultBlockState().setValue(GooBlock_Base.ALIVE, true));
            if (fast && level.getBlockEntity(pos) instanceof GooBlockBE_Base goo) {
                goo.checkSides(); //Starts the counters now, not at the next tick
                for (Direction side : Direction.values()) {
                    if (goo.getRemainingTimeFor(side) > NEAR_DONE)
                        goo.sidedCounters.put(side, NEAR_DONE);
                }
                goo.markDirtyClient();
            }
        }
        return area;
    }

    /** Gives every wand and canister, charged and filled, and the guide book. */
    public static void wands(ServerPlayer player) {
        ItemStack potionCanister = ready(Registration.PotionCanister);
        CompoundTag potion = new CompoundTag();
        potion.putString("Potion", "minecraft:strong_healing");
        PotionCanister.setPotionContents(potionCanister, potion);
        PotionCanister.setPotionAmount(potionCanister, PotionCanister.getMaxMB());

        ItemStack pocketGenerator = ready(Registration.Pocket_Generator);
        pocketGenerator.getCapability(ForgeCapabilities.ITEM_HANDLER)
                .ifPresent(items -> items.insertItem(0, new ItemStack(Items.COAL, 64), false));

        List<ItemStack> stacks = new ArrayList<>(List.of(
                fill(ready(Registration.TimeWand), Registration.TIME_FLUID_SOURCE.get()),
                ready(Registration.PortalGun),
                fill(ready(Registration.PortalGunV2), Registration.PORTAL_FLUID_SOURCE.get()),
                fill(ready(Registration.PolymorphicWand), Registration.POLYMORPHIC_FLUID_SOURCE.get()),
                fill(ready(Registration.PolymorphicWandV2), Registration.POLYMORPHIC_FLUID_SOURCE.get()),
                ready(Registration.VoidshiftWand),
                ready(Registration.EclipsegateWand),
                ready(Registration.CreatureCatcher),
                fill(ready(Registration.FluidCanister), Fluids.WATER),
                potionCanister,
                pocketGenerator));
        if (ModList.get().isLoaded("patchouli")) //Optional: a real pack can run without it
            stacks.add(PatchouliAPI.get().getBookStack(new ResourceLocation(JustDireThings.MODID, "justdirethingsbook")));
        stacks.forEach(stack -> ItemHandlerHelper.giveItemToPlayer(player, stack));
    }

    static void clear(ServerLevel level, BoundingBox area) {
        BlockPos.betweenClosedStream(area).forEach(pos -> replace(level, pos, Blocks.AIR.defaultBlockState()));
    }

    /** Clears the area and places its floor. The returned box includes the floor and the layer below it. */
    private static BoundingBox prepare(ServerLevel level, BlockPos origin, int width, int depth) {
        BlockPos end = origin.offset(width - 1, HEIGHT - 1, depth - 1);
        BlockPos.betweenClosed(origin, end).forEach(pos -> replace(level, pos, Blocks.AIR.defaultBlockState()));
        BlockPos.betweenClosed(origin.below(), new BlockPos(end.getX(), origin.getY() - 1, end.getZ()))
                .forEach(pos -> replace(level, pos, Blocks.SMOOTH_STONE.defaultBlockState()));
        return BoundingBox.fromCorners(origin.below(2), end);
    }

    /** Replaces a block without item drops: a second run must not litter the area with old contents. */
    private static void replace(ServerLevel level, BlockPos pos, BlockState state) {
        Clearable.tryClear(level.getBlockEntity(pos));
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** A one block hole in the floor with stone under it, so that a fluid in it cannot flow away. */
    private static void hole(ServerLevel level, BlockPos pos, Block content) {
        replace(level, pos.below(), Blocks.SMOOTH_STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, content.defaultBlockState());
    }

    private static void sign(ServerLevel level, BlockPos pos, String name) {
        level.setBlockAndUpdate(pos, Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 8)); //Faces north
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            String[] words = name.split(" "); //One word per line: a sign line is short
            SignText text = new SignText();
            for (int line = 0; line < Math.min(words.length, SignText.LINES); line++)
                text = text.setMessage(line, Component.literal(words[line]));
            sign.setText(text, true);
        }
    }

    private static void chest(ServerLevel level, BlockPos pos, String name, List<ItemStack> stacks) {
        sign(level, pos.north(2), name);
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            for (int slot = 0; slot < stacks.size(); slot++)
                chest.setItem(slot, stacks.get(slot));
        }
    }

    @SafeVarargs
    private static List<ItemStack> tier(RegistryObject<? extends Item>... items) {
        List<ItemStack> stacks = new ArrayList<>();
        for (RegistryObject<? extends Item> item : items)
            stacks.add(ready(item));
        return stacks;
    }

    /** A new stack with every ability upgrade installed and full energy, as far as the item has them. */
    private static ItemStack ready(RegistryObject<? extends Item> item) {
        ItemStack stack = new ItemStack(item.get());
        if (stack.getItem() instanceof ToggleableTool tool) {
            for (Ability ability : tool.getAllAbilities()) {
                if (ability.requiresUpgrade())
                    JustDireDataComponents.ABILITY_UPGRADE_INSTALLS.get(ability).set(stack, true);
            }
        }
        //setEnergy, not receiveEnergy: the Pocket Generator receives nothing
        if (stack.getCapability(ForgeCapabilities.ENERGY).orElse(null) instanceof EnergyStorageItemstack energy)
            energy.setEnergy(energy.getMaxEnergyStored());
        return stack;
    }

    private static ItemStack fill(ItemStack stack, Fluid fluid) {
        stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).ifPresent(tank ->
                tank.fill(new FluidStack(fluid, tank.getTankCapacity(0)), IFluidHandler.FluidAction.EXECUTE));
        return stack;
    }

    private static void fillTank(FluidMachineBE machine, Fluid fluid) {
        machine.setFluidStack(fluid, machine.getMaxMB());
    }

    /** One input state for each goo spread recipe of exactly this tier, in recipe id order. */
    private static List<BlockState> gooInputs(ServerLevel level, int tier) {
        Stream<GooInput> blocks = level.getRecipeManager().getAllRecipesFor(Registration.GOO_SPREAD_RECIPE_TYPE.get()).stream()
                .filter(recipe -> recipe.getTierRequirement() == tier)
                .map(recipe -> new GooInput(recipe.getId(), recipe.getInput()));
        Stream<GooInput> tags = level.getRecipeManager().getAllRecipesFor(Registration.GOO_SPREAD_RECIPE_TYPE_TAG.get()).stream()
                .filter(recipe -> recipe.getTierRequirement() == tier)
                .map(recipe -> new GooInput(recipe.getId(), BuiltInRegistries.BLOCK.getTag(recipe.getInput()).stream()
                        .flatMap(HolderSet::stream).findFirst()
                        .orElseThrow(() -> new IllegalStateException("empty tag in " + recipe.getId()))
                        .value().defaultBlockState()));
        return Stream.concat(blocks, tags).sorted((a, b) -> a.recipe().compareTo(b.recipe())).map(GooInput::state).toList();
    }

    private record GooInput(ResourceLocation recipe, BlockState state) {
    }
}
