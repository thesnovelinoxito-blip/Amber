# Ember Launcher

Launcher de Minecraft Java para Android con interfaz moderna (Jetpack Compose + Material 3) y un motor de rendimiento que calibra memoria, JVM, renderer y opciones gráficas según tu móvil.

> **Estado:** capa de interfaz y rendimiento completa. El **núcleo que ejecuta el juego** (runtime de Java, puente OpenGL, descarga de librerías/assets, controles táctiles) está pendiente de conectar: ver "Integrar el núcleo".

## Qué incluye

| Función | Dónde |
|---|---|
| UI con 3 pestañas (Inicio, Versiones, Rendimiento) | `ui/screens/` |
| Lista oficial de versiones de Mojang con caché sin conexión | `data/VersionRepository.kt` |
| Perfiles Ahorro / Equilibrado / Rendimiento / Máximo | `perf/PerformanceProfile.kt` |
| Perfil y renderer recomendados según RAM, núcleos y Android | `perf/PerformanceProfile.kt` (`Recommender`) |
| Heap calculado y argumentos JVM (GC serial o G1 según el equipo) | `perf/JvmArgsBuilder.kt` |
| Ajuste automático de `options.txt` (distancia, FPS, partículas…) | `perf/OptionsPatcher.kt` |
| Bajada automática de perfil si el móvil se calienta (Android 10+) | `perf/ThermalGuard.kt` |
| Punto de conexión con el núcleo de juego | `launch/GameLauncher.kt` |

## Compilar

1. Abre la carpeta `EmberLauncher` en **Android Studio** (Ladybug o más nuevo). Él genera el wrapper de Gradle y descarga dependencias.
2. Conecta un móvil (Android 8.0+) o un emulador y pulsa **Run**.

Requisitos: JDK 17, Android SDK 35.

## Integrar el núcleo

Hacer desde cero un runtime de Java para Android con puente OpenGL es un proyecto enorme; lo razonable es reutilizar el de **ZalithLauncher / PojavLauncher**, que son **GPL-3.0** (tu proyecto también tendría que ser GPL-3.0 si copias su código).

Pasos:

1. Clona el repositorio de ZalithLauncher y copia sus módulos nativos/Java del núcleo (runtime, renderers, lanzador de procesos) como módulo `:core`.
2. Añade `implementation(project(":core"))` en `app/build.gradle.kts`.
3. Crea una clase que implemente `GameLauncher` y llame al lanzador del núcleo usando `LaunchRequest` (versión, `jvmArgs` ya calculados, renderer, carpeta del juego).
4. En `MainViewModel.kt`, cambia `UnconnectedLauncher()` por tu implementación.
5. Mapea `Renderer` (GL4ES / ANGLE / Zink) a los ids de renderer del núcleo.

Con eso conservas todo el trabajo de rendimiento y UI de este proyecto encima del motor probado de Zalith.

## Notas sobre el rendimiento

- Los argumentos JVM y las fracciones de RAM son un punto de partida razonable, **no están medidos en dispositivos reales**. Prueba y ajusta `ramFraction`, `MaxGCPauseMillis` y las distancias en `PerformanceProfile.kt` / `JvmArgsBuilder.kt`.
- Si tu runtime de Java no admite alguna opción (p. ej. `UseStringDeduplication` en ciertas builds), quítala de `JvmArgsBuilder`.
- El control térmico solo funciona en Android 10 o superior.

## Ideas para seguir

Gestor de mods/modpacks (Modrinth), cuentas Microsoft, instalación de Fabric/Forge/NeoForge, editor de controles táctiles, monitor de FPS y temperatura en partida.
