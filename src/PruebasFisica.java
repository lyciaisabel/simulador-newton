public class PruebasFisica {

    public static void main(String[] args) {
        Configuracion c = new Configuracion();

        Escena e1 = Escena.crear(1, c);
        ejecutar(e1);
        comparar("Escena 1: posición del cometa a los 10 s (m)", 30,
                e1.buscar("Cometa").getPosicion().getX());

        Escena e2 = Escena.crear(2, c);
        ejecutar(e2);
        CuerpoEspacial cohete2 = e2.buscar("Cohete");
        comparar("Escena 2: aceleración del cohete (m/s²)", 5, cohete2.getAceleracion().getX());
        comparar("Escena 2: velocidad a los 4 s (m/s)", 20, cohete2.getVelocidad().getX());
        comparar("Escena 2: posición a los 4 s (m)", 40, cohete2.getPosicion().getX());

        Escena e3 = Escena.crear(3, c);
        ejecutar(e3);
        comparar("Escena 3: velocidad del cohete tras expulsar gas (m/s)", 10,
                e3.buscar("Cohete").getVelocidad().getX());
        comparar("Escena 3: velocidad del gas (m/s)", -200,
                e3.buscar("Gas").getVelocidad().getX());
        comparar("Escena 3: velocidad de la roca A tras el choque (m/s)", 1.6,
                e3.buscar("Roca A").getVelocidad().getX());
        comparar("Escena 3: velocidad de la roca B tras el choque (m/s)", 1.6,
                e3.buscar("Roca B").getVelocidad().getX());

        Escena e4 = Escena.crear(4, c);
        comparar("Escena 4: fuerza de gravedad a r = 1000 m (N)", 66.74,
                e4.buscar("Cohete").getFuerzaTotal().magnitud());
    }

    private static void ejecutar(Escena escena) {
        while (!escena.terminada()) {
            Fisica.paso(escena);
        }
        Fisica.calcularFuerzas(escena);
    }

    private static void comparar(String prueba, double esperado, double obtenido) {
        double error = Math.abs(obtenido - esperado) / Math.abs(esperado) * 100;
        System.out.printf("%-58s esperado %9.3f   simulador %9.3f   error %.3f %%%n",
                prueba, esperado, obtenido, error);
    }
}
