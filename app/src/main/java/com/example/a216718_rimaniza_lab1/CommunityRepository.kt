package com.example.a216718_rimaniza_lab1

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

data class CommunityEntry(
    val postId: String,
    val isMine: Boolean,
    val displayName: String,
    val category: CommunityCategory,
    val score: Int?,
    val createdAt: Long?
)

data class CommunityFeed(
    val entries: List<CommunityEntry>,
    val fromCache: Boolean,
    val pendingWrites: Boolean
)

class CommunityRepository(private val application: Application, private val accountId: String) {
    // Each Room account receives a distinct, locally bound community identity.
    // The Firebase project/config remains unchanged; a new app namespace avoids
    // reusing unverified identities from the earlier version.
    private val communityApp: FirebaseApp by lazy {
        val defaultApp = FirebaseApp.getApps(application).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME }
            ?: error("Firebase is not configured. Add app/google-services.json to enable Community.")
        val appName = "wellnest-community-feed-v2-$accountId"
        synchronized(CommunityRepository::class.java) {
            FirebaseApp.getApps(application).firstOrNull { it.name == appName }
                ?: FirebaseApp.initializeApp(application, defaultApp.options, appName)
        }
    }
    private val identityPrefs = application.getSharedPreferences("wellnest_community_identity_v2", 0)

    companion object {
        // Serialize identity binding even when two account ViewModels briefly overlap.
        private val identityMutex = Mutex()
    }

    private suspend fun requireActiveAccount() {
        val active = WellNestDatabase.getDatabase(application).accountDao().currentUser()
        check(active?.accountId == accountId) { "Community account has changed." }
    }

    // Only store the verified community UID locally, alongside the account.
    private suspend fun rememberFirebaseUid(uid: String) {
        requireActiveAccount()
        val updated = WellNestDatabase.getDatabase(application).accountDao()
            .saveFirebaseUid(accountId, uid)
        check(updated == 1) { "Community account no longer exists." }
    }

    private suspend fun userId(): String = identityMutex.withLock {
        requireActiveAccount()
        val auth = FirebaseAuth.getInstance(communityApp)
        val existing = auth.currentUser
        val boundUid = identityPrefs.getString("account:$accountId", null)
        if (existing != null && existing.isAnonymous && existing.uid == boundUid &&
            identityPrefs.getString("owner:${existing.uid}", null) == accountId) {
            rememberFirebaseUid(existing.uid)
            return@withLock existing.uid
        }

        // Never adopt an unverified cached anonymous user as the current Room account.
        auth.signOut()
        val user = auth.signInAnonymously().await().user ?: error("Community sign-in unavailable.")
        requireActiveAccount()
        check(user.isAnonymous && user.uid != existing?.uid) { "Community identity could not be separated." }
        val previousOwner = identityPrefs.getString("owner:${user.uid}", null)
        check(previousOwner == null || previousOwner == accountId) { "Community identity already belongs to another account." }
        check(identityPrefs.edit().putString("account:$accountId", user.uid)
            .putString("owner:${user.uid}", accountId).commit()) { "Could not save community identity." }
        rememberFirebaseUid(user.uid)
        user.uid
    }

    private fun collection() =
        FirebaseFirestore.getInstance(communityApp).collection("community_posts")

    // One feed query only: shared achievements, never a separate database/owner panel.
    fun observeFeed(): Flow<CommunityFeed> = callbackFlow {
        val uid = try {
            withTimeout(20000) { userId() }
        } catch (e: TimeoutCancellationException) {
            error("Community connection timed out.")
        }
        val query = collection().orderBy("createdAt", Query.Direction.DESCENDING).limit(30)
        val listener = query.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                close(error)
            } else if (snapshot != null) {
                val entries = snapshot.documents.mapNotNull { doc ->
                    val fields = doc.data ?: return@mapNotNull null
                    val author = fields["authorUid"] as? String ?: return@mapNotNull null
                    val name = fields["displayName"] as? String ?: return@mapNotNull null
                    val category = CommunityCategory.fromKey(fields["category"] as? String) ?: return@mapNotNull null
                    if (doc.id != "${author}_${category.key}") return@mapNotNull null
                    val score = (fields["score"] as? Long)?.takeIf { it in 0L..100L }?.toInt()
                    if (!CommunityPostDraft(category, name, score).isValid()) return@mapNotNull null
                    if (fields["achievement"] != category.title || fields["description"] != category.description)
                        return@mapNotNull null
                    CommunityEntry(doc.id, author == uid, name, category, score,
                        (fields["createdAt"] as? Timestamp)?.toDate()?.time)
                }
                trySend(CommunityFeed(entries, snapshot.metadata.isFromCache, snapshot.metadata.hasPendingWrites()))
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun publish(draft: CommunityPostDraft) {
        require(draft.isValid())
        val uid = userId()
        val fields = mutableMapOf<String, Any>(
            "authorUid" to uid,
            "displayName" to draft.displayName,
            "category" to draft.category.key,
            "achievement" to draft.category.title,
            "description" to draft.category.description,
            "createdAt" to FieldValue.serverTimestamp()
        )
        draft.score?.let { fields["score"] = it }
        // One latest post per category per account. Sharing again updates that category.
        // No raw water/step counts, sleep times, mood, account email or password sent.
        requireActiveAccount()
        collection().document("${uid}_${draft.category.key}").set(fields).await()
    }

    suspend fun removeOwnPost(entry: CommunityEntry) {
        val uid = userId()
        // Recheck ownership against the currently bound anonymous UID at deletion time.
        check(entry.isMine && entry.postId == "${uid}_${entry.category.key}") {
            "Only your own achievement can be removed."
        }
        requireActiveAccount()
        collection().document(entry.postId).delete().await()
    }
}
