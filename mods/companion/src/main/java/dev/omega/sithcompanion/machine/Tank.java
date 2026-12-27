package dev.omega.sithcompanion.machine;

/** A hatch of a big machine that holds what is no item and no fluid: mana or source. */
public interface Tank {
    /** mana or source */
    String kind();

    /** The machine fills it, and others take from it. */
    boolean output();

    long held();

    long most();

    /** Adds this much, or takes it when it is less than 0. */
    void change(int n);
}
