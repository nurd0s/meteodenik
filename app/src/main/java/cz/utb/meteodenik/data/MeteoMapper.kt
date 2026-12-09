package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi

/** Převádí odpověď serveru (DTO) na model aplikace. */
fun MeteoOdpovedDto.toDomain(): MeteoZaznam = MeteoZaznam(
    teplotaC = current.teplota,
    vlhkostProcent = current.vlhkost,
    vitrKmH = current.vitr,
    casMereni = current.time.substringAfter('T'), // "2026-12-09T18:15" -> "18:15"
    stav = kodNaStav(current.kodPocasi),
)

/** WMO kódy počasí z dokumentace Open-Meteo, shrnuté do několika stavů. */
fun kodNaStav(kod: Int): StavPocasi = when (kod) {
    0 -> StavPocasi.JASNO
    1, 2 -> StavPocasi.POLOJASNO
    3 -> StavPocasi.ZATAZENO
    45, 48 -> StavPocasi.MLHA
    in 51..57 -> StavPocasi.MRHOLENI
    in 61..67 -> StavPocasi.DEST
    in 71..77 -> StavPocasi.SNIH
    in 80..86 -> StavPocasi.PREHANKY
    in 95..99 -> StavPocasi.BOURKA
    else -> StavPocasi.NEZNAME
}