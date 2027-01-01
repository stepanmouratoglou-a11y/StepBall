package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.StepCrownDivision
import com.stepan.stepball.model.StepDorCongratulation
import com.stepan.stepball.model.StepDorGalaRules
import com.stepan.stepball.model.StepDorGalaSnapshot
import com.stepan.stepball.model.StepDorUserFeedRow
import com.stepan.stepball.model.StepDorWinnerRecord
import com.stepan.stepball.model.StepHubTrophyType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.LocalDate
import java.time.ZoneOffset

data class StepDorAccountSession(
    val isAdmin: Boolean = false,
    /** Real UTC date resolved by Firebase servers (never the device clock). Null until confirmed online. */
    val verifiedServerDate: LocalDate? = null,
    val isBanned: Boolean = false,
    val banReason: String = ""
)

/**
 * Manages the Annual January 1st Step d'Or Gala, the Hall of Fame list of previous Step d'Or
 * winners, and live player-to-winner congratulations/applause.
 *
 * All writes target the signed-in player's OWN `users/{uid}` document (`stepDorWins` for the
 * winner's official yearly overview snapshot, and `stepDorCongrats` for congratulations sent by
 * any player), guaranteeing full compatibility with existing Firestore Security Rules.
 */
class StepDorGalaRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Pings Firestore with `FieldValue.serverTimestamp()` on the signed-in user's own document
     * and listens with [MetadataChanges.INCLUDE] so we obtain:
     * 1. `isAdmin` — true ONLY if `isAdmin == true` or `role == "admin"` on `users/{uid}` in Firestore.
     * 2. `verifiedServerDate` — the true server UTC date (ignores local cache & pending writes so
     *    changing the phone clock to Jan 1st can NEVER spoof the Gala popup or Step d'Or award).
     */
    fun observeAccountSession(uid: String?): Flow<StepDorAccountSession> = callbackFlow {
        val cleanUid = uid?.takeIf { it.isNotBlank() }
        val firestore = firestoreProvider()
        if (cleanUid == null || firestore == null) {
            trySend(StepDorAccountSession())
            close()
            return@callbackFlow
        }

        val docRef = firestore.collection(COLLECTION_USERS).document(cleanUid)
        // Request a fresh server-resolved timestamp from Firebase
        docRef.set(
            hashMapOf<String, Any>(FIELD_SERVER_PING to FieldValue.serverTimestamp()),
            SetOptions.merge()
        ).addOnFailureListener { err ->
            Log.w(TAG, "Failed to ping server timestamp for uid=$cleanUid", err)
        }

        val registration = docRef.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Account session listener error for uid=$cleanUid", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(StepDorAccountSession())
                return@addSnapshotListener
            }
            val isAdmin = (snapshot.getBoolean(FIELD_IS_ADMIN) == true) ||
                snapshot.getString(FIELD_ROLE).equals("admin", ignoreCase = true)
            val isBanned = snapshot.getBoolean(FIELD_BANNED) == true
            val banReason = snapshot.getString(FIELD_BAN_REASON)?.trim().orEmpty()

            // Only trust the timestamp once Firebase servers have committed & returned it (not local cache / pending writes)
            val isServerConfirmed = !snapshot.metadata.hasPendingWrites() && !snapshot.metadata.isFromCache()
            val serverDate = if (isServerConfirmed) {
                snapshot.getTimestamp(FIELD_SERVER_PING)
                    ?.toDate()
                    ?.toInstant()
                    ?.atZone(ZoneOffset.UTC)
                    ?.toLocalDate()
            } else {
                null
            }
            trySend(
                StepDorAccountSession(
                    isAdmin = isAdmin,
                    verifiedServerDate = serverDate,
                    isBanned = isBanned,
                    banReason = banReason
                )
            )
        }
        awaitClose { registration.remove() }
    }

    /**
     * Real-time observer over the `users` collection that builds:
     * - [StepDorGalaSnapshot.activeJan1Winner] strictly on server-verified January 1st
     * - [StepDorGalaSnapshot.previousWinners] for the Hall of Fame at the bottom of the leaderboard
     * - [StepDorGalaSnapshot.congratulationsByYear] with live applause & messages from all users
     */
    fun observeGalaSnapshot(
        currentUid: String?,
        verifiedServerDate: LocalDate?
    ): Flow<StepDorGalaSnapshot> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(StepDorGalaSnapshot(isLoaded = true))
            close()
            return@callbackFlow
        }
        val registration = firestore.collection(COLLECTION_USERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Step d'Or gala snapshot listener error", error)
                    return@addSnapshotListener
                }
                val fallbackYear = verifiedServerDate?.year ?: LocalDate.now().year
                val rows = snapshot?.documents.orEmpty().map { doc ->
                    parseUserFeedRow(doc, currentYear = fallbackYear)
                }
                val gala = StepDorGalaRules.resolveGalaSnapshot(
                    verifiedServerDate = verifiedServerDate,
                    users = rows,
                    currentUid = currentUid
                )
                trySend(gala)
            }
        awaitClose { registration.remove() }
    }

    /**
     * Persists an official Step d'Or winner overview snapshot on the winner's OWN `users/{uid}`
     * document under `stepDorWins.{year}` so future years' Hall of Fame entries retain their
     * exact winning crowns, stats, club identity, and timestamp forever.
     */
    fun recordWinnerSnapshot(uid: String?, record: StepDorWinnerRecord) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        val winnerMap = hashMapOf<String, Any>(
            "year" to record.year,
            "uid" to uid,
            "displayName" to record.displayName,
            "username" to record.username,
            "initials" to record.initials,
            "yearlyCrowns" to record.yearlyCrowns,
            "totalTrophiesWon" to record.totalTrophiesWon,
            "level" to record.level,
            "accuracyPercent" to record.accuracyPercent,
            "gamesPlayed" to record.gamesPlayed,
            "bestStreak" to record.bestStreak,
            "divisionTitle" to record.divisionTitle,
            "clubName" to record.clubName,
            "stadiumName" to record.stadiumName,
            "awardedAtMs" to (if (record.awardedAtMs > 0L) record.awardedAtMs else System.currentTimeMillis())
        )
        val payload = hashMapOf<String, Any>(
            FIELD_STEP_DOR_WINS to mapOf(record.year.toString() to winnerMap),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to persist Step d'Or winner snapshot for uid=$uid year=${record.year}", err)
            }
    }

    /**
     * Sends a congratulation & applause reaction from the signed-in user to the [winnerUid]
     * for [year], saved under the sender's OWN `users/{fromUid}.stepDorCongrats.{year}`.
     */
    fun sendCongratulation(
        fromUid: String?,
        fromName: String,
        fromInitials: String,
        fromPhotoData: String?,
        winnerUid: String,
        year: Int,
        emoji: String,
        message: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (fromUid.isNullOrBlank() || winnerUid.isBlank()) {
            onComplete(false)
            return
        }
        val firestore = firestoreProvider()
        if (firestore == null) {
            onComplete(false)
            return
        }
        val cleanEmoji = emoji.trim().ifBlank { "👏" }.take(8)
        val cleanMsg = message.trim().ifBlank { "Standing ovation!" }.take(120)
        val nowMs = System.currentTimeMillis()
        val entry = hashMapOf<String, Any>(
            "fromUid" to fromUid,
            "winnerUid" to winnerUid,
            "year" to year,
            "fromName" to fromName.ifBlank { "Player" },
            "fromInitials" to fromInitials.ifBlank { fromName.take(2).uppercase().ifBlank { "PL" } },
            "emoji" to cleanEmoji,
            "message" to cleanMsg,
            "sentAtMs" to nowMs
        )
        val payload = hashMapOf<String, Any>(
            FIELD_STEP_DOR_CONGRATS to mapOf(year.toString() to entry),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(COLLECTION_USERS)
            .document(fromUid)
            .set(payload, SetOptions.merge())
            .addOnSuccessListener {
                onComplete(true)
            }
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to send Step d'Or congratulation for year=$year", err)
                onComplete(false)
            }
    }

    /** Tracks whether this user has already auto-seen the January 1st Gala popup for [awardYear]. */
    fun hasSeenJan1GalaPopup(uid: String?, awardYear: Int): Boolean {
        val owner = uid?.takeIf { it.isNotBlank() } ?: "guest"
        return prefs.getInt("$KEY_SEEN_GALA_PREFIX$owner", 0) >= awardYear
    }

    fun markJan1GalaPopupSeen(uid: String?, awardYear: Int) {
        val owner = uid?.takeIf { it.isNotBlank() } ?: "guest"
        val prev = prefs.getInt("$KEY_SEEN_GALA_PREFIX$owner", 0)
        if (awardYear > prev) {
            prefs.edit().putInt("$KEY_SEEN_GALA_PREFIX$owner", awardYear).apply()
        }
    }

    companion object {
        private const val TAG = "StepDorGalaRepo"
        private const val COLLECTION_USERS = "users"
        const val FIELD_STEP_DOR_WINS = "stepDorWins"
        const val FIELD_STEP_DOR_CONGRATS = "stepDorCongrats"
        const val FIELD_IS_ADMIN = "isAdmin"
        const val FIELD_ROLE = "role"
        const val FIELD_SERVER_PING = "lastServerPing"
        const val FIELD_BANNED = "banned"
        const val FIELD_BAN_REASON = "banReason"

        private const val PREFS_NAME = "stepball_step_dor_gala"
        private const val KEY_SEEN_GALA_PREFIX = "seen_jan1_gala_year_"

        private val CROWN_KEYS = listOf("stepCrowns", "StepCrowns", "step_crowns", "crowns", "Crowns")

        private fun parseInt(raw: Any?): Int? = when (raw) {
            is Number -> raw.toInt()
            is String -> raw.trim().toDoubleOrNull()?.toInt()
            else -> null
        }

        private fun parseLong(raw: Any?): Long? = when (raw) {
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull()
            else -> null
        }

        @Suppress("UNCHECKED_CAST")
        fun parseUserFeedRow(doc: DocumentSnapshot, currentYear: Int): StepDorUserFeedRow {
            val uid = doc.id
            val displayName = doc.getString("displayName")?.takeIf { it.isNotBlank() } ?: "Player"
            val username = doc.getString("username")?.trim()?.removePrefix("@").orEmpty()
            val initials = doc.getString("initials")?.takeIf { it.isNotBlank() }
                ?: displayName.take(2).uppercase()
            val photo = doc.getString("profilePhotoData")?.takeIf { it.isNotBlank() }
            if (photo != null) UserPhotoCache.put(uid, photo)

            var bestCrown = 0
            for (k in CROWN_KEYS) {
                val v = parseInt(doc.get(k)) ?: 0
                if (v > bestCrown) bestCrown = v
            }
            val trophiesVal = (parseInt(doc.get(StepCrownsRepository.FIELD_TROPHIES)) ?: 0).coerceAtLeast(0)
            val crowns = maxOf(bestCrown, trophiesVal).coerceAtLeast(0)
            val allTimeCrowns = maxOf(parseInt(doc.get(StepCrownsRepository.FIELD_ALL_TIME_CROWNS)) ?: 0, crowns)

            val rawSeason = doc.getString(StepCrownsRepository.FIELD_SEASON_ID)?.takeIf { it.isNotBlank() }
            val seasonYearFromId = rawSeason?.substringBefore("-")?.toIntOrNull()?.takeIf { it >= 2024 }
            val explicitAnnualYear = parseInt(doc.get(StepCrownsRepository.FIELD_ANNUAL_YEAR))?.takeIf { it >= 2024 }
            val annualYear = explicitAnnualYear ?: seasonYearFromId ?: currentYear
            val explicitAnnual = (parseInt(doc.get(StepCrownsRepository.FIELD_ANNUAL_CROWNS)) ?: 0).coerceAtLeast(0)
            val annualCrowns = if (explicitAnnual > 0) maxOf(explicitAnnual, crowns) else maxOf(allTimeCrowns, crowns)

            val prevYear = (parseInt(doc.get(StepCrownsRepository.FIELD_PREV_YEAR)) ?: 0).coerceAtLeast(0)
            val prevYearCrowns = (parseInt(doc.get(StepCrownsRepository.FIELD_PREV_YEAR_CROWNS)) ?: 0).coerceAtLeast(0)

            val level = (parseInt(doc.get("level")) ?: 1).coerceAtLeast(1)
            val accuracyPercent = (parseInt(doc.get("accuracyPercent")) ?: 0).coerceIn(0, 100)
            val gamesPlayed = maxOf(
                parseInt(doc.get("gamesPlayed")) ?: 0,
                parseInt(doc.get(StepCrownsRepository.FIELD_GAMES_PLAYED)) ?: 0
            ).coerceAtLeast(0)
            val bestStreak = maxOf(
                parseInt(doc.get("bestStreak")) ?: 0,
                parseInt(doc.get(StepCrownsRepository.FIELD_WIN_STREAK)) ?: 0
            ).coerceAtLeast(0)
            val divisionTitle = doc.getString(StepCrownsRepository.FIELD_DIVISION)?.takeIf { it.isNotBlank() }
                ?: StepCrownDivision.forCrowns(crowns).title

            // Club Builder identity
            val clubMap = doc.get(ClubBuilderRepository.FIELD_CLUB_BUILDER) as? Map<String, Any>
            val clubName = (clubMap?.get("clubName") as? String)?.trim().orEmpty()
            val stadiumName = (clubMap?.get("stadiumName") as? String)?.trim().orEmpty()

            // Trophy cabinet (including legacy ballon_dor yearsWon)
            val cabinetState = StepHubTrophyRepository.fromFirestoreSnapshot(doc)
            val cabinetBallonYears = cabinetState.earned[StepHubTrophyType.BALLON_DOR.id]
                ?.yearsWon
                ?.filter { it >= 2024 }
                .orEmpty()

            // Official Step d'Or win snapshots (`stepDorWins`)
            val officialWins = mutableMapOf<Int, StepDorWinnerRecord>()
            val rawWins = doc.get(FIELD_STEP_DOR_WINS) as? Map<*, *>
            rawWins?.forEach { (k, v) ->
                val year = k?.toString()?.trim()?.toIntOrNull() ?: return@forEach
                val map = v as? Map<*, *> ?: return@forEach
                if (year >= 2024) {
                    officialWins[year] = StepDorWinnerRecord(
                        year = year,
                        uid = uid,
                        displayName = (map["displayName"] as? String)?.takeIf { it.isNotBlank() } ?: displayName,
                        username = (map["username"] as? String)?.trim()?.removePrefix("@") ?: username,
                        initials = (map["initials"] as? String)?.takeIf { it.isNotBlank() } ?: initials,
                        profilePhotoData = photo,
                        yearlyCrowns = (parseInt(map["yearlyCrowns"]) ?: 0).coerceAtLeast(0),
                        totalTrophiesWon = (parseInt(map["totalTrophiesWon"]) ?: cabinetState.totalTrophiesWon).coerceAtLeast(1),
                        level = (parseInt(map["level"]) ?: level).coerceAtLeast(1),
                        accuracyPercent = (parseInt(map["accuracyPercent"]) ?: accuracyPercent).coerceIn(0, 100),
                        gamesPlayed = (parseInt(map["gamesPlayed"]) ?: gamesPlayed).coerceAtLeast(0),
                        bestStreak = (parseInt(map["bestStreak"]) ?: bestStreak).coerceAtLeast(0),
                        divisionTitle = (map["divisionTitle"] as? String)?.takeIf { it.isNotBlank() } ?: divisionTitle,
                        clubName = (map["clubName"] as? String)?.trim().orEmpty().ifBlank { clubName },
                        stadiumName = (map["stadiumName"] as? String)?.trim().orEmpty().ifBlank { stadiumName },
                        awardedAtMs = parseLong(map["awardedAtMs"]) ?: 0L
                    )
                }
            }

            // Congratulations sent by this user (`stepDorCongrats`)
            val sentCongrats = mutableMapOf<Int, StepDorCongratulation>()
            val rawCongrats = doc.get(FIELD_STEP_DOR_CONGRATS) as? Map<*, *>
            rawCongrats?.forEach { (k, v) ->
                val year = k?.toString()?.trim()?.toIntOrNull() ?: return@forEach
                val map = v as? Map<*, *> ?: return@forEach
                val winnerUid = (map["winnerUid"] as? String)?.trim().orEmpty()
                if (year >= 2024 && winnerUid.isNotBlank()) {
                    sentCongrats[year] = StepDorCongratulation(
                        fromUid = uid,
                        winnerUid = winnerUid,
                        year = year,
                        fromName = (map["fromName"] as? String)?.takeIf { it.isNotBlank() } ?: displayName,
                        fromInitials = (map["fromInitials"] as? String)?.takeIf { it.isNotBlank() } ?: initials,
                        fromPhotoData = photo,
                        emoji = (map["emoji"] as? String)?.takeIf { it.isNotBlank() } ?: "👏",
                        message = (map["message"] as? String)?.takeIf { it.isNotBlank() } ?: "Standing ovation!",
                        sentAtMs = parseLong(map["sentAtMs"]) ?: 0L
                    )
                }
            }

            return StepDorUserFeedRow(
                uid = uid,
                displayName = displayName,
                username = username,
                initials = initials,
                profilePhotoData = photo,
                crowns = crowns,
                allTimeCrowns = allTimeCrowns,
                annualCrowns = annualCrowns,
                annualCrownsYear = annualYear,
                previousYearCrowns = prevYearCrowns,
                previousYear = prevYear,
                level = level,
                accuracyPercent = accuracyPercent,
                gamesPlayed = gamesPlayed,
                bestStreak = bestStreak,
                totalTrophiesWon = cabinetState.totalTrophiesWon,
                divisionTitle = divisionTitle,
                clubName = clubName,
                stadiumName = stadiumName,
                officialStepDorWins = officialWins,
                cabinetBallonDorYears = cabinetBallonYears,
                sentCongratsByYear = sentCongrats
            )
        }
    }
}
