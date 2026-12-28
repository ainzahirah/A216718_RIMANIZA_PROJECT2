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
internal fun WaterTrackerScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    val data = vm.water
    var waterGoal by remember(data.waterGoal) { mutableStateOf(data.waterGoal.toString()) }
    var confirm by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var error by remember { mutableStateOf("") }
    var success by remember { mutableStateOf("") }
    TrackerConfirmation(confirm, onDismiss = { confirm = null }, onConfirm = {
        confirm?.second?.invoke(); confirm = null; success = "Save requested. Check the updated values below."
    })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Water Tracker 💧", onBack)
        Text("Track your daily water intake.", color = Muted)
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        if (success.isNotEmpty()) Text(success, color = DarkPink)
        TrackerCard("Daily Water Tracker 💧", LightBlue) {
            Text("Water count: ${data.waterGlasses} / ${data.waterGoal} glasses")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.removeWater() }, enabled = data.waterGlasses > 0, modifier = Modifier.weight(1f)) { Text("-1 Water") }
                Button(onClick = { vm.addWater() }, modifier = Modifier.weight(1f)) { Text("+1 Water") }
            }
            OutlinedButton(onClick = {
                error = ""; success = ""; confirm = "Reset water count to 0?" to { vm.resetWater() }
            }, modifier = Modifier.fillMaxWidth()) { Text("Reset Water") }
            NumberField("Daily glass goal", waterGoal) { waterGoal = it }
            Button(onClick = {
                val goal = waterGoal.toIntOrNull()
                if (goal == null || goal <= 0) error = "Enter a water goal greater than 0."
                else { error = ""; success = ""; confirm = "Save daily water goal as $goal glasses?" to { vm.saveWaterGoal(goal) } }
            }, modifier = Modifier.fillMaxWidth()) { Text("Save Water Goal") }
            Text("Water progress: ${data.waterProgress}%")
            LinearProgressIndicator(progress = { data.waterProgress / 100f }, modifier = Modifier.fillMaxWidth())
        }
    }
}
