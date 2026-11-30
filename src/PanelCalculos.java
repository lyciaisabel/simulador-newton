import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class PanelCalculos extends JPanel {
    private final Configuracion configuracion;
    private final PanelSimulacion panelSimulacion;
    private final JTabbedPane pestanas;

    private final JTextField campoVelocidadCometa = new JTextField("3");
    private final JTextField campoTiempo1 = new JTextField("10");
    private final JTextField campoMasa = new JTextField("1000");
    private final JTextField campoEmpuje = new JTextField("5000");
    private final JTextField campoVelocidadInicial = new JTextField("0");
    private final JTextField campoTiempo2 = new JTextField("4");
    private final JTextField campoMasaCohete3 = new JTextField("1000");
    private final JTextField campoMasaGas = new JTextField("200");
    private final JTextField campoVelocidadGas = new JTextField("50");
    private final JTextField campoVelocidadRoca = new JTextField("10");
    private final JTextField campoTiempo3 = new JTextField("10");
    private final JTextField campoMasa1 = new JTextField("1e15");
    private final JTextField campoMasa2 = new JTextField("1000");
    private final JTextField campoDistancia = new JTextField("1000");
    private final JTextField campoVelocidadOrbital = new JTextField("9");

    private final JLabel resultado1 = new JLabel(" ");
    private final JLabel resultado2a = new JLabel(" ");
    private final JLabel resultado2v = new JLabel(" ");
    private final JLabel resultado2x = new JLabel(" ");
    private final JLabel resultado3f = new JLabel(" ");
    private final JLabel resultado3a = new JLabel(" ");
    private final JLabel resultado3v = new JLabel(" ");
    private final JLabel resultado3x = new JLabel(" ");
    private final JLabel resultado3t = new JLabel(" ");
    private final JLabel resultado3r = new JLabel(" ");
    private final JLabel resultado3c = new JLabel(" ");
    private final JLabel resultado4f = new JLabel(" ");
    private final JLabel resultado4a = new JLabel(" ");
    private final JLabel resultado4c = new JLabel(" ");
    private final JLabel resultado4e = new JLabel(" ");
    private final JLabel resultado4o = new JLabel(" ");

    public PanelCalculos(Configuracion configuracion, PanelSimulacion panelSimulacion, JTabbedPane pestanas) {
        this.configuracion = configuracion;
        this.panelSimulacion = panelSimulacion;
        this.pestanas = pestanas;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(crearSeccion("Escena 1 – Inercia: x = v · t",
                new String[]{"Velocidad del cometa (m/s)", "Tiempo (s)"},
                new JTextField[]{campoVelocidadCometa, campoTiempo1},
                new JLabel[]{resultado1}));
        add(crearSeccion("Escena 2 – Segunda ley: F = m · a",
                new String[]{"Masa del cohete (kg)", "Empuje (N)", "Velocidad inicial (m/s)", "Tiempo (s)"},
                new JTextField[]{campoMasa, campoEmpuje, campoVelocidadInicial, campoTiempo2},
                new JLabel[]{resultado2a, resultado2v, resultado2x}));
        add(crearSeccion("Escena 3 – Acción y reacción: F = (dm/dt) · v_gas",
                new String[]{"Masa del cohete (kg)", "Masa del gas expulsado (kg)", "Velocidad de salida del gas (m/s)",
                        "Velocidad inicial de la roca A (m/s)", "Tiempo de la simulación (s)"},
                new JTextField[]{campoMasaCohete3, campoMasaGas, campoVelocidadGas, campoVelocidadRoca, campoTiempo3},
                new JLabel[]{resultado3f, resultado3a, resultado3v, resultado3x, resultado3t, resultado3r, resultado3c}));
        add(crearSeccion("Escena 4 – Gravedad: F = G · m1 · m2 / r²",
                new String[]{"Masa del asteroide, m1 (kg)", "Masa del cohete, m2 (kg)", "Distancia r (m)",
                        "Velocidad inicial, perpendicular a r (m/s)"},
                new JTextField[]{campoMasa1, campoMasa2, campoDistancia, campoVelocidadOrbital},
                new JLabel[]{resultado4f, resultado4a, resultado4c, resultado4e, resultado4o}));

        JButton botonCalcular = new JButton("Calcular");
        JButton botonAplicar = new JButton("Aplicar a la simulación");
        botonCalcular.addActionListener(e -> calcular());
        botonAplicar.addActionListener(e -> aplicar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(botonCalcular);
        botones.add(botonAplicar);
        add(botones);

        calcular();
    }

    private JPanel crearSeccion(String titulo, String[] etiquetas, JTextField[] campos, JLabel[] resultados) {
        JPanel seccion = new JPanel(new GridLayout(0, 2, 10, 6));
        seccion.setBorder(BorderFactory.createTitledBorder(titulo));
        for (int i = 0; i < etiquetas.length; i++) {
            seccion.add(new JLabel(etiquetas[i]));
            seccion.add(campos[i]);
        }
        for (JLabel resultado : resultados) {
            seccion.add(new JLabel("Resultado:"));
            seccion.add(resultado);
        }
        seccion.setMaximumSize(new Dimension(Integer.MAX_VALUE, seccion.getPreferredSize().height));
        return seccion;
    }

    private double leer(JTextField campo, String nombre) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valor no válido en: " + nombre);
        }
    }

    private void comprobarPositivo(double valor, String nombre) {
        if (valor <= 0) {
            throw new IllegalArgumentException(nombre + " debe ser mayor que 0.");
        }
    }

    private boolean calcular() {
        try {
            double v = leer(campoVelocidadCometa, "velocidad del cometa");
            double t1 = leer(campoTiempo1, "tiempo de la escena 1");
            comprobarPositivo(t1, "El tiempo de la escena 1");

            double m = leer(campoMasa, "masa del cohete");
            comprobarPositivo(m, "La masa del cohete");
            double f = leer(campoEmpuje, "empuje");
            double v0 = leer(campoVelocidadInicial, "velocidad inicial");
            double t2 = leer(campoTiempo2, "tiempo de la escena 2");
            comprobarPositivo(t2, "El tiempo de la escena 2");

            double m03 = leer(campoMasaCohete3, "masa del cohete de la escena 3");
            comprobarPositivo(m03, "La masa del cohete de la escena 3");
            double mGas = leer(campoMasaGas, "masa del gas");
            comprobarPositivo(mGas, "La masa del gas");
            if (mGas >= m03) {
                throw new IllegalArgumentException("La masa del gas debe ser menor que la del cohete: "
                        + "el gas sale del propio cohete y no puede gastarlo entero.");
            }
            double t3 = leer(campoTiempo3, "tiempo de la escena 3");
            comprobarPositivo(t3, "El tiempo de la escena 3");
            double vGas = leer(campoVelocidadGas, "velocidad del gas");
            comprobarPositivo(vGas, "La velocidad del gas");
            double vRoca = leer(campoVelocidadRoca, "velocidad de la roca A");
            comprobarPositivo(vRoca, "La velocidad de la roca A");
            if (vRoca > 10000) {
                throw new IllegalArgumentException("La velocidad de la roca A no puede pasar de 10000 m/s: "
                        + "con un paso de 1 ms el simulador dejaría de detectar el choque.");
            }

            double tiempoMinimo3 = Escena.tiempoChoqueRocas(vRoca) + Choque.duracion(vRoca);
            if (t3 <= tiempoMinimo3) {
                throw new IllegalArgumentException(String.format("Con esa velocidad de la roca A, el tiempo de la escena 3 "
                        + "debe ser mayor que %.2f s para que las rocas lleguen a chocar y terminen el choque.", tiempoMinimo3));
            }

            double m1 = leer(campoMasa1, "masa del asteroide");
            comprobarPositivo(m1, "La masa del asteroide");
            double m2 = leer(campoMasa2, "masa del cohete");
            comprobarPositivo(m2, "La masa del cohete");
            double r = leer(campoDistancia, "distancia");
            comprobarPositivo(r, "La distancia");
            if (r <= Escena.RADIO_ASTEROIDE_4) {
                throw new IllegalArgumentException("La distancia debe ser mayor que el radio del asteroide ("
                        + (int) Escena.RADIO_ASTEROIDE_4 + " m).");
            }
            double v4 = leer(campoVelocidadOrbital, "velocidad inicial de la escena 4");
            comprobarPositivo(v4, "La velocidad inicial de la escena 4");
            if (Fisica.periapsis(m1, r, v4) <= Escena.RADIO_ASTEROIDE_4) {
                throw new IllegalArgumentException(String.format(
                        "Con esa velocidad el cohete choca con el asteroide.%nAumenta la velocidad (órbita circular: %.2f m/s).",
                        Fisica.velocidadCircular(m1, r)));
            }

            resultado1.setText(String.format("x = %.2f m", v * t1));

            double a = f / m;
            resultado2a.setText(String.format("a = F / m = %.2f m/s²", a));
            resultado2v.setText(String.format("v = v0 + a · t = %.2f m/s", v0 + a * t2));
            resultado2x.setText(String.format("x = v0 · t + ½ · a · t² = %.2f m", v0 * t2 + 0.5 * a * t2 * t2));

            double gasto = mGas / t3;
            double empuje3 = gasto * vGas;
            double vRocas = Escena.velocidadRocasTrasChoque(vRoca);
            double duracionChoque = Choque.duracion(vRoca);
            resultado3f.setText(String.format("F = (dm/dt) · v_gas = %.2f · %.2f = %.2f N", gasto, vGas, empuje3));
            resultado3a.setText(String.format("a inicial = F / m = %.3f m/s²", empuje3 / m03));
            resultado3v.setText(String.format("v = v_gas · ln(m0 / m) = %.2f m/s  (tras %.1f s, gastando %.0f kg)",
                    Fisica.velocidadCohete(m03, gasto, vGas, t3), t3, mGas));
            resultado3x.setText(String.format("Recorrido del cohete = %.2f m",
                    Fisica.recorridoCohete(m03, gasto, vGas, t3)));
            resultado3t.setText(String.format("Las rocas chocan a los %.2f s", Escena.tiempoChoqueRocas(vRoca)));
            resultado3r.setText(String.format("Velocidad de las rocas tras el choque = %.2f m/s", vRocas));
            resultado3c.setText(String.format("Fuerza del choque en cada roca = %.2f N (durante %.3f s)",
                    Escena.MASA_ROCA_B * vRocas / duracionChoque, duracionChoque));

            double fg = Fisica.G * m1 * m2 / (r * r);
            double vCircular = Fisica.velocidadCircular(m1, r);
            double vEscape = Fisica.velocidadEscape(m1, r);
            resultado4f.setText(String.format("F = %.4g N", fg));
            resultado4a.setText(String.format("a (cohete) = F / m2 = %.4g m/s²", fg / m2));
            resultado4c.setText(String.format("Velocidad circular = √(G · m1 / r) = %.2f m/s", vCircular));
            resultado4e.setText(String.format("Velocidad de escape = √(2 · G · m1 / r) = %.2f m/s", vEscape));
            resultado4o.setText("Órbita: " + (v4 < vCircular * (1 - 1e-6) ? "elíptica (lanzado más lento que la circular)"
                    : v4 <= vCircular * (1 + 1e-6) ? "circular"
                    : v4 < vEscape ? "elíptica" : "abierta: el cohete escapa"));
            return true;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dato incorrecto", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void aplicar() {
        if (!calcular()) {
            return;
        }
        configuracion.setVelocidadCometa(leer(campoVelocidadCometa, "velocidad del cometa"));
        configuracion.setTiempoEscena1(leer(campoTiempo1, "tiempo de la escena 1"));
        configuracion.setMasaCohete(leer(campoMasa, "masa del cohete"));
        configuracion.setEmpuje(leer(campoEmpuje, "empuje"));
        configuracion.setVelocidadInicial(leer(campoVelocidadInicial, "velocidad inicial"));
        configuracion.setTiempoEscena2(leer(campoTiempo2, "tiempo de la escena 2"));
        configuracion.setMasaCohete3(leer(campoMasaCohete3, "masa del cohete de la escena 3"));
        configuracion.setMasaGas3(leer(campoMasaGas, "masa del gas"));
        configuracion.setTiempoEscena3(leer(campoTiempo3, "tiempo de la escena 3"));
        configuracion.setVelocidadGas(leer(campoVelocidadGas, "velocidad del gas"));
        configuracion.setVelocidadRocaA(leer(campoVelocidadRoca, "velocidad de la roca A"));
        configuracion.setMasaAsteroide(leer(campoMasa1, "masa del asteroide"));
        configuracion.setMasaCohete4(leer(campoMasa2, "masa del cohete"));
        configuracion.setDistancia(leer(campoDistancia, "distancia"));
        configuracion.setVelocidadOrbital(leer(campoVelocidadOrbital, "velocidad inicial de la escena 4"));
        panelSimulacion.recargar();
        pestanas.setSelectedIndex(0);
    }
}
