import java.util.List;

public class Fisica {
    public static final double G = 6.674e-11;
    public static final double DT = 0.001;

    public static void paso(Escena escena) {
        calcularFuerzas(escena);
        for (CuerpoEspacial c : escena.getCuerpos()) {
            c.mover(DT);
        }
        for (Choque choque : escena.getChoques()) {
            choque.descontarPaso();
        }
        escena.getChoques().removeIf(Choque::terminado);
        escena.sumarTiempo(DT);
    }

    public static void calcularFuerzas(Escena escena) {
        List<CuerpoEspacial> cuerpos = escena.getCuerpos();
        for (CuerpoEspacial c : cuerpos) {
            c.reiniciarFuerzas();
        }
        aplicarEmpuje(cuerpos, escena.getTiempo());
        if (escena.isGravedadActiva()) {
            aplicarGravedad(cuerpos);
        }
        detectarChoques(escena);
        for (Choque choque : escena.getChoques()) {
            choque.aplicar();
        }
        for (CuerpoEspacial c : cuerpos) {
            c.actualizarAceleracion();
        }
    }

    public static Vector2D fuerzaGravedad(CuerpoEspacial a, CuerpoEspacial b) {
        Vector2D r = b.getPosicion().restar(a.getPosicion());
        double d = r.magnitud();
        if (d == 0) {
            return Vector2D.CERO;
        }
        double f = G * a.getMasa() * b.getMasa() / (d * d);
        return r.normalizado().multiplicar(f);
    }

    private static void aplicarEmpuje(List<CuerpoEspacial> cuerpos, double tiempo) {
        for (CuerpoEspacial c : cuerpos) {
            if (c instanceof Cohete) {
                Cohete cohete = (Cohete) c;
                boolean encendido = cohete.puedeEmpujar(tiempo);
                cohete.setMotorEncendido(encendido);
                if (encendido) {
                    Vector2D fuerza = new Vector2D(cohete.getEmpuje(), 0);
                    cohete.setFuerzaEmpuje(fuerza);
                    if (cohete.getGas() != null) {
                        cohete.getGas().setFuerzaEmpuje(fuerza.multiplicar(-1));
                    }
                }
            }
        }
    }

    private static void aplicarGravedad(List<CuerpoEspacial> cuerpos) {
        for (int i = 0; i < cuerpos.size(); i++) {
            for (int j = i + 1; j < cuerpos.size(); j++) {
                CuerpoEspacial a = cuerpos.get(i);
                CuerpoEspacial b = cuerpos.get(j);
                Vector2D f = fuerzaGravedad(a, b);
                a.sumarGravedad(f);
                b.sumarGravedad(f.multiplicar(-1));
            }
        }
    }

    private static void detectarChoques(Escena escena) {
        List<CuerpoEspacial> cuerpos = escena.getCuerpos();
        for (int i = 0; i < cuerpos.size(); i++) {
            for (int j = i + 1; j < cuerpos.size(); j++) {
                CuerpoEspacial a = cuerpos.get(i);
                CuerpoEspacial b = cuerpos.get(j);
                if (!a.isColisiona() || !b.isColisiona() || escena.yaChocaron(a, b)) {
                    continue;
                }
                Vector2D r = b.getPosicion().restar(a.getPosicion());
                double d = r.magnitud();
                if (d <= a.getRadio() + b.getRadio()) {
                    Vector2D direccion = r.normalizado();
                    double va = a.getVelocidad().productoEscalar(direccion);
                    double vb = b.getVelocidad().productoEscalar(direccion);
                    double vFinal = (a.getMasa() * va + b.getMasa() * vb) / (a.getMasa() + b.getMasa());
                    double fuerza = b.getMasa() * (vFinal - vb) / Choque.DURACION;
                    escena.agregarChoque(new Choque(a, b, direccion.multiplicar(fuerza)));
                }
            }
        }
    }
}
