package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ReminderMonitor(vm: WellnessViewModel) {
    val owner = LocalContext.current as? LifecycleOwner
    var active by remember(owner) { mutableStateOf(owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) ?: true) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, _ -> active = owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) ?: true }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    var pending by remember { mutableStateOf<List<String>>(emptyList()) }
    val delivered = remember { mutableSetOf<String>() }
    LaunchedEffect(vm.reminders, active) {
        if (!active) return@LaunchedEffect
        while (true) {
            val now = Date()
            val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
            val time = SimpleDateFormat("HH:mm", Locale.US).format(now)
            vm.reminders.filter { it.enabled && it.time == time }.forEach {
                if (delivered.add("$day:${it.title}:${it.time}")) pending = pending + it.title
            }
            delay(1000)
        }
    }
    if (active && pending.isNotEmpty()) AlertDialog(
        onDismissRequest = { pending = pending.drop(1) },
        title = { Text("WellNest Reminder") },
        text = { Text("Time to ${pending.first().lowercase()}!") },
        confirmButton = { TextButton(onClick = { pending = pending.drop(1) }) { Text("OK") } }
    )
}

@Composable
internal fun ReminderScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Daily Reminders", onBack)
        Text("Set a time in 24-hour format (HH:mm). Reminders appear while WellNest is open in the foreground.")
        vm.reminders.forEachIndexed { index, item ->
            var time by remember(item) { mutableStateOf(item.time) }
            var enabled by remember(item) { mutableStateOf(item.enabled) }
            var message by remember { mutableStateOf("") }
            TrackerCard(item.title, LightPink) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable reminder", Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                OutlinedTextField(time, { time = it; message = "" }, label = { Text("Time (HH:mm)") }, singleLine = true)
                Button(onClick = {
                    val minutes = parseClock(time)
                    if (minutes == null) message = "Enter a valid time, e.g. 09:30."
                    else { vm.saveReminder(index, formatClock(minutes), enabled); message = "Reminder save requested." }
                }) { Text("Save Reminder") }
                if (message.isNotEmpty()) Text(message)
            }
        }
    }
}

@Composable
internal fun HistoryScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    val history by vm.history.collectAsState()
    LaunchedEffect(vm) { vm.refreshHistory() }
    var confirm by remember { mutableStateOf(false) }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Clear history?") }, text = { Text("All saved snapshots will be removed.") }, confirmButton = { TextButton(onClick = { vm.clearHistory(); confirm = false }) { Text("Clear") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Wellness History", onBack)
        Text("Saved snapshots are stored in Room and restored after restarting the app. Save a new snapshot from Summary whenever you want to record your progress.")
        val records = history
        if (records == null) {
            CircularProgressIndicator()
        } else {
            if (records.isEmpty()) Text("No snapshots yet.")
            records.forEach { record ->
                key(record.id) {
                    val data = record.values.toData()
                    val fallback = databaseStamp(record.timestamp)
                    val date = record.date ?: fallback.date
                    val time = record.time ?: fallback.time
                    TrackerCard("$date, $time", LightBlue) {
                        Text("Wellness score: ${data.wellnessScore}/100")
                        Text("Water: ${data.waterGlasses}/${data.waterGoal} glasses")
                        Text("Sleep: ${formatDuration(data.sleepMinutes)}")
                        Text("Activity: ${data.steps}/${data.stepGoal} steps")
                        Text("Mood: ${data.mood}")
                    }
                }
            }
            if (records.isNotEmpty()) OutlinedButton(onClick = { confirm = true }) { Text("Clear History") }
        }
    }
}

@Composable
internal fun RecommendationsScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    // recommendationState is Compose state populated by Room Flow, not a one-time snapshot.
    val state = vm.recommendationState
    val data = state.values.toData()
    val suggestions = buildRecommendations(state)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Health Recommendations", onBack)
        TrackerCard("Your current wellness summary", LightPink) {
            Text("Live • Updates automatically when saved records change",
                color = DarkPink, style = MaterialTheme.typography.labelMedium)
            if (state.sleep.date != null) {
                Text("App progress score: ${data.wellnessScore}/100",
                    style = MaterialTheme.typography.titleMedium)
            } else {
                Text("Record your sleep to include a logged duration in the app's progress score.")
            }
            Text("Based on your latest saved tracker values and goals, not a medical assessment.",
                style = MaterialTheme.typography.bodySmall, color = Muted)
            Text("Water and step totals follow the tracker counters until you reset them. Dates indicate latest saved updates.",
                style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        suggestions.forEachIndexed { index, item ->
            TrackerCard(item.title, if (index % 2 == 0) LightBlue else LightPink) {
                Text(item.measurement, style = MaterialTheme.typography.titleMedium)
                Text(item.status, color = DarkPink, style = MaterialTheme.typography.labelLarge)
                item.progress?.let { progress ->
                    LinearProgressIndicator(progress = { progress.coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth())
                }
                item.recorded?.let {
                    Text("Last saved: $it (MYT)", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
                Text(item.suggestion)
            }
        }
        Text("These are general, rule-based wellness suggestions; they do not diagnose health conditions or replace professional advice.",
            color = Muted, style = MaterialTheme.typography.bodySmall)
    }
}
