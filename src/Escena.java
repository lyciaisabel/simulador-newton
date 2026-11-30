import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Escena {
    public static final String[] NOMBRES = {
            "1. Inercia", "2. F = m · a", "3. Acción y reacción", "4. Gravedad"
    };

    public static final double MASA_ROCA_A = 200;
    public static final double MASA_ROCA_B = 300;
    public static final double RADIO_ROCA_A = 3;
    public static final double RADIO_ROCA_B = 4;
    public static final double POSICION_ROCA_A = -20;
    public static final double POSICION_ROCA_B = 10;
    public static final double RADIO_ASTEROIDE_4 = 100;
    private static final double ANCHO_VISTA = 1000;

    private final String titulo;
    private final String descripcion;
    private final List<CuerpoEspacial> cuerpos = new ArrayList<>();
    private final List<Choque> choques = new ArrayList<>();
    private final Set<String> paresChocados = new HashSet<>();
    private double tiempo;
    private double tiempoParada = Double.POSITIVE_INFINITY;
    private double escala = 10;
    private double centroX;
    private double centroY;
    private boolean gravedadActiva;
    private double multiplicadorTiempo = 1;
    private double escalaFuerza = 0.01;
    private double escalaVelocidad = 10;
    private double acumulador;

    private Escena(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public static Escena crear(int numero, Configuracion c) {
        switch (numero) {
            case 1:
                return crearInercia(c);
            case 2:
                return crearSegundaLey(c);
            case 3:
                return crearAccionReaccion(c);
            default:
                return crearGravedad(c);
        }
    }

    private static Escena crearInercia(Configuracion c) {
        Escena e = new Escena("Escena 1: Inercia (1.ª ley)",
                "Sin fuerzas, el cometa sigue en línea recta a velocidad constante.");
        e.agregar(new Cometa(1000, Vector2D.CERO, new Vector2D(c.getVelocidadCometa(), 0)));
        e.tiempoParada = c.getTiempoEscena1();
        e.ajustarVista(c.getVelocidadCometa() * c.getTiempoEscena1());
        e.escalaVelocidad = 15;
        e.iniciar();
        return e;
    }

    private static Escena crearSegundaLey(Configuracion c) {
        Escena e = new Escena("Escena 2: F = m · a (2.ª ley)",
                "El empuje del motor acelera el cohete: a = F / m.");
        e.agregar(new Cohete(c.getMasaCohete(), Vector2D.CERO,
                new Vector2D(c.getVelocidadInicial(), 0), c.getEmpuje(), Double.POSITIVE_INFINITY));
        double t = c.getTiempoEscena2();
        double a = c.getEmpuje() / c.getMasaCohete();
        e.tiempoParada = t;
        e.ajustarVista(c.getVelocidadInicial() * t + 0.5 * a * t * t);
        e.escalaFuerza = 80 / Math.max(Math.abs(c.getEmpuje()), 1);
        e.escalaVelocidad = 3;
        e.iniciar();
        return e;
    }

    /** Velocidad (m/s) a la que se mueven juntas las rocas tras el choque (momento conservado). */
    public static double velocidadRocasTrasChoque(double velocidadRocaA) {
        return MASA_ROCA_A * velocidadRocaA / (MASA_ROCA_A + MASA_ROCA_B);
    }

    /** Tiempo (s) que tarda la roca A en alcanzar a la roca B, que está en reposo. */
    public static double tiempoChoqueRocas(double velocidadRocaA) {
        double separacion = POSICION_ROCA_B - POSICION_ROCA_A - (RADIO_ROCA_A + RADIO_ROCA_B);
        return separacion / velocidadRocaA;
    }

    private static Escena crearAccionReaccion(Configuracion c) {
        Escena e = new Escena("Escena 3: Acción y reacción (3.ª ley)",
                "El gas empuja al cohete y el cohete al gas. Al chocar, las rocas se empujan con fuerzas iguales y opuestas.");
        double tiempo = c.getTiempoEscena3();
        double velocidadRocaA = c.getVelocidadRocaA();
        Cohete cohete = new Cohete(c.getMasaCohete3(), new Vector2D(0, 15), Vector2D.CERO, 0, 0);
        cohete.configurarGas(c.getMasaGas3(), c.getVelocidadGas(), tiempo);
        e.agregar(cohete);
        e.agregar(new Asteroide("Roca A", MASA_ROCA_A, RADIO_ROCA_A, new Vector2D(POSICION_ROCA_A, -15),
                new Vector2D(velocidadRocaA, 0), true));
        e.agregar(new Asteroide("Roca B", MASA_ROCA_B, RADIO_ROCA_B, new Vector2D(POSICION_ROCA_B, -15),
                Vector2D.CERO, true));
        e.tiempoParada = tiempo;
        e.ajustarVistaAccionReaccion(c, cohete);
        e.multiplicadorTiempo = Math.max(1, tiempo / 40);
        double fuerzaRocas = MASA_ROCA_B * velocidadRocasTrasChoque(velocidadRocaA) / Choque.duracion(velocidadRocaA);
        e.escalaFuerza = 120 / Math.max(cohete.getGasto() * c.getVelocidadGas(), fuerzaRocas);
        e.escalaVelocidad = 10;
        e.iniciar();
        return e;
    }

    /** Encuadra de principio a fin el recorrido del cohete y de las rocas, sea cual sea su velocidad. */
    private void ajustarVistaAccionReaccion(Configuracion c, Cohete cohete) {
        double velocidadRocaA = c.getVelocidadRocaA();
        double velocidadRocas = velocidadRocasTrasChoque(velocidadRocaA);
        double tras = tiempoParada - tiempoChoqueRocas(velocidadRocaA);
        double rocaBFinal = POSICION_ROCA_B + velocidadRocas * (tras - Choque.duracion(velocidadRocaA) / 2);

        double quema = Math.min(tiempoParada, cohete.getDuracionGas());
        double masa = c.getMasaCohete3();
        double ve = c.getVelocidadGas();
        double coheteFinal = Fisica.recorridoCohete(masa, cohete.getGasto(), ve, quema)
                + Fisica.velocidadCohete(masa, cohete.getGasto(), ve, quema) * (tiempoParada - quema);

        double izquierda = POSICION_ROCA_A - RADIO_ROCA_A;
        double derecha = Math.max(coheteFinal, rocaBFinal);
        double margenIzquierdo = 70;
        double margenDerecho = 170;
        escala = Math.min(8, (ANCHO_VISTA - margenIzquierdo - margenDerecho) / (derecha - izquierda));
        centroX = izquierda + (ANCHO_VISTA / 2 - margenIzquierdo) / escala;
        centroY = 0;
    }

    private static Escena crearGravedad(Configuracion c) {
        Escena e = new Escena("Escena 4: Gravedad",
                "La gravedad del asteroide curva la trayectoria del cohete: F = G · m1 · m2 / r².");
        double r0 = c.getDistancia();
        double v0 = c.getVelocidadOrbital();
        e.agregar(new Asteroide("Asteroide", c.getMasaAsteroide(), RADIO_ASTEROIDE_4, Vector2D.CERO, Vector2D.CERO, false));
        e.agregar(new Cohete(c.getMasaCohete4(), new Vector2D(0, r0), new Vector2D(v0, 0), 0, 0));
        e.gravedadActiva = true;
        e.ajustarVistaOrbita(c.getMasaAsteroide(), r0, v0);
        double fuerzaInicial = Fisica.G * c.getMasaAsteroide() * c.getMasaCohete4() / (r0 * r0);
        e.escalaFuerza = 66 / fuerzaInicial;
        e.escalaVelocidad = 72 / v0;
        e.iniciar();
        return e;
    }

    /** Encuadra la órbita completa y acelera el tiempo para que una vuelta dure unos 15 s de pantalla. */
    private void ajustarVistaOrbita(double masaAsteroide, double r0, double v0) {
        double mu = Fisica.G * masaAsteroide;
        double energia = v0 * v0 / 2 - mu / r0;
        double periodo;
        if (energia < 0) {
            double a = -mu / (2 * energia);
            double otroExtremo = 2 * a - r0;
            double semiejeMenor = Math.sqrt(r0 * otroExtremo);
            escala = Math.min(430 / (r0 + otroExtremo), 800 / (2 * semiejeMenor));
            centroY = (r0 - otroExtremo) / 2;
            periodo = 2 * Math.PI * Math.sqrt(a * a * a / mu);
        } else {
            escala = 100 / r0;
            centroY = 0;
            periodo = 2 * Math.PI * Math.sqrt(r0 * r0 * r0 / mu);
        }
        multiplicadorTiempo = Math.max(1, Math.min(400, periodo / 15));
    }

    private void ajustarVista(double recorrido) {
        escala = Math.min(20, 600 / Math.max(Math.abs(recorrido), 1));
        centroX = recorrido / 2;
        centroY = 0;
    }

    public void agregar(CuerpoEspacial cuerpo) {
        cuerpos.add(cuerpo);
    }

    private void iniciar() {
        Fisica.soltarGas(this);
        Fisica.calcularFuerzas(this);
        for (CuerpoEspacial c : cuerpos) {
            c.guardarRastro();
        }
    }

    public void avanzar(double segundos) {
        acumulador += segundos * multiplicadorTiempo;
        while (acumulador >= Fisica.DT - 1e-12 && !terminada()) {
            Fisica.paso(this);
            acumulador -= Fisica.DT;
        }
        Fisica.calcularFuerzas(this);
        for (CuerpoEspacial c : cuerpos) {
            c.guardarRastro();
        }
    }

    public boolean terminada() {
        return tiempo >= tiempoParada - 1e-9;
    }

    public boolean yaChocaron(CuerpoEspacial a, CuerpoEspacial b) {
        return paresChocados.contains(clave(a, b));
    }

    public void agregarChoque(Choque choque) {
        choques.add(choque);
        paresChocados.add(clave(choque.getA(), choque.getB()));
    }

    private String clave(CuerpoEspacial a, CuerpoEspacial b) {
        return a.getNombre() + "|" + b.getNombre();
    }

    public void sumarTiempo(double dt) {
        tiempo += dt;
    }

    public CuerpoEspacial buscar(String nombre) {
        for (CuerpoEspacial c : cuerpos) {
            if (c.getNombre().equals(nombre)) {
                return c;
            }
        }
        return null;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public List<CuerpoEspacial> getCuerpos() {
        return cuerpos;
    }

    public List<Choque> getChoques() {
        return choques;
    }

    public double getTiempo() {
        return tiempo;
    }

    public double getEscala() {
        return escala;
    }

    public double getCentroX() {
        return centroX;
    }

    public double getCentroY() {
        return centroY;
    }

    public boolean isGravedadActiva() {
        return gravedadActiva;
    }

    public double getEscalaFuerza() {
        return escalaFuerza;
    }

    public double getEscalaVelocidad() {
        return escalaVelocidad;
    }
}
