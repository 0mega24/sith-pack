package com.glodblock.github.modularbees.common.recipe;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

final class RecipeJson {

    private RecipeJson() {
        // NO-OP
    }

    // Same layout as 1.21 data files: {"id": "...", "count": n}; {} is the empty stack.
    static ItemStack readStack(JsonObject json) {
        if (!json.has("id")) {
            return ItemStack.EMPTY;
        }
        var item = BuiltInRegistries.ITEM.get(new ResourceLocation(GsonHelper.getAsString(json, "id")));
        return new ItemStack(item, GsonHelper.getAsInt(json, "count", 1));
    }

    static JsonObject writeStack(ItemStack stack) {
        var json = new JsonObject();
        if (!stack.isEmpty()) {
            json.addProperty("count", stack.getCount());
            json.addProperty("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        }
        return json;
    }

}
