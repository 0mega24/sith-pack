package dev.omega.sithcompanion;

import com.google.gson.JsonObject;
import com.tacz.guns.api.item.IGun;
import dev.omega.sithcompanion.item.BladeItem;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/** At a smithing table a gun or a kyber weapon gets stronger, one material of the pack at a time. The template place stays empty. */
public record TuneRecipe(ResourceLocation id) implements SmithingRecipe {
    /** What the next level of this weapon needs. Air: no weapon, or the top. */
    static Item next(ItemStack s) {
        return s.getItem() instanceof BladeItem ? Blades.next(s) : IGun.getIGunOrNull(s) != null ? GunTuning.next(s) : Items.AIR;
    }

    static ItemStack tune(ItemStack weapon) {
        ItemStack out = weapon.copyWithCount(1);
        boolean blade = weapon.getItem() instanceof BladeItem;
        out.getOrCreateTag().putInt(blade ? Blades.TAG : GunTuning.TAG, (blade ? Blades.level(weapon) : GunTuning.level(weapon)) + 1);
        return out;
    }

    @Override
    public boolean matches(Container c, Level level) {
        Item next = next(c.getItem(1));
        return next != Items.AIR && c.getItem(0).isEmpty() && c.getItem(2).is(next);
    }

    @Override
    public ItemStack assemble(Container c, RegistryAccess access) {
        return tune(c.getItem(1));
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack s) {
        return false;
    }

    @Override
    public boolean isBaseIngredient(ItemStack s) {
        return next(s) != Items.AIR;
    }

    @Override
    public boolean isAdditionIngredient(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        for (List<? extends String> tiers : List.of(Config.GUN_TIERS.get(), Config.BLADE_TIERS.get())) if (id != null && tiers.contains(id.toString())) return true;
        return false;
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
        return Companion.TUNE_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<TuneRecipe> {
        @Override
        public TuneRecipe fromJson(ResourceLocation id, JsonObject o) {
            return new TuneRecipe(id);
        }

        @Override
        public TuneRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            return new TuneRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf b, TuneRecipe r) {}
    }
}
