package com.stepan.stepball.data

import com.stepan.stepball.model.Top5Entry
import com.stepan.stepball.model.Top5NearMiss
import com.stepan.stepball.model.Top5Question
import java.text.Normalizer
import kotlin.random.Random

internal fun e5(rank: Int, name: String, subtitle: String, stat: String) =
    Top5Entry(rank = rank, name = name, subtitle = subtitle, statLabel = stat)

internal fun nm5(name: String, rank: Int, stat: String) =
    Top5NearMiss(name = name, actualRank = rank, statLabel = stat)

internal fun q5(
    id: String,
    category: String,
    prompt: String,
    entries: List<Top5Entry>,
    nearMisses: List<Top5NearMiss> = emptyList(),
    hint: String = ""
) = Top5Question(
    id = id,
    category = category,
    prompt = prompt,
    entries = entries,
    nearMisses = nearMisses,
    hint = hint
)

internal val top5LeagueAndUefaQuestions: List<Top5Question> = listOf(
    q5(
        "pl_alltime_goals", "Premier League",
        "Top 5 All-Time Premier League Goalscorers",
        listOf(
            e5(1, "Alan Shearer", "Blackburn • Newcastle", "260 goals"),
            e5(2, "Harry Kane", "Tottenham", "213 goals"),
            e5(3, "Wayne Rooney", "Everton • Man United", "208 goals"),
            e5(4, "Mohamed Salah", "Chelsea • Liverpool", "193 goals"),
            e5(5, "Andy Cole", "Newcastle • Man United", "187 goals")
        ),
        listOf(
            nm5("Sergio Agüero", 6, "184 goals"),
            nm5("Frank Lampard", 7, "177 goals"),
            nm5("Thierry Henry", 8, "175 goals"),
            nm5("Robbie Fowler", 9, "163 goals")
        ),
        hint = "All five played for clubs in England's North West or North East except #2."
    ),
    q5(
        "pl_alltime_assists", "Premier League",
        "Top 5 All-Time Premier League Assist Providers",
        listOf(
            e5(1, "Ryan Giggs", "Man United", "162 assists"),
            e5(2, "Kevin De Bruyne", "Chelsea • Man City", "119 assists"),
            e5(3, "Cesc Fàbregas", "Arsenal • Chelsea", "111 assists"),
            e5(4, "Wayne Rooney", "Everton • Man United", "103 assists"),
            e5(5, "Frank Lampard", "West Ham • Chelsea", "102 assists")
        ),
        listOf(
            nm5("Dennis Bergkamp", 6, "94 assists"),
            nm5("David Silva", 7, "93 assists"),
            nm5("Steven Gerrard", 8, "92 assists")
        ),
        hint = "Three of the five played for Manchester United or Chelsea at their peak."
    ),
    q5(
        "pl_alltime_apps", "Premier League",
        "Top 5 All-Time Premier League Appearances",
        listOf(
            e5(1, "Gareth Barry", "Aston Villa • Man City • Everton", "653 apps"),
            e5(2, "James Milner", "Leeds • Newcastle • Liverpool • Brighton", "638 apps"),
            e5(3, "Ryan Giggs", "Man United", "632 apps"),
            e5(4, "Frank Lampard", "West Ham • Chelsea • Man City", "609 apps"),
            e5(5, "David James", "Liverpool • Man City • Portsmouth", "572 apps")
        ),
        listOf(nm5("Gary Speed", 6, "535 apps"), nm5("Emile Heskey", 7, "516 apps")),
        hint = "Only one goalkeeper made the Top 5."
    ),
    q5(
        "pl_alltime_clean_sheets", "Premier League",
        "Top 5 Premier League All-Time Clean Sheets",
        listOf(
            e5(1, "Petr Čech", "Chelsea • Arsenal", "202 clean sheets"),
            e5(2, "David James", "Liverpool • Man City • Portsmouth", "169 clean sheets"),
            e5(3, "Mark Schwarzer", "Middlesbrough • Fulham • Chelsea", "151 clean sheets"),
            e5(4, "David Seaman", "Arsenal • Man City", "141 clean sheets"),
            e5(5, "Nigel Martyn", "Crystal Palace • Leeds • Everton", "137 clean sheets")
        ),
        listOf(nm5("Pepe Reina", 6, "136 clean sheets"), nm5("Edwin van der Sar", 7, "132 clean sheets")),
        hint = "Two of them were Arsenal goalkeepers during the 1990s–2010s."
    ),
    q5(
        "pl_single_season_goals", "Premier League",
        "Top 5 Single-Season Premier League Goalscorers",
        listOf(
            e5(1, "Erling Haaland", "Man City • 2022–23", "36 goals"),
            e5(2, "Andy Cole", "Newcastle • 1993–94", "34 goals"),
            e5(3, "Alan Shearer", "Blackburn • 1994–95", "34 goals"),
            e5(4, "Mohamed Salah", "Liverpool • 2017–18", "32 goals"),
            e5(5, "Luis Suárez", "Liverpool • 2013–14", "31 goals")
        ),
        listOf(nm5("Cristiano Ronaldo", 6, "31 goals"), nm5("Thierry Henry", 7, "30 goals")),
        hint = "Two Liverpool forwards feature alongside three 34+ goal legends."
    ),
    q5(
        "pl_hat_tricks", "Premier League",
        "Top 5 Premier League All-Time Hat-Tricks",
        listOf(
            e5(1, "Sergio Agüero", "Man City", "12 hat-tricks"),
            e5(2, "Alan Shearer", "Blackburn • Newcastle", "11 hat-tricks"),
            e5(3, "Robbie Fowler", "Liverpool • Leeds", "9 hat-tricks"),
            e5(4, "Erling Haaland", "Man City", "8 hat-tricks"),
            e5(5, "Thierry Henry", "Arsenal", "8 hat-tricks")
        ),
        listOf(nm5("Harry Kane", 6, "8 hat-tricks"), nm5("Michael Owen", 7, "8 hat-tricks")),
        hint = "Two Manchester City strikers are in the Top 4."
    ),
    q5(
        "pl_2425_goals", "Premier League • 24/25",
        "Top 5 Premier League Goalscorers (2024–25)",
        listOf(
            e5(1, "Mohamed Salah", "Liverpool", "29 goals"),
            e5(2, "Alexander Isak", "Newcastle", "23 goals"),
            e5(3, "Erling Haaland", "Man City", "22 goals"),
            e5(4, "Chris Wood", "Nottingham Forest", "20 goals"),
            e5(5, "Bryan Mbeumo", "Brentford", "20 goals")
        ),
        listOf(nm5("Yoane Wissa", 6, "19 goals"), nm5("Ollie Watkins", 7, "16 goals")),
        hint = "Includes strikers from Nottingham Forest and Brentford tied on 20."
    ),
    q5(
        "pl_2526_goals", "Premier League • 25/26",
        "Top 5 Premier League Goalscorers (2025–26)",
        listOf(
            e5(1, "Erling Haaland", "Man City", "27 goals"),
            e5(2, "Igor Thiago", "Brentford", "22 goals"),
            e5(3, "Antoine Semenyo", "Man City", "17 goals"),
            e5(4, "Ollie Watkins", "Aston Villa", "16 goals"),
            e5(5, "Morgan Gibbs-White", "Nottingham Forest", "15 goals")
        ),
        listOf(nm5("João Pedro", 6, "15 goals")),
        hint = "Two Man City players feature alongside Brentford's Brazilian striker."
    ),
    q5(
        "pl_2324_goals", "Premier League • 23/24",
        "Top 5 Premier League Goalscorers (2023–24)",
        listOf(
            e5(1, "Erling Haaland", "Man City", "27 goals"),
            e5(2, "Cole Palmer", "Chelsea", "22 goals"),
            e5(3, "Alexander Isak", "Newcastle", "21 goals"),
            e5(4, "Phil Foden", "Man City", "19 goals"),
            e5(5, "Dominic Solanke", "Bournemouth", "19 goals")
        ),
        listOf(nm5("Ollie Watkins", 6, "19 goals"), nm5("Mohamed Salah", 7, "18 goals")),
        hint = "Two Manchester City players and one Chelsea breakout star fill #1, #2, and #4."
    ),
    q5(
        "pl_2223_goals", "Premier League • 22/23",
        "Top 5 Premier League Goalscorers (2022–23)",
        listOf(
            e5(1, "Erling Haaland", "Man City", "36 goals"),
            e5(2, "Harry Kane", "Tottenham", "30 goals"),
            e5(3, "Ivan Toney", "Brentford", "20 goals"),
            e5(4, "Mohamed Salah", "Liverpool", "19 goals"),
            e5(5, "Callum Wilson", "Newcastle", "18 goals")
        ),
        listOf(nm5("Marcus Rashford", 6, "17 goals"), nm5("Martin Ødegaard", 7, "15 goals")),
        hint = "Two players broke the 30-goal barrier in the same season."
    ),
    q5(
        "pl_2122_goals", "Premier League • 21/22",
        "Top 5 Premier League Goalscorers (2021–22)",
        listOf(
            e5(1, "Mohamed Salah", "Liverpool", "23 goals"),
            e5(2, "Son Heung-min", "Tottenham", "23 goals"),
            e5(3, "Cristiano Ronaldo", "Man United", "18 goals"),
            e5(4, "Harry Kane", "Tottenham", "17 goals"),
            e5(5, "Sadio Mané", "Liverpool", "16 goals")
        ),
        listOf(nm5("Kevin De Bruyne", 6, "15 goals"), nm5("Diogo Jota", 7, "15 goals")),
        hint = "Two Spurs stars and two Liverpool stars sit beside CR7."
    ),
    q5(
        "pl_2021_goals", "Premier League • 20/21",
        "Top 5 Premier League Goalscorers (2020–21)",
        listOf(
            e5(1, "Harry Kane", "Tottenham", "23 goals"),
            e5(2, "Mohamed Salah", "Liverpool", "22 goals"),
            e5(3, "Bruno Fernandes", "Man United", "18 goals"),
            e5(4, "Patrick Bamford", "Leeds United", "17 goals"),
            e5(5, "Son Heung-min", "Tottenham", "17 goals")
        ),
        listOf(nm5("Dominic Calvert-Lewin", 6, "16 goals"), nm5("Jamie Vardy", 7, "15 goals")),
        hint = "A Leeds United striker scored 17 in their return season."
    ),
    q5(
        "pl_1920_goals", "Premier League • 19/20",
        "Top 5 Premier League Goalscorers (2019–20)",
        listOf(
            e5(1, "Jamie Vardy", "Leicester City", "23 goals"),
            e5(2, "Pierre-Emerick Aubameyang", "Arsenal", "22 goals"),
            e5(3, "Danny Ings", "Southampton", "22 goals"),
            e5(4, "Raheem Sterling", "Man City", "20 goals"),
            e5(5, "Mohamed Salah", "Liverpool", "19 goals")
        ),
        listOf(nm5("Sadio Mané", 6, "18 goals"), nm5("Harry Kane", 7, "18 goals")),
        hint = "A Southampton striker tied Aubameyang on 22 goals."
    ),
    q5(
        "pl_1819_goals", "Premier League • 18/19",
        "Top 5 Premier League Goalscorers (2018–19)",
        listOf(
            e5(1, "Mohamed Salah", "Liverpool", "22 goals"),
            e5(2, "Sadio Mané", "Liverpool", "22 goals"),
            e5(3, "Pierre-Emerick Aubameyang", "Arsenal", "22 goals"),
            e5(4, "Sergio Agüero", "Man City", "21 goals"),
            e5(5, "Jamie Vardy", "Leicester City", "18 goals")
        ),
        listOf(nm5("Harry Kane", 6, "17 goals"), nm5("Raheem Sterling", 7, "17 goals")),
        hint = "Three African forwards shared the Golden Boot on 22 goals."
    ),
    q5(
        "pl_2324_assists", "Premier League • 23/24",
        "Top 5 Premier League Assist Leaders (2023–24)",
        listOf(
            e5(1, "Ollie Watkins", "Aston Villa", "13 assists"),
            e5(2, "Cole Palmer", "Chelsea", "11 assists"),
            e5(3, "Kevin De Bruyne", "Man City", "10 assists"),
            e5(4, "Mohamed Salah", "Liverpool", "10 assists"),
            e5(5, "Son Heung-min", "Tottenham", "10 assists")
        ),
        listOf(nm5("Kieran Trippier", 6, "10 assists"), nm5("Bukayo Saka", 7, "9 assists")),
        hint = "An Aston Villa striker topped the assists chart with 13."
    ),
    q5(
        "pl_2223_assists", "Premier League • 22/23",
        "Top 5 Premier League Assist Leaders (2022–23)",
        listOf(
            e5(1, "Kevin De Bruyne", "Man City", "16 assists"),
            e5(2, "Mohamed Salah", "Liverpool", "12 assists"),
            e5(3, "Leandro Trossard", "Brighton • Arsenal", "12 assists"),
            e5(4, "Bukayo Saka", "Arsenal", "11 assists"),
            e5(5, "Michael Olise", "Crystal Palace", "11 assists")
        ),
        listOf(nm5("Riyad Mahrez", 6, "10 assists"), nm5("James Maddison", 7, "9 assists")),
        hint = "Includes two Arsenal wingers and a Crystal Palace creator."
    ),
    q5(
        "pl_foreign_scorers", "Premier League",
        "Top 5 Foreign Premier League Goalscorers",
        listOf(
            e5(1, "Mohamed Salah", "Egypt • Liverpool", "188 goals"),
            e5(2, "Sergio Agüero", "Argentina • Man City", "184 goals"),
            e5(3, "Thierry Henry", "France • Arsenal", "175 goals"),
            e5(4, "Robin van Persie", "Netherlands • Arsenal / Utd", "144 goals"),
            e5(5, "Jimmy Floyd Hasselbaink", "Netherlands • Leeds / Chelsea", "127 goals")
        ),
        listOf(nm5("Robbie Keane", 6, "126 goals"), nm5("Nicolas Anelka", 7, "125 goals")),
        hint = "Two Dutch strikers occupy #4 and #5."
    ),
    q5(
        "pl_golden_boot_winners", "Premier League",
        "Top 5 Most Premier League Golden Boots",
        listOf(
            e5(1, "Thierry Henry", "Arsenal", "4 boots"),
            e5(2, "Mohamed Salah", "Liverpool", "4 boots"),
            e5(3, "Alan Shearer", "Blackburn • Newcastle", "3 boots"),
            e5(4, "Harry Kane", "Tottenham", "3 boots"),
            e5(5, "Didier Drogba", "Chelsea", "2 boots")
        ),
        listOf(nm5("Erling Haaland", 6, "2 boots"), nm5("Robin van Persie", 7, "2 boots")),
        hint = "Henry and Salah share the all-time lead on 4 Golden Boots."
    ),
    q5(
        "pl_free_kicks", "Premier League",
        "Top 5 Premier League Free-Kick Goals",
        listOf(
            e5(1, "David Beckham", "Man United", "18 goals"),
            e5(2, "James Ward-Prowse", "Southampton • West Ham", "17 goals"),
            e5(3, "Cristiano Ronaldo", "Man United", "12 goals"),
            e5(4, "Gianfranco Zola", "Chelsea", "12 goals"),
            e5(5, "Thierry Henry", "Arsenal", "12 goals")
        ),
        listOf(nm5("Laurent Robert", 6, "11 goals"), nm5("Sebastian Larsson", 7, "11 goals")),
        hint = "A Southampton set-piece specialist sits just one behind Beckham."
    ),
    q5(
        "pl_managers_wins", "Premier League",
        "Top 5 Most Premier League Managerial Wins",
        listOf(
            e5(1, "Alex Ferguson", "Man United", "528 wins"),
            e5(2, "Arsène Wenger", "Arsenal", "476 wins"),
            e5(3, "David Moyes", "Everton • West Ham", "269 wins"),
            e5(4, "Pep Guardiola", "Man City", "240+ wins"),
            e5(5, "Harry Redknapp", "West Ham • Spurs • Portsmouth", "236 wins")
        ),
        listOf(nm5("José Mourinho", 6, "217 wins"), nm5("Jürgen Klopp", 7, "209 wins")),
        hint = "Only one active manager appears beside four iconic veteran bosses."
    ),
    q5(
        "pl_most_titles", "Premier League",
        "Top 5 Most Premier League Titles (Players)",
        listOf(
            e5(1, "Ryan Giggs", "Man United", "13 titles"),
            e5(2, "Paul Scholes", "Man United", "11 titles"),
            e5(3, "Gary Neville", "Man United", "8 titles"),
            e5(4, "Denis Irwin", "Man United", "7 titles"),
            e5(5, "Roy Keane", "Man United", "7 titles")
        ),
        listOf(nm5("Kevin De Bruyne", 6, "6 titles"), nm5("Kyle Walker", 7, "6 titles")),
        hint = "All five played for Sir Alex Ferguson's Manchester United."
    ),

    q5(
        "laliga_alltime_goals", "La Liga",
        "Top 5 All-Time La Liga Goalscorers",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "474 goals"),
            e5(2, "Cristiano Ronaldo", "Real Madrid", "311 goals"),
            e5(3, "Telmo Zarra", "Athletic Club", "251 goals"),
            e5(4, "Karim Benzema", "Real Madrid", "238 goals"),
            e5(5, "Hugo Sánchez", "Atlético • Real Madrid", "234 goals")
        ),
        listOf(nm5("Raúl", 6, "228 goals"), nm5("Alfredo Di Stéfano", 7, "227 goals")),
        hint = "Three Real Madrid legends join Messi and an Athletic Club icon."
    ),
    q5(
        "laliga_alltime_assists", "La Liga",
        "Top 5 All-Time La Liga Assist Providers",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "192 assists"),
            e5(2, "Xavi Hernández", "Barcelona", "117 assists"),
            e5(3, "Karim Benzema", "Real Madrid", "105 assists"),
            e5(4, "Cristiano Ronaldo", "Real Madrid", "87 assists"),
            e5(5, "Dani Alves", "Sevilla • Barcelona", "87 assists")
        ),
        listOf(nm5("Andrés Iniesta", 6, "84 assists"), nm5("Antoine Griezmann", 7, "82 assists")),
        hint = "El Clásico giants monopolize the entire Top 5."
    ),
    q5(
        "laliga_alltime_apps", "La Liga",
        "Top 5 All-Time La Liga Appearances",
        listOf(
            e5(1, "Andoni Zubizarreta", "Athletic • Barcelona • Valencia", "622 apps"),
            e5(2, "Joaquín", "Real Betis • Valencia • Málaga", "622 apps"),
            e5(3, "Raúl García", "Osasuna • Atlético • Athletic", "609 apps"),
            e5(4, "Raúl", "Real Madrid", "550 apps"),
            e5(5, "Eusebio Sacristán", "Valladolid • Barcelona • Celta", "543 apps")
        ),
        listOf(nm5("Paco Buyo", 6, "542 apps"), nm5("Sergio Ramos", 7, "536 apps")),
        hint = "A Real Betis legend tied a Spanish goalkeeper on 622 games."
    ),
    q5(
        "laliga_2425_goals", "La Liga • 24/25",
        "Top 5 La Liga Goalscorers (2024–25)",
        listOf(
            e5(1, "Kylian Mbappé", "Real Madrid", "31 goals"),
            e5(2, "Robert Lewandowski", "Barcelona", "26 goals"),
            e5(3, "Ante Budimir", "Osasuna", "21 goals"),
            e5(4, "Alexander Sørloth", "Atlético Madrid", "20 goals"),
            e5(5, "Ayoze Pérez", "Villarreal", "19 goals")
        ),
        listOf(nm5("Raphinha", 6, "18 goals"), nm5("Julián Álvarez", 7, "17 goals")),
        hint = "Mbappé won the Pichichi ahead of Lewandowski in his debut season."
    ),
    q5(
        "laliga_2526_goals", "La Liga • 25/26",
        "Top 5 La Liga Goalscorers (2025–26)",
        listOf(
            e5(1, "Kylian Mbappé", "Real Madrid", "25 goals"),
            e5(2, "Vedat Muriqi", "Real Mallorca", "23 goals"),
            e5(3, "Ante Budimir", "Osasuna", "17 goals"),
            e5(4, "Lamine Yamal", "Barcelona", "16 goals"),
            e5(5, "Vinícius Júnior", "Real Madrid", "16 goals")
        ),
        listOf(nm5("Ferran Torres", 6, "16 goals"), nm5("Mikel Oyarzabal", 7, "15 goals")),
        hint = "A Mallorca striker pushed Mbappé close for the Pichichi."
    ),
    q5(
        "laliga_2324_goals", "La Liga • 23/24",
        "Top 5 La Liga Goalscorers (2023–24)",
        listOf(
            e5(1, "Artem Dovbyk", "Girona", "24 goals"),
            e5(2, "Alexander Sørloth", "Villarreal", "23 goals"),
            e5(3, "Jude Bellingham", "Real Madrid", "19 goals"),
            e5(4, "Robert Lewandowski", "Barcelona", "19 goals"),
            e5(5, "Ante Budimir", "Osasuna", "17 goals")
        ),
        listOf(nm5("Antoine Griezmann", 6, "16 goals"), nm5("Vinícius Júnior", 7, "15 goals")),
        hint = "A Girona striker shocked Spain by winning the 2023–24 Pichichi."
    ),
    q5(
        "laliga_2223_goals", "La Liga • 22/23",
        "Top 5 La Liga Goalscorers (2022–23)",
        listOf(
            e5(1, "Robert Lewandowski", "Barcelona", "23 goals"),
            e5(2, "Karim Benzema", "Real Madrid", "19 goals"),
            e5(3, "Joselu", "Espanyol", "16 goals"),
            e5(4, "Antoine Griezmann", "Atlético Madrid", "15 goals"),
            e5(5, "Borja Iglesias", "Real Betis", "15 goals")
        ),
        listOf(nm5("Vedat Muriqi", 6, "15 goals"), nm5("Enes Ünal", 7, "14 goals")),
        hint = "Lewandowski beat Benzema in his debut Barcelona season."
    ),
    q5(
        "laliga_2122_goals", "La Liga • 21/22",
        "Top 5 La Liga Goalscorers (2021–22)",
        listOf(
            e5(1, "Karim Benzema", "Real Madrid", "27 goals"),
            e5(2, "Iago Aspas", "Celta Vigo", "18 goals"),
            e5(3, "Raúl de Tomás", "Espanyol", "17 goals"),
            e5(4, "Vinícius Júnior", "Real Madrid", "17 goals"),
            e5(5, "Juanmi", "Real Betis", "16 goals")
        ),
        listOf(nm5("Enes Ünal", 6, "16 goals"), nm5("Joselu", 7, "14 goals")),
        hint = "Benzema won by 9 goals over a Celta Vigo talisman."
    ),
    q5(
        "laliga_2021_goals", "La Liga • 20/21",
        "Top 5 La Liga Goalscorers (2020–21)",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "30 goals"),
            e5(2, "Karim Benzema", "Real Madrid", "23 goals"),
            e5(3, "Gerard Moreno", "Villarreal", "23 goals"),
            e5(4, "Luis Suárez", "Atlético Madrid", "21 goals"),
            e5(5, "Youssef En-Nesyri", "Sevilla", "18 goals")
        ),
        listOf(nm5("Alexander Isak", 6, "17 goals"), nm5("Iago Aspas", 7, "14 goals")),
        hint = "Messi's final Barcelona season still netted him 30 league goals."
    ),
    q5(
        "laliga_1920_goals", "La Liga • 19/20",
        "Top 5 La Liga Goalscorers (2019–20)",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "25 goals"),
            e5(2, "Karim Benzema", "Real Madrid", "21 goals"),
            e5(3, "Gerard Moreno", "Villarreal", "18 goals"),
            e5(4, "Luis Suárez", "Barcelona", "16 goals"),
            e5(5, "Raúl García", "Athletic Club", "15 goals")
        ),
        listOf(nm5("Iago Aspas", 6, "14 goals"), nm5("Lucas Ocampos", 7, "14 goals")),
        hint = "Two Barcelona forwards and one Villarreal striker sit in the Top 4."
    ),
    q5(
        "laliga_1819_goals", "La Liga • 18/19",
        "Top 5 La Liga Goalscorers (2018–19)",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "36 goals"),
            e5(2, "Karim Benzema", "Real Madrid", "21 goals"),
            e5(3, "Luis Suárez", "Barcelona", "21 goals"),
            e5(4, "Iago Aspas", "Celta Vigo", "20 goals"),
            e5(5, "Cristhian Stuani", "Girona", "19 goals")
        ),
        listOf(nm5("Wissam Ben Yedder", 6, "18 goals"), nm5("Borja Iglesias", 7, "17 goals")),
        hint = "Messi finished 15 goals clear of #2 and #3."
    ),
    q5(
        "laliga_1516_goals", "La Liga • 15/16",
        "Top 5 La Liga Goalscorers (2015–16)",
        listOf(
            e5(1, "Luis Suárez", "Barcelona", "40 goals"),
            e5(2, "Cristiano Ronaldo", "Real Madrid", "35 goals"),
            e5(3, "Lionel Messi", "Barcelona", "26 goals"),
            e5(4, "Karim Benzema", "Real Madrid", "24 goals"),
            e5(5, "Neymar", "Barcelona", "24 goals")
        ),
        listOf(nm5("Antoine Griezmann", 6, "22 goals"), nm5("Aritz Aduriz", 7, "20 goals")),
        hint = "The entire MSN and CR7 + Benzema occupied all 5 slots."
    ),
    q5(
        "laliga_most_pichichis", "La Liga",
        "Top 5 Most Pichichi Trophies Won",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "8 trophies"),
            e5(2, "Telmo Zarra", "Athletic Club", "6 trophies"),
            e5(3, "Alfredo Di Stéfano", "Real Madrid", "5 trophies"),
            e5(4, "Quini", "Sporting Gijón • Barcelona", "5 trophies"),
            e5(5, "Hugo Sánchez", "Atlético • Real Madrid", "5 trophies")
        ),
        listOf(nm5("Ferenc Puskás", 6, "4 trophies"), nm5("Cristiano Ronaldo", 7, "3 trophies")),
        hint = "CR7 amazingly misses the Top 5 with 3."
    ),
    q5(
        "laliga_most_titles", "La Liga",
        "Top 5 Most La Liga Titles Won (Players)",
        listOf(
            e5(1, "Paco Gento", "Real Madrid", "12 titles"),
            e5(2, "Lionel Messi", "Barcelona", "10 titles"),
            e5(3, "Pirri", "Real Madrid", "10 titles"),
            e5(4, "Andrés Iniesta", "Barcelona", "9 titles"),
            e5(5, "Alfredo Di Stéfano", "Real Madrid", "8 titles")
        ),
        listOf(nm5("Xavi Hernández", 6, "8 titles"), nm5("Sergio Busquets", 7, "9 titles")),
        hint = "Paco Gento leads the way with 12 Spanish league crowns."
    ),
    q5(
        "laliga_clasico_goals", "La Liga • El Clásico",
        "Top 5 All-Time El Clásico Goalscorers",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "26 goals"),
            e5(2, "Alfredo Di Stéfano", "Real Madrid", "18 goals"),
            e5(3, "Cristiano Ronaldo", "Real Madrid", "18 goals"),
            e5(4, "Karim Benzema", "Real Madrid", "16 goals"),
            e5(5, "Raúl", "Real Madrid", "15 goals")
        ),
        listOf(nm5("César Rodríguez", 6, "14 goals"), nm5("Ferenc Puskás", 7, "14 goals")),
        hint = "Four Real Madrid forwards sit behind #1 Lionel Messi."
    ),
    q5(
        "laliga_single_season_goals", "La Liga",
        "Top 5 Single-Season La Liga Goalscorers",
        listOf(
            e5(1, "Lionel Messi", "Barcelona • 2011–12", "50 goals"),
            e5(2, "Cristiano Ronaldo", "Real Madrid • 2014–15", "48 goals"),
            e5(3, "Lionel Messi", "Barcelona • 2012–13", "46 goals"),
            e5(4, "Cristiano Ronaldo", "Real Madrid • 2011–12", "46 goals"),
            e5(5, "Luis Suárez", "Barcelona • 2015–16", "40 goals")
        ),
        listOf(nm5("Telmo Zarra", 6, "38 goals"), nm5("Hugo Sánchez", 7, "38 goals")),
        hint = "Only three distinct players appear (two of them twice)."
    ),
    q5(
        "laliga_brazilian_scorers", "La Liga",
        "Top 5 Brazilian La Liga Goalscorers",
        listOf(
            e5(1, "Ronaldo Nazário", "Barcelona • Real Madrid", "117 goals"),
            e5(2, "Rivaldo", "Deportivo • Barcelona", "107 goals"),
            e5(3, "Romário", "Barcelona • Valencia", "75 goals"),
            e5(4, "Ronaldinho", "Barcelona", "70 goals"),
            e5(5, "Neymar", "Barcelona", "68 goals")
        ),
        listOf(nm5("Bebeto", 6, "86 goals"), nm5("Vinícius Júnior", 7, "60+ goals")),
        hint = "All five played for FC Barcelona at some point."
    ),

    q5(
        "bundesliga_alltime_goals", "Bundesliga",
        "Top 5 All-Time Bundesliga Goalscorers",
        listOf(
            e5(1, "Gerd Müller", "Bayern Munich", "365 goals"),
            e5(2, "Robert Lewandowski", "Dortmund • Bayern", "312 goals"),
            e5(3, "Klaus Fischer", "Schalke • Köln • Bochum", "268 goals"),
            e5(4, "Jupp Heynckes", "Mönchengladbach • Hannover", "220 goals"),
            e5(5, "Manfred Burgsmüller", "Dortmund • Werder Bremen", "213 goals")
        ),
        listOf(nm5("Claudio Pizarro", 6, "197 goals"), nm5("Ulf Kirsten", 7, "182 goals")),
        hint = "Der Bomber leads ahead of Poland's all-time top Bundesliga scorer."
    ),
    q5(
        "bundesliga_alltime_apps", "Bundesliga",
        "Top 5 All-Time Bundesliga Appearances",
        listOf(
            e5(1, "Charly Körbel", "Eintracht Frankfurt", "602 apps"),
            e5(2, "Manfred Kaltz", "Hamburger SV", "581 apps"),
            e5(3, "Oliver Kahn", "Karlsruher • Bayern", "557 apps"),
            e5(4, "Klaus Fichtel", "Schalke • Werder Bremen", "552 apps"),
            e5(5, "Miroslav Votava", "Dortmund • Werder Bremen", "546 apps")
        ),
        listOf(nm5("Klaus Fischer", 6, "535 apps"), nm5("Manuel Neuer", 7, "520+ apps")),
        hint = "An Eintracht Frankfurt defender holds the all-time record on 602."
    ),
    q5(
        "bundesliga_2425_goals", "Bundesliga • 24/25",
        "Top 5 Bundesliga Goalscorers (2024–25)",
        listOf(
            e5(1, "Harry Kane", "Bayern Munich", "26 goals"),
            e5(2, "Serhou Guirassy", "Borussia Dortmund", "21 goals"),
            e5(3, "Patrik Schick", "Bayer Leverkusen", "21 goals"),
            e5(4, "Jonathan Burkardt", "Mainz 05", "18 goals"),
            e5(5, "Tim Kleindienst", "Mönchengladbach", "16 goals")
        ),
        listOf(nm5("Omar Marmoush", 6, "15 goals"), nm5("Hugo Ekitiké", 7, "15 goals")),
        hint = "Kane won a second straight Torjägerkanone ahead of Dortmund and Leverkusen stars."
    ),
    q5(
        "bundesliga_2526_goals", "Bundesliga • 25/26",
        "Top 5 Bundesliga Goalscorers (2025–26)",
        listOf(
            e5(1, "Harry Kane", "Bayern Munich", "36 goals"),
            e5(2, "Deniz Undav", "VfB Stuttgart", "19 goals"),
            e5(3, "Serhou Guirassy", "Borussia Dortmund", "17 goals"),
            e5(4, "Patrik Schick", "Bayer Leverkusen", "16 goals"),
            e5(5, "Michael Olise", "Bayern Munich", "15 goals")
        ),
        listOf(nm5("Luis Díaz", 6, "15 goals")),
        hint = "Kane matched his 36-goal record debut with Bayern."
    ),
    q5(
        "bundesliga_2324_goals", "Bundesliga • 23/24",
        "Top 5 Bundesliga Goalscorers (2023–24)",
        listOf(
            e5(1, "Harry Kane", "Bayern Munich", "36 goals"),
            e5(2, "Serhou Guirassy", "VfB Stuttgart", "28 goals"),
            e5(3, "Loïs Openda", "RB Leipzig", "24 goals"),
            e5(4, "Deniz Undav", "VfB Stuttgart", "18 goals"),
            e5(5, "Maximilian Beier", "Hoffenheim", "16 goals")
        ),
        listOf(nm5("Andrej Kramarić", 6, "15 goals"), nm5("Ermedin Demirović", 7, "15 goals")),
        hint = "Two VfB Stuttgart teammates sit in #2 and #4."
    ),
    q5(
        "bundesliga_2223_goals", "Bundesliga • 22/23",
        "Top 5 Bundesliga Goalscorers (2022–23)",
        listOf(
            e5(1, "Niclas Füllkrug", "Werder Bremen", "16 goals"),
            e5(2, "Christopher Nkunku", "RB Leipzig", "16 goals"),
            e5(3, "Vincenzo Grifo", "SC Freiburg", "15 goals"),
            e5(4, "Randal Kolo Muani", "Eintracht Frankfurt", "15 goals"),
            e5(5, "Serge Gnabry", "Bayern Munich", "14 goals")
        ),
        listOf(nm5("Marcus Thuram", 6, "13 goals"), nm5("Jamal Musiala", 7, "12 goals")),
        hint = "Füllkrug and Nkunku shared the lowest-scoring Golden Boot on 16."
    ),
    q5(
        "bundesliga_2122_goals", "Bundesliga • 21/22",
        "Top 5 Bundesliga Goalscorers (2021–22)",
        listOf(
            e5(1, "Robert Lewandowski", "Bayern Munich", "35 goals"),
            e5(2, "Patrik Schick", "Bayer Leverkusen", "24 goals"),
            e5(3, "Erling Haaland", "Borussia Dortmund", "22 goals"),
            e5(4, "Anthony Modeste", "1. FC Köln", "20 goals"),
            e5(5, "Christopher Nkunku", "RB Leipzig", "20 goals")
        ),
        listOf(nm5("Taiwo Awoniyi", 6, "15 goals"), nm5("Serge Gnabry", 7, "14 goals")),
        hint = "Lewandowski, Schick, and Haaland formed a blockbuster podium."
    ),
    q5(
        "bundesliga_2021_goals", "Bundesliga • 20/21",
        "Top 5 Bundesliga Goalscorers (2020–21)",
        listOf(
            e5(1, "Robert Lewandowski", "Bayern Munich", "41 goals"),
            e5(2, "André Silva", "Eintracht Frankfurt", "28 goals"),
            e5(3, "Erling Haaland", "Borussia Dortmund", "27 goals"),
            e5(4, "Wout Weghorst", "VfL Wolfsburg", "20 goals"),
            e5(5, "Andrej Kramarić", "Hoffenheim", "20 goals")
        ),
        listOf(nm5("Saša Kalajdžić", 6, "16 goals"), nm5("Lars Stindl", 7, "14 goals")),
        hint = "Lewandowski shattered Gerd Müller's 40-goal record that season."
    ),
    q5(
        "bundesliga_1920_goals", "Bundesliga • 19/20",
        "Top 5 Bundesliga Goalscorers (2019–20)",
        listOf(
            e5(1, "Robert Lewandowski", "Bayern Munich", "34 goals"),
            e5(2, "Timo Werner", "RB Leipzig", "28 goals"),
            e5(3, "Jadon Sancho", "Borussia Dortmund", "17 goals"),
            e5(4, "Wout Weghorst", "VfL Wolfsburg", "16 goals"),
            e5(5, "Rouwen Hennings", "Fortuna Düsseldorf", "15 goals")
        ),
        listOf(nm5("Jhon Córdoba", 6, "13 goals"), nm5("Erling Haaland", 7, "13 goals")),
        hint = "Jadon Sancho scored 17 before his Premier League transfer."
    ),
    q5(
        "bundesliga_foreign_scorers", "Bundesliga",
        "Top 5 Foreign Bundesliga Goalscorers",
        listOf(
            e5(1, "Robert Lewandowski", "Poland • Dortmund / Bayern", "312 goals"),
            e5(2, "Claudio Pizarro", "Peru • Bremen / Bayern", "197 goals"),
            e5(3, "Giovane Élber", "Brazil • Stuttgart / Bayern", "133 goals"),
            e5(4, "Vedad Ibišević", "Bosnia • Hoffenheim / Hertha", "127 goals"),
            e5(5, "Andrej Kramarić", "Croatia • Hoffenheim", "120+ goals")
        ),
        listOf(nm5("Aílton", 6, "106 goals"), nm5("Stéphane Chapuisat", 7, "106 goals")),
        hint = "A Peruvian legend sits second behind Lewandowski."
    ),
    q5(
        "bundesliga_2324_assists", "Bundesliga • 23/24",
        "Top 5 Bundesliga Assist Leaders (2023–24)",
        listOf(
            e5(1, "Álex Grimaldo", "Bayer Leverkusen", "13 assists"),
            e5(2, "Leroy Sané", "Bayern Munich", "11 assists"),
            e5(3, "Julian Brandt", "Borussia Dortmund", "11 assists"),
            e5(4, "Florian Wirtz", "Bayer Leverkusen", "11 assists"),
            e5(5, "Xavi Simons", "RB Leipzig", "11 assists")
        ),
        listOf(nm5("Jan-Niklas Beste", 6, "11 assists"), nm5("Harry Kane", 7, "8 assists")),
        hint = "Two Bayer Leverkusen stars from their unbeaten season feature."
    ),
    q5(
        "bundesliga_single_season_goals", "Bundesliga",
        "Top 5 Single-Season Bundesliga Goalscorers",
        listOf(
            e5(1, "Robert Lewandowski", "Bayern • 2020–21", "41 goals"),
            e5(2, "Gerd Müller", "Bayern • 1971–72", "40 goals"),
            e5(3, "Gerd Müller", "Bayern • 1969–70", "38 goals"),
            e5(4, "Harry Kane", "Bayern • 2023–24", "36 goals"),
            e5(5, "Gerd Müller", "Bayern • 1972–73", "36 goals")
        ),
        listOf(nm5("Dieter Müller", 6, "34 goals"), nm5("Robert Lewandowski", 7, "35 goals")),
        hint = "Every single entry wore a Bayern Munich shirt."
    ),
    q5(
        "bundesliga_most_titles", "Bundesliga",
        "Top 5 Most Bundesliga Titles (Players)",
        listOf(
            e5(1, "Thomas Müller", "Bayern Munich", "13 titles"),
            e5(2, "Manuel Neuer", "Bayern Munich", "12 titles"),
            e5(3, "David Alaba", "Bayern Munich", "10 titles"),
            e5(4, "Robert Lewandowski", "Dortmund • Bayern", "10 titles"),
            e5(5, "Kingsley Coman", "Bayern Munich", "9 titles")
        ),
        listOf(nm5("Joshua Kimmich", 6, "9 titles"), nm5("Franck Ribéry", 7, "9 titles")),
        hint = "All five won at least 9 titles during Bayern's historic dominance."
    ),
    q5(
        "bundesliga_alltime_assists", "Bundesliga",
        "Top 5 Bundesliga Assist Providers (Opta Era)",
        listOf(
            e5(1, "Thomas Müller", "Bayern Munich", "174 assists"),
            e5(2, "Marco Reus", "Mönchengladbach • Dortmund", "101 assists"),
            e5(3, "Franck Ribéry", "Bayern Munich", "93 assists"),
            e5(4, "Joshua Kimmich", "Bayern Munich", "88 assists"),
            e5(5, "Gonzalo Castro", "Leverkusen • Dortmund", "84 assists")
        ),
        listOf(nm5("Julian Brandt", 6, "75+ assists"), nm5("Arjen Robben", 7, "62 assists")),
        hint = "Thomas Müller dominates the chart by more than 70 assists."
    ),
    q5(
        "bundesliga_clean_sheets_modern", "Bundesliga",
        "Top 5 Bundesliga Clean Sheets (Goalkeepers)",
        listOf(
            e5(1, "Manuel Neuer", "Schalke • Bayern", "230+ clean sheets"),
            e5(2, "Oliver Kahn", "Karlsruher • Bayern", "204 clean sheets"),
            e5(3, "Oliver Reck", "Werder • Schalke", "176 clean sheets"),
            e5(4, "Eike Immel", "Dortmund • Stuttgart", "148 clean sheets"),
            e5(5, "Roman Weidenfeller", "Dortmund", "117 clean sheets")
        ),
        listOf(nm5("Jens Lehmann", 6, "114 clean sheets"), nm5("Yann Sommer", 7, "92 clean sheets")),
        hint = "Two legendary Bayern Munich captains lead the chart."
    ),

    q5(
        "seriea_alltime_goals", "Serie A",
        "Top 5 All-Time Serie A Goalscorers",
        listOf(
            e5(1, "Silvio Piola", "Pro Vercelli • Lazio • Juve", "274 goals"),
            e5(2, "Francesco Totti", "AS Roma", "250 goals"),
            e5(3, "Gunnar Nordahl", "AC Milan • Roma", "225 goals"),
            e5(4, "Giuseppe Meazza", "Inter • AC Milan", "216 goals"),
            e5(5, "José Altafini", "AC Milan • Napoli • Juve", "216 goals")
        ),
        listOf(nm5("Antonio Di Natale", 6, "209 goals"), nm5("Roberto Baggio", 7, "205 goals")),
        hint = "Totti sits second behind a 1930s World Cup-winning striker."
    ),
    q5(
        "seriea_alltime_apps", "Serie A",
        "Top 5 All-Time Serie A Appearances",
        listOf(
            e5(1, "Gianluigi Buffon", "Parma • Juventus", "657 apps"),
            e5(2, "Paolo Maldini", "AC Milan", "647 apps"),
            e5(3, "Francesco Totti", "AS Roma", "619 apps"),
            e5(4, "Javier Zanetti", "Inter Milan", "615 apps"),
            e5(5, "Gianluca Pagliuca", "Sampdoria • Inter • Bologna", "592 apps")
        ),
        listOf(nm5("Dino Zoff", 6, "570 apps"), nm5("Samir Handanović", 7, "566 apps")),
        hint = "Buffon, Maldini, Totti, and Zanetti form the iconic Top 4."
    ),
    q5(
        "seriea_2425_goals", "Serie A • 24/25",
        "Top 5 Serie A Goalscorers (2024–25)",
        listOf(
            e5(1, "Mateo Retegui", "Atalanta", "25 goals"),
            e5(2, "Moise Kean", "Fiorentina", "19 goals"),
            e5(3, "Riccardo Orsolini", "Bologna", "15 goals"),
            e5(4, "Ademola Lookman", "Atalanta", "15 goals"),
            e5(5, "Marcus Thuram", "Inter Milan", "14 goals")
        ),
        listOf(nm5("Romelu Lukaku", 6, "14 goals"), nm5("Lautaro Martínez", 7, "12 goals")),
        hint = "Two Atalanta attackers feature inside the Top 4."
    ),
    q5(
        "seriea_2526_goals", "Serie A • 25/26",
        "Top 5 Serie A Goalscorers (2025–26)",
        listOf(
            e5(1, "Lautaro Martínez", "Inter Milan", "17 goals"),
            e5(2, "Anastasios Douvikas", "Como", "14 goals"),
            e5(3, "Donyell Malen", "AS Roma", "14 goals"),
            e5(4, "Marcus Thuram", "Inter Milan", "13 goals"),
            e5(5, "Nico Paz", "Como", "12 goals")
        ),
        listOf(nm5("Rasmus Højlund", 6, "12 goals")),
        hint = "Two Inter Milan strikers and two Como stars headline the Top 5."
    ),
    q5(
        "seriea_2324_goals", "Serie A • 23/24",
        "Top 5 Serie A Goalscorers (2023–24)",
        listOf(
            e5(1, "Lautaro Martínez", "Inter Milan", "24 goals"),
            e5(2, "Dušan Vlahović", "Juventus", "16 goals"),
            e5(3, "Victor Osimhen", "Napoli", "15 goals"),
            e5(4, "Olivier Giroud", "AC Milan", "15 goals"),
            e5(5, "Albert Guðmundsson", "Genoa", "14 goals")
        ),
        listOf(nm5("Hakan Çalhanoğlu", 6, "13 goals"), nm5("Marcus Thuram", 7, "13 goals")),
        hint = "Inter's captain won Capocannoniere 8 goals clear of #2."
    ),
    q5(
        "seriea_2223_goals", "Serie A • 22/23",
        "Top 5 Serie A Goalscorers (2022–23)",
        listOf(
            e5(1, "Victor Osimhen", "Napoli", "26 goals"),
            e5(2, "Lautaro Martínez", "Inter Milan", "21 goals"),
            e5(3, "Boulaye Dia", "Salernitana", "16 goals"),
            e5(4, "Rafael Leão", "AC Milan", "15 goals"),
            e5(5, "Olivier Giroud", "AC Milan", "13 goals")
        ),
        listOf(nm5("Ademola Lookman", 6, "13 goals"), nm5("Khvicha Kvaratskhelia", 7, "12 goals")),
        hint = "Napoli's Scudetto striker beat Lautaro by 5 goals."
    ),
    q5(
        "seriea_2122_goals", "Serie A • 21/22",
        "Top 5 Serie A Goalscorers (2021–22)",
        listOf(
            e5(1, "Ciro Immobile", "Lazio", "27 goals"),
            e5(2, "Dušan Vlahović", "Fiorentina • Juventus", "24 goals"),
            e5(3, "Lautaro Martínez", "Inter Milan", "21 goals"),
            e5(4, "Tammy Abraham", "AS Roma", "17 goals"),
            e5(5, "Giovanni Simeone", "Hellas Verona", "17 goals")
        ),
        listOf(nm5("Domenico Berardi", 6, "15 goals"), nm5("Gianluca Scamacca", 7, "16 goals")),
        hint = "Vlahović split his 24 goals between Fiorentina and Juventus."
    ),
    q5(
        "seriea_2021_goals", "Serie A • 20/21",
        "Top 5 Serie A Goalscorers (2020–21)",
        listOf(
            e5(1, "Cristiano Ronaldo", "Juventus", "29 goals"),
            e5(2, "Romelu Lukaku", "Inter Milan", "24 goals"),
            e5(3, "Luis Muriel", "Atalanta", "22 goals"),
            e5(4, "Dušan Vlahović", "Fiorentina", "21 goals"),
            e5(5, "Ciro Immobile", "Lazio", "20 goals")
        ),
        listOf(nm5("Simy", 6, "20 goals"), nm5("Lorenzo Insigne", 7, "19 goals")),
        hint = "CR7 edged Lukaku in his final Serie A campaign."
    ),
    q5(
        "seriea_single_season_goals", "Serie A",
        "Top 5 Single-Season Serie A Goalscorers",
        listOf(
            e5(1, "Gonzalo Higuaín", "Napoli • 2015–16", "36 goals"),
            e5(2, "Ciro Immobile", "Lazio • 2019–20", "36 goals"),
            e5(3, "Gunnar Nordahl", "AC Milan • 1949–50", "35 goals"),
            e5(4, "Gunnar Nordahl", "AC Milan • 1950–51", "34 goals"),
            e5(5, "Giuseppe Meazza", "Inter • 1929–30", "31 goals")
        ),
        listOf(nm5("Luca Toni", 6, "31 goals"), nm5("Cristiano Ronaldo", 7, "31 goals")),
        hint = "Higuaín and Immobile share the all-time 36-goal record."
    ),
    q5(
        "seriea_2223_assists", "Serie A • 22/23",
        "Top 5 Serie A Assist Leaders (2022–23)",
        listOf(
            e5(1, "Khvicha Kvaratskhelia", "Napoli", "10 assists"),
            e5(2, "Filip Kostić", "Juventus", "8 assists"),
            e5(3, "Rafael Leão", "AC Milan", "8 assists"),
            e5(4, "Sergej Milinković-Savić", "Lazio", "8 assists"),
            e5(5, "Piotr Zieliński", "Napoli", "8 assists")
        ),
        listOf(nm5("Nicolò Barella", 6, "6 assists"), nm5("Paulo Dybala", 7, "6 assists")),
        hint = "Napoli's Georgian winger led Serie A in assists during their title run."
    ),
    q5(
        "seriea_foreign_scorers", "Serie A",
        "Top 5 Foreign Serie A Goalscorers",
        listOf(
            e5(1, "Gunnar Nordahl", "Sweden • AC Milan / Roma", "225 goals"),
            e5(2, "José Altafini", "Brazil • Milan / Napoli / Juve", "216 goals"),
            e5(3, "Gabriel Batistuta", "Argentina • Fiorentina / Roma", "184 goals"),
            e5(4, "Kurt Hamrin", "Sweden • Fiorentina / Milan", "190 goals"),
            e5(5, "David Trezeguet", "France • Juventus", "123 goals")
        ),
        listOf(nm5("Zlatan Ibrahimović", 6, "156 goals"), nm5("Andriy Shevchenko", 7, "127 goals")),
        hint = "Batistuta and two Swedish legends lead the historical foreign list."
    ),

    q5(
        "ligue1_alltime_goals", "Ligue 1",
        "Top 5 All-Time Ligue 1 Goalscorers",
        listOf(
            e5(1, "Delio Onnis", "Reims • Monaco • Tours", "299 goals"),
            e5(2, "Bernard Lacombe", "Lyon • Saint-Étienne • Bordeaux", "255 goals"),
            e5(3, "Hervé Revelli", "Saint-Étienne • Nice", "216 goals"),
            e5(4, "Roger Courtois", "Sochaux • Troyes", "210 goals"),
            e5(5, "Thadée Cisowski", "Metz • RC Paris", "206 goals")
        ),
        listOf(nm5("Kylian Mbappé", 6, "191 goals"), nm5("Roger Piantoni", 7, "203 goals")),
        hint = "An Argentine-born Monaco icon fell just one goal short of 300."
    ),
    q5(
        "ligue1_2425_goals", "Ligue 1 • 24/25",
        "Top 5 Ligue 1 Goalscorers (2024–25)",
        listOf(
            e5(1, "Ousmane Dembélé", "PSG", "21 goals"),
            e5(2, "Mason Greenwood", "Marseille", "21 goals"),
            e5(3, "Arnaud Kalimuendo", "Rennes", "17 goals"),
            e5(4, "Jonathan David", "Lille", "16 goals"),
            e5(5, "Alexandre Lacazette", "Lyon", "15 goals")
        ),
        listOf(nm5("Bradley Barcola", 6, "14 goals"), nm5("Emanuel Emegha", 7, "14 goals")),
        hint = "A PSG winger and a Marseille forward tied at 21 goals."
    ),
    q5(
        "ligue1_2526_goals", "Ligue 1 • 25/26",
        "Top 5 Ligue 1 Goalscorers (2025–26)",
        listOf(
            e5(1, "Estéban Lepaul", "Angers • Rennes", "21 goals"),
            e5(2, "Mason Greenwood", "Marseille", "16 goals"),
            e5(3, "Joaquín Panichelli", "Strasbourg", "16 goals"),
            e5(4, "Folarin Balogun", "AS Monaco", "13 goals"),
            e5(5, "Odsonne Édouard", "RC Lens", "12 goals")
        ),
        listOf(nm5("Wesley Saïd", 6, "12 goals"), nm5("Lassine Sinayoko", 7, "12 goals")),
        hint = "A surprise breakout striker hit 21 ahead of Greenwood and Panichelli."
    ),
    q5(
        "ligue1_2324_goals", "Ligue 1 • 23/24",
        "Top 5 Ligue 1 Goalscorers (2023–24)",
        listOf(
            e5(1, "Kylian Mbappé", "PSG", "27 goals"),
            e5(2, "Jonathan David", "Lille", "19 goals"),
            e5(3, "Alexandre Lacazette", "Lyon", "19 goals"),
            e5(4, "Pierre-Emerick Aubameyang", "Marseille", "17 goals"),
            e5(5, "Wissam Ben Yedder", "AS Monaco", "16 goals")
        ),
        listOf(nm5("Thijs Dallinga", 6, "14 goals"), nm5("Georges Mikautadze", 7, "13 goals")),
        hint = "Mbappé finished 8 ahead of Lille and Lyon's strikers."
    ),
    q5(
        "ligue1_2223_goals", "Ligue 1 • 22/23",
        "Top 5 Ligue 1 Goalscorers (2022–23)",
        listOf(
            e5(1, "Kylian Mbappé", "PSG", "29 goals"),
            e5(2, "Alexandre Lacazette", "Lyon", "27 goals"),
            e5(3, "Jonathan David", "Lille", "24 goals"),
            e5(4, "Loïs Openda", "RC Lens", "21 goals"),
            e5(5, "Folarin Balogun", "Reims", "21 goals")
        ),
        listOf(nm5("Habib Diallo", 6, "20 goals"), nm5("Lionel Messi", 7, "16 goals")),
        hint = "A Reims loanee striker scored 21 to tie Lens's Belgian star."
    ),
    q5(
        "ligue1_2122_goals", "Ligue 1 • 21/22",
        "Top 5 Ligue 1 Goalscorers (2021–22)",
        listOf(
            e5(1, "Kylian Mbappé", "PSG", "28 goals"),
            e5(2, "Wissam Ben Yedder", "AS Monaco", "25 goals"),
            e5(3, "Moussa Dembélé", "Lyon", "21 goals"),
            e5(4, "Martin Terrier", "Rennes", "21 goals"),
            e5(5, "Andy Delort", "OGC Nice", "18 goals")
        ),
        listOf(nm5("Jonathan David", 6, "15 goals"), nm5("Neymar", 7, "13 goals")),
        hint = "Mbappé edged Ben Yedder while winning both goals and assists."
    ),
    q5(
        "ligue1_single_season_goals", "Ligue 1",
        "Top 5 Single-Season Ligue 1 Goalscorers (Modern)",
        listOf(
            e5(1, "Zlatan Ibrahimović", "PSG • 2015–16", "38 goals"),
            e5(2, "Edinson Cavani", "PSG • 2016–17", "35 goals"),
            e5(3, "Kylian Mbappé", "PSG • 2018–19", "33 goals"),
            e5(4, "Jean-Pierre Papin", "Marseille • 1989–90", "30 goals"),
            e5(5, "Carlos Bianchi", "Reims • 1973–74", "30 goals")
        ),
        listOf(nm5("Kylian Mbappé", 6, "29 goals"), nm5("Alexandre Lacazette", 7, "27 goals")),
        hint = "Three PSG icons lead the modern era above Marseille legend Papin."
    ),

    q5(
        "ucl_alltime_goals", "Champions League",
        "Top 5 All-Time Champions League Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Man Utd • Real Madrid • Juve", "140 goals"),
            e5(2, "Lionel Messi", "Barcelona • PSG", "129 goals"),
            e5(3, "Robert Lewandowski", "Dortmund • Bayern • Barça", "109 goals"),
            e5(4, "Karim Benzema", "Lyon • Real Madrid", "90 goals"),
            e5(5, "Kylian Mbappé", "Monaco • PSG • Real Madrid", "78+ goals")
        ),
        listOf(nm5("Raúl", 6, "71 goals"), nm5("Thomas Müller", 7, "57 goals")),
        hint = "Mbappé surpassed Raúl to break into the all-time Top 5."
    ),
    q5(
        "ucl_alltime_apps", "Champions League",
        "Top 5 All-Time Champions League Appearances",
        listOf(
            e5(1, "Cristiano Ronaldo", "Man Utd • Real Madrid • Juve", "183 apps"),
            e5(2, "Iker Casillas", "Real Madrid • FC Porto", "177 apps"),
            e5(3, "Lionel Messi", "Barcelona • PSG", "163 apps"),
            e5(4, "Thomas Müller", "Bayern Munich", "160+ apps"),
            e5(5, "Xavi Hernández", "Barcelona", "151 apps")
        ),
        listOf(nm5("Karim Benzema", 6, "152 apps"), nm5("Manuel Neuer", 7, "150 apps")),
        hint = "One iconic Spanish goalkeeper is sandwiched between CR7 and Messi."
    ),
    q5(
        "ucl_alltime_assists", "Champions League",
        "Top 5 All-Time Champions League Assist Providers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Man Utd • Real Madrid • Juve", "42 assists"),
            e5(2, "Ángel Di María", "Benfica • Real Madrid • PSG", "41 assists"),
            e5(3, "Lionel Messi", "Barcelona • PSG", "40 assists"),
            e5(4, "Neymar", "Barcelona • PSG", "33 assists"),
            e5(5, "Kevin De Bruyne", "Man City", "30+ assists")
        ),
        listOf(nm5("Ryan Giggs", 6, "31 assists"), nm5("Xavi Hernández", 7, "30 assists")),
        hint = "CR7, Di María, and Messi are separated by just 2 assists."
    ),
    q5(
        "ucl_single_season_goals", "Champions League",
        "Top 5 Single-Season Champions League Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Real Madrid • 2013–14", "17 goals"),
            e5(2, "Cristiano Ronaldo", "Real Madrid • 2015–16", "16 goals"),
            e5(3, "Robert Lewandowski", "Bayern • 2019–20", "15 goals"),
            e5(4, "Karim Benzema", "Real Madrid • 2021–22", "15 goals"),
            e5(5, "Lionel Messi", "Barcelona • 2011–12", "14 goals")
        ),
        listOf(nm5("Raphinha", 6, "13 goals"), nm5("Serhou Guirassy", 7, "13 goals")),
        hint = "Ronaldo owns #1 and #2 from La Décima and 2015–16."
    ),
    q5(
        "ucl_2425_goals", "Champions League • 24/25",
        "Top 5 Champions League Goalscorers (2024–25)",
        listOf(
            e5(1, "Serhou Guirassy", "Borussia Dortmund", "13 goals"),
            e5(2, "Raphinha", "Barcelona", "13 goals"),
            e5(3, "Robert Lewandowski", "Barcelona", "11 goals"),
            e5(4, "Lautaro Martínez", "Inter Milan", "9 goals"),
            e5(5, "Erling Haaland", "Man City", "8 goals")
        ),
        listOf(nm5("Vinícius Júnior", 6, "8 goals"), nm5("Harry Kane", 7, "11 goals")),
        hint = "Dortmund and Barcelona strikers tied on 13 goals."
    ),
    q5(
        "ucl_2526_goals", "Champions League • 25/26",
        "Top 5 Champions League Goalscorers (2025–26)",
        listOf(
            e5(1, "Kylian Mbappé", "Real Madrid", "15 goals"),
            e5(2, "Harry Kane", "Bayern Munich", "14 goals"),
            e5(3, "Khvicha Kvaratskhelia", "PSG", "10 goals"),
            e5(4, "Julián Álvarez", "Atlético Madrid", "10 goals"),
            e5(5, "Anthony Gordon", "Newcastle United", "10 goals")
        ),
        listOf(nm5("Serhou Guirassy", 6, "9 goals"), nm5("Erling Haaland", 7, "8 goals")),
        hint = "Mbappé and Kane battled to 15 and 14 goals ahead of three players on 10."
    ),
    q5(
        "ucl_2324_goals", "Champions League • 23/24",
        "Top 5 Champions League Goalscorers (2023–24)",
        listOf(
            e5(1, "Harry Kane", "Bayern Munich", "8 goals"),
            e5(2, "Kylian Mbappé", "PSG", "8 goals"),
            e5(3, "Vinícius Júnior", "Real Madrid", "6 goals"),
            e5(4, "Erling Haaland", "Man City", "6 goals"),
            e5(5, "Antoine Griezmann", "Atlético Madrid", "6 goals")
        ),
        listOf(nm5("Álvaro Morata", 6, "5 goals"), nm5("Rodrygo", 7, "5 goals")),
        hint = "Kane and Mbappé shared the 2023–24 Golden Boot on 8 goals."
    ),
    q5(
        "ucl_2223_goals", "Champions League • 22/23",
        "Top 5 Champions League Goalscorers (2022–23)",
        listOf(
            e5(1, "Erling Haaland", "Man City", "12 goals"),
            e5(2, "Mohamed Salah", "Liverpool", "8 goals"),
            e5(3, "Kylian Mbappé", "PSG", "7 goals"),
            e5(4, "Vinícius Júnior", "Real Madrid", "7 goals"),
            e5(5, "João Mário", "Benfica", "6 goals")
        ),
        listOf(nm5("Mehdi Taremi", 6, "5 goals"), nm5("Rodrygo", 7, "5 goals")),
        hint = "A Benfica midfielder surprisingly grabbed #5 with 6 goals."
    ),
    q5(
        "ucl_2122_goals", "Champions League • 21/22",
        "Top 5 Champions League Goalscorers (2021–22)",
        listOf(
            e5(1, "Karim Benzema", "Real Madrid", "15 goals"),
            e5(2, "Robert Lewandowski", "Bayern Munich", "13 goals"),
            e5(3, "Sébastien Haller", "Ajax", "11 goals"),
            e5(4, "Mohamed Salah", "Liverpool", "8 goals"),
            e5(5, "Riyad Mahrez", "Man City", "7 goals")
        ),
        listOf(nm5("Christopher Nkunku", 6, "7 goals"), nm5("Cristiano Ronaldo", 7, "6 goals")),
        hint = "An Ajax striker scored 11 in his debut UCL campaign."
    ),
    q5(
        "ucl_2021_goals", "Champions League • 20/21",
        "Top 5 Champions League Goalscorers (2020–21)",
        listOf(
            e5(1, "Erling Haaland", "Borussia Dortmund", "10 goals"),
            e5(2, "Kylian Mbappé", "PSG", "8 goals"),
            e5(3, "Neymar", "PSG", "6 goals"),
            e5(4, "Olivier Giroud", "Chelsea", "6 goals"),
            e5(5, "Álvaro Morata", "Juventus", "6 goals")
        ),
        listOf(nm5("Marcus Rashford", 6, "6 goals"), nm5("Mohamed Salah", 7, "6 goals")),
        hint = "Haaland topped the chart while Chelsea's Giroud scored 6 on the way to glory."
    ),
    q5(
        "ucl_1920_goals", "Champions League • 19/20",
        "Top 5 Champions League Goalscorers (2019–20)",
        listOf(
            e5(1, "Robert Lewandowski", "Bayern Munich", "15 goals"),
            e5(2, "Erling Haaland", "Salzburg • Dortmund", "10 goals"),
            e5(3, "Serge Gnabry", "Bayern Munich", "9 goals"),
            e5(4, "Memphis Depay", "Lyon", "6 goals"),
            e5(5, "Gabriel Jesus", "Man City", "6 goals")
        ),
        listOf(nm5("Harry Kane", 6, "6 goals"), nm5("Dries Mertens", 7, "6 goals")),
        hint = "Two Bayern Munich stars helped power their sextuple run."
    ),
    q5(
        "ucl_knockout_goals", "Champions League",
        "Top 5 Champions League Knockout-Stage Scorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Man Utd • Real Madrid • Juve", "67 goals"),
            e5(2, "Lionel Messi", "Barcelona • PSG", "49 goals"),
            e5(3, "Karim Benzema", "Lyon • Real Madrid", "34 goals"),
            e5(4, "Robert Lewandowski", "Dortmund • Bayern • Barça", "32 goals"),
            e5(5, "Thomas Müller", "Bayern Munich", "27 goals")
        ),
        listOf(nm5("Raúl", 6, "18 goals"), nm5("Andriy Shevchenko", 7, "18 goals")),
        hint = "Ronaldo owns a huge 18-goal lead over Messi in knockout games."
    ),
    q5(
        "ucl_most_titles_players", "Champions League",
        "Top 5 Most Champions League / European Cup Titles",
        listOf(
            e5(1, "Paco Gento", "Real Madrid", "6 titles"),
            e5(2, "Toni Kroos", "Bayern • Real Madrid", "6 titles"),
            e5(3, "Luka Modrić", "Real Madrid", "6 titles"),
            e5(4, "Dani Carvajal", "Real Madrid", "6 titles"),
            e5(5, "Nacho Fernández", "Real Madrid", "6 titles")
        ),
        listOf(nm5("Cristiano Ronaldo", 6, "5 titles"), nm5("Paolo Maldini", 7, "5 titles")),
        hint = "Four teammates from Real Madrid's 2024 triumph joined Paco Gento on 6."
    ),
    q5(
        "ucl_most_titles_managers", "Champions League",
        "Top 5 Managers with Most Champions League Titles",
        listOf(
            e5(1, "Carlo Ancelotti", "AC Milan • Real Madrid", "5 titles"),
            e5(2, "Bob Paisley", "Liverpool", "3 titles"),
            e5(3, "Zinedine Zidane", "Real Madrid", "3 titles"),
            e5(4, "Pep Guardiola", "Barcelona • Man City", "3 titles"),
            e5(5, "José Mourinho", "FC Porto • Inter Milan", "2 titles")
        ),
        listOf(nm5("Alex Ferguson", 6, "2 titles"), nm5("Jupp Heynckes", 7, "2 titles")),
        hint = "Ancelotti sits alone at the top with 5 European Cups."
    ),
    q5(
        "uel_alltime_goals", "Europa League",
        "Top 5 All-Time Europa League Goalscorers",
        listOf(
            e5(1, "Pierre-Emerick Aubameyang", "Dortmund • Arsenal • Marseille", "34 goals"),
            e5(2, "Radamel Falcao", "FC Porto • Atlético", "30 goals"),
            e5(3, "Romelu Lukaku", "Anderlecht • Everton • Inter", "27 goals"),
            e5(4, "Aritz Aduriz", "Athletic Club", "26 goals"),
            e5(5, "Alexandre Lacazette", "Lyon • Arsenal", "26 goals")
        ),
        listOf(nm5("Munas Dabbur", 6, "24 goals"), nm5("Bruno Fernandes", 7, "24 goals")),
        hint = "Aubameyang broke Falcao's long-standing record in 2023–24."
    )
)

fun normalizeTop5Text(input: String): String {
    val decomposed = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
    return decomposed
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .lowercase()
}

val allTop5Questions: List<Top5Question> by lazy {
    top5LeagueAndUefaQuestions + top5TournamentClubAndGlobalQuestions
}

fun generateTop5Round(
    count: Int = 1,
    random: Random = Random(System.nanoTime())
): List<Top5Question> = allTop5Questions.shuffled(random).take(count)

fun buildTop5SearchPool(
    extraNames: List<String> = emptyList(),
    extraEntries: List<Pair<String, String>> = emptyList()
): List<Pair<String, String>> {
    val seen = LinkedHashMap<String, String>()

    fun add(name: String, subtitle: String) {
        val norm = normalizeTop5Text(name)
        if (norm.isNotBlank() && norm !in seen) {
            seen[norm] = "$name|||$subtitle"
        }
    }

    // Load neutral player metadata first so search dropdown never leaks prompt-specific years/stats
    imposterFootballerPool.forEach { add(it.name, "${it.clubOrEra} • ${it.nationality}") }
    extraEntries.forEach { (name, subtitle) -> add(name, subtitle) }
    allTop5Questions.forEach { q ->
        q.entries.forEach { add(it.name, "Footballer") }
        q.nearMisses.forEach { add(it.name, "Footballer") }
    }
    famousPlayerPool.forEach { add(it, "Footballer") }
    extraNames.forEach { add(it, "Footballer") }

    return seen.values.map { raw ->
        val sep = raw.indexOf("|||")
        if (sep >= 0) raw.substring(0, sep) to raw.substring(sep + 3) else raw to "Footballer"
    }
}

fun searchTop5Players(
    query: String,
    pool: List<Pair<String, String>>,
    alreadyGuessed: Set<String>,
    limit: Int = 30
): List<Pair<String, String>> {
    val normQuery = normalizeTop5Text(query)
    if (normQuery.isEmpty()) return emptyList()

    val guessedNorm = alreadyGuessed.map { normalizeTop5Text(it) }.toSet()
    val startsWith = ArrayList<Pair<String, String>>(limit)
    val contains = ArrayList<Pair<String, String>>(limit)

    for (item in pool) {
        val normName = normalizeTop5Text(item.first)
        if (normName in guessedNorm) continue
        if (normName.startsWith(normQuery) || normName.contains(" $normQuery")) {
            startsWith.add(item)
            if (startsWith.size >= limit) break
        } else if (normName.contains(normQuery) && contains.size < limit) {
            contains.add(item)
        }
    }

    return (startsWith + contains).take(limit)
}
