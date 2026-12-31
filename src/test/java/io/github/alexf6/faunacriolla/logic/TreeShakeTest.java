package io.github.alexf6.faunacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TreeShakeTest {

    @Test
    void nothingFallsWhileTheBearStandsUp() {
        for (int tick = 0; tick <= TreeShake.RISE_TICKS; tick++) {
            assertFalse(TreeShake.isPulse(tick));
            assertEquals(0, TreeShake.shedUntil(tick, 50));
        }
    }

    @Test
    void everyLeafShedsOnceByTheEnd() {
        for (int leaves : new int[] {1, 5, 50, TreeShake.MAX_LEAVES}) {
            int shed = 0;
            for (int tick = 0; tick <= TreeShake.DURATION_TICKS; tick++) {
                int until = TreeShake.shedUntil(tick, leaves);
                assertTrue(until >= shed);
                assertTrue(until == shed || TreeShake.isPulse(tick));
                shed = until;
            }
            assertEquals(leaves, shed);
        }
    }

    @Test
    void hugeAndInvalidTreesAreBounded() {
        assertEquals(TreeShake.MAX_LEAVES, TreeShake.shedUntil(TreeShake.DURATION_TICKS, 5000));
        assertEquals(0, TreeShake.shedUntil(TreeShake.DURATION_TICKS, 0));
        assertEquals(0, TreeShake.shedUntil(TreeShake.DURATION_TICKS, -3));
        assertEquals(TreeShake.MAX_LEAVES, TreeShake.shedUntil(Integer.MAX_VALUE, 5000));
    }
}
