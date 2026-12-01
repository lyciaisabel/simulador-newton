# Simulador espacial de las leyes de Newton

>La documentación se encuentra desactualizada, pero se editará próximamente.

Simulador 2D en Java (Swing) que muestra las tres leyes de Newton y la gravedad en el espacio, con un cohete, asteroides y un cometa. Las flechas de colores indican las fuerzas y la velocidad de cada objeto.

Proyecto de Física.

## Escenas

| Escena | Ley | Qué se ve |
| --- | --- | --- |
| 1. Inercia | 1.ª ley | Un cometa sin fuerzas sigue en línea recta a velocidad constante |
| 2. F = m · a | 2.ª ley | El empuje del motor acelera el cohete |
| 3. Acción y reacción | 3.ª ley | El cohete expulsa gas y dos rocas chocan con fuerzas iguales y opuestas |
| 4. Gravedad | Gravitación universal | Un asteroide curva la trayectoria del cohete |

## Código de colores

| Color | Magnitud |
| --- | --- |
| Verde | empuje del motor |
| Naranja | gravedad |
| Morado | velocidad |
| Rojo | choque / acción y reacción |

## Requisitos

- JDK 17 o superior

## Compilar y ejecutar

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

## Pruebas

Compara los resultados del simulador con los cálculos hechos a mano:

```bash
java -cp out PruebasFisica
```

## Uso

- **Pestaña Simulación:** elegir la escena y pulsar Iniciar, Pausa o Reiniciar. Arriba a la izquierda se ven el tiempo, la posición, la velocidad, la aceleración y la fuerza de cada objeto.
- **Pestaña Cálculos:** cambiar los valores de las escenas 1 y 2, pulsar Calcular para ver los resultados y Aplicar a la simulación para usarlos en la animación.

## Estructura

| Clase | Qué hace |
| --- | --- |
| `Main` | abre la ventana con las dos pestañas |
| `Vector2D` | vector con x e y y sus operaciones |
| `CuerpoEspacial` | clase base: masa, posición, velocidad, fuerzas |
| `Cohete`, `Gas`, `Asteroide`, `Cometa` | objetos de la escena y su dibujo |
| `Fisica` | empuje, gravedad, choques y paso de Euler (Δt = 0,001 s) |
| `Choque` | fuerza constante entre dos rocas durante 0,5 s |
| `Escena` | crea los objetos de cada escena |
| `Configuracion` | valores que se cambian desde la pestaña Cálculos |
| `PanelSimulacion` | dibuja el espacio, los objetos y las flechas |
| `PanelCalculos` | campos de entrada y resultados |
| `PruebasFisica` | pruebas del simulador frente al cálculo a mano |
