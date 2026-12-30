package com.stepan.stepball.data

import StadiumQuestion
import com.stepan.stepball.model.CareerPathQuestion
import com.stepan.stepball.model.ImpostorQuestion
import com.stepan.stepball.model.MissingXiQuestion
import com.stepan.stepball.model.PlayerQuestion
import com.stepan.stepball.model.ScoreQuestion
import com.stepan.stepball.model.ShirtNumberQuestion
import com.stepan.stepball.model.TransferQuestion
import kotlin.random.Random

/**
 * Optional rich visual payload attached to Road to the Final questions so mixed stages render
 * the authentic original format of every quiz mode (Pitch XI, Jersey graphic, Transfer ticket,
 * Scoreboard, Career timeline, Scout dossier, Stadium spec, Impostor grid) with StepHub polish.
 */
sealed class RoadQuestionVisual {
    data class PlayerDossier(val question: PlayerQuestion) : RoadQuestionVisual()
    data class StadiumCard(val question: StadiumQuestion) : RoadQuestionVisual()
    data class CareerTimeline(val question: CareerPathQuestion) : RoadQuestionVisual()
    data class JerseyNumber(val question: ShirtNumberQuestion) : RoadQuestionVisual()
    data class MissingXiPitch(val question: MissingXiQuestion) : RoadQuestionVisual()
    data class TransferTicket(val question: TransferQuestion) : RoadQuestionVisual()
    data class ScoreboardMatch(val question: ScoreQuestion) : RoadQuestionVisual()
    data class ImpostorGrid(val question: ImpostorQuestion) : RoadQuestionVisual()

    val formatBadge: String
        get() = when (this) {
            is PlayerDossier -> "SCOUT DOSSIER"
            is StadiumCard -> "STADIUM SPEC"
            is CareerTimeline -> "CAREER PATH"
            is JerseyNumber -> "SHIRT NUMBER"
            is MissingXiPitch -> "STARTING XI"
            is TransferTicket -> "TRANSFER DEAL"
            is ScoreboardMatch -> "MATCHDAY SCORE"
            is ImpostorGrid -> "IMPOSTOR"
        }
}

/**
 * A single multiple-choice trivia question tied to a specific stadium, club, league, or tournament theme
 * inside StepHub's Road to the Final knockout tournament.
 */
data class RoadStageQuestion(
    val id: String,
    val prompt: String,
    val correctAnswer: String,
    val options: List<String>,
    val factNote: String,
    val visual: RoadQuestionVisual? = null
)

data class RawRoadQuestion(
    val id: String,
    val prompt: String,
    val correctAnswer: String,
    val wrongAnswers: List<String>,
    val factNote: String,
    val visual: RoadQuestionVisual? = null
)

enum class RoadStageTier(
    val stageNumber: Int,
    val stageLabel: String,
    val requiredTrophies: Int,
    val maxTrophies: Int = 60,
    val difficultyLabel: String,
    val questionTimeSeconds: Int,
    val stageBonusXp: Int,
    val nextRoundBannerTitle: String,
    val advanceButtonLabel: String
) {
    GROUP_STAGE(
        stageNumber = 1,
        stageLabel = "GROUP STAGE",
        requiredTrophies = 30,
        maxTrophies = 60,
        difficultyLabel = "Warm-up • Easy",
        questionTimeSeconds = 25,
        stageBonusXp = 100,
        nextRoundBannerTitle = "QUALIFIED FOR ROUND OF 16!",
        advanceButtonLabel = "Advance to Round of 16 →"
    ),
    ROUND_OF_16(
        stageNumber = 2,
        stageLabel = "ROUND OF 16",
        requiredTrophies = 40,
        maxTrophies = 60,
        difficultyLabel = "Knockout • Medium",
        questionTimeSeconds = 22,
        stageBonusXp = 150,
        nextRoundBannerTitle = "QUALIFIED FOR QUARTER-FINAL!",
        advanceButtonLabel = "Advance to Quarter-Final →"
    ),
    QUARTER_FINAL(
        stageNumber = 3,
        stageLabel = "QUARTER-FINAL",
        requiredTrophies = 40,
        maxTrophies = 60,
        difficultyLabel = "Pressure • Med–Hard",
        questionTimeSeconds = 18,
        stageBonusXp = 200,
        nextRoundBannerTitle = "QUALIFIED FOR SEMI-FINAL!",
        advanceButtonLabel = "Advance to Semi-Final →"
    ),
    SEMI_FINAL(
        stageNumber = 4,
        stageLabel = "SEMI-FINAL",
        requiredTrophies = 50,
        maxTrophies = 60,
        difficultyLabel = "Boss Duel • Hard",
        questionTimeSeconds = 15,
        stageBonusXp = 250,
        nextRoundBannerTitle = "QUALIFIED FOR THE FINAL!",
        advanceButtonLabel = "Advance to Final →"
    ),
    FINAL(
        stageNumber = 5,
        stageLabel = "FINAL",
        requiredTrophies = 50,
        maxTrophies = 60,
        difficultyLabel = "Championship • Elite",
        questionTimeSeconds = 14,
        stageBonusXp = 500,
        nextRoundBannerTitle = "CHAMPIONS CUP WINNER!",
        advanceButtonLabel = "Claim Trophy →"
    )
}

data class RoadThemePack(
    val id: String,
    val venueTag: String,        // Shown next to stage label, e.g. "San Siro", "Dortmund", "Wembley"
    val challengeTitle: String,  // Shown on stage card, e.g. "Milan & Inter Heritage"
    val categoryLabel: String,   // Stadium / Club / League / Tournament
    val preferredTiers: Set<RoadStageTier>,
    private val rawQuestions: List<RawRoadQuestion>
) {
    fun buildRound(count: Int = 6, random: Random = Random(System.nanoTime())): List<RoadStageQuestion> =
        rawQuestions
            .shuffled(random)
            .take(count.coerceAtMost(rawQuestions.size))
            .map { raw ->
                val distractors = raw.wrongAnswers.shuffled(random).take(3)
                RoadStageQuestion(
                    id = raw.id,
                    prompt = raw.prompt,
                    correctAnswer = raw.correctAnswer,
                    options = (distractors + raw.correctAnswer).shuffled(random),
                    factNote = raw.factNote,
                    visual = raw.visual
                )
            }

    val questionCount: Int get() = rawQuestions.size
}

private val baseRoadToFinalThemePacks: List<RoadThemePack> = listOf(
    // 1. SAN SIRO (AC Milan & Inter Milan)
    RoadThemePack(
        id = "san_siro",
        venueTag = "San Siro",
        challengeTitle = "Milan & Inter Heritage",
        categoryLabel = "Stadium & Clubs",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "ss_1",
                "Which two clubs share the iconic San Siro stadium?",
                "AC Milan & Inter Milan",
                listOf("AC Milan & Juventus", "Inter Milan & Atalanta", "AC Milan & Roma"),
                "AC Milan and Inter have co-hosted the San Siro since 1947."
            ),
            RawRoadQuestion(
                "ss_2",
                "What is the official alternate name of the San Siro stadium?",
                "Stadio Giuseppe Meazza",
                listOf("Stadio Paolo Maldini", "Stadio Silvio Berlusconi", "Stadio Giacinto Facchetti"),
                "It was renamed in 1980 in honor of two-time World Cup winner Giuseppe Meazza."
            ),
            RawRoadQuestion(
                "ss_3",
                "What is the famous name of the derby contested between AC Milan and Inter?",
                "Derby della Madonnina",
                listOf("Derby d'Italia", "Derby della Mole", "Derby della Capitale"),
                "Named after the golden statue of the Virgin Mary atop Milan's Duomo."
            ),
            RawRoadQuestion(
                "ss_4",
                "Which legendary AC Milan defender wore number 3 and spent his entire 25-year career at the club?",
                "Paolo Maldini",
                listOf("Franco Baresi", "Alessandro Nesta", "Cafu"),
                "Maldini made 902 appearances for AC Milan and won five European Cups."
            ),
            RawRoadQuestion(
                "ss_5",
                "Which Inter Milan captain lifted the 2010 Champions League trophy to complete Italy's first treble?",
                "Javier Zanetti",
                listOf("Marco Materazzi", "Esteban Cambiasso", "Wesley Sneijder"),
                "Zanetti captained José Mourinho's Inter to Serie A, Coppa Italia, and UCL glory in 2010."
            ),
            RawRoadQuestion(
                "ss_6",
                "How many European Cup / Champions League titles has AC Milan won?",
                "7",
                listOf("5", "6", "9"),
                "AC Milan's 7 titles are second only to Real Madrid in European Cup history."
            ),
            RawRoadQuestion(
                "ss_7",
                "Which Brazilian playmaker won the 2007 Ballon d'Or while starring at San Siro for AC Milan?",
                "Kaká",
                listOf("Ronaldinho", "Ronaldo Nazário", "Adriano"),
                "Kaká top-scored in the 2006–07 Champions League with 10 goals."
            ),
            RawRoadQuestion(
                "ss_8",
                "Which striker famously played for BOTH Inter Milan and AC Milan, winning Serie A titles with each?",
                "Zlatan Ibrahimović",
                listOf("Andriy Shevchenko", "Diego Milito", "Filippo Inzaghi"),
                "Ibrahimović won 3 Scudetti with Inter and 2 with AC Milan across two spells."
            )
        )
    ),

    // 2. SIGNAL IDUNA PARK / DORTMUND
    RoadThemePack(
        id = "dortmund",
        venueTag = "Dortmund",
        challengeTitle = "Signal Iduna Park Quiz",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "bvb_1",
                "What is the famous nickname of Borussia Dortmund's massive south terrace?",
                "The Yellow Wall",
                listOf("The Black Fortress", "The Ruhr Curve", "The Signal Stand"),
                "Die Gelbe Wand holds nearly 25,000 standing fans—the largest standing terrace in Europe."
            ),
            RawRoadQuestion(
                "bvb_2",
                "What was Signal Iduna Park's traditional name before sponsorship?",
                "Westfalenstadion",
                listOf("Olympiastadion", "Volksparkstadion", "RheinEnergieStadion"),
                "Opened in 1974 for the World Cup, fans still widely call it Westfalenstadion."
            ),
            RawRoadQuestion(
                "bvb_3",
                "Which club did Borussia Dortmund beat 3–1 to win the 1997 UEFA Champions League?",
                "Juventus",
                listOf("AC Milan", "Bayern Munich", "Ajax"),
                "Karl-Heinz Riedle scored twice and Lars Ricken chipped Angelo Peruzzi seconds after coming on."
            ),
            RawRoadQuestion(
                "bvb_4",
                "Which manager led Dortmund to back-to-back Bundesliga titles in 2011 and 2012?",
                "Jürgen Klopp",
                listOf("Thomas Tuchel", "Ottmar Hitzfeld", "Edin Terzić"),
                "Klopp's gegenpressing side also won the 2012 DFB-Pokal 5–2 against Bayern."
            ),
            RawRoadQuestion(
                "bvb_5",
                "How many goals did Robert Lewandowski score for Dortmund in the 2013 UCL semi-final first leg vs Real Madrid?",
                "4",
                listOf("2", "3", "5"),
                "Lewandowski became the first player to score four goals in a Champions League semi-final."
            ),
            RawRoadQuestion(
                "bvb_6",
                "Which Norwegian striker scored 86 goals in just 89 appearances for Borussia Dortmund?",
                "Erling Haaland",
                listOf("Alexander Sørloth", "Martin Ødegaard", "Ole Gunnar Solskjær"),
                "Haaland scored a 23-minute hat-trick off the bench on his Bundesliga debut in January 2020."
            ),
            RawRoadQuestion(
                "bvb_7",
                "Which club legend and long-time captain left Dortmund after the 2024 Champions League final?",
                "Marco Reus",
                listOf("Mats Hummels", "Łukasz Piszczek", "Roman Weidenfeller"),
                "Reus made 429 appearances for his boyhood club across 12 seasons."
            ),
            RawRoadQuestion(
                "bvb_8",
                "What is the name of the fierce local derby between Borussia Dortmund and Schalke 04?",
                "Revierderby",
                listOf("Der Klassiker", "Nordderby", "Rheinderby"),
                "Named after the Ruhr industrial region (Revier), it is Germany's fiercest regional rivalry."
            )
        )
    ),

    // 3. ANFIELD / LIVERPOOL
    RoadThemePack(
        id = "anfield",
        venueTag = "Anfield",
        challengeTitle = "Anfield & Kop Legends",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "anf_1",
                "What is the name of Liverpool's famous anthem sung before kickoff at Anfield?",
                "You'll Never Walk Alone",
                listOf("Blue Moon", "Glory Glory", "I'm Forever Blowing Bubbles"),
                "Adopted from Gerry and the Pacemakers in 1963, it is also engraved on the Shankly Gates."
            ),
            RawRoadQuestion(
                "anf_2",
                "Which Liverpool club did Anfield originally belong to before Liverpool FC was founded in 1892?",
                "Everton",
                listOf("Tranmere Rovers", "Blackburn Rovers", "Preston North End"),
                "Everton moved across Stanley Park to Goodison Park after a rent dispute at Anfield."
            ),
            RawRoadQuestion(
                "anf_3",
                "What was the famous scoreline when Liverpool overturned a 3–0 deficit against Barcelona at Anfield in 2019?",
                "4–0",
                listOf("3–0", "4–1", "5–1"),
                "Divock Origi and Georginio Wijnaldum scored two each, capped by Trent's quick corner."
            ),
            RawRoadQuestion(
                "anf_4",
                "Who is Liverpool's all-time leading goalscorer in the Premier League era?",
                "Mohamed Salah",
                listOf("Robbie Fowler", "Steven Gerrard", "Michael Owen"),
                "Salah surpassed Robbie Fowler's 128 Premier League goals for Liverpool in 2023."
            ),
            RawRoadQuestion(
                "anf_5",
                "Which iconic sign hangs above the players' tunnel at Anfield?",
                "This Is Anfield",
                listOf("Welcome to the Kop", "Fortress Anfield", "Never Walk Alone"),
                "Bill Shankly installed it to remind visitors who they were playing."
            ),
            RawRoadQuestion(
                "anf_6",
                "In which city did Liverpool come back from 3–0 down at halftime to win the 2005 Champions League?",
                "Istanbul",
                listOf("Athens", "Rome", "Paris"),
                "Liverpool scored three goals in six minutes before beating AC Milan on penalties."
            ),
            RawRoadQuestion(
                "anf_7",
                "Which Dutch manager won the 2024–25 Premier League title in his very first season at Anfield?",
                "Arne Slot",
                listOf("Erik ten Hag", "Ronald Koeman", "Giovanni van Bronckhorst"),
                "Arne Slot succeeded Jürgen Klopp and immediately led Liverpool to their 20th English top-flight title."
            ),
            RawRoadQuestion(
                "anf_8",
                "Who is Liverpool's all-time top goalscorer across all competitions with 346 goals?",
                "Ian Rush",
                listOf("Kenny Dalglish", "Roger Hunt", "Mohamed Salah"),
                "Welsh striker Ian Rush scored 346 goals across two prolific spells at Anfield."
            )
        )
    ),

    // 4. SANTIAGO BERNABÉU / REAL MADRID
    RoadThemePack(
        id = "bernabeu",
        venueTag = "Bernabéu",
        challengeTitle = "Real Madrid Royalty",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.ROUND_OF_16, RoadStageTier.QUARTER_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "rm_1",
                "Who is Real Madrid's all-time top goalscorer with 450 goals in 438 games?",
                "Cristiano Ronaldo",
                listOf("Karim Benzema", "Raúl", "Alfredo Di Stéfano"),
                "Ronaldo averaged over a goal per game during nine seasons at the Bernabéu."
            ),
            RawRoadQuestion(
                "rm_2",
                "How many UEFA Champions League / European Cup trophies had Real Madrid won after the 2024 final?",
                "15",
                listOf("13", "14", "16"),
                "Real Madrid won their 15th European title by beating Borussia Dortmund 2–0 at Wembley."
            ),
            RawRoadQuestion(
                "rm_3",
                "Which iconic Real Madrid defender headed the 92:48 equalizer in the 2014 Champions League final?",
                "Sergio Ramos",
                listOf("Pepe", "Raphaël Varane", "Marcelo"),
                "Ramos's stoppage-time header forced extra time as Madrid beat Atlético 4–1 for La Décima."
            ),
            RawRoadQuestion(
                "rm_4",
                "Which manager won three consecutive Champions League titles with Real Madrid from 2016 to 2018?",
                "Zinedine Zidane",
                listOf("Carlo Ancelotti", "Vicente del Bosque", "José Mourinho"),
                "Zidane remains the only manager to win three straight Champions League trophies."
            ),
            RawRoadQuestion(
                "rm_5",
                "Which Croatian midfielder won the 2018 Ballon d'Or while orchestrating play at the Bernabéu?",
                "Luka Modrić",
                listOf("Toni Kroos", "Mateo Kovačić", "Ivan Rakitić"),
                "Modrić broke the Messi–Ronaldo Ballon d'Or streak and won 6 UCL titles with Madrid."
            ),
            RawRoadQuestion(
                "rm_6",
                "Against which club did Rodrygo score two stoppage-time goals in the 2022 UCL semi-final at the Bernabéu?",
                "Manchester City",
                listOf("Chelsea", "Paris Saint-Germain", "Liverpool"),
                "Rodrygo struck in the 90th and 91st minutes before Benzema sealed the 6–5 aggregate comeback."
            ),
            RawRoadQuestion(
                "rm_7",
                "Which club legend won five consecutive European Cups with Real Madrid from 1956 to 1960?",
                "Alfredo Di Stéfano",
                listOf("Emilio Butragueño", "Hugo Sánchez", "Fernando Hierro"),
                "Di Stéfano scored in all five consecutive European Cup finals."
            ),
            RawRoadQuestion(
                "rm_8",
                "In which year did the Santiago Bernabéu stadium originally open?",
                "1947",
                listOf("1929", "1958", "1964"),
                "Opened in December 1947 as Nuevo Estadio Chamartín, it was later named after club president Santiago Bernabéu."
            )
        )
    ),

    // 5. CAMP NOU / FC BARCELONA
    RoadThemePack(
        id = "camp_nou",
        venueTag = "Camp Nou",
        challengeTitle = "Barça & La Masia",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.ROUND_OF_16, RoadStageTier.QUARTER_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "fcb_1",
                "What is the famous name of FC Barcelona's world-renowned youth academy?",
                "La Masia",
                listOf("La Fábrica", "Valdebebas", "Lezama"),
                "La Masia produced Messi, Xavi, Iniesta, Busquets, Puyol, and Lamine Yamal."
            ),
            RawRoadQuestion(
                "fcb_2",
                "How many goals did Lionel Messi score for FC Barcelona across all competitions?",
                "672",
                listOf("548", "610", "725"),
                "Messi's 672 goals for one club shattered Pelé's long-standing Santos record."
            ),
            RawRoadQuestion(
                "fcb_3",
                "What was the famous scoreline of 'La Remontada' when Barcelona eliminated PSG at Camp Nou in 2017?",
                "6–1",
                listOf("5–0", "5–1", "6–2"),
                "Sergi Roberto netted the 95th-minute winner to overturn a 4–0 first-leg deficit."
            ),
            RawRoadQuestion(
                "fcb_4",
                "What is FC Barcelona's famous Catalan club motto painted across the Camp Nou seats?",
                "Més que un club",
                listOf("Hala Barça", "Força Catalunya", "Sempre Blaugrana"),
                "'More than a club' reflects Barcelona's cultural identity and member-owned heritage."
            ),
            RawRoadQuestion(
                "fcb_5",
                "Which trio of forwards was nicknamed 'MSN' during Barcelona's 2014–15 treble season?",
                "Messi, Suárez, Neymar",
                listOf("Messi, Sánchez, Neymar", "Messi, Eto'o, Henry", "Messi, Villa, Pedro"),
                "MSN scored a combined 122 goals in all competitions during the 2014–15 campaign."
            ),
            RawRoadQuestion(
                "fcb_6",
                "Which manager won all six possible trophies (the sextuple) with Barcelona in 2009?",
                "Pep Guardiola",
                listOf("Luis Enrique", "Frank Rijkaard", "Johan Cruyff"),
                "Guardiola's Barça won La Liga, Copa del Rey, UCL, Spanish Super Cup, UEFA Super Cup, and Club World Cup."
            ),
            RawRoadQuestion(
                "fcb_7",
                "Who became the youngest player to score in La Liga and European Championship history after graduating from La Masia?",
                "Lamine Yamal",
                listOf("Ansu Fati", "Gavi", "Pedri"),
                "Lamine Yamal debuted for Barcelona at 15 and starred for Spain at Euro 2024."
            ),
            RawRoadQuestion(
                "fcb_8",
                "Which Dutch visionary brought Total Football to Barcelona both as a player and Dream Team manager?",
                "Johan Cruyff",
                listOf("Ronald Koeman", "Louis van Gaal", "Frank Rijkaard"),
                "Cruyff won Barcelona's first European Cup as manager at Wembley in 1992."
            )
        )
    ),

    // 6. ALLIANZ ARENA / BAYERN MUNICH
    RoadThemePack(
        id = "allianz_arena",
        venueTag = "Allianz Arena",
        challengeTitle = "Bavarian Dominance",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.QUARTER_FINAL, RoadStageTier.SEMI_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "bay_1",
                "Which famous architectural feature makes the exterior of the Allianz Arena instantly recognizable?",
                "Color-changing inflated ETFE panels",
                listOf("A retractable wooden roof", "Four towering corner floodlights", "A moat surrounding the pitch"),
                "Its 2,760 ETFE air panels glow red for Bayern Munich and white for the German national team."
            ),
            RawRoadQuestion(
                "bay_2",
                "How many goals did Robert Lewandowski score in the 2020–21 Bundesliga season to break Gerd Müller's record?",
                "41",
                listOf("38", "40", "44"),
                "Lewandowski scored his 41st goal in the 90th minute of the final matchday against Augsburg."
            ),
            RawRoadQuestion(
                "bay_3",
                "Which club beat Bayern Munich in the 2012 Champions League final held inside the Allianz Arena itself?",
                "Chelsea",
                listOf("Inter Milan", "Real Madrid", "Borussia Dortmund"),
                "Didier Drogba equalized in the 88th minute and converted the winning penalty in Munich."
            ),
            RawRoadQuestion(
                "bay_4",
                "Which winger duo was famously nicknamed 'Robbery' at Bayern Munich?",
                "Arjen Robben & Franck Ribéry",
                listOf("Serge Gnabry & Kingsley Coman", "Leroy Sané & Jamal Musiala", "Thomas Müller & Mario Gómez"),
                "Robben and Ribéry powered Bayern for a decade, peaking with the 2013 treble."
            ),
            RawRoadQuestion(
                "bay_5",
                "Under which manager did Bayern Munich win EVERY single match in the 2019–20 Champions League?",
                "Hansi Flick",
                listOf("Jupp Heynckes", "Pep Guardiola", "Julian Nagelsmann"),
                "Flick's Bayern won 11 out of 11 UCL games, including an 8–2 quarter-final against Barcelona."
            ),
            RawRoadQuestion(
                "bay_6",
                "Which Bayern Munich legend was known as 'Der Kaiser'?",
                "Franz Beckenbauer",
                listOf("Gerd Müller", "Oliver Kahn", "Lothar Matthäus"),
                "Beckenbauer pioneered the sweeper role and captained Bayern to three straight European Cups."
            ),
            RawRoadQuestion(
                "bay_7",
                "How many consecutive Bundesliga titles did Bayern Munich win between 2013 and 2023?",
                "11",
                listOf("9", "10", "13"),
                "Bayern's 11-year run ended in 2023–24 when Bayer Leverkusen went unbeaten."
            ),
            RawRoadQuestion(
                "bay_8",
                "Which English striker joined Bayern Munich in 2023 and won the 2023–24 European Golden Shoe with 36 Bundesliga goals?",
                "Harry Kane",
                listOf("Jude Bellingham", "Jadon Sancho", "Eric Dier"),
                "Kane shattered the record for most goals in a debut Bundesliga season."
            )
        )
    ),

    // 7. OLD TRAFFORD / MANCHESTER UNITED
    RoadThemePack(
        id = "old_trafford",
        venueTag = "Old Trafford",
        challengeTitle = "Theatre of Dreams",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "ot_1",
                "What famous nickname did Sir Bobby Charlton give to Old Trafford?",
                "The Theatre of Dreams",
                listOf("The Red Cauldron", "The Fortress of Manchester", "The Stretford Palace"),
                "Old Trafford has been Manchester United's home since 1910."
            ),
            RawRoadQuestion(
                "ot_2",
                "Who is Manchester United's all-time top goalscorer with 253 goals?",
                "Wayne Rooney",
                listOf("Bobby Charlton", "Denis Law", "Cristiano Ronaldo"),
                "Rooney surpassed Sir Bobby Charlton's 249-goal record with a free-kick at Stoke in 2017."
            ),
            RawRoadQuestion(
                "ot_3",
                "Which two players scored the stoppage-time goals in Manchester United's 1999 Champions League final comeback?",
                "Teddy Sheringham & Ole Gunnar Solskjær",
                listOf("Dwight Yorke & Andy Cole", "David Beckham & Ryan Giggs", "Roy Keane & Paul Scholes"),
                "United scored in the 91st and 93rd minutes at Camp Nou to beat Bayern 2–1 and seal the Treble."
            ),
            RawRoadQuestion(
                "ot_4",
                "How many Premier League titles did Sir Alex Ferguson win with Manchester United?",
                "13",
                listOf("10", "11", "15"),
                "Ferguson retired in 2013 with 38 total trophies across 26 years at Old Trafford."
            ),
            RawRoadQuestion(
                "ot_5",
                "Which iconic French forward wore the popped-collar #7 shirt at Old Trafford in the 1990s?",
                "Eric Cantona",
                listOf("David Ginola", "Thierry Henry", "Patrice Evra"),
                "Cantona won four Premier League titles in five seasons and was dubbed 'King Eric'."
            ),
            RawRoadQuestion(
                "ot_6",
                "What is the name of the famous west stand behind the goal at Old Trafford?",
                "The Stretford End",
                listOf("The Holte End", "The Shed End", "The Clock End"),
                "The Stretford End is traditionally home to United's loudest supporters."
            ),
            RawRoadQuestion(
                "ot_7",
                "Which English club did Manchester United beat on penalties in the 2008 Champions League final in Moscow?",
                "Chelsea",
                listOf("Arsenal", "Liverpool", "Tottenham Hotspur"),
                "Edwin van der Sar saved Nicolas Anelka's spot-kick to clinch United's third European Cup."
            ),
            RawRoadQuestion(
                "ot_8",
                "What was the famous group of 1992 FA Youth Cup winners—including Beckham, Scholes, Giggs, and Neville—called?",
                "Class of '92",
                listOf("The Busby Babes", "The Red Academy", "The Fergie Six"),
                "The Class of '92 formed the spine of United's dominance for over a decade."
            )
        )
    ),

    // 8. WEMBLEY STADIUM
    RoadThemePack(
        id = "wembley",
        venueTag = "Wembley",
        challengeTitle = "Home of Football Finals",
        categoryLabel = "Stadium & Finals",
        preferredTiers = setOf(RoadStageTier.SEMI_FINAL, RoadStageTier.FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "wem_1",
                "Which iconic architectural feature towers 133 meters over the rebuilt Wembley Stadium?",
                "The Wembley Arch",
                listOf("The Twin Towers", "The Crown Spire", "The Royal Dome"),
                "The steel arch replaced the original Twin Towers when the new Wembley opened in 2007."
            ),
            RawRoadQuestion(
                "wem_2",
                "Who scored a famous hat-trick for England in the 1966 World Cup final at Wembley?",
                "Geoff Hurst",
                listOf("Bobby Charlton", "Jimmy Greaves", "Roger Hunt"),
                "Hurst was the only player with a World Cup final hat-trick for 56 years until Kylian Mbappé in 2022."
            ),
            RawRoadQuestion(
                "wem_3",
                "Which national team won UEFA Euro 2020 on penalties at Wembley Stadium?",
                "Italy",
                listOf("England", "Spain", "France"),
                "Gianluigi Donnarumma saved Jadon Sancho and Bukayo Saka's penalties to crown Italy champions."
            ),
            RawRoadQuestion(
                "wem_4",
                "How many European Cup / Champions League finals has Wembley (old and new combined) hosted?",
                "8",
                listOf("5", "6", "10"),
                "Wembley hosted finals in 1963, 1968, 1971, 1978, 1992, 2011, 2013, and 2024—more than any other venue."
            ),
            RawRoadQuestion(
                "wem_5",
                "Who scored the 89th-minute winner for Bayern Munich against Dortmund in the 2013 UCL final at Wembley?",
                "Arjen Robben",
                listOf("Mario Mandžukić", "Thomas Müller", "Bastian Schweinsteiger"),
                "Robben slotted past Roman Weidenfeller to seal Bayern's 2–1 victory."
            ),
            RawRoadQuestion(
                "wem_6",
                "Which club defeated Manchester United 3–1 in the 2011 Champions League final at Wembley?",
                "FC Barcelona",
                listOf("Real Madrid", "Inter Milan", "Chelsea"),
                "Pedro, Messi, and David Villa scored in one of the greatest team performances in final history."
            ),
            RawRoadQuestion(
                "wem_7",
                "Which club won the 2024 Champions League final 2–0 at Wembley with goals from Carvajal and Vinícius Jr.?",
                "Real Madrid",
                listOf("Manchester City", "Bayern Munich", "Arsenal"),
                "Dani Carvajal headed the opener from a Toni Kroos corner in Kroos's final club game."
            ),
            RawRoadQuestion(
                "wem_8",
                "What is the approximate seating capacity of Wembley Stadium, the largest in the UK?",
                "90,000",
                listOf("75,000", "80,000", "105,000"),
                "Wembley holds 90,000 spectators and hosts the FA Cup, League Cup, and England internationals."
            )
        )
    ),

    // 9. ETIHAD STADIUM / MANCHESTER CITY
    RoadThemePack(
        id = "etihad",
        venueTag = "Etihad",
        challengeTitle = "Manchester City Era",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.ROUND_OF_16, RoadStageTier.QUARTER_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "mci_1",
                "At what exact timestamp did Sergio Agüero score the 2012 Premier League title-winning goal against QPR?",
                "93:20",
                listOf("90:45", "92:10", "94:55"),
                "Agüero's strike sealed City's first top-flight title in 44 years on goal difference."
            ),
            RawRoadQuestion(
                "mci_2",
                "How many points did Manchester City record in their historic 2017–18 'Centurions' Premier League season?",
                "100",
                listOf("97", "98", "102"),
                "Gabriel Jesus's 94th-minute goal at Southampton took City to an unprecedented 100 points."
            ),
            RawRoadQuestion(
                "mci_3",
                "Who scored the winning goal for Manchester City in the 2023 Champions League final against Inter?",
                "Rodri",
                listOf("Erling Haaland", "İlkay Gündoğan", "Bernardo Silva"),
                "Rodri curled home in the 68th minute in Istanbul to complete City's historic Treble."
            ),
            RawRoadQuestion(
                "mci_4",
                "How many Premier League goals did Erling Haaland score in his record-breaking 2022–23 debut season?",
                "36",
                listOf("32", "34", "38"),
                "Haaland broke the single-season Premier League record previously held by Alan Shearer and Andy Cole (34)."
            ),
            RawRoadQuestion(
                "mci_5",
                "How many consecutive Premier League titles did Manchester City win from 2020–21 to 2023–24?",
                "4",
                listOf("3", "5", "6"),
                "City became the first English men's club in history to win four top-flight titles in a row."
            ),
            RawRoadQuestion(
                "mci_6",
                "Which Belgian playmaker won two PFA Players' Player of the Year awards and holds City's assist records?",
                "Kevin De Bruyne",
                listOf("Eden Hazard", "Jérémy Doku", "Vincent Kompany"),
                "De Bruyne also equaled Thierry Henry's single-season Premier League record of 20 assists in 2019–20."
            ),
            RawRoadQuestion(
                "mci_7",
                "For which multi-sport event was the Etihad Stadium (City of Manchester Stadium) originally built in 2002?",
                "The Commonwealth Games",
                listOf("The Olympic Games", "UEFA Euro 1996", "The Rugby World Cup"),
                "Manchester City moved in from Maine Road in 2003 after the track was converted into seating."
            ),
            RawRoadQuestion(
                "mci_8",
                "Which City captain scored a famous 30-yard thunderbolt against Leicester to help clinch the 2018–19 title?",
                "Vincent Kompany",
                listOf("David Silva", "Fernandinho", "Yaya Touré"),
                "Kompany's strike came in his final home match at the Etihad Stadium."
            )
        )
    ),

    // 10. STAMFORD BRIDGE / CHELSEA
    RoadThemePack(
        id = "stamford_bridge",
        venueTag = "Stamford Bridge",
        challengeTitle = "Blues of West London",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "che_1",
                "Who is Chelsea's all-time leading goalscorer with 211 goals from midfield?",
                "Frank Lampard",
                listOf("Didier Drogba", "Bobby Tambling", "Eden Hazard"),
                "Lampard scored double-digit Premier League goals in 10 consecutive seasons."
            ),
            RawRoadQuestion(
                "che_2",
                "How few goals did Chelsea concede during José Mourinho's record-breaking 2004–05 Premier League season?",
                "15",
                listOf("19", "22", "12"),
                "Petr Čech kept 24 clean sheets as Chelsea conceded just 15 goals in 38 league matches."
            ),
            RawRoadQuestion(
                "che_3",
                "Who scored the only goal in Chelsea's 1–0 win over Manchester City in the 2021 Champions League final?",
                "Kai Havertz",
                listOf("Mason Mount", "Timo Werner", "N'Golo Kanté"),
                "Mason Mount threaded a sublime through-ball for Havertz to round Ederson in Porto."
            ),
            RawRoadQuestion(
                "che_4",
                "Which Chelsea manager oversaw the 2012 Champions League triumph as interim boss?",
                "Roberto Di Matteo",
                listOf("Carlo Ancelotti", "Thomas Tuchel", "Antonio Conte"),
                "Di Matteo took over in March 2012 and won both the FA Cup and Champions League."
            ),
            RawRoadQuestion(
                "che_5",
                "What is the famous south stand at Stamford Bridge known as?",
                "The Shed End",
                listOf("The Matthew Harding Stand", "The Holte End", "The North Bank"),
                "The Shed End has been the spiritual home of Chelsea's most vocal supporters for decades."
            ),
            RawRoadQuestion(
                "che_6",
                "Which Belgian winger won the 2014–15 PFA Player of the Year award while dazzling at Stamford Bridge?",
                "Eden Hazard",
                listOf("Romelu Lukaku", "Thibaut Courtois", "Kevin De Bruyne"),
                "Hazard won two Premier League titles and two Europa Leagues with Chelsea."
            ),
            RawRoadQuestion(
                "che_7",
                "Which long-serving Chelsea captain wore #26 and lifted five Premier League trophies?",
                "John Terry",
                listOf("César Azpilicueta", "Marcel Desailly", "Ashley Cole"),
                "Terry made 717 appearances for Chelsea across 19 senior seasons."
            ),
            RawRoadQuestion(
                "che_8",
                "Which English forward joined Chelsea from Man City in 2023 and immediately won PFA Young Player of the Year?",
                "Cole Palmer",
                listOf("Raheem Sterling", "Noni Madueke", "Conor Gallagher"),
                "Palmer scored 22 Premier League goals and provided 11 assists in his debut Chelsea season."
            )
        )
    ),

    // 11. PARC DES PRINCES / PSG
    RoadThemePack(
        id = "parc_des_princes",
        venueTag = "Parc des Princes",
        challengeTitle = "Parisian Nights",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.ROUND_OF_16, RoadStageTier.QUARTER_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "psg_1",
                "Who is Paris Saint-Germain's all-time leading goalscorer with 256 goals?",
                "Kylian Mbappé",
                listOf("Edinson Cavani", "Zlatan Ibrahimović", "Neymar"),
                "Mbappé passed Cavani's 200-goal record in March 2023 before departing in 2024."
            ),
            RawRoadQuestion(
                "psg_2",
                "What world-record transfer fee did PSG pay Barcelona to sign Neymar in August 2017?",
                "€222 million",
                listOf("€180 million", "€200 million", "€250 million"),
                "PSG activated Neymar's €222m release clause—still the highest fee in football history."
            ),
            RawRoadQuestion(
                "psg_3",
                "Which club defeated PSG 1–0 in the 2020 Champions League final in Lisbon?",
                "Bayern Munich",
                listOf("Real Madrid", "Liverpool", "Chelsea"),
                "Former PSG academy graduate Kingsley Coman headed the winning goal."
            ),
            RawRoadQuestion(
                "psg_4",
                "Which Brazilian magician played at Parc des Princes from 2001 to 2003 before joining Barcelona?",
                "Ronaldinho",
                listOf("Kaká", "Rivaldo", "Robinho"),
                "PSG was Ronaldinho's first European club after arriving from Grêmio."
            ),
            RawRoadQuestion(
                "psg_5",
                "Which Brazilian defender became PSG's all-time appearance leader and long-term club captain?",
                "Marquinhos",
                listOf("Thiago Silva", "Maxwell", "Dani Alves"),
                "Marquinhos joined PSG as a 19-year-old from Roma in 2013."
            ),
            RawRoadQuestion(
                "psg_6",
                "In which year was Paris Saint-Germain officially founded?",
                "1970",
                listOf("1956", "1962", "1981"),
                "PSG was formed in 1970 via the merger of Paris FC and Stade Saint-Germain."
            ),
            RawRoadQuestion(
                "psg_7",
                "What is the rivalry between PSG and Olympique de Marseille called?",
                "Le Classique",
                listOf("Le Derby du Nord", "Le Grand Duel", "Choc des Olympiques"),
                "Le Classique is France's biggest club rivalry, pitting Paris against the south coast."
            ),
            RawRoadQuestion(
                "psg_8",
                "Which Spanish manager guided PSG to their first UEFA Champions League title in 2025?",
                "Luis Enrique",
                listOf("Unai Emery", "Mauricio Pochettino", "Thomas Tuchel"),
                "Luis Enrique transformed PSG into a relentless young pressing machine, beating Inter 5–0 in Munich."
            )
        )
    ),

    // 12. EMIRATES & HIGHBURY / ARSENAL
    RoadThemePack(
        id = "arsenal",
        venueTag = "Highbury & Emirates",
        challengeTitle = "The Invincibles & Gunners",
        categoryLabel = "Stadium & Club",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "ars_1",
                "In which season did Arsenal go undefeated across all 38 Premier League matches as 'The Invincibles'?",
                "2003–04",
                listOf("2001–02", "2004–05", "1997–98"),
                "Arsène Wenger's side recorded 26 wins and 12 draws to earn a unique gold Premier League trophy."
            ),
            RawRoadQuestion(
                "ars_2",
                "Who is Arsenal's all-time leading goalscorer with 228 goals?",
                "Thierry Henry",
                listOf("Ian Wright", "Dennis Bergkamp", "Robin van Persie"),
                "Henry won four Premier League Golden Boots and has a bronze statue outside the Emirates."
            ),
            RawRoadQuestion(
                "ars_3",
                "What was the name of Arsenal's historic stadium before moving to the Emirates in 2006?",
                "Highbury",
                listOf("White Hart Lane", "Upton Park", "Craven Cottage"),
                "Arsenal played at Highbury for 93 years from 1913 to 2006."
            ),
            RawRoadQuestion(
                "ars_4",
                "How many consecutive FA Cup titles make Arsenal the most successful club in FA Cup history?",
                "14",
                listOf("11", "12", "16"),
                "Arsenal hold the all-time FA Cup record with 14 triumphs."
            ),
            RawRoadQuestion(
                "ars_5",
                "Which Dutch forward scored an unforgettable pirouette goal against Newcastle in 2002?",
                "Dennis Bergkamp",
                listOf("Marc Overmars", "Robin van Persie", "Ruud van Nistelrooy"),
                "Bergkamp's flick-and-spin past Nikos Dabizas is widely voted the greatest Premier League goal."
            ),
            RawRoadQuestion(
                "ars_6",
                "Which French captain lifted the golden Invincibles trophy at Highbury in 2004?",
                "Patrick Vieira",
                listOf("Robert Pirès", "Emmanuel Petit", "Tony Adams"),
                "Vieira led Arsenal's midfield for nine seasons from 1996 to 2005."
            ),
            RawRoadQuestion(
                "ars_7",
                "What is the rivalry between Arsenal and Tottenham Hotspur called?",
                "North London Derby",
                listOf("West London Derby", "Thames Derby", "Capital Classic"),
                "The rivalry intensified when Arsenal relocated to Highbury in North London in 1913."
            ),
            RawRoadQuestion(
                "ars_8",
                "Which Hale End academy graduate became Arsenal's talismanic #7 winger under Mikel Arteta?",
                "Bukayo Saka",
                listOf("Emile Smith Rowe", "Gabriel Martinelli", "Martin Ødegaard"),
                "Saka debuted for Arsenal at 17 and won back-to-back England Men's Player of the Year awards."
            )
        )
    ),

    // 13. PREMIER LEAGUE
    RoadThemePack(
        id = "premier_league",
        venueTag = "Premier League",
        challengeTitle = "English Top-Flight Trivia",
        categoryLabel = "League",
        preferredTiers = setOf(RoadStageTier.ROUND_OF_16, RoadStageTier.QUARTER_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "epl_1",
                "Who is the all-time top goalscorer in Premier League history with 260 goals?",
                "Alan Shearer",
                listOf("Harry Kane", "Wayne Rooney", "Andrew Cole"),
                "Shearer scored 112 for Blackburn Rovers and 148 for Newcastle United."
            ),
            RawRoadQuestion(
                "epl_2",
                "Which club stunned the football world at 5000–1 odds to win the 2015–16 Premier League title?",
                "Leicester City",
                listOf("Blackburn Rovers", "Nottingham Forest", "Southampton"),
                "Claudio Ranieri's Foxes won the title by 10 points with Jamie Vardy, Riyad Mahrez, and N'Golo Kanté."
            ),
            RawRoadQuestion(
                "epl_3",
                "Who holds the Premier League record for most career appearances (653)?",
                "Gareth Barry",
                listOf("Ryan Giggs", "James Milner", "Frank Lampard"),
                "Barry played for Aston Villa, Manchester City, Everton, and West Bromwich Albion."
            ),
            RawRoadQuestion(
                "epl_4",
                "Which goalkeeper holds the Premier League record for most clean sheets (202)?",
                "Petr Čech",
                listOf("David James", "Edwin van der Sar", "David de Gea"),
                "Čech kept 162 clean sheets for Chelsea and 40 for Arsenal."
            ),
            RawRoadQuestion(
                "epl_5",
                "Who holds the Premier League record for most career assists (162)?",
                "Ryan Giggs",
                listOf("Cesc Fàbregas", "Kevin De Bruyne", "Wayne Rooney"),
                "Giggs played 22 consecutive Premier League seasons, all for Manchester United."
            ),
            RawRoadQuestion(
                "epl_6",
                "Which player scored the fastest hat-trick in Premier League history (2 minutes 56 seconds) for Southampton?",
                "Sadio Mané",
                listOf("Robbie Fowler", "Sergio Agüero", "Erling Haaland"),
                "Mané netted three times against Aston Villa in May 2015."
            ),
            RawRoadQuestion(
                "epl_7",
                "In which year did the Premier League officially launch its inaugural season?",
                "1992",
                listOf("1990", "1994", "1996"),
                "The inaugural 1992–93 Premier League season was won by Manchester United."
            ),
            RawRoadQuestion(
                "epl_8",
                "Which striker scored in 11 consecutive Premier League matches during the 2015–16 season?",
                "Jamie Vardy",
                listOf("Ruud van Nistelrooy", "Mohamed Salah", "Harry Kane"),
                "Vardy broke Ruud van Nistelrooy's 10-game scoring streak against Manchester United."
            )
        )
    ),

    // 14. LA LIGA
    RoadThemePack(
        id = "la_liga",
        venueTag = "La Liga",
        challengeTitle = "Spanish Football Mastery",
        categoryLabel = "League",
        preferredTiers = setOf(RoadStageTier.ROUND_OF_16, RoadStageTier.QUARTER_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "ll_1",
                "Who is the all-time top goalscorer in La Liga history with 474 goals?",
                "Lionel Messi",
                listOf("Cristiano Ronaldo", "Telmo Zarra", "Karim Benzema"),
                "Messi also holds the record for most goals in a single La Liga season (50 in 2011–12)."
            ),
            RawRoadQuestion(
                "ll_2",
                "What is the prestigious award given to La Liga's top scorer each season called?",
                "Pichichi Trophy",
                listOf("Zamora Trophy", "Capocannoniere", "Torjägerkanone"),
                "Named after Athletic Bilbao legend Rafael 'Pichichi' Moreno; Zamora is for goalkeepers."
            ),
            RawRoadQuestion(
                "ll_3",
                "Which three clubs have NEVER been relegated from Spain's La Liga?",
                "Real Madrid, Barcelona & Athletic Bilbao",
                listOf("Real Madrid, Barcelona & Atlético Madrid", "Real Madrid, Valencia & Sevilla", "Barcelona, Sevilla & Real Sociedad"),
                "Athletic Bilbao's all-Basque policy makes their uninterrupted top-flight record extraordinary."
            ),
            RawRoadQuestion(
                "ll_4",
                "Which Argentine manager broke the Real Madrid–Barcelona duopoly to win La Liga with Atlético Madrid in 2014 and 2021?",
                "Diego Simeone",
                listOf("Mauricio Pochettino", "Marcelo Bielsa", "Jorge Sampaoli"),
                "Simeone has managed Atlético since December 2011—the longest tenure in La Liga."
            ),
            RawRoadQuestion(
                "ll_5",
                "Which La Liga club has won a record 7 UEFA Europa League / UEFA Cup titles?",
                "Sevilla",
                listOf("Villarreal", "Atlético Madrid", "Valencia"),
                "Sevilla won three straight Europa Leagues from 2014 to 2016 and added their 7th in 2023."
            ),
            RawRoadQuestion(
                "ll_6",
                "How many La Liga goals did Lionel Messi score in his legendary 2011–12 season?",
                "50",
                listOf("43", "46", "54"),
                "Messi scored 50 goals in 37 league matches that campaign."
            ),
            RawRoadQuestion(
                "ll_7",
                "Which Slovenian goalkeeper has won a record-tying 5+ Zamora Trophies for Atlético Madrid?",
                "Jan Oblak",
                listOf("Thibaut Courtois", "Marc-André ter Stegen", "Iker Casillas"),
                "Oblak is renowned as one of the most consistent shot-stoppers in modern La Liga."
            ),
            RawRoadQuestion(
                "ll_8",
                "Which club from Galicia famously won La Liga in 1999–2000 as 'Super Depor'?",
                "Deportivo La Coruña",
                listOf("Celta Vigo", "Real Betis", "Real Zaragoza"),
                "Roy Makaay and Djalminha starred as Deportivo claimed their sole La Liga crown."
            )
        )
    ),

    // 15. SERIE A
    RoadThemePack(
        id = "serie_a",
        venueTag = "Serie A",
        challengeTitle = "Calcio Classics",
        categoryLabel = "League",
        preferredTiers = setOf(RoadStageTier.QUARTER_FINAL, RoadStageTier.SEMI_FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "sa_1",
                "Which club holds the all-time record for the most Serie A Scudetto titles?",
                "Juventus",
                listOf("Inter Milan", "AC Milan", "Roma"),
                "Juventus have won 36 official Serie A titles, including nine in a row from 2012 to 2020."
            ),
            RawRoadQuestion(
                "sa_2",
                "Who holds the Serie A all-time appearances record with 657 matches?",
                "Gianluigi Buffon",
                listOf("Paolo Maldini", "Francesco Totti", "Javier Zanetti"),
                "Buffon played in Serie A for Parma and Juventus across more than two decades."
            ),
            RawRoadQuestion(
                "sa_3",
                "What is the Italian term for Serie A's top goalscorer each season?",
                "Capocannoniere",
                listOf("Scudetto", "Fantasista", "Trequartista"),
                "Ciro Immobile and Gonzalo Higuaín share the modern 36-goal single-season record."
            ),
            RawRoadQuestion(
                "sa_4",
                "Which Argentine icon led Napoli to their first two Serie A titles in 1987 and 1990?",
                "Diego Maradona",
                listOf("Gabriel Batistuta", "Hernán Crespo", "Gonzalo Higuaín"),
                "Napoli renamed Stadio San Paolo to Stadio Diego Armando Maradona in 2020."
            ),
            RawRoadQuestion(
                "sa_5",
                "Who was the one-club Roma legend who scored 250 Serie A goals wearing #10?",
                "Francesco Totti",
                listOf("Daniele De Rossi", "Alessandro Del Piero", "Roberto Baggio"),
                "Totti spent all 25 seasons of his professional career at AS Roma, winning the 2001 Scudetto."
            ),
            RawRoadQuestion(
                "sa_6",
                "How many consecutive Serie A games did Fabio Capello's AC Milan go unbeaten from 1991 to 1993?",
                "58",
                listOf("42", "49", "64"),
                "Milan's 58-game unbeaten run remains the longest in Europe's top five leagues."
            ),
            RawRoadQuestion(
                "sa_7",
                "What is the fierce rivalry between Juventus and Inter Milan known as?",
                "Derby d'Italia",
                listOf("Derby della Madonnina", "Derby della Mole", "Derby del Sole"),
                "Coined by journalist Gianni Brera in 1967 for Italy's two most decorated clubs at the time."
            ),
            RawRoadQuestion(
                "sa_8",
                "Which striker won the Capocannoniere with 26 goals as Napoli ended a 33-year Scudetto wait in 2022–23?",
                "Victor Osimhen",
                listOf("Khvicha Kvaratskhelia", "Lautaro Martínez", "Rafael Leão"),
                "Osimhen became the first African player to finish as Serie A's top scorer."
            )
        )
    ),

    // 16. CHAMPIONS LEAGUE
    RoadThemePack(
        id = "champions_league",
        venueTag = "Champions League",
        challengeTitle = "European Nights Elite",
        categoryLabel = "Tournament",
        preferredTiers = setOf(RoadStageTier.SEMI_FINAL, RoadStageTier.FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "ucl_1",
                "Who is the all-time top goalscorer in UEFA Champions League history with 140 goals?",
                "Cristiano Ronaldo",
                listOf("Lionel Messi", "Robert Lewandowski", "Karim Benzema"),
                "Ronaldo also holds the single-season record of 17 goals in 2013–14."
            ),
            RawRoadQuestion(
                "ucl_2",
                "Which manager has won the most UEFA Champions League titles (5)?",
                "Carlo Ancelotti",
                listOf("Pep Guardiola", "Zinedine Zidane", "Bob Paisley"),
                "Ancelotti won twice with AC Milan (2003, 2007) and three times with Real Madrid (2014, 2022, 2024)."
            ),
            RawRoadQuestion(
                "ucl_3",
                "Who is the only player to win the UEFA Champions League with THREE different clubs?",
                "Clarence Seedorf",
                listOf("Cristiano Ronaldo", "Toni Kroos", "Samuel Eto'o"),
                "Seedorf lifted the trophy with Ajax (1995), Real Madrid (1998), and AC Milan (2003, 2007)."
            ),
            RawRoadQuestion(
                "ucl_4",
                "Which player scored the fastest goal in Champions League history (10.12 seconds) for Bayern vs Real Madrid?",
                "Roy Makaay",
                listOf("Jonas", "Gilberto Silva", "Alessandro Del Piero"),
                "Makaay struck straight from kickoff in March 2007 after Hasan Salihamidžić robbed Roberto Carlos."
            ),
            RawRoadQuestion(
                "ucl_5",
                "Which club won the very first Champions League rebranded season in 1992–93?",
                "Olympique de Marseille",
                listOf("AC Milan", "FC Barcelona", "Ajax"),
                "Basile Boli headed the sole goal as Marseille beat AC Milan 1–0 in Munich."
            ),
            RawRoadQuestion(
                "ucl_6",
                "Which Portuguese club shocked Europe under José Mourinho to win the 2004 Champions League?",
                "FC Porto",
                listOf("Benfica", "Sporting CP", "AS Monaco"),
                "Porto beat Monaco 3–0 in Gelsenkirchen after knocking out Man United, Lyon, and Deportivo."
            ),
            RawRoadQuestion(
                "ucl_7",
                "Which player scored a stunning bicycle kick in the 2018 Champions League final in Kyiv?",
                "Gareth Bale",
                listOf("Cristiano Ronaldo", "Karim Benzema", "Mohamed Salah"),
                "Bale came off the bench to score twice in Real Madrid's 3–1 win over Liverpool."
            ),
            RawRoadQuestion(
                "ucl_8",
                "How many goals did Lionel Messi score in a single Champions League match against Bayer Leverkusen in 2012?",
                "5",
                listOf("3", "4", "6"),
                "Messi became the first player in the modern UCL era to score five goals in one match."
            )
        )
    ),

    // 17. FIFA WORLD CUP
    RoadThemePack(
        id = "world_cup",
        venueTag = "World Cup",
        challengeTitle = "Global Stage Glory",
        categoryLabel = "Tournament",
        preferredTiers = setOf(RoadStageTier.SEMI_FINAL, RoadStageTier.FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "wc_1",
                "Which country has won the most FIFA World Cup titles (5)?",
                "Brazil",
                listOf("Germany", "Italy", "Argentina"),
                "Brazil lifted the trophy in 1958, 1962, 1970, 1994, and 2002."
            ),
            RawRoadQuestion(
                "wc_2",
                "Who is the all-time leading goalscorer in FIFA World Cup history with 16 goals?",
                "Miroslav Klose",
                listOf("Ronaldo Nazário", "Lionel Messi", "Gerd Müller"),
                "Klose scored across four World Cups from 2002 to 2014."
            ),
            RawRoadQuestion(
                "wc_3",
                "Who is the only player in history to win THREE FIFA World Cup medals as a player?",
                "Pelé",
                listOf("Diego Maradona", "Cafu", "Franz Beckenbauer"),
                "Pelé won in 1958 (at age 17), 1962, and 1970."
            ),
            RawRoadQuestion(
                "wc_4",
                "Which French striker scored a hat-trick in the 2022 World Cup final in Qatar?",
                "Kylian Mbappé",
                listOf("Antoine Griezmann", "Olivier Giroud", "Karim Benzema"),
                "Mbappé scored three goals plus his shootout kick in Argentina's iconic 3–3 (4–2 pens) win."
            ),
            RawRoadQuestion(
                "wc_5",
                "Which player holds the single-tournament World Cup scoring record with 13 goals in 1958?",
                "Just Fontaine",
                listOf("Gerd Müller", "Eusébio", "Sándor Kocsis"),
                "France's Just Fontaine scored 13 goals in just 6 matches in Sweden 1958."
            ),
            RawRoadQuestion(
                "wc_6",
                "Who scored the extra-time winner for Spain in the 2010 World Cup final against the Netherlands?",
                "Andrés Iniesta",
                listOf("David Villa", "Fernando Torres", "Xavi"),
                "Iniesta struck in the 116th minute in Johannesburg to give Spain their first World Cup."
            ),
            RawRoadQuestion(
                "wc_7",
                "Which African nation became the first to reach a FIFA World Cup semi-final in 2022?",
                "Morocco",
                listOf("Senegal", "Ghana", "Cameroon"),
                "Morocco topped Group F and eliminated both Spain and Portugal en route to the semi-finals."
            ),
            RawRoadQuestion(
                "wc_8",
                "Which country won the inaugural 1930 FIFA World Cup on home soil?",
                "Uruguay",
                listOf("Argentina", "Brazil", "Italy"),
                "Uruguay defeated Argentina 4–2 in Montevideo."
            )
        )
    ),

    // 18. UEFA EURO & COPA AMÉRICA
    RoadThemePack(
        id = "euro_copa",
        venueTag = "Euro & Copa",
        challengeTitle = "Continental Champions",
        categoryLabel = "Tournament",
        preferredTiers = setOf(RoadStageTier.QUARTER_FINAL, RoadStageTier.SEMI_FINAL, RoadStageTier.FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "ec_1",
                "Which nation became the first to win a record 4th UEFA European Championship at Euro 2024?",
                "Spain",
                listOf("Germany", "France", "Italy"),
                "Spain won all 7 matches at Euro 2024, defeating England 2–1 in Berlin."
            ),
            RawRoadQuestion(
                "ec_2",
                "Which nation holds the all-time record of 16 Copa América titles after winning in 2024?",
                "Argentina",
                listOf("Uruguay", "Brazil", "Chile"),
                "Lautaro Martínez scored the extra-time winner against Colombia in Miami."
            ),
            RawRoadQuestion(
                "ec_3",
                "Which massive underdog shocked hosts Portugal 1–0 in Lisbon to win UEFA Euro 2004?",
                "Greece",
                listOf("Denmark", "Czech Republic", "Croatia"),
                "Angelos Charisteas headed home from a corner under Otto Rehhagel."
            ),
            RawRoadQuestion(
                "ec_4",
                "Who is the all-time leading scorer in UEFA European Championship history with 14 goals?",
                "Cristiano Ronaldo",
                listOf("Michel Platini", "Alan Shearer", "Antoine Griezmann"),
                "Ronaldo scored across five separate Euro tournaments from 2004 to 2020."
            ),
            RawRoadQuestion(
                "ec_5",
                "How many goals did Michel Platini score in a single tournament at Euro 1984 (still an unbroken record)?",
                "9",
                listOf("6", "7", "11"),
                "Platini scored in all five of France's matches, including two hat-tricks."
            ),
            RawRoadQuestion(
                "ec_6",
                "Who scored the winning goal for Portugal in extra time of the Euro 2016 final against France?",
                "Éder",
                listOf("Nani", "Ricardo Quaresma", "Renato Sanches"),
                "Éder fired a low 25-yard strike past Hugo Lloris in the 109th minute in Paris."
            ),
            RawRoadQuestion(
                "ec_7",
                "Which player scored the chip over Ederson to seal Argentina's 2021 Copa América triumph at the Maracanã?",
                "Ángel Di María",
                listOf("Lionel Messi", "Lautaro Martínez", "Julián Álvarez"),
                "Di María's goal ended Argentina's 28-year wait for a major senior trophy."
            ),
            RawRoadQuestion(
                "ec_8",
                "Which nation was famously called up at the last minute and went on to win UEFA Euro 1992?",
                "Denmark",
                listOf("Sweden", "Netherlands", "Scotland"),
                "Denmark replaced Yugoslavia and beat Germany 2–0 in the final."
            )
        )
    ),

    // 19. JUVENTUS / TURIN
    RoadThemePack(
        id = "turin",
        venueTag = "Turin",
        challengeTitle = "Bianconeri Legacy",
        categoryLabel = "Club & City",
        preferredTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16),
        rawQuestions = listOf(
            RawRoadQuestion(
                "juv_1",
                "What is Juventus's famous nickname translated into English?",
                "The Old Lady",
                listOf("The White Eagles", "The Alpine Kings", "The Royal Stripes"),
                "La Vecchia Signora has been Juventus's affectionate nickname since the 1930s."
            ),
            RawRoadQuestion(
                "juv_2",
                "Who is Juventus's all-time top goalscorer with 290 goals?",
                "Alessandro Del Piero",
                listOf("Roberto Baggio", "David Trezeguet", "Michel Platini"),
                "Del Piero also holds Juventus's appearance record with 705 matches."
            ),
            RawRoadQuestion(
                "juv_3",
                "Which legendary trio of defenders formed Juventus's famous 'BBC' backline?",
                "Barzagli, Bonucci & Chiellini",
                listOf("Buffon, Bonucci & Cannavaro", "Baresi, Bonucci & Chiellini", "Barzagli, Benatia & Cancelo"),
                "Alongside Buffon, BBC anchored Juventus's 9-year Serie A dominance."
            ),
            RawRoadQuestion(
                "juv_4",
                "Which French midfielder won three consecutive Ballon d'Or awards while playing for Juventus (1983–85)?",
                "Michel Platini",
                listOf("Zinedine Zidane", "Didier Deschamps", "Paul Pogba"),
                "Platini also finished Serie A Capocannoniere three straight times from midfield."
            ),
            RawRoadQuestion(
                "juv_5",
                "What is the Turin derby between Juventus and Torino called?",
                "Derby della Mole",
                listOf("Derby d'Italia", "Derby della Lanterna", "Derby della Madonnina"),
                "Named after the Mole Antonelliana, Turin's iconic architectural landmark."
            ),
            RawRoadQuestion(
                "juv_6",
                "In which year did Juventus last win the UEFA Champions League?",
                "1996",
                listOf("1998", "2003", "2015"),
                "Juventus beat Ajax on penalties in Rome in 1996."
            ),
            RawRoadQuestion(
                "juv_7",
                "Which Czech midfielder won the 2003 Ballon d'Or with Juventus but missed that year's UCL final through suspension?",
                "Pavel Nedvěd",
                listOf("Tomáš Rosický", "Milan Baroš", "Karel Poborský"),
                "Nedvěd earned a yellow card against Real Madrid in the semi-final second leg."
            ),
            RawRoadQuestion(
                "juv_8",
                "From which English club did Juventus originally copy their iconic black-and-white striped kit in 1903?",
                "Notts County",
                listOf("Newcastle United", "Derby County", "Fulham"),
                "Notts County were invited to play the inaugural match at Juventus Stadium in 2011."
            )
        )
    ),

    // 20. BALLON D'OR & LEGENDS
    RoadThemePack(
        id = "ballon_dor",
        venueTag = "Paris Gala",
        challengeTitle = "Ballon d'Or Legends",
        categoryLabel = "Players & Awards",
        preferredTiers = setOf(RoadStageTier.QUARTER_FINAL, RoadStageTier.SEMI_FINAL, RoadStageTier.FINAL),
        rawQuestions = listOf(
            RawRoadQuestion(
                "bdo_1",
                "Who has won the most Ballon d'Or trophies in football history (8)?",
                "Lionel Messi",
                listOf("Cristiano Ronaldo", "Michel Platini", "Johan Cruyff"),
                "Messi won his 8th Ballon d'Or in 2023 after leading Argentina to World Cup glory."
            ),
            RawRoadQuestion(
                "bdo_2",
                "Who is the ONLY goalkeeper in history to win the Ballon d'Or?",
                "Lev Yashin",
                listOf("Gianluigi Buffon", "Manuel Neuer", "Dino Zoff"),
                "Soviet legend Lev Yashin won the 1963 Ballon d'Or; the Yashin Trophy is named after him."
            ),
            RawRoadQuestion(
                "bdo_3",
                "Who became the youngest Ballon d'Or winner in history at age 21 in 1997?",
                "Ronaldo Nazário",
                listOf("Michael Owen", "Lionel Messi", "Kylian Mbappé"),
                "Il Fenomeno won the 1997 award at 21 years and 3 months after starring for Barcelona and Inter."
            ),
            RawRoadQuestion(
                "bdo_4",
                "Who became the only African player to win the Ballon d'Or in 1995?",
                "George Weah",
                listOf("Samuel Eto'o", "Didier Drogba", "Mohamed Salah"),
                "Liberian striker George Weah won the 1995 award after starring for PSG and AC Milan."
            ),
            RawRoadQuestion(
                "bdo_5",
                "Which Spanish defensive midfielder won the 2024 Ballon d'Or?",
                "Rodri",
                listOf("Vinícius Jr.", "Jude Bellingham", "Dani Carvajal"),
                "Rodri won Euro 2024 Player of the Tournament and his fourth straight Premier League title."
            ),
            RawRoadQuestion(
                "bdo_6",
                "Which Italian centre-back won the 2006 Ballon d'Or after captaining Italy to World Cup triumph?",
                "Fabio Cannavaro",
                listOf("Paolo Maldini", "Alessandro Nesta", "Gianluigi Buffon"),
                "Cannavaro is one of only three defenders ever to claim the Ballon d'Or."
            ),
            RawRoadQuestion(
                "bdo_7",
                "Which French winger won the 2025 Ballon d'Or after spearheading PSG's Champions League triumph?",
                "Ousmane Dembélé",
                listOf("Lamine Yamal", "Kylian Mbappé", "Raphinha"),
                "Dembélé capped a dominant treble-winning campaign under Luis Enrique."
            ),
            RawRoadQuestion(
                "bdo_8",
                "Which English forward won the very first Ballon d'Or in 1956 at age 41?",
                "Stanley Matthews",
                listOf("Bobby Charlton", "Billy Wright", "Tom Finney"),
                "Blackpool's 'Wizard of the Dribble' narrowly edged Alfredo Di Stéfano in the inaugural vote."
            )
        )
    )
)

val roadToFinalThemePacks: List<RoadThemePack> by lazy {
    baseRoadToFinalThemePacks + roadToFinalExtraPacks
}

fun findRoadThemePack(themeId: String): RoadThemePack? =
    roadToFinalThemePacks.find { it.id == themeId }

/**
 * Draws a fresh 5-stage tournament bracket (Group Stage -> Final) with 5 distinct themes
 * matched to each stage's difficulty tier.
 */
fun generateRoadBracketThemeIds(random: Random = Random(System.nanoTime())): List<String> {
    val used = mutableSetOf<String>()
    val result = mutableListOf<String>()

    RoadStageTier.entries.forEach { tier ->
        val preferred = roadToFinalThemePacks.filter { tier in it.preferredTiers && it.id !in used }
        val pool = preferred.ifEmpty { roadToFinalThemePacks.filter { it.id !in used } }
        val chosen = pool.random(random)
        used.add(chosen.id)
        result.add(chosen.id)
    }

    return result
}
