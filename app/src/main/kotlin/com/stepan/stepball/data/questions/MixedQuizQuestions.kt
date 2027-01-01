package com.stepan.stepball.data

import StadiumQuestion
import com.stepan.stepball.model.CareerPathQuestion
import com.stepan.stepball.model.ImpostorQuestion
import com.stepan.stepball.model.MissingXiQuestion
import com.stepan.stepball.model.PlayerQuestion
import com.stepan.stepball.model.ShirtNumberQuestion
import com.stepan.stepball.model.TransferQuestion
import kotlin.random.Random

const val MIXED_MODE_ID = "mixed"
const val MIXED_ROUND_SIZE = 15

sealed class MixedQuizItem(
    val modeId: String,
    val modeLabel: String,
    val uniqueKey: String
) {
    class Player(val question: PlayerQuestion) : MixedQuizItem(
        modeId = "player",
        modeLabel = "Guess The Player",
        uniqueKey = "player_${question.id}"
    )

    class Stadium(val question: StadiumQuestion) : MixedQuizItem(
        modeId = "stadium",
        modeLabel = "Guess The Stadium",
        uniqueKey = "stadium_${question.id}"
    )

    class Career(val question: CareerPathQuestion) : MixedQuizItem(
        modeId = "career",
        modeLabel = "Career Path",
        uniqueKey = "career_${question.id}"
    )

    class Number(val question: ShirtNumberQuestion) : MixedQuizItem(
        modeId = "number",
        modeLabel = "Guess The Number",
        uniqueKey = "number_${question.id}"
    )

    class MissingXi(val question: MissingXiQuestion) : MixedQuizItem(
        modeId = "missing_xi",
        modeLabel = "Missing XI",
        uniqueKey = "missing_xi_${question.id}"
    )

    class Transfer(val question: TransferQuestion) : MixedQuizItem(
        modeId = "transfer",
        modeLabel = "Transfer Fee",
        uniqueKey = "transfer_${question.id}"
    )

    class Impostor(val question: ImpostorQuestion) : MixedQuizItem(
        modeId = "impostor",
        modeLabel = "Who's the Impostor?",
        uniqueKey = "impostor_${question.groupId}"
    )
}

/**
 * Generates a purely randomized mixed round of [count] (default 15) questions combining
 * all quiz game modes except `find_imposter` (and `tiki_taka`, which is a board game).
 *
 * Every question, its wrong options, and its option order are freshly randomized using [random],
 * while passing a shared seed keeps online 1v1 duels strictly synchronized between both players.
 */
fun generateMixedRound(
    count: Int = MIXED_ROUND_SIZE,
    random: Random = Random(System.nanoTime())
): List<MixedQuizItem> {
    val playerPool = generatePlayerRound(count = 15, random = random).map { MixedQuizItem.Player(it) }
    val stadiumPool = generateStadiumRound(count = 15, random = random).map { MixedQuizItem.Stadium(it) }
    val careerPool = generateCareerPathRound(count = 15, random = random).map { MixedQuizItem.Career(it) }
    val numberPool = generateShirtNumberRound(count = 15, random = random).map { MixedQuizItem.Number(it) }
    val missingXiPool = generateMissingXiRound(count = 15, random = random).map { MixedQuizItem.MissingXi(it) }
    val transferPool = generateTransferRound(count = 15, random = random).map { MixedQuizItem.Transfer(it) }
    val impostorPool = generateImpostorRound(count = 15, random = random).map { MixedQuizItem.Impostor(it) }

    val allModePools = listOf(
        playerPool,
        stadiumPool,
        careerPool,
        numberPool,
        missingXiPool,
        transferPool,
        impostorPool
    )

    // Combine all randomized pools and draw strictly random questions with no duplicates.
    // Every mode is sampled purely randomly while capping duplicates per question key.
    val combined = allModePools.flatten().shuffled(random)
    return combined
        .distinctBy { it.uniqueKey }
        .take(count)
}
