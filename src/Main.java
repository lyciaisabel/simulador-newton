import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.Taskbar;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = crearVentana();
            PantallaCarga.mostrar(() -> ventana.setVisible(true));
        });
    }

    private static JFrame crearVentana() {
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
        ponerIcono(ventana);
        return ventana;
    }

    private static void ponerIcono(JFrame ventana) {
        List<java.awt.Image> iconos = DibujoNewton.iconos();
        ventana.setIconImages(iconos);
        try {
            if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().setIconImage(iconos.get(iconos.size() - 1));
            }
        } catch (UnsupportedOperationException | SecurityException e) {
            // Sin icono propio en la barra de tareas de este sistema: se queda el de la ventana.
        }
    }
}
