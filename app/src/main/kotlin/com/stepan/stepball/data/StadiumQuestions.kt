package com.stepan.stepball.data

import StadiumQuestion
import kotlin.random.Random

private data class StadiumQuestionEntry(
    val id: String,
    val league: String,
    val capacity: String,
    val opened: String,
    val nickname: String,
    val correctStadium: String
)

private val stadiumQuestionEntries: List<StadiumQuestionEntry> = listOf(
    StadiumQuestionEntry(
        id = "san_siro",
        league = "Serie A",
        capacity = "75,817",
        opened = "1926",
        nickname = "La Scala del Calcio",
        correctStadium = "San Siro"
    ),
    StadiumQuestionEntry(
        id = "camp_nou",
        league = "La Liga",
        capacity = "99,354",
        opened = "1957",
        nickname = "El Estadi",
        correctStadium = "Camp Nou"
    ),
    StadiumQuestionEntry(
        id = "anfield",
        league = "Premier League",
        capacity = "61,276",
        opened = "1884",
        nickname = "The Home of the Kop",
        correctStadium = "Anfield"
    ),
    StadiumQuestionEntry(
        id = "old_trafford",
        league = "Premier League",
        capacity = "74,310",
        opened = "1910",
        nickname = "Theatre of Dreams",
        correctStadium = "Old Trafford"
    ),
    StadiumQuestionEntry(
        id = "wembley",
        league = "England National Team",
        capacity = "90,000",
        opened = "2007",
        nickname = "Home of Football",
        correctStadium = "Wembley Stadium"
    ),
    StadiumQuestionEntry(
        id = "emirates",
        league = "Premier League",
        capacity = "60,704",
        opened = "2006",
        nickname = "Ashburton Grove",
        correctStadium = "Emirates Stadium"
    ),
    StadiumQuestionEntry(
        id = "etihad",
        league = "Premier League",
        capacity = "53,400",
        opened = "2003",
        nickname = "Eastlands",
        correctStadium = "Etihad Stadium"
    ),
    StadiumQuestionEntry(
        id = "stamford_bridge",
        league = "Premier League",
        capacity = "40,341",
        opened = "1877",
        nickname = "The Bridge",
        correctStadium = "Stamford Bridge"
    ),
    StadiumQuestionEntry(
        id = "tottenham_stadium",
        league = "Premier League",
        capacity = "62,850",
        opened = "2019",
        nickname = "New White Hart Lane",
        correctStadium = "Tottenham Hotspur Stadium"
    ),
    StadiumQuestionEntry(
        id = "st_james_park",
        league = "Premier League",
        capacity = "52,305",
        opened = "1892",
        nickname = "Cathedral on the Hill",
        correctStadium = "St James' Park"
    ),
    StadiumQuestionEntry(
        id = "villa_park",
        league = "Premier League",
        capacity = "42,657",
        opened = "1897",
        nickname = "B6 Fortress",
        correctStadium = "Villa Park"
    ),
    StadiumQuestionEntry(
        id = "goodison_park",
        league = "Premier League",
        capacity = "39,414",
        opened = "1892",
        nickname = "The Grand Old Lady",
        correctStadium = "Goodison Park"
    ),
    StadiumQuestionEntry(
        id = "craven_cottage",
        league = "Premier League",
        capacity = "24,500",
        opened = "1896",
        nickname = "The Cottage",
        correctStadium = "Craven Cottage"
    ),
    StadiumQuestionEntry(
        id = "elland_road",
        league = "Championship",
        capacity = "37,608",
        opened = "1897",
        nickname = "Fortress Elland Road",
        correctStadium = "Elland Road"
    ),
    StadiumQuestionEntry(
        id = "santiago_bernabeu",
        league = "La Liga",
        capacity = "81,044",
        opened = "1947",
        nickname = "La Casa Blanca",
        correctStadium = "Santiago Bernabéu"
    ),
    StadiumQuestionEntry(
        id = "metropolitano",
        league = "La Liga",
        capacity = "70,460",
        opened = "2017",
        nickname = "La Peineta",
        correctStadium = "Metropolitano Stadium"
    ),
    StadiumQuestionEntry(
        id = "san_mames",
        league = "La Liga",
        capacity = "53,289",
        opened = "2013",
        nickname = "La Catedral",
        correctStadium = "San Mamés"
    ),
    StadiumQuestionEntry(
        id = "mestalla",
        league = "La Liga",
        capacity = "49,430",
        opened = "1923",
        nickname = "The Bat's Nest",
        correctStadium = "Mestalla"
    ),
    StadiumQuestionEntry(
        id = "ramon_sanchez_pizjuan",
        league = "La Liga",
        capacity = "43,883",
        opened = "1958",
        nickname = "La Bombonera de Nervión",
        correctStadium = "Ramón Sánchez Pizjuán"
    ),
    StadiumQuestionEntry(
        id = "benito_villamarin",
        league = "La Liga",
        capacity = "60,721",
        opened = "1929",
        nickname = "Heliópolis",
        correctStadium = "Benito Villamarín"
    ),
    StadiumQuestionEntry(
        id = "reale_arena",
        league = "La Liga",
        capacity = "39,313",
        opened = "1993",
        nickname = "Anoeta",
        correctStadium = "Reale Arena"
    ),
    StadiumQuestionEntry(
        id = "stadio_olimpico",
        league = "Serie A",
        capacity = "70,634",
        opened = "1953",
        nickname = "Foro Italico",
        correctStadium = "Stadio Olimpico"
    ),
    StadiumQuestionEntry(
        id = "allianz_stadium",
        league = "Serie A",
        capacity = "41,507",
        opened = "2011",
        nickname = "Juventus Stadium",
        correctStadium = "Allianz Stadium"
    ),
    StadiumQuestionEntry(
        id = "diego_maradona",
        league = "Serie A",
        capacity = "54,726",
        opened = "1959",
        nickname = "Fuorigrotta",
        correctStadium = "Stadio Diego Armando Maradona"
    ),
    StadiumQuestionEntry(
        id = "artemio_franchi",
        league = "Serie A",
        capacity = "43,147",
        opened = "1931",
        nickname = "Campo di Marte",
        correctStadium = "Stadio Artemio Franchi"
    ),
    StadiumQuestionEntry(
        id = "luigi_ferraris",
        league = "Serie A",
        capacity = "36,599",
        opened = "1911",
        nickname = "Marassi",
        correctStadium = "Stadio Luigi Ferraris"
    ),
    StadiumQuestionEntry(
        id = "allianz_arena",
        league = "Bundesliga",
        capacity = "75,024",
        opened = "2005",
        nickname = "Schlauchboot",
        correctStadium = "Allianz Arena"
    ),
    StadiumQuestionEntry(
        id = "signal_iduna_park",
        league = "Bundesliga",
        capacity = "81,365",
        opened = "1974",
        nickname = "Westfalenstadion",
        correctStadium = "Signal Iduna Park"
    ),
    StadiumQuestionEntry(
        id = "olympiastadion_berlin",
        league = "2. Bundesliga",
        capacity = "74,475",
        opened = "1936",
        nickname = "The Olympic Oval",
        correctStadium = "Olympiastadion Berlin"
    ),
    StadiumQuestionEntry(
        id = "bayarena",
        league = "Bundesliga",
        capacity = "30,210",
        opened = "1958",
        nickname = "Haberland-Stadion",
        correctStadium = "BayArena"
    ),
    StadiumQuestionEntry(
        id = "deutsche_bank_park",
        league = "Bundesliga",
        capacity = "58,000",
        opened = "1925",
        nickname = "Waldstadion",
        correctStadium = "Deutsche Bank Park"
    ),
    StadiumQuestionEntry(
        id = "veltins_arena",
        league = "2. Bundesliga",
        capacity = "62,271",
        opened = "2001",
        nickname = "Arena AufSchalke",
        correctStadium = "Veltins-Arena"
    ),
    StadiumQuestionEntry(
        id = "volksparkstadion",
        league = "2. Bundesliga",
        capacity = "57,000",
        opened = "1953",
        nickname = "The People's Park",
        correctStadium = "Volksparkstadion"
    ),
    StadiumQuestionEntry(
        id = "weserstadion",
        league = "Bundesliga",
        capacity = "42,100",
        opened = "1947",
        nickname = "Stadium on the Weser",
        correctStadium = "Weserstadion"
    ),
    StadiumQuestionEntry(
        id = "alte_forsterei",
        league = "Bundesliga",
        capacity = "22,012",
        opened = "1920",
        nickname = "The Old Forester's House",
        correctStadium = "Stadion An der Alten Försterei"
    ),
    StadiumQuestionEntry(
        id = "stade_de_france",
        league = "France National Team",
        capacity = "81,338",
        opened = "1998",
        nickname = "Saint-Denis",
        correctStadium = "Stade de France"
    ),
    StadiumQuestionEntry(
        id = "parc_des_princes",
        league = "Ligue 1",
        capacity = "47,929",
        opened = "1972",
        nickname = "Princes' Park",
        correctStadium = "Parc des Princes"
    ),
    StadiumQuestionEntry(
        id = "stade_velodrome",
        league = "Ligue 1",
        capacity = "67,394",
        opened = "1937",
        nickname = "Le Volcan",
        correctStadium = "Stade Vélodrome"
    ),
    StadiumQuestionEntry(
        id = "groupama_stadium",
        league = "Ligue 1",
        capacity = "59,186",
        opened = "2016",
        nickname = "Parc OL",
        correctStadium = "Groupama Stadium"
    ),
    StadiumQuestionEntry(
        id = "stade_louis_ii",
        league = "Ligue 1",
        capacity = "16,360",
        opened = "1985",
        nickname = "The Rock's Arena",
        correctStadium = "Stade Louis II"
    ),
    StadiumQuestionEntry(
        id = "geoffroy_guichard",
        league = "Ligue 1",
        capacity = "41,965",
        opened = "1931",
        nickname = "Le Chaudron",
        correctStadium = "Stade Geoffroy-Guichard"
    ),
    StadiumQuestionEntry(
        id = "estadio_da_luz",
        league = "Primeira Liga",
        capacity = "64,642",
        opened = "2003",
        nickname = "A Catedral",
        correctStadium = "Estádio da Luz"
    ),
    StadiumQuestionEntry(
        id = "estadio_do_dragao",
        league = "Primeira Liga",
        capacity = "50,033",
        opened = "2003",
        nickname = "Dragon Stadium",
        correctStadium = "Estádio do Dragão"
    ),
    StadiumQuestionEntry(
        id = "jose_alvalade",
        league = "Primeira Liga",
        capacity = "50,095",
        opened = "2003",
        nickname = "The Lions' Den",
        correctStadium = "Estádio José Alvalade"
    ),
    StadiumQuestionEntry(
        id = "johan_cruyff_arena",
        league = "Eredivisie",
        capacity = "55,865",
        opened = "1996",
        nickname = "Amsterdam ArenA",
        correctStadium = "Johan Cruyff Arena"
    ),
    StadiumQuestionEntry(
        id = "de_kuip",
        league = "Eredivisie",
        capacity = "51,117",
        opened = "1937",
        nickname = "The Tub",
        correctStadium = "De Kuip"
    ),
    StadiumQuestionEntry(
        id = "philips_stadion",
        league = "Eredivisie",
        capacity = "35,000",
        opened = "1913",
        nickname = "Lightbulb Arena",
        correctStadium = "Philips Stadion"
    ),
    StadiumQuestionEntry(
        id = "celtic_park",
        league = "Scottish Premiership",
        capacity = "60,411",
        opened = "1892",
        nickname = "Paradise",
        correctStadium = "Celtic Park"
    ),
    StadiumQuestionEntry(
        id = "ibrox",
        league = "Scottish Premiership",
        capacity = "50,817",
        opened = "1899",
        nickname = "The Blue House",
        correctStadium = "Ibrox Stadium"
    ),
    StadiumQuestionEntry(
        id = "hampden_park",
        league = "Scotland National Team",
        capacity = "51,866",
        opened = "1903",
        nickname = "The Hampden Roar",
        correctStadium = "Hampden Park"
    ),
    StadiumQuestionEntry(
        id = "rams_park",
        league = "Süper Lig",
        capacity = "52,280",
        opened = "2011",
        nickname = "Welcome to Hell",
        correctStadium = "Rams Park"
    ),
    StadiumQuestionEntry(
        id = "karaiskakis",
        league = "Super League Greece",
        capacity = "33,334",
        opened = "1895",
        nickname = "The Castle of Piraeus",
        correctStadium = "Karaiskakis Stadium"
    ),
    StadiumQuestionEntry(
        id = "rajko_mitic",
        league = "Serbian SuperLiga",
        capacity = "53,000",
        opened = "1963",
        nickname = "Marakana",
        correctStadium = "Rajko Mitić Stadium"
    ),
    StadiumQuestionEntry(
        id = "puskas_arena",
        league = "Hungary National Team",
        capacity = "67,215",
        opened = "2019",
        nickname = "Magyar Fortress",
        correctStadium = "Puskás Aréna"
    ),
    StadiumQuestionEntry(
        id = "maracana",
        league = "Brasileirão",
        capacity = "78,838",
        opened = "1950",
        nickname = "Temple of Football",
        correctStadium = "Maracanã"
    ),
    StadiumQuestionEntry(
        id = "la_bombonera",
        league = "Argentine Primera",
        capacity = "54,000",
        opened = "1940",
        nickname = "The Chocolate Box",
        correctStadium = "La Bombonera"
    ),
    StadiumQuestionEntry(
        id = "monumental_buenos_aires",
        league = "Argentine Primera",
        capacity = "84,567",
        opened = "1938",
        nickname = "El Monumental",
        correctStadium = "Estadio Monumental Buenos Aires"
    ),
    StadiumQuestionEntry(
        id = "estadio_centenario",
        league = "Uruguay National Team",
        capacity = "60,235",
        opened = "1930",
        nickname = "First World Cup Final",
        correctStadium = "Estadio Centenario"
    ),
    StadiumQuestionEntry(
        id = "estadio_azteca",
        league = "Liga MX",
        capacity = "87,523",
        opened = "1966",
        nickname = "Coloso de Santa Úrsula",
        correctStadium = "Estadio Azteca"
    ),
    StadiumQuestionEntry(
        id = "rose_bowl",
        league = "International",
        capacity = "89,702",
        opened = "1922",
        nickname = "Granddaddy of Them All",
        correctStadium = "Rose Bowl"
    ),
    StadiumQuestionEntry(
        id = "lusail",
        league = "Qatar National Team",
        capacity = "88,966",
        opened = "2021",
        nickname = "The Golden Bowl",
        correctStadium = "Lusail Stadium"
    ),
    StadiumQuestionEntry(
        id = "fnb_stadium",
        league = "South Africa",
        capacity = "94,736",
        opened = "1989",
        nickname = "Soccer City",
        correctStadium = "FNB Stadium"
    ),
    StadiumQuestionEntry(
        id = "azadi",
        league = "Iran National Team",
        capacity = "78,116",
        opened = "1971",
        nickname = "Freedom Stadium",
        correctStadium = "Azadi Stadium"
    )
    // Will Add more stadiums here
)

private fun combinedStadiumEntries(): List<StadiumQuestionEntry> =
    LiveQuizRepository.mergeWithLive(
        modeId = "stadium",
        builtIn = stadiumQuestionEntries,
        liveItems = LiveQuizRepository.liveStadiumEntries.map {
            StadiumQuestionEntry(it.id, it.league, it.capacity, it.opened, it.nickname, it.correctStadium)
        },
        idOf = { it.id }
    )

/**
 * Builds all stadium questions with 3 freshly randomized distractors from [famousStadiumPool].
 */
fun generateStadiumQuestions(
    random: Random = Random(System.nanoTime())
): List<StadiumQuestion> =
    combinedStadiumEntries().map { entry ->
        StadiumQuestion(
            id = entry.id,
            league = entry.league,
            capacity = entry.capacity,
            opened = entry.opened,
            nickname = entry.nickname,
            correctStadium = entry.correctStadium,
            options = buildStadiumOptions(entry.correctStadium, random)
        )
    }

/**
 * Builds a fresh randomized quiz round of up to [count] stadium questions.
 */
fun generateStadiumRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<StadiumQuestion> =
    combinedStadiumEntries()
        .shuffled(random)
        .take(count)
        .map { entry ->
            StadiumQuestion(
                id = entry.id,
                league = entry.league,
                capacity = entry.capacity,
                opened = entry.opened,
                nickname = entry.nickname,
                correctStadium = entry.correctStadium,
                options = buildStadiumOptions(entry.correctStadium, random)
            )
        }

/**
 * Returns the stadium questions with freshly randomized options on every access.
 */
val stadiumQuestions: List<StadiumQuestion>
    get() = generateStadiumQuestions()
