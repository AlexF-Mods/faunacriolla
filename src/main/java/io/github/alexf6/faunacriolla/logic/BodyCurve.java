package io.github.alexf6.faunacriolla.logic;

/**
 * Curva del cuerpo de la anaconda: una cadena de tramos iguales, cada uno girado respecto al anterior. Ángulos en
 * radianes. Sin tipos de Minecraft. O(tramos).
 */
public final class BodyCurve {

    private static final float WAVE_LAG = 0.8F;
    private static final float COIL_START = 0.72F;
    private static final float COIL_TIGHTENING = 0.05F;
    private static final float RING_TURN = 0.86F;

    private BodyCurve() {
    }

    /** Giro del tramo al reptar o nadar. @param strength 0 quieta, 1 a toda velocidad */
    public static float slither(int segment, float phase, float strength) {
        float amplitude = 0.10F + 0.30F * Math.clamp(strength, 0.0F, 1.0F);
        // El primer tramo gira al revés y a la mitad: así la cabeza apunta al frente.
        float share = segment == 0 ? -0.5F : 1.0F;
        return (float) Math.sin(phase - segment * WAVE_LAG) * amplitude * share;
    }

    /** Giro del tramo enroscada en el suelo: una espiral que se cierra hacia la cola. */
    public static float coil(int segment) {
        return segment == 0 ? 0.0F : COIL_START + COIL_TIGHTENING * segment;
    }

    /** Giro del tramo al apretar: un anillo de radio constante alrededor de la presa. */
    public static float ring(int segment) {
        return segment == 0 ? 0.0F : RING_TURN;
    }

    /**
     * Centro de los tramos, con la cabeza en el origen y el cuerpo hacia +Z.
     *
     * @param yaws giro de cada tramo respecto al anterior
     * @param length largo de cada tramo, en la unidad que se quiera
     * @return {@code {x, z}} en esa misma unidad; {@code {0, 0}} si no hay tramos
     */
    public static float[] center(float[] yaws, float length) {
        double x = 0.0;
        double z = 0.0;
        double sumX = 0.0;
        double sumZ = 0.0;
        double heading = 0.0;
        for (float yaw : yaws) {
            heading += yaw;
            double stepX = Math.sin(heading) * length;
            double stepZ = Math.cos(heading) * length;
            sumX += x + stepX / 2.0;
            sumZ += z + stepZ / 2.0;
            x += stepX;
            z += stepZ;
        }
        int count = Math.max(1, yaws.length);
        return new float[] {(float) (sumX / count), (float) (sumZ / count)};
    }
}
