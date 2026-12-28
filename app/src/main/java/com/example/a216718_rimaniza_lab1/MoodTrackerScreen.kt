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
internal fun MoodTrackerScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    val data = vm.moodData
    var mood by remember(data.mood) { mutableStateOf(data.mood) }
    var confirm by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var success by remember { mutableStateOf("") }
    TrackerConfirmation(confirm, onDismiss = { confirm = null }, onConfirm = {
        confirm?.second?.invoke(); confirm = null; success = "Save requested. Check the current saved mood below."
    })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Mood Tracker 💗", onBack)
        Text("Choose how you are feeling today.", color = Muted)
        if (success.isNotEmpty()) Text(success, color = DarkPink)
        TrackerCard("Mood Tracker 💗", LightPink) {
            Text("Current saved mood: ${data.mood}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Happy", "Okay", "Sad").forEach { option ->
                    FilterChip(selected = mood == option, onClick = { mood = option }, label = { Text(option) })
                }
            }
            Button(onClick = { success = ""; confirm = "Save your mood as $mood?" to { vm.saveMood(mood) } }, modifier = Modifier.fillMaxWidth()) {
                Text("Save Mood")
            }
        }
    }
}
