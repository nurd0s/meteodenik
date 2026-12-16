package cz.utb.meteodenik.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "mesta", indices = [Index(value = ["nazev"], unique = true)])
data class MestoEntita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "nazev", collate = ColumnInfo.NOCASE) val nazev: String,
    @ColumnInfo(name = "sirka") val sirka: Double? = null,
    @ColumnInfo(name = "delka") val delka: Double? = null,
)