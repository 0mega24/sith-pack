package dev.omega.sithcompanion.compat;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.omega.sithcompanion.Companion;
import guideme.GuidesCommon;
import guideme.PageAnchor;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** "/helper mods/botania.md" opens that page of the Sithcraft Helper. The links in the quests use it. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class Helper {
    private static final ResourceLocation GUIDE = new ResourceLocation("sithcraft", "guide");

    @SubscribeEvent
    public static void command(RegisterClientCommandsEvent e) {
        if (!ModList.get().isLoaded("guideme")) return;
        e.getDispatcher().register(Commands.literal("helper").executes(c -> open("index.md"))
            .then(Commands.argument("page", StringArgumentType.greedyString()).executes(c -> open(StringArgumentType.getString(c, "page")))));
    }

    private static int open(String page) {
        ResourceLocation id = ResourceLocation.tryBuild("sithcraft", page);
        if (id == null) return 0;
        // The chat closes itself after a command, and would close the guide with it.
        Minecraft mc = Minecraft.getInstance();
        mc.tell(() -> GuidesCommon.openGuide(mc.player, GUIDE, PageAnchor.page(id)));
        return 1;
    }

    private Helper() {}
}
