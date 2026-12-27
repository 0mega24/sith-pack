package dev.omega.sithcompanion;

import dev.omega.sithcompanion.item.BladeItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** A kyber weapon and a crystal: the blade gets that color, the rest of the kyber weapon stays, and an old crystal comes back out. */
public class KyberRecipe extends CustomRecipe {
    public KyberRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return !assemble(grid, level.registryAccess()).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        ItemStack blade = ItemStack.EMPTY;
        Kyber crystal = null;
        for (ItemStack s : grid.getItems()) {
            if (s.isEmpty()) continue;
            Kyber k = Kyber.of(s);
            if (k != null && crystal == null) crystal = k;
            else if (s.getItem() instanceof BladeItem && blade.isEmpty()) blade = s;
            else return ItemStack.EMPTY;
        }
        return blade.isEmpty() || crystal == null || crystal == Kyber.in(blade) ? ItemStack.EMPTY : crystal.fit(blade);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        NonNullList<ItemStack> l = NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < l.size(); i++) {
            Kyber old = Kyber.in(grid.getItem(i));
            if (old != null) l.set(i, new ItemStack(Companion.CRYSTALS.get(old).get()));
        }
        return l;
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return w * h >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Companion.KYBER_SERIALIZER.get();
    }
}
