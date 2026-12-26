package dev.omega.sithcompanion.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.omega.sithcompanion.Companion;
import guideme.GuidesCommon;
import guideme.PageAnchor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * The key opens the Sithcraft Helper at the page that was read last. "/helper mods/botania.md" opens that page; the links
 * in the quests use it.
 */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class Helper {
    private static final ResourceLocation GUIDE = new ResourceLocation("sithcraft", "guide");
    private static final KeyMapping OPEN =
        new KeyMapping("key.sithcompanion.helper", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_F6, "key.categories.sithcompanion");

    @Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            if (ModList.get().isLoaded("guideme")) e.register(OPEN);
        }

        private Setup() {}
    }

    @SubscribeEvent
    public static void key(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase == TickEvent.Phase.END && mc.player != null && OPEN.consumeClick()) GuidesCommon.openGuide(mc.player, GUIDE);
    }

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
