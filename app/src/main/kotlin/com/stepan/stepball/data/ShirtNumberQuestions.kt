package com.stepan.stepball.data

import com.stepan.stepball.model.JerseyPattern
import com.stepan.stepball.model.JerseyStyle
import com.stepan.stepball.model.ShirtNumberQuestion
import kotlin.random.Random

private data class ShirtNumberEntry(
    val id: String,
    val playerShortName: String,
    val jerseyNameplate: String,
    val club: String,
    val season: String,
    val correctNumber: Int,
    val jerseyStyle: JerseyStyle,
    val plausibleDistractors: List<Int> = emptyList()
)

private object HomeKits {
    val barcelona = JerseyStyle(0xFF004D98, 0xFFA50044, 0xFFEDBB00, 0xFFFFD700, JerseyPattern.VERTICAL_STRIPES)
    val barcelonaHalved = JerseyStyle(0xFF004D98, 0xFFA50044, 0xFFEDBB00, 0xFFFFD700, JerseyPattern.HALVED)
    val realMadrid = JerseyStyle(0xFFF7F7F7, 0xFFE5E5E5, 0xFFD4AF37, 0xFF1F1B1A, JerseyPattern.SOLID)
    val realMadridBlackTrim = JerseyStyle(0xFFF7F7F7, 0xFFE5E5E5, 0xFF1A1A1A, 0xFF1A1A1A, JerseyPattern.SOLID)
    val realMadridBlueTrim = JerseyStyle(0xFFF7F7F7, 0xFFE5E5E5, 0xFF1B4596, 0xFF1B4596, JerseyPattern.SOLID)
    val realMadridOrangeTrim = JerseyStyle(0xFFF7F7F7, 0xFFE5E5E5, 0xFFF26522, 0xFF1F1B1A, JerseyPattern.SOLID)
    val realMadridPurple = JerseyStyle(0xFFF7F7F7, 0xFFE5E5E5, 0xFF5D3A9B, 0xFF1F1B1A, JerseyPattern.SOLID)
    val atletico = JerseyStyle(0xFFCB3524, 0xFFFFFFFF, 0xFF1C355E, 0xFF1C355E, JerseyPattern.VERTICAL_STRIPES)
    val sevilla = JerseyStyle(0xFFFFFFFF, 0xFFEBEBEB, 0xFFD91E2A, 0xFFD91E2A, JerseyPattern.SOLID)
    val valencia = JerseyStyle(0xFFFFFFFF, 0xFFEBEBEB, 0xFF1A1A1A, 0xFF1A1A1A, JerseyPattern.SOLID)
    val athletic = JerseyStyle(0xFFEE2523, 0xFFFFFFFF, 0xFF1A1A1A, 0xFF1A1A1A, JerseyPattern.VERTICAL_STRIPES)

    val manUtd = JerseyStyle(0xFFDA291C, 0xFFDA291C, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val manCity = JerseyStyle(0xFF6CABDD, 0xFF6CABDD, 0xFF1C2C5B, 0xFFFFFFFF, JerseyPattern.SOLID)
    val liverpool = JerseyStyle(0xFFC8102E, 0xFFC8102E, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val arsenal = JerseyStyle(0xFFEF0107, 0xFFFFFFFF, 0xFF063672, 0xFFFFFFFF, JerseyPattern.RAGLAN_SLEEVES)
    val chelsea = JerseyStyle(0xFF034694, 0xFF034694, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val tottenham = JerseyStyle(0xFFFFFFFF, 0xFFEBEBEB, 0xFF132257, 0xFF132257, JerseyPattern.SOLID)
    val everton = JerseyStyle(0xFF003399, 0xFF003399, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val newcastle = JerseyStyle(0xFF111111, 0xFFFFFFFF, 0xFF111111, 0xFFD4AF37, JerseyPattern.VERTICAL_STRIPES)
    val leicester = JerseyStyle(0xFF003090, 0xFF003090, 0xFFFDBE11, 0xFFFFFFFF, JerseyPattern.SOLID)
    val westHam = JerseyStyle(0xFF7A263A, 0xFF1BB1E7, 0xFFF3D459, 0xFFFFFFFF, JerseyPattern.RAGLAN_SLEEVES)
    val birmingham = JerseyStyle(0xFF0033A0, 0xFF0033A0, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val astonVilla = JerseyStyle(0xFF670E36, 0xFF95BFE5, 0xFFFEE505, 0xFFFFFFFF, JerseyPattern.RAGLAN_SLEEVES)

    val juventus = JerseyStyle(0xFF111111, 0xFFFFFFFF, 0xFFD4AF37, 0xFFD4AF37, JerseyPattern.VERTICAL_STRIPES)
    val buffonGk0203 = JerseyStyle(0xFFEC7BA0, 0xFFEC7BA0, 0xFF222222, 0xFF111111, JerseyPattern.SOLID)
    val casillasGk0102 = JerseyStyle(0xFF1A1A1A, 0xFF1A1A1A, 0xFFD6D6D6, 0xFFFFFFFF, JerseyPattern.SOLID)
    val neuerGk1213 = JerseyStyle(0xFF7A1424, 0xFF7A1424, 0xFFD4AF37, 0xFFFFD700, JerseyPattern.SOLID)
    val acMilan = JerseyStyle(0xFFFB090B, 0xFF111111, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.VERTICAL_STRIPES)
    val inter = JerseyStyle(0xFF010E80, 0xFF111111, 0xFFD4AF37, 0xFFFFFFFF, JerseyPattern.VERTICAL_STRIPES)
    val roma = JerseyStyle(0xFF8E1F2F, 0xFF8E1F2F, 0xFFF0BC42, 0xFFF0BC42, JerseyPattern.SOLID)
    val napoli = JerseyStyle(0xFF12A0D7, 0xFF12A0D7, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val fiorentina = JerseyStyle(0xFF482E92, 0xFF482E92, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val parma = JerseyStyle(0xFFFFFFFF, 0xFF003399, 0xFFFFCC00, 0xFF111111, JerseyPattern.HORIZONTAL_HOOPS)

    val bayern = JerseyStyle(0xFFDC052D, 0xFFDC052D, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val dortmund = JerseyStyle(0xFFFDE100, 0xFFFDE100, 0xFF111111, 0xFF111111, JerseyPattern.SOLID)
    val leverkusen = JerseyStyle(0xFFE32221, 0xFF111111, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.HALVED)
    val wolfsburg = JerseyStyle(0xFF65B32E, 0xFF65B32E, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val werder = JerseyStyle(0xFF1D9053, 0xFF1D9053, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)
    val schalke = JerseyStyle(0xFF004D9D, 0xFF004D9D, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)

    val psg = JerseyStyle(0xFF004170, 0xFFDA291C, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.CENTER_STRIPE)
    val monaco = JerseyStyle(0xFFE2001A, 0xFFFFFFFF, 0xFFD4AF37, 0xFF1F1B1A, JerseyPattern.DIAGONAL_SASH)
    val lyon = JerseyStyle(0xFFFFFFFF, 0xFF0E2C6C, 0xFFDA291C, 0xFF0E2C6C, JerseyPattern.CENTER_STRIPE)
    val marseille = JerseyStyle(0xFFFFFFFF, 0xFF2FAEE0, 0xFF2FAEE0, 0xFF1F3C66, JerseyPattern.SOLID)
    val lille = JerseyStyle(0xFFE01E13, 0xFFE01E13, 0xFF1D2C56, 0xFFFFFFFF, JerseyPattern.SOLID)

    val sporting = JerseyStyle(0xFF008057, 0xFFFFFFFF, 0xFFD4AF37, 0xFF111111, JerseyPattern.HORIZONTAL_HOOPS)
    val porto = JerseyStyle(0xFF004494, 0xFFFFFFFF, 0xFF004494, 0xFF111111, JerseyPattern.VERTICAL_STRIPES)
    val benfica = JerseyStyle(0xFFE83030, 0xFFE83030, 0xFFFFFFFF, 0xFFFFFFFF, JerseyPattern.SOLID)

    val ajax = JerseyStyle(0xFFFFFFFF, 0xFFD2122E, 0xFFD2122E, 0xFFD2122E, JerseyPattern.CENTER_STRIPE)
    val psv = JerseyStyle(0xFFFF0000, 0xFFFFFFFF, 0xFF111111, 0xFF111111, JerseyPattern.VERTICAL_STRIPES)
    val salzburg = JerseyStyle(0xFFFFFFFF, 0xFFDD0741, 0xFFDD0741, 0xFFDD0741, JerseyPattern.CENTER_STRIPE)
    val celtic = JerseyStyle(0xFF018749, 0xFFFFFFFF, 0xFF018749, 0xFF111111, JerseyPattern.HORIZONTAL_HOOPS)
    val galatasaray = JerseyStyle(0xFFA90432, 0xFFFDB912, 0xFFFDB912, 0xFFFFFFFF, JerseyPattern.HALVED)

    val santos = JerseyStyle(0xFFFFFFFF, 0xFFEEEEEE, 0xFF111111, 0xFF111111, JerseyPattern.SOLID)
    val riverPlate = JerseyStyle(0xFFFFFFFF, 0xFFE2001A, 0xFF111111, 0xFF111111, JerseyPattern.DIAGONAL_SASH)
    val boca = JerseyStyle(0xFF003B7B, 0xFFF3B229, 0xFFF3B229, 0xFFFFFFFF, JerseyPattern.HORIZONTAL_HOOPS)
}

private val shirtNumberEntries: List<ShirtNumberEntry> = listOf(
    ShirtNumberEntry("messi", "L. Messi", "MESSI", "Barcelona", "2006–07", 19, HomeKits.barcelona, listOf(10, 30, 7)),
    ShirtNumberEntry("ronaldo", "C. Ronaldo", "RONALDO", "Sporting CP", "2002–03", 28, HomeKits.sporting, listOf(7, 9, 17)),
    ShirtNumberEntry("mbappe", "K. Mbappé", "MBAPPÉ", "AS Monaco", "2016–17", 29, HomeKits.monaco, listOf(7, 9, 10)),
    ShirtNumberEntry("haaland", "E. Haaland", "HAALAND", "RB Salzburg", "2019–20", 30, HomeKits.salzburg, listOf(9, 19, 17)),
    ShirtNumberEntry("bellingham", "J. Bellingham", "BELLINGHAM", "Birmingham", "2019–20", 22, HomeKits.birmingham, listOf(5, 8, 10)),
    ShirtNumberEntry("yamal", "L. Yamal", "YAMAL", "Barcelona", "2023–24", 27, HomeKits.barcelona, listOf(10, 19, 17)),
    ShirtNumberEntry("vinicius", "Vinícius Jr.", "VINÍCIUS", "Real Madrid", "2018–19", 28, HomeKits.realMadridBlackTrim, listOf(7, 20, 11)),
    ShirtNumberEntry("neymar", "Neymar", "NEYMAR", "Santos", "2010", 11, HomeKits.santos, listOf(10, 7, 9)),
    ShirtNumberEntry("lewandowski", "R. Lewandowski", "LEWANDOWSKI", "Dortmund", "2010–11", 7, HomeKits.dortmund, listOf(9, 11, 18)),
    ShirtNumberEntry("kane", "H. Kane", "KANE", "Tottenham", "2014–15", 18, HomeKits.tottenham, listOf(9, 10, 37)),
    ShirtNumberEntry("salah", "M. Salah", "SALAH", "AS Roma", "2015–16", 11, HomeKits.roma, listOf(10, 74, 22)),
    ShirtNumberEntry("benzema", "K. Benzema", "BENZEMA", "Lyon", "2007–08", 10, HomeKits.lyon, listOf(9, 11, 19)),
    ShirtNumberEntry("modric", "L. Modrić", "MODRIĆ", "Tottenham", "2008–09", 14, HomeKits.tottenham, listOf(10, 19, 8)),
    ShirtNumberEntry("de_bruyne", "K. De Bruyne", "DE BRUYNE", "Wolfsburg", "2014–15", 14, HomeKits.wolfsburg, listOf(17, 10, 7)),
    ShirtNumberEntry("zidane", "Z. Zidane", "ZIDANE", "Juventus", "1997–98", 21, HomeKits.juventus, listOf(5, 10, 8)),
    ShirtNumberEntry("ronaldinho", "Ronaldinho", "RONALDINHO", "AC Milan", "2008–09", 80, HomeKits.acMilan, listOf(10, 21, 11)),
    ShirtNumberEntry("henry", "T. Henry", "HENRY", "Arsenal", "1999–00", 14, HomeKits.arsenal, listOf(9, 12, 10)),
    ShirtNumberEntry("beckham", "D. Beckham", "BECKHAM", "Real Madrid", "2003–04", 23, HomeKits.realMadridBlackTrim, listOf(7, 10, 32)),
    ShirtNumberEntry("kaka", "Kaká", "KAKÁ", "Real Madrid", "2009–10", 8, HomeKits.realMadrid, listOf(22, 10, 7)),
    ShirtNumberEntry("pirlo", "A. Pirlo", "PIRLO", "AC Milan", "2001–02", 21, HomeKits.acMilan, listOf(8, 10, 6)),
    ShirtNumberEntry("xavi", "Xavi", "XAVI", "Barcelona", "2008–09", 6, HomeKits.barcelonaHalved, listOf(8, 4, 16)),
    ShirtNumberEntry("iniesta", "A. Iniesta", "INIESTA", "Barcelona", "2008–09", 8, HomeKits.barcelonaHalved, listOf(6, 24, 10)),
    ShirtNumberEntry("ibrahimovic", "Z. Ibrahimović", "IBRAHIMOVIĆ", "Ajax", "2001–02", 9, HomeKits.ajax, listOf(10, 11, 21)),
    ShirtNumberEntry("suarez", "L. Suárez", "SUÁREZ", "Ajax", "2007–08", 16, HomeKits.ajax, listOf(9, 7, 11)),
    ShirtNumberEntry("ronaldo_nazario", "Ronaldo R9", "RONALDO", "Inter Milan", "1997–98", 10, HomeKits.inter, listOf(9, 11, 99)),
    ShirtNumberEntry("rooney", "W. Rooney", "ROONEY", "Everton", "2002–03", 18, HomeKits.everton, listOf(9, 10, 8)),
    ShirtNumberEntry("gerrard", "S. Gerrard", "GERRARD", "Liverpool", "2004–05", 8, HomeKits.liverpool, listOf(17, 4, 28)),
    ShirtNumberEntry("lampard", "F. Lampard", "LAMPARD", "Chelsea", "2004–05", 8, HomeKits.chelsea, listOf(18, 11, 10)),
    ShirtNumberEntry("drogba", "D. Drogba", "DROGBA", "Chelsea", "2004–05", 15, HomeKits.chelsea, listOf(11, 9, 10)),
    ShirtNumberEntry("bale", "G. Bale", "BALE", "Tottenham", "2007–08", 16, HomeKits.tottenham, listOf(3, 11, 9)),
    ShirtNumberEntry("hazard", "E. Hazard", "HAZARD", "Chelsea", "2012–13", 17, HomeKits.chelsea, listOf(10, 7, 11)),
    ShirtNumberEntry("robben", "A. Robben", "ROBBEN", "Bayern", "2012–13", 10, HomeKits.bayern, listOf(11, 7, 16)),
    ShirtNumberEntry("ribery", "F. Ribéry", "RIBÉRY", "Bayern", "2012–13", 7, HomeKits.bayern, listOf(10, 11, 22)),
    ShirtNumberEntry("kroos", "T. Kroos", "KROOS", "Real Madrid", "2016–17", 8, HomeKits.realMadridPurple, listOf(39, 18, 14)),
    ShirtNumberEntry("ramos", "S. Ramos", "RAMOS", "Real Madrid", "2013–14", 4, HomeKits.realMadridOrangeTrim, listOf(15, 5, 2)),
    ShirtNumberEntry("buffon", "G. Buffon", "BUFFON", "Juventus", "2002–03", 1, HomeKits.buffonGk0203, listOf(12, 77, 88)),
    ShirtNumberEntry("casillas", "I. Casillas", "CASILLAS", "Real Madrid", "2001–02", 1, HomeKits.casillasGk0102, listOf(25, 13, 27)),
    ShirtNumberEntry("neuer", "M. Neuer", "NEUER", "Bayern", "2012–13", 1, HomeKits.neuerGk1213, listOf(12, 22, 26)),
    ShirtNumberEntry("aguero", "S. Agüero", "AGÜERO", "Man City", "2011–12", 16, HomeKits.manCity, listOf(10, 9, 19)),
    ShirtNumberEntry("etoo", "S. Eto'o", "ETO'O", "Inter Milan", "2009–10", 9, HomeKits.inter, listOf(99, 10, 7)),
    ShirtNumberEntry("totti", "F. Totti", "TOTTI", "AS Roma", "2000–01", 10, HomeKits.roma, listOf(17, 20, 9)),
    ShirtNumberEntry("del_piero", "A. Del Piero", "DEL PIERO", "Juventus", "1995–96", 10, HomeKits.juventus, listOf(9, 11, 16)),
    ShirtNumberEntry("maldini", "P. Maldini", "MALDINI", "AC Milan", "2006–07", 3, HomeKits.acMilan, listOf(6, 5, 13)),
    ShirtNumberEntry("raul", "Raúl", "RAÚL", "Real Madrid", "2001–02", 7, HomeKits.realMadridBlackTrim, listOf(17, 9, 10)),
    ShirtNumberEntry("figo", "L. Figo", "FIGO", "Real Madrid", "2001–02", 10, HomeKits.realMadridBlackTrim, listOf(7, 11, 8)),
    ShirtNumberEntry("roberto_carlos", "R. Carlos", "R. CARLOS", "Real Madrid", "2001–02", 3, HomeKits.realMadridBlackTrim, listOf(6, 12, 2)),
    ShirtNumberEntry("shevchenko", "A. Shevchenko", "SHEVCHENKO", "AC Milan", "2002–03", 7, HomeKits.acMilan, listOf(9, 11, 10)),
    ShirtNumberEntry("van_persie", "R. van Persie", "V. PERSIE", "Manchester Utd", "2012–13", 20, HomeKits.manUtd, listOf(10, 11, 9)),
    ShirtNumberEntry("van_nistelrooy", "R. v. Nistelrooy", "NISTELROOY", "Man United", "2002–03", 10, HomeKits.manUtd, listOf(9, 17, 20)),
    ShirtNumberEntry("torres", "F. Torres", "TORRES", "Liverpool", "2007–08", 9, HomeKits.liverpool, listOf(19, 10, 11)),
    ShirtNumberEntry("villa", "D. Villa", "VILLA", "Barcelona", "2010–11", 7, HomeKits.barcelona, listOf(9, 11, 21)),
    ShirtNumberEntry("ozil", "M. Özil", "ÖZIL", "Real Madrid", "2010–11", 23, HomeKits.realMadridBlueTrim, listOf(10, 11, 8)),
    ShirtNumberEntry("fabregas", "C. Fàbregas", "FÀBREGAS", "Arsenal", "2006–07", 4, HomeKits.arsenal, listOf(15, 8, 10)),
    ShirtNumberEntry("griezmann", "A. Griezmann", "GRIEZMANN", "Atlético", "2015–16", 7, HomeKits.atletico, listOf(17, 8, 10)),
    ShirtNumberEntry("rodri", "Rodri", "RODRI", "Man City", "2022–23", 16, HomeKits.manCity, listOf(6, 5, 14)),
    ShirtNumberEntry("foden", "P. Foden", "FODEN", "Man City", "2023–24", 47, HomeKits.manCity, listOf(10, 7, 17)),
    ShirtNumberEntry("saka", "B. Saka", "SAKA", "Arsenal", "2022–23", 7, HomeKits.arsenal, listOf(77, 11, 87)),
    ShirtNumberEntry("palmer", "C. Palmer", "PALMER", "Chelsea", "2023–24", 20, HomeKits.chelsea, listOf(10, 80, 17)),
    ShirtNumberEntry("trent", "T. Alexander-Arnold", "T. ARNOLD", "Liverpool", "2018–19", 66, HomeKits.liverpool, listOf(2, 12, 26)),
    ShirtNumberEntry("rice", "D. Rice", "RICE", "Arsenal", "2023–24", 41, HomeKits.arsenal, listOf(6, 4, 8)),

    // 61–80: Additional iconic shirt numbers
    ShirtNumberEntry("pedri", "Pedri", "PEDRI", "Barcelona", "2020–21", 16, HomeKits.barcelona, listOf(8, 6, 18, 21)),
    ShirtNumberEntry("gavi", "Gavi", "GAVI", "Barcelona", "2021–22", 30, HomeKits.barcelona, listOf(6, 16, 28, 32)),
    ShirtNumberEntry("musiala", "J. Musiala", "MUSIALA", "Bayern", "2022–23", 42, HomeKits.bayern, listOf(10, 24, 14, 27)),
    ShirtNumberEntry("wirtz", "F. Wirtz", "WIRTZ", "Leverkusen", "2020–21", 27, HomeKits.leverkusen, listOf(10, 17, 23, 19)),
    ShirtNumberEntry("valverde", "F. Valverde", "VALVERDE", "Real Madrid", "2021–22", 15, HomeKits.realMadridOrangeTrim, listOf(8, 16, 14, 6)),
    ShirtNumberEntry("camavinga", "E. Camavinga", "CAMAVINGA", "Real Madrid", "2021–22", 25, HomeKits.realMadridOrangeTrim, listOf(6, 12, 18, 16)),
    ShirtNumberEntry("busquets", "S. Busquets", "BUSQUETS", "Barcelona", "2008–09", 28, HomeKits.barcelonaHalved, listOf(5, 16, 4, 24)),
    ShirtNumberEntry("puyol", "C. Puyol", "PUYOL", "Barcelona", "2008–09", 5, HomeKits.barcelonaHalved, listOf(3, 4, 2, 15)),
    ShirtNumberEntry("terry", "J. Terry", "TERRY", "Chelsea", "2004–05", 26, HomeKits.chelsea, listOf(4, 5, 6, 24)),
    ShirtNumberEntry("scholes", "P. Scholes", "SCHOLES", "Man United", "2007–08", 18, HomeKits.manUtd, listOf(8, 16, 22, 14)),
    ShirtNumberEntry("giggs", "R. Giggs", "GIGGS", "Man United", "2007–08", 11, HomeKits.manUtd, listOf(7, 17, 14, 10)),
    ShirtNumberEntry("vidic", "N. Vidić", "VIDIĆ", "Man United", "2007–08", 15, HomeKits.manUtd, listOf(5, 4, 6, 14)),
    ShirtNumberEntry("ferdinand", "R. Ferdinand", "FERDINAND", "Man United", "2007–08", 5, HomeKits.manUtd, listOf(4, 6, 15, 3)),
    ShirtNumberEntry("van_dijk", "V. van Dijk", "VIRGIL", "Liverpool", "2018–19", 4, HomeKits.liverpool, listOf(5, 6, 17, 2)),
    ShirtNumberEntry("mane", "S. Mané", "MANÉ", "Liverpool", "2016–17", 19, HomeKits.liverpool, listOf(10, 11, 17, 7)),
    ShirtNumberEntry("son", "Son H.M.", "SON", "Tottenham", "2018–19", 7, HomeKits.tottenham, listOf(11, 10, 9, 17)),
    ShirtNumberEntry("muller", "T. Müller", "MÜLLER", "Bayern", "2012–13", 25, HomeKits.bayern, listOf(13, 10, 11, 23)),
    ShirtNumberEntry("lahm", "P. Lahm", "LAHM", "Bayern", "2012–13", 21, HomeKits.bayern, listOf(16, 2, 3, 6)),
    ShirtNumberEntry("schweinsteiger", "B. Schweinsteiger", "SCHWEINST.", "Bayern", "2012–13", 31, HomeKits.bayern, listOf(7, 8, 6, 13)),
    ShirtNumberEntry("kvaratskhelia", "K. Kvaratskhelia", "KVARATSKHELIA", "Napoli", "2022–23", 77, HomeKits.napoli, listOf(7, 11, 10, 17))
)

private val commonSquadNumbers: List<Int> = listOf(
    1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
    11, 12, 13, 14, 15, 16, 17, 18, 19, 20,
    21, 22, 23, 24, 25, 26, 27, 28, 29, 30,
    31, 32, 37, 39, 41, 42, 47, 66, 77, 80, 87, 99
)

private fun buildNumberOptions(
    entry: ShirtNumberEntry,
    random: Random = Random.Default
): List<Int> {
    val preferred = entry.plausibleDistractors
        .filter { it != entry.correctNumber }
        .distinct()
        .shuffled(random)
    val randomCommon = commonSquadNumbers
        .filter { it != entry.correctNumber && it !in preferred }
        .shuffled(random)

    // Mix plausible distractors with randomly sampled squad numbers so every session
    // produces different wrong options in random order.
    val candidatePool = (preferred + randomCommon.take(5)).distinct()
    val distractors = candidatePool.shuffled(random).take(3)
    return (distractors + entry.correctNumber).shuffled(random)
}

/**
 * Builds all 80 shirt number questions with freshly shuffled options.
 */
fun generateShirtNumberQuestions(
    random: Random = Random(System.nanoTime())
): List<ShirtNumberQuestion> =
    shirtNumberEntries.map { entry ->
        ShirtNumberQuestion(
            id = entry.id,
            playerShortName = entry.playerShortName,
            jerseyNameplate = entry.jerseyNameplate,
            club = entry.club,
            season = entry.season,
            correctNumber = entry.correctNumber,
            options = buildNumberOptions(entry, random),
            jerseyStyle = entry.jerseyStyle
        )
    }

/**
 * Builds a fresh randomized quiz round of up to [count] shirt number questions.
 */
fun generateShirtNumberRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<ShirtNumberQuestion> =
    shirtNumberEntries
        .shuffled(random)
        .take(count)
        .map { entry ->
            ShirtNumberQuestion(
                id = entry.id,
                playerShortName = entry.playerShortName,
                jerseyNameplate = entry.jerseyNameplate,
                club = entry.club,
                season = entry.season,
                correctNumber = entry.correctNumber,
                options = buildNumberOptions(entry, random),
                jerseyStyle = entry.jerseyStyle
            )
        }

/**
 * Returns the 80 shirt number questions with freshly randomized options on every access.
 */
val shirtNumberQuestions: List<ShirtNumberQuestion>
    get() = generateShirtNumberQuestions()
