package cz.utb.meteodenik.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pocasi")
data class PocasiEntita(
    @PrimaryKey @ColumnInfo(name = "mesto_id") val mestoId: Int,
    @ColumnInfo(name = "teplota_c") val teplotaC: Double,
    @ColumnInfo(name = "vlhkost_procent") val vlhkostProcent: Int,
    @ColumnInfo(name = "vitr_kmh") val vitrKmH: Double,
    @ColumnInfo(name = "cas_mereni") val casMereni: String,
    @ColumnInfo(name = "stav") val stav: String,
)