# Especificación: ¿Cuánto me queda?

Autor: José Ángel Rodríguez · Versión: 1.2 · Fecha: 11/12/2026

| Versión | Fecha      | Cambios         |
|---------|------------|-----------------|
| 1.0     | 10/12/2026 | Primera versión |
| 1.1     | 10/12/2026 | Se añade el apartado 11 (seguimiento en PROGRESO.md) |
| 1.2     | 11/12/2026 | El CSV pasa a `filesDir`; RF-09 añade icono de papelera; los totales se suman en céntimos |

## 1. Descripción

¿Cuánto me queda? sirve para apuntar el dinero que entra (sueldo, extras) y el que sale durante el mes, y ver de un vistazo cuánto queda disponible. Está pensada para una persona que quiere controlar sus gastos mensuales desde el móvil, sin hojas de cálculo ni conexión a Internet. Además permite ver el balance del año para saber si se ha ahorrado (superávit) o se ha gastado más de lo ingresado (déficit).

## 2. Alcance

- Imprescindible: RF-01 a RF-14.
- Opcional: RF-15 (abrir un mes desde el resumen anual).
- Fuera del alcance: gastos recurrentes automáticos, gráficas, presupuesto por categoría, categorías personalizadas, varias cuentas o usuarios, conversión entre monedas, sincronización o copia en la nube.

## 3. Requisitos funcionales

| ID    | Requisito | Prioridad |
|-------|-----------|-----------|
| RF-01 | Mostrar al abrir la app el mes actual: total de ingresos, total de gastos, «Te quedan» (ingresos − gastos) y la lista de movimientos del mes ordenada por fecha, del más reciente al más antiguo. | Imprescindible |
| RF-02 | Cambiar al mes anterior o siguiente con las flechas `<` y `>` de la cabecera. | Imprescindible |
| RF-03 | Mostrar «Te quedan» en verde si es mayor que 0, en rojo si es menor que 0 y en el color normal del texto si es 0. | Imprescindible |
| RF-04 | Mostrar, si el mes no tiene movimientos, los totales a 0 y el texto «Sin movimientos este mes». | Imprescindible |
| RF-05 | Añadir un movimiento con tipo, categoría, concepto, importe y fecha (P-02). | Imprescindible |
| RF-06 | Rellenar, al elegir «Ingreso» en un movimiento nuevo, el importe con el sueldo habitual, el concepto con «Nómina» y la categoría con NOMINA, solo si el sueldo habitual es mayor que 0 y esos campos están vacíos. Los valores se pueden cambiar. | Imprescindible |
| RF-07 | Proponer como fecha de un movimiento nuevo el día de hoy si se está viendo el mes actual, o el día 1 del mes que se está viendo en otro caso. | Imprescindible |
| RF-08 | Editar un movimiento al tocarlo en la lista (P-02 con los datos cargados). | Imprescindible |
| RF-09 | Borrar un movimiento con el icono de papelera de su fila o al mantenerlo pulsado, previa confirmación (D-01). | Imprescindible |
| RF-10 | Guardar el sueldo habitual en Ajustes (P-03); se recuerda al reabrir la app. | Imprescindible |
| RF-11 | Elegir la moneda (€ o $) en un desplegable de Ajustes; se recuerda al reabrir y cambia el símbolo en todas las pantallas (sin convertir importes). | Imprescindible |
| RF-12 | Exportar los movimientos del mes que se está viendo a un archivo CSV. | Imprescindible |
| RF-13 | Importar los movimientos del mes que se está viendo desde su archivo CSV, previa confirmación (D-02); sustituyen a los que hubiera en ese mes. | Imprescindible |
| RF-14 | [A MANO] Mostrar el resumen anual (P-04): ingresos, gastos y balance de cada mes del año y del año completo, con el texto «Superávit» (verde), «Déficit» (rojo) o «Equilibrio» según el balance anual; flechas `<` `>` para cambiar de año. | Imprescindible |
| RF-15 | Abrir P-01 en un mes al tocar su fila en el resumen anual. | Opcional |

## 4. Modelo de datos

### Entidad Movimiento (tabla `movimientos`)

| Campo     | Tipo           | Restricciones |
|-----------|----------------|---------------|
| id        | Long           | Clave primaria, autogenerada |
| tipo      | TipoMovimiento | Obligatorio. Valores: INGRESO, GASTO |
| categoria | Categoria      | Obligatorio. Debe pertenecer al tipo (ver lista cerrada) |
| concepto  | String         | Obligatorio, de 1 a 30 caracteres, sin `;` |
| importe   | Double         | Obligatorio, de 0.01 a 999999.99, máximo 2 decimales. Siempre positivo: el signo lo da el tipo |
| fecha     | String         | Obligatorio, formato `AAAA-MM-DD`, año de 2000 a 2099 |

### Listas cerradas

- **TipoMovimiento**: INGRESO, GASTO.
- **Categoria** de un INGRESO: NOMINA, EXTRA, OTROS_INGRESOS.
- **Categoria** de un GASTO: VIVIENDA, COMIDA, TRANSPORTE, OCIO, SALUD, OTROS_GASTOS.

Room guarda los enum como texto con su nombre (`GASTO`, `COMIDA`…). En pantalla se muestran con su texto de `strings.xml` («Comida», «Transporte»…).

### Datos calculados (no se guardan)

- Ingresos del mes: suma de `importe` con tipo INGRESO y fecha dentro del mes.
- Gastos del mes: suma de `importe` con tipo GASTO y fecha dentro del mes.
- Te quedan: ingresos del mes − gastos del mes.
- Las sumas se hacen en céntimos enteros (`Long`) y se convierten a euros al final, para que la suma de muchos `Double` no deje céntimos de más o de menos.
- Ingresos, gastos y balance de cada mes del año y del año completo (RF-14).
- Resultado anual: «Superávit» si el balance anual > 0, «Déficit» si < 0, «Equilibrio» si = 0.

Los meses no se guardan: cada movimiento tiene su fecha y la app filtra por rango (`fecha BETWEEN 'AAAA-MM-01' AND 'AAAA-MM-31'`).

## 5. Persistencia

| Dato              | Dónde                   | Por qué |
|-------------------|-------------------------|---------|
| Movimientos       | Room                    | Muchos registros con la misma estructura, se filtran por fecha |
| Sueldo habitual   | DataStore Preferences   | Preferencia del usuario, un solo valor (Double, por defecto 0.0) |
| Moneda            | DataStore Preferences   | Preferencia del usuario, un solo valor (String `EUR` o `USD`, por defecto `EUR`) |
| Mes exportado     | Fichero CSV             | Sale de la app para guardarlo o pasarlo a otro móvil |
| Mes que se ve     | En ningún sitio (ViewModel) | Al abrir siempre se muestra el mes actual; sobrevive al giro de pantalla, no al cierre |

El sueldo habitual no sustituye a los ingresos: al cobrar se guarda como un movimiento INGRESO, así cada mes conserva su sueldo real aunque el habitual cambie después.

No se cargan datos de ejemplo: la primera vez la lista está vacía (RF-04).

### Ficheros

- `movimientos_AAAA_MM.csv` (por ejemplo `movimientos_2026_12.csv`) en la carpeta privada de la app `context.filesDir` (`/data/data/<paquete>/files/`). Solo la app puede leerla; para verlo desde el ordenador se usa el Device Explorer de Android Studio o `adb shell run-as <paquete>`.
  - Escritura (RF-12): se sobrescribe si ya existe.
  - Lectura (RF-13): se lee el archivo del mes que se está viendo.
  - Formato: sin cabecera, una línea por movimiento, campos separados por `;` en este orden: `fecha;tipo;categoria;concepto;importe`. Importe con punto decimal y 2 decimales. Ejemplo: `2026-12-03;GASTO;COMIDA;Mercadona;85.00`.
  - Al importar se ignoran las líneas que no cumplen el formato, las validaciones del apartado 7 o cuya fecha no es del mes que se está viendo.
  - Se lee y escribe con `Dispatchers.IO`.

## 6. Pantallas y navegación

### P-01 Mes (pantalla inicial)

- Muestra: cabecera `<  Diciembre 2026  >` (RF-02), ingresos, gastos y «Te quedan» del mes (RF-01, RF-03), lista de movimientos con signo `+`/`-`, concepto e importe con el símbolo de la moneda (RF-01), o «Sin movimientos este mes» (RF-04).
- Acciones: flechas `<` `>` (RF-02); tocar un movimiento → P-02 en modo editar (RF-08); icono de papelera o mantener pulsado → D-01 (RF-09); botón `+` → P-02 en modo nuevo (RF-05).
- Menú ⋮ de la barra superior: Exportar mes (RF-12), Importar mes (D-02, RF-13), Resumen anual (P-04), Ajustes (P-03).

### P-02 Movimiento (nuevo / editar)

- Título: «Nuevo movimiento» o «Editar movimiento».
- Muestra: selector Ingreso / Gasto (por defecto Gasto en nuevo), desplegable de categoría (solo las del tipo elegido; por defecto la primera), campo concepto, campo importe, campo fecha `dd/mm/aaaa` (RF-07), botones Cancelar y Guardar.
- Al cambiar el tipo, la categoría pasa a la primera de ese tipo. Al elegir Ingreso en modo nuevo se aplica RF-06.
- Guardar: inserta o actualiza en Room, vuelve a P-01 y muestra M-01. Cancelar o Atrás: vuelve a P-01 sin guardar.

### P-03 Ajustes

- Muestra: campo sueldo habitual con botón Guardar (RF-10) y desplegable de moneda € / $ (RF-11).
- Guardar sueldo: lo guarda en DataStore y muestra M-02. La moneda se guarda al elegirla.
- Atrás: vuelve a P-01.

### P-04 Resumen anual

- Muestra: cabecera `<  2026  >`, una fila por mes (Enero a Diciembre) con ingresos, gastos y balance, una fila de total del año y el resultado anual «Superávit» / «Déficit» / «Equilibrio» con su color (RF-14).
- Acciones: flechas `<` `>` para cambiar de año; tocar un mes → P-01 en ese mes (RF-15, opcional).
- Atrás: vuelve a P-01.

### Diálogos

- D-01 Borrar movimiento: «¿Borrar "Mercadona" (85,00 €)?» · Cancelar / Borrar.
- D-02 Importar mes: «Se sustituirán los movimientos de Diciembre 2026 por los del archivo movimientos_2026_12.csv. ¿Continuar?» · Cancelar / Importar.

### Mensajes (Snackbar)

- M-01 Al guardar un movimiento: «Movimiento guardado».
- M-02 Al guardar el sueldo: «Sueldo guardado».
- M-03 Al borrar: «Movimiento borrado».
- M-04 Al exportar: «Mes exportado en movimientos_AAAA_MM.csv».
- M-05 Si falla la exportación: «No se ha podido exportar».
- M-06 Al importar: «Importados N movimientos» y, si hubo líneas ignoradas, «(M líneas ignoradas)».
- M-07 Si no existe el archivo del mes: «No hay archivo movimientos_AAAA_MM.csv». No se borra nada.
- M-08 Si el archivo no tiene ninguna línea válida: «El archivo no tiene movimientos válidos». No se borra nada.

## 7. Validaciones

| Campo           | Regla | Si no se cumple |
|-----------------|-------|-----------------|
| tipo            | Uno de INGRESO / GASTO (selector, siempre hay uno elegido) | No aplica |
| categoria       | Una de las del tipo elegido (desplegable, siempre hay una elegida) | No aplica |
| concepto        | No vacío ni solo espacios; de 1 a 30 caracteres; sin `;` | Mensaje bajo el campo; Guardar desactivado |
| importe         | Número mayor que 0 y hasta 999999.99, máximo 2 decimales; se acepta `,` o `.` como separador | Mensaje bajo el campo; Guardar desactivado |
| fecha           | Fecha real con formato `dd/mm/aaaa`, año de 2000 a 2099 | Mensaje bajo el campo; Guardar desactivado |
| sueldo habitual | Vacío (se guarda 0) o número de 0 a 999999.99, máximo 2 decimales | Mensaje bajo el campo; Guardar desactivado |
| moneda          | € o $ (desplegable) | No aplica |

## 8. Arquitectura

- Datos: Movimiento, TipoMovimiento, Categoria, MovimientoDao, CuentasDatabase, MovimientosRepositorio, PreferenciasRepositorio, FicherosRepositorio
- Contenedor: AppContainer, CuantoMeQuedaApplication (android:name en el manifest)
- ViewModel: MesViewModel + MesUiState, MovimientoViewModel + MovimientoUiState, AjustesViewModel + AjustesUiState, ResumenViewModel + ResumenUiState
- Interfaz: PantallaMes, PantallaMovimiento, PantallaAjustes, PantallaResumen, DialogoBorrar, DialogoImportar, navegación (NavHost)

## 9. Requisitos no funcionales

- Kotlin, Jetpack Compose y Material 3. Room con KSP, DataStore Preferences, Navigation Compose.
- Versiones de un proyecto nuevo del Android Studio del aula.
- Todos los textos en `strings.xml`, incluidos los nombres de meses y categorías.
- Importes en pantalla con 2 decimales, separador de miles `.` y decimal `,`, seguidos del símbolo de la moneda (`1.400,00 €`).
- Se ve bien en modo claro y modo oscuro; el verde y el rojo de RF-03 y RF-14 se leen en ambos.
- Botones de solo icono (flechas, `+`, menú) con descripción (accesibilidad).
- Lectura y escritura de ficheros y de Room fuera del hilo principal.
- Código comentado en español. Sin dependencias que no se usen.

## 10. Pruebas de aceptación

| ID    | RF    | Qué haces | Qué debe pasar |
|-------|-------|-----------|----------------|
| PA-01 | RF-01 | Abrir la app | Se ve el mes actual en la cabecera |
| PA-02 | RF-04 | Abrir la app por primera vez | Totales a 0 y «Sin movimientos este mes» |
| PA-03 | RF-05 | Añadir gasto «Mercadona», COMIDA, 85, fecha de hoy | Aparece «- Mercadona 85,00 €», Gastos sube 85 y «Te quedan» baja 85; M-01 |
| PA-04 | RF-05 | Intentar guardar con el concepto vacío o solo espacios | Mensaje bajo el campo; Guardar desactivado |
| PA-05 | RF-05 | Escribir importe 0, luego -5, luego 12,345 | Mensaje de error en los tres casos; Guardar desactivado |
| PA-06 | RF-05 | Escribir importe 12,50 | Se acepta y se muestra «12,50 €» |
| PA-07 | RF-05 | Escribir fecha 31/02/2026 | Mensaje bajo el campo; Guardar desactivado |
| PA-08 | RF-05 | Escribir concepto con `;` o de 31 caracteres | Mensaje bajo el campo; Guardar desactivado |
| PA-09 | RF-05 | Cambiar de Gasto a Ingreso | El desplegable solo muestra Nómina, Extra y Otros ingresos |
| PA-10 | RF-06 | Con sueldo habitual 1400, pulsar + y elegir Ingreso | Concepto «Nómina», categoría Nómina e importe 1400,00 rellenos; se pueden cambiar |
| PA-11 | RF-06 | Con sueldo habitual 0, pulsar + y elegir Ingreso | Importe y concepto quedan vacíos |
| PA-12 | RF-07 | Ir a noviembre con `<` y pulsar + | La fecha propuesta es 01/11/AAAA |
| PA-13 | RF-02 | Pulsar `<` en enero | Se muestra diciembre del año anterior |
| PA-14 | RF-03 | Mes con ingresos 100 y gastos 150 | «Te quedan -50,00 €» en rojo |
| PA-15 | RF-03 | Mes con ingresos 100 y gastos 100 | «Te quedan 0,00 €» en el color normal |
| PA-16 | RF-08 | Tocar «Mercadona», cambiar importe a 90 y guardar | El movimiento muestra 90,00 € y los totales se actualizan; no se crea otro |
| PA-17 | RF-08 | Editar la fecha de un movimiento a otro mes | Desaparece del mes actual y aparece en el mes nuevo |
| PA-18 | RF-09 | Mantener pulsado «Mercadona» y pulsar Cancelar | «Mercadona» sigue en la lista |
| PA-19 | RF-09 | Mantener pulsado «Mercadona» y pulsar Borrar | Desaparece, los totales se actualizan; M-03 |
| PA-20 | RF-10 | Guardar sueldo 1400, cerrar y reabrir la app | En Ajustes sigue 1400,00 |
| PA-21 | RF-10 | Escribir sueldo «abc» o -10 | Mensaje bajo el campo; Guardar desactivado |
| PA-22 | RF-11 | Elegir $, cerrar y reabrir la app | Todos los importes se muestran con $ y el valor no cambia |
| PA-23 | RF-12 | Exportar un mes con 3 movimientos | M-04; el archivo `movimientos_AAAA_MM.csv` tiene 3 líneas con el formato del apartado 5 |
| PA-24 | RF-12 | Exportar un mes sin movimientos | M-04; el archivo existe y está vacío |
| PA-25 | RF-13 | Importar mes y pulsar Cancelar en D-02 | No cambia nada |
| PA-26 | RF-13 | Exportar, borrar todos los movimientos del mes e importar | Vuelven los mismos movimientos; M-06 |
| PA-27 | RF-13 | Importar un archivo con una línea mal formada | Se importan las válidas; M-06 indica 1 línea ignorada |
| PA-28 | RF-13 | Importar un mes sin archivo exportado | M-07; los movimientos del mes no cambian |
| PA-29 | RF-14 | Abrir Resumen anual con ingresos 1400 en enero y gastos 600 en febrero | Enero +1400, febrero -600, total +800 y «Superávit» en verde |
| PA-30 | RF-14 | Año con más gastos que ingresos | Total negativo y «Déficit» en rojo |
| PA-31 | RF-14 | Ir con `<` a un año sin movimientos | Todas las filas a 0 y «Equilibrio» |
| PA-32 | RF-05 | Girar el móvil con un movimiento a medio escribir | No se pierde nada de lo escrito |
| PA-33 | RF-02 | Ir a otro mes y girar el móvil | Se sigue viendo el mismo mes |
| PA-34 | RF-01 | Ir a otro mes, cerrar la app y reabrir | Se muestra el mes actual |

## 11. Seguimiento de la implementación

Durante la implementación se mantiene el archivo PROGRESO.md en la raíz del proyecto. Quien implemente (persona o IA) lo actualiza **al terminar cada requisito**, antes de pasar al siguiente.

### PROGRESO.md: qué está hecho y qué falta

- Una fila por cada RF con su estado: `Pendiente`, `En curso` o `Hecho`.
- Al pasar un RF a `Hecho` se anota en 1-2 frases **cómo** se ha hecho: clases y funciones tocadas y cualquier decisión que no esté en esta especificación.
- Las pruebas de aceptación (PA) que ya se han pasado se marcan en su tabla.
- En «Notas y problemas» se apunta lo que no ha salido como estaba previsto y cómo se ha resuelto.
