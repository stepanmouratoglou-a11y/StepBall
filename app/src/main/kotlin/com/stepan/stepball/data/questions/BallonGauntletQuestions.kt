package com.stepan.stepball.data

import kotlin.random.Random

enum class GauntletEra(val label: String, val badge: String) {
    ERA_1990S("1990s Classics", "1990s"),
    ERA_2000S("2000s Galácticos", "2000s"),
    ERA_2010S("2010s Superstars", "2010s"),
    ERA_2020S("2020s Modern Icons", "2020s"),
    BOSS_FINALE("Grand Boss Round", "BOSS")
}

data class GauntletQuestion(
    val id: String,
    val era: GauntletEra,
    val prompt: String,
    val correctAnswer: String,
    val options: List<String>,
    val fact: String,
    val isBoss: Boolean = false
)

internal data class RawGauntletQuestion(
    val id: String,
    val era: GauntletEra,
    val prompt: String,
    val correct: String,
    val wrongs: List<String>,
    val fact: String
)

object BallonGauntletQuestionBank {
    private val rawQuestions: List<RawGauntletQuestion> = listOf(
        // ── 1990s CLASSICS (12) ──
        RawGauntletQuestion("g90_1", GauntletEra.ERA_1990S, "Who became the only African player ever to win the Ballon d'Or in 1995?", "George Weah", listOf("Samuel Eto'o", "Didier Drogba", "Roger Milla"), "Weah starred for PSG and AC Milan before winning in 1995."),
        RawGauntletQuestion("g90_2", GauntletEra.ERA_1990S, "At age 21 in 1997, who became the youngest Ballon d'Or winner in history?", "Ronaldo Nazário", listOf("Michael Owen", "Zinedine Zidane", "Raúl"), "Il Fenomeno scored 47 goals in 49 games for Barcelona before joining Inter."),
        RawGauntletQuestion("g90_3", GauntletEra.ERA_1990S, "Which Italian playmaker won the 1993 Ballon d'Or while at Juventus?", "Roberto Baggio", listOf("Paolo Maldini", "Franco Baresi", "Gianluca Vialli"), "The Divine Ponytail led Juve to the 1993 UEFA Cup."),
        RawGauntletQuestion("g90_4", GauntletEra.ERA_1990S, "Which Bulgarian forward won the 1994 Ballon d'Or after winning the World Cup Golden Boot?", "Hristo Stoichkov", listOf("Romário", "Davor Šuker", "Gheorghe Hagi"), "Stoichkov scored 6 goals at USA '94 to lead Bulgaria to the semi-finals."),
        RawGauntletQuestion("g90_5", GauntletEra.ERA_1990S, "Which German sweeper won the 1996 Ballon d'Or after Euro '96 glory?", "Matthias Sammer", listOf("Jürgen Klinsmann", "Lothar Matthäus", "Oliver Kahn"), "Sammer was the last defender before Fabio Cannavaro to win the prize."),
        RawGauntletQuestion("g90_6", GauntletEra.ERA_1990S, "Which Dutch striker won his third Ballon d'Or in 1992 with AC Milan?", "Marco van Basten", listOf("Ruud Gullit", "Dennis Bergkamp", "Frank Rijkaard"), "Van Basten won in 1988, 1989, and 1992."),
        RawGauntletQuestion("g90_7", GauntletEra.ERA_1990S, "Which French midfielder scored twice in the 1998 World Cup final to seal that year's Ballon d'Or?", "Zinedine Zidane", listOf("Thierry Henry", "Youri Djorkaeff", "Didier Deschamps"), "Zidane headed two corners past Brazil in Paris."),
        RawGauntletQuestion("g90_8", GauntletEra.ERA_1990S, "Which Brazilian won the 1999 Ballon d'Or while starring for Barcelona?", "Rivaldo", listOf("Ronaldinho", "Ronaldo Nazário", "Roberto Carlos"), "Rivaldo also won the Copa América Golden Boot in 1999."),
        RawGauntletQuestion("g90_9", GauntletEra.ERA_1990S, "Which German captain lifted the 1990 World Cup and won that year's Ballon d'Or?", "Lothar Matthäus", listOf("Andreas Brehme", "Rudi Völler", "Karl-Heinz Rummenigge"), "Matthäus played in five FIFA World Cups."),
        RawGauntletQuestion("g90_10", GauntletEra.ERA_1990S, "Which French striker won the 1991 Ballon d'Or with Olympique de Marseille?", "Jean-Pierre Papin", listOf("Eric Cantona", "David Ginola", "Laurent Blanc"), "Papin was Europe's top scorer for five straight Ligue 1 seasons."),
        RawGauntletQuestion("g90_11", GauntletEra.ERA_1990S, "Which club won the 1999 Champions League with two stoppage-time goals at Camp Nou?", "Manchester United", listOf("Bayern Munich", "Juventus", "Real Madrid"), "Sheringham and Solskjær completed United's historic 1999 Treble."),
        RawGauntletQuestion("g90_12", GauntletEra.ERA_1990S, "Which teenage Dutch forward scored the winner for Ajax in the 1995 Champions League Final?", "Patrick Kluivert", listOf("Clarence Seedorf", "Edgar Davids", "Marc Overmars"), "Kluivert was just 18 years old when he scored against AC Milan."),

        // ── 2000s GALÁCTICOS (12) ──
        RawGauntletQuestion("g00_1", GauntletEra.ERA_2000S, "Which Portuguese winger won the 2000 Ballon d'Or after a famous move from Barcelona to Real Madrid?", "Luís Figo", listOf("Rui Costa", "Deco", "Nuno Gomes"), "Figo narrowly edged Zinedine Zidane by 16 points in 2000."),
        RawGauntletQuestion("g00_2", GauntletEra.ERA_2000S, "Which Liverpool striker won the 2001 Ballon d'Or at age 22?", "Michael Owen", listOf("Steven Gerrard", "Robbie Fowler", "Alan Shearer"), "Owen won five trophies with Liverpool in 2001."),
        RawGauntletQuestion("g00_3", GauntletEra.ERA_2000S, "Which Czech midfielder won the 2003 Ballon d'Or with Juventus?", "Pavel Nedvěd", listOf("Thierry Henry", "Paolo Maldini", "Tomáš Rosický"), "Nedvěd starred as Juventus reached the 2003 UCL final."),
        RawGauntletQuestion("g00_4", GauntletEra.ERA_2000S, "Which Ukrainian striker claimed the 2004 Ballon d'Or with AC Milan?", "Andriy Shevchenko", listOf("Filippo Inzaghi", "Kaká", "Deco"), "Shevchenko scored 24 Serie A goals to fire Milan to the Scudetto."),
        RawGauntletQuestion("g00_5", GauntletEra.ERA_2000S, "Which Brazilian magician earned a standing ovation at the Bernabéu and won the 2005 Ballon d'Or?", "Ronaldinho", listOf("Kaká", "Adriano", "Robinho"), "Ronaldinho inspired Barcelona's 2005 La Liga and 2006 UCL triumphs."),
        RawGauntletQuestion("g00_6", GauntletEra.ERA_2000S, "Which defender captained Italy to the 2006 World Cup and won that year's Ballon d'Or?", "Fabio Cannavaro", listOf("Gianluigi Buffon", "Andrea Pirlo", "Alessandro Nesta"), "Cannavaro edged teammate Gianluigi Buffon in 2006."),
        RawGauntletQuestion("g00_7", GauntletEra.ERA_2000S, "Who was the last player to win the Ballon d'Or before the Messi–Ronaldo decade began in 2008?", "Kaká", listOf("Ronaldinho", "Thierry Henry", "Andrea Pirlo"), "Kaká won in 2007 after top-scoring in AC Milan's UCL title run."),
        RawGauntletQuestion("g00_8", GauntletEra.ERA_2000S, "At which club did Cristiano Ronaldo win his very first Ballon d'Or in 2008?", "Manchester United", listOf("Real Madrid", "Sporting CP", "Juventus"), "Ronaldo scored 42 goals in all competitions in 2007–08."),
        RawGauntletQuestion("g00_9", GauntletEra.ERA_2000S, "Which Arsenal Invincible finished runner-up in 2003 and third in 2006 without winning the Ballon d'Or?", "Thierry Henry", listOf("Dennis Bergkamp", "Patrick Vieira", "Robert Pirès"), "Henry won four Premier League Golden Boots."),
        RawGauntletQuestion("g00_10", GauntletEra.ERA_2000S, "Which goalkeeper finished 2nd in the 2006 Ballon d'Or — the highest since Oliver Kahn's 3rd in 2001/02?", "Gianluigi Buffon", listOf("Iker Casillas", "Petr Čech", "Edwin van der Sar"), "Buffon kept five clean sheets at the 2006 World Cup."),
        RawGauntletQuestion("g00_11", GauntletEra.ERA_2000S, "Who scored a famous left-footed volley in the 2002 Champions League Final in Glasgow?", "Zinedine Zidane", listOf("Raúl", "Roberto Carlos", "Steve McManaman"), "Zidane's volley against Bayer Leverkusen sealed Real Madrid's 9th European Cup."),
        RawGauntletQuestion("g00_12", GauntletEra.ERA_2000S, "Which Spanish striker scored the winning goal in the Euro 2008 Final against Germany?", "Fernando Torres", listOf("David Villa", "Cesc Fàbregas", "Andrés Iniesta"), "Torres finished 3rd in the 2008 Ballon d'Or voting."),

        // ── 2010s SUPERSTARS (12) ──
        RawGauntletQuestion("g10_1", GauntletEra.ERA_2010S, "In 2010, all three Ballon d'Or podium finishers came from which academy?", "La Masia (Barcelona)", listOf("La Fábrica (Real Madrid)", "Ajax Academy", "Clairefontaine"), "Messi, Andrés Iniesta, and Xavi swept the 2010 podium."),
        RawGauntletQuestion("g10_2", GauntletEra.ERA_2010S, "How many goals did Lionel Messi score in the 2012 calendar year to win his 4th straight Ballon d'Or?", "91 goals", listOf("73 goals", "85 goals", "102 goals"), "Messi shattered Gerd Müller's 1972 record of 85 calendar-year goals."),
        RawGauntletQuestion("g10_3", GauntletEra.ERA_2010S, "Which Croatian midfielder broke the 10-year Messi–Ronaldo Ballon d'Or streak in 2018?", "Luka Modrić", listOf("Antoine Griezmann", "Kylian Mbappé", "Ivan Rakitić"), "Modrić won the UCL with Real Madrid and the World Cup Golden Ball."),
        RawGauntletQuestion("g10_4", GauntletEra.ERA_2010S, "Which Dutch centre-back finished just 7 points behind Lionel Messi in the 2019 Ballon d'Or?", "Virgil van Dijk", listOf("Matthijs de Ligt", "Frenkie de Jong", "Sadio Mané"), "Van Dijk was named UEFA Men's Player of the Year in 2019."),
        RawGauntletQuestion("g10_5", GauntletEra.ERA_2010S, "Which German goalkeeper finished 3rd in the 2014 Ballon d'Or after winning the World Cup?", "Manuel Neuer", listOf("Marc-André ter Stegen", "Toni Kroos", "Thomas Müller"), "Neuer revolutionized the sweeper-keeper role in Brazil 2014."),
        RawGauntletQuestion("g10_6", GauntletEra.ERA_2010S, "Which French winger won the 2013 Treble with Bayern Munich and finished 3rd in the Ballon d'Or?", "Franck Ribéry", listOf("Arjen Robben", "Karim Benzema", "Antoine Griezmann"), "Ribéry won the UEFA Best Player in Europe Award in 2013."),
        RawGauntletQuestion("g10_7", GauntletEra.ERA_2010S, "How many Ballon d'Or trophies did Cristiano Ronaldo win during his time at Real Madrid?", "4", listOf("3", "5", "2"), "Ronaldo won 1 at Man United (2008) and 4 at Real Madrid (2013, 2014, 2016, 2017)."),
        RawGauntletQuestion("g10_8", GauntletEra.ERA_2010S, "Which Uruguayan won the 2015–16 European Golden Shoe with 40 La Liga goals for Barcelona?", "Luis Suárez", listOf("Edinson Cavani", "Diego Forlán", "Neymar"), "Suárez was the only player besides Messi and Ronaldo to win the Pichichi from 2009–2021."),
        RawGauntletQuestion("g10_9", GauntletEra.ERA_2010S, "Who scored a stunning bicycle kick in the 2018 Champions League Final for Real Madrid?", "Gareth Bale", listOf("Cristiano Ronaldo", "Karim Benzema", "Isco"), "Bale scored twice off the bench against Liverpool in Kyiv."),
        RawGauntletQuestion("g10_10", GauntletEra.ERA_2010S, "Which Dutch midfielder won the 2010 Treble with Inter and reached the World Cup Final, yet missed the Ballon d'Or podium?", "Wesley Sneijder", listOf("Arjen Robben", "Robin van Persie", "Rafael van der Vaart"), "Sneijder finished 4th in 2010 despite winning 5 trophies."),
        RawGauntletQuestion("g10_11", GauntletEra.ERA_2010S, "Which Brazilian finished 3rd in both the 2015 and 2017 Ballon d'Or rankings?", "Neymar", listOf("Marcelo", "Philippe Coutinho", "Casemiro"), "Neymar formed the legendary MSN attack with Messi and Suárez."),
        RawGauntletQuestion("g10_12", GauntletEra.ERA_2010S, "Which club won three consecutive Champions League titles between 2016 and 2018?", "Real Madrid", listOf("Barcelona", "Bayern Munich", "Liverpool"), "Zinedine Zidane coached Madrid to the iconic three-peat."),

        // ── 2020s MODERN ICONS (12) ──
        RawGauntletQuestion("g20_1", GauntletEra.ERA_2020S, "Which French striker won the 2022 Ballon d'Or after scoring 15 Champions League knockout & group goals?", "Karim Benzema", listOf("Kylian Mbappé", "Robert Lewandowski", "Sadio Mané"), "Benzema scored back-to-back hat-tricks against PSG and Chelsea."),
        RawGauntletQuestion("g20_2", GauntletEra.ERA_2020S, "Which Spanish midfielder won the 2024 Ballon d'Or after winning Euro 2024 and the Premier League?", "Rodri", listOf("Vinícius Júnior", "Jude Bellingham", "Dani Carvajal"), "Rodri became the first Premier League player to win since 2008."),
        RawGauntletQuestion("g20_3", GauntletEra.ERA_2020S, "Which French winger won the 2025 Ballon d'Or after leading PSG to Champions League glory?", "Ousmane Dembélé", listOf("Lamine Yamal", "Raphinha", "Kylian Mbappé"), "Dembélé inspired PSG's treble-winning 2024–25 season."),
        RawGauntletQuestion("g20_4", GauntletEra.ERA_2020S, "How many total Ballon d'Or awards has Lionel Messi won in his career?", "8", listOf("7", "6", "9"), "Messi won his record 8th Ballon d'Or in 2023 after World Cup triumph in Qatar."),
        RawGauntletQuestion("g20_5", GauntletEra.ERA_2020S, "Which striker won the 2023 Gerd Müller Trophy after scoring 52 club goals in Man City's Treble?", "Erling Haaland", listOf("Harry Kane", "Kylian Mbappé", "Victor Osimhen"), "Haaland finished runner-up to Messi in the 2023 Ballon d'Or."),
        RawGauntletQuestion("g20_6", GauntletEra.ERA_2020S, "Which Polish striker was widely considered the favorite when the 2020 Ballon d'Or was cancelled?", "Robert Lewandowski", listOf("Karim Benzema", "Kevin De Bruyne", "Mohamed Salah"), "Lewandowski scored 55 goals as Bayern won the sextuple in 2020."),
        RawGauntletQuestion("g20_7", GauntletEra.ERA_2020S, "Which Spanish teenager won the Kopa Trophy in 2024 after starring at Euro 2024?", "Lamine Yamal", listOf("Pau Cubarsí", "Gavi", "Pedri"), "Yamal turned 17 just one day before the Euro 2024 Final."),
        RawGauntletQuestion("g20_8", GauntletEra.ERA_2020S, "Which Italian goalkeeper won the Yashin Trophy in 2021 after being named Euro 2020 Player of the Tournament?", "Gianluigi Donnarumma", listOf("Thibaut Courtois", "Emiliano Martínez", "Edouard Mendy"), "Donnarumma saved two penalties in the Euro 2020 Final shootout."),
        RawGauntletQuestion("g20_9", GauntletEra.ERA_2020S, "Which Argentine goalkeeper won back-to-back Yashin Trophies in 2023 and 2024?", "Emiliano Martínez", listOf("Alisson Becker", "Thibaut Courtois", "Unai Simón"), "Dibu Martínez won both the 2022 World Cup and 2024 Copa América."),
        RawGauntletQuestion("g20_10", GauntletEra.ERA_2020S, "Which Senegalese forward finished runner-up in the 2022 Ballon d'Or after winning AFCON?", "Sadio Mané", listOf("Mohamed Salah", "Riyad Mahrez", "Achraf Hakimi"), "Mané also won the inaugural Socrates Award in 2022."),
        RawGauntletQuestion("g20_11", GauntletEra.ERA_2020S, "Which English midfielder won the 2023 Kopa Trophy and finished 3rd in the 2024 Ballon d'Or?", "Jude Bellingham", listOf("Phil Foden", "Bukayo Saka", "Cole Palmer"), "Bellingham scored 23 goals in his debut season for Real Madrid."),
        RawGauntletQuestion("g20_12", GauntletEra.ERA_2020S, "Which Italian-Brazilian midfielder finished 3rd in the 2021 Ballon d'Or after winning both UCL and Euro 2020?", "Jorginho", listOf("N'Golo Kanté", "Federico Chiesa", "Marco Verratti"), "Jorginho won UEFA Men's Player of the Year in 2021."),

        // ── BOSS FINALE / ALL-TIME BALLON D'OR RECORDS (14) ──
        RawGauntletQuestion("gb_1", GauntletEra.BOSS_FINALE, "Who is the ONLY goalkeeper in history to win the Ballon d'Or?", "Lev Yashin", listOf("Dino Zoff", "Gianluigi Buffon", "Gordon Banks"), "The 'Black Spider' won the Ballon d'Or in 1963."),
        RawGauntletQuestion("gb_2", GauntletEra.BOSS_FINALE, "Who won the inaugural Ballon d'Or in 1956 at the age of 41?", "Stanley Matthews", listOf("Alfredo Di Stéfano", "Raymond Kopa", "Ferenc Puskás"), "Matthews edged Alfredo Di Stéfano by just 3 points."),
        RawGauntletQuestion("gb_3", GauntletEra.BOSS_FINALE, "Who is the ONLY player ever awarded the Super Ballon d'Or (1989)?", "Alfredo Di Stéfano", listOf("Johan Cruyff", "Michel Platini", "Franz Beckenbauer"), "France Football awarded it for the best player of the previous 30 years."),
        RawGauntletQuestion("gb_4", GauntletEra.BOSS_FINALE, "Which Frenchman was the first player to win three CONSECUTIVE Ballon d'Ors (1983–1985)?", "Michel Platini", listOf("Johan Cruyff", "Marco van Basten", "Zinedine Zidane"), "Platini won all three while playing for Juventus."),
        RawGauntletQuestion("gb_5", GauntletEra.BOSS_FINALE, "How many defenders have EVER won the Ballon d'Or?", "3", listOf("1", "5", "7"), "Franz Beckenbauer (×2), Matthias Sammer, and Fabio Cannavaro."),
        RawGauntletQuestion("gb_6", GauntletEra.BOSS_FINALE, "Which Dutch legend won three Ballon d'Ors in 1971, 1973, and 1974?", "Johan Cruyff", listOf("Marco van Basten", "Ruud Gullit", "Johan Neeskens"), "Cruyff won his first two at Ajax and his third at Barcelona."),
        RawGauntletQuestion("gb_7", GauntletEra.BOSS_FINALE, "Which German icon won two Ballon d'Ors (1972 & 1976) as a sweeper?", "Franz Beckenbauer", listOf("Gerd Müller", "Karl-Heinz Rummenigge", "Lothar Matthäus"), "Der Kaiser also won the World Cup as both captain and manager."),
        RawGauntletQuestion("gb_8", GauntletEra.BOSS_FINALE, "Which Portuguese striker won the 1965 Ballon d'Or with Benfica?", "Eusébio", listOf("Luís Figo", "Paulo Futre", "Rui Costa"), "Eusébio was known as the Black Panther."),
        RawGauntletQuestion("gb_9", GauntletEra.BOSS_FINALE, "Which Northern Irish winger won the 1968 Ballon d'Or with Manchester United?", "George Best", listOf("Denis Law", "Bobby Charlton", "Pat Jennings"), "United won their first European Cup at Wembley in 1968."),
        RawGauntletQuestion("gb_10", GauntletEra.BOSS_FINALE, "Which Scottish striker won the 1964 Ballon d'Or while playing for Manchester United?", "Denis Law", listOf("Kenny Dalglish", "Billy Bremner", "Graeme Souness"), "Law remains the only Scottish Ballon d'Or winner."),
        RawGauntletQuestion("gb_11", GauntletEra.BOSS_FINALE, "Which two clubs have produced the most Ballon d'Or winners in history?", "Barcelona & Real Madrid", listOf("AC Milan & Juventus", "Bayern Munich & Man Utd", "Inter & Liverpool"), "Barcelona and Real Madrid each have 12+ winning seasons."),
        RawGauntletQuestion("gb_12", GauntletEra.BOSS_FINALE, "Which Danish forward won the 1977 Ballon d'Or while playing for Borussia Mönchengladbach?", "Allan Simonsen", listOf("Michael Laudrup", "Preben Elkjær", "Brian Laudrup"), "Simonsen later played for Barcelona as well."),
        RawGauntletQuestion("gb_13", GauntletEra.BOSS_FINALE, "Which English midfielder won back-to-back Ballon d'Ors in 1978 and 1979 with Hamburger SV?", "Kevin Keegan", listOf("Bobby Charlton", "Gary Lineker", "Glenn Hoddle"), "Keegan is the only Englishman to win two Ballon d'Or awards."),
        RawGauntletQuestion("gb_14", GauntletEra.BOSS_FINALE, "Which German striker won the 1970 Ballon d'Or after scoring 10 goals at the Mexico World Cup?", "Gerd Müller", listOf("Uwe Seeler", "Jupp Heynckes", "Karl-Heinz Rummenigge"), "The Ballon d'Or top-scorer award is now named the Gerd Müller Trophy.")
    )

    private val allQuestions: List<RawGauntletQuestion> by lazy {
        rawQuestions + extraGauntletQuestions
    }

    val totalCount: Int get() = allQuestions.size

    /**
     * Builds a fresh randomized 10-round escalating Gauntlet ladder across 245+ curated questions:
     * R1–R2: 1990s Classics | R3 (BOSS 10s): Legends Boss |
     * R4–R5: 2000s Galácticos | R6 (BOSS 10s): Legends Boss |
     * R7–R8: 2010s Superstars | R9 (BOSS 10s): 2020s Modern Icons |
     * R10 (GRAND BOSS 10s): All-Time Legends Boss Record!
     */
    fun generateLadder(random: Random = Random(System.nanoTime())): List<GauntletQuestion> {
        val mergedPool = LiveQuizRepository.mergeWithLive(
            modeId = "step_gauntlet",
            builtIn = allQuestions,
            liveItems = LiveQuizRepository.liveGauntletQuestions,
            idOf = { it.id }
        )
        val used = mutableSetOf<String>()
        fun pick(era: GauntletEra, isBoss: Boolean): GauntletQuestion {
            val pool = mergedPool.filter { it.era == era && it.id !in used }
                .ifEmpty { mergedPool.filter { it.id !in used } }
            val raw = pool[random.nextInt(pool.size)]
            used.add(raw.id)
            val shuffledOptions = (listOf(raw.correct) + raw.wrongs).shuffled(random)
            return GauntletQuestion(
                id = raw.id,
                era = era,
                prompt = raw.prompt,
                correctAnswer = raw.correct,
                options = shuffledOptions,
                fact = raw.fact,
                isBoss = isBoss
            )
        }
        return listOf(
            pick(GauntletEra.ERA_1990S, isBoss = false),
            pick(GauntletEra.ERA_1990S, isBoss = false),
            pick(GauntletEra.BOSS_FINALE, isBoss = true),
            pick(GauntletEra.ERA_2000S, isBoss = false),
            pick(GauntletEra.ERA_2000S, isBoss = false),
            pick(GauntletEra.BOSS_FINALE, isBoss = true),
            pick(GauntletEra.ERA_2010S, isBoss = false),
            pick(GauntletEra.ERA_2010S, isBoss = false),
            pick(GauntletEra.ERA_2020S, isBoss = true),
            pick(GauntletEra.BOSS_FINALE, isBoss = true)
        )
    }
}
