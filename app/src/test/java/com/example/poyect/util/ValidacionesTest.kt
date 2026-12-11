package com.example.poyect.util

import com.example.poyect.data.Moneda
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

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
    fun formato() {
        assertEquals("1.400,00 €", formatearImporte(1400.0, Moneda.EUR))
        assertEquals("-50,00 €", formatearImporte(-50.0, Moneda.EUR))
        assertEquals("0,00 $", formatearImporte(0.0, Moneda.USD))
        assertEquals("1400,00", importeParaCampo(1400.0))
    }
}
