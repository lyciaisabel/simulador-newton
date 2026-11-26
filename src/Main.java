import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Configuracion configuracion = new Configuracion();
            JTabbedPane pestanas = new JTabbedPane();
            PanelSimulacion simulacion = new PanelSimulacion(configuracion);
            PanelCalculos calculos = new PanelCalculos(configuracion, simulacion, pestanas);
            pestanas.addTab("Simulación", simulacion);
            pestanas.addTab("Cálculos", new JScrollPane(calculos));

            JFrame ventana = new JFrame("Simulador de Newton en el espacio");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.add(pestanas);
            ventana.setSize(1100, 750);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
