package dev.omega.sithcompanion.mixin;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestButton;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.omega.sithcompanion.Config;
import dev.omega.sithcompanion.client.FloatingItem;
import dev.omega.sithcompanion.client.QuestLabel;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The name of a quest stands under its icon, so a page can be read without a mouse. */
@Mixin(value = QuestButton.class, remap = false)
public class QuestButtonMixin {
    @Shadow @Final protected QuestScreen questScreen;
    @Shadow @Final Quest quest;

    /** The first icon is the one of the quest. The others are small marks on it. */
    @Redirect(method = "draw", at = @At(value = "INVOKE", ordinal = 0, target =
        "Ldev/ftb/mods/ftblibrary/icon/Icon;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"))
    private void sithcompanion$float(Icon icon, GuiGraphics g, int x, int y, int w, int h) {
        if (Config.FLOATING_ITEMS.get() && icon instanceof ItemIcon item && FloatingItem.isOurs(item.getStack())) FloatingItem.draw(g, item.getStack(), w, h, quest.id);
        else icon.draw(g, x, y, w, h);
    }

    @Inject(method = "draw", at = @At("TAIL"))
    private void sithcompanion$label(GuiGraphics g, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        TeamData team = ClientQuestFile.INSTANCE.selfTeamData;
        if (!Config.QUEST_NAMES.get() || team == null || quest.getChapter().getImages().size() != 1) return;
        int color = team.isCompleted(quest) ? 0x8FD97A : team.canStartTasks(quest) && team.areDependenciesComplete(quest) ? 0xF3E8D2 : 0x9A8A80;
        QuestLabel.draw(g, quest, x + w / 2f, y + h, questScreen.getZoom(), color);
    }
}
