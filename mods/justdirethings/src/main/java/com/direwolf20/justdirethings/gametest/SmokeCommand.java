package com.direwolf20.justdirethings.gametest;

import com.direwolf20.justdirethings.JustDireThings;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;

import java.util.List;

/** {@code /jdtsmoke <all|tools|machines|goo [fast]|wands>}: builds the areas for the manual client checks. */
@Mod.EventBusSubscriber(modid = JustDireThings.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SmokeCommand {
    private enum Section {
        TOOLS("Tools and armor of each tier: abilities toggle in the ability GUI, keybinds work",
                "Try vein mining on the iron ore, the tree feller on the logs, the smelter on the ore",
                "Throw the damaged Blazegold pickaxe into the lava: it repairs",
                "Save, quit, reload: tool settings survive"),
        MACHINES("Flip a lever to run its machine (redstone mode is High; swappers, experience holder and paradox machine use Pulse)",
                "Block breakers and placers, clickers, sensors (lamp), droppers, fluid machines work",
                "Generators burn fuel only when their energy storage is not full",
                "Swapper pairs are bound. The eclipse gate turns into planks after 5 seconds: run the command again to see it",
                "GUIs sync on a server",
                "Paradox Machine: snapshot in the GUI, break the stone, pulse the lever",
                "Save, quit, reload: machine inventories, energy and fluids survive"),
        GOO("Goo blocks spread to their inputs and convert them",
                "A dead goo block revives with its revival item"),
        WANDS("Time Wand, Portal Gun V1/V2, Polymorphic wand V1/V2 work",
                "Voidshift wand, eclipsegate wand, creature catcher, canisters and pocket generator work",
                "JEI shows all recipes",
                "The Patchouli book opens");

        private final List<String> checklist;

        Section(String... checklist) {
            this.checklist = List.of(checklist);
        }
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        //Players of the shipped mod never see the command. The property enables it for a test in a real pack.
        if (FMLLoader.isProduction() && !Boolean.getBoolean("justdirethings.smoke"))
            return;
        event.getDispatcher().register(Commands.literal("jdtsmoke").requires(source -> source.hasPermission(2))
                .then(Commands.literal("all").executes(c -> run(c.getSource(), false, Section.values())))
                .then(Commands.literal("tools").executes(c -> run(c.getSource(), false, Section.TOOLS)))
                .then(Commands.literal("machines").executes(c -> run(c.getSource(), false, Section.MACHINES)))
                .then(Commands.literal("goo").executes(c -> run(c.getSource(), false, Section.GOO))
                        .then(Commands.literal("fast").executes(c -> run(c.getSource(), true, Section.GOO))))
                .then(Commands.literal("wands").executes(c -> run(c.getSource(), false, Section.WANDS))));
    }

    private static int run(CommandSourceStack source, boolean fastGoo, Section... sections) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BlockPos base = player.blockPosition().east(3);
        for (Section section : sections) {
            //Each section has a fixed offset to the south, so that the areas never overlap
            switch (section) {
                case TOOLS -> SmokeArea.tools(player.serverLevel(), base);
                case MACHINES -> SmokeArea.machines(player.serverLevel(), base.south(8));
                case GOO -> SmokeArea.goo(player.serverLevel(), base.south(16), fastGoo);
                case WANDS -> SmokeArea.wands(player);
            }
            if (!(player instanceof FakePlayer)) { //A fake player crashes on chat
                player.sendSystemMessage(Component.literal("Check: " + section.name().toLowerCase()));
                section.checklist.forEach(line -> player.sendSystemMessage(Component.literal("- " + line)));
            }
        }
        return sections.length;
    }
}
