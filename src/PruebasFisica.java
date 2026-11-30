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
        pruebasEncuadreEscena3();
        pruebasEscena4(c);
    }

    private static void pruebasEscena3(Configuracion c) {
        double masaInicial = c.getMasaCohete3();
        double masaGas = c.getMasaGas3();
        double gasto = masaGas / c.getTiempoEscena3();
        double ve = c.getVelocidadGas();

        Escena e = Escena.crear(3, c);
        Cohete cohete = (Cohete) e.buscar("Cohete");
        avanzarHasta(e, 0.1);
        comparar("Escena 3: velocidad del primer paquete de gas (m/s)", -ve,
                e.buscar("Gas 1").getVelocidad().getX());

        avanzarHasta(e, 1);
        Fisica.calcularFuerzas(e);
        CuerpoEspacial paquete = ultimoGasConFuerza(e);
        comparar("Escena 3: empuje del gas sobre el cohete (N)", gasto * ve, cohete.getFuerzaChoque().getX());
        comparar("Escena 3: fuerza del cohete sobre el gas / empuje (acción = reacción)", 1,
                -paquete.getFuerzaChoque().getX() / cohete.getFuerzaChoque().getX());
        double momentoGas = 0;
        for (CuerpoEspacial cuerpo : e.getCuerpos()) {
            if (cuerpo instanceof Gas) {
                momentoGas += cuerpo.getMasa() * cuerpo.getVelocidad().getX();
            }
        }
        comparar("Escena 3: momento del cohete / momento del gas a 1 s (se conserva)", 1,
                -cohete.getMasa() * cohete.getVelocidad().getX() / momentoGas);

        ejecutar(e);
        comparar("Escena 3: masa del cohete tras expulsar el gas (kg)", masaInicial - masaGas, cohete.getMasa());
        comparar("Escena 3: velocidad del cohete, v = v_gas · ln(m0/m) (m/s)",
                Fisica.velocidadCohete(masaInicial, gasto, ve, c.getTiempoEscena3()), cohete.getVelocidad().getX());
        comparar("Escena 3: posición final del cohete, integral de v (m)",
                Fisica.recorridoCohete(masaInicial, gasto, ve, c.getTiempoEscena3()), cohete.getPosicion().getX());
        comparar("Escena 3: paquetes de gas expulsados", c.getTiempoEscena3() / Cohete.PERIODO_GAS, cohete.getPaquetes());
        comparar("Escena 3: masa de gas expulsada (kg)", masaGas, cohete.getMasaExpulsada());

        int visibles = 0;
        for (CuerpoEspacial cuerpo : e.getCuerpos()) {
            if (cuerpo instanceof Gas) {
                visibles++;
            }
        }
        comprobar("Escena 3: el gas lejano desaparece (" + visibles + " de " + cohete.getPaquetes() + " paquetes siguen)",
                visibles < cohete.getPaquetes() / 4);
        Gas prueba = new Gas("prueba", 1, Vector2D.CERO, new Vector2D(Gas.DISTANCIA_DESVANECE / 2, 0), 0);
        prueba.actualizarAceleracion();
        prueba.mover(1);
        comparar("Gas: opacidad tras recorrer la mitad de la distancia de desvanecimiento", 0.5, prueba.getOpacidad());

        double va = c.getVelocidadRocaA();
        double vf = Escena.velocidadRocasTrasChoque(va);
        comparar("Escena 3: velocidad de la roca A tras el choque (m/s)", vf,
                e.buscar("Roca A").getVelocidad().getX());
        comparar("Escena 3: velocidad de la roca B tras el choque (m/s)", vf,
                e.buscar("Roca B").getVelocidad().getX());
    }

    /** Con cualquier valor editable, el cohete y las rocas deben quedar dentro de los 1000 px de la vista. */
    private static void pruebasEncuadreEscena3() {
        // velocidad del gas, velocidad de la roca A, tiempo, masa del cohete, masa del gas
        double[][] casos = {{50, 10, 10, 1000, 200}, {500, 10, 10, 1000, 200}, {3000, 10, 10, 1000, 200},
                {50, 300, 10, 1000, 200}, {800, 2000, 10, 1000, 200}, {50, 0.5, 60, 1000, 200},
                {50, 10, 120, 1000, 200}, {100, 10, 3, 500, 400}, {200, 50, 25, 5000, 4900}, {10, 10, 30, 100, 20}};
        for (double[] caso : casos) {
            Configuracion c = new Configuracion();
            c.setVelocidadGas(caso[0]);
            c.setVelocidadRocaA(caso[1]);
            c.setTiempoEscena3(caso[2]);
            c.setMasaCohete3(caso[3]);
            c.setMasaGas3(caso[4]);
            Escena e = Escena.crear(3, c);
            double minX = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE;
            while (!e.terminada()) {
                Fisica.paso(e);
                for (CuerpoEspacial cuerpo : e.getCuerpos()) {
                    if (!(cuerpo instanceof Gas)) {
                        minX = Math.min(minX, cuerpo.getPosicion().getX() - cuerpo.getRadio());
                        maxX = Math.max(maxX, cuerpo.getPosicion().getX() + cuerpo.getRadio());
                    }
                }
            }
            double izquierda = 500 + (minX - e.getCentroX()) * e.getEscala();
            double derecha = 500 + (maxX - e.getCentroX()) * e.getEscala();
            boolean dentro = izquierda >= 0 && derecha <= 1000
                    && e.buscar("Roca A").getPosicion().getX() < e.buscar("Roca B").getPosicion().getX();
            System.out.printf("Escena 3: gas %5.0f m/s, roca A %6.1f m/s, %5.0f s, %5.0f kg (gas %4.0f kg)  escala %.3f px/m  "
                            + "extremos %4.0f .. %4.0f px   %s%n",
                    caso[0], caso[1], caso[2], caso[3], caso[4], e.getEscala(), izquierda, derecha,
                    dentro ? "dentro; la roca A no atraviesa a la B" : "FALLO");
        }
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

    private static void comprobar(String prueba, boolean correcto) {
        System.out.printf("%-72s %s%n", prueba, correcto ? "correcto" : "FALLO");
    }

    private static void comparar(String prueba, double esperado, double obtenido) {
        double error = Math.abs(obtenido - esperado) / Math.abs(esperado) * 100;
        System.out.printf("%-72s esperado %10.3f   simulador %10.3f   error %.3f %%%n",
                prueba, esperado, obtenido, error);
    }
}
