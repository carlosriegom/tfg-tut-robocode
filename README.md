# TFG-TUT: Programación de estrategias para combates de robots en Robocode

**Autor:** Jose Carlos Riego

Este Trabajo de Fin de Grado presenta el desarrollo y análisis de dos robots de combate, **Mariano** y **Mariano Junior**, diseñados para la plataforma **Robocode**. El objetivo principal es comparar el rendimiento entre las clases base `Robot` y la clase avanzada `AdvancedRobot`, implementando algoritmos de movimiento errático, apunte predictivo y gestión inteligente de energía.

## Descripción de los Robots

El proyecto analiza la evolución desde un modelo básico hacia uno optimizado mediante el uso de hilos de ejecución no bloqueantes.

### 1. Mariano Junior (Clase `Robot`)

Es la versión básica, limitada por **acciones bloqueantes**. Esto significa que el robot no puede realizar dos acciones a la vez (por ejemplo, girar el cañón mientras se mueve).

- **Movimiento:** Implementa un patrón circular errático de 100 píxeles de radio para dificultar la predicción del enemigo.
- **Limitación:** Debe detenerse periódicamente para escanear, lo que lo hace vulnerable.

### 2. Mariano (Clase `AdvancedRobot`)

Versión optimizada que aprovecha el **desacoplo de los componentes** (cuerpo, cañón y radar) y acciones simultáneas mediante comandos `set` y `execute()`.

- **Movimiento Ininterrumpido:** Puede moverse, girar el radar y disparar al mismo tiempo.
- **Rectificación del Cañón:** Tras disparar, el robot calcula un ángulo de compensación para no perder de vista al objetivo, evitando escaneos de 360° innecesarios.

---

## Estrategias de Combate Implementadas

### Apunte Predictivo

Ambos robots utilizan un algoritmo para interceptar al enemigo basándose en su velocidad y dirección actual. En lugar de disparar a la posición actual, el robot resuelve mediante un bucle iterativo el punto de impacto futuro:

1.  Calcula la velocidad de la bala según la potencia seleccionada:
    $$v_{bala} = 20 - 3 \cdot P_{disparo}$$
2.  Itera en el tiempo incrementando la posición futura del enemigo:
    $$futureX = lastFutureX + \sin(enemyHeading) \cdot enemyVelocity$$
3.  Se detiene cuando el tiempo de vuelo de la bala coincide con el tiempo que tarda el enemigo en llegar a ese punto.

### Gestión de Potencia de Disparo

La potencia de la bala ($P$) se ajusta dinámicamente según la distancia al objetivo utilizando una **función lineal mixta** para maximizar la eficiencia energética:

- Si $distancia \le 350$: $P = 3.0$ (Máxima potencia a corta distancia).
- Si $distancia > 350$:
  $$P = \frac{-1}{325} \cdot (distancia - 350) + 3$$

Este enfoque asegura balas rápidas para enemigos lejanos y daños masivos para enemigos cercanos.

### Comportamiento Evasivo (MoveIfSafe)

Para evitar daños por colisión con muros (especialmente en `AdvancedRobot`), se implementa una lógica de verificación de seguridad:

- Calcula la posición futura antes de moverse.
- Si la posición es peligrosa, el robot gira hacia el centro del campo de batalla.

---

## Resultados

Las pruebas realizadas en batallas de 1000 rondas en una arena de 800 × 800 píxeles arrojaron las siguientes conclusiones:

| Comparativa                    | Resultado Clave                                                                                                      |
| :----------------------------- | :------------------------------------------------------------------------------------------------------------------- |
| **Mariano vs. Mariano Junior** | El modelo avanzado obtuvo un **90%** de la puntuación total frente al 10% del básico.                                |
| **Movimiento**                 | El movimiento circular/aleatorio es superior a permanecer estático, reduciendo drásticamente los impactos recibidos. |
| **Apunte**                     | El apunte predictivo aumenta significativamente el daño por impactos de bala comparado con el apunte estático.       |

### Conclusiones

El estudio demuestra que la flexibilidad de la clase `AdvancedRobot` permite estrategias de apunte mucho más consistentes y fiables. Asimismo, se determinó que una estrategia agresiva (potencia de disparo alta) es más efectiva contra los robots de ejemplo que una estrategia puramente conservadora.

---

## Instrucciones de Configuración e Instalación

### 1. Requisitos de Software

- Instalar **Java 17 (JDK)**.
- Descargar **Robocode versión 1.9.5.2** desde su repositorio oficial.

### 2. Instalación

1.  Extrae el contenido de Robocode en una carpeta de tu elección.
2.  Copia los archivos `Mariano.java` y `MarianoJunior.java` dentro de la carpeta `robots/MyRobots/` de tu instalación de Robocode.

### 3. Ejecución

Abre una terminal en la carpeta raíz de Robocode y ejecuta el comando:

```bash
./robocode.sh
```

Dentro de la interfaz de Robocode, compila los robots y crea una "New Battle" seleccionándolos en la lista.
