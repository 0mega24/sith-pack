package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ftb.mods.ftbchunks.client.map.MapManager;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.FTBQuestsClient;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Config;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

/** The "explain this" key, the scrapbook screen and the quest key. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT)
public final class Client {
    private static final KeyMapping EXPLAIN = new KeyMapping("key.sithcompanion.explain", KeyConflictContext.GUI, InputConstants.Type.KEYSYM, InputConstants.KEY_H, "key.categories.sithcompanion");
    private static boolean checkedQuestKey;

    @Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) {
            e.register(EXPLAIN);
        }

        private Setup() {}
    }

    public static void openBook(ItemStack stack) {
        Minecraft.getInstance().setScreen(new ScrapbookScreen(stack));
    }

    /** The open quests of this team that want the item. */
    private static List<Quest> wanted(ItemStack stack) {
        List<Quest> l = new ArrayList<>();
        if (!ClientQuestFile.exists() || stack.isEmpty()) return l;
        ClientQuestFile f = ClientQuestFile.INSTANCE;
        for (Task t : f.getAllTasks()) {
            if (t instanceof ItemTask i && !f.selfTeamData.isCompleted(t) && i.test(stack) && t.getQuest().isVisible(f.selfTeamData)) l.add(t.getQuest());
        }
        return l;
    }

    private static boolean held() {
        long window = Minecraft.getInstance().getWindow().getWindow();
        InputConstants.Key key = EXPLAIN.getKey();
        if (EXPLAIN.isUnbound() || !EXPLAIN.getKeyModifier().isActive(KeyConflictContext.GUI)) return false;
        return key.getType() == InputConstants.Type.MOUSE ? GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS : InputConstants.isKeyDown(window, key.getValue());
    }

    /** FTB Chunks keeps each part of its map for five minutes: 4 MB each, 80 of them after a flight. The map on the screen is JourneyMap's. */
    @SubscribeEvent
    public static void forgetClaimMap(TickEvent.ClientTickEvent e) {
        var mc = Minecraft.getInstance();
        if (e.phase == TickEvent.Phase.START || mc.player == null || mc.screen != null || mc.player.tickCount % 200 != 0 || !ModList.get().isLoaded("ftbchunks")) return;
        MapManager.getInstance().ifPresent(m -> m.releaseStaleRegionData(30_000));
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        if (e.getEntity() == null || Minecraft.getInstance().screen == null) return;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(e.getItemStack().getItem());
        String key = "sithcompanion.explain." + id.getNamespace() + "." + id.getPath();
        if (!held()) {
            if (I18n.exists(key)) e.getToolTip().add(Component.translatable("sithcompanion.explain.hint", EXPLAIN.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        if (I18n.exists(key)) e.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.YELLOW));
        List<Quest> q = wanted(e.getItemStack());
        for (Quest x : q.subList(0, Math.min(3, q.size()))) e.getToolTip().add(Component.translatable("sithcompanion.explain.quest", x.getTitle()).withStyle(ChatFormatting.AQUA));
        if (!q.isEmpty()) e.getToolTip().add(Component.translatable("sithcompanion.explain.open").withStyle(ChatFormatting.DARK_AQUA));
        else if (!I18n.exists(key)) e.getToolTip().add(Component.translatable("sithcompanion.explain.nothing").withStyle(ChatFormatting.GRAY));
    }

    /** Shift and the key open the quest itself. */
    @SubscribeEvent
    public static void press(ScreenEvent.KeyPressed.Post e) {
        if (EXPLAIN.matches(e.getKeyCode(), e.getScanCode())) openQuest(e.getScreen());
    }

    @SubscribeEvent
    public static void click(ScreenEvent.MouseButtonPressed.Post e) {
        if (EXPLAIN.matchesMouse(e.getButton())) openQuest(e.getScreen());
    }

    private static void openQuest(Screen screen) {
        if (!Screen.hasShiftDown()) return;
        if (!(screen instanceof AbstractContainerScreen<?> s) || s.getSlotUnderMouse() == null) return;
        List<Quest> q = wanted(s.getSlotUnderMouse().getItem());
        if (!q.isEmpty()) ClientQuestFile.openBookToQuestObject(q.get(0).id);
    }

    /** Once: the waypoint key of JourneyMap moves to Ctrl+B. FTB Quests ships without a key. It gets L once; vanilla uses that for advancements, which the quests replace. */
    @SubscribeEvent
    public static void questKey(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (checkedQuestKey || mc.player == null) return;
        checkedQuestKey = true;
        KeyMapping quests = FTBQuestsClient.KEY_QUESTS;
        if (Config.QUEST_KEY_GIVEN.get()) return;
        Config.QUEST_KEY_GIVEN.set(true);
        Config.QUEST_KEY_GIVEN.save();
        for (KeyMapping k : mc.options.keyMappings) // B opens the backpack, and must not ask for a waypoint too
            if (k.getName().equals("key.journeymap.create_waypoint") && k.isDefault()) k.setKeyModifierAndCode(KeyModifier.CONTROL, k.getKey());
        mc.options.save();
        KeyMapping.resetMapping();
        if (quests == null || !quests.isUnbound()) return;
        InputConstants.Key l = InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_L);
        if (mc.options.keyAdvancements.getKey().equals(l)) mc.options.setKey(mc.options.keyAdvancements, InputConstants.UNKNOWN);
        mc.options.setKey(quests, l);
        KeyMapping.resetMapping();
    }

    private Client() {}
}
