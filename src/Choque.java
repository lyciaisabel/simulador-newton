public class Choque {
    public static final double DURACION = 0.5;
    public static final double PENETRACION = 1;

    private final CuerpoEspacial a;
    private final CuerpoEspacial b;
    private final Vector2D fuerzaSobreB;
    private int pasosRestantes;

    /**
     * Duración del choque entre rocas: la velocidad relativa baja de v a 0 de forma uniforme, así que se
     * hunden v · t / 2. Se limita a PENETRACION metros (y a DURACION s en los choques lentos) y se
     * redondea a un número entero de pasos para que la fuerza aplicada sea exactamente m · Δv / t.
     */
    public static double duracion(double velocidadAproximacion) {
        double t = Math.min(DURACION, 2 * PENETRACION / Math.max(velocidadAproximacion, 1e-9));
        return Fisica.DT * Math.max(1, Math.round(t / Fisica.DT));
    }

    public Choque(CuerpoEspacial a, CuerpoEspacial b, Vector2D fuerzaSobreB) {
        this(a, b, fuerzaSobreB, DURACION);
    }

    public Choque(CuerpoEspacial a, CuerpoEspacial b, Vector2D fuerzaSobreB, double duracion) {
        this.a = a;
        this.b = b;
        this.fuerzaSobreB = fuerzaSobreB;
        this.pasosRestantes = (int) Math.round(duracion / Fisica.DT);
    }

    public void aplicar() {
        b.sumarChoque(fuerzaSobreB);
        a.sumarChoque(fuerzaSobreB.multiplicar(-1));
    }

    public void descontarPaso() {
        pasosRestantes--;
    }

    public boolean terminado() {
        return pasosRestantes <= 0;
    }

    public CuerpoEspacial getA() {
        return a;
    }

    public CuerpoEspacial getB() {
        return b;
    }
}
