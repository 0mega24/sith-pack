package dev.omega.sithcompanion.compat;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Kyber;
import dev.omega.sithcompanion.PressRecipe;
import dev.omega.sithcompanion.WorldRecipe;
import dev.omega.sithcompanion.WorldRecipe.How;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.registries.ForgeRegistries;

/** One recipe page for each way to craft in the world, and one for the press. */
@EmiEntrypoint
public class EmiWorld implements EmiPlugin {
    private static final Map<How, EmiRecipeCategory> PAGES = new EnumMap<>(How.class);

    private static Item icon(How how) {
        return switch (how) {
            case LIGHTNING -> Items.LIGHTNING_ROD;
            case ANVIL -> Items.ANVIL;
            case PISTON -> Items.PISTON;
            case VOID -> Items.LODESTONE;
            case FEED -> Items.WHEAT;
            case DANCE -> Items.JUKEBOX;
        };
    }

    @Override
    public void register(EmiRegistry reg) {
        for (How how : How.values()) {
            EmiStack icon = EmiStack.of(icon(how));
            EmiRecipeCategory page = new EmiRecipeCategory(Companion.id(how.key()), icon);
            PAGES.put(how, page);
            reg.addCategory(page);
            reg.addWorkstation(page, icon);
        }
        reg.getRecipeManager().getAllRecipesFor(Companion.WORLD.get()).forEach(r -> reg.addRecipe(new Page(r)));
        for (var blade : Companion.BLADES) for (Kyber k : Kyber.values()) { // the grid recipe is made in code, so nobody sees it without this
            ItemStack hilt = blade.get().getDefaultInstance();
            reg.addRecipe(new EmiCraftingRecipe(List.of(EmiStack.of(hilt), EmiStack.of(Companion.CRYSTALS.get(k).get())), EmiStack.of(k.fit(hilt)), Companion.id("/kyber/" + blade.getId().getPath() + "/" + k.id())));
        }
        EmiStack press = EmiStack.of(Companion.PRESS_BLOCK.get());
        EmiRecipeCategory page = new EmiRecipeCategory(Companion.id("press"), press);
        reg.addCategory(page);
        for (var i : List.of(Companion.PRESS_BLOCK, Companion.COMPACTOR, Companion.COMPACTOR_2, Companion.COMPACTOR_3)) reg.addWorkstation(page, EmiStack.of(i.get()));
        for (PressRecipe r : reg.getRecipeManager().getAllRecipesFor(Companion.PRESS.get())) {
            reg.addRecipe(new Press(page, r.id(), EmiIngredient.of(r.item(), r.count()), EmiStack.of(r.result()), r.back().isEmpty() ? "final" : "pack"));
            if (!r.back().isEmpty()) reg.addRecipe(new Press(page, new ResourceLocation(r.id().getNamespace(), "/open/" + r.id().getPath()), EmiStack.of(r.result()), EmiStack.of(r.back(), r.back().getCount()), "signal"));
        }
    }

    private record Press(EmiRecipeCategory page, ResourceLocation id, EmiIngredient in, EmiStack out, String note) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return page;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return List.of(in);
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(out);
        }

        @Override
        public int getDisplayWidth() {
            return 150;
        }

        @Override
        public int getDisplayHeight() {
            return 44;
        }

        @Override
        public void addWidgets(WidgetHolder w) {
            w.addSlot(in, 24, 4);
            w.addTexture(EmiTexture.EMPTY_ARROW, 54, 5);
            w.addSlot(out, 90, 0).large(true).recipeContext(this);
            w.addText(Component.translatable("sithcompanion.press.note." + note), 0, 32, 0x555555, false);
        }
    }

    private record Page(WorldRecipe r) implements EmiRecipe {
        @Override
        public EmiRecipeCategory getCategory() {
            return PAGES.get(r.how());
        }

        @Override
        public ResourceLocation getId() {
            return r.id();
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return r.parts().stream().map(p -> EmiIngredient.of(p.item(), p.count())).toList();
        }

        @Override
        public List<EmiStack> getOutputs() {
            return List.of(EmiStack.of(r.result()));
        }

        @Override
        public int getDisplayWidth() {
            return Math.max(150, r.parts().size() * 18 + 78);
        }

        @Override
        public int getDisplayHeight() {
            return 44;
        }

        @Override
        public void addWidgets(WidgetHolder w) {
            int x = 0;
            for (EmiIngredient i : getInputs()) {
                w.addSlot(i, x, 4);
                x += 18;
            }
            var animal = r.animal().isEmpty() ? null : ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(r.animal()));
            Item egg = animal == null ? null : SpawnEggItem.byId(animal);
            w.addSlot(EmiStack.of(egg == null ? icon(r.how()) : egg), x + 4, 4).drawBack(false);
            w.addTexture(EmiTexture.EMPTY_ARROW, x + 24, 5);
            w.addSlot(getOutputs().get(0), x + 52, 0).large(true).recipeContext(this);
            Component name = animal == null ? Component.empty() : animal.getDescription();
            w.addText(Component.translatable("sithcompanion.how." + r.how().key(), name), 0, 32, 0x555555, false);
        }
    }
}
