package com.stepan.stepball.data

import com.stepan.stepball.model.JerseyPattern
import com.stepan.stepball.model.JerseyStyle
import com.stepan.stepball.model.LineupPlayer
import com.stepan.stepball.model.MissingXiQuestion
import kotlin.random.Random

private data class MissingXiEntry(
    val id: String,
    val competitionBadge: String,
    val matchTitle: String,
    val subtitle: String,
    val rows: List<List<LineupPlayer>>,
    val distractors: List<String>,
    val outfieldKit: JerseyStyle,
    val goalkeeperKit: JerseyStyle = XiKits.gkAmber
)

private object XiKits {
    val gkAmber = JerseyStyle(0xFF8F4E00, 0xFF8F4E00, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val gkGreen = JerseyStyle(0xFF1F7A4D, 0xFF1F7A4D, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val gkBlack = JerseyStyle(0xFF1E1E1E, 0xFF1E1E1E, 0xFFD4AF37, 0xFFFFFFFF, JerseyPattern.SOLID)
    val gkYellow = JerseyStyle(0xFFF2C94C, 0xFFF2C94C, 0xFF1F1B1A, 0xFF1F1B1A, JerseyPattern.SOLID)
    val gkPurple = JerseyStyle(0xFF5D3A9B, 0xFF5D3A9B, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)

    // Club home kits (season-accurate)
    val barcelonaStripes = JerseyStyle(0xFF004D98, 0xFFA50044, 0xFFEDBB00, 0xFFFFFFFF, JerseyPattern.VERTICAL_STRIPES)
    val realMadridWhiteGold = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFFD4AF37, 0xFF1F1B1A, JerseyPattern.SOLID)
    val realMadridWhiteBlack = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFF1F1B1A, 0xFF1F1B1A, JerseyPattern.SOLID)
    val realMadridWhitePurple = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFF5D3A9B, 0xFF1F1B1A, JerseyPattern.SOLID)
    val realMadridWhiteOrange = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFFF26522, 0xFF1F1B1A, JerseyPattern.SOLID)
    val psgHechter = JerseyStyle(0xFF004170, 0xFFDA291C, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.CENTER_STRIPE)
    val manCitySky = JerseyStyle(0xFF6CABDD, 0xFF6CABDD, 0xFF7A263A, 0xFFFFFFFF, JerseyPattern.SOLID)
    val chelseaBlue = JerseyStyle(0xFF034694, 0xFF034694, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val bayernRed = JerseyStyle(0xFFDC052D, 0xFFDC052D, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val liverpoolRed = JerseyStyle(0xFFC8102E, 0xFFC8102E, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val juventusStripes = JerseyStyle(0xFF111111, 0xFFFFFFFF, 0xFFD4AF37, 0xFFFFFFFF, JerseyPattern.VERTICAL_STRIPES)
    val interStripes = JerseyStyle(0xFF010E80, 0xFF111111, 0xFFD4AF37, 0xFFFFFFFF, JerseyPattern.VERTICAL_STRIPES)
    val tottenhamWhite = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFF132257, 0xFF132257, JerseyPattern.SOLID)
    val manUtdRed = JerseyStyle(0xFFDA291C, 0xFFDA291C, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val acMilanStripes = JerseyStyle(0xFFFB090B, 0xFF111111, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.VERTICAL_STRIPES)
    val dortmundYellow = JerseyStyle(0xFFFDE100, 0xFFFDE100, 0xFF111111, 0xFF111111, JerseyPattern.SOLID)
    val romaBurgundy = JerseyStyle(0xFF8E1F2F, 0xFF8E1F2F, 0xFFF0BC42, 0xFFF0BC42, JerseyPattern.SOLID)
    val monacoSash = JerseyStyle(0xFFE2001A, 0xFFFFFFFF, 0xFFD4AF37, 0xFF1F1B1A, JerseyPattern.DIAGONAL_SASH)

    // National team home kits
    val argentinaStripes = JerseyStyle(0xFF75AADB, 0xFFFFFFFF, 0xFFD4AF37, 0xFF1F1B1A, JerseyPattern.VERTICAL_STRIPES)
    val franceNavy = JerseyStyle(0xFF002654, 0xFF002654, 0xFFED2939, 0xFFFFFFFF, JerseyPattern.SOLID)
    val germanyWhite = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFF1F1B1A, 0xFF1F1B1A, JerseyPattern.SOLID)
    val spainRed = JerseyStyle(0xFFAA151B, 0xFFAA151B, 0xFFF1BF00, 0xFFFFFFFF, JerseyPattern.SOLID)
    val italyAzzurri = JerseyStyle(0xFF0064AA, 0xFF0064AA, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val portugalRed = JerseyStyle(0xFFE42518, 0xFFE42518, 0xFF006600, 0xFFFFFFFF, JerseyPattern.SOLID)
    val brazilYellow = JerseyStyle(0xFFFEDD00, 0xFFFEDD00, 0xFF009B3A, 0xFF005629, JerseyPattern.SOLID)
    val chileRed = JerseyStyle(0xFFD52B1E, 0xFFD52B1E, 0xFF0039A6, 0xFFFFFFFF, JerseyPattern.SOLID)
    val croatiaCheckers = JerseyStyle(0xFFE41B17, 0xFFFFFFFF, 0xFF0038A8, 0xFF1F1B1A, JerseyPattern.HALVED)
    val englandWhite = JerseyStyle(0xFFF7F7F7, 0xFFF7F7F7, 0xFF1D2951, 0xFF1D2951, JerseyPattern.SOLID)
    val colombiaYellow = JerseyStyle(0xFFFCD116, 0xFFFCD116, 0xFF003893, 0xFF1F1B1A, JerseyPattern.SOLID)
    val netherlandsOrange = JerseyStyle(0xFFFF6600, 0xFFFF6600, 0xFF111111, 0xFFFFFFFF, JerseyPattern.SOLID)
    val uruguaySky = JerseyStyle(0xFF5FA8D3, 0xFF5FA8D3, 0xFF111111, 0xFFFFFFFF, JerseyPattern.SOLID)
}

private fun p(name: String, number: Int, missing: Boolean = false) =
    LineupPlayer(shortName = name, number = number, isMissing = missing)

private val missingXiEntries: List<MissingXiEntry> = listOf(
    MissingXiEntry(
        id = "ucl_2025_psg",
        competitionBadge = "UCL Final • 2024–25",
        matchTitle = "PSG 5–0 Inter Milan",
        subtitle = "Guess the missing starter in PSG's 4-3-3 XI",
        rows = listOf(
            listOf(p("Donnarumma", 1)),
            listOf(p("Hakimi", 2), p("Marquinhos", 5), p("Pacho", 51), p("Mendes", 25)),
            listOf(p("Neves", 87), p("Vitinha", 17, missing = true), p("Fabián", 8)),
            listOf(p("Doué", 14), p("Dembélé", 10), p("Kvara", 7))
        ),
        distractors = listOf("Zaïre-Emery", "Lee Kang-in", "Barcola"),
        outfieldKit = XiKits.psgHechter,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2024_madrid",
        competitionBadge = "UCL Final • 2023–24",
        matchTitle = "Borussia Dortmund 0–2 Real Madrid",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-1-2 XI",
        rows = listOf(
            listOf(p("Courtois", 1)),
            listOf(p("Carvajal", 2), p("Rüdiger", 22), p("Nacho", 6), p("Mendy", 23)),
            listOf(p("Valverde", 15), p("Camavinga", 12, missing = true), p("Kroos", 8)),
            listOf(p("Bellingham", 5)),
            listOf(p("Rodrygo", 11), p("Vinícius", 7))
        ),
        distractors = listOf("Tchouaméni", "Modrić", "Brahim"),
        outfieldKit = XiKits.realMadridWhiteGold,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2023_mancity",
        competitionBadge = "UCL Final • 2022–23",
        matchTitle = "Man City 1–0 Inter Milan",
        subtitle = "Guess the missing starter in Man City's 3-2-4-1 XI",
        rows = listOf(
            listOf(p("Ederson", 31)),
            listOf(p("Akanji", 25), p("Dias", 3), p("Aké", 6)),
            listOf(p("Stones", 5, missing = true), p("Rodri", 16)),
            listOf(p("Bernardo", 20), p("De Bruyne", 17), p("Gündoğan", 8), p("Grealish", 10)),
            listOf(p("Haaland", 9))
        ),
        distractors = listOf("Walker", "Laporte", "Foden"),
        outfieldKit = XiKits.manCitySky,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2022_madrid",
        competitionBadge = "UCL Final • 2021–22",
        matchTitle = "Liverpool 0–1 Real Madrid",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-3 XI",
        rows = listOf(
            listOf(p("Courtois", 1)),
            listOf(p("Carvajal", 2), p("Militão", 3), p("Alaba", 4), p("Mendy", 23)),
            listOf(p("Modrić", 10), p("Casemiro", 14), p("Kroos", 8)),
            listOf(p("Valverde", 15, missing = true), p("Benzema", 9), p("Vinícius", 20))
        ),
        distractors = listOf("Rodrygo", "Asensio", "Camavinga"),
        outfieldKit = XiKits.realMadridWhiteOrange,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2021_chelsea",
        competitionBadge = "UCL Final • 2020–21",
        matchTitle = "Man City 0–1 Chelsea",
        subtitle = "Guess the missing starter in Chelsea's 3-4-2-1 XI",
        rows = listOf(
            listOf(p("Mendy", 16)),
            listOf(p("Azpilicueta", 28), p("T. Silva", 6), p("Rüdiger", 2)),
            listOf(p("James", 24), p("Jorginho", 5), p("Kanté", 7), p("Chilwell", 21)),
            listOf(p("Mount", 19), p("Havertz", 29, missing = true)),
            listOf(p("Werner", 11))
        ),
        distractors = listOf("Pulisic", "Ziyech", "Kovačić"),
        outfieldKit = XiKits.chelseaBlue,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "ucl_2020_bayern",
        competitionBadge = "UCL Final • 2019–20",
        matchTitle = "PSG 0–1 Bayern Munich",
        subtitle = "Guess the missing starter in Bayern's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Neuer", 1)),
            listOf(p("Kimmich", 32), p("Boateng", 17), p("Alaba", 27), p("Davies", 19)),
            listOf(p("Goretzka", 18), p("Thiago", 6)),
            listOf(p("Gnabry", 22), p("Müller", 25), p("Coman", 29, missing = true)),
            listOf(p("Lewandowski", 9))
        ),
        distractors = listOf("Perišić", "Coutinho", "Sané"),
        outfieldKit = XiKits.bayernRed,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2019_liverpool",
        competitionBadge = "UCL Final • 2018–19",
        matchTitle = "Tottenham 0–2 Liverpool",
        subtitle = "Guess the missing starter in Liverpool's 4-3-3 XI",
        rows = listOf(
            listOf(p("Alisson", 13)),
            listOf(p("Trent", 66), p("Matip", 32), p("Van Dijk", 4), p("Robertson", 26)),
            listOf(p("Henderson", 14), p("Fabinho", 3), p("Wijnaldum", 5, missing = true)),
            listOf(p("Salah", 11), p("Firmino", 9), p("Mané", 10))
        ),
        distractors = listOf("Milner", "Keïta", "Oxlade"),
        outfieldKit = XiKits.liverpoolRed,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2018_madrid",
        competitionBadge = "UCL Final • 2017–18",
        matchTitle = "Real Madrid 3–1 Liverpool",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-1-2 XI",
        rows = listOf(
            listOf(p("Navas", 1)),
            listOf(p("Carvajal", 2), p("Varane", 5), p("Ramos", 4), p("Marcelo", 12)),
            listOf(p("Modrić", 10), p("Casemiro", 14), p("Kroos", 8)),
            listOf(p("Isco", 22, missing = true)),
            listOf(p("Benzema", 9), p("Ronaldo", 7))
        ),
        distractors = listOf("Bale", "Asensio", "Vázquez"),
        outfieldKit = XiKits.realMadridWhiteBlack,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2017_juventus",
        competitionBadge = "UCL Final • 2016–17",
        matchTitle = "Juventus 1–4 Real Madrid",
        subtitle = "Guess the missing starter in Juventus's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Buffon", 1)),
            listOf(p("Barzagli", 15), p("Bonucci", 19), p("Chiellini", 3), p("A. Sandro", 12)),
            listOf(p("Khedira", 6), p("Pjanić", 5, missing = true)),
            listOf(p("Alves", 23), p("Dybala", 21), p("Mandžukić", 17)),
            listOf(p("Higuaín", 9))
        ),
        distractors = listOf("Marchisio", "Cuadrado", "Pogba"),
        outfieldKit = XiKits.juventusStripes,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "ucl_2015_barcelona",
        competitionBadge = "UCL Final • 2014–15",
        matchTitle = "Juventus 1–3 FC Barcelona",
        subtitle = "Guess the missing starter in Barcelona's 4-3-3 XI",
        rows = listOf(
            listOf(p("Ter Stegen", 1)),
            listOf(p("Alves", 22), p("Piqué", 3), p("Masch.", 14), p("Alba", 18)),
            listOf(p("Rakitić", 4), p("Busquets", 5), p("Iniesta", 8, missing = true)),
            listOf(p("Messi", 10), p("Suárez", 9), p("Neymar", 11))
        ),
        distractors = listOf("Xavi", "Fàbregas", "Thiago"),
        outfieldKit = XiKits.barcelonaStripes,
        goalkeeperKit = XiKits.gkAmber
    ),
    MissingXiEntry(
        id = "ucl_2014_madrid",
        competitionBadge = "UCL Final • 2013–14",
        matchTitle = "Real Madrid 4–1 Atlético Madrid",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-3 XI",
        rows = listOf(
            listOf(p("Casillas", 1)),
            listOf(p("Carvajal", 15), p("Varane", 2), p("Ramos", 4), p("Coentrão", 5)),
            listOf(p("Modrić", 19), p("Khedira", 6), p("Di María", 22, missing = true)),
            listOf(p("Bale", 11), p("Benzema", 9), p("Ronaldo", 7))
        ),
        distractors = listOf("Xabi Alonso", "Isco", "Illarramendi"),
        outfieldKit = XiKits.realMadridWhiteOrange,
        goalkeeperKit = XiKits.gkPurple
    ),
    MissingXiEntry(
        id = "ucl_2013_bayern",
        competitionBadge = "UCL Final • 2012–13",
        matchTitle = "Borussia Dortmund 1–2 Bayern",
        subtitle = "Guess the missing starter in Bayern's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Neuer", 1)),
            listOf(p("Lahm", 21), p("Boateng", 17), p("Dante", 4), p("Alaba", 27)),
            listOf(p("J. Martínez", 8, missing = true), p("Schweinst.", 31)),
            listOf(p("Robben", 10), p("Müller", 25), p("Ribéry", 7)),
            listOf(p("Mandžukić", 9))
        ),
        distractors = listOf("Luiz Gustavo", "Kroos", "Tymoshchuk"),
        outfieldKit = XiKits.bayernRed,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2012_chelsea",
        competitionBadge = "UCL Final • 2011–12",
        matchTitle = "Bayern Munich 1–1 Chelsea",
        subtitle = "Guess the missing starter in Chelsea's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Čech", 1)),
            listOf(p("Bosingwa", 17), p("Cahill", 24), p("D. Luiz", 4), p("Cole", 3)),
            listOf(p("Mikel", 12), p("Lampard", 8)),
            listOf(p("Kalou", 21), p("Mata", 10), p("Bertrand", 34, missing = true)),
            listOf(p("Drogba", 11))
        ),
        distractors = listOf("Malouda", "Ramires", "Torres"),
        outfieldKit = XiKits.chelseaBlue,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2011_barcelona",
        competitionBadge = "UCL Final • 2010–11",
        matchTitle = "FC Barcelona 3–1 Man United",
        subtitle = "Guess the missing starter in Barcelona's 4-3-3 XI",
        rows = listOf(
            listOf(p("Valdés", 1)),
            listOf(p("Alves", 2), p("Masch.", 14), p("Piqué", 3), p("Abidal", 22)),
            listOf(p("Xavi", 6), p("Busquets", 16), p("Iniesta", 8)),
            listOf(p("Pedro", 17, missing = true), p("Messi", 10), p("Villa", 7))
        ),
        distractors = listOf("Alexis", "Afellay", "Bojan"),
        outfieldKit = XiKits.barcelonaStripes,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2010_inter",
        competitionBadge = "UCL Final • 2009–10",
        matchTitle = "Bayern Munich 0–2 Inter Milan",
        subtitle = "Guess the missing starter in Inter's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("J. César", 12)),
            listOf(p("Maicon", 13), p("Lúcio", 6), p("Samuel", 25), p("Chivu", 26)),
            listOf(p("Zanetti", 4), p("Cambiasso", 19)),
            listOf(p("Eto'o", 9), p("Sneijder", 10), p("Pandev", 27, missing = true)),
            listOf(p("Milito", 22))
        ),
        distractors = listOf("Stanković", "Balotelli", "Motta"),
        outfieldKit = XiKits.interStripes,
        goalkeeperKit = XiKits.gkAmber
    ),

    MissingXiEntry(
        id = "wc_2022_argentina",
        competitionBadge = "World Cup Final • 2022",
        matchTitle = "Argentina 3–3 France",
        subtitle = "Guess the missing starter in Argentina's 4-3-3 XI",
        rows = listOf(
            listOf(p("E. Martínez", 23)),
            listOf(p("Molina", 26), p("Romero", 13), p("Otamendi", 19), p("Tagliafico", 3)),
            listOf(p("De Paul", 7), p("Enzo", 24), p("Mac Allister", 20, missing = true)),
            listOf(p("Messi", 10), p("Álvarez", 9), p("Di María", 11))
        ),
        distractors = listOf("Paredes", "Lo Celso", "Palacios"),
        outfieldKit = XiKits.argentinaStripes,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "wc_2018_france",
        competitionBadge = "World Cup Final • 2018",
        matchTitle = "France 4–2 Croatia",
        subtitle = "Guess the missing starter in France's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Lloris", 1)),
            listOf(p("Pavard", 2), p("Varane", 4), p("Umtiti", 5), p("Hernández", 21)),
            listOf(p("Pogba", 6), p("Kanté", 13)),
            listOf(p("Mbappé", 10), p("Griezmann", 7), p("Matuidi", 14, missing = true)),
            listOf(p("Giroud", 9))
        ),
        distractors = listOf("Tolisso", "Dembélé", "Fekir"),
        outfieldKit = XiKits.franceNavy,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "wc_2014_germany",
        competitionBadge = "World Cup Final • 2014",
        matchTitle = "Germany 1–0 Argentina",
        subtitle = "Guess the missing starter in Germany's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Neuer", 1)),
            listOf(p("Lahm", 16), p("Boateng", 20), p("Hummels", 5), p("Höwedes", 4)),
            listOf(p("Kramer", 23, missing = true), p("Schweinst.", 7)),
            listOf(p("Müller", 13), p("Kroos", 18), p("Özil", 8)),
            listOf(p("Klose", 11))
        ),
        distractors = listOf("Khedira", "Schürrle", "Götze"),
        outfieldKit = XiKits.germanyWhite,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "wc_2010_spain",
        competitionBadge = "World Cup Final • 2010",
        matchTitle = "Netherlands 0–1 Spain",
        subtitle = "Guess the missing starter in Spain's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Casillas", 1)),
            listOf(p("Ramos", 15), p("Piqué", 3), p("Puyol", 5), p("Capdevila", 11, missing = true)),
            listOf(p("Busquets", 16), p("X. Alonso", 14)),
            listOf(p("Iniesta", 6), p("Xavi", 8), p("Pedro", 18)),
            listOf(p("Villa", 7))
        ),
        distractors = listOf("Alba", "Arbeloa", "Marchena"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "wc_2006_italy",
        competitionBadge = "World Cup Final • 2006",
        matchTitle = "Italy 1–1 France",
        subtitle = "Guess the missing starter in Italy's 4-4-1-1 XI",
        rows = listOf(
            listOf(p("Buffon", 1)),
            listOf(p("Zambrotta", 19), p("Cannavaro", 5), p("Materazzi", 23), p("Grosso", 3)),
            listOf(p("Camoranesi", 16), p("Gattuso", 8), p("Pirlo", 21), p("Perrotta", 20, missing = true)),
            listOf(p("Totti", 10)),
            listOf(p("Toni", 9))
        ),
        distractors = listOf("De Rossi", "Del Piero", "Gilardino"),
        outfieldKit = XiKits.italyAzzurri,
        goalkeeperKit = XiKits.gkAmber
    ),

    MissingXiEntry(
        id = "euro_2024_spain",
        competitionBadge = "Euro Final • 2024",
        matchTitle = "Spain 2–1 England",
        subtitle = "Guess the missing starter in Spain's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Simón", 23)),
            listOf(p("Carvajal", 2), p("Le Normand", 3, missing = true), p("Laporte", 14), p("Cucurella", 24)),
            listOf(p("Rodri", 16), p("Fabián", 8)),
            listOf(p("Yamal", 19), p("Olmo", 10), p("N. Williams", 17)),
            listOf(p("Morata", 7))
        ),
        distractors = listOf("Nacho", "Vivian", "Pau Torres"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_2020_italy",
        competitionBadge = "Euro Final • 2020",
        matchTitle = "Italy 1–1 England",
        subtitle = "Guess the missing starter in Italy's 4-3-3 XI",
        rows = listOf(
            listOf(p("Donnarumma", 21)),
            listOf(p("Di Lorenzo", 2), p("Bonucci", 19), p("Chiellini", 3), p("Emerson", 13, missing = true)),
            listOf(p("Barella", 18), p("Jorginho", 8), p("Verratti", 6)),
            listOf(p("Chiesa", 14), p("Immobile", 17), p("Insigne", 10))
        ),
        distractors = listOf("Spinazzola", "Florenzi", "Bastoni"),
        outfieldKit = XiKits.italyAzzurri,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_2016_portugal",
        competitionBadge = "Euro Final • 2016",
        matchTitle = "Portugal 1–0 France",
        subtitle = "Guess the missing starter in Portugal's 4-1-3-2 XI",
        rows = listOf(
            listOf(p("Patrício", 1)),
            listOf(p("Cédric", 21), p("Pepe", 3), p("Fonte", 4), p("Guerreiro", 5)),
            listOf(p("William", 14)),
            listOf(p("R. Sanches", 16, missing = true), p("Adrien", 23), p("J. Mário", 10)),
            listOf(p("Nani", 17), p("Ronaldo", 7))
        ),
        distractors = listOf("Moutinho", "Quaresma", "André Gomes"),
        outfieldKit = XiKits.portugalRed,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "euro_2012_spain",
        competitionBadge = "Euro Final • 2012",
        matchTitle = "Spain 4–0 Italy",
        subtitle = "Guess the missing starter in Spain's 4-3-3 XI",
        rows = listOf(
            listOf(p("Casillas", 1)),
            listOf(p("Arbeloa", 17, missing = true), p("Piqué", 3), p("Ramos", 15), p("Alba", 18)),
            listOf(p("Xavi", 8), p("Busquets", 16), p("X. Alonso", 14)),
            listOf(p("Silva", 21), p("Fàbregas", 10), p("Iniesta", 6))
        ),
        distractors = listOf("Juanfran", "Albiol", "Puyol"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "euro_2008_spain",
        competitionBadge = "Euro Final • 2008",
        matchTitle = "Germany 0–1 Spain",
        subtitle = "Guess the missing starter in Spain's 4-1-4-1 XI",
        rows = listOf(
            listOf(p("Casillas", 1)),
            listOf(p("Ramos", 15), p("Marchena", 4), p("Puyol", 5), p("Capdevila", 11)),
            listOf(p("Senna", 19, missing = true)),
            listOf(p("Iniesta", 6), p("Xavi", 8), p("Fàbregas", 10), p("Silva", 21)),
            listOf(p("Torres", 9))
        ),
        distractors = listOf("Xabi Alonso", "Busquets", "Cazorla"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkYellow
    ),

    MissingXiEntry(
        id = "copa_2024_argentina",
        competitionBadge = "Copa América Final • 2024",
        matchTitle = "Argentina 1–0 Colombia",
        subtitle = "Guess the missing starter in Argentina's 4-4-2 XI",
        rows = listOf(
            listOf(p("E. Martínez", 23)),
            listOf(p("Montiel", 4, missing = true), p("Romero", 13), p("Li. Martínez", 25), p("Tagliafico", 3)),
            listOf(p("Di María", 11), p("De Paul", 7), p("Enzo", 24), p("Mac Allister", 20)),
            listOf(p("Messi", 10), p("Álvarez", 9))
        ),
        distractors = listOf("Molina", "Otamendi", "Acuña"),
        outfieldKit = XiKits.argentinaStripes,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "copa_2021_argentina",
        competitionBadge = "Copa América Final • 2021",
        matchTitle = "Argentina 1–0 Brazil",
        subtitle = "Guess the missing starter in Argentina's 4-4-2 XI",
        rows = listOf(
            listOf(p("E. Martínez", 23)),
            listOf(p("Montiel", 4), p("Romero", 13), p("Otamendi", 19), p("Acuña", 8)),
            listOf(p("Di María", 11), p("De Paul", 7), p("Paredes", 5), p("Lo Celso", 20, missing = true)),
            listOf(p("Messi", 10), p("Lautaro", 22))
        ),
        distractors = listOf("G. Rodríguez", "Papu Gómez", "Mac Allister"),
        outfieldKit = XiKits.argentinaStripes,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "copa_2019_brazil",
        competitionBadge = "Copa América Final • 2019",
        matchTitle = "Brazil 3–1 Peru",
        subtitle = "Guess the missing starter in Brazil's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Alisson", 1)),
            listOf(p("Alves", 13), p("Marquinhos", 4), p("T. Silva", 2), p("A. Sandro", 12)),
            listOf(p("Arthur", 8), p("Casemiro", 5)),
            listOf(p("G. Jesus", 9), p("Coutinho", 11), p("Everton", 19, missing = true)),
            listOf(p("Firmino", 20))
        ),
        distractors = listOf("Richarlison", "Willian", "Neres"),
        outfieldKit = XiKits.brazilYellow,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "copa_2016_chile",
        competitionBadge = "Copa América Final • 2016",
        matchTitle = "Argentina 0–0 Chile",
        subtitle = "Guess the missing starter in Chile's 4-3-3 XI",
        rows = listOf(
            listOf(p("Bravo", 1)),
            listOf(p("Isla", 4), p("Medel", 17), p("Jara", 18), p("Beausejour", 15)),
            listOf(p("Aránguiz", 20, missing = true), p("Díaz", 21), p("Vidal", 8)),
            listOf(p("Fuenzalida", 6), p("Vargas", 11), p("Sánchez", 7))
        ),
        distractors = listOf("Valdivia", "P. Hernández", "Pulgar"),
        outfieldKit = XiKits.chileRed,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "copa_2015_chile",
        competitionBadge = "Copa América Final • 2015",
        matchTitle = "Chile 0–0 Argentina",
        subtitle = "Guess the missing starter in Chile's 4-3-1-2 XI",
        rows = listOf(
            listOf(p("Bravo", 1)),
            listOf(p("Isla", 4), p("F. Silva", 5), p("Medel", 17), p("Beausejour", 15)),
            listOf(p("Aránguiz", 20), p("Díaz", 21), p("Vidal", 8)),
            listOf(p("Valdivia", 10, missing = true)),
            listOf(p("Sánchez", 7), p("Vargas", 11))
        ),
        distractors = listOf("M. Fernández", "Pizarro", "Pinilla"),
        outfieldKit = XiKits.chileRed,
        goalkeeperKit = XiKits.gkBlack
    ),

    MissingXiEntry(
        id = "ucl_sf_2019_liverpool",
        competitionBadge = "UCL Semi-Final • 2018–19",
        matchTitle = "Liverpool 4–0 FC Barcelona",
        subtitle = "Guess the missing starter in Liverpool's 4-3-3 XI",
        rows = listOf(
            listOf(p("Alisson", 13)),
            listOf(p("Trent", 66), p("Matip", 32), p("Van Dijk", 4), p("Robertson", 26)),
            listOf(p("Henderson", 14), p("Fabinho", 3), p("Milner", 7)),
            listOf(p("Shaqiri", 23), p("Origi", 27, missing = true), p("Mané", 10))
        ),
        distractors = listOf("Firmino", "Sturridge", "Salah"),
        outfieldKit = XiKits.liverpoolRed,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_sf_2019_spurs",
        competitionBadge = "UCL Semi-Final • 2018–19",
        matchTitle = "Ajax 2–3 Tottenham",
        subtitle = "Guess the missing starter in Tottenham's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Lloris", 1)),
            listOf(p("Trippier", 2), p("Alderweir.", 4), p("Vertonghen", 5), p("Rose", 3)),
            listOf(p("Sissoko", 17), p("Wanyama", 12)),
            listOf(p("Eriksen", 23), p("Dele Alli", 20), p("L. Moura", 27, missing = true)),
            listOf(p("Son", 7))
        ),
        distractors = listOf("Kane", "Llorente", "Lamela"),
        outfieldKit = XiKits.tottenhamWhite,
        goalkeeperKit = XiKits.gkYellow
    ),

    MissingXiEntry(
        id = "wc_sf_2014_germany",
        competitionBadge = "World Cup SF • 2014",
        matchTitle = "Brazil 1–7 Germany",
        subtitle = "Guess the missing starter in Germany's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Neuer", 1)),
            listOf(p("Lahm", 16), p("Boateng", 20), p("Hummels", 5), p("Höwedes", 4)),
            listOf(p("Khedira", 6, missing = true), p("Schweinst.", 7)),
            listOf(p("Müller", 13), p("Kroos", 18), p("Özil", 8)),
            listOf(p("Klose", 11))
        ),
        distractors = listOf("Kramer", "Götze", "Schürrle"),
        outfieldKit = XiKits.germanyWhite,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "wc_sf_2018_croatia",
        competitionBadge = "World Cup SF • 2018",
        matchTitle = "Croatia 2–1 England",
        subtitle = "Guess the missing starter in Croatia's 4-3-3 XI",
        rows = listOf(
            listOf(p("Subašić", 23)),
            listOf(p("Vrsaljko", 2), p("Lovren", 6), p("Vida", 21), p("Strinić", 3)),
            listOf(p("Modrić", 10), p("Brozović", 11, missing = true), p("Rakitić", 7)),
            listOf(p("Rebić", 18), p("Mandžukić", 17), p("Perišić", 4))
        ),
        distractors = listOf("Kovačić", "Badelj", "Kramarić"),
        outfieldKit = XiKits.croatiaCheckers,
        goalkeeperKit = XiKits.gkBlack
    ),

    MissingXiEntry(
        id = "euro_sf_2024_spain",
        competitionBadge = "Euro Semi-Final • 2024",
        matchTitle = "Spain 2–1 France",
        subtitle = "Guess the missing starter in Spain's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Simón", 23)),
            listOf(p("J. Navas", 22, missing = true), p("Nacho", 4), p("Laporte", 14), p("Cucurella", 24)),
            listOf(p("Rodri", 16), p("Fabián", 8)),
            listOf(p("Yamal", 19), p("Olmo", 10), p("N. Williams", 17)),
            listOf(p("Morata", 7))
        ),
        distractors = listOf("Carvajal", "Porro", "Grimaldo"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_sf_2020_england",
        competitionBadge = "Euro Semi-Final • 2020",
        matchTitle = "England 2–1 Denmark",
        subtitle = "Guess the missing starter in England's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Pickford", 1)),
            listOf(p("Walker", 2), p("Stones", 5), p("Maguire", 6), p("Shaw", 3)),
            listOf(p("Phillips", 14, missing = true), p("Rice", 4)),
            listOf(p("Saka", 25), p("Mount", 19), p("Sterling", 10)),
            listOf(p("Kane", 9))
        ),
        distractors = listOf("Henderson", "Bellingham", "Foden"),
        outfieldKit = XiKits.englandWhite,
        goalkeeperKit = XiKits.gkGreen
    ),

    MissingXiEntry(
        id = "copa_sf_2024_colombia",
        competitionBadge = "Copa América SF • 2024",
        matchTitle = "Uruguay 0–1 Colombia",
        subtitle = "Guess the missing starter in Colombia's 4-3-3 XI",
        rows = listOf(
            listOf(p("Vargas", 12)),
            listOf(p("Muñoz", 21), p("D. Sánchez", 23), p("Cuesta", 2), p("Mojica", 17)),
            listOf(p("Ríos", 6), p("Lerma", 16, missing = true), p("Arias", 11)),
            listOf(p("James", 10), p("Córdoba", 24), p("L. Díaz", 7))
        ),
        distractors = listOf("Uribe", "Castaño", "Quintero"),
        outfieldKit = XiKits.colombiaYellow,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "copa_sf_2019_brazil",
        competitionBadge = "Copa América SF • 2019",
        matchTitle = "Brazil 2–0 Argentina",
        subtitle = "Guess the missing starter in Brazil's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Alisson", 1)),
            listOf(p("Alves", 13), p("Marquinhos", 4), p("T. Silva", 2), p("A. Sandro", 12)),
            listOf(p("Arthur", 8, missing = true), p("Casemiro", 5)),
            listOf(p("G. Jesus", 9), p("Coutinho", 11), p("Everton", 19)),
            listOf(p("Firmino", 20))
        ),
        distractors = listOf("Allan", "Fernandinho", "Paquetá", "Fabinho", "Willian"),
        outfieldKit = XiKits.brazilYellow,
        goalkeeperKit = XiKits.gkBlack
    ),

    // =========================================================================
    // 8 ADDITIONAL CHAMPIONS LEAGUE FINALS
    // =========================================================================
    MissingXiEntry(
        id = "ucl_2016_madrid",
        competitionBadge = "UCL Final • 2015–16",
        matchTitle = "Real Madrid 1–1 Atlético Madrid",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-3 XI",
        rows = listOf(
            listOf(p("Navas", 1)),
            listOf(p("Carvajal", 15), p("Pepe", 3), p("Ramos", 4), p("Marcelo", 12)),
            listOf(p("Modrić", 19), p("Casemiro", 14, missing = true), p("Kroos", 8)),
            listOf(p("Bale", 11), p("Benzema", 9), p("Ronaldo", 7))
        ),
        distractors = listOf("Isco", "James", "Kovačić", "Vázquez", "Danilo"),
        outfieldKit = XiKits.realMadridWhiteBlack,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2009_barcelona",
        competitionBadge = "UCL Final • 2008–09",
        matchTitle = "FC Barcelona 2–0 Man United",
        subtitle = "Guess the missing starter in Barcelona's 4-3-3 XI",
        rows = listOf(
            listOf(p("Valdés", 1)),
            listOf(p("Puyol", 5), p("Touré", 24, missing = true), p("Piqué", 3), p("Sylvinho", 16)),
            listOf(p("Xavi", 6), p("Busquets", 28), p("Iniesta", 8)),
            listOf(p("Messi", 10), p("Eto'o", 9), p("Henry", 14))
        ),
        distractors = listOf("Márquez", "Abidal", "Keita", "Cáceres", "Alves"),
        outfieldKit = XiKits.barcelonaStripes,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2008_manutd",
        competitionBadge = "UCL Final • 2007–08",
        matchTitle = "Man United 1–1 Chelsea",
        subtitle = "Guess the missing starter in Man United's 4-4-2 XI",
        rows = listOf(
            listOf(p("Van der Sar", 1)),
            listOf(p("Brown", 6), p("Ferdinand", 5), p("Vidić", 15), p("Evra", 3)),
            listOf(p("Hargreaves", 4, missing = true), p("Scholes", 18), p("Carrick", 16), p("Ronaldo", 7)),
            listOf(p("Rooney", 10), p("Tevez", 32))
        ),
        distractors = listOf("Giggs", "Nani", "Anderson", "Park", "Fletcher"),
        outfieldKit = XiKits.manUtdRed,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_2007_milan",
        competitionBadge = "UCL Final • 2006–07",
        matchTitle = "AC Milan 2–1 Liverpool",
        subtitle = "Guess the missing starter in AC Milan's 4-3-2-1 XI",
        rows = listOf(
            listOf(p("Dida", 1)),
            listOf(p("Oddo", 44), p("Nesta", 13), p("Maldini", 3), p("Jankulovski", 18)),
            listOf(p("Gattuso", 8), p("Pirlo", 21), p("Ambrosini", 23, missing = true)),
            listOf(p("Seedorf", 10), p("Kaká", 22)),
            listOf(p("Inzaghi", 9))
        ),
        distractors = listOf("Brocchi", "Gourcuff", "Kaladze", "Cafu", "Gilardino"),
        outfieldKit = XiKits.acMilanStripes,
        goalkeeperKit = XiKits.gkAmber
    ),
    MissingXiEntry(
        id = "ucl_2006_barcelona",
        competitionBadge = "UCL Final • 2005–06",
        matchTitle = "FC Barcelona 2–1 Arsenal",
        subtitle = "Guess the missing starter in Barcelona's 4-3-3 XI",
        rows = listOf(
            listOf(p("Valdés", 1)),
            listOf(p("Oleguer", 23), p("Márquez", 4), p("Puyol", 5), p("Van Bronck.", 12)),
            listOf(p("Edmílson", 15, missing = true), p("Deco", 20), p("Van Bommel", 17)),
            listOf(p("Giuly", 8), p("Eto'o", 9), p("Ronaldinho", 10))
        ),
        distractors = listOf("Iniesta", "Xavi", "Motta", "Larsson", "Belletti"),
        outfieldKit = XiKits.barcelonaStripes,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "ucl_2005_liverpool",
        competitionBadge = "UCL Final • 2004–05",
        matchTitle = "AC Milan 3–3 Liverpool",
        subtitle = "Guess the missing starter in Liverpool's 4-4-1-1 XI",
        rows = listOf(
            listOf(p("Dudek", 1)),
            listOf(p("Finnan", 3), p("Carragher", 23), p("Hyypiä", 4), p("Traoré", 21)),
            listOf(p("L. García", 10), p("Gerrard", 8), p("X. Alonso", 14), p("Riise", 6)),
            listOf(p("Kewell", 7, missing = true)),
            listOf(p("Baroš", 5))
        ),
        distractors = listOf("Šmicer", "Hamann", "Cissé", "Bišćan", "Warnock"),
        outfieldKit = XiKits.liverpoolRed,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_2023_inter",
        competitionBadge = "UCL Final • 2022–23",
        matchTitle = "Man City 1–0 Inter Milan",
        subtitle = "Guess the missing starter in Inter's 3-5-2 XI",
        rows = listOf(
            listOf(p("Onana", 24)),
            listOf(p("Darmian", 36), p("Acerbi", 15), p("Bastoni", 95)),
            listOf(p("Dumfries", 2), p("Barella", 23), p("Brozović", 77), p("Çalhanoğlu", 20), p("Dimarco", 32)),
            listOf(p("Džeko", 9, missing = true), p("Lautaro", 10))
        ),
        distractors = listOf("Lukaku", "Correa", "Mkhitaryan", "Gosens", "Škriniar"),
        outfieldKit = XiKits.interStripes,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "ucl_2024_dortmund",
        competitionBadge = "UCL Final • 2023–24",
        matchTitle = "Borussia Dortmund 0–2 Real Madrid",
        subtitle = "Guess the missing starter in Dortmund's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Kobel", 1)),
            listOf(p("Ryerson", 26), p("Hummels", 15), p("Schlotterb.", 4), p("Maatsen", 22)),
            listOf(p("Can", 23), p("Sabitzer", 20, missing = true)),
            listOf(p("Sancho", 10), p("Brandt", 19), p("Adeyemi", 27)),
            listOf(p("Füllkrug", 14))
        ),
        distractors = listOf("Reus", "Malen", "Özcan", "Nmecha", "Haller"),
        outfieldKit = XiKits.dortmundYellow,
        goalkeeperKit = XiKits.gkPurple
    ),

    // =========================================================================
    // 10 ADDITIONAL CHAMPIONS LEAGUE SEMI-FINALS
    // =========================================================================
    MissingXiEntry(
        id = "ucl_sf_2025_inter",
        competitionBadge = "UCL Semi-Final • 2024–25",
        matchTitle = "Inter Milan 4–3 FC Barcelona",
        subtitle = "Guess the missing starter in Inter's 3-5-2 XI",
        rows = listOf(
            listOf(p("Sommer", 1)),
            listOf(p("Bisseck", 31), p("Acerbi", 15), p("Bastoni", 95)),
            listOf(p("Dumfries", 2), p("Barella", 23), p("Çalhanoğlu", 20), p("Mkhitaryan", 22, missing = true), p("Dimarco", 32)),
            listOf(p("Lautaro", 10), p("Thuram", 9))
        ),
        distractors = listOf("Frattesi", "Zieliński", "Asllani", "Darmian", "Taremi"),
        outfieldKit = XiKits.interStripes,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "ucl_sf_2024_madrid",
        competitionBadge = "UCL Semi-Final • 2023–24",
        matchTitle = "Real Madrid 2–1 Bayern Munich",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-1-2 XI",
        rows = listOf(
            listOf(p("Lunin", 13, missing = true)),
            listOf(p("Carvajal", 2), p("Rüdiger", 22), p("Nacho", 6), p("Mendy", 23)),
            listOf(p("Valverde", 15), p("Tchouaméni", 18), p("Kroos", 8)),
            listOf(p("Bellingham", 5)),
            listOf(p("Rodrygo", 11), p("Vinícius", 7))
        ),
        distractors = listOf("Courtois", "Kepa", "Navas", "Casillas", "Alisson"),
        outfieldKit = XiKits.realMadridWhiteGold,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_sf_2023_mancity",
        competitionBadge = "UCL Semi-Final • 2022–23",
        matchTitle = "Man City 4–0 Real Madrid",
        subtitle = "Guess the missing starter in Man City's 3-2-4-1 XI",
        rows = listOf(
            listOf(p("Ederson", 31)),
            listOf(p("Walker", 2), p("Dias", 3), p("Akanji", 25, missing = true)),
            listOf(p("Stones", 5), p("Rodri", 16)),
            listOf(p("Bernardo", 20), p("De Bruyne", 17), p("Gündoğan", 8), p("Grealish", 10)),
            listOf(p("Haaland", 9))
        ),
        distractors = listOf("Aké", "Laporte", "Cancelo", "Lewis", "Foden"),
        outfieldKit = XiKits.manCitySky,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_sf_2022_madrid",
        competitionBadge = "UCL Semi-Final • 2021–22",
        matchTitle = "Real Madrid 3–1 Man City",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-3 XI",
        rows = listOf(
            listOf(p("Courtois", 1)),
            listOf(p("Carvajal", 2), p("Militão", 3), p("Nacho", 6, missing = true), p("Mendy", 23)),
            listOf(p("Modrić", 10), p("Casemiro", 14), p("Kroos", 8)),
            listOf(p("Valverde", 15), p("Benzema", 9), p("Vinícius", 20))
        ),
        distractors = listOf("Alaba", "Vallejo", "Marcelo", "Camavinga", "Rodrygo"),
        outfieldKit = XiKits.realMadridWhiteOrange,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_sf_2021_chelsea",
        competitionBadge = "UCL Semi-Final • 2020–21",
        matchTitle = "Chelsea 2–0 Real Madrid",
        subtitle = "Guess the missing starter in Chelsea's 3-4-2-1 XI",
        rows = listOf(
            listOf(p("Mendy", 16)),
            listOf(p("Christensen", 4, missing = true), p("T. Silva", 6), p("Rüdiger", 2)),
            listOf(p("Azpilicueta", 28), p("Jorginho", 5), p("Kanté", 7), p("Chilwell", 21)),
            listOf(p("Mount", 19), p("Havertz", 29)),
            listOf(p("Werner", 11))
        ),
        distractors = listOf("Zouma", "James", "Alonso", "Pulisic", "Ziyech"),
        outfieldKit = XiKits.chelseaBlue,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "ucl_sf_2020_psg",
        competitionBadge = "UCL Semi-Final • 2019–20",
        matchTitle = "RB Leipzig 0–3 PSG",
        subtitle = "Guess the missing starter in PSG's 4-3-3 XI",
        rows = listOf(
            listOf(p("Rico", 16)),
            listOf(p("Kehrer", 4), p("T. Silva", 2), p("Kimpembe", 3), p("Bernat", 14)),
            listOf(p("Herrera", 21), p("Marquinhos", 5), p("Paredes", 8, missing = true)),
            listOf(p("Di María", 11), p("Mbappé", 7), p("Neymar", 10))
        ),
        distractors = listOf("Verratti", "Gueye", "Draxler", "Sarabia", "Icardi"),
        outfieldKit = XiKits.psgHechter,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "ucl_sf_2018_roma",
        competitionBadge = "UCL Semi-Final • 2017–18",
        matchTitle = "AS Roma 4–2 Liverpool",
        subtitle = "Guess the missing starter in Roma's 4-3-3 XI",
        rows = listOf(
            listOf(p("Alisson", 1)),
            listOf(p("Florenzi", 24), p("Manolas", 44), p("Fazio", 20), p("Kolarov", 11)),
            listOf(p("Pellegrini", 7), p("De Rossi", 16), p("Nainggolan", 4, missing = true)),
            listOf(p("Schick", 14), p("Džeko", 9), p("El Shaarawy", 92))
        ),
        distractors = listOf("Strootman", "Ünder", "Perotti", "Gonalons", "Juan Jesus"),
        outfieldKit = XiKits.romaBurgundy,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_sf_2017_monaco",
        competitionBadge = "UCL Semi-Final • 2016–17",
        matchTitle = "AS Monaco 0–2 Juventus",
        subtitle = "Guess the missing starter in Monaco's 4-4-2 XI",
        rows = listOf(
            listOf(p("Subašić", 1)),
            listOf(p("Dirar", 7), p("Glik", 25), p("Jemerson", 5), p("Sidibé", 19)),
            listOf(p("Bernardo", 10), p("Fabinho", 2), p("Bakayoko", 14, missing = true), p("Lemar", 27)),
            listOf(p("Falcao", 9), p("Mbappé", 29))
        ),
        distractors = listOf("Moutinho", "Mendy", "Germain", "Raggi", "Carrillo"),
        outfieldKit = XiKits.monacoSash,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "ucl_sf_2014_madrid",
        competitionBadge = "UCL Semi-Final • 2013–14",
        matchTitle = "Bayern Munich 0–4 Real Madrid",
        subtitle = "Guess the missing starter in Real Madrid's 4-3-3 XI",
        rows = listOf(
            listOf(p("Casillas", 1)),
            listOf(p("Carvajal", 15), p("Pepe", 3), p("Ramos", 4), p("Coentrão", 5)),
            listOf(p("Modrić", 19), p("X. Alonso", 14, missing = true), p("Di María", 22)),
            listOf(p("Bale", 11), p("Benzema", 9), p("Ronaldo", 7))
        ),
        distractors = listOf("Khedira", "Isco", "Illarramendi", "Casemiro", "Marcelo"),
        outfieldKit = XiKits.realMadridWhiteOrange,
        goalkeeperKit = XiKits.gkPurple
    ),
    MissingXiEntry(
        id = "ucl_sf_2013_dortmund",
        competitionBadge = "UCL Semi-Final • 2012–13",
        matchTitle = "Borussia Dortmund 4–1 Real Madrid",
        subtitle = "Guess the missing starter in Dortmund's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Weidenfeller", 1)),
            listOf(p("Piszczek", 26), p("Subotić", 4), p("Hummels", 15), p("Schmelzer", 29)),
            listOf(p("Bender", 6), p("Gündoğan", 8)),
            listOf(p("Błaszczyk.", 16, missing = true), p("Götze", 10), p("Reus", 11)),
            listOf(p("Lewandowski", 9))
        ),
        distractors = listOf("Großkreutz", "Kehl", "Şahin", "Schieber", "Santana"),
        outfieldKit = XiKits.dortmundYellow,
        goalkeeperKit = XiKits.gkBlack
    ),

    // =========================================================================
    // 10 ADDITIONAL EURO SEMI-FINALS
    // =========================================================================
    MissingXiEntry(
        id = "euro_sf_2024_england",
        competitionBadge = "Euro Semi-Final • 2024",
        matchTitle = "Netherlands 1–2 England",
        subtitle = "Guess the missing starter in England's 3-4-2-1 XI",
        rows = listOf(
            listOf(p("Pickford", 1)),
            listOf(p("Walker", 2), p("Stones", 5), p("Guéhi", 6)),
            listOf(p("Saka", 7), p("Mainoo", 26, missing = true), p("Rice", 4), p("Trippier", 12)),
            listOf(p("Foden", 11), p("Bellingham", 10)),
            listOf(p("Kane", 9))
        ),
        distractors = listOf("Gallagher", "Trent", "Palmer", "Watkins", "Eze"),
        outfieldKit = XiKits.englandWhite,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "euro_sf_2024_netherlands",
        competitionBadge = "Euro Semi-Final • 2024",
        matchTitle = "Netherlands 1–2 England",
        subtitle = "Guess the missing starter in Netherlands' 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Verbruggen", 1)),
            listOf(p("Dumfries", 22), p("De Vrij", 6), p("Van Dijk", 4), p("Aké", 5)),
            listOf(p("Schouten", 24, missing = true), p("Reijnders", 14)),
            listOf(p("Malen", 18), p("Simons", 7), p("Gakpo", 11)),
            listOf(p("Depay", 10))
        ),
        distractors = listOf("Veerman", "Gravenberch", "Wijnaldum", "Weghorst", "Frimpong"),
        outfieldKit = XiKits.netherlandsOrange,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "euro_sf_2024_france",
        competitionBadge = "Euro Semi-Final • 2024",
        matchTitle = "Spain 2–1 France",
        subtitle = "Guess the missing starter in France's 4-3-3 XI",
        rows = listOf(
            listOf(p("Maignan", 16)),
            listOf(p("Koundé", 5), p("Upamecano", 4), p("Saliba", 17), p("T. Hernández", 22)),
            listOf(p("Kanté", 13), p("Tchouaméni", 8), p("Rabiot", 14, missing = true)),
            listOf(p("Dembélé", 11), p("Kolo Muani", 12), p("Mbappé", 10))
        ),
        distractors = listOf("Camavinga", "Griezmann", "Barcola", "Thuram", "Fofana"),
        outfieldKit = XiKits.franceNavy,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_sf_2020_italy",
        competitionBadge = "Euro Semi-Final • 2020",
        matchTitle = "Italy 1–1 Spain",
        subtitle = "Guess the missing starter in Italy's 4-3-3 XI",
        rows = listOf(
            listOf(p("Donnarumma", 21)),
            listOf(p("Di Lorenzo", 2), p("Bonucci", 19), p("Chiellini", 3), p("Emerson", 13)),
            listOf(p("Barella", 18), p("Jorginho", 8), p("Verratti", 6)),
            listOf(p("Chiesa", 14), p("Immobile", 17, missing = true), p("Insigne", 10))
        ),
        distractors = listOf("Belotti", "Berardi", "Bernardeschi", "Raspadori", "Locatelli"),
        outfieldKit = XiKits.italyAzzurri,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_sf_2020_spain",
        competitionBadge = "Euro Semi-Final • 2020",
        matchTitle = "Italy 1–1 Spain",
        subtitle = "Guess the missing starter in Spain's 4-3-3 XI",
        rows = listOf(
            listOf(p("Simón", 23)),
            listOf(p("Azpilicueta", 2), p("E. García", 12), p("Laporte", 24), p("Alba", 18)),
            listOf(p("Koke", 8), p("Busquets", 5), p("Pedri", 26)),
            listOf(p("Ferran", 11), p("Olmo", 19), p("Oyarzabal", 21, missing = true))
        ),
        distractors = listOf("Morata", "G. Moreno", "Sarabia", "Thiago", "Rodri"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "euro_sf_2016_portugal",
        competitionBadge = "Euro Semi-Final • 2016",
        matchTitle = "Portugal 2–0 Wales",
        subtitle = "Guess the missing starter in Portugal's 4-1-3-2 XI",
        rows = listOf(
            listOf(p("Patrício", 1)),
            listOf(p("Cédric", 21), p("B. Alves", 2, missing = true), p("Fonte", 4), p("Guerreiro", 5)),
            listOf(p("Danilo", 13)),
            listOf(p("R. Sanches", 16), p("Adrien", 23), p("J. Mário", 10)),
            listOf(p("Nani", 17), p("Ronaldo", 7))
        ),
        distractors = listOf("Pepe", "Carvalho", "Moutinho", "Quaresma", "Éder"),
        outfieldKit = XiKits.portugalRed,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "euro_sf_2016_france",
        competitionBadge = "Euro Semi-Final • 2016",
        matchTitle = "Germany 0–2 France",
        subtitle = "Guess the missing starter in France's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Lloris", 1)),
            listOf(p("Sagna", 19), p("Koscielny", 21), p("Umtiti", 22, missing = true), p("Evra", 3)),
            listOf(p("Pogba", 15), p("Matuidi", 14)),
            listOf(p("Sissoko", 18), p("Griezmann", 7), p("Payet", 8)),
            listOf(p("Giroud", 9))
        ),
        distractors = listOf("Rami", "Mangala", "Kanté", "Cabaye", "Coman"),
        outfieldKit = XiKits.franceNavy,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_sf_2012_italy",
        competitionBadge = "Euro Semi-Final • 2012",
        matchTitle = "Germany 1–2 Italy",
        subtitle = "Guess the missing starter in Italy's 4-3-1-2 XI",
        rows = listOf(
            listOf(p("Buffon", 1)),
            listOf(p("Balzaretti", 6), p("Barzagli", 15), p("Bonucci", 19), p("Chiellini", 3)),
            listOf(p("Marchisio", 8), p("Pirlo", 21), p("De Rossi", 16)),
            listOf(p("Montolivo", 18, missing = true)),
            listOf(p("Balotelli", 9), p("Cassano", 10))
        ),
        distractors = listOf("T. Motta", "Diamanti", "Di Natale", "Nocerino", "Abate"),
        outfieldKit = XiKits.italyAzzurri,
        goalkeeperKit = XiKits.gkAmber
    ),
    MissingXiEntry(
        id = "euro_sf_2012_spain",
        competitionBadge = "Euro Semi-Final • 2012",
        matchTitle = "Portugal 0–0 Spain",
        subtitle = "Guess the missing starter in Spain's 4-3-3 XI",
        rows = listOf(
            listOf(p("Casillas", 1)),
            listOf(p("Arbeloa", 17), p("Piqué", 3), p("Ramos", 15), p("Alba", 18)),
            listOf(p("Xavi", 8), p("Busquets", 16), p("X. Alonso", 14)),
            listOf(p("Silva", 21), p("Negredo", 11, missing = true), p("Iniesta", 6))
        ),
        distractors = listOf("Torres", "Fàbregas", "Pedro", "Mata", "Llorente"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "euro_sf_2008_germany",
        competitionBadge = "Euro Semi-Final • 2008",
        matchTitle = "Germany 3–2 Turkey",
        subtitle = "Guess the missing starter in Germany's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Lehmann", 1)),
            listOf(p("Friedrich", 3), p("Mertesacker", 17), p("Metzelder", 21), p("Lahm", 16)),
            listOf(p("Rolfes", 6, missing = true), p("Hitzlsperger", 15)),
            listOf(p("Schweinst.", 7), p("Ballack", 13), p("Podolski", 20)),
            listOf(p("Klose", 11))
        ),
        distractors = listOf("Frings", "Borowski", "Gómez", "Jansen", "Kurányi"),
        outfieldKit = XiKits.germanyWhite,
        goalkeeperKit = XiKits.gkGreen
    ),

    // =========================================================================
    // 2 EURO QUARTER-FINALS
    // =========================================================================
    MissingXiEntry(
        id = "euro_qf_2024_spain",
        competitionBadge = "Euro Quarter-Final • 2024",
        matchTitle = "Spain 2–1 Germany",
        subtitle = "Guess the missing starter in Spain's 4-2-3-1 XI",
        rows = listOf(
            listOf(p("Simón", 23)),
            listOf(p("Carvajal", 2), p("Le Normand", 3), p("Laporte", 14), p("Cucurella", 24)),
            listOf(p("Rodri", 16), p("Fabián", 8)),
            listOf(p("Yamal", 19), p("Pedri", 20, missing = true), p("N. Williams", 17)),
            listOf(p("Morata", 7))
        ),
        distractors = listOf("Olmo", "Merino", "Oyarzabal", "Ferran", "Zubimendi"),
        outfieldKit = XiKits.spainRed,
        goalkeeperKit = XiKits.gkYellow
    ),
    MissingXiEntry(
        id = "euro_qf_2024_england",
        competitionBadge = "Euro Quarter-Final • 2024",
        matchTitle = "England 1–1 Switzerland",
        subtitle = "Guess the missing starter in England's 3-4-2-1 XI",
        rows = listOf(
            listOf(p("Pickford", 1)),
            listOf(p("Walker", 2), p("Stones", 5), p("Konsa", 14, missing = true)),
            listOf(p("Saka", 7), p("Mainoo", 26), p("Rice", 4), p("Trippier", 12)),
            listOf(p("Bellingham", 10), p("Foden", 11)),
            listOf(p("Kane", 9))
        ),
        distractors = listOf("Guéhi", "Shaw", "Dunk", "Gomez", "Trent"),
        outfieldKit = XiKits.englandWhite,
        goalkeeperKit = XiKits.gkGreen
    ),

    // =========================================================================
    // 3 ADDITIONAL COPA AMÉRICA FINALS
    // =========================================================================
    MissingXiEntry(
        id = "copa_2011_uruguay",
        competitionBadge = "Copa América Final • 2011",
        matchTitle = "Uruguay 3–0 Paraguay",
        subtitle = "Guess the missing starter in Uruguay's 4-4-2 XI",
        rows = listOf(
            listOf(p("Muslera", 1)),
            listOf(p("M. Pereira", 16), p("Lugano", 2), p("Coates", 19), p("Cáceres", 22)),
            listOf(p("Á. González", 20), p("D. Pérez", 15), p("Arévalo", 17, missing = true), p("Á. Pereira", 11)),
            listOf(p("Forlán", 10), p("Suárez", 9))
        ),
        distractors = listOf("Cavani", "Godín", "Gargano", "Lodeiro", "Eguren"),
        outfieldKit = XiKits.uruguaySky,
        goalkeeperKit = XiKits.gkBlack
    ),
    MissingXiEntry(
        id = "copa_2007_brazil",
        competitionBadge = "Copa América Final • 2007",
        matchTitle = "Brazil 3–0 Argentina",
        subtitle = "Guess the missing starter in Brazil's 4-4-2 XI",
        rows = listOf(
            listOf(p("Doni", 12)),
            listOf(p("Maicon", 2), p("Alex", 3), p("Juan", 4), p("Gilberto", 6)),
            listOf(p("Mineiro", 5), p("Josué", 17), p("Elano", 7), p("Baptista", 19, missing = true)),
            listOf(p("Robinho", 11), p("V. Love", 9))
        ),
        distractors = listOf("Diego", "Alves", "G. Silva", "Anderson", "Fred"),
        outfieldKit = XiKits.brazilYellow,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "copa_2004_brazil",
        competitionBadge = "Copa América Final • 2004",
        matchTitle = "Argentina 2–2 Brazil",
        subtitle = "Guess the missing starter in Brazil's 4-4-2 XI",
        rows = listOf(
            listOf(p("J. César", 1)),
            listOf(p("Maicon", 13), p("Luisão", 3), p("Juan", 4), p("G. Nery", 6)),
            listOf(p("Kleberson", 8), p("Renato", 5), p("Edu", 11), p("Alex", 10, missing = true)),
            listOf(p("L. Fabiano", 9), p("Adriano", 7))
        ),
        distractors = listOf("Diego", "Dudu", "Felipe", "Cris", "Ricardo Ol."),
        outfieldKit = XiKits.brazilYellow,
        goalkeeperKit = XiKits.gkAmber
    ),

    // =========================================================================
    // 2 ADDITIONAL COPA AMÉRICA SEMI-FINALS
    // =========================================================================
    MissingXiEntry(
        id = "copa_sf_2024_argentina",
        competitionBadge = "Copa América SF • 2024",
        matchTitle = "Argentina 2–0 Canada",
        subtitle = "Guess the missing starter in Argentina's 4-4-2 XI",
        rows = listOf(
            listOf(p("E. Martínez", 23)),
            listOf(p("Montiel", 4), p("Romero", 13), p("Li. Martínez", 25), p("Tagliafico", 3)),
            listOf(p("Di María", 11), p("De Paul", 7), p("Enzo", 24), p("Mac Allister", 20)),
            listOf(p("Messi", 10), p("Álvarez", 9, missing = true))
        ),
        distractors = listOf("Lautaro", "N. González", "Garnacho", "Paredes", "Lo Celso"),
        outfieldKit = XiKits.argentinaStripes,
        goalkeeperKit = XiKits.gkGreen
    ),
    MissingXiEntry(
        id = "copa_sf_2021_argentina",
        competitionBadge = "Copa América SF • 2021",
        matchTitle = "Argentina 1–1 Colombia",
        subtitle = "Guess the missing starter in Argentina's 4-3-3 XI",
        rows = listOf(
            listOf(p("E. Martínez", 23)),
            listOf(p("Molina", 26), p("Pezzella", 6, missing = true), p("Otamendi", 19), p("Tagliafico", 3)),
            listOf(p("De Paul", 7), p("G. Rodríguez", 18), p("Lo Celso", 20)),
            listOf(p("Messi", 10), p("Lautaro", 22), p("N. González", 15))
        ),
        distractors = listOf("Romero", "Li. Martínez", "Montiel", "Acuña", "Paredes"),
        outfieldKit = XiKits.argentinaStripes,
        goalkeeperKit = XiKits.gkGreen
    )
)

private val allXiPlayerNamePool: List<String> by lazy {
    missingXiEntries
        .flatMap { entry -> entry.rows.flatten().map { it.shortName } + entry.distractors }
        .distinct()
}

private fun MissingXiEntry.toQuestion(random: Random): MissingXiQuestion {
    val allStarters = rows.flatten()
    val missingPlayer = allStarters.first { it.isMissing }
    val starterNamesLower = allStarters.map { it.shortName.lowercase() }.toSet()

    val curatedCandidates = distractors
        .filter { it.lowercase() !in starterNamesLower }
        .distinctBy { it.lowercase() }
        .shuffled(random)

    val extraPoolCandidates = allXiPlayerNamePool
        .filter { name ->
            val lower = name.lowercase()
            lower !in starterNamesLower && curatedCandidates.none { it.equals(name, ignoreCase = true) }
        }
        .shuffled(random)

    // Combine curated plausible teammates/rivals with random non-starters from the pool so
    // wrong options are genuinely randomized across sessions instead of always the same 3.
    val candidatePool = if (curatedCandidates.size >= 5) {
        (curatedCandidates + extraPoolCandidates.take(2)).distinctBy { it.lowercase() }
    } else {
        (curatedCandidates + extraPoolCandidates.take(4)).distinctBy { it.lowercase() }
    }

    val chosenDistractors = candidatePool.shuffled(random).take(3)
    val options = (chosenDistractors + missingPlayer.shortName).shuffled(random)

    return MissingXiQuestion(
        id = id,
        competitionBadge = competitionBadge,
        matchTitle = matchTitle,
        subtitle = subtitle,
        rows = rows,
        missingPlayerName = missingPlayer.shortName,
        missingPlayerNumber = missingPlayer.number,
        options = options,
        outfieldKit = outfieldKit,
        goalkeeperKit = goalkeeperKit
    )
}

fun generateMissingXiQuestions(
    random: Random = Random(System.nanoTime())
): List<MissingXiQuestion> = missingXiEntries.map { it.toQuestion(random) }

fun generateMissingXiRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<MissingXiQuestion> =
    missingXiEntries
        .shuffled(random)
        .take(count)
        .map { it.toQuestion(random) }

val missingXiQuestions: List<MissingXiQuestion>
    get() = generateMissingXiQuestions()
