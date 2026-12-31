package io.github.alexf6.faunacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BodyCurveTest {

    private static final int SEGMENTS = 9;

    private static float[] ring() {
        float[] yaws = new float[SEGMENTS];
        for (int i = 0; i < SEGMENTS; i++) {
            yaws[i] = BodyCurve.ring(i);
        }
        return yaws;
    }

    @Test
    void aStraightBodyIsCenteredAtHalfItsLength() {
        float[] center = BodyCurve.center(new float[SEGMENTS], 2.0F);
        assertEquals(0.0F, center[0], 1.0E-4);
        assertEquals(9.0F, center[1], 1.0E-4);
    }

    @Test
    void noSegmentsGiveTheOrigin() {
        assertEquals(0.0F, BodyCurve.center(new float[0], 5.0F)[0]);
        assertEquals(0.0F, BodyCurve.center(new float[0], 5.0F)[1]);
    }

    @Test
    void theRingClosesAroundThePreyAndLeavesRoomForIt() {
        float[] yaws = ring();
        float[] center = BodyCurve.center(yaws, 7.5F);
        double x = 0.0;
        double z = 0.0;
        double heading = 0.0;
        for (float yaw : yaws) {
            double distance = Math.hypot(x - center[0], z - center[1]);
            assertTrue(distance > 5.5 && distance < 13.0, "articulación a " + distance);
            heading += yaw;
            x += Math.sin(heading) * 7.5;
            z += Math.cos(heading) * 7.5;
        }
        assertTrue(heading >= 2.0 * Math.PI, "da al menos una vuelta");
    }

    @Test
    void movingFasterBendsTheBodyMoreAndTheStrengthIsCapped() {
        float slow = Math.abs(BodyCurve.slither(3, 1.0F, 0.0F));
        float fast = Math.abs(BodyCurve.slither(3, 1.0F, 1.0F));
        assertTrue(fast > slow);
        assertEquals(fast, Math.abs(BodyCurve.slither(3, 1.0F, 50.0F)));
    }

    @Test
    void theCoilTightensTowardsTheTail() {
        for (int i = 1; i < SEGMENTS; i++) {
            assertTrue(BodyCurve.coil(i) > BodyCurve.coil(i - 1));
        }
    }
}
