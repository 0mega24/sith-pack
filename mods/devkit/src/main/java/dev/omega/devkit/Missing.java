package dev.omega.devkit;

import dev.emi.emi.api.EmiApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import org.joml.Vector3f;

import java.io.IOException;
import java.nio.file.Files;
import java.util.TreeSet;

/** Looks for the pink and black square in every model, and for names that are still a key. */
final class Missing {
    private Missing() {}

    static int list() {
        var mc = Minecraft.getInstance();
        var found = new TreeSet<String>();
        var shown = new TreeSet<String>();
        for (var stack : EmiApi.getIndexStacks()) if (!stack.getItemStack().isEmpty()) shown.add(stack.getId().toString());
        for (var item : BuiltInRegistries.ITEM) {
            var stack = new ItemStack(item);
            if (stack.isEmpty()) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString(), where = shown.contains(id) ? "" : " (not in EMI)";
            try {
                String bad = broken(mc.getItemRenderer().getModel(stack, mc.level, null, 0), null);
                if (bad != null) found.add("item texture " + id + where + " " + bad);
                String name = stack.getHoverName().getString(); // some mods give the finished name as the key, so look at its form
                if (name.matches("(item|block|\\w+)\\.[\\w.]+") && !I18n.exists(name)) found.add("name " + id + where + " " + name);
            } catch (RuntimeException e) {
                found.add("item error " + id + where + " " + e);
            }
        }
        for (var block : BuiltInRegistries.BLOCK) {
            String id = BuiltInRegistries.BLOCK.getKey(block).toString();
            int bad = 0, all = 0;
            String how = "";
            for (var state : block.getStateDefinition().getPossibleStates()) {
                if (state.getRenderShape() != RenderShape.MODEL || all++ > 300) continue;
                try {
                    String b = broken(mc.getBlockRenderer().getBlockModel(state), state);
                    if (b != null) {
                        bad++;
                        how = b;
                    }
                } catch (RuntimeException e) {
                    break; // a model that needs its place in the world
                }
            }
            if (bad > 0) found.add("block texture " + id + " in " + bad + " states of " + all + " " + how);
        }
        try {
            var file = mc.gameDirectory.toPath().resolve("screenshots/devkit/missing.txt");
            Files.createDirectories(file.getParent());
            Files.write(file, found);
        } catch (IOException e) {
            Devkit.say(e.toString());
        }
        Devkit.say(found.size() + " missing, see screenshots/devkit/missing.txt");
        return found.size() + 1;
    }

    /** The faces without a texture and the size of the largest, or null. A tiny or flat one is nothing a player sees. */
    private static String broken(BakedModel model, BlockState state) {
        if (model == Minecraft.getInstance().getModelManager().getMissingModel()) return "no model";
        if (model.isCustomRenderer()) return null;
        var dice = RandomSource.create(0);
        int faces = 0;
        float largest = 0;
        for (int i = -1; i < 6; i++)
            for (var quad : model.getQuads(state, i < 0 ? null : Direction.values()[i], dice))
                if (quad.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
                    faces++;
                    largest = Math.max(largest, area(quad.getVertices()));
                }
        return faces == 0 ? null : faces + " faces, largest " + Math.round(largest * 256) + " pixels";
    }

    private static float area(int[] v) {
        int n = v.length / 4;
        var p = new Vector3f[3];
        for (int i = 0; i < 3; i++) p[i] = new Vector3f(Float.intBitsToFloat(v[i * n]), Float.intBitsToFloat(v[i * n + 1]), Float.intBitsToFloat(v[i * n + 2]));
        return p[0].sub(p[1]).cross(p[2].sub(p[1])).length();
    }
}
