package io.github.alexf6.faunacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ConstrictionTest {

    @Test
    void hurtsAFewTimesAndNeverOutsideTheHug() {
        assertFalse(Constriction.dealsDamageAt(0));
        assertFalse(Constriction.dealsDamageAt(-20));
        assertEquals(4, IntStream.range(-100, 1000).filter(Constriction::dealsDamageAt).count());
    }

    /** Un jugador sano y sin armadura (20 de vida) sobrevive a un abrazo completo. */
    @Test
    void aFullHugIsNotDeadlyByItself() {
        double total = IntStream.range(0, 1000).filter(Constriction::dealsDamageAt).count() * Constriction.DAMAGE;
        assertTrue(total < 10.0);
    }

    @Test
    void releasesByTimeOrByPain() {
        assertFalse(Constriction.releases(1, 0.0F));
        assertFalse(Constriction.releases(Constriction.DURATION_TICKS - 1, Constriction.ESCAPE_DAMAGE - 0.5F));
        assertTrue(Constriction.releases(Constriction.DURATION_TICKS, 0.0F));
        assertTrue(Constriction.releases(1, Constriction.ESCAPE_DAMAGE));
    }
}
