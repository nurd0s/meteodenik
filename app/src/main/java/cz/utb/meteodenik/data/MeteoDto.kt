package cz.utb.meteodenik.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Celá odpověď serveru. Modelujeme jen pole, která opravdu potřebujeme. */
@Serializable
data class MeteoOdpovedDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val current: AktualniDto,
)

/** Blok "current" z odpovědi. @SerialName spojí český název s názvem v JSONu. */
@Serializable
data class AktualniDto(
    val time: String,
    @SerialName("temperature_2m") val teplota: Double,
    @SerialName("relative_humidity_2m") val vlhkost: Int,
    @SerialName("wind_speed_10m") val vitr: Double,
    @SerialName("weather_code") val kodPocasi: Int,
)