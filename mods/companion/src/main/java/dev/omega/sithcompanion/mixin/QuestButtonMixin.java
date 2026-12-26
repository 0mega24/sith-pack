package dev.omega.sithcompanion.mixin;

import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestButton;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.omega.sithcompanion.client.QuestLabel;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The name of a quest stands under its icon, so a page can be read without a mouse. */
@Mixin(value = QuestButton.class, remap = false)
public class QuestButtonMixin {
    @Shadow @Final protected QuestScreen questScreen;
    @Shadow @Final Quest quest;

    @Inject(method = "draw", at = @At("TAIL"))
    private void sithcompanion$label(GuiGraphics g, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        TeamData team = ClientQuestFile.INSTANCE.selfTeamData;
        if (team == null || quest.getChapter().getImages().size() != 1) return;
        int color = team.isCompleted(quest) ? 0x8FD97A : team.canStartTasks(quest) && team.areDependenciesComplete(quest) ? 0xF3E8D2 : 0x9A8A80;
        QuestLabel.draw(g, quest, x + w / 2f, y + h, questScreen.getZoom(), color);
    }
}
