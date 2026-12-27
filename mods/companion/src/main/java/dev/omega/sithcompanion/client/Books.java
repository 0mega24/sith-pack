package dev.omega.sithcompanion.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.omega.sithcompanion.Companion;
import dev.shadowsoffire.apotheosis.ench.asm.EnchHooks;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Enchanted books: each enchantment has its own cover color and a small item, and the level stands on the book. The list, the model and the textures are the resource pack packs/books: without it the books are the vanilla ones. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Books implements ResourceManagerReloadListener, IItemDecorator {
    private static final int BROWN = 0x654B17, WHITE = 0xFFFFFFFF, GOLD = 0xFFFFD746, SHADOW = 0xFF1A1420;
    /** Rows of each letter, eight dots tall. A dot is about half a pixel of the book, like the dots of the small item. */
    private static final Map<Character, String[]> LETTERS = Map.of(
        'I', "### .#. .#. .#. .#. .#. .#. ###".split(" "),
        'V', "#...# #...# #...# #...# .#.#. .#.#. ..#.. ..#..".split(" "),
        'X', "#...# #...# .#.#. ..#.. ..#.. .#.#. #...# #...#".split(" "),
        'L', "#... #... #... #... #... #... #... ####".split(" "),
        'C', ".###. #...# #.... #.... #.... #.... #...# .###.".split(" "),
        'D', "####. #...# #...# #...# #...# #...# #...# ####.".split(" "),
        'M', "#.....# ##...## #.#.#.# #..#..# #.....# #.....# #.....# #.....#".split(" "),
        '+', "..... ..... ..#.. ..#.. ##### ..#.. ..#.. .....".split(" "));
    private static final int TALL = 8;
    private static final int[] VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] SIGNS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    private static final ResourceLocation MODEL = Companion.id("item/enchanted_book"), LIST = Companion.id("enchanted_books.json");

    private record Look(ItemStack item, int color) {}

    private static final Map<ResourceLocation, Look> LOOKS = new HashMap<>();

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener(new Books());
    }

    @SubscribeEvent
    public static void decorate(RegisterItemDecorationsEvent e) {
        e.register(Items.ENCHANTED_BOOK, new Books());
    }

    /** The book in two layers, so that only the cover takes the color. By code: a model for a vanilla item would lose to the vanilla resources in this pack. */
    @SubscribeEvent
    public static void model(ModelEvent.RegisterAdditional e) {
        if (Minecraft.getInstance().getResourceManager().getResource(LIST).isPresent()) e.register(MODEL);
    }

    @SubscribeEvent
    public static void model(ModelEvent.ModifyBakingResult e) {
        if (Minecraft.getInstance().getResourceManager().getResource(LIST).isEmpty()) return;
        BakedModel book = e.getModels().get(MODEL);
        if (book != null) e.getModels().put(new ModelResourceLocation("minecraft", "enchanted_book", "inventory"), book);
    }

    @SubscribeEvent
    public static void color(RegisterColorHandlersEvent.Item e) {
        e.register((stack, layer) -> layer == 0 ? cover(stack) : -1, Items.ENCHANTED_BOOK);
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        LOOKS.clear();
        manager.getResource(LIST).ifPresent(r -> {
            try (Reader in = r.openAsReader()) {
                JsonParser.parseReader(in).getAsJsonObject().asMap().forEach((id, v) -> {
                    JsonObject o = v.getAsJsonObject();
                    ItemStack item = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(o.get("item").getAsString()))); // air when the mod is not there
                    LOOKS.put(new ResourceLocation(id), new Look(item, Integer.parseInt(o.get("color").getAsString().substring(1), 16)));
                });
            } catch (Exception x) {
                throw new IllegalStateException("enchanted_books.json", x);
            }
        });
    }

    /** Is a pack with the list loaded? */
    public static boolean on() {
        return !LOOKS.isEmpty();
    }

    private static ResourceLocation id(ListTag books) {
        return EnchantmentHelper.getEnchantmentId(books.getCompound(0));
    }

    private static int cover(ItemStack stack) {
        if (!on()) return -1;
        ListTag l = EnchantedBookItem.getEnchantments(stack);
        if (l.isEmpty() || id(l) == null) return BROWN;
        Look look = LOOKS.get(id(l));
        return look != null ? look.color : id(l).hashCode() & 0x7F7F7F | 0x404040; // a mod that is not in the list still gets a color
    }

    static String roman(int n) {
        if (n > 3999) return "MMM+";
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < VALUES.length; i++) for (; n >= VALUES[i]; n -= VALUES[i]) s.append(SIGNS[i]);
        return s.toString();
    }

    private static int width(String s) {
        return s.chars().map(c -> LETTERS.get((char) c)[0].length() + 1).sum() - 1;
    }

    /** Long numbers go on two lines, with the ones below. */
    static List<String> lines(int level) {
        String all = roman(level);
        return width(all) <= 29 || level % 10 == 0 || level > 3999 ? List.of(all) : List.of(roman(level - level % 10), roman(level % 10));
    }

    private static void write(GuiGraphics g, String s, int x, int y, int color) {
        for (char c : s.toCharArray()) {
            String[] rows = LETTERS.get(c);
            for (int r = 0; r < rows.length; r++) for (int i = 0; i < rows[r].length(); i++)
                if (rows[r].charAt(i) == '#') g.fill(x + i, y + r, x + i + 1, y + r + 1, color);
            x += rows[0].length() + 1;
        }
    }

    /** With a dark edge on all sides: covers and pages are bright. */
    private static void edged(GuiGraphics g, String s, int x, int y, int color) {
        for (int dx = -1; dx < 2; dx++) for (int dy = -1; dy < 2; dy++) if (dx != 0 || dy != 0) write(g, s, x + dx, y + dy, SHADOW);
        g.pose().pushPose();
        g.pose().translate(0, 0, 1);
        write(g, s, x, y, color);
        g.pose().popPose();
    }

    @Override
    public boolean render(GuiGraphics g, Font font, ItemStack stack, int x, int y) {
        ListTag l = EnchantedBookItem.getEnchantments(stack);
        if (l.isEmpty() || !on()) return false;
        CompoundTag first = l.getCompound(0);
        Look look = LOOKS.get(id(l));
        if (look != null && !look.item.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(x, y, 100);
            g.pose().scale(.5f, .5f, .5f);
            g.renderItem(look.item, 0, 0);
            g.pose().popPose();
        }
        int level = EnchantmentHelper.getEnchantmentLevel(first);
        Enchantment ench = ForgeRegistries.ENCHANTMENTS.getValue(id(l));
        int max = ench == null ? 0 : EnchHooks.getMaxLevel(ench);
        double gui = Minecraft.getInstance().getWindow().getGuiScale();
        float dot = (float) (Math.max(1, Math.floor(gui / 2)) / gui); // whole pixels of the screen, or the strokes get uneven
        g.pose().pushPose();
        g.pose().translate(x + 16, y, 200);
        g.pose().scale(dot, dot, 1);
        int low = Math.round(16 / dot);
        g.drawManaged(() -> {
            if (l.size() > 1) edged(g, "+", -6, 1, WHITE);
            if (level < 1 || max == 1 && level == 1) return; // nothing to compare it with
            List<String> lines = lines(level);
            for (int i = 0; i < lines.size(); i++)
                edged(g, lines.get(i), -1 - width(lines.get(i)), low - 1 - TALL - (TALL + 1) * (lines.size() - 1 - i), level >= max ? GOLD : WHITE);
        });
        g.pose().popPose();
        return false;
    }
}
