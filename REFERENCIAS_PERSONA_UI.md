# Referencias Visuales Directas: *Persona 5*, *Persona 5 Royal* y *Persona 3 Reload*

> **Origen:** Inspección directa en **Game UI Database** (`https://www.gameuidatabase.com/gameData.php?id=72`, Persona 5) y **YouTube** (`Persona 3 Reload Pause Menu`, `Persona 5 / Royal Main Menu Comparison`, `Examining Persona 5's Menus`).
> **Propósito:** Servir como banco de referencias reales para la evolución visual de **FuerzaLog** (Android Kotlin + Jetpack Compose).

---

## 1. Hallazgos clave de *Persona 5* (Game UI Database, `id=72`)

* **Menú principal y pausa:**
  * Escena de alto contraste partida en diagonal (`~70°–75°`) con estrellas concéntricas B&N como ancla visual.
  * La opción seleccionada **rompe la alineación** (se desplaza ligeramente hacia afuera), invierte colores (negro → **rojo o cian sólido**) y añade un polígono/cuña asimétrica detrás.
  * Tarjetas de estado (**Overview & Stats**): cajas de contraste extremo con **doble borde y sombra dura desplazada sin difuminar**.
  * **Halftone (trama de puntos)** usado en cabeceras/sombras tipo cómic.
* **HUD de combate:**
  * **Fila activa en cuña (`Selection Menu`):** la opción seleccionada toma forma de cuña roja que se estrecha hacia la derecha + insignia inclinada (`WEAK!!`, ideal para adaptar a **`PR!`** o **`SUBIR!`**).
  * **Truco de lectura rápida en números (`095 / 032`):** ceros iniciales atenuados en baja opacidad para identificar el dígito significativo en milisegundos.
  * **Pantalla de resultados (`Results Screen`):** trazo rojo diagonal + explosión estrellada detrás del número clave en amarillo brillante (`Exp` → ideal para volumen/PRs al finalizar entreno).
  * **Widget de fecha (`4/11 MONDAY`):** bloque compacto irregular con fecha/día/sesión actual.
* **Modales (`System` y `Guard? YES / No`):**
  * **Modal de sistema:** dos rectángulos carbón ligeramente desfasados en ángulo + engranajes/marca de agua muy sutiles.
  * **Modal de confirmación:** marco blanco grueso, triángulo geométrico vacío en una esquina y botones `SÍ / NO` inclinados de contraste extremo.

---

## 2. Hallazgos clave de *Persona 3 Reload* (YouTube `4d6x1CIgLSc`)

* **Estética cristal/agua y cian:**
  * Fondo azul profundo (`#031927` / `#00284F`) con reflejos suaves y cortes geométricos limpios.
  * Lista de menú en tipografía sans condensada itálica en **cian eléctrico (`#00E4FF`)**.
  * **Ítem activo:** banda **blanca sólida con texto negro** y un **fragmento diagonal rojo** superpuesto (efecto prisma/cristal).
  * **Status Menu:** filas limpias con tag vertical rotado (`LEADER`, `PARTY`), valores principales en **cian** y secundarios/recursos en **amarillo/ámbar**.

---

## 3. Ideas concretas para futuras versiones de **FuerzaLog** (v1.3.0+)

1. **Ceros iniciales atenuados** en el cronómetro (`01:42`), volumen y contadores de peso/reps para lectura instantánea entre series.
2. **Cuña diagonal de selección (`P5`) y banda blanca + fragmento rojo (`P3R`)** en la serie/ejercicio activo dentro de *Entreno en vivo*.
3. **Widget compacto de fecha/día/racha** en la parte superior de *Rutinas* (inspirado en `4/11 MONDAY`).
4. **Resumen de entreno finalizado estilo `Results Screen`**: trazo diagonal + estrella geométrica en `Canvas` destacando el **volumen total** y la **cantidad de PRs**.
5. **Diálogo de confirmación estilo `Guard? YES / No`** (doble capa desfasada + marco blanco nítido) para descartar entreno o borrar rutinas.
