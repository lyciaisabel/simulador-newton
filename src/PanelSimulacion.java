import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PanelSimulacion extends JPanel {
    private static final Color COLOR_VELOCIDAD = new Color(175, 120, 255);
    private static final Color COLOR_GRAVEDAD = new Color(255, 160, 50);
    private static final Color COLOR_CHOQUE = new Color(240, 70, 70);
    private static final Color COLOR_EMPUJE = new Color(70, 210, 100);

    private final Configuracion configuracion;
    private final Lienzo lienzo = new Lienzo();
    private final JComboBox<String> selectorEscena = new JComboBox<>(Escena.NOMBRES);
    private final Timer temporizador;
    private Escena escena;
    private int numeroEscena = 1;

    public PanelSimulacion(Configuracion configuracion) {
        this.configuracion = configuracion;
        temporizador = new Timer(16, e -> actualizar());

        JButton botonIniciar = new JButton("Iniciar");
        JButton botonPausa = new JButton("Pausa");
        JButton botonReiniciar = new JButton("Reiniciar");

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.add(new JLabel("Escena:"));
        controles.add(selectorEscena);
        controles.add(botonIniciar);
        controles.add(botonPausa);
        controles.add(botonReiniciar);

        setLayout(new BorderLayout());
        add(controles, BorderLayout.NORTH);
        add(lienzo, BorderLayout.CENTER);

        botonIniciar.addActionListener(e -> {
            if (escena.terminada()) {
                recargar();
            }
            temporizador.start();
        });
        botonPausa.addActionListener(e -> temporizador.stop());
        botonReiniciar.addActionListener(e -> recargar());
        selectorEscena.addActionListener(e -> {
            numeroEscena = selectorEscena.getSelectedIndex() + 1;
            recargar();
        });

        recargar();
    }

    public void recargar() {
        temporizador.stop();
        escena = Escena.crear(numeroEscena, configuracion);
        lienzo.repaint();
    }

    private void actualizar() {
        escena.avanzar(1.0 / 60);
        if (escena.terminada()) {
            temporizador.stop();
        }
        lienzo.repaint();
    }

    private class Lienzo extends JPanel {

        Lienzo() {
            setBackground(Color.BLACK);
            setPreferredSize(new Dimension(1000, 600));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            dibujarEstrellas(g);
            dibujarRastros(g);
            dibujarCuerpos(g, true);
            dibujarCuerpos(g, false);
            for (CuerpoEspacial c : escena.getCuerpos()) {
                if (c.mostrarFlechas()) {
                    dibujarFlechas(g, c);
                }
            }
            dibujarDatos(g);
            dibujarLeyenda(g);
        }

        /** El gas se dibuja primero para que el cohete quede por encima de las partículas que salen de él. */
        private void dibujarCuerpos(Graphics2D g, boolean gas) {
            for (CuerpoEspacial c : escena.getCuerpos()) {
                if ((c instanceof Gas) == gas) {
                    c.dibujar(g, pantallaX(c.getPosicion().getX()), pantallaY(c.getPosicion().getY()), escena.getEscala());
                }
            }
        }

        private int pantallaX(double x) {
            return (int) Math.round(getWidth() / 2.0 + (x - escena.getCentroX()) * escena.getEscala());
        }

        private int pantallaY(double y) {
            return (int) Math.round(getHeight() / 2.0 - (y - escena.getCentroY()) * escena.getEscala());
        }

        private void dibujarEstrellas(Graphics2D g) {
            Random aleatorio = new Random(42);
            for (int i = 0; i < 160; i++) {
                int x = aleatorio.nextInt(Math.max(getWidth(), 1));
                int y = aleatorio.nextInt(Math.max(getHeight(), 1));
                int tamano = aleatorio.nextInt(3) == 0 ? 2 : 1;
                int brillo = 150 + aleatorio.nextInt(106);
                g.setColor(new Color(brillo, brillo, brillo));
                g.fillOval(x, y, tamano, tamano);
            }
        }

        private void dibujarRastros(Graphics2D g) {
            g.setColor(new Color(255, 255, 255, 50));
            for (CuerpoEspacial c : escena.getCuerpos()) {
                List<Vector2D> rastro = c.getRastro();
                for (int i = 1; i < rastro.size(); i++) {
                    Vector2D a = rastro.get(i - 1);
                    Vector2D b = rastro.get(i);
                    g.drawLine(pantallaX(a.getX()), pantallaY(a.getY()), pantallaX(b.getX()), pantallaY(b.getY()));
                }
            }
        }

        private void dibujarFlechas(Graphics2D g, CuerpoEspacial c) {
            int x = pantallaX(c.getPosicion().getX());
            int y = pantallaY(c.getPosicion().getY());
            dibujarFlecha(g, x, y + 14, c.getVelocidad(), escena.getEscalaVelocidad(), COLOR_VELOCIDAD, "v");
            dibujarFlecha(g, x, y, c.getFuerzaEmpuje(), escena.getEscalaFuerza(), c.getColorEmpuje(), c.getEtiquetaEmpuje());
            dibujarFlecha(g, x, y, c.getFuerzaGravedad(), escena.getEscalaFuerza(), COLOR_GRAVEDAD, "gravedad");
            dibujarFlecha(g, x, y, c.getFuerzaChoque(), escena.getEscalaFuerza(), COLOR_CHOQUE, "choque");
        }

        private void dibujarFlecha(Graphics2D g, int x, int y, Vector2D vector, double escala,
                                   Color color, String etiqueta) {
            double m = vector.magnitud();
            if (m < 1e-9) {
                return;
            }
            double largo = Math.max(25, Math.min(150, m * escala));
            double dx = vector.getX() / m;
            double dy = -vector.getY() / m;
            int x2 = (int) Math.round(x + dx * largo);
            int y2 = (int) Math.round(y + dy * largo);
            g.setColor(color);
            g.setStroke(new BasicStroke(3));
            g.drawLine(x, y, x2, y2);
            g.setStroke(new BasicStroke(1));
            double px = -dy;
            double py = dx;
            int[] xs = {
                    x2 + (int) Math.round(dx * 10),
                    x2 + (int) Math.round(px * 6),
                    x2 - (int) Math.round(px * 6)
            };
            int[] ys = {
                    y2 + (int) Math.round(dy * 10),
                    y2 + (int) Math.round(py * 6),
                    y2 - (int) Math.round(py * 6)
            };
            g.fillPolygon(xs, ys, 3);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.drawString(etiqueta, x2 + (int) Math.round(dx * 14) + 4, y2 + (int) Math.round(dy * 14) - 4);
        }

        private void dibujarDatos(Graphics2D g) {
            List<String> lineas = new ArrayList<>();
            lineas.add(String.format("t = %.2f s%s", escena.getTiempo(), escena.terminada() ? "   (fin)" : ""));
            for (CuerpoEspacial c : escena.getCuerpos()) {
                if (c.mostrarEnDatos()) {
                    lineas.add(String.format("%s:  m = %.4g kg   x = %.2f m   v = %.2f m/s   a = %.3f m/s²   F = %.2f N",
                            c.getNombre(),
                            c.getMasa(),
                            c.getPosicion().getX(),
                            c.getVelocidad().magnitud(),
                            c.getAceleracion().magnitud(),
                            c.getFuerzaTotal().magnitud()));
                }
            }
            for (CuerpoEspacial c : escena.getCuerpos()) {
                if (c instanceof Cohete && ((Cohete) c).getPaquetes() > 0) {
                    Cohete cohete = (Cohete) c;
                    lineas.add(String.format("Gas expulsado:  m = %.1f kg   (%d paquetes)",
                            cohete.getMasaExpulsada(), cohete.getPaquetes()));
                }
            }
            if (escena.isGravedadActiva() && escena.getCuerpos().size() >= 2) {
                Vector2D r = escena.getCuerpos().get(1).getPosicion().restar(escena.getCuerpos().get(0).getPosicion());
                lineas.add(String.format("r = %.1f m", r.magnitud()));
            }

            int alto = 56 + lineas.size() * 18;
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRoundRect(8, 8, 800, alto, 12, 12);

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.drawString(escena.getTitulo(), 18, 30);
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g.setColor(new Color(200, 200, 210));
            g.drawString(escena.getDescripcion(), 18, 50);
            g.setColor(Color.WHITE);
            int y = 74;
            for (String linea : lineas) {
                g.drawString(linea, 18, y);
                y += 18;
            }
        }

        private void dibujarLeyenda(Graphics2D g) {
            String[] textos = {"empuje", "gravedad", "velocidad", "choque / acción y reacción (gas, rocas)"};
            Color[] colores = {COLOR_EMPUJE, COLOR_GRAVEDAD, COLOR_VELOCIDAD, COLOR_CHOQUE};
            int x = 16;
            int y = getHeight() - 18;
            g.setFont(new Font("SansSerif", Font.PLAIN, 13));
            for (int i = 0; i < textos.length; i++) {
                g.setColor(colores[i]);
                g.setStroke(new BasicStroke(3));
                g.drawLine(x, y - 5, x + 22, y - 5);
                g.setStroke(new BasicStroke(1));
                g.setColor(Color.WHITE);
                g.drawString(textos[i], x + 28, y);
                x += 40 + g.getFontMetrics().stringWidth(textos[i]);
            }
        }
    }
}
