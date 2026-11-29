import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;

public class Cohete extends CuerpoEspacial {
    public static final double PERIODO_GAS = 0.05;
    private static final double SEPARACION_GAS = 5;

    private final double empuje;
    private final double duracionEmpuje;
    private double gastoGas;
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

    public void configurarGas(double gastoGas, double velocidadGas, double duracionGas) {
        this.gastoGas = gastoGas;
        this.velocidadGas = velocidadGas;
        this.duracionGas = duracionGas;
    }

    public boolean expulsandoGas(double tiempo) {
        return gastoGas > 0 && tiempo < duracionGas - 1e-9;
    }

    public boolean debeSoltarGas(double tiempo) {
        return expulsandoGas(tiempo) && tiempo >= proximaEmision - 1e-9;
    }

    /** Suelta un paquete de gas hacia atrás; el cohete pierde esa masa. */
    public Gas soltarGas() {
        double masaPaquete = gastoGas * PERIODO_GAS;
        perderMasa(masaPaquete);
        proximaEmision += PERIODO_GAS;
        paquetes++;
        Vector2D posicion = getPosicion().sumar(new Vector2D(-SEPARACION_GAS, 0));
        return new Gas("Gas " + paquetes, masaPaquete, posicion, getVelocidad());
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
