import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public abstract class CuerpoEspacial {
    private static final int MAX_RASTRO = 800;

    private final String nombre;
    private double masa;
    private final double radio;
    private final boolean colisiona;
    private Vector2D posicion;
    private Vector2D velocidad;
    private Vector2D aceleracion = Vector2D.CERO;
    private Vector2D fuerzaEmpuje = Vector2D.CERO;
    private Vector2D fuerzaGravedad = Vector2D.CERO;
    private Vector2D fuerzaChoque = Vector2D.CERO;
    private final List<Vector2D> rastro = new ArrayList<>();

    protected CuerpoEspacial(String nombre, double masa, double radio,
                             Vector2D posicion, Vector2D velocidad, boolean colisiona) {
        this.nombre = nombre;
        this.masa = masa;
        this.radio = radio;
        this.posicion = posicion;
        this.velocidad = velocidad;
        this.colisiona = colisiona;
    }

    public void reiniciarFuerzas() {
        fuerzaEmpuje = Vector2D.CERO;
        fuerzaGravedad = Vector2D.CERO;
        fuerzaChoque = Vector2D.CERO;
    }

    public void setFuerzaEmpuje(Vector2D fuerza) {
        fuerzaEmpuje = fuerza;
    }

    public void sumarGravedad(Vector2D fuerza) {
        fuerzaGravedad = fuerzaGravedad.sumar(fuerza);
    }

    public void sumarChoque(Vector2D fuerza) {
        fuerzaChoque = fuerzaChoque.sumar(fuerza);
    }

    public Vector2D getFuerzaTotal() {
        return fuerzaEmpuje.sumar(fuerzaGravedad).sumar(fuerzaChoque);
    }

    public void perderMasa(double masaPerdida) {
        masa -= masaPerdida;
    }

    public void actualizarAceleracion() {
        aceleracion = getFuerzaTotal().multiplicar(1 / masa);
    }

    public void mover(double dt) {
        velocidad = velocidad.sumar(aceleracion.multiplicar(dt));
        posicion = posicion.sumar(velocidad.multiplicar(dt));
    }

    public void guardarRastro() {
        rastro.add(posicion);
        if (rastro.size() > MAX_RASTRO) {
            rastro.remove(0);
        }
    }

    public String getNombre() {
        return nombre;
    }

    public double getMasa() {
        return masa;
    }

    public double getRadio() {
        return radio;
    }

    public boolean isColisiona() {
        return colisiona;
    }

    public Vector2D getPosicion() {
        return posicion;
    }

    public Vector2D getVelocidad() {
        return velocidad;
    }

    public Vector2D getAceleracion() {
        return aceleracion;
    }

    public Vector2D getFuerzaEmpuje() {
        return fuerzaEmpuje;
    }

    public Vector2D getFuerzaGravedad() {
        return fuerzaGravedad;
    }

    public Vector2D getFuerzaChoque() {
        return fuerzaChoque;
    }

    public List<Vector2D> getRastro() {
        return rastro;
    }

    public Color getColorEmpuje() {
        return new Color(70, 210, 100);
    }

    public String getEtiquetaEmpuje() {
        return "empuje";
    }

    public boolean mostrarFlechas() {
        return true;
    }

    public boolean mostrarEnDatos() {
        return true;
    }

    public abstract void dibujar(Graphics2D g, int x, int y, double escala);
}
