# Estética Visual y Animaciones estilo *Persona* para **FuerzaLog**

> **Propósito:** Guía de diseño, colores, tipografía y animaciones ultraligeras para transformar el diseño base de `design_stitch/` en una interfaz anime con personalidad tipo **Persona 5 Royal (P5R)** y **Persona 3 Reload (P3R)**, manteniendo la legibilidad y velocidad de uso con una mano en el gimnasio.

---

## 1. Hallazgos sobre el diseño base de Google Stitch (`design_stitch/`)

El archivo `fuerza.zip` ya contiene las 6 pantallas completas (`code.html` + `screen.png`) y `fuerzalog_design_system.md`:
* **Lo que ya está excelente y se mantiene:** jerarquía limpia, tema oscuro OLED, barra inferior de 5 pestañas (`Rutinas`, `Entreno`, `Ejercicios`, `Historial`, `Ajustes`), acceso rápido a `Calculadoras`, diagrama visual de discos por lado en la barra, columna `PREV`, badges de tipo de serie (`W`, `F`, `D`), notas fijadas, sugerencia de sobrecarga progresiva y tarjeta de privacidad 100% local.
* **Qué se mejora en la versión Persona + `design-taste-frontend`:**
  1. **Más personalidad e identidad propia:** pasar del minimalismo técnico genérico a una dirección visual audaz estilo Persona (diagonales controladas, sombras sólidas sin difuminar, inversión total de color en estados activos y tipografía con pegada).
  2. **Legibilidad estricta en datos (principio de `design-taste-frontend`):** los pesos, repeticiones, cronómetro y listas **nunca** se inclinan ni se recargan con texturas. El estilo vive en encabezados, barras de estado, botones principales, chips activos y celebraciones de PR.
  3. **Corrección de espaciado móvil:** en las capturas altas de Stitch la barra inferior fija tapaba parte del contenido; en la nueva versión se debe reservar padding inferior real en todas las listas (`innerPadding` + espacio para FAB).
  4. **Consistencia de rangos:** alinear la etiqueta `Platinum` de la captura a los 9 rangos reales de FuerzaLog (`Iron`, `Bronze`, `Silver`, `Gold`, `Ruby`, `Emerald`, `Diamond`, `Champion`, `Symmetric`).

---

## 2. Lenguaje visual de Persona aplicado a **FuerzaLog**

| Referente | Qué aporta a FuerzaLog |
| :--- | :--- |
| **Persona 5 Royal (P5R)** | Contraste extremo negro/rojo/blanco, sombras sólidas desplazadas (*hard offset shadows*), recortes angulares, acentos dorados para **PRs** y actitud enérgica para entrenar fuerza. |
| **Persona 3 Reload (P3R)** | Versión más limpia y descansada para uso diario: azul marino profundo + cian eléctrico, diagonales finas y sensación fluida/moderna. |
| **Persona 4 Golden (P4G)** | Uso puntual de amarillo de señalización para alertas/calentamiento/metas y bloques planos muy claros. |

### Reglas de equilibrio (anime + utilidad real en el gym)
* **SÍ usar:**
  * Inversión total de color en el elemento activo (de oscuro a bloque sólido carmesí/cian con texto de máximo contraste).
  * Inclinación ligera (**4° a 8° máx.**) solo en encabezados, badges de rango/PR, etiquetas de superserie y botones principales.
  * Sombras duras sin desenfoque (`3dp–4dp` sólidas en negro o color acento) que se "cierran" (`0dp`) al presionar.
  * Patrón *halftone* muy sutil (**2%–6% de opacidad**) únicamente en el fondo del encabezado o banner de PR.
* **NO usar:**
  * Números, pesos ni filas de tablas inclinados (siempre horizontales y alineados con `tabular-nums`).
  * Tipografía tipo *ransom note* en nombres de ejercicios, tablas o botones.
  * Fondos rojos saturados a pantalla completa (cansa la vista en sesiones largas).
  * Texturas de ruido o *scanlines* encima de texto pequeño.

---

## 3. Paletas exactas recomendadas (HEX)

### Tema Principal: **P5 Crimson OLED** *(Agresivo y de alto impacto)*
| Rol | Color | HEX |
| :--- | :--- | :--- |
| Fondo base | Negro OLED | `#000000` |
| Superficie / Tarjeta | Carbón oscuro | `#121212` / `#1C1A1C` |
| Borde / Sombra dura | Grafito / Negro | `#2B282B` / `#000000` |
| **Acento principal** | **Phantom Crimson** | **`#E30220`** (texto pequeño: `#C0001A`) |
| **Acento secundario (PR / Racha)** | **Royal Gold** | **`#FFD700`** |
| Texto principal | Blanco puro | `#FFFFFF` |
| Texto secundario | Gris acero | `#B0B0B0` |

### Tema Alternativo: **P3 Reload Cyber Cyan** *(Más limpio para uso diario)*
| Rol | Color | HEX |
| :--- | :--- | :--- |
| Fondo base | Dark Hour Navy | `#031927` |
| Superficie / Tarjeta | Deep Royal Blue | `#00284F` |
| Borde diagonal | P3 Action Blue | `#0073B1` |
| **Acento principal** | **Electric Cyan** | **`#00E4FF`** *(con texto oscuro `#031927`)* |
| **Acento secundario (PR)** | **P3 Gold** | **`#FFCC00`** |
| Texto principal | Blanco nítido | `#FFFFFF` |
| Texto secundario | Celeste grisáceo | `#9EC5DB` |

---

## 4. Tipografía recomendada (Google Fonts gratuitas)

* **Títulos de pantalla / banners / PR (`MAYÚSCULAS`):** **`Anton`** (gruesa, condensada y con impacto visual inmediato estilo P5).
* **Encabezados de tarjetas, botones y etiquetas UI:** **`Barlow Condensed`** (`Bold` / `ExtraBold` / `Black Italic`) — o **`Space Grotesk`** si se busca un look más limpio tipo P3 Reload.
* **Pesos, repeticiones, RPE y cronómetro:** **`JetBrains Mono`** (`Bold`/`ExtraBold`, ancho fijo para que el reloj nunca "brinque" al cambiar de segundo).

---

## 5. Animaciones ultraligeras en Jetpack Compose (60–120 FPS)

Cero videos, cero Lottie pesado y cero PNGs gigantes. Todo con capas nativas de GPU y `drawWithCache`.

### Tiempos y curvas exactas
| Acción | Spec en Compose | Parámetros |
| :--- | :--- | :--- |
| Press / selección de ítem | `spring` | `dampingRatio = 0.75f`, `stiffness = 1800f` |
| *Slam-in* de tarjeta / modal | `tween` | `220 ms`, `CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)` (*Expo-Out*) |
| *Overshoot* cómico (PR / rango) | `spring` | `dampingRatio = 0.5f`, `stiffness = 1200f` |
| Corte diagonal (*wipe* entrada) | `tween` | `120 ms`, `CubicBezierEasing(0.7f, 0.0f, 0.84f, 0.0f)` (*Expo-In*) |
| Corte diagonal (*wipe* salida) | `tween` | `160 ms`, `CubicBezierEasing(0.16f, 1.0f, 0.3f, 1.0f)` (*Expo-Out*) |
| Flash alto contraste | `tween` | `70 ms`, `LinearEasing` |

### Reglas de rendimiento y batería
1. **Usar `Modifier.graphicsLayer { ... }` (lambda):** animar `scaleX/Y`, `translationX/Y`, `rotationZ` y `alpha` en fase de dibujo sin recomponer el árbol.
2. **Usar `Modifier.drawWithCache { ... }`:** crear `Path` (cortes diagonales), sombras duras y puntos *halftone* (`drawPoints`) una sola vez al cambiar el tamaño.
3. **No abusar de `rememberInfiniteTransition`:** evitar animaciones continuas en reposo para no drenar batería durante entrenamientos de 60–90 min.
4. **Respetar ahorro de energía:** consultar `ANIMATOR_DURATION_SCALE` y `PowerManager.isPowerSaveMode` para desactivar *shakes*/cortes en modo ahorro.

### Micro-interacciones clave de FuerzaLog
* **Completar serie:** la sombra dura se cierra (`4dp → 0dp`), inversión rápida de color (`70 ms`), franja diagonal sutil y vibración háptica seca.
* **Nuevo PR (*All-Out Attack* corto):** *hitstop* `50 ms` → *slash* diagonal `110 ms` → *shake* `±6dp` `100 ms` → sello `PR!` con *slam-in* (`scale 1.35 → 1.0`, `rotation -8° → -3°`), se sostiene `~500 ms` y se cierra con un toque.
* **Subir rango de fuerza (`Iron → Symmetric`):** corte diagonal completo con paralaje en 3 capas (`0 ms`, `+25 ms`, `+45 ms`).
* **Temporizador de descanso:** entra deslizándose en ángulo (`200 ms`), pulso seco en los últimos 10 s y salida rápida (`140 ms`).
* **Cambio de pestaña inferior:** selector con inclinación `-3°`, inversión de color y `AnimatedContent` con deslizamiento diagonal corto (`24dp`, `180 ms`).
* **Iniciar entreno:** corte diagonal rápido + entrada escalonada (`0 / 25 / 50 / 75 ms`) de las primeras tarjetas visibles.
