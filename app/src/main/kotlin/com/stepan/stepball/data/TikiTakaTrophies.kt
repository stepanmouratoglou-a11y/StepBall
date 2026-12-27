package com.stepan.stepball.data

import com.stepan.stepball.model.CriterionType
import com.stepan.stepball.model.GridCriterion

/**
 * Trophy catalog & unambiguous display labels for Tiki Taka.
 * Actual player trophy data is loaded directly from `assets/players_grid_clean.json`
 * (generated/updated via `scripts/enrich_trophies.py` from Wikipedia's MediaWiki API).
 */
object TikiTakaTrophies {

    const val WORLD_CUP = "World Cup"
    const val CHAMPIONS_LEAGUE = "Champions League"
    const val BALLON_DOR = "Ballon d'Or"
    const val EURO = "Euro"
    const val COPA_AMERICA = "Copa América"
    const val PREMIER_LEAGUE = "Premier League"

    val trophyCatalog: List<GridCriterion> = listOf(
        GridCriterion(CriterionType.TROPHY, WORLD_CUP, "World Cup"),
        GridCriterion(CriterionType.TROPHY, CHAMPIONS_LEAGUE, "Won UCL"),
        GridCriterion(CriterionType.TROPHY, BALLON_DOR, "Ballon d'Or"),
        GridCriterion(CriterionType.TROPHY, EURO, "Won Euro"),
        GridCriterion(CriterionType.TROPHY, COPA_AMERICA, "Won Copa"),
        GridCriterion(CriterionType.TROPHY, PREMIER_LEAGUE, "Won PL")
    )

    /**
     * Explicit label shown inside the player search dialog so trophy tiles are never confused
     * with "played in league" criteria (e.g. `"Won Premier League × France"`).
     */
    fun displayPromptLabel(criterion: GridCriterion): String {
        if (criterion.type != CriterionType.TROPHY) return criterion.label
        return when (criterion.value) {
            WORLD_CUP -> "Won World Cup"
            CHAMPIONS_LEAGUE -> "Won Champions League"
            BALLON_DOR -> "Won Ballon d'Or"
            EURO -> "Won Euro"
            COPA_AMERICA -> "Won Copa América"
            PREMIER_LEAGUE -> "Won Premier League"
            else -> "Won ${criterion.label}"
        }
    }
}
