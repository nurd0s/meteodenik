package cz.utb.meteodenik.data

import cz.utb.meteodenik.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Jediné místo, které ví, kam a jak se připojit k serveru. */
object Sit {

    private const val ZAKLADNI_URL = "https://api.open-meteo.com/"

    // ignoreUnknownKeys: pole z JSONu, která nemáme v DTO, se přeskočí
    private val json = Json { ignoreUnknownKeys = true }

    private val klient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .apply {
            // 13.2: cvičný klíč z BuildConfig (Open-Meteo ho nevyžaduje, hlavička se ignoruje)
            if (BuildConfig.METEO_API_KLIC.isNotBlank()) {
                addInterceptor { retez ->
                    retez.proceed(
                        retez.request().newBuilder()
                            .header("X-Api-Key", BuildConfig.METEO_API_KLIC)
                            .build()
                    )
                }
            }
            // log požadavků jen v debug sestavení (uvidíš ho v Logcatu)
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    }
                )
            }
        }
        .build()

    // lazy: klient se vytvoří až při prvním použití
    val meteoApi: MeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl(ZAKLADNI_URL)
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MeteoApi::class.java)
    }
}