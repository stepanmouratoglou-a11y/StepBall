package com.stepan.stepball.data

import com.stepan.stepball.model.PlayerQuestion
import kotlin.random.Random

internal data class PlayerQuestionEntry(
    val id: String,
    val nationality: String,
    val position: String,
    val league: String,
    val trophies: String,
    val age: String,
    val correctPlayer: String
)

private fun PlayerQuestionEntry.statSignature(): Triple<String, String, String> =
    Triple(
        nationality.trim().lowercase(),
        position.trim().lowercase(),
        league.trim().lowercase()
    )

private val playerQuestionEntries: List<PlayerQuestionEntry> = listOf(
    PlayerQuestionEntry(
        id = "haaland",
        nationality = "Norway",
        position = "Striker",
        league = "Premier League",
        trophies = "11",
        age = "26",
        correctPlayer = "Erling Haaland"
    ),
    PlayerQuestionEntry(
        id = "mbappe",
        nationality = "France",
        position = "Forward",
        league = "La Liga",
        trophies = "19",
        age = "28",
        correctPlayer = "Kylian Mbappé"
    ),
    PlayerQuestionEntry(
        id = "bellingham",
        nationality = "England",
        position = "Midfielder",
        league = "La Liga",
        trophies = "6",
        age = "23",
        correctPlayer = "Jude Bellingham"
    ),
    PlayerQuestionEntry(
        id = "messi",
        nationality = "Argentina",
        position = "Forward",
        league = "MLS",
        trophies = "49",
        age = "39",
        correctPlayer = "Lionel Messi"
    ),
    PlayerQuestionEntry(
        id = "ronaldo",
        nationality = "Portugal",
        position = "Forward",
        league = "Saudi Pro League",
        trophies = "38",
        age = "41",
        correctPlayer = "Cristiano Ronaldo"
    ),
    PlayerQuestionEntry(
        id = "vinicius",
        nationality = "Brazil",
        position = "Winger",
        league = "La Liga",
        trophies = "14",
        age = "26",
        correctPlayer = "Vinícius Júnior"
    ),
    PlayerQuestionEntry(
        id = "neymar",
        nationality = "Brazil",
        position = "Forward",
        league = "Brasileirão",
        trophies = "30",
        age = "34",
        correctPlayer = "Neymar"
    ),
    PlayerQuestionEntry(
        id = "lewandowski",
        nationality = "Poland",
        position = "Striker",
        league = "MLS",
        trophies = "34",
        age = "38",
        correctPlayer = "Robert Lewandowski"
    ),
    PlayerQuestionEntry(
        id = "kane",
        nationality = "England",
        position = "Striker",
        league = "Bundesliga",
        trophies = "4",
        age = "33",
        correctPlayer = "Harry Kane"
    ),
    PlayerQuestionEntry(
        id = "salah",
        nationality = "Egypt",
        position = "Winger",
        league = "Turkish Süper Lig",
        trophies = "11",
        age = "34",
        correctPlayer = "Mohamed Salah"
    ),
    PlayerQuestionEntry(
        id = "benzema",
        nationality = "France",
        position = "Striker",
        league = "Free Agent",
        trophies = "35",
        age = "39",
        correctPlayer = "Karim Benzema"
    ),
    PlayerQuestionEntry(
        id = "yamal",
        nationality = "Spain",
        position = "Winger",
        league = "La Liga",
        trophies = "8",
        age = "19",
        correctPlayer = "Lamine Yamal"
    ),
    PlayerQuestionEntry(
        id = "saka",
        nationality = "England",
        position = "Winger",
        league = "Premier League",
        trophies = "4",
        age = "25",
        correctPlayer = "Bukayo Saka"
    ),
    PlayerQuestionEntry(
        id = "griezmann",
        nationality = "France",
        position = "Forward",
        league = "MLS",
        trophies = "6",
        age = "35",
        correctPlayer = "Antoine Griezmann"
    ),
    PlayerQuestionEntry(
        id = "dembele",
        nationality = "France",
        position = "Winger",
        league = "Ligue 1",
        trophies = "21",
        age = "29",
        correctPlayer = "Ousmane Dembélé"
    ),
    PlayerQuestionEntry(
        id = "son",
        nationality = "South Korea",
        position = "Winger",
        league = "MLS",
        trophies = "1",
        age = "34",
        correctPlayer = "Son Heung-min"
    ),
    PlayerQuestionEntry(
        id = "mane",
        nationality = "Senegal",
        position = "Winger",
        league = "Saudi Pro League",
        trophies = "9",
        age = "34",
        correctPlayer = "Sadio Mané"
    ),
    PlayerQuestionEntry(
        id = "lautaro",
        nationality = "Argentina",
        position = "Striker",
        league = "Serie A",
        trophies = "9",
        age = "29",
        correctPlayer = "Lautaro Martínez"
    ),
    PlayerQuestionEntry(
        id = "alvarez",
        nationality = "Argentina",
        position = "Forward",
        league = "La Liga",
        trophies = "15",
        age = "26",
        correctPlayer = "Julián Álvarez"
    ),
    PlayerQuestionEntry(
        id = "osimhen",
        nationality = "Nigeria",
        position = "Striker",
        league = "Turkish Süper Lig",
        trophies = "3",
        age = "27",
        correctPlayer = "Victor Osimhen"
    ),
    PlayerQuestionEntry(
        id = "kvaratskhelia",
        nationality = "Georgia",
        position = "Winger",
        league = "Ligue 1",
        trophies = "4",
        age = "25",
        correctPlayer = "Khvicha Kvaratskhelia"
    ),
    PlayerQuestionEntry(
        id = "leao",
        nationality = "Portugal",
        position = "Winger",
        league = "Turkish Süper Lig",
        trophies = "3",
        age = "27",
        correctPlayer = "Rafael Leão"
    ),
    PlayerQuestionEntry(
        id = "palmer",
        nationality = "England",
        position = "Midfielder",
        league = "Premier League",
        trophies = "7",
        age = "24",
        correctPlayer = "Cole Palmer"
    ),
    PlayerQuestionEntry(
        id = "foden",
        nationality = "England",
        position = "Midfielder",
        league = "Premier League",
        trophies = "19",
        age = "26",
        correctPlayer = "Phil Foden"
    ),
    PlayerQuestionEntry(
        id = "rodrygo",
        nationality = "Brazil",
        position = "Winger",
        league = "La Liga",
        trophies = "13",
        age = "25",
        correctPlayer = "Rodrygo"
    ),
    PlayerQuestionEntry(
        id = "raphinha",
        nationality = "Brazil",
        position = "Winger",
        league = "La Liga",
        trophies = "7",
        age = "30",
        correctPlayer = "Raphinha"
    ),
    PlayerQuestionEntry(
        id = "nico_williams",
        nationality = "Spain",
        position = "Winger",
        league = "La Liga",
        trophies = "3",
        age = "24",
        correctPlayer = "Nico Williams"
    ),
    PlayerQuestionEntry(
        id = "rashford",
        nationality = "England",
        position = "Forward",
        league = "Premier League",
        trophies = "5",
        age = "29",
        correctPlayer = "Marcus Rashford"
    ),
    PlayerQuestionEntry(
        id = "dybala",
        nationality = "Argentina",
        position = "Forward",
        league = "Serie A",
        trophies = "13",
        age = "33",
        correctPlayer = "Paulo Dybala"
    ),
    PlayerQuestionEntry(
        id = "lukaku",
        nationality = "Belgium",
        position = "Striker",
        league = "Turkish Süper Lig",
        trophies = "6",
        age = "33",
        correctPlayer = "Romelu Lukaku"
    ),
    PlayerQuestionEntry(
        id = "morata",
        nationality = "Spain",
        position = "Striker",
        league = "Segunda División",
        trophies = "19",
        age = "34",
        correctPlayer = "Álvaro Morata"
    ),
    PlayerQuestionEntry(
        id = "isak",
        nationality = "Sweden",
        position = "Striker",
        league = "Premier League",
        trophies = "3",
        age = "27",
        correctPlayer = "Alexander Isak"
    ),
    PlayerQuestionEntry(
        id = "gyokeres",
        nationality = "Sweden",
        position = "Striker",
        league = "Premier League",
        trophies = "4",
        age = "28",
        correctPlayer = "Viktor Gyökeres"
    ),
    PlayerQuestionEntry(
        id = "luis_diaz",
        nationality = "Colombia",
        position = "Winger",
        league = "Bundesliga",
        trophies = "10",
        age = "29",
        correctPlayer = "Luis Díaz"
    ),
    PlayerQuestionEntry(
        id = "pulisic",
        nationality = "United States",
        position = "Winger",
        league = "Serie A",
        trophies = "8",
        age = "28",
        correctPlayer = "Christian Pulisic"
    ),
    PlayerQuestionEntry(
        id = "modric",
        nationality = "Croatia",
        position = "Midfielder",
        league = "Serie A",
        trophies = "34",
        age = "41",
        correctPlayer = "Luka Modrić"
    ),
    PlayerQuestionEntry(
        id = "de_bruyne",
        nationality = "Belgium",
        position = "Midfielder",
        league = "Serie A",
        trophies = "19",
        age = "35",
        correctPlayer = "Kevin De Bruyne"
    ),
    PlayerQuestionEntry(
        id = "rodri",
        nationality = "Spain",
        position = "Midfielder",
        league = "La Liga",
        trophies = "14",
        age = "30",
        correctPlayer = "Rodri"
    ),
    PlayerQuestionEntry(
        id = "pedri",
        nationality = "Spain",
        position = "Midfielder",
        league = "La Liga",
        trophies = "8",
        age = "24",
        correctPlayer = "Pedri"
    ),
    PlayerQuestionEntry(
        id = "gavi",
        nationality = "Spain",
        position = "Midfielder",
        league = "La Liga",
        trophies = "7",
        age = "22",
        correctPlayer = "Gavi"
    ),
    PlayerQuestionEntry(
        id = "valverde",
        nationality = "Uruguay",
        position = "Midfielder",
        league = "La Liga",
        trophies = "14",
        age = "28",
        correctPlayer = "Federico Valverde"
    ),
    PlayerQuestionEntry(
        id = "musiala",
        nationality = "Germany",
        position = "Midfielder",
        league = "Bundesliga",
        trophies = "11",
        age = "23",
        correctPlayer = "Jamal Musiala"
    ),
    PlayerQuestionEntry(
        id = "wirtz",
        nationality = "Germany",
        position = "Midfielder",
        league = "Premier League",
        trophies = "3",
        age = "23",
        correctPlayer = "Florian Wirtz"
    ),
    PlayerQuestionEntry(
        id = "odegaard",
        nationality = "Norway",
        position = "Midfielder",
        league = "Premier League",
        trophies = "4",
        age = "28",
        correctPlayer = "Martin Ødegaard"
    ),
    PlayerQuestionEntry(
        id = "rice",
        nationality = "England",
        position = "Midfielder",
        league = "Premier League",
        trophies = "3",
        age = "27",
        correctPlayer = "Declan Rice"
    ),
    PlayerQuestionEntry(
        id = "bruno_fernandes",
        nationality = "Portugal",
        position = "Midfielder",
        league = "Premier League",
        trophies = "5",
        age = "32",
        correctPlayer = "Bruno Fernandes"
    ),
    PlayerQuestionEntry(
        id = "bernardo_silva",
        nationality = "Portugal",
        position = "Midfielder",
        league = "La Liga",
        trophies = "18",
        age = "32",
        correctPlayer = "Bernardo Silva"
    ),
    PlayerQuestionEntry(
        id = "frenkie_de_jong",
        nationality = "Netherlands",
        position = "Midfielder",
        league = "La Liga",
        trophies = "8",
        age = "29",
        correctPlayer = "Frenkie de Jong"
    ),
    PlayerQuestionEntry(
        id = "kimmich",
        nationality = "Germany",
        position = "Midfielder",
        league = "Bundesliga",
        trophies = "23",
        age = "31",
        correctPlayer = "Joshua Kimmich"
    ),
    PlayerQuestionEntry(
        id = "barella",
        nationality = "Italy",
        position = "Midfielder",
        league = "Serie A",
        trophies = "8",
        age = "29",
        correctPlayer = "Nicolò Barella"
    ),
    PlayerQuestionEntry(
        id = "mac_allister",
        nationality = "Argentina",
        position = "Midfielder",
        league = "Premier League",
        trophies = "5",
        age = "28",
        correctPlayer = "Alexis Mac Allister"
    ),
    PlayerQuestionEntry(
        id = "enzo_fernandez",
        nationality = "Argentina",
        position = "Midfielder",
        league = "Premier League",
        trophies = "7",
        age = "25",
        correctPlayer = "Enzo Fernández"
    ),
    PlayerQuestionEntry(
        id = "casemiro",
        nationality = "Brazil",
        position = "Midfielder",
        league = "MLS",
        trophies = "22",
        age = "34",
        correctPlayer = "Casemiro"
    ),
    PlayerQuestionEntry(
        id = "van_dijk",
        nationality = "Netherlands",
        position = "Defender",
        league = "Premier League",
        trophies = "12",
        age = "35",
        correctPlayer = "Virgil van Dijk"
    ),
    PlayerQuestionEntry(
        id = "hakimi",
        nationality = "Morocco",
        position = "Defender",
        league = "Ligue 1",
        trophies = "11",
        age = "28",
        correctPlayer = "Achraf Hakimi"
    ),
    PlayerQuestionEntry(
        id = "trent",
        nationality = "England",
        position = "Defender",
        league = "La Liga",
        trophies = "9",
        age = "28",
        correctPlayer = "Trent Alexander-Arnold"
    ),
    PlayerQuestionEntry(
        id = "davies",
        nationality = "Canada",
        position = "Defender",
        league = "Bundesliga",
        trophies = "14",
        age = "26",
        correctPlayer = "Alphonso Davies"
    ),
    PlayerQuestionEntry(
        id = "ruben_dias",
        nationality = "Portugal",
        position = "Defender",
        league = "Premier League",
        trophies = "11",
        age = "29",
        correctPlayer = "Rúben Dias"
    ),
    PlayerQuestionEntry(
        id = "saliba",
        nationality = "France",
        position = "Defender",
        league = "Premier League",
        trophies = "3",
        age = "25",
        correctPlayer = "William Saliba"
    ),
    PlayerQuestionEntry(
        id = "courtois",
        nationality = "Belgium",
        position = "Goalkeeper",
        league = "La Liga",
        trophies = "21",
        age = "34",
        correctPlayer = "Thibaut Courtois"
    ),
    PlayerQuestionEntry(
        id = "alisson",
        nationality = "Brazil",
        position = "Goalkeeper",
        league = "Premier League",
        trophies = "9",
        age = "34",
        correctPlayer = "Alisson Becker"
    ),
    PlayerQuestionEntry(
        id = "donnarumma",
        nationality = "Italy",
        position = "Goalkeeper",
        league = "Premier League",
        trophies = "13",
        age = "27",
        correctPlayer = "Gianluigi Donnarumma"
    ),
    PlayerQuestionEntry(
        id = "emiliano_martinez",
        nationality = "Argentina",
        position = "Goalkeeper",
        league = "Premier League",
        trophies = "5",
        age = "34",
        correctPlayer = "Emiliano Martínez"
    ),
    PlayerQuestionEntry(
        id = "theo_hernandez",
        nationality = "France",
        position = "Defender",
        league = "Serie A",
        trophies = "5",
        age = "29",
        correctPlayer = "Theo Hernández"
    ),
    PlayerQuestionEntry(
        id = "bastoni",
        nationality = "Italy",
        position = "Defender",
        league = "Serie A",
        trophies = "7",
        age = "27",
        correctPlayer = "Alessandro Bastoni"
    ),
    PlayerQuestionEntry(
        id = "vitinha",
        nationality = "Portugal",
        position = "Midfielder",
        league = "Ligue 1",
        trophies = "11",
        age = "26",
        correctPlayer = "Vitinha"
    ),
    PlayerQuestionEntry(
        id = "gvardiol",
        nationality = "Croatia",
        position = "Defender",
        league = "Premier League",
        trophies = "7",
        age = "24",
        correctPlayer = "Joško Gvardiol"
    ),
    PlayerQuestionEntry(
        id = "calhanoglu",
        nationality = "Turkey",
        position = "Midfielder",
        league = "Serie A",
        trophies = "6",
        age = "32",
        correctPlayer = "Hakan Çalhanoğlu"
    ),
    PlayerQuestionEntry(
        id = "marquinhos",
        nationality = "Brazil",
        position = "Defender",
        league = "Ligue 1",
        trophies = "34",
        age = "32",
        correctPlayer = "Marquinhos"
    ),
    PlayerQuestionEntry(
        id = "oblak",
        nationality = "Slovenia",
        position = "Goalkeeper",
        league = "La Liga",
        trophies = "7",
        age = "33",
        correctPlayer = "Jan Oblak"
    ),
    PlayerQuestionEntry(
        id = "ter_stegen",
        nationality = "Germany",
        position = "Goalkeeper",
        league = "La Liga",
        trophies = "18",
        age = "34",
        correctPlayer = "Marc-André ter Stegen"
    ),
    PlayerQuestionEntry(
        id = "maignan",
        nationality = "France",
        position = "Goalkeeper",
        league = "Serie A",
        trophies = "4",
        age = "31",
        correctPlayer = "Mike Maignan"
    ),
    PlayerQuestionEntry(
        id = "reijnders",
        nationality = "Netherlands",
        position = "Midfielder",
        league = "Serie A",
        trophies = "2",
        age = "28",
        correctPlayer = "Tijjani Reijnders"
    ),
    PlayerQuestionEntry(
        id = "guirassy",
        nationality = "Guinea",
        position = "Striker",
        league = "Bundesliga",
        trophies = "1",
        age = "30",
        correctPlayer = "Serhou Guirassy"
    ),
    PlayerQuestionEntry(
        id = "vlahovic",
        nationality = "Serbia",
        position = "Striker",
        league = "Serie A",
        trophies = "3",
        age = "26",
        correctPlayer = "Dušan Vlahović"
    ),
    PlayerQuestionEntry(
        id = "dumfries",
        nationality = "Netherlands",
        position = "Defender",
        league = "Serie A",
        trophies = "6",
        age = "30",
        correctPlayer = "Denzel Dumfries"
    ),
    PlayerQuestionEntry(
        id = "robertson",
        nationality = "Scotland",
        position = "Defender",
        league = "Premier League",
        trophies = "9",
        age = "32",
        correctPlayer = "Andrew Robertson"
    ),
    PlayerQuestionEntry(
        id = "kubo",
        nationality = "Japan",
        position = "Winger",
        league = "La Liga",
        trophies = "2",
        age = "25",
        correctPlayer = "Takefusa Kubo"
    )
)

private val allPlayerQuestionEntries: List<PlayerQuestionEntry> by lazy {
    playerQuestionEntries + extraPlayerQuestionEntries
}

/**
 * Picks 3 distractors from [allPlayerQuestionEntries] whose (nationality, position, league)
 * stats do not collide with [entry] or with each other, ensuring only one option is correct.
 */
private fun buildUniquePlayerOptions(
    entry: PlayerQuestionEntry,
    random: Random
): List<String> {
    val usedSignatures = mutableSetOf(entry.statSignature())
    val distractors = mutableListOf<String>()

    for (candidate in allPlayerQuestionEntries.shuffled(random)) {
        if (distractors.size == 3) break
        if (candidate.correctPlayer.equals(entry.correctPlayer, ignoreCase = true)) continue
        val signature = candidate.statSignature()
        if (usedSignatures.add(signature)) {
            distractors.add(candidate.correctPlayer)
        }
    }

    return (distractors + entry.correctPlayer).shuffled(random)
}

private fun combinedPlayerQuestionEntries(): List<PlayerQuestionEntry> =
    LiveQuizRepository.mergeWithLive(
        modeId = "player",
        builtIn = allPlayerQuestionEntries,
        liveItems = LiveQuizRepository.livePlayerEntries,
        idOf = { it.id }
    )

/**
 * Builds all player questions with 3 randomized distractors that do not share
 * the same (nationality, position, league) stats as the correct player.
 */
fun generatePlayerQuestions(random: Random = Random(System.nanoTime())): List<PlayerQuestion> =
    combinedPlayerQuestionEntries().map { entry ->
        PlayerQuestion(
            id = entry.id,
            nationality = entry.nationality,
            position = entry.position,
            league = entry.league,
            trophies = entry.trophies,
            age = entry.age,
            correctPlayer = entry.correctPlayer,
            options = buildUniquePlayerOptions(entry, random)
        )
    }

/**
 * Builds a fresh randomized quiz round of up to [count] player questions where neither
 * questions in the same round nor options in the same question share identical
 * (nationality, position, league) stats.
 */
fun generatePlayerRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<PlayerQuestion> =
    allPlayerQuestionEntries
        .shuffled(random)
        .distinctBy { it.statSignature() }
        .take(count)
        .map { entry ->
            PlayerQuestion(
                id = entry.id,
                nationality = entry.nationality,
                position = entry.position,
                league = entry.league,
                trophies = entry.trophies,
                age = entry.age,
                correctPlayer = entry.correctPlayer,
                options = buildUniquePlayerOptions(entry, random)
            )
        }

/**
 * Returns the player questions with freshly randomized options on every access.
 */
val playerQuestions: List<PlayerQuestion>
    get() = generatePlayerQuestions()
