package dev.omega.sithcompanion;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** {@code count} of one item become one other item. {@code back} is what that gives again; an empty one is one way. */
public record PressRecipe(ResourceLocation id, Ingredient item, int count, ItemStack result, ItemStack back) implements Recipe<Container> {
    /** The step that uses this item, or null. Items with data (names, enchantments, damage) are never pressed. */
    @Nullable
    public static PressRecipe pack(Level l, ItemStack s) {
        if (s.isEmpty() || s.hasTag()) return null;
        for (PressRecipe r : l.getRecipeManager().getAllRecipesFor(Companion.PRESS.get())) if (r.item.test(s)) return r;
        return null;
    }

    /** The step that this item came from, when it can go back. */
    @Nullable
    public static PressRecipe unpack(Level l, ItemStack s) {
        if (s.isEmpty() || s.hasTag()) return null;
        for (PressRecipe r : l.getRecipeManager().getAllRecipesFor(Companion.PRESS.get())) if (!r.back.isEmpty() && s.is(r.result.getItem())) return r;
        return null;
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
        return NonNullList.of(Ingredient.EMPTY, item);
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
        return Companion.PRESS_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return Companion.PRESS.get();
    }

    public static class Serializer implements RecipeSerializer<PressRecipe> {
        @Override
        public PressRecipe fromJson(ResourceLocation id, JsonObject o) {
            int count = GsonHelper.getAsInt(o, "count");
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(o, "result"));
            ItemStack back = o.has("back") ? new ItemStack(ShapedRecipe.itemFromJson(o.getAsJsonObject("back")), GsonHelper.getAsInt(o.getAsJsonObject("back"), "count", count)) : ItemStack.EMPTY;
            if (count < 1 || result.getCount() != 1) throw new JsonSyntaxException("a press makes one item from at least one: " + id);
            if (back.getCount() > count) throw new JsonSyntaxException("gives back more than it takes: " + id);
            return new PressRecipe(id, Ingredient.fromJson(o.get("ingredient")), count, result, back);
        }

        @Override
        public PressRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            Ingredient in = Ingredient.fromNetwork(b);
            int count = b.readVarInt();
            ItemStack result = b.readItem();
            ItemStack back = b.readItem(); // a stack goes over the wire with a count of one byte
            int n = b.readVarInt();
            return new PressRecipe(id, in, count, result, back.isEmpty() ? back : back.copyWithCount(n));
        }

        @Override
        public void toNetwork(FriendlyByteBuf b, PressRecipe r) {
            r.item.toNetwork(b);
            b.writeVarInt(r.count);
            b.writeItem(r.result);
            b.writeItem(r.back.isEmpty() ? r.back : r.back.copyWithCount(1));
            b.writeVarInt(r.back.getCount());
        }
    }
}
