package cz.utb.meteodenik.navigace

import kotlinx.serialization.Serializable

/** Úvodní obrazovka: seznam měst (bez argumentů). */
@Serializable
data object Seznam

@Serializable
data class Detail(val mestoId: Int)