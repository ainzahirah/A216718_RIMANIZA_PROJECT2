package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
internal fun WeatherScreen(vm: Project2ViewModel, onBack: () -> Unit, openActivity: () -> Unit) {
    val state = vm.weatherUi
    LaunchedEffect(vm) { vm.loadWeather() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Activity Weather", onBack)
        Text("Check current weather before planning an outdoor wellness activity.", color = Muted)
        TrackerCard("Choose a city", LightPink) {
            WeatherCity.entries.forEach { city ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = state.city == city, onClick = { vm.loadWeather(city) })
                    Text(city.displayName)
                }
            }
            Button(onClick = { vm.loadWeather() }, modifier = Modifier.fillMaxWidth(),
                enabled = !state.loading) { Text("Refresh live weather") }
        }
        if (state.loading) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Text("Fetching Open-Meteo data…")
            }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.weather?.let { weather ->
            TrackerCard(state.city.displayName, LightBlue) {
                Text(String.format(Locale.US, "%.1f °C", weather.temperature), style = MaterialTheme.typography.displaySmall)
                Text(weatherLabel(weather.weatherCode), style = MaterialTheme.typography.titleLarge)
                Text("Humidity: ${weather.humidity}%")
                Text(String.format(Locale.US, "Wind: %.1f km/h", weather.wind))
                Text("Model time (MYT): ${weather.time?.replace('T', ' ')}", color = Muted)
            }
            TrackerCard("Plan your movement", LightPink) {
                Text(activityWeatherSuggestion(weather.weatherCode))
                Text("Weather data are model estimates, not safety alerts. Follow local warnings.", color = Muted)
                Button(onClick = openActivity, modifier = Modifier.fillMaxWidth()) { Text("Open Activity Tracker") }
            }
        }
        Text("Weather data: Open-Meteo (https://open-meteo.com/). City selection is not GPS tracking.",
            style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}
