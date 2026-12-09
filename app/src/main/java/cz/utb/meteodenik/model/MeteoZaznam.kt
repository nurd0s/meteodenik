package cz.utb.meteodenik.model

import androidx.annotation.StringRes
import cz.utb.meteodenik.R

/** Stav počasí v našich pojmech. Text bere ze strings.xml, takže se dá přeložit. */
enum class StavPocasi(@StringRes val popisId: Int) {
    JASNO(R.string.pocasi_jasno),
    POLOJASNO(R.string.pocasi_polojasno),
    ZATAZENO(R.string.pocasi_zatazeno),
    MLHA(R.string.pocasi_mlha),
    MRHOLENI(R.string.pocasi_mrholeni),
    DEST(R.string.pocasi_dest),
    SNIH(R.string.pocasi_snih),
    PREHANKY(R.string.pocasi_prehanky),
    BOURKA(R.string.pocasi_bourka),
    NEZNAME(R.string.pocasi_nezname),
}

/** Aktuální měření, které používá zbytek aplikace (ne DTO ze serveru). */
data class MeteoZaznam(
    val teplotaC: Double,
    val vlhkostProcent: Int,
    val vitrKmH: Double,
    val casMereni: String,
    val stav: StavPocasi,
)