import java.awt.Color;
import java.awt.Graphics2D;

public class Gas extends CuerpoEspacial {

    public Gas(String nombre, double masa, Vector2D posicion, Vector2D velocidad) {
        super(nombre, masa, 1, posicion, velocidad, false);
    }

    @Override
    public void guardarRastro() {
        // Cada paquete de gas es una partícula suelta: sin rastro para no recargar el dibujo.
    }

    @Override
    public boolean mostrarFlechas() {
        return getFuerzaChoque().magnitud() > 0;
    }

    @Override
    public boolean mostrarEnDatos() {
        return false;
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
