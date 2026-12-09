package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplota: Double,
    val sirka: Double? = null,
    val delka: Double? = null
)

val UKAZKOVA_MESTA = listOf(
    Mesto(1, "Zlín", 21.4, sirka = 49.2242, delka = 17.6627),
    Mesto(2, "Brno", 23.1, sirka = 49.1951, delka = 16.6068),
    Mesto(3, "Ostrava", 19.8, sirka = 49.8209, delka = 18.2625)
)