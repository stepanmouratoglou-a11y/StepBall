package com.stepan.stepball.data

import com.stepan.stepball.model.ScoreQuestion
import kotlin.random.Random

private data class ScoreMatchEntry(
    val id: String,
    val competition: String,
    val stage: String,
    val year: String,
    val venue: String,
    val homeTeam: String,
    val homeCode: String,
    val awayTeam: String,
    val awayCode: String,
    val homeGoals: Int,
    val awayGoals: Int,
    val note: String,
    val clue: String,
    val homeColor: Long = 0xFF950A1A,
    val awayColor: Long = 0xFF1D4ED8
)

private fun s(
    id: String,
    comp: String,
    stage: String,
    year: String,
    venue: String,
    home: String,
    hc: String,
    away: String,
    ac: String,
    hg: Int,
    ag: Int,
    note: String,
    clue: String,
    homeColor: Long = 0xFF950A1A,
    awayColor: Long = 0xFF1D4ED8
) = ScoreMatchEntry(id, comp, stage, year, venue, home, hc, away, ac, hg, ag, note, clue, homeColor, awayColor)

/**
 * 120 iconic historical football matches spanning UCL Finals & Semi-Finals,
 * World Cup, Europa League, Euros, Copa América, and FA Cup Finals (through 2026).
 */
private val scoreMatchEntries: List<ScoreMatchEntry> = listOf(
    // ===== CHAMPIONS LEAGUE FINALS (24) =====
    s("ucl_f_2026", "Champions League", "Final", "2026", "Puskás Aréna, Budapest", "PSG", "PSG", "Arsenal", "ARS", 1, 1, "PSG won 4–3 on penalties", "The final went all the way to a penalty shootout after 120 minutes.", 0xFF004170, 0xFFEF0107),
    s("ucl_f_2025", "Champions League", "Final", "2025", "Allianz Arena, Munich", "PSG", "PSG", "Inter Milan", "INT", 5, 0, "Largest UCL final margin ever", "Désiré Doué starred in the most one-sided European Cup final in history.", 0xFF004170, 0xFF010E80),
    s("ucl_f_2024", "Champions League", "Final", "2024", "Wembley, London", "Bor. Dortmund", "BVB", "Real Madrid", "RMA", 0, 2, "Carvajal & Vinícius Jr. scored", "Two late second-half goals sealed Los Blancos' 15th European Cup.", 0xFFE6B800, 0xFF1F1B1A),
    s("ucl_f_2023", "Champions League", "Final", "2023", "Atatürk Stadium, Istanbul", "Man City", "MCI", "Inter Milan", "INT", 1, 0, "Rodri's 68th-min winner", "A single second-half strike completed Manchester City's treble.", 0xFF6CABDD, 0xFF010E80),
    s("ucl_f_2022", "Champions League", "Final", "2022", "Stade de France, Paris", "Liverpool", "LIV", "Real Madrid", "RMA", 0, 1, "Vinícius Jr. • Courtois MOTM", "A lone tap-in at the back post beat 9 brilliant Courtois saves.", 0xFFC8102E, 0xFF1F1B1A),
    s("ucl_f_2021", "Champions League", "Final", "2021", "Estádio do Dragão, Porto", "Man City", "MCI", "Chelsea", "CHE", 0, 1, "Kai Havertz winner (42')", "Chelsea won an all-English final with a single first-half goal.", 0xFF6CABDD, 0xFF034694),
    s("ucl_f_2020", "Champions League", "Final", "2020", "Estádio da Luz, Lisbon", "PSG", "PSG", "Bayern Munich", "BAY", 0, 1, "Kingsley Coman header (59')", "A former PSG academy winger decided the closed-doors Lisbon final.", 0xFF004170, 0xFFDC052D),
    s("ucl_f_2019", "Champions League", "Final", "2019", "Metropolitano, Madrid", "Tottenham", "TOT", "Liverpool", "LIV", 0, 2, "Salah pen (2') & Origi (87')", "An early penalty and a late clincher secured Liverpool's 6th title.", 0xFF132257, 0xFFC8102E),
    s("ucl_f_2018", "Champions League", "Final", "2018", "NSC Olimpiyskiy, Kyiv", "Real Madrid", "RMA", "Liverpool", "LIV", 3, 1, "Gareth Bale overhead kick", "Bale came off the bench to score twice, including an iconic bicycle kick.", 0xFF1F1B1A, 0xFFC8102E),
    s("ucl_f_2017", "Champions League", "Final", "2017", "Principality Stadium, Cardiff", "Juventus", "JUV", "Real Madrid", "RMA", 1, 4, "Mandžukić volley • CR7 brace", "After a 1–1 first half, Real Madrid blew Juventus away with 3 after the break.", 0xFF111111, 0xFF4A148C),
    s("ucl_f_2016", "Champions League", "Final", "2016", "San Siro, Milan", "Real Madrid", "RMA", "Atlético Madrid", "ATM", 1, 1, "Real Madrid won 5–3 on pens", "Ramos and Carrasco traded goals before a penalty shootout drama.", 0xFF1F1B1A, 0xFFCB3524),
    s("ucl_f_2015", "Champions League", "Final", "2015", "Olympiastadion, Berlin", "Juventus", "JUV", "FC Barcelona", "BAR", 1, 3, "Rakitić, Suárez & Neymar", "Barcelona sealed their second treble with a late Neymar stoppage-time goal.", 0xFF111111, 0xFF004D98),
    s("ucl_f_2014", "Champions League", "Final", "2014", "Estádio da Luz, Lisbon", "Real Madrid", "RMA", "Atlético Madrid", "ATM", 4, 1, "La Décima (a.e.t.)", "Ramos equalized at 92:48 before Madrid scored three in extra time.", 0xFF1F1B1A, 0xFFCB3524),
    s("ucl_f_2013", "Champions League", "Final", "2013", "Wembley, London", "Bor. Dortmund", "BVB", "Bayern Munich", "BAY", 1, 2, "Arjen Robben 89th-min winner", "Der Klassiker at Wembley was settled in the final minute.", 0xFFE6B800, 0xFFDC052D),
    s("ucl_f_2012", "Champions League", "Final", "2012", "Allianz Arena, Munich", "Bayern Munich", "BAY", "Chelsea", "CHE", 1, 1, "Chelsea won 4–3 on pens", "Drogba's 88th-minute header forced extra time and penalties in Munich.", 0xFFDC052D, 0xFF034694),
    s("ucl_f_2011", "Champions League", "Final", "2011", "Wembley, London", "FC Barcelona", "BAR", "Man United", "MUN", 3, 1, "MVP: Lionel Messi", "Pedro, Messi, and Villa outscored Wayne Rooney at Wembley.", 0xFF004D98, 0xFFDA291C),
    s("ucl_f_2010", "Champions League", "Final", "2010", "Santiago Bernabéu, Madrid", "Bayern Munich", "BAY", "Inter Milan", "INT", 0, 2, "Diego Milito brace", "Mourinho's Inter clinched the treble with a striker's clinical double.", 0xFFDC052D, 0xFF010E80),
    s("ucl_f_2009", "Champions League", "Final", "2009", "Stadio Olimpico, Rome", "FC Barcelona", "BAR", "Man United", "MUN", 2, 0, "Eto'o & Messi header", "Guardiola's Barça shut out Man United with a classic two-goal display.", 0xFF004D98, 0xFFDA291C),
    s("ucl_f_2008", "Champions League", "Final", "2008", "Luzhniki Stadium, Moscow", "Man United", "MUN", "Chelsea", "CHE", 1, 1, "Man Utd won 6–5 on pens", "Ronaldo and Lampard traded first-half goals in the Moscow rain.", 0xFFDA291C, 0xFF034694),
    s("ucl_f_2007", "Champions League", "Final", "2007", "Olympic Stadium, Athens", "AC Milan", "MIL", "Liverpool", "LIV", 2, 1, "Pippo Inzaghi double", "Milan avenged Istanbul with a late Kuyt goal making it nervous.", 0xFFFB090B, 0xFFC8102E),
    s("ucl_f_2006", "Champions League", "Final", "2006", "Stade de France, Paris", "FC Barcelona", "BAR", "Arsenal", "ARS", 2, 1, "Eto'o & Belletti comeback", "10-man Arsenal led until two goals in the final 15 minutes.", 0xFF004D98, 0xFFEF0107),
    s("ucl_f_2005", "Champions League", "Final", "2005", "Atatürk Stadium, Istanbul", "AC Milan", "MIL", "Liverpool", "LIV", 3, 3, "Miracle of Istanbul (LIV pens)", "Liverpool came back from 3 goals down in 6 unforgettable minutes.", 0xFFFB090B, 0xFFC8102E),
    s("ucl_f_2004", "Champions League", "Final", "2004", "Arena AufSchalke, Gelsenkirchen", "AS Monaco", "MON", "FC Porto", "POR", 0, 3, "Mourinho's breakout triumph", "Porto cruised comfortably to lift the trophy without conceding.", 0xFFE2001A, 0xFF004494),
    s("ucl_f_1999", "Champions League", "Final", "1999", "Camp Nou, Barcelona", "Man United", "MUN", "Bayern Munich", "BAY", 2, 1, "Sheringham & Solskjær (91', 93')", "Two injury-time corners flipped the treble final upside down.", 0xFFDA291C, 0xFFDC052D),

    // ===== CHAMPIONS LEAGUE SEMI-FINALS (18) =====
    s("ucl_sf_2025_int_bar", "Champions League", "Semi-Final (2nd Leg)", "2025", "San Siro, Milan", "Inter Milan", "INT", "FC Barcelona", "BAR", 4, 3, "7–6 aggregate thriller (a.e.t.)", "Frattesi struck in extra time to settle a classic seven-goal match.", 0xFF010E80, 0xFF004D98),
    s("ucl_sf_2025_bar_int", "Champions League", "Semi-Final (1st Leg)", "2025", "Montjuïc, Barcelona", "FC Barcelona", "BAR", "Inter Milan", "INT", 3, 3, "Dumfries brace & Yamal stunner", "Six goals split evenly in a breathless first leg.", 0xFF004D98, 0xFF010E80),
    s("ucl_sf_2024_rma_bay", "Champions League", "Semi-Final (2nd Leg)", "2024", "Santiago Bernabéu, Madrid", "Real Madrid", "RMA", "Bayern Munich", "BAY", 2, 1, "Joselu brace (88', 91')", "Davies scored first before Joselu's shock late double.", 0xFF1F1B1A, 0xFFDC052D),
    s("ucl_sf_2024_bay_rma", "Champions League", "Semi-Final (1st Leg)", "2024", "Allianz Arena, Munich", "Bayern Munich", "BAY", "Real Madrid", "RMA", 2, 2, "Vinícius Jr. brace in Munich", "A thrilling draw set up the Bernabéu decider.", 0xFFDC052D, 0xFF1F1B1A),
    s("ucl_sf_2023_mci_rma", "Champions League", "Semi-Final (2nd Leg)", "2023", "Etihad, Manchester", "Man City", "MCI", "Real Madrid", "RMA", 4, 0, "Bernardo Silva brace", "Guardiola's side completely overwhelmed the defending champions.", 0xFF6CABDD, 0xFF1F1B1A),
    s("ucl_sf_2022_rma_mci", "Champions League", "Semi-Final (2nd Leg)", "2022", "Santiago Bernabéu, Madrid", "Real Madrid", "RMA", "Man City", "MCI", 3, 1, "Rodrygo 90' & 91' miracle", "City led until Rodrygo struck twice in stoppage time.", 0xFF1F1B1A, 0xFF6CABDD),
    s("ucl_sf_2022_mci_rma", "Champions League", "Semi-Final (1st Leg)", "2022", "Etihad, Manchester", "Man City", "MCI", "Real Madrid", "RMA", 4, 3, "7-goal classic at the Etihad", "Benzema's Panenka kept Madrid alive in a wild shootout.", 0xFF6CABDD, 0xFF1F1B1A),
    s("ucl_sf_2021_che_rma", "Champions League", "Semi-Final (2nd Leg)", "2021", "Stamford Bridge, London", "Chelsea", "CHE", "Real Madrid", "RMA", 2, 0, "Werner & Mount goals", "Chelsea comfortably booked their place in Porto.", 0xFF034694, 0xFF1F1B1A),
    s("ucl_sf_2020_rbl_psg", "Champions League", "Semi-Final", "2020", "Estádio da Luz, Lisbon", "RB Leipzig", "RBL", "PSG", "PSG", 0, 3, "Di María starred (1G, 2A)", "PSG kept a clean sheet in their single-leg semi-final.", 0xFFDD0741, 0xFF004170),
    s("ucl_sf_2019_liv_bar", "Champions League", "Semi-Final (2nd Leg)", "2019", "Anfield, Liverpool", "Liverpool", "LIV", "FC Barcelona", "BAR", 4, 0, "Corner taken quickly, Origi!", "One of the greatest comebacks in European football history.", 0xFFC8102E, 0xFF004D98),
    s("ucl_sf_2019_aja_tot", "Champions League", "Semi-Final (2nd Leg)", "2019", "Johan Cruyff Arena, Amsterdam", "Ajax", "AJA", "Tottenham", "TOT", 2, 3, "Lucas Moura 96' hat-trick", "Tottenham overturned a 2–0 halftime deficit to win on away goals.", 0xFFD2122E, 0xFF132257),
    s("ucl_sf_2019_bar_liv", "Champions League", "Semi-Final (1st Leg)", "2019", "Camp Nou, Barcelona", "FC Barcelona", "BAR", "Liverpool", "LIV", 3, 0, "Messi free-kick masterpiece", "Messi scored twice including a 30-yard stunner.", 0xFF004D98, 0xFFC8102E),
    s("ucl_sf_2018_rom_liv", "Champions League", "Semi-Final (2nd Leg)", "2018", "Stadio Olimpico, Rome", "AS Roma", "ROM", "Liverpool", "LIV", 4, 2, "Liverpool advanced 7–6 agg", "Roma won the night with four goals but came up one short.", 0xFF8E1F2F, 0xFFC8102E),
    s("ucl_sf_2018_liv_rom", "Champions League", "Semi-Final (1st Leg)", "2018", "Anfield, Liverpool", "Liverpool", "LIV", "AS Roma", "ROM", 5, 2, "Salah, Firmino & Mané ran riot", "Liverpool raced to 5–0 before two late away goals.", 0xFFC8102E, 0xFF8E1F2F),
    s("ucl_sf_2014_bay_rma", "Champions League", "Semi-Final (2nd Leg)", "2014", "Allianz Arena, Munich", "Bayern Munich", "BAY", "Real Madrid", "RMA", 0, 4, "Ramos & Ronaldo braces", "Madrid stunned Guardiola's Bayern with four unanswered goals in Munich.", 0xFFDC052D, 0xFF1F1B1A),
    s("ucl_sf_2013_bvb_rma", "Champions League", "Semi-Final (1st Leg)", "2013", "Westfalenstadion, Dortmund", "Bor. Dortmund", "BVB", "Real Madrid", "RMA", 4, 1, "Lewandowski 4-goal haul", "One striker put four past Real Madrid in a single night.", 0xFFE6B800, 0xFF1F1B1A),
    s("ucl_sf_2012_bar_che", "Champions League", "Semi-Final (2nd Leg)", "2012", "Camp Nou, Barcelona", "FC Barcelona", "BAR", "Chelsea", "CHE", 2, 2, "Torres breakaway goal", "10-man Chelsea held on at Camp Nou to reach the final.", 0xFF004D98, 0xFF034694),
    s("ucl_sf_2010_int_bar", "Champions League", "Semi-Final (1st Leg)", "2010", "San Siro, Milan", "Inter Milan", "INT", "FC Barcelona", "BAR", 3, 1, "Inter stunned the holders", "Sneijder, Maicon, and Milito overturned Pedro's opener.", 0xFF010E80, 0xFF004D98),

    // ===== FIFA WORLD CUP (22) =====
    s("wc_f_2026", "World Cup", "Final", "2026", "MetLife Stadium, New Jersey", "Spain", "ESP", "Argentina", "ARG", 1, 0, "Ferran Torres (106' a.e.t.)", "A single extra-time goal crowned Spain world champions.", 0xFFAA151B, 0xFF75AADB),
    s("wc_f_2022", "World Cup", "Final", "2022", "Lusail Stadium, Qatar", "Argentina", "ARG", "France", "FRA", 3, 3, "ARG won 4–2 on penalties", "Messi brace vs Mbappé hat-trick in the greatest final ever.", 0xFF75AADB, 0xFF002654),
    s("wc_sf_2022_arg_cro", "World Cup", "Semi-Final", "2022", "Lusail Stadium, Qatar", "Argentina", "ARG", "Croatia", "CRO", 3, 0, "Messi & Álvarez double", "Argentina cruised cleanly into the final.", 0xFF75AADB, 0xFFE41B17),
    s("wc_sf_2022_fra_mar", "World Cup", "Semi-Final", "2022", "Al Bayt Stadium, Al Khor", "France", "FRA", "Morocco", "MAR", 2, 0, "Theo Hernández & Kolo Muani", "Les Bleus ended Morocco's historic underdog run.", 0xFF002654, 0xFFC1272D),
    s("wc_qf_2022_eng_fra", "World Cup", "Quarter-Final", "2022", "Al Bayt Stadium, Al Khor", "England", "ENG", "France", "FRA", 1, 2, "Giroud header • Kane missed pen", "France edged England in a tense late-night clash.", 0xFF1D2951, 0xFF002654),
    s("wc_f_2018", "World Cup", "Final", "2018", "Luzhniki Stadium, Moscow", "France", "FRA", "Croatia", "CRO", 4, 2, "Six-goal World Cup final", "Griezmann, Pogba, and Mbappé powered France past Croatia.", 0xFF002654, 0xFFE41B17),
    s("wc_sf_2018_cro_eng", "World Cup", "Semi-Final", "2018", "Luzhniki Stadium, Moscow", "Croatia", "CRO", "England", "ENG", 2, 1, "Mandžukić extra-time winner", "Croatia recovered from Trippier's early free kick.", 0xFFE41B17, 0xFF1D2951),
    s("wc_sf_2018_fra_bel", "World Cup", "Semi-Final", "2018", "Saint Petersburg Stadium", "France", "FRA", "Belgium", "BEL", 1, 0, "Samuel Umtiti header (51')", "A single near-post corner header settled the semi-final.", 0xFF002654, 0xFFED2939),
    s("wc_r16_2018_fra_arg", "World Cup", "Round of 16", "2018", "Kazan Arena, Russia", "France", "FRA", "Argentina", "ARG", 4, 3, "Mbappé brace & Pavard screamer", "Seven goals flew in during a frantic knockout opener.", 0xFF002654, 0xFF75AADB),
    s("wc_f_2014", "World Cup", "Final", "2014", "Maracanã, Rio de Janeiro", "Germany", "GER", "Argentina", "ARG", 1, 0, "Mario Götze (113' a.e.t.)", "Chest down and volley in extra time won the trophy.", 0xFF1F1B1A, 0xFF75AADB),
    s("wc_sf_2014_bra_ger", "World Cup", "Semi-Final", "2014", "Mineirão, Belo Horizonte", "Brazil", "BRA", "Germany", "GER", 1, 7, "Mineiraço shock", "Germany led 5–0 by the 29th minute in the most stunning result ever.", 0xFFFEDD00, 0xFF1F1B1A),
    s("wc_gs_2014_esp_ned", "World Cup", "Group Stage", "2014", "Arena Fonte Nova, Salvador", "Spain", "ESP", "Netherlands", "NED", 1, 5, "Van Persie flying header", "A ruthless rematch of the 2010 final stunned the holders.", 0xFFAA151B, 0xFFFF6600),
    s("wc_f_2010", "World Cup", "Final", "2010", "Soccer City, Johannesburg", "Netherlands", "NED", "Spain", "ESP", 0, 1, "Andrés Iniesta (116' a.e.t.)", "Spain won their first World Cup in the closing minutes of extra time.", 0xFFFF6600, 0xFFAA151B),
    s("wc_sf_2010_uru_ned", "World Cup", "Semi-Final", "2010", "Cape Town Stadium", "Uruguay", "URU", "Netherlands", "NED", 2, 3, "Van Bronckhorst thunderbolt", "A five-goal semi-final sent Oranje to the final.", 0xFF5FA8D3, 0xFFFF6600),
    s("wc_sf_2010_ger_esp", "World Cup", "Semi-Final", "2010", "Durban Stadium", "Germany", "GER", "Spain", "ESP", 0, 1, "Carles Puyol bullet header", "One towering corner header separated two titans.", 0xFF1F1B1A, 0xFFAA151B),
    s("wc_f_2006", "World Cup", "Final", "2006", "Olympiastadion, Berlin", "Italy", "ITA", "France", "FRA", 1, 1, "ITA won 5–3 on penalties", "Zidane Panenka and Materazzi header before the shootout.", 0xFF0064AA, 0xFF002654),
    s("wc_sf_2006_ger_ita", "World Cup", "Semi-Final", "2006", "Westfalenstadion, Dortmund", "Germany", "GER", "Italy", "ITA", 0, 2, "Grosso (119') & Del Piero (121')", "Two breathtaking extra-time strikes broke German hearts.", 0xFF1F1B1A, 0xFF0064AA),
    s("wc_f_2002", "World Cup", "Final", "2002", "Yokohama, Japan", "Germany", "GER", "Brazil", "BRA", 0, 2, "Ronaldo Nazário brace", "R9 redeemed 1998 with two second-half goals.", 0xFF1F1B1A, 0xFFFEDD00),
    s("wc_f_1998", "World Cup", "Final", "1998", "Stade de France, Paris", "Brazil", "BRA", "France", "FRA", 0, 3, "Zidane two headers + Petit", "France shut out Brazil cleanly on home soil.", 0xFFFEDD00, 0xFF002654),
    s("wc_f_1994", "World Cup", "Final", "1994", "Rose Bowl, Pasadena", "Brazil", "BRA", "Italy", "ITA", 0, 0, "BRA won 3–2 on penalties", "The only goalless World Cup final in history.", 0xFFFEDD00, 0xFF0064AA),
    s("wc_f_1986", "World Cup", "Final", "1986", "Estadio Azteca, Mexico City", "Argentina", "ARG", "West Germany", "GER", 3, 2, "Burruchaga late winner", "Germany rallied from 2–0 down before Maradona's decisive pass.", 0xFF75AADB, 0xFF1F1B1A),
    s("wc_f_1966", "World Cup", "Final", "1966", "Wembley, London", "England", "ENG", "West Germany", "GER", 4, 2, "Geoff Hurst hat-trick (a.e.t.)", "England's only World Cup triumph needed extra time.", 0xFF1D2951, 0xFF1F1B1A),

    // ===== UEFA EUROPA LEAGUE (16) =====
    s("uel_f_2026", "Europa League", "Final", "2026", "Beşiktaş Park, Istanbul", "SC Freiburg", "SCF", "Aston Villa", "AVL", 0, 3, "Aston Villa cruised to victory", "Villa kept a clean sheet and netted three times to lift the trophy.", 0xFF1F1B1A, 0xFF670E36),
    s("uel_f_2025", "Europa League", "Final", "2025", "San Mamés, Bilbao", "Tottenham", "TOT", "Man United", "MUN", 1, 0, "All-English final in Bilbao", "One decisive goal ended Tottenham's long trophy drought.", 0xFF132257, 0xFFDA291C),
    s("uel_f_2024", "Europa League", "Final", "2024", "Aviva Stadium, Dublin", "Atalanta", "ATA", "Bayer Leverkusen", "B04", 3, 0, "Ademola Lookman hat-trick", "Atalanta handed Leverkusen their only defeat of the entire season.", 0xFF1A3A7C, 0xFFE32221),
    s("uel_f_2023", "Europa League", "Final", "2023", "Puskás Aréna, Budapest", "Sevilla", "SEV", "AS Roma", "ROM", 1, 1, "Sevilla won 4–1 on pens", "Dybala opened the scoring before a Mancini own goal leveled it.", 0xFFD91E2A, 0xFF8E1F2F),
    s("uel_f_2022", "Europa League", "Final", "2022", "R. Sánchez Pizjuán, Seville", "E. Frankfurt", "SGE", "Rangers", "RAN", 1, 1, "Frankfurt won 5–4 on pens", "Aribo and Borré scored inside 90 minutes.", 0xFF111111, 0xFF003399),
    s("uel_f_2021", "Europa League", "Final", "2021", "Gdańsk, Poland", "Villarreal", "VIL", "Man United", "MUN", 1, 1, "Villarreal won 11–10 on pens", "All 21 penalties went in before the goalkeeper showdown.", 0xFFE6B800, 0xFFDA291C),
    s("uel_f_2020", "Europa League", "Final", "2020", "Cologne, Germany", "Sevilla", "SEV", "Inter Milan", "INT", 3, 2, "De Jong brace & Lukaku OG", "A five-goal thriller delivered Sevilla's 6th title.", 0xFFD91E2A, 0xFF010E80),
    s("uel_f_2019", "Europa League", "Final", "2019", "Olympic Stadium, Baku", "Chelsea", "CHE", "Arsenal", "ARS", 4, 1, "Eden Hazard farewell brace", "Chelsea dominated the second half of the London derby final.", 0xFF034694, 0xFFEF0107),
    s("uel_f_2018", "Europa League", "Final", "2018", "Groupama Stadium, Lyon", "Marseille", "OM", "Atlético Madrid", "ATM", 0, 3, "Antoine Griezmann double", "Atlético cruised comfortably to victory in France.", 0xFF2FAEE0, 0xFFCB3524),
    s("uel_f_2017", "Europa League", "Final", "2017", "Friends Arena, Stockholm", "Ajax", "AJA", "Man United", "MUN", 0, 2, "Pogba & Mkhitaryan goals", "Mourinho's United shut out a young Ajax side.", 0xFFD2122E, 0xFFDA291C),
    s("uel_f_2016", "Europa League", "Final", "2016", "St. Jakob-Park, Basel", "Liverpool", "LIV", "Sevilla", "SEV", 1, 3, "Sevilla three-peat comeback", "Sturridge's wonder goal was overturned by three second-half strikes.", 0xFFC8102E, 0xFFD91E2A),
    s("uel_f_2015", "Europa League", "Final", "2015", "Warsaw, Poland", "Dnipro", "DNI", "Sevilla", "SEV", 2, 3, "Carlos Bacca brace", "Five goals decided a wide-open final in Poland.", 0xFF1E88E5, 0xFFD91E2A),
    s("uel_f_2014", "Europa League", "Final", "2014", "Juventus Stadium, Turin", "Sevilla", "SEV", "Benfica", "BEN", 0, 0, "Sevilla won 4–2 on pens", "Goalkeeper Beto starred in a goalless 120 minutes.", 0xFFD91E2A, 0xFFE83030),
    s("uel_f_2013", "Europa League", "Final", "2013", "Amsterdam Arena", "Benfica", "BEN", "Chelsea", "CHE", 1, 2, "Ivanović 93rd-min header", "Chelsea won at the death from a stoppage-time corner.", 0xFFE83030, 0xFF034694),
    s("uel_f_2012", "Europa League", "Final", "2012", "Bucharest, Romania", "Atlético Madrid", "ATM", "Athletic Club", "ATH", 3, 0, "Radamel Falcao brace", "Atlético cruised to an all-Spanish final clean sheet.", 0xFFCB3524, 0xFFEE2523),
    s("uel_sf_2023_sev_juv", "Europa League", "Semi-Final (2nd Leg)", "2023", "R. Sánchez Pizjuán, Seville", "Sevilla", "SEV", "Juventus", "JUV", 2, 1, "Lamela header (a.e.t.)", "Suso and Lamela overturned Vlahović's opener.", 0xFFD91E2A, 0xFF111111),

    // ===== UEFA EUROS (16) =====
    s("euro_f_2024", "UEFA Euro", "Final", "2024", "Olympiastadion, Berlin", "Spain", "ESP", "England", "ENG", 2, 1, "Oyarzabal 86th-min winner", "Palmer briefly canceled out Williams before Spain's late clincher.", 0xFFAA151B, 0xFF1D2951),
    s("euro_sf_2024_esp_fra", "UEFA Euro", "Semi-Final", "2024", "Allianz Arena, Munich", "Spain", "ESP", "France", "FRA", 2, 1, "Lamine Yamal wonder strike", "Spain scored twice in 4 minutes after Kolo Muani's opener.", 0xFFAA151B, 0xFF002654),
    s("euro_sf_2024_ned_eng", "UEFA Euro", "Semi-Final", "2024", "Westfalenstadion, Dortmund", "Netherlands", "NED", "England", "ENG", 1, 2, "Ollie Watkins (90')", "A razor-sharp turn and finish sent England to Berlin.", 0xFFFF6600, 0xFF1D2951),
    s("euro_f_2020", "UEFA Euro", "Final", "2020", "Wembley, London", "Italy", "ITA", "England", "ENG", 1, 1, "Italy won 3–2 on pens", "Shaw scored inside 2 minutes before Bonucci equalized.", 0xFF0064AA, 0xFF1D2951),
    s("euro_sf_2020_ita_esp", "UEFA Euro", "Semi-Final", "2020", "Wembley, London", "Italy", "ITA", "Spain", "ESP", 1, 1, "Italy won 4–2 on pens", "Chiesa and Morata traded goals before Jorginho's decisive pen.", 0xFF0064AA, 0xFFAA151B),
    s("euro_sf_2020_eng_den", "UEFA Euro", "Semi-Final", "2020", "Wembley, London", "England", "ENG", "Denmark", "DEN", 2, 1, "Kane rebound (104' a.e.t.)", "England needed extra time after Damsgaard's free kick.", 0xFF1D2951, 0xFFC60C30),
    s("euro_f_2016", "UEFA Euro", "Final", "2016", "Stade de France, Paris", "Portugal", "POR", "France", "FRA", 1, 0, "Éder (109' a.e.t.)", "A long-range extra-time strike shocked the host nation.", 0xFFE42518, 0xFF002654),
    s("euro_sf_2016_ger_fra", "UEFA Euro", "Semi-Final", "2016", "Stade Vélodrome, Marseille", "Germany", "GER", "France", "FRA", 0, 2, "Antoine Griezmann brace", "Two goals from Griezmann sent France to Paris.", 0xFF1F1B1A, 0xFF002654),
    s("euro_sf_2016_por_wal", "UEFA Euro", "Semi-Final", "2016", "Lyon, France", "Portugal", "POR", "Wales", "WAL", 2, 0, "Ronaldo header & Nani", "Portugal kept a clean sheet against Gareth Bale's Wales.", 0xFFE42518, 0xFFD30731),
    s("euro_f_2012", "UEFA Euro", "Final", "2012", "NSC Olimpiyskiy, Kyiv", "Spain", "ESP", "Italy", "ITA", 4, 0, "Largest Euro final margin ever", "Spain capped off an iconic era with four unanswered goals.", 0xFFAA151B, 0xFF0064AA),
    s("euro_sf_2012_ger_ita", "UEFA Euro", "Semi-Final", "2012", "Warsaw, Poland", "Germany", "GER", "Italy", "ITA", 1, 2, "Balotelli iconic brace", "Two first-half strikes floored Germany.", 0xFF1F1B1A, 0xFF0064AA),
    s("euro_f_2008", "UEFA Euro", "Final", "2008", "Ernst-Happel, Vienna", "Germany", "GER", "Spain", "ESP", 0, 1, "Fernando Torres dink (33')", "A lone goal started Spain's golden dynasty.", 0xFF1F1B1A, 0xFFAA151B),
    s("euro_sf_2008_ger_tur", "UEFA Euro", "Semi-Final", "2008", "St. Jakob-Park, Basel", "Germany", "GER", "Turkey", "TUR", 3, 2, "Philipp Lahm (90')", "A dramatic late winner denied another Turkey miracle.", 0xFF1F1B1A, 0xFFE30A17),
    s("euro_sf_2008_rus_esp", "UEFA Euro", "Semi-Final", "2008", "Ernst-Happel, Vienna", "Russia", "RUS", "Spain", "ESP", 0, 3, "Xavi, Güiza & Silva", "Spain controlled the rain-soaked semi-final.", 0xFF1E3A8A, 0xFFAA151B),
    s("euro_f_2004", "UEFA Euro", "Final", "2004", "Estádio da Luz, Lisbon", "Portugal", "POR", "Greece", "GRE", 0, 1, "Charisteas header (57')", "Greece pulled off the greatest shock in Euro history.", 0xFFE42518, 0xFF0D5EAF),
    s("euro_f_2000", "UEFA Euro", "Final", "2000", "De Kuip, Rotterdam", "France", "FRA", "Italy", "ITA", 2, 1, "Trezeguet Golden Goal (103')", "Wiltord's 94' equalizer forced a dramatic golden-goal winner.", 0xFF002654, 0xFF0064AA),

    // ===== COPA AMÉRICA (12) =====
    s("copa_f_2024", "Copa América", "Final", "2024", "Hard Rock Stadium, Miami", "Argentina", "ARG", "Colombia", "COL", 1, 0, "Lautaro Martínez (112' a.e.t.)", "Argentina defended their crown late in extra time.", 0xFF75AADB, 0xFFE6B800),
    s("copa_sf_2024_arg_can", "Copa América", "Semi-Final", "2024", "MetLife Stadium, New Jersey", "Argentina", "ARG", "Canada", "CAN", 2, 0, "Álvarez & Messi goals", "A clean two-goal win booked Argentina's final spot.", 0xFF75AADB, 0xFFC52828),
    s("copa_sf_2024_uru_col", "Copa América", "Semi-Final", "2024", "Charlotte, USA", "Uruguay", "URU", "Colombia", "COL", 0, 1, "Jefferson Lerma header (39')", "10-man Colombia defended heroically for over a half.", 0xFF5FA8D3, 0xFFE6B800),
    s("copa_f_2021", "Copa América", "Final", "2021", "Maracanã, Rio de Janeiro", "Argentina", "ARG", "Brazil", "BRA", 1, 0, "Di María lob (22')", "Messi finally lifted his first senior international trophy.", 0xFF75AADB, 0xFFFEDD00),
    s("copa_sf_2021_arg_col", "Copa América", "Semi-Final", "2021", "Brasília, Brazil", "Argentina", "ARG", "Colombia", "COL", 1, 1, "ARG won 3–2 on pens (Dibu!)", "Lautaro and Luis Díaz traded goals before Dibu's shootout heroics.", 0xFF75AADB, 0xFFE6B800),
    s("copa_f_2019", "Copa América", "Final", "2019", "Maracanã, Rio de Janeiro", "Brazil", "BRA", "Peru", "PER", 3, 1, "Everton, Jesus & Richarlison", "Brazil lifted the trophy on home soil.", 0xFFFEDD00, 0xFFD91023),
    s("copa_sf_2019_bra_arg", "Copa América", "Semi-Final", "2019", "Mineirão, Belo Horizonte", "Brazil", "BRA", "Argentina", "ARG", 2, 0, "Gabriel Jesus & Firmino", "Brazil beat their rivals cleanly to reach the Maracanã final.", 0xFFFEDD00, 0xFF75AADB),
    s("copa_f_2016", "Copa América", "Final", "2016", "MetLife Stadium, New Jersey", "Argentina", "ARG", "Chile", "CHI", 0, 0, "Chile won 4–2 on pens", "Goalless through 120 minutes for the second straight final.", 0xFF75AADB, 0xFFD52B1E),
    s("copa_f_2015", "Copa América", "Final", "2015", "Estadio Nacional, Santiago", "Chile", "CHI", "Argentina", "ARG", 0, 0, "Chile won 4–1 on pens", "Alexis Sánchez chipped a Panenka to win Chile's first title.", 0xFFD52B1E, 0xFF75AADB),
    s("copa_f_2011", "Copa América", "Final", "2011", "Monumental, Buenos Aires", "Uruguay", "URU", "Paraguay", "PAR", 3, 0, "Forlán brace & Suárez", "Uruguay won a record-extending 15th title comfortably.", 0xFF5FA8D3, 0xFFD52B1E),
    s("copa_f_2007", "Copa América", "Final", "2007", "Maracaibo, Venezuela", "Brazil", "BRA", "Argentina", "ARG", 3, 0, "Baptista, Ayala OG & Alves", "Brazil shocked a star-studded Argentina side.", 0xFFFEDD00, 0xFF75AADB),
    s("copa_f_2004", "Copa América", "Final", "2004", "Lima, Peru", "Argentina", "ARG", "Brazil", "BRA", 2, 2, "BRA won 4–2 on pens", "Adriano equalized in the 93rd minute to force penalties.", 0xFF75AADB, 0xFFFEDD00),

    // ===== FA CUP FINALS (12) =====
    s("fa_f_2026", "FA Cup", "Final", "2026", "Wembley, London", "Man City", "MCI", "Chelsea", "CHE", 1, 0, "Antoine Semenyo (72')", "A single second-half goal won the trophy for City.", 0xFF6CABDD, 0xFF034694),
    s("fa_f_2025", "FA Cup", "Final", "2025", "Wembley, London", "Crystal Palace", "CRY", "Man City", "MCI", 1, 0, "Eberechi Eze winner", "Palace shocked City to win their first-ever major trophy.", 0xFF1B458F, 0xFF6CABDD),
    s("fa_f_2024", "FA Cup", "Final", "2024", "Wembley, London", "Man City", "MCI", "Man United", "MUN", 1, 2, "Garnacho & Mainoo", "Teenagers fired United past their derby rivals.", 0xFF6CABDD, 0xFFDA291C),
    s("fa_f_2023", "FA Cup", "Final", "2023", "Wembley, London", "Man City", "MCI", "Man United", "MUN", 2, 1, "Gündoğan volley (12 seconds!)", "Gündoğan scored the fastest FA Cup final goal ever and added a second.", 0xFF6CABDD, 0xFFDA291C),
    s("fa_f_2022", "FA Cup", "Final", "2022", "Wembley, London", "Chelsea", "CHE", "Liverpool", "LIV", 0, 0, "Liverpool won 6–5 on pens", "Goalless through 120 minutes just like the EFL Cup final.", 0xFF034694, 0xFFC8102E),
    s("fa_f_2021", "FA Cup", "Final", "2021", "Wembley, London", "Chelsea", "CHE", "Leicester City", "LEI", 0, 1, "Youri Tielemans rocket (63')", "A top-corner thunderbolt won Leicester's first FA Cup.", 0xFF034694, 0xFF003090),
    s("fa_f_2020", "FA Cup", "Final", "2020", "Wembley, London", "Arsenal", "ARS", "Chelsea", "CHE", 2, 1, "Aubameyang double", "Arsenal rallied behind closed doors after Pulisic scored early.", 0xFFEF0107, 0xFF034694),
    s("fa_f_2019", "FA Cup", "Final", "2019", "Wembley, London", "Man City", "MCI", "Watford", "WAT", 6, 0, "Joint-record final margin", "City ruthlessly completed a historic domestic treble.", 0xFF6CABDD, 0xFFFBEE23),
    s("fa_f_2018", "FA Cup", "Final", "2018", "Wembley, London", "Chelsea", "CHE", "Man United", "MUN", 1, 0, "Eden Hazard penalty (22')", "One penalty decided a tight Mourinho vs Conte final.", 0xFF034694, 0xFFDA291C),
    s("fa_f_2017", "FA Cup", "Final", "2017", "Wembley, London", "Arsenal", "ARS", "Chelsea", "CHE", 2, 1, "Ramsey late winner (79')", "Arsenal beat the newly crowned PL champions.", 0xFFEF0107, 0xFF034694),
    s("fa_f_2014", "FA Cup", "Final", "2014", "Wembley, London", "Arsenal", "ARS", "Hull City", "HUL", 3, 2, "Ramsey (109' a.e.t.)", "Arsenal trailed 2–0 inside 8 minutes before storming back.", 0xFFEF0107, 0xFFF5A623),
    s("fa_f_2006", "FA Cup", "Final", "2006", "Millennium Stadium, Cardiff", "Liverpool", "LIV", "West Ham", "WHU", 3, 3, "Gerrard screamer (LIV pens)", "The 'Gerrard Final' featured six thrilling goals before pens.", 0xFFC8102E, 0xFF7A263A)
)

private fun buildScoreOptions(
    homeGoals: Int,
    awayGoals: Int,
    random: Random
): List<String> {
    val correct = "$homeGoals – $awayGoals"
    val candidates = mutableSetOf<String>()

    // 1. Add mirrored score if it's different (classic mind-game distractor!)
    if (homeGoals != awayGoals) {
        candidates.add("$awayGoals – $homeGoals")
    }

    // 2. Add realistic nearby scorelines (±1 or ±2 goals on either side)
    val deltas = listOf(-2, -1, 0, 1, 2)
    for (dh in deltas) {
        for (da in deltas) {
            if (dh == 0 && da == 0) continue
            val nh = (homeGoals + dh).coerceAtLeast(0)
            val na = (awayGoals + da).coerceAtLeast(0)
            if (nh <= 8 && na <= 8) {
                val label = "$nh – $na"
                if (label != correct) candidates.add(label)
            }
        }
    }

    // 3. Fallback common scores just in case
    val common = listOf("1 – 0", "2 – 1", "2 – 0", "1 – 1", "3 – 1", "3 – 2", "0 – 0", "0 – 1", "0 – 2", "1 – 2")
    common.forEach { if (it != correct) candidates.add(it) }

    val distractors = candidates.toList().shuffled(random).take(3)
    return (distractors + correct).shuffled(random)
}

private fun ScoreMatchEntry.toQuestion(random: Random): ScoreQuestion =
    ScoreQuestion(
        id = id,
        competition = competition,
        stage = stage,
        year = year,
        venue = venue,
        homeTeam = homeTeam,
        homeCode = homeCode,
        awayTeam = awayTeam,
        awayCode = awayCode,
        homeGoals = homeGoals,
        awayGoals = awayGoals,
        note = note,
        clue = clue,
        options = buildScoreOptions(homeGoals, awayGoals, random),
        homeAccentColor = homeColor,
        awayAccentColor = awayColor
    )

private fun combinedScoreEntries(): List<ScoreMatchEntry> =
    LiveQuizRepository.mergeWithLive(
        modeId = "score",
        builtIn = scoreMatchEntries,
        liveItems = LiveQuizRepository.liveScoreEntries.map {
            ScoreMatchEntry(
                id = it.id,
                competition = it.competition,
                stage = it.stage,
                year = it.year,
                venue = it.venue,
                homeTeam = it.homeTeam,
                homeCode = it.homeTeam.take(3).uppercase(),
                awayTeam = it.awayTeam,
                awayCode = it.awayTeam.take(3).uppercase(),
                homeGoals = it.homeGoals,
                awayGoals = it.awayGoals,
                note = it.note,
                clue = it.clue
            )
        },
        idOf = { it.id }
    )

fun generateScoreQuestions(
    random: Random = Random(System.nanoTime())
): List<ScoreQuestion> = combinedScoreEntries().map { it.toQuestion(random) }

fun generateScoreRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<ScoreQuestion> =
    combinedScoreEntries()
        .shuffled(random)
        .take(count)
        .map { it.toQuestion(random) }

val scoreQuestions: List<ScoreQuestion>
    get() = generateScoreQuestions()
