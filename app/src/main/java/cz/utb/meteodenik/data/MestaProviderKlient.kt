package cz.utb.meteodenik.data

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Named
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Čte data přes ContentResolver, tak jak by to dělala cizí aplikace. */
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("io") private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun vsechnaMesta(): String = dotaz(MestaProvider.URI_SEZNAM, null)

    suspend fun mestoCislo2(): String = dotaz(
        ContentUris.withAppendedId(MestaProvider.URI_SEZNAM, 2),
        arrayOf(MestaProvider.COL_ID, MestaProvider.COL_NAZEV) // jen dva sloupce
    )

    suspend fun neznamaCesta(): String =
        dotaz(Uri.parse("content://${MestaProvider.AUTORITA}/neexistuje"), null)

    // ContentResolver se nesmí volat z hlavního vlákna (provider sahá do databáze)
    private suspend fun dotaz(uri: Uri, projection: Array<String>?): String =
        withContext(ioDispatcher) {
            try {
                val typ = context.contentResolver.getType(uri)
                val radky = context.contentResolver
                    .query(uri, projection, null, null, null)
                    ?.use { it.naText() }
                    ?: "(provider vratil null)"
                "typ: $typ\n$radky"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "${e::class.simpleName}: ${e.message}"
            }
        }
}

private fun Cursor.naText(): String {
    val vystup = StringBuilder()
    while (moveToNext()) {
        vystup.appendLine(
            columnNames.indices.joinToString(", ") { i -> "${columnNames[i]}=${getString(i)}" }
        )
    }
    return vystup.toString().ifBlank { "(zadne radky)" }
}