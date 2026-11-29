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

        pruebasEscena3(c);
        pruebasEscena4(c);
    }

    private static void pruebasEscena3(Configuracion c) {
        double masaInicial = Escena.MASA_COHETE_3;
        double gasto = Escena.GASTO_GAS_3;
        double ve = c.getVelocidadGas();
        double masaFinal = masaInicial - gasto * Escena.DURACION_GAS_3;

        Escena e = Escena.crear(3, c);
        CuerpoEspacial cohete = e.buscar("Cohete");
        avanzarHasta(e, 2);
        Fisica.calcularFuerzas(e);
        CuerpoEspacial paquete = ultimoGasConFuerza(e);
        comparar("Escena 3: empuje del gas sobre el cohete (N)", gasto * ve,
                cohete.getFuerzaChoque().getX());
        comparar("Escena 3: fuerza del cohete sobre el gas / empuje (acción = reacción)", 1,
                -paquete.getFuerzaChoque().getX() / cohete.getFuerzaChoque().getX());

        ejecutar(e);
        comparar("Escena 3: masa del cohete tras expulsar gas (kg)", masaFinal, cohete.getMasa());
        comparar("Escena 3: velocidad del cohete, v = v_gas · ln(m0/m) (m/s)",
                ve * Math.log(masaInicial / masaFinal), cohete.getVelocidad().getX());
        comparar("Escena 3: velocidad del primer paquete de gas (m/s)", -ve,
                e.buscar("Gas 1").getVelocidad().getX());

        double momentoGas = 0;
        int paquetes = 0;
        for (CuerpoEspacial cuerpo : e.getCuerpos()) {
            if (cuerpo instanceof Gas) {
                momentoGas += cuerpo.getMasa() * cuerpo.getVelocidad().getX();
                paquetes++;
            }
        }
        comparar("Escena 3: paquetes de gas expulsados", Escena.DURACION_GAS_3 / Cohete.PERIODO_GAS, paquetes);
        comparar("Escena 3: momento del cohete / momento del gas (se conserva)", 1,
                -cohete.getMasa() * cohete.getVelocidad().getX() / momentoGas);

        double va = c.getVelocidadRocaA();
        double vf = Escena.MASA_ROCA_A * va / (Escena.MASA_ROCA_A + Escena.MASA_ROCA_B);
        comparar("Escena 3: velocidad de la roca A tras el choque (m/s)", vf,
                e.buscar("Roca A").getVelocidad().getX());
        comparar("Escena 3: velocidad de la roca B tras el choque (m/s)", vf,
                e.buscar("Roca B").getVelocidad().getX());
    }

    private static void pruebasEscena4(Configuracion c) {
        Escena e4 = Escena.crear(4, c);
        comparar("Escena 4: fuerza de gravedad a r = 1000 m (N)", 66.74,
                e4.buscar("Cohete").getFuerzaTotal().magnitud());

        orbita("v = 9 m/s", 9);
        orbita("v = 5 m/s", 5);

        Configuracion otra = new Configuracion();
        otra.setMasaAsteroide(4e15);
        otra.setDistancia(2000);
        otra.setMasaCohete4(500);
        otra.setVelocidadOrbital(Fisica.velocidadCircular(4e15, 2000));
        Escena e = Escena.crear(4, otra);
        comparar("Escena 4 (valores editados): fuerza a r = 2000 m (N)",
                Fisica.G * 4e15 * 500 / (2000.0 * 2000.0), e.buscar("Cohete").getFuerzaTotal().magnitud());
        CuerpoEspacial cohete = e.buscar("Cohete");
        avanzarHasta(e, 100);
        comparar("Escena 4 (órbita circular): distancia tras 100 s (m)", 2000,
                cohete.getPosicion().magnitud());
    }

    /** Compara una órbita simulada con la teoría de Kepler y con la conservación de la energía. */
    private static void orbita(String nombre, double v0) {
        Configuracion c = new Configuracion();
        c.setVelocidadOrbital(v0);
        Escena e = Escena.crear(4, c);
        CuerpoEspacial cohete = e.buscar("Cohete");
        double mu = Fisica.G * c.getMasaAsteroide();
        double r0 = c.getDistancia();
        double energia0 = v0 * v0 / 2 - mu / r0;
        double a = -mu / (2 * energia0);
        double periodoTeorico = 2 * Math.PI * Math.sqrt(a * a * a / mu);
        double rMin = r0;
        double rMax = r0;
        boolean porLaIzquierda = false;
        while (!(porLaIzquierda && cohete.getPosicion().getX() >= 0)) {
            Fisica.paso(e);
            porLaIzquierda = porLaIzquierda || cohete.getPosicion().getX() < 0;
            double r = cohete.getPosicion().magnitud();
            rMin = Math.min(rMin, r);
            rMax = Math.max(rMax, r);
        }
        double energia = cohete.getVelocidad().magnitud() * cohete.getVelocidad().magnitud() / 2
                - mu / cohete.getPosicion().magnitud();
        comparar("Escena 4 (" + nombre + "): periodo orbital, 2π√(a³/μ) (s)", periodoTeorico, e.getTiempo());
        comparar("Escena 4 (" + nombre + "): distancia mínima, periapsis (m)",
                Fisica.periapsis(c.getMasaAsteroide(), r0, v0), rMin);
        comparar("Escena 4 (" + nombre + "): distancia máxima, 2a - rmin (m)", 2 * a - rMin, rMax);
        comparar("Escena 4 (" + nombre + "): energía por kg tras una vuelta (J/kg)", energia0, energia);
        comparar("Escena 4 (" + nombre + "): vuelve al punto de partida (y, m)", r0,
                cohete.getPosicion().getY());
    }

    private static CuerpoEspacial ultimoGasConFuerza(Escena escena) {
        CuerpoEspacial resultado = null;
        for (CuerpoEspacial cuerpo : escena.getCuerpos()) {
            if (cuerpo instanceof Gas && cuerpo.getFuerzaChoque().magnitud() > 0) {
                resultado = cuerpo;
            }
        }
        return resultado;
    }

    private static void avanzarHasta(Escena escena, double segundos) {
        while (escena.getTiempo() < segundos - 1e-9) {
            Fisica.paso(escena);
        }
    }

    private static void ejecutar(Escena escena) {
        while (!escena.terminada()) {
            Fisica.paso(escena);
        }
        Fisica.calcularFuerzas(escena);
    }

    private static void comparar(String prueba, double esperado, double obtenido) {
        double error = Math.abs(obtenido - esperado) / Math.abs(esperado) * 100;
        System.out.printf("%-72s esperado %10.3f   simulador %10.3f   error %.3f %%%n",
                prueba, esperado, obtenido, error);
    }
}
