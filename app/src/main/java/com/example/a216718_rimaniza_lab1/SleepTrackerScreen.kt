package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SleepTrackerScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    val data = vm.sleep
    var sleepAt by remember(data.sleepStartMinutes) { mutableStateOf(formatClock(data.sleepStartMinutes)) }
    var wakeAt by remember(data.wakeMinutes) { mutableStateOf(formatClock(data.wakeMinutes)) }
    var confirm by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var error by remember { mutableStateOf("") }
    var success by remember { mutableStateOf("") }
    TrackerConfirmation(confirm, onDismiss = { confirm = null }, onConfirm = {
        confirm?.second?.invoke(); confirm = null; success = "Save requested. Check the updated duration below."
    })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Sleep Tracker 🌙", onBack)
        Text("Set your bedtime and wake-up time.", color = Muted)
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        if (success.isNotEmpty()) Text(success, color = DarkPink)
        TrackerCard("Sleep Tracker 🌙", LightPink) {
            Text("Use 24-hour time (HH:mm), e.g. 23:00 and 06:30.", fontSize = 12.sp)
            TextFieldCompact("Bedtime", sleepAt) { sleepAt = it }
            TextFieldCompact("Wake-up time", wakeAt) { wakeAt = it }
            Text("Saved sleep duration: ${formatDuration(data.sleepMinutes)}")
            Text("Sleep progress: ${data.sleepProgress}%")
            LinearProgressIndicator(progress = { data.sleepProgress / 100f }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                val start = parseClock(sleepAt); val end = parseClock(wakeAt)
                if (start == null || end == null || start == end) error = "Enter two different valid times in HH:mm format."
                else { error = ""; success = ""; confirm = "Save bedtime $sleepAt and wake-up $wakeAt?" to { vm.saveSleep(start, end) } }
            }, modifier = Modifier.fillMaxWidth()) { Text("Save Sleep") }
        }
    }
}
