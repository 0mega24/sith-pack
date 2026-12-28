package dev.omega.sithcompanion.machine;

import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** A hatch of a big machine that holds what is no item and no fluid: mana or source. */
public interface Tank {
    /** 0: stands alone. Else the machine it is in, and it shows the casing of that one. */
    IntegerProperty CASING = IntegerProperty.create("casing", 0, 10);

    /** mana or source */
    String kind();

    /** The machine fills it, and others take from it. */
    boolean output();

    long held();

    long most();

    /** Adds this much, or takes it when it is less than 0. */
    void change(int n);
}
