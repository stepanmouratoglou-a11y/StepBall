package com.stepan.stepball.model

data class ImpostorCandidate(
    val name: String,
    val shortName: String,
    val initials: String,
    val subtitle: String,
    val isImpostor: Boolean = false
)

data class ImpostorQuestion(
    val id: String,
    val groupId: String,
    val clue: String,
    val connectionTitle: String,
    val trioTag: String,
    val impostorTagline: String,
    val explanation: String,
    val candidates: List<ImpostorCandidate>
) {
    val impostor: ImpostorCandidate
        get() = candidates.first { it.isImpostor }

    val connectedTrio: List<ImpostorCandidate>
        get() = candidates.filterNot { it.isImpostor }
}
