package com.example.a216718_rimaniza_lab1

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WellnessViewModel(application: Application, accountId: String, initialName: String, email: String) : AndroidViewModel(application) {
    private val repository = WellnessRepository(WellNestDatabase.getDatabase(application), accountId, email)
    private val writes = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private var current by mutableStateOf(WellnessState(WellnessEntity(userId = accountId, userEmail = email), SleepEntity(userId = accountId, userEmail = email), MoodEntity(userId = accountId, userEmail = email), ActivityEntity(userId = accountId, userEmail = email), emptyList(), emptyList()))
    var ready by mutableStateOf(false)
        private set
    var databaseError by mutableStateOf<String?>(null)
        private set
    val savedWellness = repository.wellness.catch { error ->
        if (error is CancellationException) throw error
        databaseError = "Unable to load wellness records: ${error.message}"
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    fun dismissError() { databaseError = null }

    // Keep Room as the source of truth. Refreshing re-subscribes to the
    // observable query, which also reads the current rows on collection.
    private val historyRefresh = MutableStateFlow(0L)

    @OptIn(ExperimentalCoroutinesApi::class)
    val history: StateFlow<List<HistoryEntity>?> = historyRefresh
        .flatMapLatest {
            repository.history
                .catch { error ->
                    if (error is CancellationException) throw error
                    databaseError = "Unable to load history: ${error.message}"
                }
        }
        .stateIn<List<HistoryEntity>?>(viewModelScope, SharingStarted.Eagerly, null)

    fun refreshHistory() {
        historyRefresh.update { it + 1L }
    }

    init {
        viewModelScope.launch {
            try { repository.initialize(initialName) } catch (e: CancellationException) { throw e }
            catch (e: Exception) { databaseError = "Unable to open database: ${e.message}" }
            for (write in writes) {
                try { write() } catch (e: CancellationException) { throw e }
                catch (e: Exception) { databaseError = "Unable to save data: ${e.message}" }
            }
        }
        viewModelScope.launch { savedWellness.collect { rows ->
            rows.firstOrNull()?.let { current = it; ready = true }
        } }
        viewModelScope.launch { repository.waterRecords.catch { error ->
            if (error is CancellationException) throw error
            databaseError = "Unable to load water records: ${error.message}"
        }.collect { rows ->
            waterRecords = rows.map { WaterRecord(it.number, it.glasses, it.date, it.time) }
        } }
    }

    private fun write(action: suspend () -> Unit) { if (ready) writes.trySend(action) }
    private fun update(change: (WellnessEntity) -> WellnessEntity) = write { repository.update(change) }

    val recommendationState get() = current
    val wellness get() = current.values.toData()
    val sleep get() = wellness.sleep
    val water get() = wellness.water
    val activity get() = wellness.activity
    val moodData get() = wellness.moodData
    val profile get() = ProfileData(current.settings.name, current.settings.activityLevel, current.settings.about)
    val darkMode get() = current.settings.darkMode
    val reminders get() = current.reminders.map { DailyReminder(it.title, it.reminderTime, it.enabled) }
    var waterRecords by mutableStateOf<List<WaterRecord>>(emptyList())
        private set

    fun saveSleep(startMinutes: Int, endMinutes: Int) {
        if (startMinutes in 0..1439 && endMinutes in 0..1439 && startMinutes != endMinutes)
            write { repository.saveSleep(startMinutes, endMinutes) }
    }
    fun addWater() = write { repository.changeWater(1) }
    fun removeWater() = write { repository.changeWater(-1) }
    fun resetWater() = write { repository.resetWater() }
    fun saveWaterGoal(goal: Int) { if (goal > 0) update { it.copy(waterGoal = goal) } }

    var trackingActive by mutableStateOf(false)
        private set
    private val motionStepDetector = MotionStepDetector()
    fun startTracking() {
        if (!ready || trackingActive) return
        motionStepDetector.reset()
        trackingActive = true
    }

    fun pauseTracking() {
        trackingActive = false
        motionStepDetector.reset()
    }

    fun resetTracking() {
        pauseTracking()
        write { repository.updateActivity { it.copy(steps = 0) } }
    }

    internal fun onMotionReading(reading: MotionReading, elapsedMs: Long) {
        if (!trackingActive || !ready) return
        if (motionStepDetector.onReading(reading, elapsedMs)) {
            // Read-modify-write in the existing Room transaction. The same
            // activity row drives the tracker, summary, recommendations and history.
            write {
                repository.updateActivity {
                    it.copy(steps = (it.steps.toLong() + 1L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
                }
            }
        }
    }
    fun saveStepGoal(goal: Int) { if (goal > 0) write { repository.updateActivity { it.copy(stepGoal = goal) } } }
    fun saveMood(mood: String) { if (mood in listOf("Happy", "Okay", "Sad")) write { repository.saveMood(mood) } }
    fun saveProfile(name: String, activityLevel: String, about: String) {
        if (name.isNotBlank()) update { it.copy(name = name, activityLevel = activityLevel, about = about) }
    }
    fun changeTheme(enabled: Boolean) = update { it.copy(darkMode = enabled) }
    fun saveReminder(index: Int, time: String, enabled: Boolean) {
        val minutes = parseClock(time) ?: return
        if (index in 0..2) write { repository.saveReminder(index, formatClock(minutes), enabled) }
    }
    fun saveHistory() = write {
        repository.saveHistory()
        refreshHistory()
    }
    fun clearHistory() = write {
        repository.clearHistory()
        refreshHistory()
    }
}
