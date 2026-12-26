package com.glodblock.github.modularbees.common.items;

import net.minecraft.world.item.Item;

public class ItemFrame extends ItemMB {

    public enum Kind { HONEY, RESILIENT, MUTATION, INSULATED, EFFICIENT, THRIFTY }

    private final Kind kind;

    public ItemFrame(Kind kind, int durability) {
        super(new Item.Properties().durability(durability));
        this.kind = kind;
    }

    public Kind getKind() {
        return this.kind;
    }

}
