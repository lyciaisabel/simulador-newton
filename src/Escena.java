import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Escena {
    public static final String[] NOMBRES = {
            "1. Inercia", "2. F = m · a", "3. Acción y reacción", "4. Gravedad"
    };

    public static final double MASA_COHETE_3 = 1000;
    public static final double MASA_GAS_3 = 50;
    public static final double EMPUJE_3 = 20000;
    public static final double DURACION_EMPUJE_3 = 0.5;
    public static final double MASA_ROCA_A = 200;
    public static final double VELOCIDAD_ROCA_A = 4;
    public static final double MASA_ROCA_B = 300;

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
                return crearAccionReaccion();
            default:
                return crearGravedad();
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

    private static Escena crearAccionReaccion() {
        Escena e = new Escena("Escena 3: Acción y reacción (3.ª ley)",
                "El cohete empuja el gas y el gas empuja al cohete. Al chocar, las rocas se empujan con fuerzas iguales y opuestas.");
        Cohete cohete = new Cohete(MASA_COHETE_3, new Vector2D(0, 15), Vector2D.CERO, EMPUJE_3, DURACION_EMPUJE_3);
        Gas gas = new Gas(MASA_GAS_3, new Vector2D(-6, 15));
        cohete.setGas(gas);
        e.agregar(gas);
        e.agregar(cohete);
        e.agregar(new Asteroide("Roca A", MASA_ROCA_A, 3, new Vector2D(-20, -15),
                new Vector2D(VELOCIDAD_ROCA_A, 0), true));
        e.agregar(new Asteroide("Roca B", MASA_ROCA_B, 4, new Vector2D(10, -15), Vector2D.CERO, true));
        e.tiempoParada = 14;
        e.escala = 4.5;
        e.centroX = 55;
        e.escalaFuerza = 0.004;
        e.escalaVelocidad = 4;
        e.iniciar();
        return e;
    }

    private static Escena crearGravedad() {
        Escena e = new Escena("Escena 4: Gravedad",
                "La gravedad del asteroide curva la trayectoria del cohete: F = G · m1 · m2 / r².");
        e.agregar(new Asteroide("Asteroide", 1e15, 100, Vector2D.CERO, Vector2D.CERO, false));
        e.agregar(new Cohete(1000, new Vector2D(0, 1000), new Vector2D(9, 0), 0, 0));
        e.gravedadActiva = true;
        e.multiplicadorTiempo = 60;
        e.escala = 0.17;
        e.centroY = -272;
        e.escalaFuerza = 1;
        e.escalaVelocidad = 8;
        e.iniciar();
        return e;
    }

    private void ajustarVista(double recorrido) {
        escala = Math.min(20, 600 / Math.max(Math.abs(recorrido), 1));
        centroX = recorrido / 2;
        centroY = 0;
    }

    private void agregar(CuerpoEspacial cuerpo) {
        cuerpos.add(cuerpo);
    }

    private void iniciar() {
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
