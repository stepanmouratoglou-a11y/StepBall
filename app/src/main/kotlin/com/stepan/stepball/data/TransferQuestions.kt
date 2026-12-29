package com.stepan.stepball.data

import com.stepan.stepball.model.TransferQuestion
import kotlin.math.abs
import kotlin.random.Random

private data class TransferCaseEntry(
    val id: String,
    val playerName: String,
    val position: String,
    val window: String,
    val year: String,
    val fromClub: String,
    val fromCode: String,
    val toClub: String,
    val toCode: String,
    val feeMillions: Double
)

private data class FeeBracket(
    val label: String,
    val minInclusive: Double,
    val maxExclusive: Double
)

// Non-overlapping brackets so every fee belongs to strictly ONE option
private val feeBrackets: List<FeeBracket> = listOf(
    FeeBracket("€5M – €14M", 0.0, 15.0),
    FeeBracket("€15M – €24M", 15.0, 25.0),
    FeeBracket("€25M – €34M", 25.0, 35.0),
    FeeBracket("€35M – €44M", 35.0, 45.0),
    FeeBracket("€45M – €54M", 45.0, 55.0),
    FeeBracket("€55M – €64M", 55.0, 65.0),
    FeeBracket("€65M – €79M", 65.0, 80.0),
    FeeBracket("€80M – €94M", 80.0, 95.0),
    FeeBracket("€95M – €109M", 95.0, 110.0),
    FeeBracket("€110M – €124M", 110.0, 125.0),
    FeeBracket("€125M – €144M", 125.0, 145.0),
    FeeBracket("€145M – €174M", 145.0, 175.0),
    FeeBracket("€175M – €209M", 175.0, 210.0),
    FeeBracket("€210M+", 210.0, Double.MAX_VALUE)
)

private fun t(
    id: String,
    player: String,
    pos: String,
    window: String,
    year: String,
    fromClub: String,
    fromCode: String,
    toClub: String,
    toCode: String,
    fee: Double
) = TransferCaseEntry(id, player, pos, window, year, fromClub, fromCode, toClub, toCode, fee)

/**
 * 190 authentic, high-profile football transfer cases (confirmed initial fees in €M).
 */
private val transferEntries: List<TransferCaseEntry> = listOf(
    // 1–20: Record-breakers & €100M+ blockbusters
    t("neymar_psg", "Neymar", "Forward", "Summer", "2017", "Barcelona", "BAR", "PSG", "PSG", 222.0),
    t("mbappe_psg", "Kylian Mbappé", "Forward", "Summer", "2018", "AS Monaco", "MON", "PSG", "PSG", 180.0),
    t("coutinho_barca", "Philippe Coutinho", "Midfielder", "Winter", "2018", "Liverpool", "LIV", "Barcelona", "BAR", 135.0),
    t("felix_atleti", "João Félix", "Forward", "Summer", "2019", "Benfica", "BEN", "Atlético", "ATM", 127.2),
    t("enzo_chelsea", "Enzo Fernández", "Midfielder", "Winter", "2023", "Benfica", "BEN", "Chelsea", "CHE", 121.0),
    t("griezmann_barca", "Antoine Griezmann", "Forward", "Summer", "2019", "Atlético", "ATM", "Barcelona", "BAR", 120.0),
    t("grealish_mci", "Jack Grealish", "Winger", "Summer", "2021", "Aston Villa", "AVL", "Man City", "MCI", 117.5),
    t("ronaldo_juve", "Cristiano Ronaldo", "Forward", "Summer", "2018", "Real Madrid", "RMA", "Juventus", "JUV", 117.0),
    t("rice_arsenal", "Declan Rice", "Midfielder", "Summer", "2023", "West Ham", "WHU", "Arsenal", "ARS", 116.6),
    t("caicedo_chelsea", "Moisés Caicedo", "Midfielder", "Summer", "2023", "Brighton", "BHA", "Chelsea", "CHE", 116.0),
    t("hazard_rma", "Eden Hazard", "Winger", "Summer", "2019", "Chelsea", "CHE", "Real Madrid", "RMA", 115.0),
    t("lukaku_chelsea", "Romelu Lukaku", "Striker", "Summer", "2021", "Inter Milan", "INT", "Chelsea", "CHE", 113.0),
    t("dembele_barca", "Ousmane Dembélé", "Winger", "Summer", "2017", "Dortmund", "BVB", "Barcelona", "BAR", 105.0),
    t("pogba_mun", "Paul Pogba", "Midfielder", "Summer", "2016", "Juventus", "JUV", "Man United", "MUN", 105.0),
    t("bellingham_rma", "Jude Bellingham", "Midfielder", "Summer", "2023", "Dortmund", "BVB", "Real Madrid", "RMA", 103.0),
    t("bale_rma", "Gareth Bale", "Winger", "Summer", "2013", "Tottenham", "TOT", "Real Madrid", "RMA", 101.0),
    t("kane_bayern", "Harry Kane", "Striker", "Summer", "2023", "Tottenham", "TOT", "Bayern", "BAY", 100.0),
    t("antony_mun", "Antony", "Winger", "Summer", "2022", "Ajax", "AJA", "Man United", "MUN", 95.0),
    t("ronaldo_rma", "Cristiano Ronaldo", "Forward", "Summer", "2009", "Man United", "MUN", "Real Madrid", "RMA", 94.0),
    t("gvardiol_mci", "Joško Gvardiol", "Defender", "Summer", "2023", "RB Leipzig", "RBL", "Man City", "MCI", 90.0),

    // 21–45: €75M – €90M moves
    t("neymar_hilal", "Neymar", "Forward", "Summer", "2023", "PSG", "PSG", "Al-Hilal", "HIL", 90.0),
    t("higuain_juve", "Gonzalo Higuaín", "Striker", "Summer", "2016", "Napoli", "NAP", "Juventus", "JUV", 90.0),
    t("neymar_barca", "Neymar", "Forward", "Summer", "2013", "Santos", "SAN", "Barcelona", "BAR", 88.0),
    t("maguire_mun", "Harry Maguire", "Defender", "Summer", "2019", "Leicester", "LEI", "Man United", "MUN", 87.0),
    t("de_jong_barca", "Frenkie de Jong", "Midfielder", "Summer", "2019", "Ajax", "AJA", "Barcelona", "BAR", 86.0),
    t("de_ligt_juve", "Matthijs de Ligt", "Defender", "Summer", "2019", "Ajax", "AJA", "Juventus", "JUV", 85.5),
    t("sancho_mun", "Jadon Sancho", "Winger", "Summer", "2021", "Dortmund", "BVB", "Man United", "MUN", 85.0),
    t("lukaku_mun", "Romelu Lukaku", "Striker", "Summer", "2017", "Everton", "EVE", "Man United", "MUN", 84.7),
    t("van_dijk_liv", "Virgil van Dijk", "Defender", "Winter", "2018", "Southampton", "SOU", "Liverpool", "LIV", 84.6),
    t("suarez_barca", "Luis Suárez", "Striker", "Summer", "2014", "Liverpool", "LIV", "Barcelona", "BAR", 81.7),
    t("vlahovic_juve", "Dušan Vlahović", "Striker", "Winter", "2022", "Fiorentina", "FIO", "Juventus", "JUV", 81.6),
    t("kepa_chelsea", "Kepa Arrizabalaga", "Goalkeeper", "Summer", "2018", "Athletic", "ATH", "Chelsea", "CHE", 80.0),
    t("pepe_arsenal", "Nicolas Pépé", "Winger", "Summer", "2019", "Lille", "LIL", "Arsenal", "ARS", 80.0),
    t("lucas_bayern", "Lucas Hernández", "Defender", "Summer", "2019", "Atlético", "ATM", "Bayern", "BAY", 80.0),
    t("tchouameni_rma", "Aurélien Tchouaméni", "Midfielder", "Summer", "2022", "AS Monaco", "MON", "Real Madrid", "RMA", 80.0),
    t("havertz_chelsea", "Kai Havertz", "Midfielder", "Summer", "2020", "Leverkusen", "B04", "Chelsea", "CHE", 80.0),
    t("nunez_liv", "Darwin Núñez", "Striker", "Summer", "2022", "Benfica", "BEN", "Liverpool", "LIV", 85.0),
    t("zidane_rma", "Zinedine Zidane", "Midfielder", "Summer", "2001", "Juventus", "JUV", "Real Madrid", "RMA", 77.5),
    t("de_bruyne_mci", "Kevin De Bruyne", "Midfielder", "Summer", "2015", "Wolfsburg", "WOB", "Man City", "MCI", 76.0),
    t("osimhen_nap", "Victor Osimhen", "Striker", "Summer", "2020", "Lille", "LIL", "Napoli", "NAP", 75.0),
    t("di_maria_mun", "Ángel Di María", "Winger", "Summer", "2014", "Real Madrid", "RMA", "Man United", "MUN", 75.0),
    t("james_rma", "James Rodríguez", "Midfielder", "Summer", "2014", "AS Monaco", "MON", "Real Madrid", "RMA", 75.0),
    t("havertz_ars", "Kai Havertz", "Forward", "Summer", "2023", "Chelsea", "CHE", "Arsenal", "ARS", 75.0),
    t("alvarez_atleti", "Julián Álvarez", "Forward", "Summer", "2024", "Man City", "MCI", "Atlético", "ATM", 75.0),
    t("hojlund_mun", "Rasmus Højlund", "Striker", "Summer", "2023", "Atalanta", "ATA", "Man United", "MUN", 73.9),

    // 46–75: €60M – €74M moves
    t("lukaku_inter", "Romelu Lukaku", "Striker", "Summer", "2019", "Man United", "MUN", "Inter Milan", "INT", 74.0),
    t("fofana_chelsea", "Wesley Fofana", "Defender", "Summer", "2022", "Leicester", "LEI", "Chelsea", "CHE", 80.4),
    t("mudryk_chelsea", "Mykhailo Mudryk", "Winger", "Winter", "2023", "Shakhtar", "SHA", "Chelsea", "CHE", 70.0),
    t("szoboszlai_liv", "Dominik Szoboszlai", "Midfielder", "Summer", "2023", "RB Leipzig", "RBL", "Liverpool", "LIV", 70.0),
    t("isak_newcastle", "Alexander Isak", "Striker", "Summer", "2022", "Sociedad", "RSO", "Newcastle", "NEW", 70.0),
    t("casemiro_mun", "Casemiro", "Midfielder", "Summer", "2022", "Real Madrid", "RMA", "Man United", "MUN", 70.6),
    t("rodri_mci", "Rodri", "Midfielder", "Summer", "2019", "Atlético", "ATM", "Man City", "MCI", 70.0),
    t("lemar_atleti", "Thomas Lemar", "Winger", "Summer", "2018", "AS Monaco", "MON", "Atlético", "ATM", 72.0),
    t("arthur_juve", "Arthur Melo", "Midfielder", "Summer", "2020", "Barcelona", "BAR", "Juventus", "JUV", 72.0),
    t("ibra_barca", "Zlatan Ibrahimović", "Striker", "Summer", "2009", "Inter Milan", "INT", "Barcelona", "BAR", 69.5),
    t("ruben_dias_mci", "Rúben Dias", "Defender", "Summer", "2020", "Benfica", "BEN", "Man City", "MCI", 71.6),
    t("hakimi_psg", "Achraf Hakimi", "Defender", "Summer", "2021", "Inter Milan", "INT", "PSG", "PSG", 68.0),
    t("mahrez_mci", "Riyad Mahrez", "Winger", "Summer", "2018", "Leicester", "LEI", "Man City", "MCI", 67.8),
    t("de_ligt_bayern", "Matthijs de Ligt", "Defender", "Summer", "2022", "Juventus", "JUV", "Bayern", "BAY", 67.0),
    t("kaka_rma", "Kaká", "Midfielder", "Summer", "2009", "AC Milan", "MIL", "Real Madrid", "RMA", 67.0),
    t("morata_chelsea", "Álvaro Morata", "Striker", "Summer", "2017", "Real Madrid", "RMA", "Chelsea", "CHE", 66.0),
    t("cucurella_che", "Marc Cucurella", "Defender", "Summer", "2022", "Brighton", "BHA", "Chelsea", "CHE", 65.3),
    t("cancelo_mci", "João Cancelo", "Defender", "Summer", "2019", "Juventus", "JUV", "Man City", "MCI", 65.0),
    t("laporte_mci", "Aymeric Laporte", "Defender", "Winter", "2018", "Athletic", "ATH", "Man City", "MCI", 65.0),
    t("solanke_spurs", "Dominic Solanke", "Striker", "Summer", "2024", "Bournemouth", "BOU", "Tottenham", "TOT", 64.3),
    t("cavani_psg", "Edinson Cavani", "Striker", "Summer", "2013", "Napoli", "NAP", "PSG", "PSG", 64.5),
    t("mount_mun", "Mason Mount", "Midfielder", "Summer", "2023", "Chelsea", "CHE", "Man United", "MUN", 64.2),
    t("tonali_new", "Sandro Tonali", "Midfielder", "Summer", "2023", "AC Milan", "MIL", "Newcastle", "NEW", 64.0),
    t("pulisic_che", "Christian Pulisic", "Winger", "Winter", "2019", "Dortmund", "BVB", "Chelsea", "CHE", 64.0),
    t("aubameyang_ars", "Pierre-Emerick Aubameyang", "Striker", "Winter", "2018", "Dortmund", "BVB", "Arsenal", "ARS", 63.7),
    t("sterling_mci", "Raheem Sterling", "Winger", "Summer", "2015", "Liverpool", "LIV", "Man City", "MCI", 63.7),
    t("di_maria_psg", "Ángel Di María", "Winger", "Summer", "2015", "Man United", "MUN", "PSG", "PSG", 63.0),
    t("alisson_liv", "Alisson Becker", "Goalkeeper", "Summer", "2018", "AS Roma", "ROM", "Liverpool", "LIV", 62.5),
    t("leny_yoro_mun", "Leny Yoro", "Defender", "Summer", "2024", "Lille", "LIL", "Man United", "MUN", 62.0),
    t("la_avia_che", "Roméo Lavia", "Midfielder", "Summer", "2023", "Southampton", "SOU", "Chelsea", "CHE", 62.1),

    // 76–110: €45M – €61M moves
    t("bruno_mun", "Bruno Fernandes", "Midfielder", "Winter", "2020", "Sporting CP", "SCP", "Man United", "MUN", 65.0),
    t("haaland_mci", "Erling Haaland", "Striker", "Summer", "2022", "Dortmund", "BVB", "Man City", "MCI", 60.0),
    t("figo_rma", "Luís Figo", "Winger", "Summer", "2000", "Barcelona", "BAR", "Real Madrid", "RMA", 60.0),
    t("falcao_monaco", "Radamel Falcao", "Striker", "Summer", "2013", "Atlético", "ATM", "AS Monaco", "MON", 60.0),
    t("ndombele_spurs", "Tanguy Ndombélé", "Midfielder", "Summer", "2019", "Lyon", "LYO", "Tottenham", "TOT", 62.0),
    t("jovic_rma", "Luka Jović", "Striker", "Summer", "2019", "Frankfurt", "SGE", "Real Madrid", "RMA", 63.0),
    t("keita_liv", "Naby Keïta", "Midfielder", "Summer", "2018", "RB Leipzig", "RBL", "Liverpool", "LIV", 60.0),
    t("martial_mun", "Anthony Martial", "Forward", "Summer", "2015", "AS Monaco", "MON", "Man United", "MUN", 60.0),
    t("oscar_shanghai", "Oscar", "Midfielder", "Winter", "2017", "Chelsea", "CHE", "Shanghai", "SIP", 60.0),
    t("pedro_neto_che", "Pedro Neto", "Winger", "Summer", "2024", "Wolves", "WOL", "Chelsea", "CHE", 60.0),
    t("joao_neves_psg", "João Neves", "Midfielder", "Summer", "2024", "Benfica", "BEN", "PSG", "PSG", 59.9),
    t("nkunku_che", "Christopher Nkunku", "Forward", "Summer", "2023", "RB Leipzig", "RBL", "Chelsea", "CHE", 60.0),
    t("doku_mci", "Jérémy Doku", "Winger", "Summer", "2023", "Rennes", "REN", "Man City", "MCI", 60.0),
    t("ugarte_psg", "Manuel Ugarte", "Midfielder", "Summer", "2023", "Sporting CP", "SCP", "PSG", "PSG", 60.0),
    t("pjanic_barca", "Miralem Pjanić", "Midfielder", "Summer", "2020", "Juventus", "JUV", "Barcelona", "BAR", 60.0),
    t("torres_chelsea", "Fernando Torres", "Striker", "Winter", "2011", "Liverpool", "LIV", "Chelsea", "CHE", 58.5),
    t("raphinha_barca", "Raphinha", "Winger", "Summer", "2022", "Leeds Utd", "LEE", "Barcelona", "BAR", 58.0),
    t("richarlison_tot", "Richarlison", "Forward", "Summer", "2022", "Everton", "EVE", "Tottenham", "TOT", 58.0),
    t("ben_white_ars", "Ben White", "Defender", "Summer", "2021", "Brighton", "BHA", "Arsenal", "ARS", 58.5),
    t("mendy_mci", "Benjamin Mendy", "Defender", "Summer", "2017", "AS Monaco", "MON", "Man City", "MCI", 57.5),
    t("lisandro_mun", "Lisandro Martínez", "Defender", "Summer", "2022", "Ajax", "AJA", "Man United", "MUN", 57.4),
    t("jorginho_che", "Jorginho", "Midfielder", "Summer", "2018", "Napoli", "NAP", "Chelsea", "CHE", 57.0),
    t("crespo_lazio", "Hernán Crespo", "Striker", "Summer", "2000", "Parma", "PAR", "Lazio", "LAZ", 56.8),
    t("sterling_che", "Raheem Sterling", "Winger", "Summer", "2022", "Man City", "MCI", "Chelsea", "CHE", 56.2),
    t("stones_mci", "John Stones", "Defender", "Summer", "2016", "Everton", "EVE", "Man City", "MCI", 55.6),
    t("olmo_barca", "Dani Olmo", "Midfielder", "Summer", "2024", "RB Leipzig", "RBL", "Barcelona", "BAR", 55.0),
    t("ferran_barca", "Ferran Torres", "Forward", "Winter", "2022", "Man City", "MCI", "Barcelona", "BAR", 55.0),
    t("onana_mun", "André Onana", "Goalkeeper", "Summer", "2023", "Inter Milan", "INT", "Man United", "MUN", 52.5),
    t("werner_chelsea", "Timo Werner", "Striker", "Summer", "2020", "RB Leipzig", "RBL", "Chelsea", "CHE", 53.0),
    t("lacazette_ars", "Alexandre Lacazette", "Striker", "Summer", "2017", "Lyon", "LYO", "Arsenal", "ARS", 53.0),
    t("walker_mci", "Kyle Walker", "Defender", "Summer", "2017", "Tottenham", "TOT", "Man City", "MCI", 52.7),
    t("buffon_juve", "Gianluigi Buffon", "Goalkeeper", "Summer", "2001", "Parma", "PAR", "Juventus", "JUV", 52.8),
    t("olise_bayern", "Michael Olise", "Winger", "Summer", "2024", "C. Palace", "CRY", "Bayern", "BAY", 53.0),
    t("gabriel_jesus_ars", "Gabriel Jesus", "Striker", "Summer", "2022", "Man City", "MCI", "Arsenal", "ARS", 52.2),
    t("sane_mci", "Leroy Sané", "Winger", "Summer", "2016", "Schalke 04", "S04", "Man City", "MCI", 52.0),

    // 111–145: €35M – €51M moves
    t("palhinha_bayern", "João Palhinha", "Midfielder", "Summer", "2024", "Fulham", "FUL", "Bayern", "BAY", 51.0),
    t("kounde_barca", "Jules Koundé", "Defender", "Summer", "2022", "Sevilla", "SEV", "Barcelona", "BAR", 50.0),
    t("partey_arsenal", "Thomas Partey", "Midfielder", "Summer", "2020", "Atlético", "ATM", "Arsenal", "ARS", 50.0),
    t("bernardo_mci", "Bernardo Silva", "Midfielder", "Summer", "2017", "AS Monaco", "MON", "Man City", "MCI", 50.0),
    t("david_luiz_psg", "David Luiz", "Defender", "Summer", "2014", "Chelsea", "CHE", "PSG", "PSG", 49.5),
    t("militao_rma", "Éder Militão", "Defender", "Summer", "2019", "FC Porto", "POR", "Real Madrid", "RMA", 50.0),
    t("kim_bayern", "Kim Min-jae", "Defender", "Summer", "2023", "Napoli", "NAP", "Bayern", "BAY", 50.0),
    t("dembele_psg", "Ousmane Dembélé", "Winger", "Summer", "2023", "Barcelona", "BAR", "PSG", "PSG", 50.0),
    t("chilwell_che", "Ben Chilwell", "Defender", "Summer", "2020", "Leicester", "LEI", "Chelsea", "CHE", 50.2),
    t("wan_bissaka_mun", "Aaron Wan-Bissaka", "Defender", "Summer", "2019", "C. Palace", "CRY", "Man United", "MUN", 55.0),
    t("sigurdsson_eve", "Gylfi Sigurðsson", "Midfielder", "Summer", "2017", "Swansea", "SWA", "Everton", "EVE", 49.4),
    t("sane_bayern", "Leroy Sané", "Winger", "Summer", "2020", "Man City", "MCI", "Bayern", "BAY", 49.0),
    t("mendy_rma", "Ferland Mendy", "Defender", "Summer", "2019", "Lyon", "LYO", "Real Madrid", "RMA", 48.0),
    t("ozil_arsenal", "Mesut Özil", "Midfielder", "Summer", "2013", "Real Madrid", "RMA", "Arsenal", "ARS", 47.0),
    t("palmer_che", "Cole Palmer", "Midfielder", "Summer", "2023", "Man City", "MCI", "Chelsea", "CHE", 47.0),
    t("maddison_tot", "James Maddison", "Midfielder", "Summer", "2023", "Leicester", "LEI", "Tottenham", "TOT", 46.3),
    t("ronaldo_r9_rma", "Ronaldo Nazário", "Striker", "Summer", "2002", "Inter Milan", "INT", "Real Madrid", "RMA", 45.0),
    t("vinicius_rma", "Vinícius Júnior", "Winger", "Summer", "2018", "Flamengo", "FLA", "Real Madrid", "RMA", 45.0),
    t("rodrygo_rma", "Rodrygo", "Winger", "Summer", "2019", "Santos", "SAN", "Real Madrid", "RMA", 45.0),
    t("lewandowski_bar", "Robert Lewandowski", "Striker", "Summer", "2022", "Bayern", "BAY", "Barcelona", "BAR", 45.0),
    t("fabinho_liv", "Fabinho", "Midfielder", "Summer", "2018", "AS Monaco", "MON", "Liverpool", "LIV", 45.0),
    t("kovacic_che", "Mateo Kovačić", "Midfielder", "Summer", "2019", "Real Madrid", "RMA", "Chelsea", "CHE", 45.0),
    t("luis_diaz_liv", "Luis Díaz", "Winger", "Winter", "2022", "FC Porto", "POR", "Liverpool", "LIV", 47.0),
    t("calafiori_ars", "Riccardo Calafiori", "Defender", "Summer", "2024", "Bologna", "BOL", "Arsenal", "ARS", 45.0),
    t("de_ligt_mun", "Matthijs de Ligt", "Defender", "Summer", "2024", "Bayern", "BAY", "Man United", "MUN", 45.0),
    t("shevchenko_che", "Andriy Shevchenko", "Striker", "Summer", "2006", "AC Milan", "MIL", "Chelsea", "CHE", 43.9),
    t("matic_mun", "Nemanja Matić", "Midfielder", "Summer", "2017", "Chelsea", "CHE", "Man United", "MUN", 44.7),
    t("jota_liv", "Diogo Jota", "Forward", "Summer", "2020", "Wolves", "WOL", "Liverpool", "LIV", 44.7),
    t("mata_mun", "Juan Mata", "Midfielder", "Winter", "2014", "Chelsea", "CHE", "Man United", "MUN", 44.7),
    t("gakpo_liv", "Cody Gakpo", "Forward", "Winter", "2023", "PSV", "PSV", "Liverpool", "LIV", 42.0),
    t("mac_allister_liv", "Alexis Mac Allister", "Midfielder", "Summer", "2023", "Brighton", "BHA", "Liverpool", "LIV", 42.0),
    t("salah_liv", "Mohamed Salah", "Winger", "Summer", "2017", "AS Roma", "ROM", "Liverpool", "LIV", 42.0),
    t("pastore_psg", "Javier Pastore", "Midfielder", "Summer", "2011", "Palermo", "PAL", "PSG", "PSG", 42.0),
    t("thiago_silva_psg", "Thiago Silva", "Defender", "Summer", "2012", "AC Milan", "MIL", "PSG", "PSG", 42.0),
    t("sanchez_ars", "Alexis Sánchez", "Forward", "Summer", "2014", "Barcelona", "BAR", "Arsenal", "ARS", 42.5),

    // 146–170: €7M – €41M iconic bargains & stars
    t("mane_liv", "Sadio Mané", "Winger", "Summer", "2016", "Southampton", "SOU", "Liverpool", "LIV", 41.2),
    t("vitinha_psg", "Vitinha", "Midfielder", "Summer", "2022", "FC Porto", "POR", "PSG", "PSG", 41.5),
    t("ake_mci", "Nathan Aké", "Defender", "Summer", "2020", "Bournemouth", "BOU", "Man City", "MCI", 45.3),
    t("ziyech_che", "Hakim Ziyech", "Winger", "Summer", "2020", "Ajax", "AJA", "Chelsea", "CHE", 40.0),
    t("ederson_mci", "Ederson", "Goalkeeper", "Summer", "2017", "Benfica", "BEN", "Man City", "MCI", 40.0),
    t("aguero_mci", "Sergio Agüero", "Striker", "Summer", "2011", "Atlético", "ATM", "Man City", "MCI", 40.0),
    t("villa_barca", "David Villa", "Striker", "Summer", "2010", "Valencia", "VAL", "Barcelona", "BAR", 40.0),
    t("javi_martinez_bay", "Javi Martínez", "Midfielder", "Summer", "2012", "Athletic", "ATH", "Bayern", "BAY", 40.0),
    t("firmino_liv", "Roberto Firmino", "Forward", "Summer", "2015", "Hoffenheim", "TSG", "Liverpool", "LIV", 41.0),
    t("timber_ars", "Jurriën Timber", "Defender", "Summer", "2023", "Ajax", "AJA", "Arsenal", "ARS", 40.0),
    t("gravenberch_liv", "Ryan Gravenberch", "Midfielder", "Summer", "2023", "Bayern", "BAY", "Liverpool", "LIV", 40.0),
    t("drogba_che", "Didier Drogba", "Striker", "Summer", "2004", "Marseille", "OM", "Chelsea", "CHE", 38.5),
    t("beckham_rma", "David Beckham", "Midfielder", "Summer", "2003", "Man United", "MUN", "Real Madrid", "RMA", 37.5),
    t("gotze_bayern", "Mario Götze", "Midfielder", "Summer", "2013", "Dortmund", "BVB", "Bayern", "BAY", 37.0),
    t("rooney_mun", "Wayne Rooney", "Forward", "Summer", "2004", "Everton", "EVE", "Man United", "MUN", 37.0),
    t("benzema_rma", "Karim Benzema", "Striker", "Summer", "2009", "Lyon", "LYO", "Real Madrid", "RMA", 35.0),
    t("courtois_rma", "Thibaut Courtois", "Goalkeeper", "Summer", "2018", "Chelsea", "CHE", "Real Madrid", "RMA", 35.0),
    t("odegaard_ars", "Martin Ødegaard", "Midfielder", "Summer", "2021", "Real Madrid", "RMA", "Arsenal", "ARS", 35.0),
    t("hazard_che", "Eden Hazard", "Winger", "Summer", "2012", "Lille", "LIL", "Chelsea", "CHE", 35.0),
    t("modric_rma", "Luka Modrić", "Midfielder", "Summer", "2012", "Tottenham", "TOT", "Real Madrid", "RMA", 35.0),
    t("kante_che", "N'Golo Kanté", "Midfielder", "Summer", "2016", "Leicester", "LEI", "Chelsea", "CHE", 35.8),
    t("ronaldinho_bar", "Ronaldinho", "Forward", "Summer", "2003", "PSG", "PSG", "Barcelona", "BAR", 32.2),
    t("camavinga_rma", "Eduardo Camavinga", "Midfielder", "Summer", "2021", "Rennes", "REN", "Real Madrid", "RMA", 31.0),
    t("son_spurs", "Son Heung-min", "Winger", "Summer", "2015", "Leverkusen", "B04", "Tottenham", "TOT", 30.0),
    t("neuer_bayern", "Manuel Neuer", "Goalkeeper", "Summer", "2011", "Schalke 04", "S04", "Bayern", "BAY", 30.0),

    // 171–190: Additional confirmed high-profile transfers
    t("kolo_muani_psg", "Randal Kolo Muani", "Striker", "Summer", "2023", "Frankfurt", "SGE", "PSG", "PSG", 95.0),
    t("marmoush_mci", "Omar Marmoush", "Forward", "Winter", "2025", "Frankfurt", "SGE", "Man City", "MCI", 75.0),
    t("kvara_psg", "Khvicha Kvaratskhelia", "Winger", "Winter", "2025", "Napoli", "NAP", "PSG", "PSG", 70.0),
    t("goncalo_ramos_psg", "Gonçalo Ramos", "Striker", "Summer", "2023", "Benfica", "BEN", "PSG", "PSG", 65.0),
    t("matheus_nunes_mci", "Matheus Nunes", "Midfielder", "Summer", "2023", "Wolves", "WOL", "Man City", "MCI", 62.0),
    t("amadou_onana_avl", "Amadou Onana", "Midfielder", "Summer", "2024", "Everton", "EVE", "Aston Villa", "AVL", 59.3),
    t("diaby_villa", "Moussa Diaby", "Winger", "Summer", "2023", "Leverkusen", "B04", "Aston Villa", "AVL", 55.0),
    t("brennan_johnson_tot", "Brennan Johnson", "Winger", "Summer", "2023", "N. Forest", "NFO", "Tottenham", "TOT", 55.0),
    t("koopmeiners_juve", "Teun Koopmeiners", "Midfielder", "Summer", "2024", "Atalanta", "ATA", "Juventus", "JUV", 54.7),
    t("doue_psg", "Désiré Doué", "Winger", "Summer", "2024", "Rennes", "REN", "PSG", "PSG", 50.0),
    t("endrick_rma", "Endrick", "Striker", "Summer", "2024", "Palmeiras", "PAL", "Real Madrid", "RMA", 47.5),
    t("zirkzee_mun", "Joshua Zirkzee", "Striker", "Summer", "2024", "Bologna", "BOL", "Man United", "MUN", 42.5),
    t("openda_rbl", "Loïs Openda", "Striker", "Summer", "2023", "RC Lens", "LEN", "RB Leipzig", "RBL", 40.0),
    t("pedro_porro_tot", "Pedro Porro", "Defender", "Summer", "2023", "Sporting CP", "SCP", "Tottenham", "TOT", 40.0),
    t("van_de_ven_tot", "Micky van de Ven", "Defender", "Summer", "2023", "Wolfsburg", "WOB", "Tottenham", "TOT", 40.0),
    t("pau_torres_avl", "Pau Torres", "Defender", "Summer", "2023", "Villarreal", "VIL", "Aston Villa", "AVL", 33.0),
    t("barella_inter", "Nicolò Barella", "Midfielder", "Summer", "2020", "Cagliari", "CAG", "Inter Milan", "INT", 32.5),
    t("ribery_bayern", "Franck Ribéry", "Winger", "Summer", "2007", "Marseille", "OM", "Bayern", "BAY", 30.0),
    t("kroos_rma", "Toni Kroos", "Midfielder", "Summer", "2014", "Bayern", "BAY", "Real Madrid", "RMA", 25.0),
    t("thiago_liv", "Thiago Alcântara", "Midfielder", "Summer", "2020", "Bayern", "BAY", "Liverpool", "LIV", 22.0)
)

private fun findBracketIndex(feeMillions: Double): Int {
    val idx = feeBrackets.indexOfFirst {
        feeMillions >= it.minInclusive && feeMillions < it.maxExclusive
    }
    return if (idx >= 0) idx else feeBrackets.lastIndex
}

private fun buildRandomFeeOptions(
    correctIndex: Int,
    random: Random
): List<String> {
    // Prefer nearby brackets (within ±5 tiers) for realistic difficulty, chosen randomly
    val nearbyIndices = feeBrackets.indices
        .filter { it != correctIndex && abs(it - correctIndex) <= 5 }
        .shuffled(random)

    val distractors = if (nearbyIndices.size >= 3) {
        nearbyIndices.take(3)
    } else {
        val remaining = feeBrackets.indices
            .filter { it != correctIndex && it !in nearbyIndices }
            .shuffled(random)
        (nearbyIndices + remaining).take(3)
    }

    return (distractors + correctIndex)
        .map { feeBrackets[it].label }
        .shuffled(random)
}

private fun formatFeeMillions(fee: Double): String {
    val roundedInt = fee.toInt()
    return if (fee == roundedInt.toDouble()) {
        "€${roundedInt}M"
    } else {
        "€${fee}M"
    }
}

private fun computePlayerInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "PL"
    }
}

private fun TransferCaseEntry.toQuestion(random: Random): TransferQuestion {
    val correctIdx = findBracketIndex(feeMillions)
    val correctRange = feeBrackets[correctIdx].label
    return TransferQuestion(
        id = id,
        playerName = playerName,
        playerInitials = computePlayerInitials(playerName),
        position = position,
        windowLabel = "$window $year",
        year = year,
        fromClub = fromClub,
        fromClubCode = fromCode,
        toClub = toClub,
        toClubCode = toCode,
        confirmedFeeLabel = formatFeeMillions(feeMillions),
        correctRange = correctRange,
        options = buildRandomFeeOptions(correctIdx, random)
    )
}

/**
 * Builds all 190 transfer fee questions with freshly randomized options.
 */
fun generateTransferQuestions(
    random: Random = Random(System.nanoTime())
): List<TransferQuestion> = transferEntries.map { it.toQuestion(random) }

/**
 * Selects [count] random transfer cases out of the 190 pool, each with 3 freshly
 * randomized distractor fee ranges.
 */
fun generateTransferRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<TransferQuestion> =
    transferEntries
        .shuffled(random)
        .take(count)
        .map { it.toQuestion(random) }

val transferQuestions: List<TransferQuestion>
    get() = generateTransferQuestions()
