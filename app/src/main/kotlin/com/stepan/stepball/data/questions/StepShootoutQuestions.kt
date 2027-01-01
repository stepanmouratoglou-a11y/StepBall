package com.stepan.stepball.data

import com.stepan.stepball.model.ShootoutDifficulty
import com.stepan.stepball.model.ShootoutQuestion
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardStatType
import kotlin.math.abs
import kotlin.random.Random

/**
 * 435+ curated 2-choice rapid-fire football prompts stratified by difficulty (EASY / MEDIUM / HARD)
 * for StepShootout, plus dynamic StepCard stat comparison prompts from the live catalog.
 */
object StepShootoutQuestionBank {

    private fun q(
        id: String,
        cat: String,
        prompt: String,
        a: String,
        b: String,
        ans: Int,
        diff: ShootoutDifficulty,
        fact: String
    ) = ShootoutQuestion(id, cat, prompt, a, b, ans, diff, fact)

    private fun yn(
        id: String,
        prompt: String,
        yes: Boolean,
        diff: ShootoutDifficulty,
        fact: String,
        cat: String = "CLUB CHECK"
    ) = ShootoutQuestion(id, cat, prompt, "YES", "NO", if (yes) 0 else 1, diff, fact)

    val easyQuestions: List<ShootoutQuestion> by lazy { buildEasyBank() + StepShootoutQuestionsExtra.extraEasy }
    val mediumQuestions: List<ShootoutQuestion> by lazy { buildMediumBank() + StepShootoutQuestionsExtra.extraMedium }
    val hardQuestions: List<ShootoutQuestion> by lazy { buildHardBank() + StepShootoutQuestionsExtra.extraHard }

    val allCuratedQuestions: List<ShootoutQuestion> by lazy {
        easyQuestions + mediumQuestions + hardQuestions
    }

    /**
     * Picks a fresh rapid-fire 2-choice question matching [difficulty], blending the 435+ curated
     * bank with live StepCard stat duels (e.g. "Higher Technique: Pedri or Saka?") and randomizing
     * the left/right order of non-YES/NO choices.
     */
    fun pickQuestion(
        difficulty: ShootoutDifficulty,
        catalog: List<StepCard>,
        usedIds: Set<String>,
        random: Random = Random(System.nanoTime())
    ): ShootoutQuestion {
        // 22% chance to generate a live StepCard stat duel when catalog has enough cards
        if (catalog.size >= 20 && random.nextDouble() < 0.22) {
            generateStepCardDuel(difficulty, catalog, usedIds, random)?.let { return it }
        }

        val liveExtras = LiveQuizRepository.liveShootoutQuestions.filter { it.difficulty == difficulty }
        val basePool = when (difficulty) {
            ShootoutDifficulty.EASY -> easyQuestions
            ShootoutDifficulty.MEDIUM -> mediumQuestions
            ShootoutDifficulty.HARD -> hardQuestions
        }
        val pool = LiveQuizRepository.mergeWithLive(
            modeId = "step_shootout",
            builtIn = basePool,
            liveItems = liveExtras,
            idOf = { it.id }
        )
        val fresh = pool.filter { it.id !in usedIds }
        val picked = (fresh.ifEmpty { pool }).random(random)
        return randomizeABOrderIfNotYesNo(picked, random)
    }

    private fun randomizeABOrderIfNotYesNo(q: ShootoutQuestion, random: Random): ShootoutQuestion {
        if (q.optionA == "YES" && q.optionB == "NO") return q
        return if (random.nextBoolean()) {
            q.copy(optionA = q.optionB, optionB = q.optionA, correctIndex = 1 - q.correctIndex)
        } else {
            q
        }
    }

    private fun generateStepCardDuel(
        difficulty: ShootoutDifficulty,
        catalog: List<StepCard>,
        usedIds: Set<String>,
        random: Random
    ): ShootoutQuestion? {
        val eligible = catalog.filter { it.ovr >= 78 }.ifEmpty { catalog }
        if (eligible.size < 2) return null

        val statTypes = StepCardStatType.entries
        val stat = statTypes[random.nextInt(statTypes.size)]
        val minGap = when (difficulty) {
            ShootoutDifficulty.EASY -> 12
            ShootoutDifficulty.MEDIUM -> 5
            ShootoutDifficulty.HARD -> 2
        }
        val maxGap = when (difficulty) {
            ShootoutDifficulty.EASY -> 45
            ShootoutDifficulty.MEDIUM -> 11
            ShootoutDifficulty.HARD -> 6
        }

        repeat(40) {
            val c1 = eligible[random.nextInt(eligible.size)]
            val c2 = eligible[random.nextInt(eligible.size)]
            if (c1.id == c2.id || c1.shortName.equals(c2.shortName, ignoreCase = true)) return@repeat
            val v1 = c1.stats.valueOf(stat)
            val v2 = c2.stats.valueOf(stat)
            val gap = abs(v1 - v2)
            if (gap in minGap..maxGap) {
                val id = "sc_duel_${stat.key}_${minOf(c1.id, c2.id)}_${maxOf(c1.id, c2.id)}"
                if (id in usedIds) return@repeat
                val label = when (stat) {
                    StepCardStatType.TEC -> "Dribbling / Technique"
                    else -> stat.fullName
                }
                val winner = if (v1 > v2) c1 else c2
                return ShootoutQuestion(
                    id = id,
                    categoryTag = "STAT DUEL",
                    prompt = "Higher $label: ${c1.shortName} or ${c2.shortName}?",
                    optionA = c1.shortName,
                    optionB = c2.shortName,
                    correctIndex = if (v1 > v2) 0 else 1,
                    difficulty = difficulty,
                    factLine = "${winner.shortName} leads ${stat.label} ($v1 vs $v2)."
                )
            }
        }
        return null
    }

    // =========================================================================
    // EASY TIER (145 Questions) — Safe central goal spots
    // =========================================================================
    private fun buildEasyBank(): List<ShootoutQuestion> = listOf(
        // Club Checks (YES/NO) — 50
        yn("se_001", "Did Lionel Messi play for Barcelona?", true, ShootoutDifficulty.EASY, "Messi scored 672 goals for Barcelona."),
        yn("se_002", "Did Cristiano Ronaldo play for Real Madrid?", true, ShootoutDifficulty.EASY, "Ronaldo scored 450 goals for Real Madrid."),
        yn("se_003", "Did Kylian Mbappé play for Paris Saint-Germain?", true, ShootoutDifficulty.EASY, "Mbappé is PSG's all-time top scorer with 256 goals."),
        yn("se_004", "Did Erling Haaland play for Borussia Dortmund?", true, ShootoutDifficulty.EASY, "Haaland scored 86 goals in 89 games for Dortmund."),
        yn("se_005", "Did Lionel Messi ever play for Real Madrid?", false, ShootoutDifficulty.EASY, "Messi spent 21 years at Barcelona before PSG and Inter Miami."),
        yn("se_006", "Did Cristiano Ronaldo ever play for Barcelona?", false, ShootoutDifficulty.EASY, "Ronaldo played for Real Madrid, not Barcelona."),
        yn("se_007", "Did Neymar play for Barcelona?", true, ShootoutDifficulty.EASY, "Neymar won the 2015 treble with Barcelona."),
        yn("se_008", "Did Zinedine Zidane play for Real Madrid?", true, ShootoutDifficulty.EASY, "Zidane starred for Real Madrid from 2001 to 2006."),
        yn("se_009", "Did Thierry Henry play for Arsenal?", true, ShootoutDifficulty.EASY, "Henry is Arsenal's all-time top scorer with 228 goals."),
        yn("se_010", "Did Steven Gerrard ever play for Manchester United?", false, ShootoutDifficulty.EASY, "Gerrard was a Liverpool icon who finished at LA Galaxy."),
        yn("se_011", "Did Mohamed Salah play for Liverpool?", true, ShootoutDifficulty.EASY, "Salah won the Premier League and Champions League with Liverpool."),
        yn("se_012", "Did Kevin De Bruyne play for Manchester City?", true, ShootoutDifficulty.EASY, "De Bruyne won six Premier League titles with Man City."),
        yn("se_013", "Did Robert Lewandowski play for Bayern Munich?", true, ShootoutDifficulty.EASY, "Lewandowski scored 344 goals for Bayern Munich."),
        yn("se_014", "Did Karim Benzema play for Real Madrid?", true, ShootoutDifficulty.EASY, "Benzema spent 14 seasons at Real Madrid and won 5 UCLs."),
        yn("se_015", "Did Ronaldinho play for Barcelona?", true, ShootoutDifficulty.EASY, "Ronaldinho won the 2005 Ballon d'Or at Barcelona."),
        yn("se_016", "Did David Beckham play for Manchester United?", true, ShootoutDifficulty.EASY, "Beckham won six Premier League titles and the 1999 treble with Man Utd."),
        yn("se_017", "Did Wayne Rooney ever play for Liverpool?", false, ShootoutDifficulty.EASY, "Rooney played for Everton and Manchester United."),
        yn("se_018", "Did Didier Drogba play for Chelsea?", true, ShootoutDifficulty.EASY, "Drogba won four Premier Leagues and the 2012 UCL with Chelsea."),
        yn("se_019", "Did Harry Kane play for Tottenham Hotspur?", true, ShootoutDifficulty.EASY, "Kane is Tottenham's all-time leading goalscorer with 280 goals."),
        yn("se_020", "Did Luka Modrić play for Real Madrid?", true, ShootoutDifficulty.EASY, "Modrić won 6 Champions Leagues with Real Madrid."),
        yn("se_021", "Did Paolo Maldini play for AC Milan?", true, ShootoutDifficulty.EASY, "Maldini spent his entire 25-year senior career at AC Milan."),
        yn("se_022", "Did Francesco Totti play for AS Roma?", true, ShootoutDifficulty.EASY, "Totti was a one-club man at Roma from 1992 to 2017."),
        yn("se_023", "Did Gianluigi Buffon play for Juventus?", true, ShootoutDifficulty.EASY, "Buffon made over 680 appearances for Juventus."),
        yn("se_024", "Did Sergio Ramos play for Real Madrid?", true, ShootoutDifficulty.EASY, "Ramos captained Real Madrid to multiple Champions Leagues."),
        yn("se_025", "Did Andrés Iniesta ever play for Real Madrid?", false, ShootoutDifficulty.EASY, "Iniesta came through La Masia and spent 22 years at Barcelona."),
        yn("se_026", "Did Jude Bellingham play for Borussia Dortmund?", true, ShootoutDifficulty.EASY, "Bellingham starred for Dortmund from 2020 to 2023 before Real Madrid."),
        yn("se_027", "Did Bukayo Saka play for Arsenal?", true, ShootoutDifficulty.EASY, "Saka graduated from Arsenal's Hale End academy."),
        yn("se_028", "Did Cole Palmer play for Chelsea?", true, ShootoutDifficulty.EASY, "Palmer joined Chelsea from Manchester City in 2023."),
        yn("se_029", "Did Vinícius Júnior play for Real Madrid?", true, ShootoutDifficulty.EASY, "Vinícius scored in both the 2022 and 2024 UCL Finals for Real Madrid."),
        yn("se_030", "Did Lamine Yamal play for Barcelona?", true, ShootoutDifficulty.EASY, "Yamal debuted for Barcelona's first team at age 15."),
        yn("se_031", "Did Zlatan Ibrahimović play for Paris Saint-Germain?", true, ShootoutDifficulty.EASY, "Zlatan scored 156 goals in 180 games for PSG."),
        yn("se_032", "Did Virgil van Dijk play for Liverpool?", true, ShootoutDifficulty.EASY, "Van Dijk joined Liverpool in January 2018."),
        yn("se_033", "Did Manuel Neuer play for Bayern Munich?", true, ShootoutDifficulty.EASY, "Neuer won two Champions Leagues with Bayern Munich."),
        yn("se_034", "Did Thomas Müller ever play for Borussia Dortmund?", false, ShootoutDifficulty.EASY, "Müller spent 25 years in Bayern Munich's system."),
        yn("se_035", "Did Gareth Bale play for Real Madrid?", true, ShootoutDifficulty.EASY, "Bale won 5 Champions League titles with Real Madrid."),
        yn("se_036", "Did Luis Suárez play for Barcelona?", true, ShootoutDifficulty.EASY, "Suárez formed the legendary MSN trio with Messi and Neymar."),
        yn("se_037", "Did Eden Hazard play for Chelsea?", true, ShootoutDifficulty.EASY, "Hazard won two Premier Leagues and two Europa Leagues at Chelsea."),
        yn("se_038", "Did Paul Pogba play for Juventus?", true, ShootoutDifficulty.EASY, "Pogba won four Serie A titles with Juventus."),
        yn("se_039", "Did Antoine Griezmann play for Atlético Madrid?", true, ShootoutDifficulty.EASY, "Griezmann is Atlético Madrid's all-time top scorer."),
        yn("se_040", "Did Franck Ribéry play for Bayern Munich?", true, ShootoutDifficulty.EASY, "Ribéry won nine Bundesliga titles with Bayern."),
        yn("se_041", "Did Arjen Robben play for Bayern Munich?", true, ShootoutDifficulty.EASY, "Robben scored the 2013 UCL Final winner for Bayern."),
        yn("se_042", "Did Kaká play for AC Milan?", true, ShootoutDifficulty.EASY, "Kaká won the 2007 Ballon d'Or and UCL at AC Milan."),
        yn("se_043", "Did Andrea Pirlo play for Juventus?", true, ShootoutDifficulty.EASY, "Pirlo won four consecutive Scudetti with Juventus."),
        yn("se_044", "Did Frank Lampard play for Chelsea?", true, ShootoutDifficulty.EASY, "Lampard is Chelsea's all-time top goalscorer with 211 goals."),
        yn("se_045", "Did Paul Scholes ever play for Manchester City?", false, ShootoutDifficulty.EASY, "Scholes was a one-club legend for Manchester United."),
        yn("se_046", "Did Sergio Agüero play for Manchester City?", true, ShootoutDifficulty.EASY, "Agüero scored 260 goals for Man City, including the famous 93:20 title winner."),
        yn("se_047", "Did Diego Maradona play for Napoli?", true, ShootoutDifficulty.EASY, "Maradona led Napoli to two Serie A titles; their stadium is named after him."),
        yn("se_048", "Did Pelé ever play for a European club?", false, ShootoutDifficulty.EASY, "Pelé played for Santos and New York Cosmos."),
        yn("se_049", "Did Son Heung-min play for Tottenham Hotspur?", true, ShootoutDifficulty.EASY, "Son won the Premier League Golden Boot with Spurs in 2021-22."),
        yn("se_050", "Did Bruno Fernandes play for Manchester United?", true, ShootoutDifficulty.EASY, "Bruno became Man Utd club captain after joining in 2020."),

        // Head-to-Head Duels (EASY) — 50
        q("se_051", "BALLON D'OR", "More Ballon d'Or awards?", "Lionel Messi", "Cristiano Ronaldo", 0, ShootoutDifficulty.EASY, "Messi has 8 Ballon d'Ors; Ronaldo has 5."),
        q("se_052", "UCL TITLES", "More Champions League titles?", "Real Madrid", "Barcelona", 0, ShootoutDifficulty.EASY, "Real Madrid have 15 UCLs; Barcelona have 5."),
        q("se_053", "WORLD CUP", "More FIFA World Cup titles?", "Brazil", "England", 0, ShootoutDifficulty.EASY, "Brazil have 5 World Cups; England have 1."),
        q("se_054", "UCL GOALS", "More Champions League goals?", "Cristiano Ronaldo", "Neymar", 0, ShootoutDifficulty.EASY, "Ronaldo leads all-time with 140 UCL goals."),
        q("se_055", "WORLD CUP", "More FIFA World Cup titles?", "Argentina", "Portugal", 0, ShootoutDifficulty.EASY, "Argentina have 3 World Cups (1978, 1986, 2022); Portugal have 0."),
        q("se_056", "PREMIER LEAGUE", "More Premier League titles (since 1992)?", "Manchester United", "Arsenal", 0, ShootoutDifficulty.EASY, "Man Utd have 13 Premier League titles; Arsenal have 3."),
        q("se_057", "UCL TITLES", "More Champions League titles?", "AC Milan", "Arsenal", 0, ShootoutDifficulty.EASY, "AC Milan have 7 European Cups; Arsenal have 0."),
        q("se_058", "BUNDESLIGA", "More Bundesliga titles?", "Bayern Munich", "Borussia Dortmund", 0, ShootoutDifficulty.EASY, "Bayern Munich hold over 30 Bundesliga titles."),
        q("se_059", "SERIE A", "More Serie A titles?", "Juventus", "Napoli", 0, ShootoutDifficulty.EASY, "Juventus lead Italy with 36 official Scudetti."),
        q("se_060", "LA LIGA", "More La Liga titles?", "Real Madrid", "Atlético Madrid", 0, ShootoutDifficulty.EASY, "Real Madrid have 36 La Liga titles; Atlético have 11."),
        q("se_061", "WORLD CUP", "More World Cup titles?", "Germany", "Netherlands", 0, ShootoutDifficulty.EASY, "Germany have 4 World Cups; Netherlands have reached 3 finals without winning."),
        q("se_062", "UCL TITLES", "More Champions League titles?", "Liverpool", "Chelsea", 0, ShootoutDifficulty.EASY, "Liverpool have 6 European Cups; Chelsea have 2."),
        q("se_063", "WORLD CUP", "More World Cup titles?", "Italy", "Spain", 0, ShootoutDifficulty.EASY, "Italy have 4 World Cups; Spain have 1 (2010)."),
        q("se_064", "EURO TITLES", "More UEFA Euro titles?", "Spain", "England", 0, ShootoutDifficulty.EASY, "Spain lead Europe with 4 Euros; England have 0."),
        q("se_065", "COPA AMÉRICA", "More Copa América titles?", "Argentina", "Chile", 0, ShootoutDifficulty.EASY, "Argentina hold a record 16 Copa América titles."),
        q("se_066", "STADIUM", "Bigger stadium capacity?", "Camp Nou", "Stamford Bridge", 0, ShootoutDifficulty.EASY, "Camp Nou holds ~99,000+ vs Stamford Bridge's ~40,000."),
        q("se_067", "STADIUM", "Bigger stadium capacity?", "Wembley", "Anfield", 0, ShootoutDifficulty.EASY, "Wembley holds 90,000 vs Anfield's ~61,000."),
        q("se_068", "STADIUM", "Bigger stadium capacity?", "Santiago Bernabéu", "Parc des Princes", 0, ShootoutDifficulty.EASY, "Bernabéu holds ~81,000 vs Parc des Princes' ~48,000."),
        q("se_069", "TRANSFER FEE", "Higher transfer fee?", "Neymar to PSG", "Haaland to Man City", 0, ShootoutDifficulty.EASY, "Neymar cost a world-record €222M; Haaland's release clause was €60M."),
        q("se_070", "GOALS", "More career goals?", "Cristiano Ronaldo", "Wayne Rooney", 0, ShootoutDifficulty.EASY, "Ronaldo has 900+ career goals."),
        q("se_071", "GOALS", "More Premier League goals?", "Alan Shearer", "Bukayo Saka", 0, ShootoutDifficulty.EASY, "Alan Shearer holds the all-time record with 260 PL goals."),
        q("se_072", "BALLON D'OR", "Won the Ballon d'Or?", "Luka Modrić", "Eden Hazard", 0, ShootoutDifficulty.EASY, "Modrić won the 2018 Ballon d'Or."),
        q("se_073", "BALLON D'OR", "Won the Ballon d'Or?", "Karim Benzema", "Harry Kane", 0, ShootoutDifficulty.EASY, "Benzema won the 2022 Ballon d'Or."),
        q("se_074", "BALLON D'OR", "Won the Ballon d'Or?", "Ronaldinho", "Neymar", 0, ShootoutDifficulty.EASY, "Ronaldinho won in 2005; Neymar never won it."),
        q("se_075", "BALLON D'OR", "Won the Ballon d'Or?", "Rodri", "Kevin De Bruyne", 0, ShootoutDifficulty.EASY, "Rodri won the 2024 Ballon d'Or."),
        q("se_076", "WORLD CUP", "Won the FIFA World Cup?", "Kylian Mbappé", "Erling Haaland", 0, ShootoutDifficulty.EASY, "Mbappé won the 2018 World Cup with France."),
        q("se_077", "WORLD CUP", "Won the FIFA World Cup?", "Lionel Messi", "Cristiano Ronaldo", 0, ShootoutDifficulty.EASY, "Messi lifted the 2022 World Cup in Qatar."),
        q("se_078", "WORLD CUP", "Won the FIFA World Cup?", "Zinedine Zidane", "Johan Cruyff", 0, ShootoutDifficulty.EASY, "Zidane won in 1998; Cruyff finished runner-up in 1974."),
        q("se_079", "UCL TITLES", "More Champions League titles?", "Bayern Munich", "Manchester City", 0, ShootoutDifficulty.EASY, "Bayern have 6 European Cups; Man City have 1 (2023)."),
        q("se_080", "LIGUE 1", "More Ligue 1 titles?", "Paris Saint-Germain", "Lille", 0, ShootoutDifficulty.EASY, "PSG hold the all-time Ligue 1 title record."),
        q("se_081", "NATION", "Which nation does Erling Haaland play for?", "Norway", "Sweden", 0, ShootoutDifficulty.EASY, "Haaland represents Norway."),
        q("se_082", "NATION", "Which nation does Mohamed Salah play for?", "Egypt", "Morocco", 0, ShootoutDifficulty.EASY, "Salah captains Egypt."),
        q("se_083", "NATION", "Which nation does Luka Modrić play for?", "Croatia", "Serbia", 0, ShootoutDifficulty.EASY, "Modrić captains Croatia."),
        q("se_084", "NATION", "Which nation does Son Heung-min play for?", "South Korea", "Japan", 0, ShootoutDifficulty.EASY, "Son captains South Korea."),
        q("se_085", "NATION", "Which nation does Robert Lewandowski play for?", "Poland", "Germany", 0, ShootoutDifficulty.EASY, "Lewandowski is Poland's all-time top scorer."),
        q("se_086", "NATION", "Which nation does Kevin De Bruyne play for?", "Belgium", "Netherlands", 0, ShootoutDifficulty.EASY, "De Bruyne represents Belgium."),
        q("se_087", "NATION", "Which nation does Virgil van Dijk play for?", "Netherlands", "Germany", 0, ShootoutDifficulty.EASY, "Van Dijk captains the Netherlands."),
        q("se_088", "NATION", "Which nation does Gareth Bale represent?", "Wales", "Scotland", 0, ShootoutDifficulty.EASY, "Bale is Wales' all-time top scorer."),
        q("se_089", "NATION", "Which nation does Zlatan Ibrahimović play for?", "Sweden", "Denmark", 0, ShootoutDifficulty.EASY, "Zlatan scored 62 goals for Sweden."),
        q("se_090", "NATION", "Which nation does Jude Bellingham play for?", "England", "Ireland", 0, ShootoutDifficulty.EASY, "Bellingham represents England."),
        q("se_091", "SHIRT #", "Iconic number worn by Messi at Barcelona?", "#10", "#7", 0, ShootoutDifficulty.EASY, "Messi made Barcelona's #10 immortal."),
        q("se_092", "SHIRT #", "Iconic number worn by Cristiano Ronaldo?", "#7", "#9", 0, ShootoutDifficulty.EASY, "CR7 is synonymous with #7."),
        q("se_093", "SHIRT #", "Iconic number worn by Thierry Henry at Arsenal?", "#14", "#9", 0, ShootoutDifficulty.EASY, "Henry wore #14 throughout his Arsenal legend."),
        q("se_094", "SHIRT #", "Iconic number worn by Erling Haaland at Man City?", "#9", "#11", 0, ShootoutDifficulty.EASY, "Haaland wears #9 for Manchester City."),
        q("se_095", "SHIRT #", "Iconic number worn by Jude Bellingham at Real Madrid?", "#5", "#10", 0, ShootoutDifficulty.EASY, "Bellingham chose Zidane's iconic #5 at Real Madrid."),
        q("se_096", "DERBY", "Which city hosts El Clásico rivals?", "Madrid & Barcelona", "Milan & Turin", 0, ShootoutDifficulty.EASY, "Real Madrid vs Barcelona is El Clásico."),
        q("se_097", "DERBY", "North London Derby clubs?", "Arsenal & Tottenham", "Chelsea & Fulham", 0, ShootoutDifficulty.EASY, "Arsenal vs Tottenham is the North London Derby."),
        q("se_098", "STADIUM", "Home stadium of Liverpool?", "Anfield", "Goodison Park", 0, ShootoutDifficulty.EASY, "Liverpool have played at Anfield since 1892."),
        q("se_099", "STADIUM", "Home stadium of Manchester United?", "Old Trafford", "Etihad Stadium", 0, ShootoutDifficulty.EASY, "Old Trafford is the Theatre of Dreams."),
        q("se_100", "STADIUM", "Home stadium of Bayern Munich?", "Allianz Arena", "Signal Iduna Park", 0, ShootoutDifficulty.EASY, "Bayern Munich play at the Allianz Arena."),

        // Rapid True/False Trivia (EASY) — 45
        yn("se_101", "Did France win the 2018 FIFA World Cup?", true, ShootoutDifficulty.EASY, "France beat Croatia 4-2 in Moscow.", "WORLD CUP"),
        yn("se_102", "Did Argentina win the 2022 FIFA World Cup?", true, ShootoutDifficulty.EASY, "Argentina defeated France on penalties in Lusail.", "WORLD CUP"),
        yn("se_103", "Did Spain win Euro 2024?", true, ShootoutDifficulty.EASY, "Spain beat England 2-1 in Berlin.", "EURO"),
        yn("se_104", "Did Brazil win the 2014 FIFA World Cup?", false, ShootoutDifficulty.EASY, "Germany won the 2014 World Cup, beating Argentina 1-0 in Rio.", "WORLD CUP"),
        yn("se_105", "Did Manchester City win the 2023 Champions League?", true, ShootoutDifficulty.EASY, "Man City beat Inter 1-0 in Istanbul to seal the treble.", "UCL"),
        yn("se_106", "Did Real Madrid win the 2024 Champions League?", true, ShootoutDifficulty.EASY, "Real Madrid beat Borussia Dortmund 2-0 at Wembley.", "UCL"),
        yn("se_107", "Did Arsenal go unbeaten in the 2003-04 Premier League?", true, ShootoutDifficulty.EASY, "The Invincibles finished 26W-12D-0L.", "PREMIER LEAGUE"),
        yn("se_108", "Did Tottenham win the 2015-16 Premier League?", false, ShootoutDifficulty.EASY, "Leicester City defied 5,000-1 odds to win the 2015-16 title.", "PREMIER LEAGUE"),
        yn("se_109", "Is a standard football match 90 minutes long?", true, ShootoutDifficulty.EASY, "Two 45-minute halves plus stoppage time.", "RULES"),
        yn("se_110", "Can a goalkeeper pick up a deliberate back-pass with hands?", false, ShootoutDifficulty.EASY, "The back-pass rule prohibits handling deliberate foot passes from teammates.", "RULES"),
        yn("se_111", "Does a red card immediately send a player off?", true, ShootoutDifficulty.EASY, "A red card means ejection and a suspension.", "RULES"),
        yn("se_112", "Did France win Euro 2016 on home soil?", false, ShootoutDifficulty.EASY, "Portugal beat hosts France 1-0 in extra time thanks to Éder.", "EURO"),
        yn("se_113", "Did England win Euro 2020 at Wembley?", false, ShootoutDifficulty.EASY, "Italy beat England on penalties at Wembley.", "EURO"),
        yn("se_114", "Did Pep Guardiola ever manage Real Madrid?", false, ShootoutDifficulty.EASY, "Pep is a Barcelona icon who managed Barça, Bayern, and Man City.", "MANAGERS"),
        yn("se_115", "Did Jürgen Klopp manage Liverpool?", true, ShootoutDifficulty.EASY, "Klopp led Liverpool to the 2019 UCL and 2020 Premier League.", "MANAGERS"),
        yn("se_116", "Did Sir Alex Ferguson manage Chelsea?", false, ShootoutDifficulty.EASY, "Ferguson managed Manchester United for 26 years.", "MANAGERS"),
        yn("se_117", "Did José Mourinho manage Chelsea?", true, ShootoutDifficulty.EASY, "Mourinho won 3 Premier League titles across two spells at Chelsea.", "MANAGERS"),
        yn("se_118", "Did Carlo Ancelotti manage Real Madrid?", true, ShootoutDifficulty.EASY, "Ancelotti won three Champions Leagues with Real Madrid.", "MANAGERS"),
        yn("se_119", "Are AC Milan and Inter Milan from the same city?", true, ShootoutDifficulty.EASY, "Both clubs share San Siro in Milan.", "CLUBS"),
        yn("se_120", "Is Ajax a German football club?", false, ShootoutDifficulty.EASY, "Ajax is based in Amsterdam, Netherlands.", "CLUBS"),
        yn("se_121", "Is Benfica a Portuguese club?", true, ShootoutDifficulty.EASY, "Benfica is based in Lisbon, Portugal.", "CLUBS"),
        yn("se_122", "Is Celtic an English Premier League club?", false, ShootoutDifficulty.EASY, "Celtic play in the Scottish Premiership in Glasgow.", "CLUBS"),
        yn("se_123", "Is Boca Juniors a Brazilian club?", false, ShootoutDifficulty.EASY, "Boca Juniors are from Buenos Aires, Argentina.", "CLUBS"),
        yn("se_124", "Is Bayern Munich a Spanish club?", false, ShootoutDifficulty.EASY, "Bayern Munich is Germany's most successful club.", "CLUBS"),
        yn("se_125", "Did Brazil host the 2014 FIFA World Cup?", true, ShootoutDifficulty.EASY, "The 2014 final was played at the Maracanã in Rio.", "WORLD CUP"),
        yn("se_126", "Did Qatar host the 2022 FIFA World Cup?", true, ShootoutDifficulty.EASY, "Qatar hosted the first winter World Cup in 2022.", "WORLD CUP"),
        yn("se_127", "Is a penalty spot 12 yards (11m) from the goal line?", true, ShootoutDifficulty.EASY, "Standard penalty spot distance is 12 yards / 11 meters.", "RULES"),
        yn("se_128", "Does a hat-trick mean scoring 3 goals in one match?", true, ShootoutDifficulty.EASY, "Three goals by one player in a single game.", "RULES"),
        yn("se_129", "Did England win the 1966 FIFA World Cup?", true, ShootoutDifficulty.EASY, "England beat West Germany 4-2 at Wembley.", "WORLD CUP"),
        yn("se_130", "Did Spain win the 2010 FIFA World Cup?", true, ShootoutDifficulty.EASY, "Andrés Iniesta's 116th-minute goal beat the Netherlands.", "WORLD CUP"),
        yn("se_131", "Did Pelé win 3 FIFA World Cups?", true, ShootoutDifficulty.EASY, "Pelé won in 1958, 1962, and 1970 — the only player with 3.", "WORLD CUP"),
        yn("se_132", "Did Diego Maradona score the 'Hand of God' goal in 1986?", true, ShootoutDifficulty.EASY, "Maradona scored it against England in the 1986 quarter-final.", "WORLD CUP"),
        yn("se_133", "Did Manchester City win the 2021 Champions League Final?", false, ShootoutDifficulty.EASY, "Chelsea beat Man City 1-0 in Porto via Kai Havertz.", "UCL"),
        yn("se_134", "Did Tottenham win the 2019 Champions League Final?", false, ShootoutDifficulty.EASY, "Liverpool beat Tottenham 2-0 in Madrid.", "UCL"),
        yn("se_135", "Is Signal Iduna Park home to Borussia Dortmund?", true, ShootoutDifficulty.EASY, "Famous for the 25,000-capacity Yellow Wall.", "STADIUM"),
        yn("se_136", "Is the Santiago Bernabéu in Barcelona?", false, ShootoutDifficulty.EASY, "The Santiago Bernabéu is Real Madrid's home in Madrid.", "STADIUM"),
        yn("se_137", "Did Neymar win the Champions League with PSG?", false, ShootoutDifficulty.EASY, "Neymar won the UCL with Barcelona in 2015, finishing runner-up with PSG in 2020.", "UCL"),
        yn("se_138", "Did Erling Haaland win the treble in his first Man City season?", true, ShootoutDifficulty.EASY, "Haaland scored 52 goals in the 2022-23 treble campaign.", "PREMIER LEAGUE"),
        yn("se_139", "Did Kylian Mbappé win the 2022 World Cup Golden Boot?", true, ShootoutDifficulty.EASY, "Mbappé scored 8 goals including a final hat-trick.", "WORLD CUP"),
        yn("se_140", "Is AC Milan nicknamed 'The Old Lady'?", false, ShootoutDifficulty.EASY, "Juventus is nicknamed 'The Old Lady' (La Vecchia Signora).", "CLUBS"),
        yn("se_141", "Is Arsenal nicknamed 'The Gunners'?", true, ShootoutDifficulty.EASY, "Founded by munitions workers in Woolwich in 1886.", "CLUBS"),
        yn("se_142", "Did Mohamed Salah win the Premier League Golden Boot 3+ times?", true, ShootoutDifficulty.EASY, "Salah has won the Golden Boot four times.", "PREMIER LEAGUE"),
        yn("se_143", "Did Lamine Yamal win Euro 2024 with Spain?", true, ShootoutDifficulty.EASY, "Yamal won Young Player of the Tournament at age 17.", "EURO"),
        yn("se_144", "Did Argentina win Copa América 2024?", true, ShootoutDifficulty.EASY, "Argentina beat Colombia 1-0 in extra time in Miami.", "COPA AMÉRICA"),
        yn("se_145", "Is the Ballon d'Or awarded annually by France Football?", true, ShootoutDifficulty.EASY, "First awarded in 1956 to Stanley Matthews.", "AWARDS")
    )

    // =========================================================================
    // MEDIUM TIER (145 Questions) — Upper-Mid & Bottom Corners
    // =========================================================================
    private fun buildMediumBank(): List<ShootoutQuestion> = listOf(
        // Tricky Club Checks (YES/NO) — 50
        yn("sm_001", "Did Mohamed Salah play for Chelsea?", true, ShootoutDifficulty.MEDIUM, "Salah joined Chelsea from Basel in 2014 before Fiorentina and Roma."),
        yn("sm_002", "Did Kevin De Bruyne play for Chelsea?", true, ShootoutDifficulty.MEDIUM, "De Bruyne made 9 appearances for Chelsea before Wolfsburg."),
        yn("sm_003", "Did Thierry Henry play for Juventus?", true, ShootoutDifficulty.MEDIUM, "Henry spent half a season at Juventus in 1999 before Arsenal."),
        yn("sm_004", "Did Andrea Pirlo play for Inter Milan?", true, ShootoutDifficulty.MEDIUM, "Pirlo played for Inter (1998–2001) before AC Milan and Juventus."),
        yn("sm_005", "Did Zlatan Ibrahimović play for Barcelona?", true, ShootoutDifficulty.MEDIUM, "Zlatan scored 22 goals in 2009-10 for Barcelona."),
        yn("sm_006", "Did Zlatan Ibrahimović play for Arsenal?", false, ShootoutDifficulty.MEDIUM, "Zlatan famously turned down a trial at Arsenal."),
        yn("sm_007", "Did Ronaldo Nazário play for AC Milan?", true, ShootoutDifficulty.MEDIUM, "Ronaldo played for both Inter (1997-2002) and AC Milan (2007-08)."),
        yn("sm_008", "Did David Beckham play for AC Milan?", true, ShootoutDifficulty.MEDIUM, "Beckham had two loan spells at AC Milan in 2009 and 2010."),
        yn("sm_009", "Did David Beckham play for Paris Saint-Germain?", true, ShootoutDifficulty.MEDIUM, "Beckham ended his playing career at PSG in 2013."),
        yn("sm_010", "Did Frank Lampard play for Manchester City?", true, ShootoutDifficulty.MEDIUM, "Lampard spent 2014-15 at Man City and even scored against Chelsea."),
        yn("sm_011", "Did Petr Čech play for Arsenal?", true, ShootoutDifficulty.MEDIUM, "Čech made 139 appearances for Arsenal after 11 years at Chelsea."),
        yn("sm_012", "Did Cesc Fàbregas play for Chelsea?", true, ShootoutDifficulty.MEDIUM, "Fàbregas won two Premier League titles with Chelsea."),
        yn("sm_013", "Did Robin van Persie play for Manchester United?", true, ShootoutDifficulty.MEDIUM, "Van Persie won the 2012-13 Premier League & Golden Boot with Man Utd."),
        yn("sm_014", "Did Alexis Sánchez play for Barcelona?", true, ShootoutDifficulty.MEDIUM, "Sánchez played 3 seasons at Barcelona before Arsenal."),
        yn("sm_015", "Did Mesut Özil play for Real Madrid?", true, ShootoutDifficulty.MEDIUM, "Özil provided 80+ assists for Real Madrid from 2010 to 2013."),
        yn("sm_016", "Did Ángel Di María play for Manchester United?", true, ShootoutDifficulty.MEDIUM, "Di María joined Man Utd for £59.7M in 2014 before PSG."),
        yn("sm_017", "Did Toni Kroos play for Bayer Leverkusen?", true, ShootoutDifficulty.MEDIUM, "Kroos starred on loan at Leverkusen from 2009 to 2010."),
        yn("sm_018", "Did Xabi Alonso play for Bayern Munich?", true, ShootoutDifficulty.MEDIUM, "Alonso won 3 Bundesliga titles with Bayern before retiring in 2017."),
        yn("sm_019", "Did Arjen Robben play for Real Madrid?", true, ShootoutDifficulty.MEDIUM, "Robben won La Liga with Real Madrid (2007–2009)."),
        yn("sm_020", "Did Wesley Sneijder play for Real Madrid?", true, ShootoutDifficulty.MEDIUM, "Sneijder played for Real Madrid from 2007 to 2009 before Inter."),
        yn("sm_021", "Did Samuel Eto'o play for Chelsea?", true, ShootoutDifficulty.MEDIUM, "Eto'o scored a hat-trick vs Man Utd during his 2013-14 Chelsea spell."),
        yn("sm_022", "Did Samuel Eto'o play for Real Madrid?", true, ShootoutDifficulty.MEDIUM, "Eto'o began his senior career at Real Madrid before Mallorca and Barça."),
        yn("sm_023", "Did Carlos Tevez play for West Ham United?", true, ShootoutDifficulty.MEDIUM, "Tevez kept West Ham up in 2006-07 before Man Utd and Man City."),
        yn("sm_024", "Did Luka Modrić play for Tottenham Hotspur?", true, ShootoutDifficulty.MEDIUM, "Modrić starred for Spurs from 2008 to 2012 before Real Madrid."),
        yn("sm_025", "Did Gareth Bale play for Southampton?", true, ShootoutDifficulty.MEDIUM, "Bale started as a left-back at Southampton."),
        yn("sm_026", "Did Virgil van Dijk play for Celtic?", true, ShootoutDifficulty.MEDIUM, "Van Dijk won two Scottish Premiership titles with Celtic."),
        yn("sm_027", "Did Sadio Mané play for Southampton?", true, ShootoutDifficulty.MEDIUM, "Mané scored a 2m 56s hat-trick for Southampton vs Aston Villa."),
        yn("sm_028", "Did Philippe Coutinho play for Inter Milan?", true, ShootoutDifficulty.MEDIUM, "Inter signed Coutinho as a teenager before Liverpool bought him."),
        yn("sm_029", "Did Romelu Lukaku play for Everton?", true, ShootoutDifficulty.MEDIUM, "Lukaku scored 87 goals for Everton."),
        yn("sm_030", "Did Pierre-Emerick Aubameyang play for AC Milan?", true, ShootoutDifficulty.MEDIUM, "Aubameyang came through AC Milan's academy."),
        yn("sm_031", "Did Robert Lewandowski ever play for Real Madrid?", false, ShootoutDifficulty.MEDIUM, "Lewandowski played for Dortmund, Bayern Munich, and Barcelona."),
        yn("sm_032", "Did Kylian Mbappé play for AS Monaco?", true, ShootoutDifficulty.MEDIUM, "Mbappé won the 2016-17 Ligue 1 title with Monaco."),
        yn("sm_033", "Did Achraf Hakimi play for Borussia Dortmund?", true, ShootoutDifficulty.MEDIUM, "Hakimi spent two electric seasons on loan at Dortmund (2018-20)."),
        yn("sm_034", "Did Achraf Hakimi play for Inter Milan?", true, ShootoutDifficulty.MEDIUM, "Hakimi won Serie A with Inter in 2020-21 before PSG."),
        yn("sm_035", "Did Ousmane Dembélé play for Borussia Dortmund?", true, ShootoutDifficulty.MEDIUM, "Dembélé dazzled at Dortmund in 2016-17 before joining Barcelona."),
        yn("sm_036", "Did Raphinha play for Leeds United?", true, ShootoutDifficulty.MEDIUM, "Raphinha starred for Leeds (2020–2022) before Barcelona."),
        yn("sm_037", "Did Declan Rice play for West Ham United?", true, ShootoutDifficulty.MEDIUM, "Rice captained West Ham to the 2023 Conference League trophy."),
        yn("sm_038", "Did Martin Ødegaard play for Real Madrid?", true, ShootoutDifficulty.MEDIUM, "Real Madrid signed Ødegaard at age 16 in 2015."),
        yn("sm_039", "Did Rodri play for Atlético Madrid?", true, ShootoutDifficulty.MEDIUM, "Rodri played for Atlético in 2018-19 before Man City."),
        yn("sm_040", "Did Julián Álvarez play for River Plate?", true, ShootoutDifficulty.MEDIUM, "Álvarez won the 2018 Copa Libertadores with River Plate."),
        yn("sm_041", "Did Alexis Mac Allister play for Brighton?", true, ShootoutDifficulty.MEDIUM, "Mac Allister starred at Brighton before joining Liverpool in 2023."),
        yn("sm_042", "Did Enzo Fernández play for Benfica?", true, ShootoutDifficulty.MEDIUM, "Benfica sold Enzo to Chelsea for £106.8M in Jan 2023."),
        yn("sm_043", "Did Casemiro play for FC Porto?", true, ShootoutDifficulty.MEDIUM, "Casemiro spent 2014-15 on loan at FC Porto from Real Madrid."),
        yn("sm_044", "Did Dani Alves play for Juventus?", true, ShootoutDifficulty.MEDIUM, "Alves won the Serie A double and reached the 2017 UCL Final with Juve."),
        yn("sm_045", "Did Thiago Silva play for AC Milan?", true, ShootoutDifficulty.MEDIUM, "Thiago Silva won the 2010-11 Scudetto with AC Milan."),
        yn("sm_046", "Did Sergio Ramos play for Sevilla?", true, ShootoutDifficulty.MEDIUM, "Ramos started at Sevilla and returned for 2023-24."),
        yn("sm_047", "Did Luis Suárez play for Ajax?", true, ShootoutDifficulty.MEDIUM, "Suárez scored 111 goals in 159 games for Ajax."),
        yn("sm_048", "Did Edinson Cavani play for Napoli?", true, ShootoutDifficulty.MEDIUM, "Cavani netted 104 goals in three seasons at Napoli."),
        yn("sm_049", "Did Radamel Falcao play for Chelsea?", true, ShootoutDifficulty.MEDIUM, "Falcao had loan spells at both Man Utd and Chelsea."),
        yn("sm_050", "Did Diego Costa play for Wolverhampton Wanderers?", true, ShootoutDifficulty.MEDIUM, "Diego Costa played 25 matches for Wolves in 2022-23."),

        // Head-to-Head Duels (MEDIUM) — 50
        q("sm_051", "UCL TITLES", "More Champions League titles?", "AC Milan", "Bayern Munich", 0, ShootoutDifficulty.MEDIUM, "AC Milan have 7 European Cups; Bayern Munich have 6."),
        q("sm_052", "UCL TITLES", "More Champions League titles?", "Ajax", "Inter Milan", 0, ShootoutDifficulty.MEDIUM, "Ajax have 4 European Cups; Inter have 3."),
        q("sm_053", "UCL TITLES", "More Champions League titles?", "Manchester United", "Juventus", 0, ShootoutDifficulty.MEDIUM, "Man Utd have 3 European Cups; Juventus have 2."),
        q("sm_054", "UCL TITLES", "More Champions League titles?", "Nottingham Forest", "Borussia Dortmund", 0, ShootoutDifficulty.MEDIUM, "Forest won 2 (1979, 1980); Dortmund have 1 (1997)."),
        q("sm_055", "UCL TITLES", "More Champions League titles?", "Benfica", "Chelsea", 1, ShootoutDifficulty.MEDIUM, "Wait — Benfica have 2 (1961, 1962) and Chelsea have 2 — let's compare Benfica vs Aston Villa!").let {
            q("sm_055", "UCL TITLES", "More Champions League titles?", "FC Porto", "Aston Villa", 0, ShootoutDifficulty.MEDIUM, "FC Porto have 2 (1987, 2004); Aston Villa have 1 (1982).")
        },
        q("sm_056", "EUROPA LEAGUE", "More Europa League / UEFA Cup titles?", "Sevilla FC", "Liverpool", 0, ShootoutDifficulty.MEDIUM, "Sevilla lead all-time with 7 titles; Liverpool have 3."),
        q("sm_057", "WORLD CUP", "More World Cup titles?", "Uruguay", "England", 0, ShootoutDifficulty.MEDIUM, "Uruguay won in 1930 & 1950 (2); England won in 1966 (1)."),
        q("sm_058", "WORLD CUP", "More World Cup titles?", "France", "Spain", 0, ShootoutDifficulty.MEDIUM, "France have 2 (1998, 2018); Spain have 1 (2010)."),
        q("sm_059", "EURO TITLES", "More UEFA Euro titles?", "Germany", "France", 0, ShootoutDifficulty.MEDIUM, "Germany have 3 Euros (1972, 1980, 1996); France have 2 (1984, 2000)."),
        q("sm_060", "EURO TITLES", "More UEFA Euro titles?", "Italy", "Portugal", 0, ShootoutDifficulty.MEDIUM, "Italy have 2 Euros (1968, 2020); Portugal have 1 (2016)."),
        q("sm_061", "BALLON D'OR", "More Ballon d'Or awards?", "Johan Cruyff", "Zinedine Zidane", 0, ShootoutDifficulty.MEDIUM, "Cruyff won 3 Ballon d'Ors; Zidane won 1 (1998)."),
        q("sm_062", "BALLON D'OR", "More Ballon d'Or awards?", "Michel Platini", "Ronaldinho", 0, ShootoutDifficulty.MEDIUM, "Platini won 3 straight (1983–85); Ronaldinho won 1."),
        q("sm_063", "BALLON D'OR", "More Ballon d'Or awards?", "Marco van Basten", "Kaká", 0, ShootoutDifficulty.MEDIUM, "Van Basten won 3 Ballon d'Ors; Kaká won 1."),
        q("sm_064", "BALLON D'OR", "More Ballon d'Or awards?", "Ronaldo Nazário", "Luka Modrić", 0, ShootoutDifficulty.MEDIUM, "Ronaldo won 2 (1997, 2002); Modrić won 1 (2018)."),
        q("sm_065", "PL GOALS", "More Premier League goals?", "Harry Kane", "Wayne Rooney", 0, ShootoutDifficulty.MEDIUM, "Kane scored 213 PL goals; Rooney scored 208."),
        q("sm_066", "PL GOALS", "More Premier League goals?", "Sergio Agüero", "Thierry Henry", 0, ShootoutDifficulty.MEDIUM, "Agüero scored 184 PL goals; Henry scored 175."),
        q("sm_067", "PL GOALS", "More Premier League goals?", "Frank Lampard", "Didier Drogba", 0, ShootoutDifficulty.MEDIUM, "Lampard scored 177 PL goals; Drogba scored 104."),
        q("sm_068", "PL ASSISTS", "More Premier League assists?", "Ryan Giggs", "Kevin De Bruyne", 0, ShootoutDifficulty.MEDIUM, "Giggs leads all-time with 162 PL assists."),
        q("sm_069", "UCL GOALS", "More Champions League goals?", "Robert Lewandowski", "Karim Benzema", 0, ShootoutDifficulty.MEDIUM, "Lewandowski passed 100+ UCL goals; Benzema finished with 90."),
        q("sm_070", "UCL GOALS", "More Champions League goals?", "Raúl", "Thierry Henry", 0, ShootoutDifficulty.MEDIUM, "Raúl scored 71 UCL goals; Henry scored 50."),
        q("sm_071", "WC GOALS", "More World Cup goals?", "Miroslav Klose", "Lionel Messi", 0, ShootoutDifficulty.MEDIUM, "Klose leads all-time with 16 World Cup goals; Messi has 13."),
        q("sm_072", "WC GOALS", "More World Cup goals?", "Kylian Mbappé", "Cristiano Ronaldo", 0, ShootoutDifficulty.MEDIUM, "Mbappé has 12 World Cup goals; Ronaldo has 8."),
        q("sm_073", "WC GOALS", "More World Cup goals?", "Ronaldo Nazário", "Pelé", 0, ShootoutDifficulty.MEDIUM, "Ronaldo scored 15 World Cup goals; Pelé scored 12."),
        q("sm_074", "TRANSFER FEE", "Higher transfer fee?", "Kylian Mbappé to PSG", "Philippe Coutinho to Barça", 0, ShootoutDifficulty.MEDIUM, "Mbappé cost €180M; Coutinho cost ~€135M-€145M."),
        q("sm_075", "TRANSFER FEE", "Higher transfer fee?", "Declan Rice to Arsenal", "Jude Bellingham to Madrid", 0, ShootoutDifficulty.MEDIUM, "Rice cost ~€116M (£105M); Bellingham base fee was €103M."),
        q("sm_076", "TRANSFER FEE", "Higher transfer fee?", "Moises Caicedo to Chelsea", "Jack Grealish to Man City", 0, ShootoutDifficulty.MEDIUM, "Caicedo cost £115M; Grealish cost £100M."),
        q("sm_077", "TRANSFER FEE", "Higher transfer fee?", "Paul Pogba to Man Utd", "Gareth Bale to Madrid", 0, ShootoutDifficulty.MEDIUM, "Pogba cost €105M in 2016; Bale cost €101M in 2013."),
        q("sm_078", "STADIUM", "Bigger stadium capacity?", "Signal Iduna Park", "Old Trafford", 0, ShootoutDifficulty.MEDIUM, "Signal Iduna Park holds ~81,365 vs Old Trafford's ~74,310."),
        q("sm_079", "STADIUM", "Bigger stadium capacity?", "San Siro", "Allianz Arena", 0, ShootoutDifficulty.MEDIUM, "San Siro holds ~75,817 vs Allianz Arena's ~75,024."),
        q("sm_080", "STADIUM", "Bigger stadium capacity?", "Estadio Azteca", "Maracanã", 0, ShootoutDifficulty.MEDIUM, "Azteca holds ~87,523 vs Maracanã's ~78,838."),
        q("sm_081", "CLUB AGE", "Older football club?", "Arsenal", "Chelsea", 0, ShootoutDifficulty.MEDIUM, "Arsenal was founded in 1886; Chelsea in 1905."),
        q("sm_082", "CLUB AGE", "Older football club?", "AC Milan", "Inter Milan", 0, ShootoutDifficulty.MEDIUM, "AC Milan was founded in 1899; Inter split away in 1908."),
        q("sm_083", "CLUB AGE", "Older football club?", "Barcelona", "Real Madrid", 0, ShootoutDifficulty.MEDIUM, "Barcelona was founded in 1899; Real Madrid in 1902."),
        q("sm_084", "CLUB AGE", "Older football club?", "Liverpool", "Paris Saint-Germain", 0, ShootoutDifficulty.MEDIUM, "Liverpool was founded in 1892; PSG in 1970."),
        q("sm_085", "CLUB AGE", "Older football club?", "Manchester United", "Bayern Munich", 0, ShootoutDifficulty.MEDIUM, "Man Utd (Newton Heath) was founded in 1878; Bayern in 1900."),
        q("sm_086", "MANAGERS", "More Champions League titles as manager?", "Carlo Ancelotti", "Pep Guardiola", 0, ShootoutDifficulty.MEDIUM, "Ancelotti leads all-time with 5; Pep has 3."),
        q("sm_087", "MANAGERS", "More Champions League titles as manager?", "Zinedine Zidane", "José Mourinho", 0, ShootoutDifficulty.MEDIUM, "Zidane won 3 straight (2016–18); Mourinho won 2."),
        q("sm_088", "MANAGERS", "More Premier League titles as manager?", "Sir Alex Ferguson", "Pep Guardiola", 0, ShootoutDifficulty.MEDIUM, "Ferguson won 13 Premier Leagues; Pep has 6."),
        q("sm_089", "MANAGERS", "More Premier League titles as manager?", "Arsène Wenger", "Jürgen Klopp", 0, ShootoutDifficulty.MEDIUM, "Wenger won 3 Premier Leagues; Klopp won 1."),
        q("sm_090", "SHIRT #", "What number did Zinedine Zidane wear at Real Madrid?", "#5", "#10", 0, ShootoutDifficulty.MEDIUM, "Zidane wore #5 at Real Madrid and #10 for France."),
        q("sm_091", "SHIRT #", "What number did Johan Cruyff famously make iconic?", "#14", "#10", 0, ShootoutDifficulty.MEDIUM, "Cruyff popularized #14 for Ajax and the Netherlands."),
        q("sm_092", "SHIRT #", "What number did Paolo Maldini have retired at AC Milan?", "#3", "#6", 0, ShootoutDifficulty.MEDIUM, "AC Milan retired #3 for Maldini (#6 was Franco Baresi)."),
        q("sm_093", "SHIRT #", "What number did Roberto Baggio famously wear?", "#10", "#9", 0, ShootoutDifficulty.MEDIUM, "Il Divin Codino was an iconic Italian #10."),
        q("sm_094", "SHIRT #", "What number did David Beckham wear at Real Madrid?", "#23", "#7", 0, ShootoutDifficulty.MEDIUM, "Raúl already wore #7, so Beckham chose Michael Jordan's #23."),
        q("sm_095", "SHIRT #", "What number did Trent Alexander-Arnold wear at Liverpool?", "#66", "#2", 0, ShootoutDifficulty.MEDIUM, "Alexander-Arnold kept his academy #66."),
        q("sm_096", "COPA AMÉRICA", "More Copa América titles?", "Uruguay", "Brazil", 0, ShootoutDifficulty.MEDIUM, "Uruguay have 15 Copa Américas; Brazil have 9."),
        q("sm_097", "AFCON", "More Africa Cup of Nations titles?", "Egypt", "Cameroon", 0, ShootoutDifficulty.MEDIUM, "Egypt lead all-time with 7 AFCONs; Cameroon have 5."),
        q("sm_098", "NATION", "Which nation does Achraf Hakimi represent?", "Morocco", "Spain", 0, ShootoutDifficulty.MEDIUM, "Born in Madrid, Hakimi plays for Morocco."),
        q("sm_099", "NATION", "Which nation does Alphonso Davies represent?", "Canada", "USA", 0, ShootoutDifficulty.MEDIUM, "Davies is Canada's biggest football star."),
        q("sm_100", "NATION", "Which nation does Christian Pulisic represent?", "USA", "Croatia", 0, ShootoutDifficulty.MEDIUM, "Pulisic captains the USMNT."),

        // Rapid True/False Trivia (MEDIUM) — 45
        yn("sm_101", "Did Bayer Leverkusen win the 2023-24 Bundesliga unbeaten?", true, ShootoutDifficulty.MEDIUM, "Xabi Alonso's Leverkusen went 28W-6D-0L!", "BUNDESLIGA"),
        yn("sm_102", "Did Bayer Leverkusen beat Atalanta in the 2024 Europa League Final?", false, ShootoutDifficulty.MEDIUM, "Atalanta won 3-0 via an Ademola Lookman hat-trick!", "EUROPA"),
        yn("sm_103", "Did Greece win Euro 2004?", true, ShootoutDifficulty.MEDIUM, "Greece stunned hosts Portugal 1-0 in Lisbon.", "EURO"),
        yn("sm_104", "Did Denmark win Euro 1992 after failing to qualify originally?", true, ShootoutDifficulty.MEDIUM, "Denmark replaced Yugoslavia and beat Germany 2-0 in the final.", "EURO"),
        yn("sm_105", "Did José Mourinho win the Champions League with Chelsea?", false, ShootoutDifficulty.MEDIUM, "Mourinho won the UCL with FC Porto (2004) and Inter (2010), not Chelsea.", "UCL"),
        yn("sm_106", "Did Inter Milan win the treble in 2010?", true, ShootoutDifficulty.MEDIUM, "Mourinho's Inter won Serie A, Coppa Italia, and the UCL.", "UCL"),
        yn("sm_107", "Did Barcelona win a sextuple (6 trophies) in 2009?", true, ShootoutDifficulty.MEDIUM, "Pep Guardiola's Barça won all 6 competitions in calendar year 2009.", "LA LIGA"),
        yn("sm_108", "Did Bayern Munich also win a sextuple in 2020-21?", true, ShootoutDifficulty.MEDIUM, "Hansi Flick's Bayern matched Barça's 6-trophy sweep.", "BUNDESLIGA"),
        yn("sm_109", "Did Clarence Seedorf win the UCL with three different clubs?", true, ShootoutDifficulty.MEDIUM, "Ajax (1995), Real Madrid (1998), and AC Milan (2003, 2007).", "UCL"),
        yn("sm_110", "Did Zlatan Ibrahimović ever win the UEFA Champions League?", false, ShootoutDifficulty.MEDIUM, "Despite winning 30+ trophies, Zlatan never won the UCL.", "UCL"),
        yn("sm_111", "Did Ronaldo Nazário ever win the UEFA Champions League?", false, ShootoutDifficulty.MEDIUM, "Il Fenômeno won 2 World Cups and 2 Ballon d'Ors, but never the UCL.", "UCL"),
        yn("sm_112", "Did Gianluigi Buffon ever win the UEFA Champions League?", false, ShootoutDifficulty.MEDIUM, "Buffon lost three UCL Finals (2003, 2015, 2017).", "UCL"),
        yn("sm_113", "Did Fabio Cannavaro win the 2006 Ballon d'Or as a defender?", true, ShootoutDifficulty.MEDIUM, "Cannavaro captained Italy to the 2006 World Cup.", "BALLON D'OR"),
        yn("sm_114", "Did George Weah win the Ballon d'Or?", true, ShootoutDifficulty.MEDIUM, "Weah won in 1995 — the only African winner to date.", "BALLON D'OR"),
        yn("sm_115", "Did Thierry Henry ever win the Ballon d'Or?", false, ShootoutDifficulty.MEDIUM, "Henry finished runner-up in 2003 and third in 2006.", "BALLON D'OR"),
        yn("sm_116", "Did Andrés Iniesta ever win the Ballon d'Or?", false, ShootoutDifficulty.MEDIUM, "Iniesta finished runner-up to Messi in 2010.", "BALLON D'OR"),
        yn("sm_117", "Did Croatia win the 2018 FIFA World Cup Final?", false, ShootoutDifficulty.MEDIUM, "Croatia finished runners-up after losing 4-2 to France.", "WORLD CUP"),
        yn("sm_118", "Did Morocco reach the 2022 FIFA World Cup Final?", false, ShootoutDifficulty.MEDIUM, "Morocco reached the semi-finals, losing 2-0 to France.", "WORLD CUP"),
        yn("sm_119", "Did Chile win back-to-back Copa Américas in 2015 and 2016?", true, ShootoutDifficulty.MEDIUM, "Chile beat Argentina on penalties in both finals.", "COPA AMÉRICA"),
        yn("sm_120", "Did Liverpool come back from 3-0 down in the 2005 UCL Final?", true, ShootoutDifficulty.MEDIUM, "The Miracle of Istanbul saw Liverpool beat AC Milan on penalties.", "UCL"),
        yn("sm_121", "Did Barcelona beat PSG 6-1 in 'La Remontada' (2017)?", true, ShootoutDifficulty.MEDIUM, "Sergi Roberto's 95th-minute goal overturned a 4-0 first-leg deficit.", "UCL"),
        yn("sm_122", "Did Germany beat Brazil 7-1 in the 2014 World Cup Semi-Final?", true, ShootoutDifficulty.MEDIUM, "The Mineirazo in Belo Horizonte shocked world football.", "WORLD CUP"),
        yn("sm_123", "Did Manchester United score 2 injury-time goals in the 1999 UCL Final?", true, ShootoutDifficulty.MEDIUM, "Sheringham (90+1') and Solskjær (90+3') beat Bayern 2-1.", "UCL"),
        yn("sm_124", "Did Real Madrid win three straight Champions Leagues (2016–2018)?", true, ShootoutDifficulty.MEDIUM, "Zidane's Madrid beat Atlético, Juventus, and Liverpool.", "UCL"),
        yn("sm_125", "Did Tottenham reach the 2019 Champions League Final?", true, ShootoutDifficulty.MEDIUM, "Lucas Moura's hat-trick vs Ajax sent Spurs to Madrid.", "UCL"),
        yn("sm_126", "Did Chelsea beat Bayern Munich in Munich in the 2012 UCL Final?", true, ShootoutDifficulty.MEDIUM, "Chelsea won 4-3 on penalties at Bayern's own Allianz Arena.", "UCL"),
        yn("sm_127", "Did Didier Deschamps win the World Cup as both player and manager?", true, ShootoutDifficulty.MEDIUM, "Captain in 1998 and manager in 2018.", "WORLD CUP"),
        yn("sm_128", "Did Franz Beckenbauer win the World Cup as both player and manager?", true, ShootoutDifficulty.MEDIUM, "Captain in 1974 and manager in 1990.", "WORLD CUP"),
        yn("sm_129", "Did Robert Lewandowski score 5 goals in 9 minutes vs Wolfsburg?", true, ShootoutDifficulty.MEDIUM, "One of the wildest feats in Bundesliga history (Sept 2015).", "BUNDESLIGA"),
        yn("sm_130", "Did Lionel Messi score 91 goals in a single calendar year (2012)?", true, ShootoutDifficulty.MEDIUM, "Breaking Gerd Müller's long-standing 85-goal mark.", "RECORDS"),
        yn("sm_131", "Did Erling Haaland score 36 goals in his debut Premier League season?", true, ShootoutDifficulty.MEDIUM, "Breaking the single-season PL record of 34.", "PREMIER LEAGUE"),
        yn("sm_132", "Did AS Roma win the inaugural UEFA Europa Conference League (2022)?", true, ShootoutDifficulty.MEDIUM, "Mourinho's Roma beat Feyenoord 1-0 in Tirana.", "EUROPA"),
        yn("sm_133", "Did West Ham win the 2023 UEFA Europa Conference League?", true, ShootoutDifficulty.MEDIUM, "Jarrod Bowen's 90th-minute goal beat Fiorentina 2-1.", "EUROPA"),
        yn("sm_134", "Did Olympiacos win the 2024 UEFA Europa Conference League?", true, ShootoutDifficulty.MEDIUM, "Ayoub El Kaabi's extra-time header beat Fiorentina 1-0 in Athens.", "EUROPA"),
        yn("sm_135", "Did Napoli win the 2022-23 Serie A title?", true, ShootoutDifficulty.MEDIUM, "Their first Scudetto in 33 years since Maradona.", "SERIE A"),
        yn("sm_136", "Did Inter Milan beat Sevilla in the 2020 Europa League Final?", false, ShootoutDifficulty.MEDIUM, "Sevilla won 3-2 in Cologne.", "EUROPA"),
        yn("sm_137", "Did Manchester United win the 2021 Europa League Final?", false, ShootoutDifficulty.MEDIUM, "Villarreal beat Man Utd 11-10 on penalties in Gdańsk.", "EUROPA"),
        yn("sm_138", "Did Eintracht Frankfurt win the 2022 Europa League?", true, ShootoutDifficulty.MEDIUM, "Frankfurt beat Rangers on penalties in Seville.", "EUROPA"),
        yn("sm_139", "Did Jamie Vardy score in 11 consecutive Premier League matches?", true, ShootoutDifficulty.MEDIUM, "Breaking Ruud van Nistelrooy's 10-game record in 2015.", "PREMIER LEAGUE"),
        yn("sm_140", "Did Sadio Mané win AFCON 2021 with Senegal?", true, ShootoutDifficulty.MEDIUM, "Mané converted the winning shootout penalty against Egypt.", "AFCON"),
        yn("sm_141", "Did Ivory Coast win AFCON 2023 on home soil?", true, ShootoutDifficulty.MEDIUM, "Sébastien Haller scored the winner vs Nigeria in Abidjan.", "AFCON"),
        yn("sm_142", "Did Ousmane Dembélé win the 2025 Ballon d'Or?", true, ShootoutDifficulty.MEDIUM, "Dembélé starred in PSG's historic 2024-25 season.", "BALLON D'OR"),
        yn("sm_143", "Did PSG win the 2025 UEFA Champions League?", true, ShootoutDifficulty.MEDIUM, "Luis Enrique led PSG to their first European crown in Munich.", "UCL"),
        yn("sm_144", "Did Harry Kane win his first major trophy with Bayern Munich?", true, ShootoutDifficulty.MEDIUM, "Kane lifted the Bundesliga Meisterschale with Bayern.", "BUNDESLIGA"),
        yn("sm_145", "Did Newcastle United win the 2025 EFL Cup (Carabao Cup)?", true, ShootoutDifficulty.MEDIUM, "Ending a 70-year major domestic trophy drought at Wembley.", "CUP")
    )

    // =========================================================================
    // HARD TIER (145 Questions) — Top Bins & Side Netting!
    // =========================================================================
    private fun buildHardBank(): List<ShootoutQuestion> = listOf(
        // Obscure Club Checks (YES/NO) — 50
        yn("sh_001", "Did Pep Guardiola play for Brescia in Serie A?", true, ShootoutDifficulty.HARD, "Pep played alongside Roberto Baggio at Brescia."),
        yn("sh_002", "Did Roberto Carlos play for Inter Milan?", true, ShootoutDifficulty.HARD, "Inter sold Roberto Carlos to Real Madrid in 1996 after one season."),
        yn("sh_003", "Did Dennis Bergkamp play for Inter Milan?", true, ShootoutDifficulty.HARD, "Bergkamp spent two seasons at Inter (1993–95) before Arsenal."),
        yn("sh_004", "Did Patrick Vieira play for AC Milan?", true, ShootoutDifficulty.HARD, "Vieira played 5 games for AC Milan before joining Arsenal in 1996."),
        yn("sh_005", "Did Edgar Davids play for Tottenham Hotspur?", true, ShootoutDifficulty.HARD, "Davids made 40 league appearances for Spurs (2005–07)."),
        yn("sh_006", "Did Rivaldo play for Olympiacos?", true, ShootoutDifficulty.HARD, "Rivaldo won three Greek titles with Olympiacos (2004–07)."),
        yn("sh_007", "Did Marcelo Bielsa manage Lille OSC?", true, ShootoutDifficulty.HARD, "Bielsa briefly managed Lille in 2017."),
        yn("sh_008", "Did Ronaldinho play for Querétaro in Mexico?", true, ShootoutDifficulty.HARD, "Ronaldinho reached the Liga MX final with Querétaro in 2015."),
        yn("sh_009", "Did Andrés Iniesta play for Emirates Club in the UAE?", true, ShootoutDifficulty.HARD, "Iniesta joined Emirates Club in 2023 after Vissel Kobe."),
        yn("sh_010", "Did Xavi Hernández play for Al-Sadd?", true, ShootoutDifficulty.HARD, "Xavi played for and later managed Al-Sadd in Qatar."),
        yn("sh_011", "Did Raúl González play for Schalke 04?", true, ShootoutDifficulty.HARD, "Raúl scored 40 goals and reached the 2011 UCL Semi-Final with Schalke."),
        yn("sh_012", "Did Gerard Piqué play for Real Zaragoza?", true, ShootoutDifficulty.HARD, "Piqué spent 2006-07 on loan at Zaragoza from Man Utd."),
        yn("sh_013", "Did Dani Carvajal play for Bayer Leverkusen?", true, ShootoutDifficulty.HARD, "Carvajal excelled at Leverkusen in 2012-13 before Real Madrid bought him back."),
        yn("sh_014", "Did Fabinho play for Real Madrid?", true, ShootoutDifficulty.HARD, "Fabinho made 1 La Liga appearance for Real Madrid in 2013."),
        yn("sh_015", "Did Juan Mata play for Real Madrid Castilla?", true, ShootoutDifficulty.HARD, "Mata developed in Real Madrid's academy before Valencia."),
        yn("sh_016", "Did Marcos Alonso play for Bolton Wanderers?", true, ShootoutDifficulty.HARD, "Alonso played for Bolton and Sunderland before Fiorentina and Chelsea."),
        yn("sh_017", "Did Serge Gnabry play for West Bromwich Albion?", true, ShootoutDifficulty.HARD, "Gnabry had a brief loan at West Brom from Arsenal in 2015."),
        yn("sh_018", "Did Joshua Kimmich play for RB Leipzig?", true, ShootoutDifficulty.HARD, "Kimmich starred for Leipzig in the 3. Liga & 2. Bundesliga before Bayern."),
        yn("sh_019", "Did Jamie Vardy play for Fleetwood Town?", true, ShootoutDifficulty.HARD, "Leicester signed Vardy from non-league Fleetwood for £1M in 2012."),
        yn("sh_020", "Did N'Golo Kanté play for SM Caen?", true, ShootoutDifficulty.HARD, "Leicester signed Kanté from French side Caen in 2015."),
        yn("sh_021", "Did Riyad Mahrez play for Le Havre?", true, ShootoutDifficulty.HARD, "Leicester bought Mahrez from Ligue 2's Le Havre for ~£400k."),
        yn("sh_022", "Did Andrew Robertson play for Queen's Park in Scotland?", true, ShootoutDifficulty.HARD, "Robertson played amateur football for Queen's Park before Dundee Utd & Hull."),
        yn("sh_023", "Did Olivier Giroud play for Tours FC?", true, ShootoutDifficulty.HARD, "Giroud was Ligue 2 top scorer with Tours before Montpellier."),
        yn("sh_024", "Did Didier Drogba play for Le Mans?", true, ShootoutDifficulty.HARD, "Drogba spent four seasons at Le Mans before Guingamp and Marseille."),
        yn("sh_025", "Did Thibaut Courtois play for KRC Genk?", true, ShootoutDifficulty.HARD, "Courtois won the Belgian league with Genk at age 18."),
        yn("sh_026", "Did Jan Oblak play for Benfica?", true, ShootoutDifficulty.HARD, "Atlético Madrid signed Oblak from Benfica in 2014."),
        yn("sh_027", "Did Alisson Becker play for Internacional?", true, ShootoutDifficulty.HARD, "Alisson started his career at Internacional in Porto Alegre."),
        yn("sh_028", "Did Ederson play for Rio Ave?", true, ShootoutDifficulty.HARD, "Ederson played for Rio Ave before Benfica and Man City."),
        yn("sh_029", "Did Emiliano Martínez play for Getafe?", true, ShootoutDifficulty.HARD, "Martínez had a loan spell at Getafe from Arsenal in 2017-18."),
        yn("sh_030", "Did Bernardo Silva play for AS Monaco?", true, ShootoutDifficulty.HARD, "Bernardo starred in Monaco's 2016-17 Ligue 1 title run."),
        yn("sh_031", "Did Bruno Fernandes play for Udinese?", true, ShootoutDifficulty.HARD, "Bruno played for Novara, Udinese, and Sampdoria in Italy."),
        yn("sh_032", "Did João Cancelo play for Inter Milan?", true, ShootoutDifficulty.HARD, "Cancelo spent 2017-18 on loan at Inter from Valencia."),
        yn("sh_033", "Did Rúben Dias ever play for FC Porto?", false, ShootoutDifficulty.HARD, "Rúben Dias came through Benfica's academy before Man City."),
        yn("sh_034", "Did Rafael Leão play for LOSC Lille?", true, ShootoutDifficulty.HARD, "AC Milan signed Leão from Lille in 2019."),
        yn("sh_035", "Did Victor Osimhen play for VfL Wolfsburg?", true, ShootoutDifficulty.HARD, "Osimhen moved to Wolfsburg in 2017 before Charleroi, Lille, and Napoli."),
        yn("sh_036", "Did Khvicha Kvaratskhelia play for Rubin Kazan?", true, ShootoutDifficulty.HARD, "Kvaratskhelia starred at Rubin Kazan before Dinamo Batumi and Napoli."),
        yn("sh_037", "Did Federico Valverde play for Deportivo La Coruña?", true, ShootoutDifficulty.HARD, "Valverde spent 2017-18 on loan at Depor from Real Madrid."),
        yn("sh_038", "Did Eduardo Camavinga play for Stade Rennais?", true, ShootoutDifficulty.HARD, "Camavinga broke through at Rennes at age 16."),
        yn("sh_039", "Did Aurélien Tchouaméni play for Bordeaux?", true, ShootoutDifficulty.HARD, "Tchouaméni came through Bordeaux's academy before Monaco and Real Madrid."),
        yn("sh_040", "Did William Saliba play for Marseille?", true, ShootoutDifficulty.HARD, "Saliba won Ligue 1 Young Player of the Year on loan at Marseille in 2021-22."),
        yn("sh_041", "Did Pedri play for UD Las Palmas?", true, ShootoutDifficulty.HARD, "Barcelona signed Pedri from Las Palmas in 2019."),
        yn("sh_042", "Did Gavi come through Real Betis's youth academy?", true, ShootoutDifficulty.HARD, "Gavi scored 95 youth goals for Betis before joining La Masia at age 11."),
        yn("sh_043", "Did Rodrygo play for Santos?", true, ShootoutDifficulty.HARD, "Real Madrid signed Rodrygo from Santos in 2019."),
        yn("sh_044", "Did Vinícius Júnior play for Flamengo?", true, ShootoutDifficulty.HARD, "Real Madrid agreed to sign Vinícius from Flamengo at age 16."),
        yn("sh_045", "Did Lautaro Martínez play for Racing Club?", true, ShootoutDifficulty.HARD, "Inter signed Lautaro from Racing Club in Argentina in 2018."),
        yn("sh_046", "Did Nicolò Barella play for Cagliari?", true, ShootoutDifficulty.HARD, "Barella was born in Cagliari and captained his hometown club before Inter."),
        yn("sh_047", "Did Sandro Tonali play for Brescia?", true, ShootoutDifficulty.HARD, "Tonali broke through at Brescia before AC Milan and Newcastle."),
        yn("sh_048", "Did Florian Wirtz play in FC Köln's youth academy?", true, ShootoutDifficulty.HARD, "Leverkusen signed Wirtz from rivals Köln in January 2020."),
        yn("sh_049", "Did Jamal Musiala spend 8 years in Chelsea's academy?", true, ShootoutDifficulty.HARD, "Musiala developed at Chelsea before moving to Bayern Munich in 2019."),
        yn("sh_050", "Did Harry Kane ever play on loan for Leicester City?", true, ShootoutDifficulty.HARD, "Kane had loans at Leyton Orient, Millwall, Norwich, and Leicester."),

        // Close Head-to-Head Duels (HARD) — 50
        q("sh_051", "UCL FINALS", "Lost MORE Champions League Finals?", "Juventus", "Benfica", 0, ShootoutDifficulty.HARD, "Juventus lost 7 European Cup finals; Benfica lost 5."),
        q("sh_052", "UCL ASSISTS", "More all-time Champions League assists?", "Cristiano Ronaldo", "Lionel Messi", 0, ShootoutDifficulty.HARD, "Ronaldo leads with 42 UCL assists; Messi has 40."),
        q("sh_053", "WC FINALS", "More FIFA World Cup Final appearances?", "Germany", "Brazil", 0, ShootoutDifficulty.HARD, "Germany have played in 8 World Cup Finals; Brazil in 7."),
        q("sh_054", "PL CLEAN SHEETS", "More Premier League clean sheets?", "Petr Čech", "David James", 0, ShootoutDifficulty.HARD, "Petr Čech holds the record with 202 PL clean sheets; James has 169."),
        q("sh_055", "PL APPEARANCES", "More Premier League appearances?", "Gareth Barry", "Ryan Giggs", 0, ShootoutDifficulty.HARD, "Barry leads with 653 PL games; Giggs has 632 (Milner is chasing)."),
        q("sh_056", "SERIE A GOALS", "More all-time Serie A goals?", "Silvio Piola", "Francesco Totti", 0, ShootoutDifficulty.HARD, "Piola leads all-time with 274 Serie A goals; Totti has 250."),
        q("sh_057", "BUNDESLIGA GOALS", "More all-time Bundesliga goals?", "Gerd Müller", "Robert Lewandowski", 0, ShootoutDifficulty.HARD, "Gerd Müller leads with 365; Lewandowski finished on 312."),
        q("sh_058", "LA LIGA GOALS", "More all-time La Liga goals?", "Cristiano Ronaldo", "Telmo Zarra", 0, ShootoutDifficulty.HARD, "Ronaldo scored 311 La Liga goals; Zarra scored 251."),
        q("sh_059", "EURO GOALS", "More all-time UEFA Euro goals?", "Cristiano Ronaldo", "Michel Platini", 0, ShootoutDifficulty.HARD, "Ronaldo leads with 14 Euro goals; Platini scored 9 (all in 1984!)."),
        q("sh_060", "UCL APPS", "More Champions League appearances?", "Cristiano Ronaldo", "Iker Casillas", 0, ShootoutDifficulty.HARD, "Ronaldo leads with 183 UCL apps; Casillas has 177."),
        q("sh_061", "INTL GOALS", "More international goals?", "Lionel Messi", "Ali Daei", 0, ShootoutDifficulty.HARD, "Messi has 112+ international goals; Ali Daei scored 108."),
        q("sh_062", "INTL CAPS", "More international caps?", "Cristiano Ronaldo", "Sergio Ramos", 0, ShootoutDifficulty.HARD, "Ronaldo holds the men's world record with 215+ caps; Ramos has 180."),
        q("sh_063", "WC SCORERS", "More World Cup goals in a SINGLE tournament?", "Just Fontaine (13)", "Gerd Müller (10)", 0, ShootoutDifficulty.HARD, "Fontaine's 13 goals in 1958 remains an untouched World Cup record."),
        q("sh_064", "UCL RECORD", "Most goals in a SINGLE UCL season?", "Cristiano Ronaldo (17)", "Karim Benzema (15)", 0, ShootoutDifficulty.HARD, "Ronaldo netted 17 in 2013-14; Benzema & Lewandowski hit 15."),
        q("sh_065", "FA CUP", "More FA Cup titles?", "Arsenal", "Manchester United", 0, ShootoutDifficulty.HARD, "Arsenal lead all-time with 14 FA Cups; Man Utd have 13."),
        q("sh_066", "COPA DEL REY", "More Copa del Rey titles?", "Barcelona", "Athletic Club", 0, ShootoutDifficulty.HARD, "Barcelona have 31+; Athletic Club have 24 (more than Real Madrid's 20)."),
        q("sh_067", "COPA DEL REY", "More Copa del Rey titles?", "Athletic Club", "Real Madrid", 0, ShootoutDifficulty.HARD, "Athletic Club (24) have won more Copas del Rey than Real Madrid (20)."),
        q("sh_068", "LIBERTADORES", "More Copa Libertadores titles?", "Independiente", "Boca Juniors", 0, ShootoutDifficulty.HARD, "Independiente lead all-time with 7 (won all 7 finals!); Boca have 6."),
        q("sh_069", "UCL WINNERS", "Won the European Cup FIRST?", "Celtic (1967)", "Manchester United (1968)", 0, ShootoutDifficulty.HARD, "Celtic's Lisbon Lions became the first British winners in 1967."),
        q("sh_070", "UCL WINNERS", "Won the European Cup FIRST?", "Feyenoord (1970)", "Ajax (1971)", 0, ShootoutDifficulty.HARD, "Feyenoord were the first Dutch club to lift the European Cup in 1970."),
        q("sh_071", "UCL WINNERS", "Won the European Cup FIRST?", "Benfica (1961)", "Inter Milan (1964)", 0, ShootoutDifficulty.HARD, "Benfica ended Real Madrid's 5-year streak in 1961."),
        q("sh_072", "BALLON D'OR", "Won the Ballon d'Or FIRST?", "Stanley Matthews (1956)", "Alfredo Di Stéfano (1957)", 0, ShootoutDifficulty.HARD, "Matthews won the inaugural 1956 Ballon d'Or by 3 points."),
        q("sh_073", "BALLON D'OR", "Only goalkeeper to win Ballon d'Or?", "Lev Yashin", "Dino Zoff", 0, ShootoutDifficulty.HARD, "Yashin won in 1963; Zoff finished 2nd in 1973."),
        q("sh_074", "YOUNGEST", "Younger Ballon d'Or winner?", "Ronaldo Nazário (21)", "Michael Owen (22)", 0, ShootoutDifficulty.HARD, "Ronaldo won at 21y 3m in 1997 — still the youngest ever."),
        q("sh_075", "YOUNGEST", "Younger UCL Final goalscorer?", "Patrick Kluivert (18)", "Carlos Alberto (19)", 0, ShootoutDifficulty.HARD, "Kluivert was 18y 327d when he scored for Ajax in 1995."),
        q("sh_076", "FASTEST GOAL", "Faster UCL Final goal?", "Paolo Maldini (50s)", "Mohamed Salah (1m 48s)", 0, ShootoutDifficulty.HARD, "Maldini struck after 50 seconds in 2005; Salah's penalty was at 1:48 in 2019."),
        q("sh_077", "FASTEST GOAL", "Faster World Cup goal ever?", "Hakan Şükür (11s)", "Clint Dempsey (29s)", 0, ShootoutDifficulty.HARD, "Şükür scored after 10.89 seconds vs South Korea in 2002."),
        q("sh_078", "FASTEST HAT-TRICK", "Faster Premier League hat-trick?", "Sadio Mané (2m 56s)", "Robbie Fowler (4m 33s)", 0, ShootoutDifficulty.HARD, "Mané broke Fowler's 21-year record against Aston Villa in 2015."),
        q("sh_079", "TRANSFER FEE", "Higher transfer fee?", "Eden Hazard to Madrid", "Antoine Griezmann to Barça", 1, ShootoutDifficulty.HARD, "Griezmann's €120M clause topped Hazard's initial €100M base fee."),
        q("sh_080", "TRANSFER FEE", "Higher transfer fee?", "João Félix to Atlético", "Harry Maguire to Man Utd", 0, ShootoutDifficulty.HARD, "Félix cost €126M in 2019; Maguire cost €87M (£80M)."),
        q("sh_081", "TRANSFER FEE", "Higher transfer fee?", "Virgil van Dijk to Liverpool", "Alisson to Liverpool", 0, ShootoutDifficulty.HARD, "Van Dijk cost £75M; Alisson cost £66.8M."),
        q("sh_082", "TRANSFER FEE", "Higher transfer fee?", "Kepa to Chelsea", "Alisson to Liverpool", 0, ShootoutDifficulty.HARD, "Kepa's €80M release clause remains the world-record goalkeeper fee."),
        q("sh_083", "STADIUM", "Bigger stadium capacity?", "Maracanã", "San Siro", 0, ShootoutDifficulty.HARD, "Maracanã holds ~78,838 vs San Siro's ~75,817."),
        q("sh_084", "STADIUM", "Bigger stadium capacity?", "Metropolitano (Madrid)", "Emirates Stadium", 0, ShootoutDifficulty.HARD, "Metropolitano holds ~70,460 vs Emirates' ~60,704."),
        q("sh_085", "STADIUM", "Bigger stadium capacity?", "Stade Vélodrome", "Parc des Princes", 0, ShootoutDifficulty.HARD, "Marseille's Vélodrome holds ~67,394 vs PSG's ~48,229."),
        q("sh_086", "STADIUM", "Bigger stadium capacity?", "Celtic Park", "Anfield", 1, ShootoutDifficulty.HARD, "Anfield's expansion brought it to ~61,276 vs Celtic Park's ~60,411."),
        q("sh_087", "LIGUE 1", "More Ligue 1 titles?", "Saint-Étienne", "Marseille", 0, ShootoutDifficulty.HARD, "Saint-Étienne have 10 Ligue 1 titles; Marseille have 9."),
        q("sh_088", "EREDIVISIE", "More Eredivisie titles?", "Ajax", "PSV Eindhoven", 0, ShootoutDifficulty.HARD, "Ajax lead the Netherlands with 36 titles."),
        q("sh_089", "PRIMEIRA LIGA", "More Portuguese league titles?", "Benfica", "FC Porto", 0, ShootoutDifficulty.HARD, "Benfica lead Portugal with 38 titles; Porto have 30."),
        q("sh_090", "SCOTLAND", "More Scottish top-flight titles?", "Rangers", "Celtic", 0, ShootoutDifficulty.HARD, "Rangers and Celtic are neck-and-neck around 55 titles (Rangers reached 55 first)."),
        q("sh_091", "MANAGERS", "More European Cups as manager?", "Bob Paisley", "Sir Alex Ferguson", 0, ShootoutDifficulty.HARD, "Bob Paisley won 3 European Cups with Liverpool; Ferguson won 2."),
        q("sh_092", "MANAGERS", "Managed BOTH Barcelona and Real Madrid?", "Radomir Antić", "Pep Guardiola", 0, ShootoutDifficulty.HARD, "Antić is the ONLY coach to manage Real Madrid, Barcelona, AND Atlético Madrid!"),
        q("sh_093", "MANAGERS", "Won European Cup with 2 clubs?", "Ottmar Hitzfeld", "Arsène Wenger", 0, ShootoutDifficulty.HARD, "Hitzfeld won with Dortmund (1997) and Bayern Munich (2001)."),
        q("sh_094", "MANAGERS", "Won European Cup with 2 clubs?", "Jupp Heynckes", "Diego Simeone", 0, ShootoutDifficulty.HARD, "Heynckes won with Real Madrid (1998) and Bayern Munich (2013)."),
        q("sh_095", "NATION", "Which nation did Eusébio represent?", "Portugal", "Brazil", 0, ShootoutDifficulty.HARD, "Born in Mozambique, Eusébio starred for Portugal (9 goals at WC 1966)."),
        q("sh_096", "NATION", "Which nation did George Best represent?", "Northern Ireland", "Republic of Ireland", 0, ShootoutDifficulty.HARD, "Belfast-born Best earned 37 caps for Northern Ireland."),
        q("sh_097", "NATION", "Which nation did Ferenc Puskás primarily star for?", "Hungary", "Austria", 0, ShootoutDifficulty.HARD, "Puskás scored 84 goals in 85 matches for Hungary's Magical Magyars."),
        q("sh_098", "NATION", "Which nation did Alfredo Di Stéfano score 23 goals for?", "Spain", "Italy", 0, ShootoutDifficulty.HARD, "Di Stéfano played for Argentina, Colombia, and Spain (23 goals in 31 caps)."),
        q("sh_099", "WC FINAL", "Scored the 1966 World Cup Final hat-trick?", "Geoff Hurst", "Bobby Charlton", 0, ShootoutDifficulty.HARD, "Geoff Hurst scored 3 in England's 4-2 win over West Germany."),
        q("sh_100", "EURO FINAL", "Scored the Euro 1996 Golden Goal?", "Oliver Bierhoff", "Jürgen Klinsmann", 0, ShootoutDifficulty.HARD, "Bierhoff came off the bench to score both goals in Germany's 2-1 win."),

        // Hard Rapid True/False Trivia — 45
        yn("sh_101", "Did Barcelona win the 1986 European Cup Final in Seville?", false, ShootoutDifficulty.HARD, "Steaua Bucharest won on penalties with Helmut Duckadam saving all 4 kicks.", "UCL"),
        yn("sh_102", "Did Marseille win the 1991 European Cup Final?", false, ShootoutDifficulty.HARD, "Red Star Belgrade beat Marseille on penalties in Bari (Marseille won in 1993).", "UCL"),
        yn("sh_103", "Did Marseille win the 1993 Champions League?", true, ShootoutDifficulty.HARD, "Basile Boli's header beat AC Milan 1-0 in Munich.", "UCL"),
        yn("sh_104", "Did Nottingham Forest win more European Cups than English First Division titles?", true, ShootoutDifficulty.HARD, "Forest have 2 European Cups (1979, 1980) and 1 league title (1978)!", "RECORDS"),
        yn("sh_105", "Did Hamburger SV win the 1983 European Cup?", true, ShootoutDifficulty.HARD, "Felix Magath scored the only goal against Juventus in Athens.", "UCL"),
        yn("sh_106", "Did PSV Eindhoven win the 1988 European Cup on penalties?", true, ShootoutDifficulty.HARD, "Guus Hiddink's PSV beat Benfica 6-5 on penalties in Stuttgart.", "UCL"),
        yn("sh_107", "Did Newcastle United win the 1994-95 Premier League?", false, ShootoutDifficulty.HARD, "Blackburn Rovers won the 1994-95 title powered by Alan Shearer's 34 goals.", "PREMIER LEAGUE"),
        yn("sh_108", "Did PSG win Ligue 1 in 2011-12?", false, ShootoutDifficulty.HARD, "Montpellier shocked PSG to win Ligue 1 in 2011-12.", "LIGUE 1"),
        yn("sh_109", "Did Deportivo La Coruña win La Liga in 1999-2000?", true, ShootoutDifficulty.HARD, "'Super Depor' won their sole La Liga crown with Roy Makaay starring.", "LA LIGA"),
        yn("sh_110", "Did Kaiserslautern win the 1997-98 Bundesliga as a newly promoted side?", true, ShootoutDifficulty.HARD, "Otto Rehhagel pulled off the only promoted-champion miracle in Bundesliga history.", "BUNDESLIGA"),
        yn("sh_111", "Did Hellas Verona win Serie A in 1984-85?", true, ShootoutDifficulty.HARD, "Osvaldo Bagnoli's Verona shocked Juventus, Inter, and Maradona's Napoli.", "SERIE A"),
        yn("sh_112", "Did Sampdoria win Serie A in 1990-91?", true, ShootoutDifficulty.HARD, "Roberto Mancini and Gianluca Vialli led Sampdoria to the Scudetto.", "SERIE A"),
        yn("sh_113", "Did Boavista win the Portuguese Primeira Liga in 2000-01?", true, ShootoutDifficulty.HARD, "One of only two clubs outside the Big Three ever to win it.", "LEAGUES"),
        yn("sh_114", "Did Jens Lehmann get sent off in the 2006 UCL Final?", true, ShootoutDifficulty.HARD, "Sent off in the 18th minute — the first red card in a UCL Final.", "UCL"),
        yn("sh_115", "Did Didier Drogba get sent off in the 2008 UCL Final?", true, ShootoutDifficulty.HARD, "Drogba was dismissed in extra time in Moscow before redeeming himself in 2012.", "UCL"),
        yn("sh_116", "Did Juan Cuadrado get sent off in the 2017 UCL Final?", true, ShootoutDifficulty.HARD, "Juventus sub Cuadrado saw a second yellow in the 84th minute in Cardiff.", "UCL"),
        yn("sh_117", "Did Cafu play in three consecutive World Cup Finals (1994, 1998, 2002)?", true, ShootoutDifficulty.HARD, "The only player in history to appear in three straight World Cup Finals.", "WORLD CUP"),
        yn("sh_118", "Did Roger Milla score at a World Cup at age 42?", true, ShootoutDifficulty.HARD, "Cameroon's Milla scored vs Russia in 1994 — still the oldest World Cup scorer.", "WORLD CUP"),
        yn("sh_119", "Did Oleg Salenko score 5 goals in a single World Cup match (1994)?", true, ShootoutDifficulty.HARD, "Russia beat Cameroon 6-1; Salenko's 5-goal haul is still the single-match record.", "WORLD CUP"),
        yn("sh_120", "Did Martín Palermo miss THREE penalties in one Copa América match (1999)?", true, ShootoutDifficulty.HARD, "Argentina lost 3-0 to Colombia as Palermo missed all three spot-kicks!", "COPA AMÉRICA"),
        yn("sh_121", "Did Zinedine Zidane score 2 headers in the 1998 World Cup Final?", true, ShootoutDifficulty.HARD, "Zidane's two set-piece headers set up France's 3-0 win over Brazil.", "WORLD CUP"),
        yn("sh_122", "Did Marco Materazzi both score AND get headbutted in the 2006 WC Final?", true, ShootoutDifficulty.HARD, "Materazzi equalized in the 19th minute and converted in the shootout.", "WORLD CUP"),
        yn("sh_123", "Did Diego Forlán win the 2010 World Cup Golden Ball?", true, ShootoutDifficulty.HARD, "Forlán scored 5 goals as Uruguay finished fourth.", "WORLD CUP"),
        yn("sh_124", "Did Ronaldo Nazário win the 2002 World Cup Golden Ball?", false, ShootoutDifficulty.HARD, "Goalkeeper Oliver Kahn won the 2002 Golden Ball; Ronaldo won the Golden Boot.", "WORLD CUP"),
        yn("sh_125", "Did Salvatore Schillaci win BOTH Golden Ball & Golden Boot at Italia '90?", true, ShootoutDifficulty.HARD, "'Toto' Schillaci scored 6 goals as Italy's surprise hero.", "WORLD CUP"),
        yn("sh_126", "Did Paolo Rossi win the 1982 World Cup Golden Boot AND Ballon d'Or?", true, ShootoutDifficulty.HARD, "Rossi scored a hat-trick vs Brazil and netted in the final vs West Germany.", "WORLD CUP"),
        yn("sh_127", "Did Czechoslovakia win Euro 1976 with Antonín Panenka's famous chip?", true, ShootoutDifficulty.HARD, "Panenka chipped Sepp Maier to beat West Germany on penalties.", "EURO"),
        yn("sh_128", "Did the Soviet Union win the very first European Championship in 1960?", true, ShootoutDifficulty.HARD, "Led by Lev Yashin, beating Yugoslavia 2-1 in Paris.", "EURO"),
        yn("sh_129", "Did Michel Platini score 9 goals in a SINGLE Euro tournament (1984)?", true, ShootoutDifficulty.HARD, "Still the all-time single-Euro goal record.", "EURO"),
        yn("sh_130", "Did Thierry Henry score the Euro 2000 Golden Goal?", false, ShootoutDifficulty.HARD, "David Trezeguet scored the Euro 2000 Golden Goal against Italy.", "EURO"),
        yn("sh_131", "Did Fernando Torres win the Golden Boot at Euro 2012?", true, ShootoutDifficulty.HARD, "Torres won on the fewest-minutes tiebreaker with 3 goals and 1 assist.", "EURO"),
        yn("sh_132", "Did Gerónimo Rulli score AND save a penalty to win the 2021 Europa League Final?", true, ShootoutDifficulty.HARD, "Villarreal's keeper buried the 11th kick then denied David de Gea.", "EUROPA"),
        yn("sh_133", "Did Diego Milito score BOTH goals in the 2010 Champions League Final?", true, ShootoutDifficulty.HARD, "Milito struck in the 35th and 70th minutes against Bayern Munich.", "UCL"),
        yn("sh_134", "Did Lars Ricken score within 16 seconds of coming on in the 1997 UCL Final?", true, ShootoutDifficulty.HARD, "His first-touch lob sealed Dortmund's 3-1 win over Juventus.", "UCL"),
        yn("sh_135", "Did Ronald Koeman score the 1992 European Cup Final winner at Wembley?", true, ShootoutDifficulty.HARD, "His extra-time free kick gave Barcelona their very first European Cup.", "UCL"),
        yn("sh_136", "Did Juliano Belletti score the winning goal in the 2006 UCL Final?", true, ShootoutDifficulty.HARD, "Right-back Belletti scored his only Barcelona goal in the 80th minute in Paris.", "UCL"),
        yn("sh_137", "Did Daniele Massaro score a brace in AC Milan's 4-0 win over Barça in 1994?", true, ShootoutDifficulty.HARD, "Massaro struck twice before Savićević and Desailly completed the rout in Athens.", "UCL"),
        yn("sh_138", "Did Alfredo Di Stéfano score in FIVE consecutive European Cup Finals?", true, ShootoutDifficulty.HARD, "Scoring in every final from 1956 to 1960 for Real Madrid!", "UCL"),
        yn("sh_139", "Did Ferenc Puskás score 4 goals in the 1960 European Cup Final?", true, ShootoutDifficulty.HARD, "Real Madrid beat Eintracht Frankfurt 7-3 at Hampden Park.", "UCL"),
        yn("sh_140", "Did Zlatan Ibrahimović score for 6 different clubs in the UCL?", true, ShootoutDifficulty.HARD, "Ajax, Juventus, Inter, Barcelona, AC Milan, and PSG!", "UCL"),
        yn("sh_141", "Did Ruud Gullit win the 1987 Ballon d'Or?", true, ShootoutDifficulty.HARD, "Gullit dedicated the award to Nelson Mandela.", "BALLON D'OR"),
        yn("sh_142", "Did Ronaldo Nazário win the 1996 Ballon d'Or?", false, ShootoutDifficulty.HARD, "Matthias Sammer edged Ronaldo by 1 point in 1996; Ronaldo won in 1997.", "BALLON D'OR"),
        yn("sh_143", "Did Pavel Nedvěd win the 2003 Ballon d'Or?", true, ShootoutDifficulty.HARD, "Nedvěd beat Thierry Henry and Paolo Maldini.", "BALLON D'OR"),
        yn("sh_144", "Did Andriy Shevchenko win the 2004 Ballon d'Or?", true, ShootoutDifficulty.HARD, "Shevchenko led AC Milan to the 2003-04 Scudetto.", "BALLON D'OR"),
        yn("sh_145", "Did Luis Suárez Miramontes (Spain) win the 1960 Ballon d'Or?", true, ShootoutDifficulty.HARD, "He remained the only Spanish-born men's winner until Rodri in 2024!", "BALLON D'OR")
    )
}
