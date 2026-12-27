package dev.omega.sithcompanion;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

/** The colors of kyber. A crystal in a kyber weapon gives the blade its color. */
public enum Kyber {
    RED(0x5A0610, 0xA30D1C, 0xE8242C, 0xFF6A5C, 0xFFE3DC),
    BLUE(0x0A1F6B, 0x1546C0, 0x2F86F5, 0x7CC4FF, 0xE2F5FF),
    GREEN(0x06401A, 0x0C8030, 0x25CF4A, 0x86F58A, 0xE6FFDF),
    PURPLE(0x34085E, 0x6A1BB0, 0xA63DF0, 0xD38CFF, 0xF6E6FF),
    YELLOW(0x6B3C02, 0xBD7A06, 0xF7BD1C, 0xFFE272, 0xFFFBDC),
    WHITE(0x5B6675, 0x95A3B3, 0xCDD8E2, 0xEDF4FA, 0xFFFFFF);

    private static final String TAG = "Kyber";

    /** From dark to light. art/force.py paints the crystals with them. */
    public final int[] tones;
    public final int rgb;

    Kyber(int... tones) {
        this.tones = tones;
        rgb = tones[2];
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public MutableComponent text() {
        return Component.translatable("sithcompanion.kyber." + id()).withStyle(Style.EMPTY.withColor(rgb));
    }

    /** The crystal inside a kyber weapon, or null. */
    public static Kyber in(ItemStack blade) {
        String s = blade.hasTag() ? blade.getTag().getString(TAG) : "";
        for (Kyber k : values()) if (k.id().equals(s)) return k;
        return null;
    }

    /** The color of a loose crystal, or null. */
    public static Kyber of(ItemStack crystal) {
        for (Kyber k : values()) if (crystal.is(Companion.CRYSTALS.get(k).get())) return k;
        return null;
    }

    public ItemStack fit(ItemStack blade) {
        ItemStack out = blade.copyWithCount(1);
        out.getOrCreateTag().putString(TAG, id());
        return out;
    }
}
