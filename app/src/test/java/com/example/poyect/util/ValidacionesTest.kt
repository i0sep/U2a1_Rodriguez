package com.example.poyect.util

import com.example.poyect.data.Categoria
import com.example.poyect.data.Moneda
import com.example.poyect.data.Movimiento
import com.example.poyect.data.TipoMovimiento
import com.example.poyect.ui.mes.MesUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Pruebas de las validaciones del apartado 7 y del formato de importes. */
class ValidacionesTest {

    @Test
    fun concepto() {
        assertNotNull(errorConcepto(""))            // PA-04
        assertNotNull(errorConcepto("   "))         // PA-04
        assertNotNull(errorConcepto("a;b"))         // PA-08
        assertNotNull(errorConcepto("x".repeat(31))) // PA-08
        assertNull(errorConcepto("x".repeat(30)))
        assertNull(errorConcepto("Mercadona"))
    }

    @Test
    fun importe() {
        assertNotNull(errorImporte("0"))       // PA-05
        assertNotNull(errorImporte("-5"))      // PA-05
        assertNotNull(errorImporte("12,345"))  // PA-05
        assertNotNull(errorImporte("abc"))
        assertNotNull(errorImporte(""))
        assertNotNull(errorImporte("1000000"))
        assertEquals(12.5, parsearImporte("12,50")!!, 0.0) // PA-06
        assertEquals(85.0, parsearImporte("85.00")!!, 0.0)
        assertEquals(999_999.99, parsearImporte("999999,99")!!, 0.0)
        assertEquals(0.01, parsearImporte("0,01")!!, 0.0)
    }

    @Test
    fun sueldo() {
        assertEquals(0.0, parsearSueldo("")!!, 0.0)
        assertEquals(0.0, parsearSueldo("0")!!, 0.0)
        assertEquals(1400.0, parsearSueldo("1400")!!, 0.0)
        assertNotNull(errorSueldo("abc")) // PA-21
        assertNotNull(errorSueldo("-10")) // PA-21
        assertNotNull(errorSueldo("1,234"))
    }

    @Test
    fun fecha() {
        assertNotNull(errorFecha("31/02/2026")) // PA-07
        assertNotNull(errorFecha("01/01/1999"))
        assertNotNull(errorFecha("01/01/2100"))
        assertNotNull(errorFecha("1/1/2026"))
        assertEquals(LocalDate.of(2026, 12, 3), parsearFechaCampo("03/12/2026"))
        assertEquals(LocalDate.of(2026, 12, 3), parsearFechaIso("2026-12-03"))
        assertNull(parsearFechaIso("2026-02-31"))
        assertEquals("03/12/2026", LocalDate.of(2026, 12, 3).aTextoCampo())
        assertEquals("2026-12-03", LocalDate.of(2026, 12, 3).aTextoIso())
    }

    @Test
    fun sumaEnCentimosSinErroresDeRedondeo() {
        // Sumando Double directamente sale 0.30000000000000004
        assertEquals(0.30000000000000004, 0.1 + 0.2, 0.0)
        assertEquals(0.3, sumarImportes(listOf(0.1, 0.2)), 0.0)

        // 1000 movimientos de 0,10 € deben dar exactamente 100,00 €
        val muchos = List(1000) { 0.1 }
        assertEquals(100.0, sumarImportes(muchos), 0.0)
        assertEquals("100,00 €", formatearImporte(sumarImportes(muchos), Moneda.EUR))

        assertEquals(1250L, aCentimos(12.5))
        assertEquals(29L, aCentimos(0.29)) // 0.29 * 100 = 28.999999999999996
    }

    @Test
    fun totalesDelMesEnCentimos() {
        val ingresos = List(3) { 0.1 }
        val gastos = listOf(0.2, 0.1)
        val estado = MesUiState(
            mes = YearMonth.of(2026, 12),
            movimientos = ingresos.map { mov(TipoMovimiento.INGRESO, it) } +
                gastos.map { mov(TipoMovimiento.GASTO, it) }
        )
        assertEquals(0.3, estado.ingresos, 0.0)
        assertEquals(0.3, estado.gastos, 0.0)
        assertEquals(0.0, estado.teQuedan, 0.0) // con Double directo saldría 5.55e-17, no 0
    }

    private fun mov(tipo: TipoMovimiento, importe: Double) =
        Movimiento(
            tipo = tipo,
            categoria = Categoria.deTipo(tipo).first(),
            concepto = "x",
            importe = importe,
            fecha = "2026-12-01"
        )

    @Test
    fun formato() {
        assertEquals("1.400,00 €", formatearImporte(1400.0, Moneda.EUR))
        assertEquals("-50,00 €", formatearImporte(-50.0, Moneda.EUR))
        assertEquals("0,00 $", formatearImporte(0.0, Moneda.USD))
        assertEquals("1400,00", importeParaCampo(1400.0))
    }
}
