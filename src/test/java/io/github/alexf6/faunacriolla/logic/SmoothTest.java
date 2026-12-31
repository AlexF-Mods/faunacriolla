package io.github.alexf6.faunacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SmoothTest {

    @Test
    void goesFromZeroToOneAndBackInTheGivenTicks() {
        Smooth pose = new Smooth(10);
        assertEquals(0.0F, pose.at(1.0F));
        for (int i = 0; i < 12; i++) {
            pose.tick(true);
        }
        assertEquals(1.0F, pose.at(0.0F), 1.0E-5);
        for (int i = 0; i < 12; i++) {
            pose.tick(false);
        }
        assertEquals(0.0F, pose.at(1.0F), 1.0E-5);
    }

    @Test
    void movesWithoutJumpsBetweenTicks() {
        Smooth pose = new Smooth(5);
        float last = 0.0F;
        for (int i = 0; i < 5; i++) {
            pose.tick(true);
            for (float partial = 0.0F; partial <= 1.0F; partial += 0.25F) {
                assertTrue(pose.at(partial) >= last - 1.0E-5);
                last = pose.at(partial);
            }
        }
    }

    @Test
    void zeroTicksMeansAtOnce() {
        Smooth pose = new Smooth(0);
        pose.tick(true);
        assertEquals(1.0F, pose.at(1.0F));
    }
}
