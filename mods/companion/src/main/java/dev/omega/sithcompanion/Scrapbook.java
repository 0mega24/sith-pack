package dev.omega.sithcompanion;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** The shared diary of a world. Every scrapbook shows the same pages. */
@Mod.EventBusSubscriber(modid = Companion.ID)
public class Scrapbook extends SavedData {
    /** The item carries every page to the client. The oldest pages go first. */
    private static final int PAGES = 200;

    /** The tabs of the book. */
    public enum Kind { FIRST, FRIEND, OOPS, NOTE }

    private final List<CompoundTag> pages = new ArrayList<>();
    private final Set<String> seen = new HashSet<>();
    private int version = 1;

    public static Scrapbook of(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Scrapbook::read, Scrapbook::new, "sithcompanion_scrapbook");
    }

    /** Adds a page the first time that something happens. */
    public void once(String key, Player who, Kind kind, String photo, Component text) {
        if (seen.add(key)) add(who, kind, photo, text);
    }

    /** The photo is "item:ID", "entity:ID" or "face:NAME". */
    public void add(Player who, Kind kind, String photo, Component text) {
        CompoundTag t = new CompoundTag();
        t.putLong("Day", who.level().getDayTime() / 24000 + 1);
        t.putString("Kind", kind.name());
        t.putString("Photo", photo);
        t.putString("Who", who.getGameProfile().getName());
        t.putString("Text", Component.Serializer.toJson(text));
        t.putLong("Pos", who.blockPosition().asLong());
        pages.add(t);
        if (pages.size() > PAGES) pages.remove(0);
        version++;
        setDirty();
    }

    public void writeTo(ItemStack book) {
        CompoundTag t = book.getOrCreateTag();
        if (t.getInt("Version") == version && t.contains("Pages")) return;
        ListTag l = new ListTag();
        l.addAll(pages);
        t.put("Pages", l);
        t.putInt("Version", version);
    }

    static Scrapbook read(CompoundTag t) {
        Scrapbook s = new Scrapbook();
        t.getList("Pages", Tag.TAG_COMPOUND).forEach(p -> s.pages.add((CompoundTag) p));
        t.getList("Seen", Tag.TAG_STRING).forEach(p -> s.seen.add(p.getAsString()));
        s.version = Math.max(1, t.getInt("Version"));
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        ListTag p = new ListTag(), k = new ListTag();
        p.addAll(pages);
        seen.forEach(x -> k.add(StringTag.valueOf(x)));
        t.put("Pages", p);
        t.put("Seen", k);
        t.putInt("Version", version);
        return t;
    }

    @SubscribeEvent
    public static void woke(PlayerWakeUpEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !e.wakeImmediately() && !e.updateLevel()) {
            of(p.serverLevel()).once("sleep" + p.getUUID(), p, Kind.FIRST, "item:minecraft:red_bed", Component.translatable("sithcompanion.scrap.sleep", p.getName()));
        }
    }

    @SubscribeEvent
    public static void tamed(AnimalTameEvent e) {
        if (e.getTamer() instanceof ServerPlayer p) {
            of(p.serverLevel()).once("tame" + p.getUUID() + e.getAnimal().getType(), p, Kind.FRIEND, "entity:" + EntityType.getKey(e.getAnimal().getType()),
                Component.translatable("sithcompanion.scrap.tame", p.getName(), e.getAnimal().getType().getDescription()));
        }
    }

    @SubscribeEvent
    public static void first(AdvancementEvent.AdvancementEarnEvent e) {
        DisplayInfo d = e.getAdvancement().getDisplay();
        if (d == null || d.isHidden() || !d.shouldAnnounceChat() || !(e.getEntity() instanceof ServerPlayer p)) return;
        of(p.serverLevel()).once("first" + e.getAdvancement().getId(), p, Kind.FIRST, "item:" + ForgeRegistries.ITEMS.getKey(d.getIcon().getItem()),
            Component.translatable("sithcompanion.scrap.first", p.getName(), d.getTitle().copy().withStyle(s -> s.withColor(0x9C1D20))).append("\n").append(d.getDescription()));
    }

    /** One page for each new way to die. Last, because a totem or an armor can still say no. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent e) {
        LivingEntity who = e.getEntity();
        if (who instanceof ServerPlayer p && !e.isCanceled()) {
            of(p.serverLevel()).once("death" + p.getUUID() + e.getSource().getMsgId(), p, Kind.OOPS, killer(e.getSource()), e.getSource().getLocalizedDeathMessage(p));
        }
    }

    private static String killer(DamageSource s) {
        return s.getEntity() instanceof LivingEntity l && !(l instanceof Player) ? "entity:" + EntityType.getKey(l.getType()) : "item:minecraft:skeleton_skull";
    }

    /** /scrapbook a line of your own */
    @SubscribeEvent
    public static void command(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("scrapbook").then(Commands.argument("text", StringArgumentType.greedyString()).executes(c -> {
            Player p = c.getSource().getPlayerOrException();
            of(c.getSource().getLevel()).add(p, Kind.NOTE, "face:" + p.getGameProfile().getName(), Component.literal(StringArgumentType.getString(c, "text")));
            c.getSource().sendSuccess(() -> Component.translatable("sithcompanion.scrap.written"), false);
            return 1;
        })));
    }
}
