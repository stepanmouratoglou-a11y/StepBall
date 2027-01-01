package com.stepan.stepball.model

data class Top5Entry(
    val rank: Int,
    val name: String,
    val subtitle: String,
    val statLabel: String
)

data class Top5NearMiss(
    val name: String,
    val actualRank: Int,
    val statLabel: String
)

data class Top5Question(
    val id: String,
    val category: String,
    val prompt: String,
    val entries: List<Top5Entry>,
    val nearMisses: List<Top5NearMiss> = emptyList(),
    val hint: String = ""
) {
    fun findAllMatchingEntries(playerName: String, normalize: (String) -> String): List<Top5Entry> {
        val target = normalize(playerName)
        if (target.isBlank()) return emptyList()
        return entries
            .filter { entry ->
                val normEntry = normalize(entry.name)
                normEntry == target ||
                    (target.length >= 4 && normEntry.contains(target)) ||
                    (normEntry.length >= 4 && target.contains(normEntry))
            }
            .sortedBy { it.rank }
    }

    fun findRankEntry(playerName: String, normalize: (String) -> String): Top5Entry? =
        findAllMatchingEntries(playerName, normalize).firstOrNull()

    fun findNearMiss(playerName: String, normalize: (String) -> String): Top5NearMiss? {
        val target = normalize(playerName)
        return nearMisses.firstOrNull { nm ->
            val normNm = normalize(nm.name)
            normNm == target ||
                (target.length >= 4 && normNm.contains(target)) ||
                (normNm.length >= 4 && target.contains(normNm))
        }
    }
}
