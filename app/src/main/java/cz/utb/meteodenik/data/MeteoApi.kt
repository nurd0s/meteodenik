package cz.utb.meteodenik.data

import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit podle tohoto rozhraní sám vytvoří kód, který volá server. */
interface MeteoApi {

    // suspend = volání běží v korutině a neblokuje hlavní vlákno
    @GET("v1/forecast")
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") veliciny: String =
            "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("timezone") casovePasmo: String = "auto",
    ): MeteoOdpovedDto
}