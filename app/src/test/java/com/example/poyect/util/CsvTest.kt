package com.example.poyect.util

import com.example.poyect.data.Categoria
import com.example.poyect.data.FicherosRepositorio
import com.example.poyect.data.Movimiento
import com.example.poyect.data.ResultadoLectura
import com.example.poyect.data.TipoMovimiento
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.YearMonth

/** Pruebas del formato CSV y de FicherosRepositorio (RF-12, RF-13). */
class CsvTest {

    @get:Rule
    val carpeta = TemporaryFolder()

    private val diciembre = YearMonth.of(2026, 12)
    private val mercadona = Movimiento(
        tipo = TipoMovimiento.GASTO,
        categoria = Categoria.COMIDA,
        concepto = "Mercadona",
        importe = 85.0,
        fecha = "2026-12-03"
    )

    @Test
    fun lineaConFormatoDelApartado5() {
        assertEquals("2026-12-03;GASTO;COMIDA;Mercadona;85.00", mercadona.aLineaCsv())
    }

    @Test
    fun parsearLineaValida() {
        assertEquals(mercadona, parsearLineaCsv("2026-12-03;GASTO;COMIDA;Mercadona;85.00", diciembre))
    }

    @Test
    fun lineasInvalidasSeIgnoran() {
        assertNull(parsearLineaCsv("basura", diciembre))
        assertNull(parsearLineaCsv("2026-11-03;GASTO;COMIDA;Mercadona;85.00", diciembre)) // otro mes
        assertNull(parsearLineaCsv("2026-12-03;GASTO;NOMINA;Mercadona;85.00", diciembre)) // categoría de otro tipo
        assertNull(parsearLineaCsv("2026-12-03;GASTO;COMIDA; ;85.00", diciembre))         // concepto vacío
        assertNull(parsearLineaCsv("2026-12-03;GASTO;COMIDA;Mercadona;0.00", diciembre))  // importe 0
        assertNull(parsearLineaCsv("2026-12-03;GASTO;COMIDA;Mercadona;85,00", diciembre)) // coma decimal
        assertNull(parsearLineaCsv("2026-12-32;GASTO;COMIDA;Mercadona;85.00", diciembre)) // fecha irreal
        assertNull(parsearLineaCsv("2026-12-03;gasto;COMIDA;Mercadona;85.00", diciembre)) // enum en minúscula
    }

    @Test
    fun exportarEImportar() = runBlocking {
        val repo = FicherosRepositorio { carpeta.root }
        val lista = listOf(mercadona, mercadona.copy(concepto = "Bus", categoria = Categoria.TRANSPORTE, importe = 1.5))

        // PA-23: un archivo con una línea por movimiento
        assertTrue(repo.exportar(diciembre, lista))
        val archivo = carpeta.root.resolve("movimientos_2026_12.csv")
        assertEquals(2, archivo.readLines().size)

        // PA-26: vuelven los mismos movimientos
        assertEquals(ResultadoLectura.Leido(lista, 0), repo.leer(diciembre))

        // PA-27: una línea mal formada se ignora
        archivo.appendText("mal;formada\n")
        assertEquals(ResultadoLectura.Leido(lista, 1), repo.leer(diciembre))

        // PA-24: mes sin movimientos → archivo vacío
        assertTrue(repo.exportar(diciembre, emptyList()))
        assertEquals(0L, archivo.length())

        // PA-28: sin archivo
        assertEquals(ResultadoLectura.NoExiste, repo.leer(YearMonth.of(2026, 1)))
    }
}
