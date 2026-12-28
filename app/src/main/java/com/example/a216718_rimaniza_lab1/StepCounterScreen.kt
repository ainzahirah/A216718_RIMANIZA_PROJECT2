package com.example.a216718_rimaniza_lab1

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.Locale

@Composable
internal fun StepCounterScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val owner = LocalLifecycleOwner.current
    var sensorReady by remember(sensor, owner, vm) { mutableStateOf(false) }
    var reading by remember(sensor, owner, vm) { mutableStateOf<MotionReading?>(null) }

    // One accelerometer listener supplies both the live readings and step count.
    // There is no second step-counter listener or activity-recognition permission.
    DisposableEffect(sensorManager, sensor, owner, vm) {
        var lastDisplayedMs: Long? = null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (!sensorReady || event.sensor.type != Sensor.TYPE_ACCELEROMETER || event.values.size < 3) return
                val sample = MotionReading(event.values[0], event.values[1], event.values[2])
                if (!sample.isFinite()) return
                val ms = event.timestamp / 1_000_000L
                vm.onMotionReading(sample, ms)
                // Limit UI refreshes but never skip a detector sample.
                val previousMs = lastDisplayedMs
                if (previousMs == null || ms < previousMs || ms - previousMs >= 100L) {
                    reading = sample
                    lastDisplayedMs = ms
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        fun register() {
            if (!sensorReady && sensor != null) {
                sensorReady = sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        fun unregister() {
            sensorManager.unregisterListener(listener)
            sensorReady = false
            lastDisplayedMs = null
            reading = null
            vm.pauseTracking()
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> unregister()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) register()
        onDispose {
            owner.lifecycle.removeObserver(observer)
            unregister()
        }
    }

    var goalText by remember(vm.activity.stepGoal) { mutableStateOf(vm.activity.stepGoal.toString()) }
    var confirmGoal by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val steps = vm.activity.steps
    val goal = vm.activity.stepGoal
    val percent = vm.activity.stepProgress
    if (confirmGoal) {
        AlertDialog(onDismissRequest = { confirmGoal = false },
            title = { Text("Confirm step goal") },
            text = { Text("Save your daily step goal as $goalText steps?") },
            confirmButton = { TextButton(onClick = {
                goalText.toIntOrNull()?.let(vm::saveStepGoal)
                confirmGoal = false
            }) { Text("Confirm") } },
            dismissButton = { TextButton(onClick = { confirmGoal = false }) { Text("Cancel") } })
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Step Tracker", style = MaterialTheme.typography.headlineMedium)
        }

        Card(colors = CardDefaults.cardColors(containerColor = LightPink),
            shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LIVE WALKING SESSION", style = MaterialTheme.typography.titleMedium, color = DarkPink)
                Icon(Icons.AutoMirrored.Filled.DirectionsRun, "Walking", Modifier.size(76.dp), tint = DeepBlue)
                Text("$steps", fontSize = 60.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("estimated steps", color = Muted)
                LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                Text("$percent% of $goal-step goal", color = Muted)
                Text("Estimated distance: ${"%.2f".format(steps * 0.7 / 1000.0)} km", color = Ink)
                Text("Estimate uses 0.70 m per step; not GPS distance.", fontSize = 11.sp, color = Muted)
                HorizontalDivider()
                Text("Motion Sensor (Accelerometer)", style = MaterialTheme.typography.titleSmall)
                if (sensor == null) {
                    Text("No accelerometer is available on this device.", color = MaterialTheme.colorScheme.error)
                } else if (!sensorReady) {
                    Text("Motion sensor unavailable. Reopen this page to try again.", color = MaterialTheme.colorScheme.error)
                } else {
                    Text(if (vm.trackingActive) "Tracking: ON" else "Tracking: PAUSED", color = DeepBlue)
                    reading?.let {
                        Text(String.format(Locale.US, "X: %.2f   Y: %.2f   Z: %.2f", it.x, it.y, it.z),
                            style = MaterialTheme.typography.bodySmall)
                        Text(String.format(Locale.US, "Magnitude: %.2f m/s²", it.magnitude),
                            style = MaterialTheme.typography.bodySmall, color = Muted)
                    } ?: Text("Waiting for sensor readings…", style = MaterialTheme.typography.bodySmall, color = Muted)
                    Button(onClick = { if (vm.trackingActive) vm.pauseTracking() else vm.startTracking() },
                        modifier = Modifier.fillMaxWidth()) {
                        Text(if (vm.trackingActive) "Pause Tracking" else "Start / Resume Tracking")
                    }
                }
                OutlinedButton(onClick = vm::resetTracking, modifier = Modifier.fillMaxWidth()) {
                    Text("Reset Session")
                }
                Text("Distinct movements are counted as estimated steps. Tilting works for emulator testing; this is not a precise pedometer.",
                    fontSize = 12.sp, color = Muted)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = LightBlue), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Set Step Goal", style = MaterialTheme.typography.titleMedium)
                NumberField("Target steps", goalText) { goalText = it }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    val value = goalText.toIntOrNull()
                    if (value == null || value <= 0) error = "Enter a goal greater than zero."
                    else { error = ""; confirmGoal = true }
                }, modifier = Modifier.fillMaxWidth()) { Text("Save Goal") }
            }
        }
        Text("Tracking pauses when you leave this page. Your estimated steps and step goal are saved in Room and retained after restart.",
            fontSize = 12.sp, color = Muted)
    }
}
