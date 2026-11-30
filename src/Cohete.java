import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.Random;

public class Cohete extends CuerpoEspacial {
    public static final double PERIODO_GAS = 0.05;
    private static final double SEPARACION_GAS = 2;

    private final double empuje;
    private final double duracionEmpuje;
    private final Random aleatorio = new Random(5);
    private double gastoGas;
    private double masaPaquete;
    private double velocidadGas;
    private double duracionGas;
    private double proximaEmision;
    private int paquetes;
    private boolean motorEncendido;

    public Cohete(double masa, Vector2D posicion, Vector2D velocidad,
                  double empuje, double duracionEmpuje) {
        super("Cohete", masa, 3, posicion, velocidad, false);
        this.empuje = empuje;
        this.duracionEmpuje = duracionEmpuje;
    }

    public boolean puedeEmpujar(double tiempo) {
        return empuje != 0 && tiempo < duracionEmpuje - 1e-9;
    }

    public double getEmpuje() {
        return empuje;
    }

    /**
     * Prepara la expulsión de masaGas kg de gas a velocidadGas m/s (respecto al cohete), a ritmo
     * constante durante la duración indicada, que se ajusta a un número entero de paquetes.
     */
    public void configurarGas(double masaGas, double velocidadGas, double duracion) {
        int numeroPaquetes = Math.max(1, (int) Math.round(duracion / PERIODO_GAS));
        this.duracionGas = numeroPaquetes * PERIODO_GAS;
        this.masaPaquete = masaGas / numeroPaquetes;
        this.gastoGas = masaGas / duracionGas;
        this.velocidadGas = velocidadGas;
    }

    public boolean expulsandoGas(double tiempo) {
        return masaPaquete > 0 && tiempo < duracionGas - 1e-9;
    }

    public boolean debeSoltarGas(double tiempo) {
        return expulsandoGas(tiempo) && tiempo >= proximaEmision - 1e-9;
    }

    /** Suelta un paquete de gas hacia atrás; el cohete pierde esa masa. */
    public Gas soltarGas() {
        perderMasa(masaPaquete);
        proximaEmision += PERIODO_GAS;
        paquetes++;
        Vector2D posicion = getPosicion().sumar(new Vector2D(-SEPARACION_GAS, 0));
        double desfase = 2 * aleatorio.nextDouble() - 1;
        return new Gas("Gas " + paquetes, masaPaquete, posicion, getVelocidad(), desfase);
    }

    /** Gasto de gas en kg/s. */
    public double getGasto() {
        return gastoGas;
    }

    public double getDuracionGas() {
        return duracionGas;
    }

    public int getPaquetes() {
        return paquetes;
    }

    public double getMasaExpulsada() {
        return paquetes * masaPaquete;
    }

    /** Fuerza que el gas ejerce sobre el cohete: F = (dm/dt) · v_gas. */
    public Vector2D fuerzaDelGas() {
        return new Vector2D(gastoGas * velocidadGas, 0);
    }

    public void setMotorEncendido(boolean motorEncendido) {
        this.motorEncendido = motorEncendido;
    }

    @Override
    public void dibujar(Graphics2D g, int x, int y, double escala) {
        AffineTransform original = g.getTransform();
        if (getVelocidad().magnitud() > 0) {
            g.rotate(Math.atan2(-getVelocidad().getY(), getVelocidad().getX()), x, y);
        }
        if (motorEncendido) {
            g.setColor(new Color(255, 140, 30));
            g.fillPolygon(new int[]{x - 16, x - 38, x - 16}, new int[]{y - 7, y, y + 7}, 3);
            g.setColor(new Color(255, 230, 90));
            g.fillPolygon(new int[]{x - 16, x - 28, x - 16}, new int[]{y - 4, y, y + 4}, 3);
        }
        g.setColor(new Color(220, 60, 60));
        g.fillPolygon(new int[]{x - 16, x - 24, x - 6}, new int[]{y - 9, y - 18, y - 9}, 3);
        g.fillPolygon(new int[]{x - 16, x - 24, x - 6}, new int[]{y + 9, y + 18, y + 9}, 3);
        g.setColor(new Color(225, 225, 230));
        g.fillPolygon(new int[]{x + 24, x + 12, x - 16, x - 16, x + 12},
                new int[]{y, y - 9, y - 9, y + 9, y + 9}, 5);
        g.setColor(new Color(90, 160, 240));
        g.fillOval(x, y - 4, 8, 8);
        g.setTransform(original);
    }
}
