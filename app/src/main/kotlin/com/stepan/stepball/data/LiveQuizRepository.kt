package com.stepan.stepball.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.stepan.stepball.model.ShootoutDifficulty
import com.stepan.stepball.model.ShootoutQuestion
import com.stepan.stepball.ui.screens.PenaltySubCase
import com.stepan.stepball.ui.screens.VarCallType
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Real-time dynamic quiz overlay backed by Firestore (`live_quizzes/{modeId}/questions/{docId}`).
 * Supports:
 * 1. Adding brand-new questions from the StepBall Admin Desktop Studio
 * 2. Editing / overriding any existing built-in question by matching its `id`
 * 3. Disabling (`active = false`) any buggy built-in or custom question instantly!
 */
object LiveQuizRepository {
    private const val TAG = "LiveQuizRepo"
    const val COLLECTION_LIVE_QUIZZES = "live_quizzes"

    internal val livePlayerEntries = CopyOnWriteArrayList<PlayerQuestionEntry>()
    val liveStadiumEntries = CopyOnWriteArrayList<LiveStadiumEntry>()
    val liveScoreEntries = CopyOnWriteArrayList<LiveScoreEntry>()
    val liveShootoutQuestions = CopyOnWriteArrayList<ShootoutQuestion>()
    internal val liveGauntletQuestions = CopyOnWriteArrayList<RawGauntletQuestion>()
    val liveVarBlueprints = CopyOnWriteArrayList<VarScenarioBlueprint>()

    private val disabledIdsByMode = ConcurrentHashMap<String, Set<String>>()

    data class LiveStadiumEntry(
        val id: String,
        val league: String,
        val capacity: String,
        val opened: String,
        val nickname: String,
        val correctStadium: String
    )

    data class LiveScoreEntry(
        val id: String,
        val competition: String,
        val stage: String,
        val year: String,
        val venue: String,
        val homeTeam: String,
        val awayTeam: String,
        val homeGoals: Int,
        val awayGoals: Int,
        val note: String,
        val clue: String
    )

    fun disabledIdsFor(modeId: String): Set<String> = disabledIdsByMode[modeId].orEmpty()

    /**
     * Generic live merger: removes disabled IDs, overrides any built-in item whose ID matches a
     * live item, and appends brand-new live items!
     */
    fun <T> mergeWithLive(
        modeId: String,
        builtIn: List<T>,
        liveItems: List<T>,
        idOf: (T) -> String
    ): List<T> {
        val disabled = disabledIdsFor(modeId)
        if (disabled.isEmpty() && liveItems.isEmpty()) return builtIn
        val liveById = liveItems.associateBy(idOf)
        val merged = mutableListOf<T>()
        val seen = mutableSetOf<String>()
        for (item in builtIn) {
            val id = idOf(item)
            if (id in disabled) continue
            val override = liveById[id]
            merged.add(override ?: item)
            seen.add(id)
        }
        for (live in liveItems) {
            val id = idOf(live)
            if (id !in disabled && id !in seen) {
                merged.add(live)
                seen.add(id)
            }
        }
        return merged.ifEmpty { builtIn }
    }

    @Volatile
    private var listeners: List<ListenerRegistration> = emptyList()

    fun startListening() {
        if (listeners.isNotEmpty()) return
        val firestore = runCatching { FirebaseFirestore.getInstance() }.getOrNull() ?: return
        val regs = mutableListOf<ListenerRegistration>()

        // 1. Guess The Player
        regs += firestore.collection(COLLECTION_LIVE_QUIZZES)
            .document("player")
            .collection("questions")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "live_quizzes/player error", err)
                    return@addSnapshotListener
                }
                val disabled = mutableSetOf<String>()
                val parsed = snap?.documents.orEmpty().mapNotNull { doc ->
                    val qid = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (doc.getBoolean("active") == false) {
                        disabled.add(qid)
                        return@mapNotNull null
                    }
                    val correct = doc.getString("correctPlayer")?.trim().orEmpty()
                    if (correct.isBlank()) return@mapNotNull null
                    PlayerQuestionEntry(
                        id = qid,
                        nationality = doc.getString("nationality")?.trim().orEmpty().ifBlank { "Unknown" },
                        position = doc.getString("position")?.trim().orEmpty().ifBlank { "Midfielder" },
                        league = doc.getString("league")?.trim().orEmpty().ifBlank { "Premier League" },
                        trophies = doc.getString("trophies")?.trim().orEmpty().ifBlank { "0" },
                        age = doc.getString("age")?.trim().orEmpty().ifBlank { "25" },
                        correctPlayer = correct
                    )
                }
                disabledIdsByMode["player"] = disabled
                livePlayerEntries.clear()
                livePlayerEntries.addAll(parsed)
            }

        // 2. Guess The Stadium
        regs += firestore.collection(COLLECTION_LIVE_QUIZZES)
            .document("stadium")
            .collection("questions")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val disabled = mutableSetOf<String>()
                val parsed = snap?.documents.orEmpty().mapNotNull { doc ->
                    val qid = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (doc.getBoolean("active") == false) {
                        disabled.add(qid)
                        return@mapNotNull null
                    }
                    val correct = doc.getString("correctStadium")?.trim().orEmpty()
                    if (correct.isBlank()) return@mapNotNull null
                    LiveStadiumEntry(
                        id = qid,
                        league = doc.getString("league")?.trim().orEmpty().ifBlank { "Europe" },
                        capacity = doc.getString("capacity")?.trim().orEmpty().ifBlank { "50,000" },
                        opened = doc.getString("opened")?.trim().orEmpty().ifBlank { "1950" },
                        nickname = doc.getString("nickname")?.trim().orEmpty().ifBlank { "Iconic Ground" },
                        correctStadium = correct
                    )
                }
                disabledIdsByMode["stadium"] = disabled
                liveStadiumEntries.clear()
                liveStadiumEntries.addAll(parsed)
            }

        // 3. Guess The Score
        regs += firestore.collection(COLLECTION_LIVE_QUIZZES)
            .document("score")
            .collection("questions")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val disabled = mutableSetOf<String>()
                val parsed = snap?.documents.orEmpty().mapNotNull { doc ->
                    val qid = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (doc.getBoolean("active") == false) {
                        disabled.add(qid)
                        return@mapNotNull null
                    }
                    val home = doc.getString("homeTeam")?.trim().orEmpty()
                    val away = doc.getString("awayTeam")?.trim().orEmpty()
                    if (home.isBlank() || away.isBlank()) return@mapNotNull null
                    LiveScoreEntry(
                        id = qid,
                        competition = doc.getString("competition")?.trim().orEmpty().ifBlank { "UCL" },
                        stage = doc.getString("stage")?.trim().orEmpty().ifBlank { "Final" },
                        year = doc.getString("year")?.trim().orEmpty().ifBlank { "2024" },
                        venue = doc.getString("venue")?.trim().orEmpty().ifBlank { "Stadium" },
                        homeTeam = home,
                        awayTeam = away,
                        homeGoals = ((doc.getLong("homeGoals") ?: 0L).toInt()).coerceIn(0, 15),
                        awayGoals = ((doc.getLong("awayGoals") ?: 0L).toInt()).coerceIn(0, 15),
                        note = doc.getString("note")?.trim().orEmpty(),
                        clue = doc.getString("clue")?.trim().orEmpty()
                    )
                }
                disabledIdsByMode["score"] = disabled
                liveScoreEntries.clear()
                liveScoreEntries.addAll(parsed)
            }

        // 4. StepShootout
        regs += firestore.collection(COLLECTION_LIVE_QUIZZES)
            .document("step_shootout")
            .collection("questions")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "live_quizzes/step_shootout error", err)
                    return@addSnapshotListener
                }
                val disabled = mutableSetOf<String>()
                val parsed = snap?.documents.orEmpty().mapNotNull { doc ->
                    val qid = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (doc.getBoolean("active") == false) {
                        disabled.add(qid)
                        return@mapNotNull null
                    }
                    val prompt = doc.getString("prompt")?.trim().orEmpty()
                    val optA = doc.getString("optionA")?.trim().orEmpty()
                    val optB = doc.getString("optionB")?.trim().orEmpty()
                    if (prompt.isBlank() || optA.isBlank() || optB.isBlank()) return@mapNotNull null
                    val correctIdx = ((doc.getLong("correctIndex") ?: 0L).toInt()).coerceIn(0, 1)
                    val diff = when (doc.getString("difficulty")?.uppercase()) {
                        "HARD" -> ShootoutDifficulty.HARD
                        "MEDIUM" -> ShootoutDifficulty.MEDIUM
                        else -> ShootoutDifficulty.EASY
                    }
                    ShootoutQuestion(
                        id = qid,
                        categoryTag = doc.getString("category")?.trim().orEmpty().ifBlank { "Live" },
                        prompt = prompt,
                        optionA = optA,
                        optionB = optB,
                        correctIndex = correctIdx,
                        difficulty = diff,
                        factLine = doc.getString("factLine")?.trim().orEmpty().ifBlank { "Live StepBall Shootout duel!" }
                    )
                }
                disabledIdsByMode["step_shootout"] = disabled
                liveShootoutQuestions.clear()
                liveShootoutQuestions.addAll(parsed)
            }

        // 5. Step d'Or Gauntlet
        regs += firestore.collection(COLLECTION_LIVE_QUIZZES)
            .document("step_gauntlet")
            .collection("questions")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "live_quizzes/step_gauntlet error", err)
                    return@addSnapshotListener
                }
                val disabled = mutableSetOf<String>()
                val parsed = snap?.documents.orEmpty().mapNotNull { doc ->
                    val qid = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (doc.getBoolean("active") == false) {
                        disabled.add(qid)
                        return@mapNotNull null
                    }
                    val prompt = doc.getString("prompt")?.trim().orEmpty()
                    val correct = doc.getString("correct")?.trim().orEmpty()
                    val wrongs = (doc.get("wrongs") as? List<*>)
                        ?.mapNotNull { it?.toString()?.trim()?.takeIf { s -> s.isNotBlank() } }
                        .orEmpty()
                    if (prompt.isBlank() || correct.isBlank() || wrongs.size < 3) return@mapNotNull null
                    val era = GauntletEra.entries.find {
                        it.name.equals(doc.getString("era")?.trim(), ignoreCase = true)
                    } ?: GauntletEra.ERA_2020S
                    RawGauntletQuestion(
                        id = qid,
                        era = era,
                        prompt = prompt,
                        correct = correct,
                        wrongs = wrongs.take(3),
                        fact = doc.getString("fact")?.trim().orEmpty().ifBlank { "Added via StepBall Admin Studio." }
                    )
                }
                disabledIdsByMode["step_gauntlet"] = disabled
                liveGauntletQuestions.clear()
                liveGauntletQuestions.addAll(parsed)
            }

        // 6. VAR Referee
        regs += firestore.collection(COLLECTION_LIVE_QUIZZES)
            .document("step_var")
            .collection("questions")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "live_quizzes/step_var error", err)
                    return@addSnapshotListener
                }
                val disabled = mutableSetOf<String>()
                val parsed = snap?.documents.orEmpty().mapNotNull { doc ->
                    val qid = doc.getString("id")?.takeIf { it.isNotBlank() } ?: doc.id
                    if (doc.getBoolean("active") == false) {
                        disabled.add(qid)
                        return@mapNotNull null
                    }
                    val headline = doc.getString("headline")?.trim().orEmpty()
                    if (headline.isBlank()) return@mapNotNull null
                    val callType = if (doc.getString("callType").equals("PENALTY", ignoreCase = true) ||
                        doc.getString("callType").equals("PENALTY_CHECK", ignoreCase = true)
                    ) {
                        VarCallType.PENALTY_CHECK
                    } else {
                        VarCallType.OFFSIDE_CHECK
                    }
                    val lane = VarPitchLane.entries.find {
                        it.name.equals(doc.getString("lane")?.trim(), ignoreCase = true)
                    } ?: VarPitchLane.CENTRAL_SPLIT
                    val penaltyCase = PenaltySubCase.entries.find {
                        it.name.equals(doc.getString("penaltyCase")?.trim(), ignoreCase = true)
                    }
                    VarScenarioBlueprint(
                        id = qid,
                        callType = callType,
                        headline = headline,
                        lane = lane,
                        preferredPenaltyCase = penaltyCase
                    )
                }
                disabledIdsByMode["step_var"] = disabled
                liveVarBlueprints.clear()
                liveVarBlueprints.addAll(parsed)
            }

        listeners = regs
    }

    fun stopListening() {
        listeners.forEach { it.remove() }
        listeners = emptyList()
    }
}
