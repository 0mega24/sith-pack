package dev.omega.sithcompanion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/** Crafting with items on the ground. {@code how} is the thing that has to happen to them. */
public record WorldRecipe(ResourceLocation id, How how, List<Part> parts, ItemStack result, String animal) implements Recipe<Container> {
    public enum How {
        LIGHTNING, ANVIL, PISTON, VOID, FEED, DANCE;

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public record Part(Ingredient item, int count) {}

    /**
     * Uses up the items and returns what they become, whole stacks at once. Items that no recipe wants stay.
     * The recipe with the most ingredients goes first, so a small recipe never steals from a larger one.
     */
    public static List<ItemStack> craft(Level level, How how, List<ItemEntity> items, String animal, int times, int limit) {
        List<ItemStack> out = new ArrayList<>();
        List<WorldRecipe> all = new ArrayList<>(level.getRecipeManager().getAllRecipesFor(Companion.WORLD.get()));
        all.removeIf(r -> r.how != how || !r.animal.equals(animal));
        all.sort((a, b) -> a.parts.size() != b.parts.size() ? b.parts.size() - a.parts.size() : a.id.compareTo(b.id));
        for (WorldRecipe r : all) {
            int n = limit;
            for (Part p : r.parts) {
                int have = 0;
                for (ItemEntity e : items) if (e.isAlive() && p.item.test(e.getItem())) have += e.getItem().getCount();
                n = Math.min(n, have / p.count);
            }
            if (n <= 0) continue;
            for (Part p : r.parts) {
                int need = p.count * n;
                for (ItemEntity e : items) {
                    if (need == 0 || !e.isAlive() || !p.item.test(e.getItem())) continue;
                    ItemStack s = e.getItem().copy();
                    int take = Math.min(need, s.getCount());
                    s.shrink(take);
                    need -= take;
                    if (s.isEmpty()) e.discard(); else e.setItem(s);
                }
            }
            long total = (long) r.result.getCount() * n * times;
            while (total > 0) {
                int size = (int) Math.min(total, r.result.getMaxStackSize());
                out.add(r.result.copyWithCount(size));
                total -= size;
            }
        }
        return out;
    }

    @Override
    public boolean matches(Container c, Level l) {
        return false;
    }

    @Override
    public ItemStack assemble(Container c, RegistryAccess r) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess r) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> l = NonNullList.create();
        parts.forEach(p -> l.add(p.item));
        return l;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Companion.WORLD_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return Companion.WORLD.get();
    }

    public static class Serializer implements RecipeSerializer<WorldRecipe> {
        @Override
        public WorldRecipe fromJson(ResourceLocation id, JsonObject o) {
            How how;
            try {
                how = How.valueOf(GsonHelper.getAsString(o, "how").toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new JsonSyntaxException("unknown 'how' in " + id);
            }
            JsonArray a = GsonHelper.getAsJsonArray(o, "ingredients");
            List<Part> parts = new ArrayList<>();
            for (JsonElement e : a) {
                JsonObject p = e.getAsJsonObject(); // {"item" or "tag", "count"}, or {"ingredient": anything, "count"}
                parts.add(new Part(Ingredient.fromJson(p.has("ingredient") ? p.get("ingredient") : p), GsonHelper.getAsInt(p, "count", 1)));
            }
            String animal = GsonHelper.getAsString(o, "animal", "");
            if (parts.isEmpty() || parts.stream().anyMatch(p -> p.count < 1)) throw new JsonSyntaxException("bad ingredients in " + id);
            if (how == How.FEED == animal.isEmpty()) throw new JsonSyntaxException("'animal' belongs to 'feed', and only there: " + id);
            return new WorldRecipe(id, how, List.copyOf(parts), ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(o, "result")), animal);
        }

        @Override
        public WorldRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            How how = b.readEnum(How.class);
            List<Part> parts = b.readList(x -> new Part(Ingredient.fromNetwork(x), x.readVarInt()));
            return new WorldRecipe(id, how, parts, b.readItem(), b.readUtf());
        }

        @Override
        public void toNetwork(FriendlyByteBuf b, WorldRecipe r) {
            b.writeEnum(r.how);
            b.writeCollection(r.parts, (x, p) -> {
                p.item.toNetwork(x);
                x.writeVarInt(p.count);
            });
            b.writeItem(r.result);
            b.writeUtf(r.animal);
        }
    }
}
