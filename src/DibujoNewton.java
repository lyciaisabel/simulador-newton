import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Dibuja a Isaac Newton y la manzana con Java2D; lo usan la pantalla de carga y el icono. */
public final class DibujoNewton {
    public enum Expresion { NORMAL, MIRANDO_ARRIBA, GOLPE }

    private static final Color PIEL = new Color(244, 208, 174);
    private static final Color PIEL_SOMBRA = new Color(205, 150, 120);
    private static final Color PELUCA = new Color(238, 234, 226);
    private static final Color PELUCA_BORDE = new Color(140, 132, 128);
    private static final Color ABRIGO = new Color(122, 38, 52);
    private static final Color TRAZO = new Color(95, 60, 50);
    private static final int[] TAMANOS_ICONO = {16, 32, 48, 64, 128, 256};

    private DibujoNewton() {
    }

    /** Dibuja la cabeza y los hombros con el centro de la cara en (cx, cy); s son píxeles por unidad. */
    public static void cabeza(Graphics2D g0, double cx, double cy, double s, Expresion expresion) {
        Graphics2D g = (Graphics2D) g0.create();
        activarSuavizado(g);
        g.translate(cx, cy);
        g.scale(s, s);
        g.setStroke(new BasicStroke(0.04f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        dibujarCuerpo(g);
        dibujarRizos(g, rizosLaterales());
        g.setColor(PIEL);
        Ellipse2D cara = new Ellipse2D.Double(-0.72, -0.8, 1.44, 1.7);
        g.fill(cara);
        g.setColor(PIEL_SOMBRA);
        g.draw(cara);
        dibujarRizos(g, rizosFrontales());
        dibujarRostro(g, expresion);
        g.dispose();
    }

    private static void dibujarCuerpo(Graphics2D g) {
        g.setColor(ABRIGO);
        g.fill(new RoundRectangle2D.Double(-1.25, 1.0, 2.5, 1.5, 0.8, 0.8));
        g.setColor(PIEL_SOMBRA);
        g.fill(new Rectangle2D.Double(-0.28, 0.7, 0.56, 0.5));

        Path2D chorrera = new Path2D.Double();
        chorrera.moveTo(-0.32, 1.0);
        chorrera.lineTo(0.32, 1.0);
        chorrera.lineTo(0.2, 1.6);
        chorrera.lineTo(0, 1.42);
        chorrera.lineTo(-0.2, 1.6);
        chorrera.closePath();
        g.setColor(Color.WHITE);
        g.fill(chorrera);
        g.setColor(new Color(170, 165, 170));
        g.draw(chorrera);
        g.draw(new Line2D.Double(0, 1.1, 0, 1.4));
    }

    private static List<double[]> rizosLaterales() {
        List<double[]> rizos = new ArrayList<>();
        for (int lado = -1; lado <= 1; lado += 2) {
            for (int i = 0; i < 5; i++) {
                rizos.add(new double[]{lado * 0.98, -0.35 + i * 0.35, 0.36});
            }
            for (int i = 0; i < 3; i++) {
                rizos.add(new double[]{lado * 1.2, 0.05 + i * 0.4, 0.3});
            }
        }
        return rizos;
    }

    private static List<double[]> rizosFrontales() {
        List<double[]> rizos = new ArrayList<>();
        for (int i = 0; i <= 6; i++) {
            double angulo = Math.PI + i * Math.PI / 6;
            rizos.add(new double[]{Math.cos(angulo) * 0.8, -0.1 + Math.sin(angulo) * 0.78, 0.32});
        }
        return rizos;
    }

    /** Primero todos los círculos en gris y luego en blanco: queda un único contorno exterior. */
    private static void dibujarRizos(Graphics2D g, List<double[]> rizos) {
        g.setColor(PELUCA_BORDE);
        for (double[] r : rizos) {
            g.fill(new Ellipse2D.Double(r[0] - r[2] - 0.035, r[1] - r[2] - 0.035, 2 * r[2] + 0.07, 2 * r[2] + 0.07));
        }
        g.setColor(PELUCA);
        for (double[] r : rizos) {
            g.fill(new Ellipse2D.Double(r[0] - r[2], r[1] - r[2], 2 * r[2], 2 * r[2]));
        }
        g.setColor(new Color(205, 200, 192));
        for (double[] r : rizos) {
            g.draw(new QuadCurve2D.Double(r[0] - r[2] * 0.5, r[1], r[0], r[1] - r[2] * 0.55, r[0] + r[2] * 0.5, r[1]));
        }
    }

    private static void dibujarRostro(Graphics2D g, Expresion expresion) {
        g.setColor(new Color(255, 120, 120, 70));
        g.fill(new Ellipse2D.Double(-0.62, 0.28, 0.26, 0.2));
        g.fill(new Ellipse2D.Double(0.36, 0.28, 0.26, 0.2));

        g.setColor(new Color(150, 145, 140));
        g.setStroke(new BasicStroke(0.05f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double alzada = expresion == Expresion.NORMAL ? 0 : -0.05;
        g.draw(new QuadCurve2D.Double(-0.5, -0.07 + alzada, -0.3, -0.18 + alzada, -0.1, -0.08 + alzada));
        g.draw(new QuadCurve2D.Double(0.1, -0.08 + alzada, 0.3, -0.18 + alzada, 0.5, -0.07 + alzada));

        g.setStroke(new BasicStroke(0.04f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int lado = -1; lado <= 1; lado += 2) {
            double ox = lado * 0.3;
            if (expresion == Expresion.GOLPE) {
                g.setColor(TRAZO);
                g.setStroke(new BasicStroke(0.06f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D ojo = new Path2D.Double();
                ojo.moveTo(ox - lado * 0.13, 0.03);
                ojo.lineTo(ox + lado * 0.1, 0.1);
                ojo.lineTo(ox - lado * 0.13, 0.17);
                g.draw(ojo);
            } else {
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(ox - 0.15, 0.0, 0.3, 0.2));
                g.setColor(TRAZO);
                g.draw(new Ellipse2D.Double(ox - 0.15, 0.0, 0.3, 0.2));
                double py = expresion == Expresion.MIRANDO_ARRIBA ? 0.03 : 0.07;
                g.setColor(new Color(40, 30, 30));
                g.fill(new Ellipse2D.Double(ox - 0.055, py, 0.11, 0.11));
            }
        }

        g.setColor(PIEL_SOMBRA);
        g.setStroke(new BasicStroke(0.045f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D nariz = new Path2D.Double();
        nariz.moveTo(0.03, 0.05);
        nariz.quadTo(0.14, 0.25, 0.13, 0.38);
        nariz.quadTo(0.04, 0.44, -0.08, 0.38);
        g.draw(nariz);

        g.setColor(TRAZO);
        g.setStroke(new BasicStroke(0.05f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (expresion == Expresion.GOLPE) {
            g.setColor(new Color(120, 30, 40));
            g.fill(new Ellipse2D.Double(-0.1, 0.54, 0.2, 0.2));
        } else if (expresion == Expresion.MIRANDO_ARRIBA) {
            g.draw(new Line2D.Double(-0.14, 0.62, 0.14, 0.62));
        } else {
            g.draw(new QuadCurve2D.Double(-0.22, 0.56, 0, 0.74, 0.22, 0.56));
        }
    }

    /** Dibuja una manzana de radio r con centro en (cx, cy). */
    public static void manzana(Graphics2D g0, double cx, double cy, double r) {
        Graphics2D g = (Graphics2D) g0.create();
        activarSuavizado(g);

        Area cuerpo = new Area(new Ellipse2D.Double(cx - r, cy - 0.85 * r, 1.15 * r, 1.75 * r));
        cuerpo.add(new Area(new Ellipse2D.Double(cx - 0.15 * r, cy - 0.85 * r, 1.15 * r, 1.75 * r)));
        g.setPaint(new RadialGradientPaint((float) (cx - 0.3 * r), (float) (cy - 0.35 * r), (float) (1.5 * r),
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(255, 110, 90), new Color(205, 30, 35), new Color(130, 12, 25)}));
        g.fill(cuerpo);
        g.setColor(new Color(100, 10, 20, 150));
        g.fill(new Ellipse2D.Double(cx - 0.28 * r, cy - 0.95 * r, 0.56 * r, 0.32 * r));

        g.setColor(new Color(255, 255, 255, 120));
        AffineTransform original = g.getTransform();
        g.rotate(-0.5, cx - 0.55 * r, cy - 0.35 * r);
        g.fill(new Ellipse2D.Double(cx - 0.7 * r, cy - 0.6 * r, 0.3 * r, 0.5 * r));
        g.setTransform(original);

        g.setColor(new Color(100, 65, 35));
        g.setStroke(new BasicStroke((float) Math.max(1, 0.12 * r), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(cx, cy - 0.7 * r, cx - 0.05 * r, cy - 1.1 * r, cx + 0.12 * r, cy - 1.4 * r));
        g.rotate(-0.45, cx + 0.45 * r, cy - 1.1 * r);
        g.setColor(new Color(70, 170, 70));
        g.fill(new Ellipse2D.Double(cx + 0.1 * r, cy - 1.26 * r, 0.75 * r, 0.32 * r));
        g.dispose();
    }

    /** Icono cuadrado con Newton mirando la manzana que está a punto de caer. */
    public static BufferedImage icono(int tamano) {
        BufferedImage imagen = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        activarSuavizado(g);
        RoundRectangle2D fondo = new RoundRectangle2D.Double(0, 0, tamano, tamano, tamano * 0.22, tamano * 0.22);
        g.setPaint(new GradientPaint(0, 0, new Color(18, 28, 80), 0, tamano, new Color(78, 62, 155)));
        g.fill(fondo);
        g.setClip(fondo);

        g.setColor(new Color(255, 255, 255, 190));
        double[][] estrellas = {{0.12, 0.14}, {0.3, 0.07}, {0.9, 0.5}, {0.08, 0.45}, {0.93, 0.8}};
        double punto = Math.max(1, tamano * 0.015);
        for (double[] e : estrellas) {
            g.fill(new Ellipse2D.Double(e[0] * tamano, e[1] * tamano, punto, punto));
        }
        cabeza(g, tamano * 0.5, tamano * 0.6, tamano * 0.3, Expresion.MIRANDO_ARRIBA);
        manzana(g, tamano * 0.76, tamano * 0.2, tamano * 0.1);
        g.dispose();
        return imagen;
    }

    public static List<Image> iconos() {
        List<Image> lista = new ArrayList<>();
        for (int tamano : TAMANOS_ICONO) {
            lista.add(icono(tamano));
        }
        return lista;
    }

    private static void activarSuavizado(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}
