package com.example.tanzhong.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RipeningRulesTest {
    @Test
    void dayOfFloorsNegativeAndBoundaryTimes() {
        assertEquals(0L, RipeningRules.dayOf(0L));
        assertEquals(0L, RipeningRules.dayOf(23999L));
        assertEquals(1L, RipeningRules.dayOf(24000L));
        assertEquals(-1L, RipeningRules.dayOf(-1L));
        assertEquals(10L, RipeningRules.dayOf(10L * 24000L + 12345L));
    }

    @Test
    void elapsedDaysClampsNegativeToZero() {
        assertEquals(0L, RipeningRules.elapsedDays(10L, 5L));
        assertEquals(0L, RipeningRules.elapsedDays(10L, 10L));
        assertEquals(3L, RipeningRules.elapsedDays(10L, 13L));
    }

    @Test
    void normalThresholds() {
        assertEquals(RipeningRules.Outcome.UNDER, RipeningRules.evaluate(0, false, 0.0F));
        assertEquals(RipeningRules.Outcome.UNDER, RipeningRules.evaluate(2, false, 0.99F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(3, false, 0.0F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(4, false, 0.99F));
        assertEquals(RipeningRules.Outcome.AGED, RipeningRules.evaluate(5, false, 0.3499F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(5, false, 0.35F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(5, false, 0.99F));
        assertEquals(RipeningRules.Outcome.AGED, RipeningRules.evaluate(1000, false, 0.0F));
    }

    @Test
    void brineThresholdsAndChance() {
        assertEquals(RipeningRules.Outcome.UNDER, RipeningRules.evaluate(1, true, 0.0F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(2, true, 0.0F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(3, true, 0.99F));
        assertEquals(RipeningRules.Outcome.AGED, RipeningRules.evaluate(4, true, 0.5999F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(4, true, 0.60F));
        assertEquals(RipeningRules.Outcome.BASIC, RipeningRules.evaluate(4, true, 0.99F));
    }

    @Test
    void negativeElapsedIsUnder() {
        assertEquals(RipeningRules.Outcome.UNDER, RipeningRules.evaluate(-50, false, 0.0F));
        assertEquals(RipeningRules.Outcome.UNDER, RipeningRules.evaluate(-50, true, 0.0F));
    }

    @Test
    void constantValuesMatchDesign() {
        assertEquals(3, RipeningRules.FRESH_DAYS);
        assertEquals(5, RipeningRules.OVERDUE_DAYS);
        assertEquals(2, RipeningRules.BRINE_FRESH_DAYS);
        assertEquals(4, RipeningRules.BRINE_OVERDUE_DAYS);
        assertEquals(0.35F, RipeningRules.AGED_CHANCE, 1e-6F);
        assertEquals(0.60F, RipeningRules.BRINE_AGED_CHANCE, 1e-6F);
    }
}
