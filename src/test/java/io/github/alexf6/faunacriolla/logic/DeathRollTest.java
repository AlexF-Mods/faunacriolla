package io.github.alexf6.faunacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class DeathRollTest {

    @Test
    void hitsAFewTimesAndNeverOutsideTheRoll() {
        assertFalse(DeathRoll.dealsDamageAt(0));
        assertFalse(DeathRoll.dealsDamageAt(-12));
        assertFalse(DeathRoll.dealsDamageAt(DeathRoll.DURATION_TICKS));
        assertEquals(2, IntStream.range(-50, 500).filter(DeathRoll::dealsDamageAt).count());
    }

    @Test
    void angleGrowsFromZeroToWholeTurns() {
        assertEquals(0.0F, DeathRoll.angle(-3.0F));
        assertEquals(4.0 * Math.PI, DeathRoll.angle(DeathRoll.DURATION_TICKS), 1.0E-4);
        assertEquals(4.0 * Math.PI, DeathRoll.angle(10_000.0F), 1.0E-4);
        for (int t = 1; t <= DeathRoll.DURATION_TICKS; t++) {
            assertTrue(DeathRoll.angle(t) > DeathRoll.angle(t - 1));
        }
    }
}
