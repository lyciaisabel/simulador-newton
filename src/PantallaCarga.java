import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;

/** Pantalla de carga: una manzana cae sobre la cabeza de Newton mientras avanza la barra. */
public class PantallaCarga extends JPanel {
    private static final int ANCHO = 640;
    private static final int ALTO = 420;
    private static final double DURACION_MS = 3800;
    private static final double INSTANTE_VIBRA = 500;
    private static final double INSTANTE_CAIDA = 1100;
    private static final double GRAVEDAD = 1000;

    private static final int NEWTON_X = 440;
    private static final int NEWTON_Y = 290;
    private static final double ESCALA_NEWTON = 75;
    private static final int RAMA_X = 440;
    private static final int RAMA_Y = 52;
    private static final int COLGADA_Y = 77;
    private static final int RADIO_MANZANA = 15;

    private double ms;
    private double manzanaX = RAMA_X;
    private double manzanaY = COLGADA_Y;
    private double velocidadX;
    private double velocidadY;
    private double msGolpe = -1;
    private long ultimoTick = System.nanoTime();

    PantallaCarga() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setOpaque(true);
    }

    public static void mostrar(Runnable alTerminar) {
        JWindow ventana = new JWindow();
        PantallaCarga pantalla = new PantallaCarga();
        ventana.setContentPane(pantalla);
        ventana.pack();
        ventana.setLocationRelativeTo(null);
        ventana.setAlwaysOnTop(true);
        ventana.setVisible(true);
        Timer temporizador = new Timer(16, null);
        temporizador.addActionListener(e -> {
            pantalla.avanzarReloj();
            pantalla.repaint();
            if (pantalla.terminada()) {
                temporizador.stop();
                ventana.dispose();
                alTerminar.run();
            }
        });
        temporizador.start();
    }

    private void avanzarReloj() {
        long ahora = System.nanoTime();
        avanzar((ahora - ultimoTick) / 1e9);
        ultimoTick = ahora;
    }

    boolean terminada() {
        return ms >= DURACION_MS;
    }

    /** Mueve la manzana: cuelga, cae por la gravedad, rebota en la peluca y rueda hasta caer. */
    void avanzar(double segundos) {
        segundos = Math.min(segundos, 0.05);
        ms += segundos * 1000;
        if (ms < INSTANTE_CAIDA) {
            return;
        }
        velocidadY += GRAVEDAD * segundos;
        manzanaX += velocidadX * segundos;
        manzanaY += velocidadY * segundos;
        double suelo = superficieCabeza(manzanaX) - RADIO_MANZANA;
        if (manzanaY > suelo) {
            manzanaY = suelo;
            if (msGolpe < 0) {
                msGolpe = ms;
                velocidadX = 150;
            }
            velocidadY = velocidadY > 60 ? -0.4 * velocidadY : 0;
        }
    }

    /** Altura de la peluca (elipse) bajo la posición x; fuera de la cabeza no hay superficie. */
    private double superficieCabeza(double x) {
        double u = (x - NEWTON_X) / 110;
        if (Math.abs(u) >= 1) {
            return 1e9;
        }
        return 300 - 103 * Math.sqrt(1 - u * u);
    }

    private DibujoNewton.Expresion expresion() {
        if (msGolpe >= 0) {
            return ms - msGolpe < 900 ? DibujoNewton.Expresion.GOLPE : DibujoNewton.Expresion.NORMAL;
        }
        return ms < INSTANTE_VIBRA ? DibujoNewton.Expresion.NORMAL : DibujoNewton.Expresion.MIRANDO_ARRIBA;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        dibujarCielo(g);
        dibujarArbol(g);
        double temblor = 0;
        if (msGolpe >= 0) {
            double t = (ms - msGolpe) / 1000;
            temblor = 5 * Math.exp(-t / 0.12) * Math.sin(t * 40);
        }
        DibujoNewton.cabeza(g, NEWTON_X, NEWTON_Y + temblor, ESCALA_NEWTON, expresion());
        if (msGolpe >= 0 && ms - msGolpe < 1500) {
            dibujarEstrellasGolpe(g, (ms - msGolpe) / 1000);
        }
        dibujarManzana(g);
        if (msGolpe >= 0 && ms - msGolpe > 700) {
            dibujarEureka(g, Math.min(1, (ms - msGolpe - 700) / 250));
        }
        dibujarTitulo(g);
        dibujarProgreso(g);

        g.setColor(new Color(110, 100, 190));
        g.setStroke(new BasicStroke(2));
        g.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
        g.dispose();
    }

    private void dibujarCielo(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(8, 12, 40), 0, ALTO, new Color(40, 40, 110)));
        g.fillRect(0, 0, ANCHO, ALTO);
        Random aleatorio = new Random(7);
        for (int i = 0; i < 70; i++) {
            int x = aleatorio.nextInt(ANCHO);
            int y = 60 + aleatorio.nextInt(300);
            int brillo = 140 + aleatorio.nextInt(115);
            g.setColor(new Color(brillo, brillo, brillo));
            g.fillOval(x, y, 2, 2);
        }
        g.setColor(new Color(245, 240, 215));
        g.fill(new Ellipse2D.Double(60, 80, 56, 56));
        g.setColor(new Color(8, 12, 40, 70));
        g.fill(new Ellipse2D.Double(70, 98, 12, 12));
        g.fill(new Ellipse2D.Double(92, 112, 9, 9));
    }

    private void dibujarArbol(Graphics2D g) {
        g.setColor(new Color(92, 62, 38));
        g.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-10, 40, RAMA_X + 40, RAMA_Y));
        g.setStroke(new BasicStroke(1));
        Random aleatorio = new Random(11);
        for (int i = 0; i < 11; i++) {
            double radio = 38 + aleatorio.nextInt(22);
            double x = i * 62 - 10;
            g.setColor(i % 2 == 0 ? new Color(26, 84, 52) : new Color(38, 108, 62));
            g.fill(new Ellipse2D.Double(x - radio, 12 - radio, 2 * radio, 2 * radio * 0.9));
        }
        g.setColor(new Color(60, 140, 75));
        g.fill(new Ellipse2D.Double(RAMA_X + 30, RAMA_Y - 22, 38, 20));
        g.fill(new Ellipse2D.Double(RAMA_X - 70, RAMA_Y - 20, 34, 18));
    }

    private void dibujarManzana(Graphics2D g) {
        double x = manzanaX;
        if (ms < INSTANTE_CAIDA) {
            double fuerza = Math.max(0, (ms - INSTANTE_VIBRA) / (INSTANTE_CAIDA - INSTANTE_VIBRA));
            x += fuerza * 4 * Math.sin(ms / 40);
            g.setColor(new Color(100, 70, 40));
            g.setStroke(new BasicStroke(2));
            g.draw(new Line2D.Double(RAMA_X, RAMA_Y, x, manzanaY - RADIO_MANZANA * 1.3));
        }
        DibujoNewton.manzana(g, x, manzanaY, RADIO_MANZANA);
    }

    private void dibujarEstrellasGolpe(Graphics2D g, double t) {
        double alfa = Math.max(0, 1 - t / 1.5);
        g.setColor(new Color(255, 225, 70, (int) (255 * alfa)));
        for (int i = 0; i < 3; i++) {
            double angulo = t * 6 + i * 2 * Math.PI / 3;
            double x = NEWTON_X + Math.cos(angulo) * 70;
            double y = NEWTON_Y - 125 + Math.sin(angulo) * 14;
            g.fill(estrella(x, y, 9));
        }
    }

    private Path2D estrella(double cx, double cy, double r) {
        Path2D forma = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double radio = i % 2 == 0 ? r : r * 0.45;
            double angulo = -Math.PI / 2 + i * Math.PI / 5;
            double x = cx + Math.cos(angulo) * radio;
            double y = cy + Math.sin(angulo) * radio;
            if (i == 0) {
                forma.moveTo(x, y);
            } else {
                forma.lineTo(x, y);
            }
        }
        forma.closePath();
        return forma;
    }

    private void dibujarEureka(Graphics2D g, double aparicion) {
        int x = 210;
        int y = 125;
        g.setColor(new Color(255, 250, 225, (int) (245 * aparicion)));
        g.fill(new RoundRectangle2D.Double(x, y, 130, 42, 18, 18));
        Path2D cola = new Path2D.Double();
        cola.moveTo(x + 110, y + 40);
        cola.lineTo(x + 140, y + 66);
        cola.lineTo(x + 92, y + 40);
        cola.closePath();
        g.fill(cola);
        g.setColor(new Color(70, 45, 20, (int) (255 * aparicion)));
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString("¡Eureka!", x + 16, y + 29);
    }

    private void dibujarTitulo(Graphics2D g) {
        g.setFont(new Font("SansSerif", Font.BOLD, 30));
        String[] lineas = {"Simulador", "de Newton", "en el espacio"};
        for (int i = 0; i < lineas.length; i++) {
            g.setColor(new Color(0, 0, 0, 120));
            g.drawString(lineas[i], 36, 252 + i * 40);
            g.setColor(i == 1 ? new Color(255, 215, 90) : Color.WHITE);
            g.drawString(lineas[i], 34, 250 + i * 40);
        }
    }

    private void dibujarProgreso(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(2, 372, ANCHO - 4, ALTO - 374);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.drawString("Cargando simulador…", 34, 394);
        double progreso = Math.min(1, ms / DURACION_MS);
        g.setColor(new Color(255, 255, 255, 50));
        g.fill(new RoundRectangle2D.Double(34, 402, ANCHO - 68, 7, 7, 7));
        g.setPaint(new GradientPaint(34, 0, new Color(255, 200, 70), ANCHO - 34, 0, new Color(235, 70, 60)));
        g.fill(new RoundRectangle2D.Double(34, 402, (ANCHO - 68) * progreso, 7, 7, 7));
    }
}
