import java.awt.Color;
import java.awt.Graphics2D;

public class Cometa extends CuerpoEspacial {

    public Cometa(double masa, Vector2D posicion, Vector2D velocidad) {
        super("Cometa", masa, 1, posicion, velocidad, false);
    }

    @Override
    public void dibujar(Graphics2D g, int x, int y, double escala) {
        Vector2D direccion = getVelocidad().normalizado();
        double dx = -direccion.getX();
        double dy = direccion.getY();
        if (direccion.magnitud() == 0) {
            dx = -1;
            dy = 0;
        }
        int colaX = x + (int) Math.round(dx * 60);
        int colaY = y + (int) Math.round(dy * 60);
        int px = (int) Math.round(-dy * 7);
        int py = (int) Math.round(dx * 7);
        g.setColor(new Color(150, 200, 255, 110));
        g.fillPolygon(new int[]{x + px, colaX, x - px}, new int[]{y + py, colaY, y - py}, 3);
        g.setColor(new Color(225, 240, 255));
        g.fillOval(x - 7, y - 7, 14, 14);
    }
}
