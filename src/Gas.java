import java.awt.Color;
import java.awt.Graphics2D;

public class Gas extends CuerpoEspacial {
    public static final double DISTANCIA_DESVANECE = 60;
    public static final double VIDA_MAXIMA = 6;
    private static final int DIAMETRO = 10;
    private static final int AMPLITUD_VERTICAL = 4;

    private final Vector2D origen;
    private final double desfase;
    private double edad;

    /** El desfase (entre -1 y 1) solo mueve el dibujo unos píxeles arriba o abajo, sin salirse del cohete. */
    public Gas(String nombre, double masa, Vector2D posicion, Vector2D velocidad, double desfase) {
        super(nombre, masa, 1, posicion, velocidad, false);
        this.origen = posicion;
        this.desfase = desfase;
    }

    @Override
    public void mover(double dt) {
        super.mover(dt);
        edad += dt;
    }

    /** 1 al salir del cohete y 0 cuando desaparece: se apaga con la distancia recorrida o con el tiempo. */
    public double getOpacidad() {
        double avance = Math.max(getPosicion().restar(origen).magnitud() / DISTANCIA_DESVANECE, edad / VIDA_MAXIMA);
        return Math.max(0, 1 - avance);
    }

    public boolean desvanecido() {
        return getOpacidad() <= 0;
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
        double opacidad = getOpacidad();
        int yDibujo = y + (int) Math.round(desfase * AMPLITUD_VERTICAL);
        g.setColor(new Color(255, (int) (110 + 100 * opacidad), (int) (40 + 40 * opacidad),
                (int) Math.round(230 * opacidad)));
        g.fillOval(x - DIAMETRO / 2, yDibujo - DIAMETRO / 2, DIAMETRO, DIAMETRO);
    }
}
