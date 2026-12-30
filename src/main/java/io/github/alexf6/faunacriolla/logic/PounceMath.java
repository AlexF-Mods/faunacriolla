package io.github.alexf6.faunacriolla.logic;

/** Cálculo del salto del jaguar. Sin tipos de Minecraft. O(1). */
public final class PounceMath {

    /** Distancias horizontales, en bloques, desde las que puede saltar. */
    public static final double MIN_DISTANCE = 2.5;
    public static final double MAX_DISTANCE = 7.0;
    /** Diferencia de altura máxima con la presa, en bloques. */
    public static final double MAX_HEIGHT_DIFFERENCE = 3.0;

    private static final double SPEED_PER_BLOCK = 0.17;
    private static final double MIN_SPEED = 0.45;
    private static final double MAX_SPEED = 1.1;

    /** Velocidad inicial en bloques por tick. */
    public record Launch(double x, double y, double z) {
    }

    private PounceMath() {
    }

    /** @param dx,dy,dz vector hacia la presa, en bloques */
    public static boolean inRange(double dx, double dy, double dz) {
        double distance = Math.hypot(dx, dz);
        return distance >= MIN_DISTANCE && distance <= MAX_DISTANCE && Math.abs(dy) <= MAX_HEIGHT_DIFFERENCE;
    }

    /** Impulso hacia la presa: más rápido cuanto más lejos y más alto si ella está arriba. */
    public static Launch launch(double dx, double dy, double dz) {
        double distance = Math.hypot(dx, dz);
        if (distance < 1.0E-4) {
            return new Launch(0.0, 0.3, 0.0);
        }
        double speed = Math.clamp(distance * SPEED_PER_BLOCK, MIN_SPEED, MAX_SPEED);
        double up = Math.clamp(0.34 + dy * 0.12, 0.25, 0.7);
        return new Launch(dx / distance * speed, up, dz / distance * speed);
    }
}
