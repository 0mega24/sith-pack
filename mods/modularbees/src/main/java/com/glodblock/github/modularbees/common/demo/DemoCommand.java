package com.glodblock.github.modularbees.common.demo;

import com.glodblock.github.modularbees.ModularBees;
import com.glodblock.github.modularbees.common.MBSingletons;
import com.glodblock.github.modularbees.xmod.ModIDs;
import com.glodblock.github.modularbees.xmod.ae.AEDemo;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class DemoCommand {

    // Part blocks in the order of the chat list; each has the key modularbees.demo.<registry path>.
    private static List<Block> parts() {
        return List.of(MBSingletons.MODULAR_BEEHIVE_CORE, MBSingletons.MODULAR_ALVEARY, MBSingletons.MODULAR_FEEDER,
                MBSingletons.MODULAR_BEEHIVE_OVERCLOCKER, MBSingletons.MODULAR_TREATER, MBSingletons.MODULAR_BEEHIVE_STACKER,
                MBSingletons.MODULAR_BEEHIVE_EXPORT, MBSingletons.MODULAR_DRAGON_HIVE, MBSingletons.MODULAR_BEEHIVE_RACK,
                MBSingletons.MODULAR_FRAME_HOUSING, MBSingletons.MODULAR_BREEDER, MBSingletons.MODULAR_BEEHIVE_LINK,
                MBSingletons.MODULAR_CENTRIFUGE_CORE, MBSingletons.MODULAR_CENTRIFUGE_OVERCLOCKER, MBSingletons.MODULAR_CENTRIFUGE_GEARBOX,
                MBSingletons.MODULAR_CENTRIFUGE_HEATER, MBSingletons.MODULAR_CENTRIFUGE_IMPORT, MBSingletons.MODULAR_CENTRIFUGE_EXPORT,
                MBSingletons.MODULAR_CENTRIFUGE_RACK, MBSingletons.MODULAR_CENTRIFUGE_LINK);
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(ModularBees.MODID)
                .then(Commands.literal("demo").requires(s -> s.hasPermission(2)).executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var dir = player.getDirection();
                    var origin = player.blockPosition().relative(dir, 3);
                    var result = DemoBuilder.build(player.serverLevel(), origin, dir);
                    var hive = result.hive();
                    var centrifuge = result.centrifuge();
                    player.sendSystemMessage(Component.translatable("modularbees.demo.built",
                            hive.getX(), hive.getY(), hive.getZ(), centrifuge.getX(), centrifuge.getY(), centrifuge.getZ()));
                    for (var part : parts()) {
                        player.sendSystemMessage(Component.translatable("modularbees.demo.line", part.getName(),
                                Component.translatable("modularbees.demo." + ForgeRegistries.BLOCKS.getKey(part).getPath())));
                    }
                    if (ModList.get().isLoaded(ModIDs.AE2)) {
                        AEDemo.chat(player);
                    } else {
                        player.sendSystemMessage(Component.translatable("modularbees.demo.skipped"));
                    }
                    return Command.SINGLE_SUCCESS;
                }).then(Commands.literal("max").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var dir = player.getDirection();
                    var origin = player.blockPosition().relative(dir, 5);
                    var result = DemoMaxBuilder.build(player.serverLevel(), origin, dir);
                    var hive = result.hive();
                    player.sendSystemMessage(Component.translatable("modularbees.demo.max.built", hive.getX(), hive.getY(), hive.getZ()));
                    for (var key : List.of("layout", "upgrades", "numbers", "runout")) {
                        player.sendSystemMessage(Component.translatable("modularbees.demo.max." + key));
                    }
                    player.sendSystemMessage(Component.translatable(result.ae() ? "modularbees.demo.me_open" : "modularbees.demo.max.no_ae"));
                    player.sendSystemMessage(Component.translatable(result.mek() ? "modularbees.demo.max.mek" : "modularbees.demo.max.no_mek"));
                    return Command.SINGLE_SUCCESS;
                }))));
    }

}
