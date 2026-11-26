import java.awt.Color;
import java.awt.Graphics2D;

public class Gas extends CuerpoEspacial {

    public Gas(double masa, Vector2D posicion) {
        super("Gas", masa, 1, posicion, Vector2D.CERO, false);
    }

    @Override
    public Color getColorEmpuje() {
        return new Color(240, 70, 70);
    }

    @Override
    public String getEtiquetaEmpuje() {
        return "fuerza del cohete";
    }

    @Override
    public void dibujar(Graphics2D g, int x, int y, double escala) {
        g.setColor(new Color(255, 150, 50, 200));
        g.fillOval(x - 7, y - 7, 14, 14);
        g.setColor(new Color(255, 200, 80, 160));
        g.fillOval(x - 12, y - 4, 9, 9);
        g.fillOval(x + 2, y - 10, 8, 8);
        g.fillOval(x + 1, y + 3, 7, 7);
    }
}
