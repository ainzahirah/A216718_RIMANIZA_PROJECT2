package com.example.a216718_rimaniza_lab1

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

// The selected city is sent to the public weather API. No private wellness data is sent.
enum class WeatherCity(val displayName: String, val latitude: Double, val longitude: Double) {
    BANGI("Bangi", 2.96, 101.79),
    KUALA_LUMPUR("Kuala Lumpur", 3.14, 101.69),
    PUTRAJAYA("Putrajaya", 2.93, 101.70)
}

data class WeatherResponse(val current: CurrentWeather? = null)
data class CurrentWeather(
    val time: String? = null,
    @SerializedName("temperature_2m") val temperature: Double? = null,
    @SerializedName("relative_humidity_2m") val humidity: Int? = null,
    @SerializedName("weather_code") val weatherCode: Int? = null,
    @SerializedName("wind_speed_10m") val wind: Double? = null
)

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "Asia/Kuala_Lumpur",
        @Query("temperature_unit") temperatureUnit: String = "celsius",
        @Query("wind_speed_unit") windUnit: String = "kmh"
    ): WeatherResponse
}

class WeatherRepository(private val api: WeatherApi = createWeatherApi()) {
    suspend fun getWeather(city: WeatherCity): CurrentWeather {
        val weather = api.getCurrentWeather(city.latitude, city.longitude).current
            ?: error("Weather response is missing current conditions.")
        require(weather.temperature?.isFinite() == true &&
            weather.humidity != null && weather.humidity in 0..100 && weather.weatherCode != null &&
            weather.wind?.isFinite() == true && !weather.time.isNullOrBlank()) {
            "Weather response is incomplete."
        }
        return weather
    }
}

private fun createWeatherApi(): WeatherApi = Retrofit.Builder()
    .baseUrl("https://api.open-meteo.com/")
    .client(OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build())
    .addConverterFactory(GsonConverterFactory.create())
    .build().create(WeatherApi::class.java)

fun weatherLabel(code: Int?): String = when (code) {
    0 -> "Clear sky"
    1, 2, 3 -> "Partly cloudy / cloudy"
    45, 48 -> "Fog"
    51, 53, 55, 56, 57 -> "Drizzle"
    61, 63, 65, 66, 67 -> "Rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95, 96, 99 -> "Thunderstorm"
    else -> "Unknown conditions"
}

fun activityWeatherSuggestion(code: Int?): String = when (code) {
    0, 1, 2, 3 -> "Consider your planned activity. Check local conditions before heading outside."
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99 ->
        "Rain or storms are forecast. Consider an indoor activity instead."
    else -> "Check current local conditions and choose an activity that suits you."
}
