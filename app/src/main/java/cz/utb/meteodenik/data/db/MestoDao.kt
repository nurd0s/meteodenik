package cz.utb.meteodenik.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {
    @Query("SELECT * FROM mesta ORDER BY id")
    fun sledujVse(): Flow<List<MestoEntita>>

    @Query("SELECT * FROM mesta WHERE id = :id")
    suspend fun podleId(id: Int): MestoEntita?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vloz(mesto: MestoEntita): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smaz(id: Int)

    // Blokující verze pro ContentProvider: jeho metody nejsou suspend.
    // Smí se volat jen mimo hlavní vlákno, jinak Room vyhodí výjimku.
    @Query("SELECT * FROM mesta ORDER BY id")
    fun vsechnaBlokujici(): List<MestoEntita>

    @Query("SELECT * FROM mesta WHERE id = :id")
    fun jedenBlokujici(id: Int): MestoEntita?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun vlozBlokujici(mesto: MestoEntita): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    fun smazBlokujici(id: Int): Int
}