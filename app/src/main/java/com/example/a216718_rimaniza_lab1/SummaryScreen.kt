package com.example.a216718_rimaniza_lab1

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a216718_rimaniza_lab1.ui.theme.WellNestTheme


@Composable
internal fun SummaryScreen(data: WellnessData, records: List<WaterRecord>, onSaveHistory: () -> Unit, openHistory: () -> Unit) {
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Wellness Summary", style = MaterialTheme.typography.headlineMedium)
        Text("Your information is stored in Room and shared through ViewModel.", style = MaterialTheme.typography.bodyMedium)
        SummaryMetric("Wellness Score", "${data.wellnessScore}/100", data.wellnessScore, LightBlue)
        SummaryMetric("Sleep", "${formatDuration(data.sleepMinutes)} • ${data.sleepProgress}% of 8h reference", data.sleepProgress, LightPink)
        SummaryMetric("Water", "${data.waterGlasses} / ${data.waterGoal} glasses • ${data.waterProgress}%", data.waterProgress, LightBlue)
        SummaryMetric("Activity", "${data.steps} / ${data.stepGoal} steps • ${data.stepProgress}%", data.stepProgress, LightPink)
        Card(colors = CardDefaults.cardColors(containerColor = LightBlue)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Mood", style = MaterialTheme.typography.titleMedium)
                Text(data.mood)
            }
        }
        Button(onClick = { onSaveHistory(); saved = true }, modifier = Modifier.fillMaxWidth()) { Text("Save Wellness Snapshot") }
        if (saved) Text("Snapshot save requested. Open history to verify.")
        OutlinedButton(onClick = openHistory, modifier = Modifier.fillMaxWidth()) { Text("View Wellness History") }
        Text("Water Intake Records", style = MaterialTheme.typography.titleLarge)
        if (records.isEmpty()) Text("No water records yet. Add water in the Water Tracker.")
        records.forEach { record ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = LightBlue)) {
                Text("Record #${record.number} • ${record.glasses} glass\n${record.date ?: "Date unavailable"} ${record.time ?: ""}", Modifier.padding(12.dp))
            }
        }
        Text("Demo score = average of sleep, water and step progress (each capped at 100%). It is not a medical assessment.", fontSize = 12.sp, color = Muted)
    }
}

@Composable
private fun SummaryMetric(title: String, detail: String, progress: Int, color: Color) {
    Card(colors = CardDefaults.cardColors(containerColor = color), shape = MaterialTheme.shapes.medium) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
        }
    }
}

internal fun formatDuration(minutes: Int) = "${minutes / 60}h ${minutes % 60}m"
internal fun formatClock(minutes: Int) = "%02d:%02d".format(minutes / 60, minutes % 60)
internal fun parseClock(value: String): Int? {
    val parts = value.trim().split(":")
    if (parts.size != 2 || parts[0].length !in 1..2 || parts[1].length != 2) return null
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}
