# Progreso: ¿Cuánto me queda?

Seguimiento de la implementación de `ESPECIFICACION.md`. Se actualiza al terminar cada requisito.

Estados: `Pendiente` · `En curso` · `Hecho`

## Requisitos funcionales

| ID    | Requisito (resumen) | Estado | Cómo se ha hecho |
|-------|---------------------|--------|------------------|
| RF-01 | Mes actual con totales y lista | Hecho | `MesViewModel.uiState` combina `movimientosDelMes(mes)` (Room, `ORDER BY fecha DESC, id DESC`) con la moneda; `MesUiState` calcula ingresos, gastos y te quedan. `PantallaMes` muestra tarjeta de totales y `LazyColumn` con signo, concepto, día/categoría e importe. |
| RF-02 | Flechas mes anterior / siguiente | Hecho | `mesAnterior()`/`mesSiguiente()` con `YearMonth.minusMonths/plusMonths`; año y mes en `SavedStateHandle` (sobreviven al giro, no al cierre). |
| RF-03 | Color de «Te quedan» | Hecho | `colorSaldo(valor)` en `ui/theme/Theme.kt`: verde/rojo con tono distinto en claro y oscuro, `onSurface` si es 0. |
| RF-04 | Mes vacío: totales a 0 y texto | Hecho | Si la lista está vacía `PantallaMes` muestra «Sin movimientos este mes»; los totales salen 0 de `sumOf` sobre lista vacía. |
| RF-05 | Añadir movimiento | Hecho | `PantallaMovimiento` (segmentado Ingreso/Gasto, desplegable de categorías del tipo, campos con error debajo) + `MovimientoViewModel.guardar()` → `insertar`. Campos en `savedStateHandle.saveable { mutableStateOf }` para no perder nada al girar. Al guardar, P-02 deja `R.string.m01_guardado` en el `savedStateHandle` de P-01, que muestra el Snackbar. Los errores se muestran desde el principio (formulario vacío ya marca concepto e importe). |
| RF-06 | Ingreso rellena sueldo, «Nómina» y categoría | Hecho | `MovimientoViewModel.cambiarTipo(tipo, conceptoNomina)`: en modo nuevo y tipo INGRESO lee `preferencias.sueldo.first()`; si es > 0 pone categoría NOMINA y rellena importe y concepto solo si están vacíos. El texto «Nómina» se pasa desde la pantalla (`stringResource`) para no usar Context en el ViewModel. |
| RF-07 | Fecha propuesta | Hecho | P-01 pasa año y mes en la ruta `movimiento?anio=&mes=`; `MovimientoViewModel.fechaPropuesta()` devuelve hoy si coincide con el mes actual y si no `YearMonth.atDay(1)`. |
| RF-08 | Editar movimiento | Hecho | Tocar una fila navega a `movimiento?id=`; el ViewModel carga el movimiento una sola vez (flag `cargado`) y `guardar()` hace `actualizar` con el mismo id. |
| RF-09 | Borrar con D-01 | Hecho | Fila con `combinedClickable` (`onLongClick` guarda el id en `rememberSaveable`); `DialogoBorrar` en `ui/mes/Dialogos.kt`; al confirmar `MesViewModel.borrar()` borra en Room y envía M-03 por el canal de mensajes. |
| RF-10 | Sueldo habitual en DataStore | Hecho | `AjustesViewModel` rellena el campo una vez con `preferencias.sueldo.first()` (vacío si 0, si no `1400,00`); `guardarSueldo()` valida con `parsearSueldo` (vacío = 0), guarda en DataStore y envía M-02. `PantallaAjustes` con campo, error debajo y botón Guardar desactivado si no es válido. |
| RF-11 | Moneda € / $ en DataStore | Hecho | Desplegable `SelectorMoneda` en P-03; `cambiarMoneda()` guarda el código `EUR`/`USD` al momento. Todas las pantallas leen `preferencias.moneda` (Flow) y formatean con `formatearImporte(valor, moneda)`. Acceso desde el menú ⋮ de P-01. |
| RF-12 | Exportar mes a CSV | Hecho | Menú ⋮ → `MesViewModel.exportar()`: lee `listaDelMes` de Room y `FicherosRepositorio.exportar()` escribe (sobrescribe) `movimientos_AAAA_MM.csv` en `getExternalFilesDir(null)` con `Dispatchers.IO`; cada línea con `Movimiento.aLineaCsv()` (`util/Csv.kt`, importe `Locale.US` `%.2f`). Mes vacío → archivo vacío. M-04 / M-05. |
| RF-13 | Importar mes desde CSV con D-02 | Hecho | Menú ⋮ → `DialogoImportar` (D-02) → `MesViewModel.importar()`: `FicherosRepositorio.leer()` (IO) valida cada línea con `parsearLineaCsv()` (formato, enums, categoría del tipo, apartado 7 y mes); si hay válidas, `sustituirMes()` borra e inserta en una `@Transaction`. M-06/M-07/M-08. Decisiones: las líneas en blanco se saltan sin contarlas como ignoradas; en el CSV el importe solo admite punto; si el archivo existe pero no se puede leer se muestra M-08. Probado en `CsvTest`. |
| RF-14 | [A MANO] Resumen anual | Pendiente | A mano. Preparado: ruta `resumen`, opción «Resumen anual» del menú ⋮ y `ui/resumen/PantallaResumen.kt` con barra y botón Atrás, y un TODO con lo que falta (ResumenViewModel + ResumenUiState, su initializer en `AppViewModelProvider`, contenido). Strings y `colorSaldo()` ya existen. |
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

- [ ] PA-01 · [ ] PA-02 · [ ] PA-03 · [ ] PA-04 · [ ] PA-05 · [ ] PA-06 · [ ] PA-07 · [ ] PA-08
- [ ] PA-09 · [ ] PA-10 · [ ] PA-11 · [ ] PA-12 · [ ] PA-13 · [ ] PA-14 · [ ] PA-15 · [ ] PA-16
- [ ] PA-17 · [ ] PA-18 · [ ] PA-19 · [ ] PA-20 · [ ] PA-21 · [ ] PA-22 · [ ] PA-23 · [ ] PA-24
- [ ] PA-25 · [ ] PA-26 · [ ] PA-27 · [ ] PA-28 · [ ] PA-29 · [ ] PA-30 · [ ] PA-31 · [ ] PA-32
- [ ] PA-33 · [ ] PA-34

## Notas y problemas

<!-- Fecha · qué pasó · cómo se resolvió -->

- 11/12/2026 · Proyecto renombrado de `OpencodeProyect` a `Poyect` (paquete `com.example.poyect`, tema `PoyectTheme`, estilo `Theme.Poyect`, `app_name`) a petición del autor.
- 11/12/2026 · KSP 2.2.10-2.0.2 falla con AGP 9 («Using kotlin.sourceSets DSL … not allowed with built-in Kotlin») · se usa KSP 2.3.15 y Room 2.8.5.
- 11/12/2026 · No hay emulador (AVD) configurado en esta máquina: las PA de interfaz quedan para probarlas a mano. La lógica de PA-04…08, PA-21, PA-23, PA-24, PA-26…28 está cubierta por pruebas unitarias (`ValidacionesTest`, `CsvTest`), pero no se marcan hasta pasarlas en el móvil.
- 11/12/2026 · Validaciones (apartado 7) y formato de importes en `util/Validaciones.kt` y `util/Formato.kt`, compartidos entre pantallas e importación CSV; probados en `ValidacionesTest`.
