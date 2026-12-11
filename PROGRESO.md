# Progreso: ¿Cuánto me queda?

Seguimiento de la implementación de `ESPECIFICACION.md`. Se actualiza al terminar cada requisito.

Estados: `Pendiente` · `En curso` · `Hecho`

## Requisitos funcionales

| ID    | Requisito (resumen) | Estado | Cómo se ha hecho |
|-------|---------------------|--------|------------------|
| RF-01 | Mes actual con totales y lista | Hecho | `MesViewModel.uiState` combina `movimientosDelMes(mes)` (Room, `ORDER BY fecha DESC, id DESC`) con la moneda; `MesUiState` calcula ingresos, gastos y te quedan sumando en céntimos (`sumarImportes`, `aCentimos` en `util/Formato.kt`) para evitar errores de redondeo del `Double`. `PantallaMes` muestra tarjeta de totales y `LazyColumn` con signo, concepto, día/categoría e importe. |
| RF-02 | Flechas mes anterior / siguiente | Hecho | `mesAnterior()`/`mesSiguiente()` con `YearMonth.minusMonths/plusMonths`; año y mes en `SavedStateHandle` (sobreviven al giro, no al cierre). |
| RF-03 | Color de «Te quedan» | Hecho | `colorSaldo(valor)` en `ui/theme/Theme.kt`: verde/rojo con tono distinto en claro y oscuro, `onSurface` si es 0. |
| RF-04 | Mes vacío: totales a 0 y texto | Hecho | Si la lista está vacía `PantallaMes` muestra «Sin movimientos este mes»; los totales salen 0 de `sumOf` sobre lista vacía. |
| RF-05 | Añadir movimiento | Hecho | `PantallaMovimiento` (segmentado Ingreso/Gasto, desplegable de categorías del tipo, campos con error debajo) + `MovimientoViewModel.guardar()` → `insertar`. Campos en `savedStateHandle.saveable { mutableStateOf }` para no perder nada al girar. Al guardar, P-02 deja `R.string.m01_guardado` en el `savedStateHandle` de P-01, que muestra el Snackbar. Los errores se muestran desde el principio (formulario vacío ya marca concepto e importe). |
| RF-06 | Ingreso rellena sueldo, «Nómina» y categoría | Hecho | `MovimientoViewModel.cambiarTipo(tipo, conceptoNomina)`: en modo nuevo y tipo INGRESO lee `preferencias.sueldo.first()`; si es > 0 pone categoría NOMINA y rellena importe y concepto solo si están vacíos. El texto «Nómina» se pasa desde la pantalla (`stringResource`) para no usar Context en el ViewModel. |
| RF-07 | Fecha propuesta | Hecho | P-01 pasa año y mes en la ruta `movimiento?anio=&mes=`; `MovimientoViewModel.fechaPropuesta()` devuelve hoy si coincide con el mes actual y si no `YearMonth.atDay(1)`. |
| RF-08 | Editar movimiento | Hecho | Tocar una fila navega a `movimiento?id=`; el ViewModel carga el movimiento una sola vez (flag `cargado`) y `guardar()` hace `actualizar` con el mismo id. |
| RF-09 | Borrar con D-01 | Hecho | Icono de papelera en cada fila (`IconButton` con `Icons.Filled.Delete`, descripción «Borrar <concepto>») y también pulsación larga (`combinedClickable` (`onLongClick` guarda el id en `rememberSaveable`); `DialogoBorrar` en `ui/mes/Dialogos.kt`; al confirmar `MesViewModel.borrar()` borra en Room y envía M-03 por el canal de mensajes. |
| RF-10 | Sueldo habitual en DataStore | Hecho | `AjustesViewModel` rellena el campo una vez con `preferencias.sueldo.first()` (vacío si 0, si no `1400,00`); `guardarSueldo()` valida con `parsearSueldo` (vacío = 0), guarda en DataStore y envía M-02. `PantallaAjustes` con campo, error debajo y botón Guardar desactivado si no es válido. |
| RF-11 | Moneda € / $ en DataStore | Hecho | Desplegable `SelectorMoneda` en P-03; `cambiarMoneda()` guarda el código `EUR`/`USD` al momento. Todas las pantallas leen `preferencias.moneda` (Flow) y formatean con `formatearImporte(valor, moneda)`. Acceso desde el menú ⋮ de P-01. |
| RF-12 | Exportar mes a CSV | Hecho | Menú ⋮ → `MesViewModel.exportar()`: lee `listaDelMes` de Room y `FicherosRepositorio.exportar()` escribe (sobrescribe) `movimientos_AAAA_MM.csv` en `context.filesDir` dentro de `withContext(Dispatchers.IO)`; cada línea con `Movimiento.aLineaCsv()` (`util/Csv.kt`, importe `Locale.US` `%.2f`). Mes vacío → archivo vacío. M-04 / M-05. |
| RF-13 | Importar mes desde CSV con D-02 | Hecho | Menú ⋮ → `DialogoImportar` (D-02) → `MesViewModel.importar()`: `FicherosRepositorio.leer()` (IO) valida cada línea con `parsearLineaCsv()` (formato, enums, categoría del tipo, apartado 7 y mes); si hay válidas, `sustituirMes()` borra e inserta en una `@Transaction`. M-06/M-07/M-08. Decisiones: las líneas en blanco se saltan sin contarlas como ignoradas; en el CSV el importe solo admite punto; si el archivo existe pero no se puede leer se muestra M-08. Probado en `CsvTest`. |
| RF-14 | [A MANO] Resumen anual | Pendiente | A mano. Clases propias del autor: `ResumenViewModel`, `ResumenUiState` y el contenido de `PantallaResumen` (y la función del año en `MovimientosRepositorio`). Los totales se calculan en el ViewModel a partir del Flow de Room. Preparado: ruta `resumen`, opción «Resumen anual» del menú ⋮ y `ui/resumen/PantallaResumen.kt` con barra y botón Atrás, y un TODO con lo que falta (ResumenViewModel + ResumenUiState, su initializer en `AppViewModelProvider`, contenido). Strings y `colorSaldo()` ya existen. |
| RF-15 | (Opcional) Abrir mes desde resumen | Hecho (navegación) | `PantallaResumen` recibe `onMesClick(anio, mes)`; el NavHost navega a `mes?anio=&mes=` con `popUpTo(Rutas.MES) { inclusive = true }` (una sola P-01 en la pila) y `MesViewModel` usa esos argumentos en vez del mes actual. Funcionará cuando las filas de RF-14 llamen a `onMesClick`. |

## Base del proyecto

| Tarea | Estado | Cómo se ha hecho |
|-------|--------|------------------|
| Dependencias (Room + KSP, DataStore, Navigation) | Hecho | Room 2.8.5 + KSP 2.3.15 (las KSP 2.2.x no funcionan con el Kotlin integrado de AGP 9), DataStore 1.1.7, Navigation Compose 2.9.0, lifecycle-viewmodel/runtime-compose, material-icons-core y desugaring de `java.time` (minSdk 24). |
| Entidad, enums, DAO y base de datos | Hecho | `data/Movimiento.kt` (entidad + `TipoMovimiento` + `Categoria` con su tipo y texto), `MovimientoDao` (Flow por rango, `sustituir` en `@Transaction`), `CuentasDatabase`, `MovimientosRepositorio` (mes → rango `AAAA-MM-01`…`AAAA-MM-31`), `PreferenciasRepositorio`. Añadido enum `Moneda` (EUR/USD con símbolo); en DataStore se sigue guardando el texto `EUR`/`USD`. |
| AppContainer y Application en el manifest | Hecho | `data/AppContainer.kt` crea los repositorios con `lazy`; `CuantoMeQuedaApplication` registrada con `android:name`. |
| Navegación entre P-01 … P-04 | Hecho | `ui/navegacion/CuantoMeQuedaNavHost.kt` con rutas de texto (`Rutas`): `mes?anio=&mes=`, `movimiento?id=&anio=&mes=`, `ajustes`, `resumen`. Protegido contra dobles pulsaciones (`dropUnlessResumed` y comprobación de `RESUMED`). |
| Textos en strings.xml | Hecho | Todos los textos, meses (`string-array meses`), categorías, errores, diálogos y M-01…M-08. |

## Pruebas de aceptación pasadas

Marcar con `x` al pasarla en el emulador o en el móvil.

- [x] PA-01 · [x] PA-02 · [x] PA-03 · [x] PA-04 · [x] PA-05 · [x] PA-06 · [x] PA-07 · [x] PA-08
- [x] PA-09 · [x] PA-10 · [x] PA-11 · [x] PA-12 · [x] PA-13 · [x] PA-14 · [x] PA-15 · [x] PA-16
- [x] PA-17 · [x] PA-18 · [x] PA-19 · [x] PA-20 · [x] PA-21 · [x] PA-22 · [x] PA-23 · [x] PA-24
- [x] PA-25 · [x] PA-26 · [x] PA-27 · [x] PA-28 · [ ] PA-29 · [ ] PA-30 · [ ] PA-31 · [x] PA-32
- [x] PA-33 · [x] PA-34

## Notas y problemas

<!-- Fecha · qué pasó · cómo se resolvió -->

- 11/12/2026 · Proyecto renombrado de `OpencodeProyect` a `Poyect` (paquete `com.example.poyect`, tema `PoyectTheme`, estilo `Theme.Poyect`, `app_name`) a petición del autor.
- 11/12/2026 · KSP 2.2.10-2.0.2 falla con AGP 9 («Using kotlin.sourceSets DSL … not allowed with built-in Kotlin») · se usa KSP 2.3.15 y Room 2.8.5.
- 11/12/2026 · PA pasadas en el emulador (sdk_gphone16k_x86_64) manejándolo por adb (uiautomator, input, capturas). PA-29…31 quedan pendientes de RF-14. Comprobado también el modo oscuro (verde/rojo legibles).
- 11/12/2026 · Fallo encontrado al probar PA-03: M-01 no aparecía. Al marcar el mensaje como mostrado cambiaba la clave del `LaunchedEffect` y se cancelaba el `showSnackbar`. Se resuelve lanzando el Snackbar con `rememberCoroutineScope()` en `PantallaMes`.
- 11/12/2026 · PA-14/15 se probaron con datos cargados por CSV (enero 2027) en vez de a mano; el color se midió en la captura (`#C62828` con -50, color normal con 0).
- 11/12/2026 · Validaciones (apartado 7) y formato de importes en `util/Validaciones.kt` y `util/Formato.kt`, compartidos entre pantallas e importación CSV; probados en `ValidacionesTest`.
- 11/12/2026 · Cambios tras la revisión (ESPECIFICACION.md 1.2):
  - Importes: las sumas se hacen en céntimos (`Long`) con `sumarImportes()`/`aCentimos()` y `parsearImporte()` redondea a céntimos. En la entidad se sigue guardando `Double` como pide el modelo de datos. Pruebas `sumaEnCentimosSinErroresDeRedondeo` y `totalesDelMesEnCentimos` (0,1 + 0,2 da exactamente 0,3; 1000 × 0,10 da 100,00).
  - CSV: pasa de `getExternalFilesDir(null)` a `context.filesDir` (lo visto en clase). El archivo ya no se ve por USB; se consulta con el Device Explorer o `adb shell run-as com.example.poyect cat files/movimientos_AAAA_MM.csv`. Las PA-23…28 se han repetido con la carpeta nueva.
  - Borrar: icono de papelera en cada fila, además de la pulsación larga.
  - Repetidas en el emulador PA-18/19 (con papelera y con pulsación larga) y PA-23…28 con el CSV en `filesDir` (leído con `adb shell run-as`). M-07 y M-08 no borran nada del mes.
