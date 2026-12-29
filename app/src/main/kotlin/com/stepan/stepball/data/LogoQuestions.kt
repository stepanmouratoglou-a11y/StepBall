package com.stepan.stepball.data

import androidx.annotation.DrawableRes
import com.stepan.stepball.R
import com.stepan.stepball.model.LogoQuestion
import kotlin.random.Random

private data class LogoQuestionEntry(
    val id: String,
    @DrawableRes val logoRes: Int,
    val correctClub: String,
    val league: String
)

private val logoQuestionEntries: List<LogoQuestionEntry> = listOf(
    // Premier League
    LogoQuestionEntry("arsenal", R.drawable.logo_arsenal, "Arsenal", "Premier League"),
    LogoQuestionEntry("man_city", R.drawable.logo_man_city, "Manchester City", "Premier League"),
    LogoQuestionEntry("liverpool", R.drawable.logo_liverpool, "Liverpool", "Premier League"),
    LogoQuestionEntry("chelsea", R.drawable.logo_chelsea, "Chelsea", "Premier League"),
    LogoQuestionEntry("man_united", R.drawable.logo_man_united, "Manchester United", "Premier League"),
    LogoQuestionEntry("tottenham", R.drawable.logo_tottenham, "Tottenham Hotspur", "Premier League"),
    LogoQuestionEntry("newcastle", R.drawable.logo_newcastle, "Newcastle United", "Premier League"),
    LogoQuestionEntry("aston_villa", R.drawable.logo_aston_villa, "Aston Villa", "Premier League"),
//    LogoQuestionEntry("hull_city", R.drawable.logo_hull_city, "Hull City", "Premier League"),
//    LogoQuestionEntry("brighton", R.drawable.logo_brighton, "Brighton & Hove Albion", "Premier League"),
//    LogoQuestionEntry("everton", R.drawable.logo_everton, "Everton", "Premier League"),
//    LogoQuestionEntry("wolves", R.drawable.logo_wolves, "Wolverhampton Wanderers", "Premier League"),
//    LogoQuestionEntry("crystal_palace", R.drawable.logo_crystal_palace, "Crystal Palace", "Premier League"),
//    LogoQuestionEntry("fulham", R.drawable.logo_fulham, "Fulham", "Premier League"),
//    LogoQuestionEntry("brentford", R.drawable.logo_brentford, "Brentford", "Premier League"),
//    LogoQuestionEntry("bournemouth", R.drawable.logo_bournemouth, "AFC Bournemouth", "Premier League"),
//    LogoQuestionEntry("nottingham_forest", R.drawable.logo_nottingham_forest, "Nottingham Forest", "Premier League"),
//    LogoQuestionEntry("leicester_city", R.drawable.logo_leicester_city, "Leicester City", "Premier League"),
//    LogoQuestionEntry("ipswich_town", R.drawable.logo_ipswich_town, "Ipswich Town", "Premier League"),
    LogoQuestionEntry("sunderland", R.drawable.logo_sunderland, "Sunderland", "Premier League"),

    // LaLiga
    LogoQuestionEntry("real_madrid", R.drawable.logo_real_madrid, "Real Madrid", "LaLiga"),
//    LogoQuestionEntry("barcelona", R.drawable.logo_barcelona, "FC Barcelona", "LaLiga"),
//    LogoQuestionEntry("atletico_madrid", R.drawable.logo_atletico_madrid, "Atletico Madrid", "LaLiga"),
//    LogoQuestionEntry("sevilla", R.drawable.logo_sevilla, "Sevilla FC", "LaLiga"),
//    LogoQuestionEntry("real_sociedad", R.drawable.logo_real_sociedad, "Real Sociedad", "LaLiga"),
//    LogoQuestionEntry("athletic_bilbao", R.drawable.logo_athletic_bilbao, "Athletic Club", "LaLiga"),
//    LogoQuestionEntry("villarreal", R.drawable.logo_villarreal, "Villarreal CF", "LaLiga"),
//    LogoQuestionEntry("real_betis", R.drawable.logo_real_betis, "Real Betis", "LaLiga"),
//    LogoQuestionEntry("valencia", R.drawable.logo_valencia, "Valencia CF", "LaLiga"),
//    LogoQuestionEntry("girona", R.drawable.logo_girona, "Girona FC", "LaLiga"),
//    LogoQuestionEntry("celta_vigo", R.drawable.logo_celta_vigo, "Celta Vigo", "LaLiga"),
//    LogoQuestionEntry("osasuna", R.drawable.logo_osasuna, "CA Osasuna", "LaLiga"),
//    LogoQuestionEntry("getafe", R.drawable.logo_getafe, "Getafe CF", "LaLiga"),
//    LogoQuestionEntry("mallorca", R.drawable.logo_mallorca, "RCD Mallorca", "LaLiga"),
//    LogoQuestionEntry("rayo_vallecano", R.drawable.logo_rayo_vallecano, "Rayo Vallecano", "LaLiga"),
//    LogoQuestionEntry("espanyol", R.drawable.logo_espanyol, "RCD Espanyol", "LaLiga"),
//    LogoQuestionEntry("deportivo_alaves", R.drawable.logo_deportivo_alaves, "Deportivo Alaves", "LaLiga"),
//    LogoQuestionEntry("las_palmas", R.drawable.logo_las_palmas, "UD Las Palmas", "LaLiga"),
//    LogoQuestionEntry("leganes", R.drawable.logo_leganes, "CD Leganes", "LaLiga"),
//    LogoQuestionEntry("real_valladolid", R.drawable.logo_real_valladolid, "Real Valladolid", "LaLiga"),

//    // Serie A
//    LogoQuestionEntry("inter_milan", R.drawable.logo_inter_milan, "Inter Milan", "Serie A"),
//    LogoQuestionEntry("ac_milan", R.drawable.logo_ac_milan, "AC Milan", "Serie A"),
//    LogoQuestionEntry("juventus", R.drawable.logo_juventus, "Juventus", "Serie A"),
//    LogoQuestionEntry("napoli", R.drawable.logo_napoli, "Napoli", "Serie A"),
//    LogoQuestionEntry("as_roma", R.drawable.logo_as_roma, "AS Roma", "Serie A"),
//    LogoQuestionEntry("lazio", R.drawable.logo_lazio, "Lazio", "Serie A"),
//    LogoQuestionEntry("atalanta", R.drawable.logo_atalanta, "Atalanta", "Serie A"),
//    LogoQuestionEntry("fiorentina", R.drawable.logo_fiorentina, "Fiorentina", "Serie A"),
//    LogoQuestionEntry("bologna", R.drawable.logo_bologna, "Bologna", "Serie A"),
//    LogoQuestionEntry("torino", R.drawable.logo_torino, "Torino", "Serie A"),
//    LogoQuestionEntry("udinese", R.drawable.logo_udinese, "Udinese", "Serie A"),
//    LogoQuestionEntry("genoa", R.drawable.logo_genoa, "Genoa", "Serie A"),
//    LogoQuestionEntry("hellas_verona", R.drawable.logo_hellas_verona, "Hellas Verona", "Serie A"),
//    LogoQuestionEntry("cagliari", R.drawable.logo_cagliari, "Cagliari", "Serie A"),
//    LogoQuestionEntry("parma", R.drawable.logo_parma, "Parma", "Serie A"),
//    LogoQuestionEntry("como", R.drawable.logo_como, "Como", "Serie A"),
//    LogoQuestionEntry("empoli", R.drawable.logo_empoli, "Empoli", "Serie A"),
//    LogoQuestionEntry("lecce", R.drawable.logo_lecce, "Lecce", "Serie A"),
//    LogoQuestionEntry("monza", R.drawable.logo_monza, "Monza", "Serie A"),
//    LogoQuestionEntry("venezia", R.drawable.logo_venezia, "Venezia", "Serie A"),

    // Bundesliga
//    LogoQuestionEntry("bayern_munich", R.drawable.logo_bayern_munich, "Bayern Munich", "Bundesliga"),
//    LogoQuestionEntry("borussia_dortmund", R.drawable.logo_borussia_dortmund, "Borussia Dortmund", "Bundesliga"),
//    LogoQuestionEntry("bayer_leverkusen", R.drawable.logo_bayer_leverkusen, "Bayer Leverkusen", "Bundesliga"),
//    LogoQuestionEntry("rb_leipzig", R.drawable.logo_rb_leipzig, "RB Leipzig", "Bundesliga"),
//    LogoQuestionEntry("vfb_stuttgart", R.drawable.logo_vfb_stuttgart, "VfB Stuttgart", "Bundesliga"),
//    LogoQuestionEntry("eintracht_frankfurt", R.drawable.logo_eintracht_frankfurt, "Eintracht Frankfurt", "Bundesliga"),
//    LogoQuestionEntry("sc_freiburg", R.drawable.logo_sc_freiburg, "SC Freiburg", "Bundesliga"),
//    LogoQuestionEntry("borussia_monchengladbach", R.drawable.logo_borussia_monchengladbach, "Borussia Monchengladbach", "Bundesliga"),
//    LogoQuestionEntry("vfl_wolfsburg", R.drawable.logo_vfl_wolfsburg, "VfL Wolfsburg", "Bundesliga"),
//    LogoQuestionEntry("werder_bremen", R.drawable.logo_werder_bremen, "Werder Bremen", "Bundesliga"),
//    LogoQuestionEntry("tsg_hoffenheim", R.drawable.logo_tsg_hoffenheim, "TSG Hoffenheim", "Bundesliga"),
//    LogoQuestionEntry("mainz_05", R.drawable.logo_mainz_05, "Mainz 05", "Bundesliga"),
//    LogoQuestionEntry("union_berlin", R.drawable.logo_union_berlin, "Union Berlin", "Bundesliga"),
//    LogoQuestionEntry("fc_augsburg", R.drawable.logo_fc_augsburg, "FC Augsburg", "Bundesliga"),
//    LogoQuestionEntry("vfl_bochum", R.drawable.logo_vfl_bochum, "VfL Bochum", "Bundesliga"),
//    LogoQuestionEntry("heidenheim", R.drawable.logo_heidenheim, "1. FC Heidenheim", "Bundesliga"),
//    LogoQuestionEntry("st_pauli", R.drawable.logo_st_pauli, "FC St. Pauli", "Bundesliga"),
//    LogoQuestionEntry("holstein_kiel", R.drawable.logo_holstein_kiel, "Holstein Kiel", "Bundesliga"),

    // Ligue 1
//    LogoQuestionEntry("psg", R.drawable.logo_psg, "Paris Saint-Germain", "Ligue 1"),
//    LogoQuestionEntry("marseille", R.drawable.logo_marseille, "Olympique de Marseille", "Ligue 1"),
//    LogoQuestionEntry("lyon", R.drawable.logo_lyon, "Olympique Lyonnais", "Ligue 1"),
//    LogoQuestionEntry("as_monaco", R.drawable.logo_as_monaco, "AS Monaco", "Ligue 1"),
//    LogoQuestionEntry("lille", R.drawable.logo_lille, "Lille OSC", "Ligue 1"),
//    LogoQuestionEntry("nice", R.drawable.logo_nice, "OGC Nice", "Ligue 1"),
//    LogoQuestionEntry("lens", R.drawable.logo_lens, "RC Lens", "Ligue 1"),
//    LogoQuestionEntry("rennes", R.drawable.logo_rennes, "Stade Rennais", "Ligue 1"),
//    LogoQuestionEntry("reims", R.drawable.logo_reims, "Stade de Reims", "Ligue 1"),
//    LogoQuestionEntry("strasbourg", R.drawable.logo_strasbourg, "RC Strasbourg", "Ligue 1"),
//    LogoQuestionEntry("nantes", R.drawable.logo_nantes, "FC Nantes", "Ligue 1"),
//    LogoQuestionEntry("toulouse", R.drawable.logo_toulouse, "Toulouse FC", "Ligue 1"),
//    LogoQuestionEntry("montpellier", R.drawable.logo_montpellier, "Montpellier HSC", "Ligue 1"),
//    LogoQuestionEntry("brest", R.drawable.logo_brest, "Stade Brestois", "Ligue 1"),
//    LogoQuestionEntry("saint_etienne", R.drawable.logo_saint_etienne, "AS Saint-Etienne", "Ligue 1"),
//    LogoQuestionEntry("auxerre", R.drawable.logo_auxerre, "AJ Auxerre", "Ligue 1"),
//    LogoQuestionEntry("angers", R.drawable.logo_angers, "Angers SCO", "Ligue 1"),
//    LogoQuestionEntry("le_havre", R.drawable.logo_le_havre, "Le Havre AC", "Ligue 1"),
//
//    // Primeira Liga
//    LogoQuestionEntry("benfica", R.drawable.logo_benfica, "SL Benfica", "Primeira Liga"),
//    LogoQuestionEntry("porto", R.drawable.logo_porto, "FC Porto", "Primeira Liga"),
//    LogoQuestionEntry("sporting_cp", R.drawable.logo_sporting_cp, "Sporting CP", "Primeira Liga"),
//    LogoQuestionEntry("braga", R.drawable.logo_braga, "SC Braga", "Primeira Liga"),
//    LogoQuestionEntry("vitoria_guimaraes", R.drawable.logo_vitoria_guimaraes, "Vitoria de Guimaraes", "Primeira Liga"),
//    LogoQuestionEntry("boavista", R.drawable.logo_boavista, "Boavista FC", "Primeira Liga"),
//    LogoQuestionEntry("famalicao", R.drawable.logo_famalicao, "FC Famalicao", "Primeira Liga"),
//    LogoQuestionEntry("rio_ave", R.drawable.logo_rio_ave, "Rio Ave FC", "Primeira Liga"),
//
//    // Eredivisie
//    LogoQuestionEntry("ajax", R.drawable.logo_ajax, "Ajax", "Eredivisie"),
//    LogoQuestionEntry("psv", R.drawable.logo_psv, "PSV Eindhoven", "Eredivisie"),
//    LogoQuestionEntry("feyenoord", R.drawable.logo_feyenoord, "Feyenoord", "Eredivisie"),
//    LogoQuestionEntry("az_alkmaar", R.drawable.logo_az_alkmaar, "AZ Alkmaar", "Eredivisie"),
//    LogoQuestionEntry("fc_twente", R.drawable.logo_fc_twente, "FC Twente", "Eredivisie"),
//    LogoQuestionEntry("fc_utrecht", R.drawable.logo_fc_utrecht, "FC Utrecht", "Eredivisie"),
//    LogoQuestionEntry("heerenveen", R.drawable.logo_heerenveen, "SC Heerenveen", "Eredivisie"),
//    LogoQuestionEntry("fc_groningen", R.drawable.logo_fc_groningen, "FC Groningen", "Eredivisie"),
//
//    // Scottish Premiership
//    LogoQuestionEntry("celtic", R.drawable.logo_celtic, "Celtic", "Scottish Premiership"),
//    LogoQuestionEntry("rangers", R.drawable.logo_rangers, "Rangers", "Scottish Premiership"),
//    LogoQuestionEntry("aberdeen", R.drawable.logo_aberdeen, "Aberdeen", "Scottish Premiership"),
//    LogoQuestionEntry("hearts", R.drawable.logo_hearts, "Heart of Midlothian", "Scottish Premiership"),
//
//    // Belgian Pro League
//    LogoQuestionEntry("club_brugge", R.drawable.logo_club_brugge, "Club Brugge", "Belgian Pro League"),
//    LogoQuestionEntry("anderlecht", R.drawable.logo_anderlecht, "RSC Anderlecht", "Belgian Pro League"),
//    LogoQuestionEntry("genk", R.drawable.logo_genk, "KRC Genk", "Belgian Pro League"),
//    LogoQuestionEntry("standard_liege", R.drawable.logo_standard_liege, "Standard Liege", "Belgian Pro League"),
//    LogoQuestionEntry("gent", R.drawable.logo_gent, "KAA Gent", "Belgian Pro League"),
//    LogoQuestionEntry("royal_antwerp", R.drawable.logo_royal_antwerp, "Royal Antwerp", "Belgian Pro League"),
//
//    // Super Lig
//    LogoQuestionEntry("galatasaray", R.drawable.logo_galatasaray, "Galatasaray", "Super Lig"),
//    LogoQuestionEntry("fenerbahce", R.drawable.logo_fenerbahce, "Fenerbahce", "Super Lig"),
//    LogoQuestionEntry("besiktas", R.drawable.logo_besiktas, "Besiktas", "Super Lig"),
//    LogoQuestionEntry("trabzonspor", R.drawable.logo_trabzonspor, "Trabzonspor", "Super Lig"),
//    LogoQuestionEntry("basaksehir", R.drawable.logo_basaksehir, "Istanbul Basaksehir", "Super Lig"),
//    LogoQuestionEntry("samsunspor", R.drawable.logo_samsunspor, "Samsunspor", "Super Lig"),
//
//    // Super League Greece
//    LogoQuestionEntry("olympiacos", R.drawable.logo_olympiacos, "Olympiacos FC", "Super League Greece"),
//    LogoQuestionEntry("panathinaikos", R.drawable.logo_panathinaikos, "Panathinaikos", "Super League Greece"),
//    LogoQuestionEntry("aek_athens", R.drawable.logo_aek_athens, "AEK Athens", "Super League Greece"),
//    LogoQuestionEntry("paok", R.drawable.logo_paok, "PAOK", "Super League Greece"),
//
//    // Austrian Bundesliga
//    LogoQuestionEntry("red_bull_salzburg", R.drawable.logo_red_bull_salzburg, "Red Bull Salzburg", "Austrian Bundesliga"),
//    LogoQuestionEntry("sturm_graz", R.drawable.logo_sturm_graz, "Sturm Graz", "Austrian Bundesliga"),
//    LogoQuestionEntry("rapid_wien", R.drawable.logo_rapid_wien, "Rapid Wien", "Austrian Bundesliga"),
//
//    // Swiss Super League
//    LogoQuestionEntry("young_boys", R.drawable.logo_young_boys, "BSC Young Boys", "Swiss Super League"),
//    LogoQuestionEntry("fc_basel", R.drawable.logo_fc_basel, "FC Basel", "Swiss Super League"),
//    LogoQuestionEntry("fc_zurich", R.drawable.logo_fc_zurich, "FC Zurich", "Swiss Super League"),
//
//    // Other European Leagues
//    LogoQuestionEntry("dinamo_zagreb", R.drawable.logo_dinamo_zagreb, "Dinamo Zagreb", "SuperSport HNL"),
//    LogoQuestionEntry("hajduk_split", R.drawable.logo_hajduk_split, "Hajduk Split", "SuperSport HNL"),
//    LogoQuestionEntry("red_star_belgrade", R.drawable.logo_red_star_belgrade, "Red Star Belgrade", "Serbian SuperLiga"),
//    LogoQuestionEntry("partizan", R.drawable.logo_partizan, "Partizan Belgrade", "Serbian SuperLiga"),
//    LogoQuestionEntry("shakhtar_donetsk", R.drawable.logo_shakhtar_donetsk, "Shakhtar Donetsk", "Ukrainian Premier League"),
//    LogoQuestionEntry("dynamo_kyiv", R.drawable.logo_dynamo_kyiv, "Dynamo Kyiv", "Ukrainian Premier League"),
//    LogoQuestionEntry("sparta_prague", R.drawable.logo_sparta_prague, "Sparta Prague", "Czech First League"),
//    LogoQuestionEntry("slavia_prague", R.drawable.logo_slavia_prague, "Slavia Prague", "Czech First League"),
//    LogoQuestionEntry("legia_warsaw", R.drawable.logo_legia_warsaw, "Legia Warsaw", "Ekstraklasa"),
//    LogoQuestionEntry("fc_copenhagen", R.drawable.logo_fc_copenhagen, "FC Copenhagen", "Danish Superliga"),
//    LogoQuestionEntry("malmo_ff", R.drawable.logo_malmo_ff, "Malmo FF", "Allsvenskan"),
//    LogoQuestionEntry("bodo_glimt", R.drawable.logo_bodo_glimt, "Bodo/Glimt", "Eliteserien")
)

private val extraDistractorClubs: List<String> = listOf(
    // England
    "Leeds United",
    "Sunderland",
    "Blackburn Rovers",
    "Sheffield United",
    "Middlesbrough",
    "Watford",
    "Burnley",
    "West Bromwich Albion",
    "Norwich City",
    "Coventry City",
    // Spain
    "Real Zaragoza",
    "Deportivo La Coruna",
    "Malaga CF",
    "Levante UD",
    "Granada CF",
    "Cadiz CF",
    "Sporting Gijon",
    // Italy
    "Sampdoria",
    "Palermo",
    "Sassuolo",
    "Salernitana",
    "Brescia",
    "Bari",
    "Spezia",
    // Germany
    "Schalke 04",
    "Hamburger SV",
    "1. FC Koln",
    "Hertha BSC",
    "Hannover 96",
    "1. FC Nurnberg",
    "Fortuna Dusseldorf",
    // France
    "Girondins de Bordeaux",
    "FC Metz",
    "FC Lorient",
    "Clermont Foot",
    "SM Caen",
    // Rest of Europe
    "Rosenborg BK",
    "IFK Goteborg",
    "AIK",
    "Brondby IF",
    "Ferencvaros",
    "Steaua Bucharest",
    "Ludogorets Razgrad",
    "Slovan Bratislava",
    "Lech Poznan",
    "Viktoria Plzen",
    "Panetolikos",
    "Aris Thessaloniki",
    "Union Saint-Gilloise",
    "Vitesse"
)

/**
 * Pool of 200 distinct European clubs used to generate random distractor options.
 */
val clubPool: List<String> =
    (logoQuestionEntries.map { it.correctClub } + extraDistractorClubs).distinct()

private fun buildOptions(correctClub: String, random: Random = Random.Default): List<String> {
    val distractors = clubPool
        .filter { !it.equals(correctClub, ignoreCase = true) }
        .shuffled(random)
        .take(3)
    return (distractors + correctClub).shuffled(random)
}

/**
 * Builds all 150 logo questions with freshly randomized options from [clubPool].
 */
fun generateLogoQuestions(random: Random = Random(System.nanoTime())): List<LogoQuestion> =
    logoQuestionEntries.map { entry ->
        LogoQuestion(
            id = entry.id,
            logoRes = entry.logoRes,
            correctClub = entry.correctClub,
            options = buildOptions(entry.correctClub, random),
            league = entry.league
        )
    }

/**
 * Builds a fresh randomized quiz round of up to [count] logo questions.
 */
fun generateLogoRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<LogoQuestion> =
    logoQuestionEntries
        .shuffled(random)
        .take(count)
        .map { entry ->
            LogoQuestion(
                id = entry.id,
                logoRes = entry.logoRes,
                correctClub = entry.correctClub,
                options = buildOptions(entry.correctClub, random),
                league = entry.league
            )
        }

/**
 * Returns the 150 logo questions with freshly randomized options on every access.
 */
val logoQuestions: List<LogoQuestion>
    get() = generateLogoQuestions()