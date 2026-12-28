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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
internal fun ProfileScreen(vm: WellnessViewModel, wellness: WellnessData, accountEmail: String, onSignOut: () -> Unit, onBack: () -> Unit) {
    val profile = vm.profile
    var showSignOut by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var draftName by remember(profile.name) { mutableStateOf(profile.name) }
    var draftActivity by remember(profile.activityLevel) { mutableStateOf(profile.activityLevel) }
    var draftAbout by remember(profile.about) { mutableStateOf(profile.about) }
    var showConfirm by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    if (showSignOut) {
        AlertDialog(onDismissRequest = { showSignOut = false },
            title = { Text("Log out of WellNest?") },
            text = { Text("Your saved wellness records will remain on this device for your account.") },
            confirmButton = { TextButton(onClick = onSignOut) { Text("Log out") } },
            dismissButton = { TextButton(onClick = { showSignOut = false }) { Text("Cancel") } })
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            icon = { Icon(Icons.Default.VerifiedUser, null, tint = DarkPink) },
            title = { Text("Confirm profile changes") },
            text = { Text("Save name: ${draftName.trim()}\nActivity level: $draftActivity\nAbout: ${draftAbout.trim().ifBlank { "Not added" }}?") },
            confirmButton = {
                TextButton(onClick = {
                    vm.saveProfile(draftName.trim(), draftActivity, draftAbout.trim())
                    showConfirm = false
                    editing = false
                    message = "Profile save requested."
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancel") } }
        )
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("My Profile", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f), color = Ink)
            Icon(Icons.Default.FavoriteBorder, null, tint = DarkPink)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Dark Mode", Modifier.weight(1f))
            Switch(checked = vm.darkMode, onCheckedChange = vm::changeTheme)
        }
        Box(Modifier.fillMaxWidth().height(175.dp).background(
            Brush.linearGradient(listOf(LightPink, Blue, LightBlue)))) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(82.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, "Profile avatar", modifier = Modifier.size(48.dp), tint = DarkPink)
                }
                Spacer(Modifier.height(10.dp))
                Text(profile.name, style = MaterialTheme.typography.titleMedium, color = Ink)
            }
        }
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Card(shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(3.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleLarge)
                            Text("WellNest Member", color = Muted, style = MaterialTheme.typography.bodyMedium)
                            Text(accountEmail, style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        FilledTonalIconButton(onClick = {
                            if (editing) {
                                editing = false
                                draftName = profile.name
                                draftActivity = profile.activityLevel
                                draftAbout = profile.about
                            } else editing = true
                        }) { Icon(if (editing) Icons.Default.Close else Icons.Default.Edit, "Edit profile") }
                    }
                    HorizontalDivider(color = LightPink)
                    Text("Personal Information", style = MaterialTheme.typography.titleMedium)
                    if (editing) {
                        OutlinedTextField(draftName, { draftName = it }, label = { Text("Display name") },
                            singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(draftAbout, { draftAbout = it }, label = { Text("About me (optional)") },
                            maxLines = 3, modifier = Modifier.fillMaxWidth())
                    } else {
                        Text("Name: ${profile.name}")
                        Text("About: ${profile.about.ifBlank { "Add a short introduction about yourself" }}", color = Muted)
                    }
                    Text("Activity Level", style = MaterialTheme.typography.titleMedium)
                    Text("Choose the level that best describes your usual routine.",
                        style = MaterialTheme.typography.bodySmall, color = Muted)
                    val levels = listOf("Relaxed", "Light", "Moderate", "Active")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(levels) { level ->
                            FilterChip(
                                selected = (if (editing) draftActivity else profile.activityLevel) == level,
                                onClick = { if (editing) draftActivity = level },
                                label = { Text(level) },
                                leadingIcon = if ((if (editing) draftActivity else profile.activityLevel) == level)
                                    ({ Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }) else null
                            )
                        }
                    }
                    if (editing) {
                        Button(onClick = { if (draftName.isNotBlank()) showConfirm = true },
                            enabled = draftName.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Save, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Profile")
                        }
                    }
                    if (message.isNotBlank()) Text(message, color = DarkPink, style = MaterialTheme.typography.bodySmall)
                }
            }
            OutlinedButton(onClick = { showSignOut = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ExitToApp, null)
                Spacer(Modifier.width(8.dp))
                Text("Log Out")
            }
            Text("My Wellness Snapshot", style = MaterialTheme.typography.titleLarge)
            Card(colors = CardDefaults.cardColors(containerColor = LightBlue), shape = MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Today's progress", style = MaterialTheme.typography.titleMedium)
                    ProfileProgress("Water", "${wellness.waterGlasses} / ${wellness.waterGoal} glasses", wellness.waterProgress)
                    ProfileProgress("Activity", "${wellness.steps} / ${wellness.stepGoal} steps", wellness.stepProgress)
                    ProfileProgress("Sleep", formatDuration(wellness.sleepMinutes), wellness.sleepProgress)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = LightPink), shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Spa, null, tint = DarkPink)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("A little reminder", style = MaterialTheme.typography.titleMedium)
                        Text("Small steps matter. Take care of yourself today!", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

        }
    }
}

@Composable
private fun ProfileProgress(title: String, detail: String, progress: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
    }
    LinearProgressIndicator(progress = { progress.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth())
}

