package com.glodblock.github.modularbees.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FrameEffectsTest {

    private static FrameEffects of(int honey, int resilient, int mutation) {
        return FrameEffects.of(honey, resilient, mutation, 0.5, 3, 0.3, 0.02);
    }

    @Test
    void honeyAndResilient() {
        var fx = of(1, 1, 0);
        assertEquals(0.5, fx.combs(), 1e-9);
        assertEquals(3, fx.honey(), 1e-9);
        assertEquals(0.3, fx.unbound(), 1e-9);
        assertEquals(0, fx.mutation(), 1e-9);
    }

    @Test
    void unboundIsCapped() {
        assertEquals(1.0, of(0, 4, 0).unbound(), 1e-9);
    }

    @Test
    void noFramesNoEffect() {
        var fx = of(0, 0, 0);
        assertEquals(1, fx.combs(), 1e-9);
        assertEquals(1, fx.honey(), 1e-9);
        assertEquals(0, fx.unbound(), 1e-9);
    }

    @Test
    void mutationAddsUp() {
        assertEquals(0.06, of(0, 0, 3).mutation(), 1e-9);
    }

    @Test
    void costMultipliersStackAndFloor() {
        assertEquals(0.5, FrameEffects.costMultiplier(1, 0.5, 0.25), 1e-9);
        assertEquals(0.25, FrameEffects.costMultiplier(3, 0.5, 0.25), 1e-9);
        assertEquals(0.49, FrameEffects.costMultiplier(2, 0.7, 0.25), 1e-9);
        assertEquals(1, FrameEffects.costMultiplier(0, 0.5, 0.25), 1e-9);
    }

    @Test
    void costAmounts() {
        assertEquals(5, FrameEffects.wearDamage(9, 0.5));
        assertEquals(1, FrameEffects.wearDamage(1, 0.25));
        assertEquals(9, FrameEffects.wearDamage(9, 1));
        assertEquals(18, FrameEffects.scaledCeil(35, 0.5));
        assertEquals(7, FrameEffects.scaledCeil(10, 0.7));
        assertEquals(35, FrameEffects.scaledCeil(35, 1));
    }

}
