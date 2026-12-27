package dev.omega.sithcompanion.item;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Force;
import dev.omega.sithcompanion.Force.Power;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Teaches the next power on its list. Only the light one knows how to heal, only the dark one has the lightning. */
public class HolocronItem extends Item {
    private final List<Power> powers;

    public HolocronItem(boolean dark) {
        super(new Properties().stacksTo(16).rarity(Rarity.RARE));
        powers = List.of(Power.PUSH, Power.PULL, Power.LEAP, Power.SENSE, dark ? Power.LIGHTNING : Power.HEAL);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player by, InteractionHand hand) {
        ItemStack s = by.getItemInHand(hand);
        if (by instanceof ServerPlayer p) {
            Power w = Force.learn(p, powers);
            p.sendSystemMessage(w == null ? Component.translatable("sithcompanion.holocron.deeper")
                : Component.translatable("sithcompanion.holocron.learned", w.title().copy().withStyle(ChatFormatting.AQUA), Component.translatable("sithcompanion.force." + w.id() + ".about")));
            p.sendSystemMessage(Component.translatable("sithcompanion.holocron.keys", Component.keybind("key.sithcompanion.force_wheel"), Component.keybind("key.sithcompanion.force_use")).withStyle(ChatFormatting.GRAY));
            level.playSound(null, p.blockPosition(), Companion.HOLOCRON.get(), SoundSource.PLAYERS, 1, powers.contains(Power.HEAL) ? 1 : 0.75F);
            p.serverLevel().sendParticles(ParticleTypes.ENCHANT, p.getX(), p.getY() + 1.6, p.getZ(), 60, 0.4, 0.4, 0.4, 0.6);
            if (!p.getAbilities().instabuild) s.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("sithcompanion.holocron.use").withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("sithcompanion.holocron.next").withStyle(ChatFormatting.GRAY));
        for (Power p : powers) tip.add(Component.literal("- ").append(p.title()).withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.translatable("sithcompanion.holocron.full").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("sithcompanion.holocron.keys", Component.keybind("key.sithcompanion.force_wheel"), Component.keybind("key.sithcompanion.force_use")).withStyle(ChatFormatting.GRAY));
    }
}
