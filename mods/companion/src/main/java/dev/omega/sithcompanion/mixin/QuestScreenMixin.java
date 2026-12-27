package dev.omega.sithcompanion.mixin;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.ChapterImage;
import dev.omega.sithcompanion.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A page of the quest book opens in the middle of the free space, at the largest zoom that shows all of it. FTB Quests
 * puts it in the middle of the screen, half under the chapter list. Only for a page with one picture behind it.
 */
@Mixin(value = QuestScreen.class, remap = false)
public abstract class QuestScreenMixin {
    @Shadow int zoom;
    @Shadow Chapter selectedChapter;
    @Shadow @Final ChapterPanel chapterPanel;
    @Shadow @Final public QuestPanel questPanel;
    @Unique private Chapter sithcompanion$fitted;
    @Unique private int sithcompanion$width;

    /** On a tick, because the first page is chosen before the screen has a size. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void sithcompanion$fit(CallbackInfo ci) {
        QuestScreen screen = (QuestScreen) (Object) this;
        if (!Config.FIT_PAGE.get() || selectedChapter == null || screen.isViewingQuest() || selectedChapter == sithcompanion$fitted && screen.width == sithcompanion$width) return;
        sithcompanion$fitted = selectedChapter;
        sithcompanion$width = screen.width;
        if (selectedChapter.getImages().size() != 1 || ClientQuestFile.INSTANCE.canEdit()) return;
        ChapterImage page = selectedChapter.getImages().get(0);
        int left = ClientQuestFile.INSTANCE.selfTeamData.isChapterPinned(Minecraft.getInstance().player) ? chapterPanel.width : 20;
        int right = screen.width - 20;
        double fit = Math.min((right - left - 8) / page.getWidth(), (screen.height - 8) / page.getHeight()) / 1.5;
        zoom = Mth.clamp((int) fit, 5, 20);
        questPanel.resetScroll();
        questPanel.scrollTo(page.getX(), page.getY());
        questPanel.setScrollX(questPanel.getScrollX() + (screen.width - left - right) / 2.0);
        double over = page.getHeight() * zoom * 1.5 + 8 - screen.height;
        if (over > 0) questPanel.setScrollY(questPanel.getScrollY() - over / 2); // too tall: start at the top
    }
}
