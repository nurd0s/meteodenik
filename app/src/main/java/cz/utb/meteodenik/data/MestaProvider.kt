package cz.utb.meteodenik.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cz.utb.meteodenik.data.db.MestoDao
import cz.utb.meteodenik.data.db.MestoEntita
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Provider vzniká dřív než Application.onCreate(), proto ho Hilt nemůže vstříknout.
 * Přes EntryPoint si DAO vyžádáme ručně, až když ho poprvé potřebujeme.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface MestaProviderEntryPoint {
    fun mestoDao(): MestoDao
}

class MestaProvider : ContentProvider() {

    private val dao: MestoDao by lazy {
        EntryPointAccessors.fromApplication(
            requireNotNull(context).applicationContext,
            MestaProviderEntryPoint::class.java
        ).mestoDao()
    }

    private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(AUTORITA, "mesta", KOD_SEZNAM)   // content://.../mesta
        addURI(AUTORITA, "mesta/#", KOD_JEDNO)  // content://.../mesta/2
    }

    override fun onCreate(): Boolean = true // nic těžkého se tu nedělá

    override fun getType(uri: Uri): String = when (matcher.match(uri)) {
        KOD_SEZNAM -> TYP_SEZNAM
        KOD_JEDNO -> TYP_JEDNO
        else -> throw IllegalArgumentException("Neznama URI: $uri")
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        // selection a sortOrder se ignorují: zdroj je malý a řazený podle id
        val sloupce: Array<String> = projection?.let { arrayOf(*it) } ?: VSECHNY_SLOUPCE
        val kurzor = MatrixCursor(sloupce)

        when (matcher.match(uri)) {
            KOD_SEZNAM -> dao.vsechnaBlokujici().forEach { kurzor.addRow(radek(it, sloupce)) }
            KOD_JEDNO -> dao.jedenBlokujici(ContentUris.parseId(uri).toInt())
                ?.let { kurzor.addRow(radek(it, sloupce)) }
            else -> throw IllegalArgumentException("Neznama URI: $uri")
        }

        // klient se přihlásí k odběru změn této URI
        kurzor.setNotificationUri(requireNotNull(context).contentResolver, uri)
        return kurzor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (matcher.match(uri) != KOD_SEZNAM) {
            throw IllegalArgumentException("Insert je mozny jen na /mesta, ne na: $uri")
        }
        val hodnoty = requireNotNull(values) { "Chybi hodnoty" }
        val nazev = hodnoty.getAsString(COL_NAZEV)?.trim()
        require(!nazev.isNullOrBlank()) { "Chybi sloupec $COL_NAZEV" }
        require(nazev.length <= MAX_DELKA_NAZVU) { "Nazev je delsi nez $MAX_DELKA_NAZVU znaku" }

        // audit 13.1 (bod 10): souřadnice musí existovat a mít smysluplný rozsah
        val sirka = hodnoty.getAsDouble(COL_SIRKA)
            ?: throw IllegalArgumentException("Chybi sloupec $COL_SIRKA")
        val delka = hodnoty.getAsDouble(COL_DELKA)
            ?: throw IllegalArgumentException("Chybi sloupec $COL_DELKA")
        require(sirka in -90.0..90.0) { "Sirka musi byt v rozsahu -90 az 90" }
        require(delka in -180.0..180.0) { "Delka musi byt v rozsahu -180 az 180" }

        val id = dao.vlozBlokujici(
            MestoEntita(
                nazev = nazev,
                sirka = sirka,
                delka = delka
            )
        )
        if (id == -1L) return null // duplicitní název, nic se nevložilo

        notifikuj(URI_SEZNAM)
        return ContentUris.withAppendedId(URI_SEZNAM, id)
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        when (matcher.match(uri)) {
            KOD_JEDNO -> {
                val pocet = dao.smazBlokujici(ContentUris.parseId(uri).toInt())
                if (pocet > 0) {
                    notifikuj(uri)
                    notifikuj(URI_SEZNAM)
                }
                pocet
            }
            KOD_SEZNAM -> throw UnsupportedOperationException("Hromadne mazani vsech mest neni povoleno")
            else -> throw IllegalArgumentException("Neznama URI: $uri")
        }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        // Úmyslně nepodporováno: název města je unikátní klíč a města se mění jen
        // uvnitř aplikace. Povolit update zvenčí by znamenalo hlídat unikátnost
        // a souřadnice, a nikdo to nepotřebuje (nejmenší nutná oprávnění).
        throw UnsupportedOperationException("update neni podporovan")
    }

    private fun notifikuj(uri: Uri) {
        requireNotNull(context).contentResolver.notifyChange(uri, null)
    }

    private fun radek(mesto: MestoEntita, sloupce: Array<String>): Array<Any?> =
        Array<Any?>(sloupce.size) { i ->
            when (sloupce[i]) {
                COL_ID -> mesto.id
                COL_NAZEV -> mesto.nazev
                COL_SIRKA -> mesto.sirka
                COL_DELKA -> mesto.delka
                else -> throw IllegalArgumentException("Neznamy sloupec: ${sloupce[i]}")
            }
        }

    companion object {
        const val AUTORITA = "cz.utb.meteodenik.provider"
        val URI_SEZNAM: Uri = Uri.parse("content://$AUTORITA/mesta")

        const val COL_ID = "_id"
        const val COL_NAZEV = "nazev"
        const val COL_SIRKA = "sirka"
        const val COL_DELKA = "delka"
        val VSECHNY_SLOUPCE = arrayOf(COL_ID, COL_NAZEV, COL_SIRKA, COL_DELKA)

        const val TYP_SEZNAM = "vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto"
        const val TYP_JEDNO = "vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto"

        private const val MAX_DELKA_NAZVU = 100
        private const val KOD_SEZNAM = 1
        private const val KOD_JEDNO = 2
    }
}