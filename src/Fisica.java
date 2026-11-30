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
        escena.getCuerpos().removeIf(c -> c instanceof Gas && ((Gas) c).desvanecido());
        soltarGas(escena);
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

    /** Velocidad de una órbita circular de radio r alrededor de una masa. */
    public static double velocidadCircular(double masa, double r) {
        return Math.sqrt(G * masa / r);
    }

    /** Velocidad mínima para escapar de la gravedad de una masa desde la distancia r. */
    public static double velocidadEscape(double masa, double r) {
        return Math.sqrt(2 * G * masa / r);
    }

    /** Punto más cercano de la órbita si se lanza en dirección perpendicular a r con velocidad v. */
    public static double periapsis(double masa, double r, double v) {
        double mu = G * masa;
        double h = r * v;
        double excentricidad = Math.sqrt(1 + (v * v - 2 * mu / r) * h * h / (mu * mu));
        return h * h / (mu * (1 + excentricidad));
    }

    /** Velocidad de un cohete que expulsa gas a ritmo constante tras t segundos: v = v_gas · ln(m0 / m). */
    public static double velocidadCohete(double masaInicial, double gasto, double velocidadGas, double t) {
        return velocidadGas * Math.log(masaInicial / (masaInicial - gasto * t));
    }

    /** Distancia recorrida en esos t segundos: la integral de la velocidad anterior. */
    public static double recorridoCohete(double masaInicial, double gasto, double velocidadGas, double t) {
        double masa = masaInicial - gasto * t;
        return velocidadGas / gasto * (masaInicial - masa - masa * Math.log(masaInicial / masa));
    }

    private static void aplicarEmpuje(List<CuerpoEspacial> cuerpos, double tiempo) {
        for (CuerpoEspacial c : cuerpos) {
            if (c instanceof Cohete) {
                Cohete cohete = (Cohete) c;
                boolean empujando = cohete.puedeEmpujar(tiempo);
                if (empujando) {
                    cohete.setFuerzaEmpuje(new Vector2D(cohete.getEmpuje(), 0));
                }
                cohete.setMotorEncendido(empujando || cohete.expulsandoGas(tiempo));
            }
        }
    }

    /**
     * Cada PERIODO_GAS el cohete suelta un paquete de gas y lo empuja hacia atrás durante ese
     * mismo intervalo. Es un choque: el gas empuja al cohete con la misma fuerza y sentido contrario.
     */
    public static void soltarGas(Escena escena) {
        List<CuerpoEspacial> cuerpos = escena.getCuerpos();
        for (int i = 0, n = cuerpos.size(); i < n; i++) {
            if (cuerpos.get(i) instanceof Cohete) {
                Cohete cohete = (Cohete) cuerpos.get(i);
                if (cohete.debeSoltarGas(escena.getTiempo())) {
                    Gas gas = cohete.soltarGas();
                    escena.agregar(gas);
                    Vector2D fuerzaSobreGas = cohete.fuerzaDelGas().multiplicar(-1);
                    escena.agregarChoque(new Choque(cohete, gas, fuerzaSobreGas, Cohete.PERIODO_GAS));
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
                    double duracion = Choque.duracion(va - vb);
                    double fuerza = b.getMasa() * (vFinal - vb) / duracion;
                    escena.agregarChoque(new Choque(a, b, direccion.multiplicar(fuerza), duracion));
                }
            }
        }
    }
}
