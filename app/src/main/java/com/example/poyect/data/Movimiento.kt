package com.example.poyect.data

import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.poyect.R

/** Tipo de un movimiento: el dinero entra (INGRESO) o sale (GASTO). */
enum class TipoMovimiento(@param:StringRes val texto: Int) {
    INGRESO(R.string.tipo_ingreso),
    GASTO(R.string.tipo_gasto)
}

/** Lista cerrada de categorías. Cada categoría pertenece a un único tipo. */
enum class Categoria(val tipo: TipoMovimiento, @param:StringRes val texto: Int) {
    NOMINA(TipoMovimiento.INGRESO, R.string.categoria_nomina),
    EXTRA(TipoMovimiento.INGRESO, R.string.categoria_extra),
    OTROS_INGRESOS(TipoMovimiento.INGRESO, R.string.categoria_otros_ingresos),
    VIVIENDA(TipoMovimiento.GASTO, R.string.categoria_vivienda),
    COMIDA(TipoMovimiento.GASTO, R.string.categoria_comida),
    TRANSPORTE(TipoMovimiento.GASTO, R.string.categoria_transporte),
    OCIO(TipoMovimiento.GASTO, R.string.categoria_ocio),
    SALUD(TipoMovimiento.GASTO, R.string.categoria_salud),
    OTROS_GASTOS(TipoMovimiento.GASTO, R.string.categoria_otros_gastos);

    companion object {
        /** Categorías que pertenecen al tipo indicado, en el orden de la lista. */
        fun deTipo(tipo: TipoMovimiento): List<Categoria> = entries.filter { it.tipo == tipo }
    }
}

/**
 * Movimiento de dinero (tabla `movimientos`).
 * El importe siempre es positivo: el signo lo da el tipo.
 * La fecha se guarda como texto `AAAA-MM-DD` para poder filtrar por rango.
 */
@Entity(tableName = "movimientos")
data class Movimiento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: TipoMovimiento,
    val categoria: Categoria,
    val concepto: String,
    val importe: Double,
    val fecha: String
)
