# Investigación: Hevy, Symmetry y Optimización de APK Móvil

> **Propósito de este documento:** Servir como base de contexto y requisitos para diseñar y construir una aplicación personal de entrenamiento de gimnasio para Android (100% gratuita, privada, para un solo usuario, offline-first y lo más ligera y optimizada posible).
>
> **Fecha de recopilación:** diciembre de 2026.

---

## Resumen ejecutivo

* **Hevy** (`hevy.com`) destaca como un **cuaderno digital rápido** y muy pulido: excelente registro en vivo, dato de sesión anterior (`PREV`), temporizador automático inteligente, calculadora de discos, API pública, exportación CSV y apps para relojes inteligentes. Su mayor problema son los **límites artificiales en el plan gratis** (4 rutinas, 7 ejercicios propios y gráficas limitadas a 3 meses).
* **Symmetry** (`symmetry.club`) destaca como un **entrenador gamificado con IA**: sistema de 9 rangos de fuerza/simetría (`Iron` → `Symmetric`), mapas corporales de balance muscular, sobrecarga progresiva automática y escaneo corporal con IA. Sus mayores problemas son el **precio mensual alto**, el bloqueo de sus funciones estrella tras el paywall, la falta de exportación CSV, la ausencia de apps para relojes inteligentes y la poca fiabilidad percibida de la IA/escaneo por foto.
* **La oportunidad personal:** Una app propia para un solo usuario puede reunir **lo mejor de ambas** sin servidores, sin pagos, sin anuncios y sin ruido social:
  * De **Hevy**: velocidad de registro, `PREV`, tipos de serie (`W`/`D`/`F`), superseries, temporizador automático, notas fijadas al ejercicio, calculadora de discos mejorada y exportación/importación CSV/JSON.
  * De **Symmetry**: rangos de fuerza por ejercicio/músculo (con fórmulas locales), mapa corporal de balance/simetría, seguimiento de volumen semanal efectivo y sobrecarga progresiva automática mediante reglas matemáticas transparentes (sin IA de pago).
* **Mejor tecnología para el APK:** **Android nativo con Kotlin + Jetpack Compose + Room (SQLite)**, compilado en modo `release` con `R8`, `isShrinkResources`, división `arm64-v8a` y **sin permiso de `INTERNET`**. Es la opción con menor tamaño de APK (~2–5 MB base / ~10–25 MB completa), menor RAM (~30–50 MB en reposo), arranque más rápido (~200–300 ms) y menor consumo de batería.

---

## 1. Investigación de Hevy

### 1.1 Qué es y plataformas soportadas
* **Sitios oficiales:** [hevy.com](https://hevy.com) / [hevyapp.com](https://hevyapp.com)
* **Documentación de API:** [api.hevyapp.com/docs](https://api.hevyapp.com/docs)
* **Plataformas:** Android, iOS (iPhone/iPad), Web de escritorio (`hevy.com`), Apple Watch y Wear OS (ambos con sincronización en la nube y uso independiente).

### 1.2 Lista completa de funciones
* **Rutinas y biblioteca de ejercicios:**
  * Constructor y organizador de rutinas por **carpetas** y calendario semanal (PPL, Upper/Lower, etc.).
  * Más de **400 ejercicios** con animaciones/videos, instrucciones paso a paso, equipamiento y músculos primarios/secundarios.
  * **Ejercicios personalizados** (nombre, equipo, músculos, tipo de métrica: peso/reps, duración, distancia o peso corporal, y multimedia propia).
  * **Hevy Trainer (Pro):** generador guiado/IA de rutinas y sugerencias de sobrecarga progresiva.
* **Registro en vivo (*Live Workout*):**
  * Muestra la referencia de la sesión anterior (`PREV`) justo al lado de cada serie.
  * Métricas por serie: peso, repeticiones, distancia, duración y **RPE** (escala típica 6–10, opcional).
  * **Tipos de serie:** Normal, Calentamiento (`W`), Drop set (`D`, omite automáticamente el descanso entre drop sets) y Al fallo (`F`).
  * **Superseries (*Supersets*):** agrupación visual con barras de color e indentación.
  * **Temporizador de descanso automático:** configurable por ejercicio, inicia al marcar una serie completada y flota en pantalla.
  * **Calculadora de discos (*Plate Calculator*):** muestra qué discos colocar por lado según la barra.
  * **Calculadora automática de calentamiento (Pro):** calcula series de aproximación por porcentajes.
* **Analítica, progreso y récords:**
  * Gráficas por ejercicio: **1RM estimado**, peso máximo, volumen total, repeticiones y series.
  * Fórmula de 1RM (Brzycki): `1RM = Peso × (36 / (37 - Reps))`.
  * **Récords personales (PRs)** detectados en vivo durante la sesión.
  * **Mapa de calor muscular** (cuerpo humano que resalta músculos trabajados) y distribución de series/volumen semanal, mensual y anual.
* **Notas, fotos y medidas corporales:**
  * **3 niveles de notas:** fijadas al ejercicio (*Pinned Notes*, ej. "asiento en muesca 4"), de rutina y de sesión.
  * Fotos de progreso y multimedia en entrenamientos.
  * Registro histórico de peso corporal, cintura, porcentaje de grasa, masa magra y circunferencias.
* **Conectividad, sistema y datos:**
  * **Modo offline completo** (escribe local y sincroniza luego).
  * Widgets (iOS/Android) y *Live Activities / Dynamic Island* (iOS, gratis).
  * **Exportación CSV** completa (historial por serie y medidas corporales).
  * **Importación CSV** directa desde la app Strong.
  * **API pública REST (Pro)** con `api-key` (rutinas, sesiones, historial, plantillas y medidas; sin funciones sociales ni biometría del reloj).
  * Integración con Strava.
* **Funciones sociales:** feed de amigos, likes (*props*), comentarios y clonado de rutinas ajenas.

### 1.3 Hevy Gratis vs. Hevy Pro

| Función | Hevy Gratis | Hevy Pro |
| :--- | :--- | :--- |
| Registro de entrenamientos | Ilimitado | Ilimitado |
| Rutinas guardadas | **Máximo 4 rutinas** | Ilimitadas |
| Ejercicios personalizados | **Máximo 7 ejercicios** | Ilimitados |
| Historial en gráficas | **Últimos 3 meses** (los datos viejos no se borran, solo se ocultan) | Historial completo |
| Medidas corporales | Solo peso corporal y cintura | Todas las medidas + fotos de progreso |
| Calculadora de discos | Incluida | Incluida |
| Tipos de serie (`W`, `D`, `F`) | Incluida | Incluida |
| Calculadora de calentamiento | No incluida | Incluida |
| Hevy Trainer (IA) | No incluido | Incluido |
| API pública REST | No incluida | Incluida |

### 1.4 Precios de referencia (USD)
* **Mensual:** \$2.99 USD / mes (algunos reportes regionales listan hasta \$3.99)
* **Anual:** \$23.99 USD / año (~\$2.00 / mes)
* **De por vida (*Lifetime*):** \$74.99 USD (pago único)

---

## 2. Investigación de Symmetry

### 2.1 Qué es y plataformas soportadas
* **Identidad correcta:** **Symmetry** (Symmetry Club LLC), sitio oficial [symmetry.club](https://symmetry.club).
  * Android: *Symmetry: AI Gym Workout Log*
  * iOS: *Symmetry: Gym Workout Tracker*
* **Filosofía:** se vende como entrenador personal con IA y gamificación de fuerza para eliminar dudas sobre qué peso levantar y qué músculo mejorar.
* **Plataformas:** Android e iOS. No ofrece una app web completa de registro ni apps nativas para Apple Watch o Wear OS.

### 2.2 Lista completa de funciones
* **Seguimiento de entrenamientos:** registro de ejercicios, series, repeticiones, peso, esfuerzo (RPE) y récords personales.
* **Sistema de rangos y balance muscular (9 niveles):**
  * Más de **300 ejercicios** con puntajes comparados por sexo y ajustados por peso corporal:
    1. `Iron` (I, II, III)
    2. `Bronze` (I, II, III)
    3. `Silver` (I, II, III)
    4. `Gold` (I, II, III)
    5. `Ruby` (I, II, III)
    6. `Emerald` (I, II, III)
    7. `Diamond` (I, II, III)
    8. `Champion` (I, II, III)
    9. `Symmetric` (top 1%, sin divisiones)
* **Funciones de IA y sobrecarga progresiva:**
  * **Sobrecarga progresiva automática (Pro):** recomienda peso y repeticiones exactas para cada serie según el historial.
  * **Escaneo corporal con IA (AI Body Scan):** evalúa puntos fuertes y rezagados a partir de fotos.
  * **Chat asistente con IA:** responde dudas y ajustes dentro de la app.
* **Mapas corporales:** muestra rangos de fuerza por grupo muscular y distribución de volumen.
* **Biblioteca y formatos avanzados:** más de 300 ejercicios con tutoriales, superseries, tipos de series orientados a hipertrofia, RPE y temporizador de descanso (menos pulido que el de Hevy en drop sets).
* **Medidas y progreso:** peso corporal, medidas corporales y comparativa lado a lado de fotos de progreso.
* **Datos:** permite **importar** historial desde Hevy, Strong y Liftoff, pero **no ofrece exportación nativa en CSV**.
* **Comunidad:** red social interna para compartir logros, transformaciones y retos.

### 2.3 Symmetry Gratis vs. Symmetry Pro

| Función | Symmetry Gratis | Symmetry Pro |
| :--- | :--- | :--- |
| Anuncios | Sin anuncios | Sin anuncios |
| Registro de entrenamientos e historial | Incluido | Incluido |
| Rutinas personalizadas | Limitado (~4–5 rutinas según versión) | Gestión expandida y ajustes dinámicos |
| Rangos de fuerza | Rangos básicos | Rangos avanzados y métricas profundas |
| Tutoriales de ejercicios | Incluido | Incluido |
| Sobrecarga progresiva automática | **Bloqueado** (peso manual) | **Incluido** |
| AI Body Scan (foto) y chat IA | Configuración básica | Acceso completo |

### 2.4 Precios de referencia (USD)
* **Mensual:** aprox. **\$12.99 – \$14.99 USD / mes** (~€12.99 / mes en Europa)
* **Anual:** aprox. **\$34.99 – \$49.99 USD / año** (~€39.99 / año en Europa)
* **De por vida (*Lifetime*):** **No existe** (solo suscripción).
* **Pruebas promocionales:** pruebas temporales según campaña (7 o 30 días promocionales en web/tiendas).

---

## 3. Quejas reales de usuarios (Reddit, tiendas y foros)

### 3.1 Quejas sobre Hevy
* **Paywalls considerados injustos:**
  * El **límite de 4 rutinas** es la queja #1 (insuficiente para splits de 5–6 días o variantes A/B).
  * El **límite de 7 ejercicios personalizados** frustra a quienes entrenan en casa o con máquinas específicas.
  * El **bloqueo de gráficas mayores a 3 meses** incomoda porque los datos sí existen, pero no dejan verlos.
  * Sensación de "recorte" cuando funciones de analítica/medidas pasaron al plan Pro.
* **Facturación y promociones:**
  * Pop-ups promocionales intrusivos que tapan reportes o navegación.
  * Reportes de doble cobro al comprar *Lifetime* sin cancelar antes la suscripción activa en Play Store/App Store.
* **Funciones faltantes o limitadas:**
  * No incluye sobrecarga progresiva automática (todo es manual).
  * La **calculadora de discos** solo sirve en barra (no en prensa, hack squat, remo en T ni cinturón de lastre), no guarda inventario real de discos y no puede abrirse fuera de una sesión.
  * Fricción ocasional al importar CSV desde otras apps.
* **Batería, bugs y sobrecarga visual:**
  * Drenaje de batería y bugs de sincronización en Apple Watch / Wear OS.
  * Interfaz cada vez más recargada por el feed social y funciones añadidas.
  * Privacidad por defecto: entrenamientos que pueden quedar públicos si no se cambian a privado.

### 3.2 Quejas sobre Symmetry
* **Paywalls agresivos y precio alto:**
  * Mensualidad bastante más cara que Hevy.
  * El núcleo de lo que promete (sobrecarga progresiva automática, escaneo IA y ajustes dinámicos) está detrás del pago Pro.
  * Quejas por pantallas agresivas de venta, confusión con pruebas promocionales y cobros automáticos al olvidar cancelar.
  * Escepticismo en la comunidad por marketing agresivo en redes (campañas de clips en TikTok/Instagram).
* **Poca precisión percibida de la IA y rangos:**
  * El escaneo corporal por foto cambia mucho según luz, postura o ángulo, dando resultados inconsistentes.
  * Rutinas generadas por IA rígidas o genéricas para gente con experiencia, lesiones o equipo limitado.
  * Bugs puntuales en cálculos de rangos y mejor serie.
* **Experiencia y fallos técnicos:**
  * Onboarding con tono efectista o condescendiente (pantallas de "promesa de entreno").
  * Falta de app nativa para relojes inteligentes.
  * Ejercicios faltantes en la biblioteca y errores técnicos menores (crashes, imágenes de músculos que no cargan, cierres de sesión aleatorios y mezcla de idiomas inglés/español).

---

## 4. Diseño recomendado para tu app personal 100% gratuita

Para tener lo mejor de ambas apps **sin ninguno de sus problemas**:

1. **Cero límites y cero pagos:** rutinas, carpetas, ejercicios personalizados, gráficas históricas y medidas corporales ilimitadas.
2. **Privacidad total y sin ruido:** 100% local en tu celular, sin cuenta, sin anuncios, sin feed social, sin pop-ups y sin internet obligatorio.
3. **Registro ultrarrápido (estilo Hevy):**
   * Columna `PREV` visible siempre.
   * Botones/badges rápidos para Normal, Calentamiento (`W`), Drop set (`D`, omite descanso) y Al fallo (`F`).
   * Superseries agrupadas visualmente.
   * Temporizador automático flotante y persistente.
   * Notas fijadas al ejercicio + notas de rutina + notas de sesión.
   * Teclado numérico limpio que no tape los campos.
4. **Calculadora de discos mejorada:**
   * Disponible en **cualquier ejercicio** (barra, prensa, hack squat, remo en T, lastre) y como herramienta rápida independiente.
   * Configurable con el inventario real de discos que tienes disponibles.
5. **Gamificación y progresión sin "IA cara" (estilo Symmetry, versión transparente):**
   * **Sobrecarga progresiva por reglas claras:** por ejemplo, doble progresión (si completas el tope de repeticiones con buen RPE/RIR en todas las series, sugiere subir +2.5 kg o +1 rep la siguiente vez).
   * **Sistema de rangos local (opcional):** niveles (`Iron` → `Symmetric` o Principiante → Élite) calculados con tablas matemáticas de fuerza respecto a tu peso corporal, sin necesitar servidores ni comparar con desconocidos.
   * **Doble mapa corporal (SVG ligero):** uno de **fatiga/volumen reciente** y otro de **balance/fuerza por músculo**.
   * Contador de series semanales efectivas por grupo muscular.
6. **Datos siempre tuyos:**
   * Exportación e importación en **JSON** (respaldo completo exacto) y **CSV** (compatible con Excel/Sheets e idealmente compatible con el formato CSV de Hevy/Strong).
   * Confirmaciones claras al borrar plantillas para que nunca parezca que se pierde el historial.

---

## 5. Mejor forma de optimizar el APK para celular (Android)

### 5.1 Comparativa de tecnologías (APK release `arm64-v8a`)

| Criterio | Nativo Android: Kotlin + Jetpack Compose + Room | Flutter (ARM64) | React Native (Hermes) | Web/PWA (Capacitor / TWA) |
| :--- | :--- | :--- | :--- | :--- |
| **Tamaño APK (`arm64-v8a`)** | **~2–5 MB** base / ~10–25 MB completa *(XML puro ahorra ~600–900 KB extra)* | ~10–18 MB base / ~30–50+ MB | ~8–15 MB base / ~25–45+ MB | TWA: ~1–3 MB (depende de Chrome) / Capacitor: ~4–8 MB base (15–30 MB real) |
| **Uso de RAM** | **~30–50 MB reposo** / ~90–140 MB carga | ~50–80 MB reposo / ~120–190 MB carga | ~45–70 MB reposo / ~130–210 MB carga | Capacitor: ~60–90+ MB (WebView) |
| **Arranque en frío** | **~200–300 ms** | ~250–350 ms | ~340–450 ms | Variable (Capacitor rápido offline; TWA depende de red/SW) |
| **Fluidez (60–120 FPS)** | **Excelente** | Excelente (Impeller) | Muy buena | Buena, menor en listas muy largas |
| **Consumo de batería** | **El más bajo (línea base)** | ~+3% a +6% | ~+6% a +12% | Mayor en sesiones largas por overhead de WebView |
| **Temporizador en 2º plano / vibración / Doze** | **Directo y confiable** (`AlarmManager`, `NotificationCompat`, `VibratorManager`) | Requiere plugins | Requiere librerías nativas | Más frágil en segundo plano/Doze |

### 5.2 Stack recomendado
* **Mejor opción absoluta (mínimo peso, RAM y batería):** **Kotlin + Jetpack Compose + Room (SQLite)** + `DataStore` + `kotlinx.serialization`.
* **Alternativa si en el futuro quisieras también iOS:** Flutter (release ARM64), aceptando un APK algo más pesado y un leve aumento de RAM/batería.

### 5.3 Técnicas clave de optimización para que "no consuma casi nada"
1. **Reducción del tamaño del APK:**
   * Activar `isMinifyEnabled = true` (R8) y `isShrinkResources = true` en el build `release`.
   * Generar solo la arquitectura del celular moderno (`arm64-v8a`) mediante ABI splits o `abiFilters`.
   * Usar únicamente **iconos/gráficos vectoriales (`VectorDrawable`/SVG)** — incluido el mapa muscular anatómico — en lugar de imágenes PNG pesadas.
   * Cero SDKs pesados: sin Firebase, sin Analytics, sin Crashlytics, sin anuncios y sin librerías de red innecesarias.
2. **Almacenamiento offline-first ultra eficiente:**
   * **SQLite con Room** como única fuente de verdad y `Flow` para actualizar la UI solo cuando cambian los datos.
   * Índices (`@Index`) bien elegidos: claves foráneas (`routine_id`, `workout_id`, `exercise_id`) e índice compuesto `(exercise_id, completed_at)` para gráficas y PRs instantáneos.
   * **Omitir el permiso `INTERNET`** en `AndroidManifest.xml` si la app es 100% local: cero tráfico en segundo plano y ahorro real de radio/batería.
3. **Batería y temporizador de descanso:**
   * **No usar loops en segundo plano** contando segundo por segundo. Guardar solo el instante final con `SystemClock.elapsedRealtime() + durationMs` y calcular el tiempo restante cuando la pantalla esté visible.
   * Programar la alarma exacta con `AlarmManager.setExactAndAllowWhileIdle()` (`ELAPSED_REALTIME_WAKEUP`) para notificar y vibrar al acabar el descanso incluso con el teléfono bloqueado o en *Doze Mode*.
   * Usar `FLAG_KEEP_SCREEN_ON` únicamente cuando el usuario active esa opción durante una sesión (en lugar de `WakeLock` permanentes).
4. **Fluidez en Jetpack Compose:**
   * Activar **Baseline Profiles** para acelerar el arranque y navegación.
   * Usar `key = { it.id }` en todas las listas (`LazyColumn`), modelos `@Immutable` y `derivedStateOf` para evitar redibujar la pantalla entera cada segundo del timer.
   * Probar y medir siempre el APK en modo `release`, nunca en `debug`.
5. **Respaldos sin permisos invasivos:**
   * Usar **Storage Access Framework (SAF)** (`ACTION_CREATE_DOCUMENT` y `ACTION_OPEN_DOCUMENT`) para guardar/cargar respaldos JSON y CSV sin pedir permisos globales de almacenamiento.

### 5.4 Estructura sugerida del proyecto (Android nativo ligero)

```text
app/
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt        // Room DB + migraciones
│   │   ├── entity/               // Routine, Exercise, WorkoutSession, SetLog, Measurement
│   │   ├── dao/                  // Consultas reactivas con Flow e índices
│   │   └── preferences/          // DataStore (kg/lb, tema, descanso, inventario de discos)
│   ├── backup/
│   │   ├── BackupExporter.kt     // Exportación JSON y CSV vía SAF
│   │   └── BackupImporter.kt     // Importación JSON (y CSV estilo Hevy/Strong)
│   └── repository/               // Lógica offline-first
├── domain/
│   ├── model/                    // Modelos inmutables
│   ├── progression/              // Reglas de sobrecarga progresiva, 1RM (Brzycki) y rangos
│   ├── platecalc/                // Calculadora de discos configurable
│   └── timer/                    // Timestamps elapsedRealtime
├── platform/
│   ├── RestTimerScheduler.kt     // AlarmManager exacto
│   ├── RestTimerReceiver.kt      // Notificación + vibración al acabar descanso
│   └── NotificationHelper.kt     // Canal local de notificaciones
└── ui/
    ├── theme/                    // Material 3 ligero (tema oscuro ideal para gym/OLED)
    ├── navigation/               // Navegación simple
    ├── screens/
    │   ├── routines/             // Rutinas y carpetas ilimitadas
    │   ├── workout/              // Sesión en vivo (PREV, W/D/F, superseries, timer)
    │   ├── exercises/            // Biblioteca + ejercicios personalizados + pinned notes
    │   ├── analytics/            // Gráficas all-time, PRs, rangos y mapa muscular SVG
    │   ├── body/                 // Medidas y progreso
    │   └── settings/             // Unidades, discos, tema y respaldo JSON/CSV
    └── components/               // Componentes reutilizables
```

---

## Fuentes principales consultadas

* **Hevy:** [hevy.com](https://hevy.com), [hevyapp.com](https://hevyapp.com), [Documentación API Hevy](https://api.hevyapp.com/docs), Google Play Store, App Store, Centro de Ayuda de Hevy (exportación/importación CSV, tipos de serie, mapa muscular, pinned notes), Trustpilot y Reddit `r/Hevy`.
* **Symmetry:** [symmetry.club](https://symmetry.club), Google Play Store (*Symmetry: AI Gym Workout Log*), App Store (*Symmetry: Gym Workout Tracker*), páginas oficiales de rangos y Free vs. Pro, comparativa oficial Hevy vs. Symmetry y reseñas en tiendas/Reddit.
* **Optimización Android / APK:** documentación oficial de [Android Developers](https://developer.android.com) sobre R8/`isShrinkResources`, APK ABI splits (`arm64-v8a`), rendimiento y Baseline Profiles de Jetpack Compose, `AlarmManager` y Storage Access Framework (SAF).
