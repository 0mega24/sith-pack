package dev.omega.sithcompanion;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The shared diary of a world. Every scrapbook shows the same pages. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public class Scrapbook extends SavedData {
    /** A written book can not show more than this. The oldest pages go first. */
    private static final int PAGES = 100;

    private final List<String> pages = new ArrayList<>();
    private final Set<String> seen = new HashSet<>();
    private int version = 1;

    public static Scrapbook of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Scrapbook::read, Scrapbook::new, "sithcompanion_scrapbook");
    }

    /** Adds a page the first time that something happens. */
    public void once(String key, Level level, Component text) {
        if (!seen.add(key)) return;
        add(level, text);
    }

    public void add(Level level, Component text) {
        Component page = Component.translatable("sithcompanion.scrap.day", level.getDayTime() / 24000 + 1).append("\n\n").append(text);
        pages.add(Component.Serializer.toJson(page));
        if (pages.size() > PAGES) pages.remove(0);
        version++;
        setDirty();
    }

    public void writeTo(ItemStack book) {
        CompoundTag t = book.getOrCreateTag();
        if (t.getInt("Version") == version && t.contains("pages")) return;
        ListTag l = new ListTag();
        if (pages.isEmpty()) l.add(StringTag.valueOf(Component.Serializer.toJson(Component.translatable("sithcompanion.scrap.empty"))));
        pages.forEach(p -> l.add(StringTag.valueOf(p)));
        t.put("pages", l);
        t.putInt("Version", version);
    }

    private static Scrapbook read(CompoundTag t) {
        Scrapbook s = new Scrapbook();
        t.getList("Pages", Tag.TAG_STRING).forEach(p -> s.pages.add(p.getAsString()));
        t.getList("Seen", Tag.TAG_STRING).forEach(p -> s.seen.add(p.getAsString()));
        s.version = Math.max(1, t.getInt("Version"));
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        ListTag p = new ListTag(), k = new ListTag();
        pages.forEach(x -> p.add(StringTag.valueOf(x)));
        seen.forEach(x -> k.add(StringTag.valueOf(x)));
        t.put("Pages", p);
        t.put("Seen", k);
        t.putInt("Version", version);
        return t;
    }

    private static Component place(BlockPos p) {
        return Component.literal("\n\n" + p.getX() + ", " + p.getY() + ", " + p.getZ());
    }

    @SubscribeEvent
    public static void woke(PlayerWakeUpEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !e.wakeImmediately()) {
            of(p.serverLevel()).once("sleep" + p.getUUID(), p.level(), Component.translatable("sithcompanion.scrap.sleep", p.getName()).append(place(p.blockPosition())));
        }
    }

    @SubscribeEvent
    public static void tamed(AnimalTameEvent e) {
        if (e.getTamer() instanceof ServerPlayer p) {
            of(p.serverLevel()).once("tame" + p.getUUID() + e.getAnimal().getType(), p.level(),
                Component.translatable("sithcompanion.scrap.tame", p.getName(), e.getAnimal().getType().getDescription()).append(place(p.blockPosition())));
        }
    }

    @SubscribeEvent
    public static void first(AdvancementEvent.AdvancementEarnEvent e) {
        DisplayInfo d = e.getAdvancement().getDisplay();
        if (d == null || d.isHidden() || !d.shouldAnnounceChat() || !(e.getEntity() instanceof ServerPlayer p)) return;
        of(p.serverLevel()).once("first" + e.getAdvancement().getId(), p.level(),
            Component.translatable("sithcompanion.scrap.first", p.getName(), d.getTitle()).append("\n\n").append(d.getDescription()));
    }

    /** One page for each new way to die. */
    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        LivingEntity who = e.getEntity();
        if (who instanceof ServerPlayer p && !e.isCanceled()) {
            of(p.serverLevel()).once("death" + p.getUUID() + e.getSource().getMsgId(), p.level(),
                e.getSource().getLocalizedDeathMessage(p).copy().append(place(p.blockPosition())));
        }
    }

    /** /scrapbook a line of your own */
    @SubscribeEvent
    public static void command(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("scrapbook").then(Commands.argument("text", StringArgumentType.greedyString()).executes(c -> {
            Player p = c.getSource().getPlayerOrException();
            of(c.getSource().getLevel()).add(p.level(), Component.literal(StringArgumentType.getString(c, "text") + "\n\n- ").append(p.getName()));
            c.getSource().sendSuccess(() -> Component.translatable("sithcompanion.scrap.written"), false);
            return 1;
        })));
    }
}
