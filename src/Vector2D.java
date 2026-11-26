public class Vector2D {
    public static final Vector2D CERO = new Vector2D(0, 0);

    private final double x;
    private final double y;

    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Vector2D sumar(Vector2D otro) {
        return new Vector2D(x + otro.x, y + otro.y);
    }

    public Vector2D restar(Vector2D otro) {
        return new Vector2D(x - otro.x, y - otro.y);
    }

    public Vector2D multiplicar(double k) {
        return new Vector2D(x * k, y * k);
    }

    public double productoEscalar(Vector2D otro) {
        return x * otro.x + y * otro.y;
    }

    public double magnitud() {
        return Math.hypot(x, y);
    }

    public Vector2D normalizado() {
        double m = magnitud();
        if (m == 0) {
            return CERO;
        }
        return multiplicar(1 / m);
    }
}
