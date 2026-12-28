package com.example.a216718_rimaniza_lab1

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withTimeout

data class WeatherUi(
    val city: WeatherCity = WeatherCity.BANGI,
    val loading: Boolean = false,
    val weather: CurrentWeather? = null,
    val error: String? = null
)

data class CommunityUi(
    val loading: Boolean = true,
    val feed: CommunityFeed? = null,
    val error: String? = null,
    val writing: Boolean = false,
    val message: String? = null
)

class Project2ViewModel(application: Application, accountId: String) : AndroidViewModel(application) {
    private val weatherRepository = WeatherRepository()
    private val communityRepository = CommunityRepository(application, accountId)
    private var weatherJob: Job? = null
    private var communityJob: Job? = null

    var weatherUi by mutableStateOf(WeatherUi())
        private set
    var communityUi by mutableStateOf(CommunityUi())
        private set

    fun loadWeather(city: WeatherCity = weatherUi.city) {
        weatherJob?.cancel()
        weatherUi = WeatherUi(city = city, loading = true)
        weatherJob = viewModelScope.launch {
            try {
                weatherUi = WeatherUi(city, weather = weatherRepository.getWeather(city))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                weatherUi = WeatherUi(city, error = "Could not load current weather. Check your Internet connection and try again.")
            }
        }
    }

    fun connectCommunity() {
        communityJob?.cancel()
        communityUi = communityUi.copy(loading = true, feed = null, error = null)
        communityJob = viewModelScope.launch {
            try {
                communityRepository.observeFeed().collect { feed ->
                    communityUi = communityUi.copy(loading = false, feed = feed, error = null)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                communityUi = communityUi.copy(loading = false, error =
                    "Unable to load community posts. Please try again.")
            }
        }
    }

    fun disconnectCommunity() {
        communityJob?.cancel()
        communityJob = null
    }

    fun publish(draft: CommunityPostDraft) = writeCommunity("Achievement shared.") {
        communityRepository.publish(draft)
    }

    fun removePost(entry: CommunityEntry) = writeCommunity("Achievement removed.") {
        communityRepository.removeOwnPost(entry)
    }

    private fun writeCommunity(success: String, operation: suspend () -> Unit) {
        if (communityUi.writing) return
        communityUi = communityUi.copy(writing = true, message = "Please wait…")
        viewModelScope.launch {
            try {
                withTimeout(25000) { operation() }
                communityUi = communityUi.copy(writing = false, message = success)
            } catch (e: TimeoutCancellationException) {
                communityUi = communityUi.copy(writing = false, message =
                    "Change not confirmed yet. Check your connection.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                communityUi = communityUi.copy(writing = false, message = "Could not complete the request. Please try again.")
            }
        }
    }
}
