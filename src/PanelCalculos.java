import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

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
    private final JTextField campoMasa1 = new JTextField("1e15");
    private final JTextField campoMasa2 = new JTextField("1000");
    private final JTextField campoDistancia = new JTextField("1000");

    private final JLabel resultado1 = new JLabel(" ");
    private final JLabel resultado2a = new JLabel(" ");
    private final JLabel resultado2v = new JLabel(" ");
    private final JLabel resultado2x = new JLabel(" ");
    private final JLabel resultado4f = new JLabel(" ");
    private final JLabel resultado4a = new JLabel(" ");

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
        add(crearSeccionEscena3());
        add(crearSeccion("Escena 4 – Gravedad: F = G · m1 · m2 / r²",
                new String[]{"Masa 1 (kg)", "Masa 2 (kg)", "Distancia r (m)"},
                new JTextField[]{campoMasa1, campoMasa2, campoDistancia},
                new JLabel[]{resultado4f, resultado4a}));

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

    private JPanel crearSeccionEscena3() {
        double vCohete = Escena.EMPUJE_3 * Escena.DURACION_EMPUJE_3 / Escena.MASA_COHETE_3;
        double vGas = -Escena.EMPUJE_3 * Escena.DURACION_EMPUJE_3 / Escena.MASA_GAS_3;
        double vRocas = Escena.MASA_ROCA_A * Escena.VELOCIDAD_ROCA_A / (Escena.MASA_ROCA_A + Escena.MASA_ROCA_B);
        double fuerzaChoque = Escena.MASA_ROCA_B * vRocas / Choque.DURACION;

        JPanel seccion = new JPanel(new GridLayout(0, 2, 10, 6));
        seccion.setBorder(BorderFactory.createTitledBorder("Escena 3 – Acción y reacción (valores fijos)"));
        seccion.add(new JLabel("Velocidad final del cohete"));
        seccion.add(new JLabel(String.format("%.2f m/s", vCohete)));
        seccion.add(new JLabel("Velocidad final del gas"));
        seccion.add(new JLabel(String.format("%.2f m/s", vGas)));
        seccion.add(new JLabel("Velocidad de las rocas tras el choque"));
        seccion.add(new JLabel(String.format("%.2f m/s", vRocas)));
        seccion.add(new JLabel("Fuerza del choque sobre cada roca"));
        seccion.add(new JLabel(String.format("%.2f N (iguales y opuestas)", fuerzaChoque)));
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

            double m1 = leer(campoMasa1, "masa 1");
            comprobarPositivo(m1, "La masa 1");
            double m2 = leer(campoMasa2, "masa 2");
            comprobarPositivo(m2, "La masa 2");
            double r = leer(campoDistancia, "distancia");
            comprobarPositivo(r, "La distancia");

            resultado1.setText(String.format("x = %.2f m", v * t1));

            double a = f / m;
            resultado2a.setText(String.format("a = F / m = %.2f m/s²", a));
            resultado2v.setText(String.format("v = v0 + a · t = %.2f m/s", v0 + a * t2));
            resultado2x.setText(String.format("x = v0 · t + ½ · a · t² = %.2f m", v0 * t2 + 0.5 * a * t2 * t2));

            double fg = Fisica.G * m1 * m2 / (r * r);
            resultado4f.setText(String.format("F = %.2f N", fg));
            resultado4a.setText(String.format("a (masa 2) = F / m2 = %.4f m/s²", fg / m2));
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
        panelSimulacion.recargar();
        pestanas.setSelectedIndex(0);
    }
}
