public class Choque {
    public static final double DURACION = 0.5;

    private final CuerpoEspacial a;
    private final CuerpoEspacial b;
    private final Vector2D fuerzaSobreB;
    private int pasosRestantes;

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
