package dev.omega.sithcompanion;

import com.google.gson.JsonObject;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;

import java.util.stream.Stream;

/** An item whose NBT has at least this: {"type": "sithcompanion:at_least", "item": ..., "nbt": what EMI shows, "need": what counts}. Numbers in "need" are minimums. */
public class AtLeast extends AbstractIngredient {
    private final ItemStack shown;
    private final CompoundTag need;

    public AtLeast(ItemStack shown, CompoundTag need) {
        super(Stream.of(new Ingredient.ItemValue(shown)));
        this.shown = shown;
        this.need = need;
    }

    static boolean has(Tag need, Tag got) {
        if (need instanceof CompoundTag n) return got instanceof CompoundTag g && n.getAllKeys().stream().allMatch(k -> has(n.get(k), g.get(k)));
        if (need instanceof CollectionTag<?> n) return got instanceof CollectionTag<?> g && n.stream().allMatch(a -> g.stream().anyMatch(b -> has(a, b)));
        if (need instanceof NumericTag n) return got instanceof NumericTag g && g.getAsDouble() >= n.getAsDouble();
        return need.equals(got);
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack != null && stack.is(shown.getItem()) && has(need, stack.getTag());
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public JsonObject toJson() {
        JsonObject j = new JsonObject();
        j.addProperty("type", Companion.id("at_least").toString());
        j.addProperty("item", shown.getItem().builtInRegistryHolder().key().location().toString());
        j.addProperty("nbt", shown.getOrCreateTag().toString());
        j.addProperty("need", need.toString());
        return j;
    }

    @Override
    public IIngredientSerializer<AtLeast> getSerializer() {
        return SERIALIZER;
    }

    static final IIngredientSerializer<AtLeast> SERIALIZER = new IIngredientSerializer<>() {
        @Override
        public AtLeast parse(JsonObject j) {
            return new AtLeast(CraftingHelper.getItemStack(j, true), CraftingHelper.getNBT(j.get("need")));
        }

        @Override
        public AtLeast parse(FriendlyByteBuf b) {
            return new AtLeast(b.readItem(), b.readNbt());
        }

        @Override
        public void write(FriendlyByteBuf b, AtLeast i) {
            b.writeItem(i.shown);
            b.writeNbt(i.need);
        }
    };
}
