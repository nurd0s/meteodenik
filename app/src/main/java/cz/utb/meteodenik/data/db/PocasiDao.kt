package cz.utb.meteodenik.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PocasiDao {
    @Query("SELECT * FROM pocasi")
    fun sledujVse(): Flow<List<PocasiEntita>>

    @Query("SELECT * FROM pocasi WHERE mesto_id = :mestoId")
    fun sleduj(mestoId: Int): Flow<PocasiEntita?>

    @Upsert
    suspend fun uloz(zaznam: PocasiEntita)
}