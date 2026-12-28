package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun CommunityScreen(vm: Project2ViewModel, wellnessVm: WellnessViewModel, onBack: () -> Unit) {
    val state = vm.communityUi
    val achievements = buildCommunityAchievements(wellnessVm.recommendationState)
    var showComposer by rememberSaveable { mutableStateOf(false) }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var nickname by rememberSaveable { mutableStateOf("") }
    var pendingDraft by remember { mutableStateOf<CommunityPostDraft?>(null) }
    var pendingRemoval by remember { mutableStateOf<CommunityEntry?>(null) }
    val selected = achievements.firstOrNull { it.category.key == selectedKey }
    val draft = selected?.toDraft(nickname)
    val validName = validCommunityName(communityDisplayName(nickname))
    val ready = !state.loading && state.error == null && state.feed != null &&
        state.feed?.fromCache == false && state.feed?.pendingWrites == false && !state.writing

    DisposableEffect(vm) {
        vm.connectCommunity()
        onDispose { vm.disconnectCommunity() }
    }

    pendingDraft?.let { post ->
        val stillAvailable = achievements.any {
            it.category == post.category && it.available && it.score == post.score
        }
        AlertDialog(
            onDismissRequest = { pendingDraft = null },
            title = { Text("Share this achievement?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Visible to other community users:")
                    Text(post.displayName, style = MaterialTheme.typography.titleSmall)
                    Text(post.category.title, style = MaterialTheme.typography.titleMedium)
                    Text(post.category.description)
                    post.score?.let { Text("Wellness progress score: $it/100") }
                    Text("Sharing again updates your previous post in this category. Your private tracker records stay on this device.", style = MaterialTheme.typography.bodySmall)
                    if (!stillAvailable) Text("Your records changed. Close this preview and review your selection.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(enabled = ready && stillAvailable, onClick = {
                    vm.publish(post)
                    pendingDraft = null
                    showComposer = false
                    selectedKey = null
                }) { Text("Share") }
            },
            dismissButton = { TextButton(onClick = { pendingDraft = null }) { Text("Cancel") } }
        )
    }

    pendingRemoval?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text("Remove achievement?") },
            text = { Text("Remove your shared achievement from the community? Your wellness records will not be deleted.") },
            confirmButton = {
                TextButton(enabled = ready && entry.isMine, onClick = {
                    vm.removePost(entry)
                    pendingRemoval = null
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { pendingRemoval = null }) { Text("Cancel") } }
        )
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Wellness Community", onBack)
        Text("Celebrate small wellness achievements together.", color = Muted)
        Button(onClick = { showComposer = !showComposer }, enabled = !state.writing,
            modifier = Modifier.fillMaxWidth()) {
            Icon(if (showComposer) Icons.Default.Close else Icons.Default.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (showComposer) "Close" else "Share an achievement")
        }

        // Sharing options appear only when the user chooses to compose a post.
        if (showComposer) {
            TrackerCard("Share an achievement", LightPink) {
                Text("Choose an achievement from your saved wellness records.", style = MaterialTheme.typography.bodySmall, color = Muted)
                achievements.forEach { item ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedKey == item.category.key,
                            onClick = { selectedKey = item.category.key },
                            enabled = item.available && !state.writing
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AchievementIcon(item.category)
                                Spacer(Modifier.width(8.dp))
                                Text(item.category.title, style = MaterialTheme.typography.titleSmall)
                            }
                            Text(item.localDetail, style = MaterialTheme.typography.bodySmall, color = Muted)
                            Text(if (item.available) "Ready to share" else when (item.category) {
                                CommunityCategory.WATER, CommunityCategory.ACTIVITY -> "Reach your personal goal first"
                                else -> "More saved records needed"
                            }, style = MaterialTheme.typography.labelSmall,
                                color = if (item.available) DarkPink else Muted)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { if (it.length <= MAX_COMMUNITY_NAME_LENGTH) nickname = it },
                    label = { Text("Community nickname (optional)") },
                    placeholder = { Text(DEFAULT_COMMUNITY_NAME) },
                    supportingText = { Text("Use letters, numbers, spaces, _ or -; leave blank to stay unnamed.") },
                    singleLine = true, isError = !validName,
                    enabled = !state.writing,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { pendingDraft = draft }, enabled = ready && draft != null,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("Preview & Share")
                }
                Text("Only your chosen achievement is shared.", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }

        Text("Community feed", style = MaterialTheme.typography.titleLarge)
        if (state.loading) {
            CircularProgressIndicator(Modifier.size(24.dp))
            Text("Loading achievements…", color = Muted)
        }
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = vm::connectCommunity, enabled = !state.writing) { Text("Try again") }
        }
        state.message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Muted) }
        state.feed?.let { feed ->
            if (feed.fromCache && !state.loading) {
                Text("You're offline or connecting. Showing saved posts.", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            if (feed.entries.isEmpty()) Text("No shared achievements yet.", color = Muted)
            feed.entries.forEach { entry ->
                key(entry.postId) {
                    AchievementPost(entry, canRemove = ready && entry.isMine, onRemove = { pendingRemoval = entry })
                }
            }
        }
    }
}

@Composable
private fun AchievementIcon(category: CommunityCategory) {
    val icon = when (category) {
        CommunityCategory.WATER -> Icons.Default.WaterDrop
        CommunityCategory.ACTIVITY -> Icons.Default.DirectionsWalk
        CommunityCategory.SLEEP -> Icons.Default.Bedtime
        CommunityCategory.WELLNESS -> Icons.Default.Favorite
    }
    Icon(icon, contentDescription = null, tint = DarkPink, modifier = Modifier.size(20.dp))
}

@Composable
private fun AchievementPost(entry: CommunityEntry, canRemove: Boolean, onRemove: () -> Unit) {
    TrackerCard(entry.displayName,
        if (entry.category == CommunityCategory.WATER || entry.category == CommunityCategory.ACTIVITY) LightBlue else LightPink) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AchievementIcon(entry.category)
            Spacer(Modifier.width(8.dp))
            Text(entry.category.title, style = MaterialTheme.typography.titleMedium)
        }
        Text(entry.category.description)
        entry.score?.let {
            Text("$it/100", style = MaterialTheme.typography.headlineSmall, color = DarkPink)
            Text("App progress score, not a medical assessment.", style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        entry.createdAt?.let {
            Text("Shared " + SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(it)),
                style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        // Personal ownership control inside the ordinary feed, never for another user's post.
        if (entry.isMine) {
            TextButton(onClick = onRemove, enabled = canRemove) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Remove my post")
            }
        }
    }
}
