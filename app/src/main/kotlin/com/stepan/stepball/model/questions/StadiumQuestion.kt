data class StadiumQuestion(
    val id: String,
    val league: String,
    val capacity: String,
    val opened: String,
    val nickname: String,
    val correctStadium: String,
    val options: List<String> // 4 choices including correctStadium
)