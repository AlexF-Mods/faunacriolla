package io.github.alexf6.faunacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PounceMathTest {

    @Test
    void onlyJumpsFromAMediumDistance() {
        assertFalse(PounceMath.inRange(1.0, 0.0, 0.0));
        assertTrue(PounceMath.inRange(PounceMath.MIN_DISTANCE, 0.0, 0.0));
        assertTrue(PounceMath.inRange(3.0, -2.0, 4.0));
        assertTrue(PounceMath.inRange(0.0, 0.0, -PounceMath.MAX_DISTANCE));
        assertFalse(PounceMath.inRange(6.0, 0.0, 6.0));
        assertFalse(PounceMath.inRange(4.0, 3.5, 0.0));
        assertFalse(PounceMath.inRange(Double.NaN, 0.0, 0.0));
    }

    @Test
    void launchPointsAtThePreyAndStaysBounded() {
        PounceMath.Launch near = PounceMath.launch(3.0, 0.0, 0.0);
        PounceMath.Launch far = PounceMath.launch(6.0, 0.0, 0.0);
        assertTrue(far.x() > near.x());
        assertEquals(0.0, far.z(), 1.0E-9);
        PounceMath.Launch huge = PounceMath.launch(-1000.0, 1000.0, 1000.0);
        assertEquals(1.1, Math.hypot(huge.x(), huge.z()), 1.0E-9);
        assertEquals(0.7, huge.y(), 1.0E-9);
        assertTrue(huge.x() < 0.0 && huge.z() > 0.0);
    }

    @Test
    void preyOnTheSameSpotDoesNotDivideByZero() {
        assertEquals(new PounceMath.Launch(0.0, 0.3, 0.0), PounceMath.launch(0.0, 0.0, 0.0));
    }
}
