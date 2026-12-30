package dev.omega.sithcompanion.client;

import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.ToolTuning;
import dev.omega.sithcompanion.ToolTuning.Perk;
import dev.omega.sithcompanion.curio.CurioItem;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** The tool in the hand, or a curio with one slot for its next part. For a tool: its ten upgrades on top, the next material on the left, the perks on the right. */
public class ToolScreen extends Screen {
    private static final int W = 278, H = 186, LEFT = 82;
    private static final int STEEL = 0xFF2B2F36, STEEL_LIGHT = 0xFF4A505B, STEEL_DARK = 0xFF16181C, WELL = 0xFF1D2025, GLOW = 0xFFFFB347, READY = 0xFF7FE0A0, TEXT = 0xFFE8E6E1, DIM = 0xFF9BA1AB;

    private final BlockPos table;
    private int left, top;
    private Button upgrade, reset;

    private ToolScreen(BlockPos table) {
        super(Component.translatable("sithcompanion.tool.title"));
        this.table = table;
    }

    public static void open(BlockPos table) {
        Minecraft.getInstance().setScreen(new ToolScreen(table));
    }

    private ItemStack tool() {
        return minecraft.player.getMainHandItem();
    }

    private boolean curio() {
        return tool().getItem() instanceof CurioItem;
    }

    private int have(Item i) {
        return minecraft.player.getInventory().countItem(i);
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        upgrade = addRenderableWidget(Button.builder(Component.translatable("sithcompanion.tool.upgrade"), b -> ToolTuning.ask(table, ToolTuning.UPGRADE)).bounds(left + 8, top + H - 27, LEFT - 10, 20).build());
        if (!curio()) for (Perk p : Perk.values()) addRenderableWidget(new PerkButton(p, left + LEFT + 6 + p.ordinal() % 2 * 93, top + 64 + p.ordinal() / 2 * 24));
        reset = addRenderableWidget(Button.builder(Component.translatable("sithcompanion.tool.reset"), b -> ToolTuning.ask(table, ToolTuning.RESET)).bounds(left + W - 58, top + H - 22, 50, 16).build());
        reset.visible = !curio();
        tick();
    }

    @Override
    public void tick() {
        if (!ToolTuning.isTool(tool()) && !curio() || reset.visible == curio() || minecraft.player.distanceToSqr(Vec3.atCenterOf(table)) > 100) {
            onClose();
            return;
        }
        Item next = ToolTuning.next(tool());
        upgrade.active = next != Items.AIR && (minecraft.player.getAbilities().instabuild || have(next) > 0);
        reset.active = ToolTuning.points(tool()) < ToolTuning.level(tool());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float part) {
        renderBackground(g);
        ItemStack s = tool();
        boolean curio = curio();
        int level = curio ? CurioItem.grade(s) - 1 : ToolTuning.level(s), points = ToolTuning.points(s);
        plate(g, left, top, W, H, STEEL, STEEL_LIGHT, STEEL_DARK);
        g.drawString(font, font.plainSubstrByWidth(s.getHoverName().getString(), W - 90), left + 9, top + 8, TEXT, false);
        Component l = curio ? Component.translatable("sithcompanion.curio.grade", level + 1, tiers(s).size() + 1) : Component.translatable("sithcompanion.tool.speed", String.format("%.1f", ToolTuning.speed(s)));
        g.drawString(font, l, left + W - 9 - font.width(l), top + 8, GLOW, false);

        List<? extends String> tiers = tiers(s);
        int step = Math.min(26, (W - 16) / Math.max(1, tiers.size()));
        ItemStack under = ItemStack.EMPTY;
        for (int i = 0; i < tiers.size(); i++) {
            Item m = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(tiers.get(i)));
            int x = left + 10 + i * step, y = top + 21;
            if (i > 0) g.fill(x - step + 20, y + 9, x, y + 11, i <= level ? GLOW : STEEL_DARK);
            if (i == level) g.fill(x - 1, y - 1, x + 21, y + 21, READY);
            plate(g, x, y, 20, 20, i < level ? 0xFF5A4322 : WELL, STEEL_DARK, i < level ? GLOW : STEEL_LIGHT);
            if (m == null) continue;
            ItemStack k = m.getDefaultInstance();
            g.renderItem(k, x + 2, y + 2);
            if (i > level) g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x + 2, y + 2, x + 18, y + 18, 0x90202329);
            if (mx >= x && mx < x + 20 && my >= y && my < y + 20) under = k;
        }

        plate(g, left + 8, top + 50, LEFT - 10, 62, WELL, STEEL_DARK, STEEL_LIGHT);
        g.pose().pushPose();
        g.pose().translate(left + 8 + (LEFT - 10) / 2F - 24, top + 57, 0);
        g.pose().scale(3, 3, 3);
        g.renderItem(s, 0, 0);
        g.pose().popPose();
        Item next = ToolTuning.next(s);
        if (next == Items.AIR) g.drawCenteredString(font, Component.translatable(curio ? "sithcompanion.curio.full" : "sithcompanion.tool.top"), left + 8 + (LEFT - 10) / 2, top + 130, GLOW);
        else {
            int have = have(next), x = left + 10, y = top + 126;
            g.drawString(font, Component.translatable(curio ? "sithcompanion.curio.part" : "sithcompanion.tool.next"), x, top + 116, DIM, false);
            plate(g, x, y, 20, 20, WELL, STEEL_DARK, STEEL_LIGHT);
            g.renderItem(next.getDefaultInstance(), x + 2, y + 2);
            g.drawString(font, Component.translatable("sithcompanion.tool.have", have), x + 25, y + 6, have > 0 ? READY : 0xFFFF8A73, false);
            if (mx >= x && mx < x + 20 && my >= y && my < y + 20) under = next.getDefaultInstance();
        }
        Component p = Component.translatable("sithcompanion.tool.points", points);
        if (curio) compare(g, s);
        else g.drawString(font, p, left + LEFT + 6, top + 51, points > 0 ? READY : DIM, false);
        super.render(g, mx, my, part);
        if (!under.isEmpty()) g.renderTooltip(font, under, mx, my);
    }

    private static List<? extends String> tiers(ItemStack s) {
        return s.getItem() instanceof CurioItem c ? c.kind.parts.items : Config.GUN_TIERS.get();
    }

    /** What the curio does now, and with the next part in it. */
    private void compare(GuiGraphics g, ItemStack s) {
        int x = left + LEFT + 6, y = top + 51, w = W - LEFT - 15;
        ItemStack then = s.copy();
        CurioItem.raise(then);
        for (ItemStack i : CurioItem.next(s) == Items.AIR ? List.of(s) : List.of(s, then)) {
            g.drawString(font, Component.translatable(i == s ? "sithcompanion.curio.now" : "sithcompanion.curio.then"), x, y, i == s ? DIM : READY, false);
            y += 11;
            for (Component c : ((CurioItem) i.getItem()).facts(i)) for (var row : font.split(c, w)) {
                g.drawString(font, row, x, y, TEXT, false);
                y += 9;
            }
            y += 6;
        }
    }

    private static void plate(GuiGraphics g, int x, int y, int w, int h, int in, int light, int dark) {
        g.fill(x, y, x + w, y + h, dark);
        g.fill(x, y, x + w - 1, y + h - 1, light);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, in);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class PerkButton extends AbstractButton {
        private final Perk perk;

        PerkButton(Perk perk, int x, int y) {
            super(x, y, 90, 22, perk.title());
            this.perk = perk;
            setTooltip(Tooltip.create(Component.empty().append(perk.title()).append("\n").append(perk.about().copy().withStyle(net.minecraft.ChatFormatting.GRAY)).append("\n")
                .append(Component.translatable(perk.ranks > 1 ? "sithcompanion.tool.cost.rank" : "sithcompanion.tool.cost", perk.cost).withStyle(net.minecraft.ChatFormatting.GREEN))));
        }

        @Override
        public void onPress() {
            ToolTuning.ask(table, perk.ordinal());
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float part) {
            int rank = ToolTuning.rank(tool(), perk);
            boolean full = rank >= perk.ranks, can = !full && ToolTuning.points(tool()) >= perk.cost;
            plate(g, getX(), getY(), width, height, isHoveredOrFocused() && can ? 0xFF3D5448 : rank > 0 ? 0xFF4A3A22 : 0xFF343942, rank > 0 ? GLOW : can ? READY : STEEL_LIGHT, STEEL_DARK);
            g.renderItem(perk.icon.getDefaultInstance(), getX() + 2, getY() + 3);
            g.drawString(font, getMessage(), getX() + 19, getY() + 3, rank > 0 || can ? TEXT : DIM, false);
            String cost = String.valueOf(perk.cost);
            if (!full) g.drawString(font, cost, getX() + width - 4 - font.width(cost), getY() + 13, can ? READY : DIM, false);
            for (int i = 0; i < perk.ranks; i++) g.fill(getX() + 19 + i * 9, getY() + 14, getX() + 26 + i * 9, getY() + 17, i < rank ? GLOW : STEEL_DARK);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }
}
