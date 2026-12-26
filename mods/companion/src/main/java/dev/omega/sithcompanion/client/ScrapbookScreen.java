package dev.omega.sithcompanion.client;

import com.mojang.math.Axis;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Scrapbook.Kind;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/** The scrapbook as a photo album: four photos on a spread, tabs for each kind, and a line to write your own. */
public class ScrapbookScreen extends Screen {
    private static final int W = 312, H = 196, PHOTO_W = 54, PHOTO_H = 62, ROW = 88;
    private static final int LEATHER = 0xFF4C2B1A, LEATHER_DARK = 0xFF2F1A10, PAPER = 0xFFF1E6C8, PAPER_EDGE = 0xFFCDBB92, INK = 0xFF4A3524, FADED = 0xFF9A8660;
    /** The sky in a photo, top and bottom, by kind. */
    private static final int[][] SKY = {{0xFFFFE08A, 0xFFE9A13B}, {0xFF9AD4F5, 0xFF7CC36A}, {0xFF6D1216, 0xFF1B0826}, {0xFFE9DFC2, 0xFFCFB98A}};
    private static final int[] TAPE = {0xB0F2C14A, 0xB082BD6B, 0xB0C23430, 0xB07CA9DC};

    private final List<CompoundTag> all = new ArrayList<>();
    private final List<CompoundTag> shown = new ArrayList<>();
    private final Map<String, LivingEntity> models = new HashMap<>();
    private Kind tab;
    private int spread, left, top;
    private EditBox line;

    public ScrapbookScreen(ItemStack book) {
        super(Component.translatable("item.sithcompanion.scrapbook"));
        if (book.hasTag()) book.getTag().getList("Pages", Tag.TAG_COMPOUND).forEach(t -> all.add((CompoundTag) t));
        filter(null);
    }

    private void filter(Kind k) {
        tab = k;
        shown.clear();
        for (CompoundTag t : all) if (k == null || kind(t) == k) shown.add(t);
        spread = last();
    }

    private static Kind kind(CompoundTag t) {
        for (Kind k : Kind.values()) if (k.name().equals(t.getString("Kind"))) return k;
        return Kind.NOTE;
    }

    private int last() {
        return Math.max(0, (shown.size() - 1) / 4);
    }

    @Override
    protected void init() {
        left = Math.min((width - W) / 2, width - W - 22); // the tabs stay on a narrow screen
        top = Math.max(4, (height - H - 28) / 2);
        String typed = line == null ? "" : line.getValue();
        line = addRenderableWidget(new EditBox(font, left + 24, top + H + 8, W - 92, 16, Component.translatable("sithcompanion.scrap.write")));
        line.setMaxLength(200);
        line.setHint(Component.translatable("sithcompanion.scrap.write").withStyle(s -> s.withColor(0x9A8660)));
        line.setValue(typed);
        addRenderableWidget(Button.builder(Component.translatable("sithcompanion.scrap.add"), b -> write()).bounds(left + W - 62, top + H + 6, 40, 20).build());
    }

    private void write() {
        String s = line.getValue().trim();
        if (s.isEmpty() || minecraft.player == null) return;
        minecraft.player.connection.sendCommand("scrapbook " + s);
        CompoundTag t = new CompoundTag(); // the item gets the real one a second later
        String me = minecraft.player.getGameProfile().getName();
        t.putLong("Day", minecraft.player.level().getDayTime() / 24000 + 1);
        t.putString("Kind", Kind.NOTE.name());
        t.putString("Photo", "face:" + me);
        t.putString("Who", me);
        t.putString("Text", Component.Serializer.toJson(Component.literal(s)));
        t.putLong("Pos", minecraft.player.blockPosition().asLong());
        all.add(t);
        line.setValue("");
        filter(tab == null || tab == Kind.NOTE ? tab : null);
        rustle();
    }

    private void turn(int by) {
        int to = Mth.clamp(spread + by, 0, last());
        if (to == spread) return;
        spread = to;
        rustle();
    }

    private void rustle() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float part) {
        renderBackground(g);
        tabs(g, mx, my);
        box(g, left, top, W, H, LEATHER, LEATHER_DARK);
        for (int s = 0; s < 2; s++) {
            int x = left + 6 + s * (W / 2 - 5);
            for (int i = 2; i >= 0; i--) g.fill(x + (s == 0 ? -i : i), top + 6 + i, x + W / 2 - 7 + (s == 0 ? -i : i), top + H - 6 + i, i == 0 ? PAPER : PAPER_EDGE);
        }
        for (int i = 0; i < 8; i++) { // the fold
            int a = (8 - i) * 7 << 24;
            g.fill(left + W / 2 - 1 - i, top + 6, left + W / 2 - i, top + H - 6, a);
            g.fill(left + W / 2 + i, top + 6, left + W / 2 + 1 + i, top + H - 6, a);
        }
        if (shown.isEmpty()) g.drawWordWrap(font, Component.translatable(all.isEmpty() ? "sithcompanion.scrap.empty" : "sithcompanion.scrap.none"), left + 24, top + 80, 110, FADED);
        CompoundTag under = null;
        for (int i = 0; i < 4 && spread * 4 + i < shown.size(); i++) {
            CompoundTag t = shown.get(spread * 4 + i);
            int x = left + 12 + i / 2 * (W / 2 - 3), y = top + 10 + i % 2 * ROW;
            if (entry(g, t, x, y, i % 2 == 1, mx, my)) under = t;
        }
        arrow(g, false, mx, my);
        arrow(g, true, mx, my);
        super.render(g, mx, my, part);
        if (under != null) g.renderTooltip(font, font.split(text(under), 200), mx, my);
        for (int i = 0; i <= Kind.values().length; i++) {
            if (overTab(i, mx, my)) g.renderTooltip(font, Component.translatable("sithcompanion.scrap.tab." + (i == 0 ? "all" : Kind.values()[i - 1].name().toLowerCase(java.util.Locale.ROOT))), mx, my);
        }
    }

    /** One photo with its words. True when the words did not fit and the mouse is on them. */
    private boolean entry(GuiGraphics g, CompoundTag t, int x, int y, boolean mirrored, int mx, int my) {
        Kind k = kind(t);
        int photo = mirrored ? x + 82 : x + 2, words = mirrored ? x : x + PHOTO_W + 8, wide = 138 - PHOTO_W - 8;
        float tilt = (Math.floorMod(t.getString("Text").hashCode(), 7) - 3) * 0.9F;
        g.pose().pushPose();
        g.pose().translate(photo + PHOTO_W / 2F, y + 4 + PHOTO_H / 2F, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(tilt));
        g.pose().translate(-PHOTO_W / 2F, -PHOTO_H / 2F, 0);
        g.fill(2, 2, PHOTO_W + 2, PHOTO_H + 2, 0x40000000);
        g.fill(0, 0, PHOTO_W, PHOTO_H, 0xFFFDFBF4);
        int[] sky = SKY[k.ordinal()];
        g.fillGradient(4, 4, PHOTO_W - 4, PHOTO_H - 14, sky[0], sky[1]);
        Component day = Component.translatable("sithcompanion.scrap.day", t.getLong("Day"));
        g.drawString(font, day, (PHOTO_W - font.width(day)) / 2, PHOTO_H - 11, INK, false);
        picture(g, t.getString("Photo"));
        g.pose().translate(0, 0, 200);
        g.fill(PHOTO_W / 2 - 10, -4, PHOTO_W / 2 + 10, 4, TAPE[k.ordinal()]);
        g.pose().popPose();

        List<FormattedCharSequence> l = font.split(text(t), wide);
        boolean cut = l.size() > 6;
        int ty = y + 6;
        for (int i = 0; i < Math.min(l.size(), 6); i++, ty += 9) g.drawString(font, l.get(i), words, ty, INK, false);
        if (cut) g.drawString(font, "...", words, ty - 3, FADED, false);
        BlockPos p = BlockPos.of(t.getLong("Pos"));
        String at = p.getX() + ", " + p.getY() + ", " + p.getZ();
        g.pose().pushPose();
        g.pose().translate(words, y + PHOTO_H + 4, 0);
        g.pose().scale(0.75F, 0.75F, 1);
        g.drawString(font, at, 0, 0, FADED, false);
        g.pose().popPose();
        return cut && mx >= words && mx < words + wide && my >= y && my < y + PHOTO_H;
    }

    private void picture(GuiGraphics g, String photo) {
        String id = photo.substring(photo.indexOf(':') + 1);
        int cx = PHOTO_W / 2, floor = PHOTO_H - 18;
        if (photo.startsWith("face:")) {
            PlayerInfo i = minecraft.getConnection() == null ? null : minecraft.getConnection().getPlayerInfo(id);
            PlayerFaceRenderer.draw(g, i == null ? DefaultPlayerSkin.getDefaultSkin(UUIDUtil.createOfflinePlayerUUID(id)) : i.getSkinLocation(), cx - 14, 11, 28);
            return;
        }
        LivingEntity e = photo.startsWith("entity:") ? models.computeIfAbsent(id, this::model) : null;
        if (e != null) {
            float size = Math.max(e.getBbHeight(), e.getBbWidth() * 1.3F);
            InventoryScreen.renderEntityInInventoryFollowsAngle(g, cx, floor, (int) Math.max(4, 30 / size), 0.6F, -0.1F, e);
            return;
        }
        ItemStack s = photo.startsWith("item:") ? new ItemStack(ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id))) : ItemStack.EMPTY;
        g.pose().pushPose();
        g.pose().translate(cx - 16, 10, 0);
        g.pose().scale(2, 2, 1);
        g.renderItem(s.isEmpty() ? Items.FEATHER.getDefaultInstance() : s, 0, 0);
        g.pose().popPose();
    }

    private LivingEntity model(String id) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.tryParse(id));
        Entity e = type == null || minecraft.level == null ? null : type.create(minecraft.level);
        return e instanceof LivingEntity l ? l : null;
    }

    private static Component text(CompoundTag t) {
        Component c = Component.Serializer.fromJson(t.getString("Text"));
        return c == null ? Component.empty() : c;
    }

    private static void box(GuiGraphics g, int x, int y, int w, int h, int in, int edge) {
        g.fill(x + 1, y, x + w - 1, y + h, edge);
        g.fill(x, y + 1, x + w, y + h - 1, edge);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, in);
    }

    // ---- tabs and arrows

    private boolean overTab(int i, double mx, double my) {
        return mx >= left + W && mx < left + W + 22 && my >= top + 12 + i * 25 && my < top + 34 + i * 25;
    }

    private void tabs(GuiGraphics g, int mx, int my) {
        ItemStack[] icon = {Companion.SCRAPBOOK.get().getDefaultInstance(), Items.GOLD_INGOT.getDefaultInstance(), Items.BONE.getDefaultInstance(),
            Items.SKELETON_SKULL.getDefaultInstance(), Items.FEATHER.getDefaultInstance()};
        for (int i = 0; i < icon.length; i++) {
            boolean on = i == 0 ? tab == null : tab == Kind.values()[i - 1];
            int y = top + 12 + i * 25, x = left + W - (on ? 2 : 6);
            box(g, x, y, 24, 22, on ? PAPER : overTab(i, mx, my) ? 0xFFD6C49A : PAPER_EDGE, LEATHER_DARK);
            g.renderItem(icon[i], x + 5, y + 3);
        }
    }

    private boolean overArrow(boolean next, double mx, double my) {
        int x = next ? left + W - 24 : left + 8;
        return (next ? spread < last() : spread > 0) && mx >= x && mx < x + 16 && my >= top + H - 18 && my < top + H - 5;
    }

    private void arrow(GuiGraphics g, boolean next, int mx, int my) {
        if (next ? spread >= last() : spread <= 0) return;
        int x = next ? left + W - 14 : left + 14, y = top + H - 12, c = overArrow(next, mx, my) ? 0xFFC23430 : INK;
        for (int i = 0; i < 5; i++) g.fill(next ? x - i : x + i, y - i, (next ? x - i : x + i) + 1, y + i + 1, c);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (boolean next : new boolean[] {false, true}) {
            if (overArrow(next, mx, my)) {
                turn(next ? 1 : -1);
                return true;
            }
        }
        for (int i = 0; i <= Kind.values().length; i++) {
            if (overTab(i, mx, my)) {
                filter(i == 0 ? null : Kind.values()[i - 1]);
                rustle();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double by) {
        turn(by > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (line.isFocused()) {
            if (key == 257 || key == 335) { // enter
                write();
                return true;
            }
        } else if (key == 262 || key == 263) { // arrows
            turn(key == 262 ? 1 : -1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void tick() {
        line.tick();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
