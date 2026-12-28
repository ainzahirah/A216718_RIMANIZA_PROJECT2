package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun HomeScreen(data: WellnessData, displayName: String, openWater: () -> Unit, openSleep: () -> Unit, openMood: () -> Unit, openProfile: () -> Unit, openSteps: () -> Unit, openReminders: () -> Unit, openTips: () -> Unit, openWeather: () -> Unit, openCommunity: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("WellNest • Project 2", style = MaterialTheme.typography.labelLarge, color = DarkPink)
                Text("Hello,", style = MaterialTheme.typography.bodyLarge, color = Muted)
                Text("$displayName ✨", style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.size(48.dp).clip(CircleShape).background(Blue).clickable(onClick = openProfile), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, "Open profile", tint = Color(0xFF4E7898))
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Your Well-Being", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = DeepBlue), elevation = CardDefaults.cardElevation(4.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("WELLNESS SCORE", color = Color.White, fontSize = 13.sp)
                Text("${data.wellnessScore}", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                Text("Progress against your tracker goals", color = Color.White, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Your Wellness", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WellnessCard("Sleep", formatDuration(data.sleepMinutes), Icons.Default.Bedtime,
                "Update rest", openSleep, Modifier.weight(1f))
            WellnessCard("Water", "${data.waterGlasses} / ${data.waterGoal}", Icons.Default.LocalDrink,
                "Update intake", openWater, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WellnessCard("Activity", "${data.steps} steps", Icons.AutoMirrored.Filled.DirectionsRun,
                "Open sensors", openSteps, Modifier.weight(1f))
            WellnessCard("Mood", data.mood, Icons.Default.Mood,
                "Update mood", openMood, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("Connected Wellness", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WellnessCard("Activity Weather", "Live data", Icons.Default.Cloud,
                "Plan outdoor activity", openWeather, Modifier.weight(1f))
            WellnessCard("Community", "Check-ins", Icons.Default.Groups,
                "Share a small win", openCommunity, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = LightPink), shape = MaterialTheme.shapes.medium) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("💗", fontSize = 26.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Daily Reminder", style = MaterialTheme.typography.titleMedium, color = DarkPink)
                    Text("Set your daily wellness reminders.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = openReminders,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Manage Reminders", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Button(onClick = openTips, modifier = Modifier.fillMaxWidth()) { Text("Health Recommendations") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WellnessCard(
    title: String,
    value: String,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (LocalWellNestDark.current) MaterialTheme.colorScheme.surfaceVariant else when (title) {
        "Sleep" -> Color(0xFFF1EDFA)
        "Water", "Activity Weather" -> Color(0xFFEAF3FA)
        "Activity" -> Color(0xFFEAF5EF)
        else -> Color(0xFFFCE9F0)
    }
    val accentColor = if (LocalWellNestDark.current) MaterialTheme.colorScheme.primary else when (title) {
        "Sleep" -> Color(0xFF8270B4)
        "Water", "Activity Weather" -> Color(0xFF4E7898)
        "Activity" -> Color(0xFF55866B)
        else -> DarkPink
    }
    Card(onClick = onClick, modifier = modifier,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.17f))) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = accentColor)
            }
            Text(title, style = MaterialTheme.typography.labelMedium, color = Muted)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
            Text(description, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}
