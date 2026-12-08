package dev.abinandhan.nimo

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

data class Suggestion(
    val id: String = "",
    val subject: String = "",
    val description: String = "",
    val category: String = "Other",
    val status: String = "under_review",
    val devNote: String = "",
    val devUpdatedAt: Long = 0,
    val likes: Long = 0,
    val dislikes: Long = 0,
    val reports: Long = 0,
    val voters: Map<String, Any> = emptyMap(),
    val authorUid: String = "",
    val createdAt: Long = 0
) {
    val effectiveLikes: Long
        get() = maxOf(likes, voters.size.toLong(), 0L)
}

/**
 * Community Feature Board backed by Firestore ("suggestions" collection).
 * Anonymous: no account, no personal data - just ideas, upvotes, and developer updates.
 * Upvotes are limited to one per install, tracked locally.
 */
object SuggestionsRepo {
    private const val COLLECTION = "suggestions"
    private const val PREFS = "touch_assistant_prefs"
    private const val KEY_OWNED_IDS = "owned_suggestion_ids"
    private const val KEY_LAST_POST = "last_post_ts"
    private const val KEY_POST_DAY = "post_day"
    private const val KEY_POST_COUNT = "post_count_day"
    private const val POST_COOLDOWN_MS = 10 * 60 * 1000L
    private const val POST_DAILY_LIMIT = 5
    private const val REPORT_HIDE_THRESHOLD = 3L
    const val MAX_SUBJECT = 80
    const val MAX_DESCRIPTION = 600
    const val MAX_DEV_NOTE = 400

    val CATEGORIES = listOf(
        "Floating assistant",
        "Shortcuts",
        "Customization",
        "Accessibility",
        "Other"
    )

    val STATUSES = listOf(
        "under_review" to "Under review",
        "planned" to "Planned",
        "in_progress" to "In progress",
        "released" to "Released",
        "not_planned" to "Not planned"
    )

    fun statusLabel(code: String): String =
        STATUSES.firstOrNull { it.first == code }?.second ?: "Under review"

    private fun db(): FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    /**
     * Anonymous sign-in gives each install a stable uid so the rules can tell
     * who wrote a suggestion (needed for safe in-app delete). Requires
     * Firebase Authentication -> Anonymous sign-in enabled in the console.
     */
    fun ensureAuth(context: Context, onUid: ((String?) -> Unit)? = null) {
        val auth = try {
            FirebaseAuth.getInstance()
        } catch (_: Exception) {
            onUid?.invoke(null)
            return
        }
        val current = auth.currentUser
        if (current != null) {
            onUid?.invoke(current.uid)
            return
        }
        auth.signInAnonymously()
            .addOnSuccessListener { result -> onUid?.invoke(result.user?.uid) }
            .addOnFailureListener { onUid?.invoke(null) }
    }

    /** Client-side post rate limit: 1 per 10 min, 5 per day. */
    fun canPostNow(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(KEY_LAST_POST, 0L) < POST_COOLDOWN_MS) return false
        val day = now / 86_400_000L
        return if (prefs.getLong(KEY_POST_DAY, 0L) == day) {
            prefs.getInt(KEY_POST_COUNT, 0) < POST_DAILY_LIMIT
        } else {
            true
        }
    }

    private fun recordPost(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val day = now / 86_400_000L
        val count = if (prefs.getLong(KEY_POST_DAY, 0L) == day) prefs.getInt(KEY_POST_COUNT, 0) else 0
        prefs.edit()
            .putLong(KEY_LAST_POST, now)
            .putLong(KEY_POST_DAY, day)
            .putInt(KEY_POST_COUNT, count + 1)
            .apply()
    }

    fun hasReported(context: Context, id: String): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("reported_$id", false)

    /** Flags a suggestion; ones reported by several users are hidden from the board. */
    fun report(context: Context, id: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean("reported_$id", false)) return
        val store = db() ?: return
        ensureAuth(context) { uid ->
            if (uid != null) {
                prefs.edit().putBoolean("reported_$id", true).apply()
                try {
                    store.collection(COLLECTION).document(id).update(
                        mapOf(
                            "reports" to FieldValue.increment(1),
                            "reporters.$uid" to true
                        )
                    ).addOnFailureListener {
                        prefs.edit().putBoolean("reported_$id", false).apply()
                    }
                } catch (_: Exception) {
                    prefs.edit().putBoolean("reported_$id", false).apply()
                }
            }
        }
    }

    fun isOwnedByMe(context: Context, id: String): Boolean {
        val owned = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_OWNED_IDS, emptySet())
        return owned?.contains(id) == true
    }

    fun markOwnedByMe(context: Context, id: String, initialStatus: String = "under_review") {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_OWNED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        current.add(id)
        prefs.edit()
            .putStringSet(KEY_OWNED_IDS, current)
            .putString("owned_status_$id", initialStatus)
            .apply()
    }

    /**
     * Checks whether any suggestion posted by this install changed status since last seen.
     * Updates stored last-seen statuses and returns (subject, newStatusLabel) for the first change.
     */
    fun checkOwnedStatusChanges(context: Context, liveList: List<Suggestion>): Pair<String, String>? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val owned = prefs.getStringSet(KEY_OWNED_IDS, emptySet()) ?: return null
        if (owned.isEmpty()) return null
        var changed: Pair<String, String>? = null
        val editor = prefs.edit()
        var dirty = false
        for (item in liveList) {
            if (item.id in owned) {
                val liveStatus = item.status.ifBlank { "under_review" }
                val key = "owned_status_${item.id}"
                val prevStatus = prefs.getString(key, null)
                if (prevStatus == null) {
                    editor.putString(key, liveStatus)
                    dirty = true
                } else if (prevStatus != liveStatus) {
                    editor.putString(key, liveStatus)
                    dirty = true
                    if (changed == null) {
                        changed = item.subject to statusLabel(liveStatus)
                    }
                }
            }
        }
        if (dirty) editor.apply()
        return changed
    }

    fun delete(context: Context, id: String, onResult: (Boolean) -> Unit) {
        val store = db()
        if (store == null) {
            onResult(false)
            return
        }
        ensureAuth(context) {
            try {
                store.collection(COLLECTION).document(id).delete()
                    .addOnSuccessListener {
                        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        val current = prefs.getStringSet(KEY_OWNED_IDS, emptySet())?.toMutableSet()
                        if (current != null && current.remove(id)) {
                            prefs.edit().putStringSet(KEY_OWNED_IDS, current).apply()
                        }
                        onResult(true)
                    }
                    .addOnFailureListener { onResult(false) }
            } catch (_: Exception) {
                onResult(false)
            }
        }
    }

    fun submit(
        subject: String,
        description: String,
        onResult: (Boolean) -> Unit
    ) = submitWithId(context = null, subject = subject, description = description) { id -> onResult(id != null) }

    fun submitWithId(
        context: Context? = null,
        subject: String,
        description: String,
        category: String = "Other",
        onResult: (String?) -> Unit
    ) {
        val store = db()
        if (store == null) {
            onResult(null)
            return
        }
        val write: (String?) -> Unit = write@{ uid ->
            val created = System.currentTimeMillis()
            val fullData = mapOf(
                "subject" to subject.trim().take(MAX_SUBJECT),
                "description" to description.trim().take(MAX_DESCRIPTION),
                "category" to category.ifBlank { "Other" },
                "status" to "under_review",
                "devNote" to "",
                "devUpdatedAt" to 0L,
                "likes" to 0L,
                "dislikes" to 0L,
                "reports" to 0L,
                "authorUid" to (uid ?: ""),
                "createdAt" to created
            )
            val legacyData = mapOf(
                "subject" to subject.trim().take(MAX_SUBJECT),
                "description" to description.trim().take(MAX_DESCRIPTION),
                "likes" to 0L,
                "dislikes" to 0L,
                "createdAt" to created
            )
            try {
                val docRef = store.collection(COLLECTION).document()
                if (context != null) {
                    markOwnedByMe(context, docRef.id)
                }
                docRef.set(fullData)
                    .addOnSuccessListener {
                        if (context != null) recordPost(context)
                        onResult(docRef.id)
                    }
                    .addOnFailureListener {
                        // Fallback to base fields only if older Firestore rules are published
                        docRef.set(legacyData)
                            .addOnSuccessListener {
                                if (context != null) recordPost(context)
                                onResult(docRef.id)
                            }
                            .addOnFailureListener { onResult(null) }
                    }
            } catch (_: Exception) {
                onResult(null)
            }
        }
        if (context != null) ensureAuth(context) { uid -> write(uid) } else write(null)
    }

    fun updateDeveloperStatus(
        id: String,
        status: String,
        devNote: String,
        onResult: (Boolean) -> Unit
    ) {
        val store = db()
        if (store == null) {
            onResult(false)
            return
        }
        val updates = mapOf(
            "status" to status,
            "devNote" to devNote.trim().take(MAX_DEV_NOTE),
            "devUpdatedAt" to System.currentTimeMillis()
        )
        try {
            store.collection(COLLECTION).document(id).update(updates)
                .addOnSuccessListener { onResult(true) }
                .addOnFailureListener { onResult(false) }
        } catch (_: Exception) {
            onResult(false)
        }
    }

    /** Live list of suggestions, newest first. Caller must remove() the registration. */
    fun listen(onChange: (List<Suggestion>) -> Unit): ListenerRegistration? {
        val store = db() ?: return null
        return try {
            store.collection(COLLECTION)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        onChange(
                            snapshot.documents.mapNotNull { doc ->
                                val item = doc.toObject(Suggestion::class.java)
                                item?.copy(id = doc.id)
                            }
                        )
                    }
                }
        } catch (_: Exception) {
            null
        }
    }

    /** Loads the next page of older suggestions (pagination). */
    fun loadMore(olderThan: Long, onResult: (List<Suggestion>) -> Unit) {
        val store = db()
        if (store == null) {
            onResult(emptyList())
            return
        }
        try {
            store.collection(COLLECTION)
                .whereLessThan("createdAt", olderThan)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnSuccessListener { snap ->
                    onResult(snap.documents.mapNotNull { doc ->
                        doc.toObject(Suggestion::class.java)?.copy(id = doc.id)
                    })
                }
                .addOnFailureListener { onResult(emptyList()) }
        } catch (_: Exception) {
            onResult(emptyList())
        }
    }

    fun currentUid(): String? = try {
        FirebaseAuth.getInstance().currentUser?.uid
    } catch (_: Exception) {
        null
    }

    /** 1 = liked, -1 = disliked, 0 = no vote. Stored per install. */
    fun localVote(context: Context, id: String): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("vote_$id", 0)

    fun isUpvoted(context: Context, suggestion: Suggestion): Boolean {
        val uid = currentUid()
        if (uid != null) {
            return suggestion.voters.containsKey(uid)
        }
        return localVote(context, suggestion.id) == 1
    }

    private val pendingVotes = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    fun vote(
        context: Context,
        suggestion: Suggestion,
        onResult: ((Boolean) -> Unit)? = null
    ) {
        val store = db() ?: return
        if (!pendingVotes.add(suggestion.id)) return
        ensureAuth(context) { uid ->
            if (uid == null) {
                pendingVotes.remove(suggestion.id)
                android.util.Log.w("SuggestionsRepo", "vote skipped: anonymous auth returned null uid")
                return@ensureAuth
            }
            val alreadyVoted = suggestion.voters.containsKey(uid)
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val updates = mutableMapOf<String, Any>()
            val nextUpvoted: Boolean
            if (alreadyVoted) {
                updates["likes"] = if (suggestion.likes > 0L) FieldValue.increment(-1) else 0L
                updates["voters.$uid"] = FieldValue.delete()
                nextUpvoted = false
            } else {
                updates["likes"] = if (suggestion.likes >= 0L) FieldValue.increment(1) else 1L
                updates["voters.$uid"] = 1
                nextUpvoted = true
            }
            prefs.edit().putInt("vote_${suggestion.id}", if (nextUpvoted) 1 else 0).apply()
            onResult?.invoke(nextUpvoted)
            try {
                store.collection(COLLECTION).document(suggestion.id).update(updates)
                    .addOnFailureListener { e ->
                        android.util.Log.w("SuggestionsRepo", "vote update failed for ${suggestion.id}", e)
                        prefs.edit().putInt("vote_${suggestion.id}", if (alreadyVoted) 1 else 0).apply()
                        onResult?.invoke(alreadyVoted)
                    }
                    .addOnCompleteListener {
                        pendingVotes.remove(suggestion.id)
                    }
            } catch (e: Exception) {
                pendingVotes.remove(suggestion.id)
                prefs.edit().putInt("vote_${suggestion.id}", if (alreadyVoted) 1 else 0).apply()
                onResult?.invoke(alreadyVoted)
                android.util.Log.w("SuggestionsRepo", "vote update threw for ${suggestion.id}", e)
            }
        }
    }
}
