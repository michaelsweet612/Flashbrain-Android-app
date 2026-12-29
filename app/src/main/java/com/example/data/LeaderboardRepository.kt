package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class AvatarPreset(
    val id: String,
    val label: String,
) {
    CROWN("crown", "Royal Crown"),
    BOLT("bolt", "Turbo Bolt"),
    STAR("star", "Gold Star"),
    ROCKET("rocket", "Flush Rocket"),
    WATER("water", "Aqua Swirl"),
    BRAIN("brain", "Loo Genius");

    companion object {
        fun fromId(id: String?): AvatarPreset = entries.firstOrNull { it.id == id } ?: CROWN
    }
}

enum class LeaderboardSort(val label: String) {
    XP("Top XP"),
    FLUSHES("Most Flushes"),
    LEVEL("Highest Level"),
}

@Keep
@IgnoreExtraProperties
data class LeaderboardProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val motto: String = "",
    val avatarId: String = AvatarPreset.CROWN.id,
    val level: Int = 1,
    val totalXp: Long = 0L,
    val lifetimeFlushes: Long = 0L,
    val bestToiletIq: Int = 0,
    val listedOnBoard: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

class LeaderboardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val leaderboardCollection
        get() = db.collection(COLLECTION_LEADERBOARD)

    fun observePublicLeaderboard(): Flow<List<LeaderboardProfile>> =
        leaderboardCollection
            .whereEqualTo("listedOnBoard", true)
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LeaderboardProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }

    fun observeMyProfile(userId: String): Flow<LeaderboardProfile?> =
        leaderboardCollection
            .document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        LeaderboardProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                } else {
                    null
                }
            }

    suspend fun upsertProfile(
        userId: String,
        displayName: String,
        motto: String,
        avatarId: String,
        level: Int,
        totalXp: Long,
        lifetimeFlushes: Long,
        bestToiletIq: Int,
        listedOnBoard: Boolean,
        existingProfile: LeaderboardProfile?,
    ): Result<Unit> = try {
        val signedInUid = auth.currentUser?.uid
            ?: error("You must be signed in with Google to save your profile.")
        check(signedInUid == userId) { "Signed-in user mismatch." }

        val cleanName = displayName.trim().take(24)
        require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
        val cleanMotto = motto.trim().take(80)
        val cleanAvatar = AvatarPreset.fromId(avatarId).id
        val safeLevel = level.coerceIn(1, 9999)
        val safeXp = totalXp.coerceIn(0L, 1_000_000_000L)
        val safeFlushes = lifetimeFlushes.coerceIn(0L, 1_000_000_000_000_000L)
        val safeIq = bestToiletIq.coerceIn(0, 300)

        val docRef = leaderboardCollection.document(userId)
        val docExists = if (existingProfile != null) {
            true
        } else {
            docRef.get().await().exists()
        }

        if (docExists) {
            val updates = mapOf(
                "displayName" to cleanName,
                "motto" to cleanMotto,
                "avatarId" to cleanAvatar,
                "level" to safeLevel,
                "totalXp" to safeXp,
                "lifetimeFlushes" to safeFlushes,
                "bestToiletIq" to safeIq,
                "listedOnBoard" to listedOnBoard,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
        } else {
            val initialPayload = mapOf(
                "userId" to userId,
                "displayName" to cleanName,
                "motto" to cleanMotto,
                "avatarId" to cleanAvatar,
                "level" to safeLevel,
                "totalXp" to safeXp,
                "lifetimeFlushes" to safeFlushes,
                "bestToiletIq" to safeIq,
                "listedOnBoard" to listedOnBoard,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(initialPayload).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(
            error = e,
            operationType = if (existingProfile != null) OperationType.UPDATE else OperationType.CREATE,
            path = "$COLLECTION_LEADERBOARD/$userId",
        )
        Result.failure(e)
    }

    suspend fun syncStatsOnly(
        userId: String,
        level: Int,
        totalXp: Long,
        lifetimeFlushes: Long,
        bestToiletIq: Int,
    ): Result<Unit> = try {
        val signedInUid = auth.currentUser?.uid
            ?: error("Sign in required to sync stats.")
        check(signedInUid == userId) { "Signed-in user mismatch." }

        val docRef = leaderboardCollection.document(userId)
        docRef.update(
            mapOf(
                "level" to level.coerceIn(1, 9999),
                "totalXp" to totalXp.coerceIn(0L, 1_000_000_000L),
                "lifetimeFlushes" to lifetimeFlushes.coerceIn(0L, 1_000_000_000_000_000L),
                "bestToiletIq" to bestToiletIq.coerceIn(0, 300),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(
            error = e,
            operationType = OperationType.UPDATE,
            path = "$COLLECTION_LEADERBOARD/$userId",
        )
        Result.failure(e)
    }

    companion object {
        const val COLLECTION_LEADERBOARD = "leaderboard"
    }
}
