package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.reward.ItemReward;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** The text under a quest icon: its name, and for a quest that repeats the coins it takes or pays. */
public final class QuestLabel {
    private static final float SCALE = 0.05f; // text size for one step of zoom
    private static final int WIDTH = 78; // in text pixels: one column of quests/build.py, less a gap
    private static final int LINES = 2;

    public static void draw(GuiGraphics g, Quest quest, float x, float y, int zoom, int color) {
        Font font = Minecraft.getInstance().font;
        float scale = zoom * SCALE;
        g.pose().pushPose();
        g.pose().translate(x, y + zoom * 0.12f, 0);
        g.pose().scale(scale, scale, 1);
        List<FormattedText> lines = font.getSplitter().splitLines(quest.getTitle(), WIDTH, quest.getTitle().getStyle());
        ItemStack coins = quest.canBeRepeated() ? coins(quest) : ItemStack.EMPTY;
        int top = 0;
        for (int i = 0; i < Math.min(lines.size(), LINES); i++) {
            FormattedText line = lines.get(i);
            if (i == LINES - 1 && lines.size() > LINES) line = FormattedText.composite(font.substrByWidth(line, WIDTH - 6), FormattedText.of("..."));
            FormattedCharSequence text = Language.getInstance().getVisualOrder(line);
            g.drawString(font, text, -font.width(text) / 2, top, color, true);
            top += 9;
        }
        if (!coins.isEmpty()) {
            String n = Integer.toString(coins.getCount());
            int left = -(font.width(n) + 13) / 2;
            g.drawString(font, n, left, top + 2, 0xFFD27A, true);
            g.pose().translate(left + font.width(n) + 1, top, 0);
            g.pose().scale(0.75f, 0.75f, 0.75f);
            g.renderItem(coins, 0, 0);
        }
        g.pose().popPose();
        RenderSystem.enableBlend(); // text turns it off, and the next button draws a see-through plate
        RenderSystem.defaultBlendFunc();
    }

    private static ItemStack coins(Quest quest) {
        for (var task : quest.getTasks()) if (task instanceof ItemTask t && isCoin(t.getItemStack())) return t.getItemStack().copyWithCount((int) t.getMaxProgress());
        for (var reward : quest.getRewards()) if (reward instanceof ItemReward r && isCoin(r.getItem())) return r.getItem().copyWithCount(r.getCount());
        return ItemStack.EMPTY;
    }

    private static boolean isCoin(ItemStack stack) {
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && id.getNamespace().equals("kubejs") && id.getPath().endsWith("_coin");
    }

    private QuestLabel() {}
}
