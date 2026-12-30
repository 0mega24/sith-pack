package dev.omega.devkit;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** How full is the sheet with all block and item pictures? When it is full it doubles, and so does its place in video memory. */
final class Sheet {
    private Sheet() {}

    static int show() {
        var atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
        Map<ResourceLocation, TextureAtlasSprite> all = ObfuscationReflectionHelper.getPrivateValue(TextureAtlas.class, atlas, "f_118264_");
        Map<String, Long> mods = new TreeMap<>();
        long used = 0;
        int large = 0;
        for (var s : all.values()) {
            long n = (long) s.contents().width() * s.contents().height();
            used += n;
            if (n > 64 * 64) large++;
            mods.merge(s.contents().name().getNamespace(), n, Long::sum);
        }
        var any = all.values().iterator().next();
        int w = Math.round(any.contents().width() / (any.getU1() - any.getU0())), h = Math.round(any.contents().height() / (any.getV1() - any.getV0()));
        long full = (long) w * h;
        Devkit.say(w + "x" + h + ", " + used * 100 / full + "% full, " + all.size() + " pictures, " + large + " larger than 64x64");
        mods.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(12)
            .forEach(m -> Devkit.say(String.format("%s: %.1f%%", m.getKey(), m.getValue() * 100.0 / full)));
        return 1;
    }
}
