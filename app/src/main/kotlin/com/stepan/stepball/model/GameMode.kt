package com.stepan.stepball.model

import androidx.annotation.DrawableRes
import com.stepan.stepball.R

open class GameMode(
    val id: String,
    val title: String,
    val description: String,
    val difficultyLevel: String,
    @param:DrawableRes val iconRes: Int
) {
    val xpReward: Int
        get() = when (difficultyLevel.trim().lowercase()) {
            "easy" -> 50
            "medium" -> 100
            "hard" -> 150
            "very hard" -> 200
            else -> 50
        }
}

/**
 * Dynamic online multiplayer game mode extending [GameMode].
 * Add new online modes to [onlineGameModes] and they automatically appear in OnlinePlayScreen.
 */
class OnlineGameMode(
    id: String,
    title: String,
    description: String,
    difficultyLevel: String,
    @param:DrawableRes iconRes: Int,
    val maxPlayers: Int = 2,
    val playerFormatLabel: String = "1v1 Multiplayer"
) : GameMode(
    id = id,
    title = title,
    description = description,
    difficultyLevel = difficultyLevel,
    iconRes = iconRes
)

val onlineGameModes: List<OnlineGameMode> = listOf(
    OnlineGameMode(
        id = "tiki_taka",
        title = "Tiki Taka",
        description = "Clubs × Nationalities • 3×3 grid",
        difficultyLevel = "Hard",
        iconRes = R.drawable.ic_tiki_taka,
        maxPlayers = 2,
        playerFormatLabel = "1v1 • 2 Players"
    ),
    OnlineGameMode(
        id = "find_imposter",
        title = "Find the Imposter",
        description = "Secret reveal cards • Group voting",
        difficultyLevel = "Medium",
        iconRes = R.drawable.ic_impostor,
        maxPlayers = 8,
        playerFormatLabel = "3–8 Players"
    )
)
/*

Transfer Fee Trivia: "Which player moved for the higher transfer fee?" (Higher/Lower style).

Shirt Number Quiz: Guess the iconic number a player wore at a specific club at a specific season (or match the player to the number).

Manager Match: Guess the manager from the clubs they coached and trophies they won.

Derby & Rivalry Names: Match the derby name (e.g., Der Klassiker, Derby della Madonnina, Old Firm) to the clubs or city.

Club Nicknames: "Which club is known as 'The Toffees' / 'I Rossoneri'?"

Champions League Finals: Guess the winner, runner-up, scoreline, or host city of a historic final.

World Cup History: Golden Boot winners, host nations, final scorers, or underdog runs.

Ballon d'Or Timeline: Match the player to the year they won (or pick who finished 2nd).

Who's Older / Younger?: Quick-fire head-to-head comparisons between two players or two clubs' founding years.

Teammates or Not?: "Did these two players ever play a competitive match together?" (True / False).

Same Nationality?: Fast round pairing two players or matching players to countries.

Missing Letter / Wordle-Style Player Name: Guess the footballer's surname in 6 tries.

Odd One Out: 4 players or 4 clubs—pick the one that doesn't fit the hidden rule (e.g., "3 won the Champions League, 1 didn't").

Scoreline Recall: Guess the exact score of an iconic match (e.g., Liverpool vs. Barcelona, 2019 2nd leg).

Kit Colors: Text-only description of a club's home kit colors and pattern (e.g., Navy & Garnet vertical stripes).

Higher Lower
    */