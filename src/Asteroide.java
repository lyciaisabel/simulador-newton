import java.awt.Color;
import java.awt.Graphics2D;

public class Asteroide extends CuerpoEspacial {
    private static final double[] FORMA = {1.0, 0.82, 0.95, 0.78, 1.0, 0.86, 0.92, 0.8};

    public Asteroide(String nombre, double masa, double radio,
                     Vector2D posicion, Vector2D velocidad, boolean colisiona) {
        super(nombre, masa, radio, posicion, velocidad, colisiona);
    }

    @Override
    public void dibujar(Graphics2D g, int x, int y, double escala) {
        int r = (int) Math.max(10, getRadio() * escala);
        int n = FORMA.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            double angulo = 2 * Math.PI * i / n;
            xs[i] = x + (int) Math.round(Math.cos(angulo) * r * FORMA[i]);
            ys[i] = y - (int) Math.round(Math.sin(angulo) * r * FORMA[i]);
        }
        g.setColor(new Color(130, 125, 120));
        g.fillPolygon(xs, ys, n);
        g.setColor(new Color(95, 90, 85));
        g.fillOval(x - r / 3, y - r / 3, r / 3, r / 3);
        g.fillOval(x + r / 6, y + r / 8, r / 4, r / 4);
    }
}
