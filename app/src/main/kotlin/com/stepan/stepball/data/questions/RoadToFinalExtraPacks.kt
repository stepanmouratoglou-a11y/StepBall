package com.stepan.stepball.data

import kotlin.random.Random

/**
 * 280 additional mixed Road to the Final quizzes:
 * - 55 Group Stage mixed quizzes (Easy-Medium)
 * - 55 Round of 16 mixed quizzes (Medium)
 * - 55 Quarter-Final mixed quizzes (Medium-Hard)
 * - 55 Semi-Final mixed quizzes (Hard)
 * - 60 Final mixed quizzes (Harder / Championship Elite)
 *
 * Each quiz mixes questions across multiple trivia categories (players, stadiums, career paths,
 * transfer fees, shirt numbers, historic scores, impostors, and elite championship finals trivia).
 */
internal val roadToFinalExtraPacks: List<RoadThemePack> by lazy {
    buildAllExtraRoadPacks()
}

private val hardChampionshipFinalQuestions: List<RawRoadQuestion> = listOf(
    RawRoadQuestion("hfin_01", "Who scored the winning penalty for Chelsea in the 2012 UEFA Champions League Final shootout against Bayern Munich?", "Didier Drogba", listOf("Frank Lampard", "Ashley Cole", "Juan Mata"), "Drogba equalized in the 88th minute before burying the decisive spot-kick in Munich."),
    RawRoadQuestion("hfin_02", "Which player was sent off in the 18th minute of the 2006 UEFA Champions League Final between Barcelona and Arsenal?", "Jens Lehmann", listOf("Sol Campbell", "Ashley Cole", "Gilberto Silva"), "Lehmann became the first player ever red-carded in a Champions League final."),
    RawRoadQuestion("hfin_03", "Who scored the 89th-minute winning goal for Bayern Munich in the 2013 UEFA Champions League Final against Borussia Dortmund?", "Arjen Robben", listOf("Mario Mandžukić", "Franck Ribéry", "Thomas Müller"), "Robben tucked home the late winner at Wembley after assisting Mandžukić's opener."),
    RawRoadQuestion("hfin_04", "Which goalkeeper saved two penalties in the 2005 Champions League Final shootout in Istanbul?", "Jerzy Dudek", listOf("Pepe Reina", "Dida", "Petr Čech"), "Dudek's 'spaghetti legs' denied Andrea Pirlo and Andriy Shevchenko."),
    RawRoadQuestion("hfin_05", "Who scored the fastest goal in a UEFA Champions League Final (50 seconds) in 2005?", "Paolo Maldini", listOf("Mohamed Salah", "Gaizka Mendieta", "Hernán Crespo"), "AC Milan captain Maldini volleyed past Dudek after just 50 seconds in Istanbul."),
    RawRoadQuestion("hfin_06", "Which Dutch midfielder scored the only goal of the 1995 Champions League Final for Ajax against AC Milan?", "Patrick Kluivert", listOf("Clarence Seedorf", "Edgar Davids", "Jari Litmanen"), "18-year-old substitute Kluivert became the youngest scorer in a UCL final."),
    RawRoadQuestion("hfin_07", "Who scored a brace in the 2010 Champions League Final to give Inter Milan a 2-0 win over Bayern Munich?", "Diego Milito", listOf("Samuel Eto'o", "Wesley Sneijder", "Goran Pandev"), "Milito struck in the 35th and 70th minutes at the Santiago Bernabéu."),
    RawRoadQuestion("hfin_08", "Which German midfielder scored the extra-time winner in the 2014 FIFA World Cup Final?", "Mario Götze", listOf("André Schürrle", "Toni Kroos", "Thomas Müller"), "Götze chested down Schürrle's cross and volleyed past Sergio Romero in the 113th minute."),
    RawRoadQuestion("hfin_09", "Who was the first player to score a hat-trick in a men's FIFA World Cup Final?", "Geoff Hurst", listOf("Kylian Mbappé", "Pelé", "Vavá"), "England's Geoff Hurst scored three against West Germany in the 1966 final at Wembley."),
    RawRoadQuestion("hfin_10", "Which French striker scored a hat-trick in the 2022 FIFA World Cup Final and still finished on the losing side?", "Kylian Mbappé", listOf("Antoine Griezmann", "Olivier Giroud", "Randal Kolo Muani"), "Mbappé scored twice in 97 seconds and added an extra-time penalty in Lusail."),
    RawRoadQuestion("hfin_11", "Who scored the winning goal for Portugal in the Euro 2016 Final against France?", "Éder", listOf("Nani", "Ricardo Quaresma", "Renato Sanches"), "Substitute Éder fired a 25-yard strike past Hugo Lloris in the 109th minute."),
    RawRoadQuestion("hfin_12", "Which Spanish striker scored the winning goal in the Euro 2008 Final against Germany?", "Fernando Torres", listOf("David Villa", "Cesc Fàbregas", "Andrés Iniesta"), "Torres chipped Jens Lehmann in the 33rd minute in Vienna."),
    RawRoadQuestion("hfin_13", "Who scored Spain's 86th-minute winner in the Euro 2024 Final against England?", "Mikel Oyarzabal", listOf("Nico Williams", "Dani Olmo", "Lamine Yamal"), "Oyarzabal slid in Marc Cucurella's low cross in Berlin to seal Spain's fourth Euro title."),
    RawRoadQuestion("hfin_14", "Which Italian defender scored the equalizer in the Euro 2020 Final against England at Wembley?", "Leonardo Bonucci", listOf("Giorgio Chiellini", "Federico Chiesa", "Lorenzo Insigne"), "Bonucci stabbed home from close range in the 67th minute to become the oldest Euro final scorer."),
    RawRoadQuestion("hfin_15", "Who scored the only goal of the 2021 Copa América Final at the Maracanã?", "Ángel Di María", listOf("Lionel Messi", "Lautaro Martínez", "Rodrigo De Paul"), "Di María lobbed Ederson in the 22nd minute to end Argentina's 28-year trophy drought."),
    RawRoadQuestion("hfin_16", "Who scored the 112th-minute winner for Argentina in the 2024 Copa América Final against Colombia?", "Lautaro Martínez", listOf("Julián Álvarez", "Lionel Messi", "Nicolás González"), "Lautaro finished as tournament top scorer with 5 goals and struck the decisive extra-time goal."),
    RawRoadQuestion("hfin_17", "Which Real Madrid substitute scored a stunning overhead kick in the 2018 UCL Final against Liverpool?", "Gareth Bale", listOf("Marco Asensio", "Isco", "Karim Benzema"), "Bale scored twice off the bench in Kyiv, including an unforgettable bicycle kick."),
    RawRoadQuestion("hfin_18", "Who scored the only goal of the 2021 Champions League Final for Chelsea against Manchester City?", "Kai Havertz", listOf("Mason Mount", "Timo Werner", "Christian Pulisic"), "Havertz rounded Ederson in the 42nd minute in Porto after Mason Mount's through ball."),
    RawRoadQuestion("hfin_19", "Which midfielder scored the winning goal in the 2023 Champions League Final for Manchester City against Inter?", "Rodri", listOf("İlkay Gündoğan", "Bernardo Silva", "Kevin De Bruyne"), "Rodri swept home in the 68th minute in Istanbul to seal City's historic treble."),
    RawRoadQuestion("hfin_20", "Who scored the only goal of the 2020 Champions League Final for Bayern Munich against PSG?", "Kingsley Coman", listOf("Robert Lewandowski", "Serge Gnabry", "Thomas Müller"), "Former PSG academy graduate Coman headed home Joshua Kimmich's cross in Lisbon."),
    RawRoadQuestion("hfin_21", "Which defender scored a dramatic 93rd-minute header for Real Madrid in the 2014 UCL Final in Lisbon?", "Sergio Ramos", listOf("Raphaël Varane", "Pepe", "Marcelo"), "Ramos's stoppage-time equalizer forced extra time before Real Madrid won 4-1."),
    RawRoadQuestion("hfin_22", "Who scored the 2002 Champions League Final volley widely regarded as the greatest goal in final history?", "Zinedine Zidane", listOf("Raúl", "Roberto Carlos", "Luís Figo"), "Zidane's left-footed volley against Bayer Leverkusen at Hampden Park sealed Real Madrid's ninth European Cup."),
    RawRoadQuestion("hfin_23", "Which Nigerian forward scored a hat-trick in the 2024 UEFA Europa League Final for Atalanta against Bayer Leverkusen?", "Ademola Lookman", listOf("Gianluca Scamacca", "Charles De Ketelaere", "Teun Koopmeiners"), "Lookman ended Leverkusen's 51-match unbeaten streak with a historic treble in Dublin."),
    RawRoadQuestion("hfin_24", "Who is the only manager to have won the UEFA Champions League five times?", "Carlo Ancelotti", listOf("Pep Guardiola", "Zinedine Zidane", "Bob Paisley"), "Ancelotti lifted two titles with AC Milan and three with Real Madrid."),
    RawRoadQuestion("hfin_25", "Which manager led FC Porto (2004) and Inter Milan (2010) to UEFA Champions League glory?", "José Mourinho", listOf("Louis van Gaal", "Jupp Heynckes", "Ottmar Hitzfeld"), "Mourinho also won the UEFA Cup, Europa League, and Conference League."),
    RawRoadQuestion("hfin_26", "Who was the first player to win the UEFA Champions League with three different clubs?", "Clarence Seedorf", listOf("Cristiano Ronaldo", "Toni Kroos", "Samuel Eto'o"), "Seedorf lifted the trophy with Ajax (1995), Real Madrid (1998), and AC Milan (2003, 2007)."),
    RawRoadQuestion("hfin_27", "Which defender scored the opening goal in the 2024 Champions League Final at Wembley for Real Madrid?", "Dani Carvajal", listOf("Antonio Rüdiger", "Nacho", "Ferland Mendy"), "Carvajal headed in Toni Kroos's corner in the 74th minute before Vinícius Jr. sealed the 2-0 win."),
    RawRoadQuestion("hfin_28", "Which Manchester United pair scored in stoppage time to complete the 1999 Champions League Final comeback against Bayern Munich?", "Sheringham & Solskjær", listOf("Cole & Yorke", "Beckham & Giggs", "Scholes & Keane"), "Teddy Sheringham (90+1') and Ole Gunnar Solskjær (90+3') stunned Bayern Munich at Camp Nou."),
    RawRoadQuestion("hfin_29", "Which Yugoslavian club won the 1991 European Cup Final on penalties against Marseille?", "Red Star Belgrade", listOf("Partizan Belgrade", "Dinamo Zagreb", "Hajduk Split"), "Darko Pančev scored the winning kick in Bari to secure Red Star's lone European Cup."),
    RawRoadQuestion("hfin_30", "Which Romanian club defeated Barcelona on penalties in the 1986 European Cup Final with Helmut Duckadam saving all four kicks?", "Steaua Bucharest", listOf("Dinamo Bucharest", "Rapid Bucharest", "Universitatea Craiova"), "Goalkeeper Helmut Duckadam saved four consecutive Barcelona penalties in Seville."),
    RawRoadQuestion("hfin_31", "Who scored the Golden Goal that won Euro 1996 for Germany against the Czech Republic?", "Oliver Bierhoff", listOf("Jürgen Klinsmann", "Matthias Sammer", "Andreas Möller"), "Bierhoff came off the bench to score both goals in Germany's 2-1 win at Wembley."),
    RawRoadQuestion("hfin_32", "Who scored the Golden Goal that won Euro 2000 for France against Italy?", "David Trezeguet", listOf("Sylvain Wiltord", "Thierry Henry", "Robert Pirès"), "After Wiltord's 94th-minute equalizer, Trezeguet lashed home the extra-time winner in Rotterdam."),
    RawRoadQuestion("hfin_33", "Which Greek striker scored the winning header in the Euro 2004 Final against Portugal?", "Angelos Charisteas", listOf("Theodoros Zagorakis", "Zisis Vryzas", "Giorgos Karagounis"), "Charisteas headed home Angelos Basinas's corner in the 57th minute in Lisbon."),
    RawRoadQuestion("hfin_34", "Which player won the Golden Boot at the 1994 FIFA World Cup alongside Oleg Salenko with 6 goals?", "Hristo Stoichkov", listOf("Romário", "Roberto Baggio", "Jürgen Klinsmann"), "Bulgaria's Stoichkov also won the 1994 Ballon d'Or."),
    RawRoadQuestion("hfin_35", "Who scored a memorable chip in the 1976 Euro Final shootout that gave his name to a famous penalty style?", "Antonín Panenka", listOf("Ivo Viktor", "Zdeněk Nehoda", "Ján Pivarník"), "Panenka's dinked penalty beat West Germany's Sepp Maier to win Czechoslovakia's Euro title."),
    RawRoadQuestion("hfin_36", "Which Brazilian striker scored both goals in the 2002 FIFA World Cup Final against Germany?", "Ronaldo Nazário", listOf("Rivaldo", "Ronaldinho", "Cafu"), "Ronaldo finished with 8 goals to win the Golden Boot in Yokohama."),
    RawRoadQuestion("hfin_37", "Who scored the winning penalty for Italy in the 2006 FIFA World Cup Final shootout against France?", "Fabio Grosso", listOf("Alessandro Del Piero", "Andrea Pirlo", "Marco Materazzi"), "Left-back Grosso fired into the top corner in Berlin to seal Italy's fourth World Cup."),
    RawRoadQuestion("hfin_38", "Which midfielder scored the 116th-minute winner for Spain in the 2010 FIFA World Cup Final?", "Andrés Iniesta", listOf("Xavi", "David Villa", "Cesc Fàbregas"), "Iniesta latched onto Fàbregas's pass in Johannesburg to beat the Netherlands 1-0."),
    RawRoadQuestion("hfin_39", "Who was the first goalkeeper ever to win the Ballon d'Or (1963)?", "Lev Yashin", listOf("Dino Zoff", "Gianluigi Buffon", "Manuel Neuer"), "The 'Black Spider' remains the only goalkeeper in history to win the Ballon d'Or."),
    RawRoadQuestion("hfin_40", "Which French club became the first from France to win the UEFA Champions League in 1993?", "Marseille", listOf("Paris Saint-Germain", "Saint-Étienne", "Monaco"), "Basile Boli's header beat AC Milan 1-0 in Munich."),
    RawRoadQuestion("hfin_41", "Which defender scored the 80th-minute winning goal for Barcelona in the 2006 Champions League Final against Arsenal?", "Juliano Belletti", listOf("Samuel Eto'o", "Henrik Larsson", "Ronaldinho"), "Right-back Belletti squeezed a low shot past Manuel Almunia in the 80th minute in Paris."),
    RawRoadQuestion("hfin_42", "Who scored the fastest hat-trick in UEFA Champions League history (6 minutes 12 seconds) for Liverpool vs Rangers in 2022?", "Mohamed Salah", listOf("Bafétimbi Gomis", "Mike Newell", "Robert Lewandowski"), "Salah came off the bench at Ibrox and netted three times between the 75th and 81st minutes."),
    RawRoadQuestion("hfin_43", "Which player holds the record for the most assists in UEFA Champions League history?", "Cristiano Ronaldo", listOf("Lionel Messi", "Ángel Di María", "Ryan Giggs"), "Alongside his 140 goals, Ronaldo leads all-time UCL assists with 42."),
    RawRoadQuestion("hfin_44", "Which club has won the most UEFA Europa League / UEFA Cup titles (7)?", "Sevilla FC", listOf("Inter Milan", "Liverpool", "Juventus"), "Sevilla have won all seven finals they have reached between 2006 and 2023."),
    RawRoadQuestion("hfin_45", "Who scored the opening header for Spain in their 4-0 win over Italy in the Euro 2012 Final?", "David Silva", listOf("Jordi Alba", "Fernando Torres", "Juan Mata"), "Silva opened the scoring in the 14th minute in Kyiv before Alba, Torres, and Mata added goals."),
    RawRoadQuestion("hfin_46", "Which Dutch striker scored the iconic tight-angle volley in the Euro 1988 Final against the Soviet Union?", "Marco van Basten", listOf("Ruud Gullit", "Frank Rijkaard", "Ronald Koeman"), "Van Basten's dipping volley over Rinat Dasayev in Munich is one of football's most famous goals."),
    RawRoadQuestion("hfin_47", "Which country won the first-ever FIFA World Cup in 1930?", "Uruguay", listOf("Argentina", "Brazil", "Italy"), "Hosts Uruguay beat Argentina 4-2 in the final in Montevideo."),
    RawRoadQuestion("hfin_48", "Who holds the all-time men's FIFA World Cup goalscoring record with 16 goals?", "Miroslav Klose", listOf("Ronaldo Nazário", "Gerd Müller", "Lionel Messi"), "Germany's Klose scored across four World Cups from 2002 to 2014."),
    RawRoadQuestion("hfin_49", "Which Argentine goalkeeper won the Golden Glove at the 2022 FIFA World Cup?", "Emiliano Martínez", listOf("Franco Armani", "Dominik Livaković", "Yassine Bounou"), "Martínez made a legendary 123rd-minute save against Kolo Muani and starred in the shootout."),
    RawRoadQuestion("hfin_50", "Which English club won back-to-back European Cups in 1979 and 1980 under Brian Clough?", "Nottingham Forest", listOf("Aston Villa", "Liverpool", "Leeds United"), "Forest beat Malmö (1979) and Hamburger SV (1980) 1-0 in consecutive finals."),
    RawRoadQuestion("hfin_51", "Who scored the winning goal for Aston Villa in the 1982 European Cup Final against Bayern Munich?", "Peter Withe", listOf("Tony Morley", "Gary Shaw", "Gordon Cowans"), "Withe tapped in Tony Morley's cross in Rotterdam."),
    RawRoadQuestion("hfin_52", "Which German club defeated Juventus 3-1 in the 1997 UEFA Champions League Final?", "Borussia Dortmund", listOf("Bayern Munich", "Bayer Leverkusen", "Schalke 04"), "Karl-Heinz Riedle scored twice and Lars Ricken chipped Angelo Peruzzi seconds after coming on."),
    RawRoadQuestion("hfin_53", "Who scored a memorable chip with his first touch off the bench in the 1997 UCL Final?", "Lars Ricken", listOf("Karl-Heinz Riedle", "Andreas Möller", "Stéphane Chapuisat"), "20-year-old Ricken scored just 16 seconds after entering the pitch in Munich."),
    RawRoadQuestion("hfin_54", "Which Scottish club became the first British side to win the European Cup in 1967?", "Celtic", listOf("Rangers", "Aberdeen", "Dundee United"), "The 'Lisbon Lions' beat Inter Milan 2-1 with a squad born within 30 miles of Celtic Park."),
    RawRoadQuestion("hfin_55", "Who was the top scorer of the 1998 FIFA World Cup with 6 goals for third-placed Croatia?", "Davor Šuker", listOf("Gabriel Batistuta", "Christian Vieri", "Ronaldo Nazário"), "Šuker also finished runner-up for the 1998 Ballon d'Or behind Zinedine Zidane."),
    RawRoadQuestion("hfin_56", "Which Brazilian full-back is the only player to appear in three consecutive FIFA World Cup Finals (1994, 1998, 2002)?", "Cafu", listOf("Roberto Carlos", "Pelé", "Lothar Matthäus"), "Cafu captained Brazil to the 2002 title in Yokohama."),
    RawRoadQuestion("hfin_57", "Which player won three consecutive UEFA Champions League titles as Real Madrid manager (2016–2018)?", "Zinedine Zidane", listOf("Carlo Ancelotti", "Vicente del Bosque", "Miguel Muñoz"), "Zidane became the first coach in history to win three Champions Leagues in a row."),
    RawRoadQuestion("hfin_58", "Who scored the only goal of the 2022 UEFA Champions League Final for Real Madrid against Liverpool?", "Vinícius Júnior", listOf("Karim Benzema", "Federico Valverde", "Rodrygo"), "Vinícius tapped in Valverde's driven cross at the far post in Paris."),
    RawRoadQuestion("hfin_59", "Which goalkeeper made a record 9 saves in the 2022 Champions League Final to earn Man of the Match?", "Thibaut Courtois", listOf("Alisson Becker", "Keylor Navas", "Gianluigi Donnarumma"), "Courtois repeatedly denied Mohamed Salah and Sadio Mané in Real Madrid's 1-0 win."),
    RawRoadQuestion("hfin_60", "Which Italian club has lost the most European Cup / Champions League finals (7)?", "Juventus", listOf("Benfica", "Bayern Munich", "AC Milan"), "Juventus have won 2 finals (1985, 1996) and lost 7 (1973, 1983, 1997, 1998, 2003, 2015, 2017)."),
    RawRoadQuestion("hfin_61", "Which goalkeeper converted Villarreal's 11th penalty and then saved David de Gea's kick to win the 2021 Europa League Final?", "Gerónimo Rulli", listOf("Gerard Moreno", "Dani Parejo", "Pau Torres"), "Goalkeeper Rulli converted Villarreal's 11th kick before saving David de Gea's penalty!"),
    RawRoadQuestion("hfin_62", "Which Dutch club won three consecutive European Cups from 1971 to 1973?", "Ajax", listOf("Feyenoord", "PSV Eindhoven", "AZ Alkmaar"), "Johan Cruyff's Total Football Ajax beat Panathinaikos, Inter, and Juventus."),
    RawRoadQuestion("hfin_63", "Who scored the winning goal in the 1992 European Cup Final for Barcelona against Sampdoria?", "Ronald Koeman", listOf("Hristo Stoichkov", "Michael Laudrup", "Pep Guardiola"), "Koeman's thunderous extra-time free kick at Wembley gave Barcelona their first European Cup."),
    RawRoadQuestion("hfin_64", "Which Barcelona forward scored in BOTH the 2009 and 2011 UEFA Champions League Finals against Manchester United?", "Lionel Messi", listOf("Samuel Eto'o", "David Villa", "Pedro"), "Messi headed home in Rome (2009) and fired a low strike at Wembley (2011) against Man Utd."),
    RawRoadQuestion("hfin_65", "Which Uruguay forward won the Golden Ball as best player of the 2010 FIFA World Cup?", "Diego Forlán", listOf("Wesley Sneijder", "David Villa", "Andrés Iniesta"), "Forlán mastered the Jabulani ball, scoring 5 goals as Uruguay reached the semi-finals.")
)

private val groupStageThemes: List<Pair<String, String>> = listOf(
    "Lisbon" to "Group Stage • Mixed Warm-Up",
    "Porto" to "Group Stage • Iberian Challenge",
    "Glasgow" to "Group Stage • Celtic Park Mix",
    "Seville" to "Group Stage • Andalusian Nights",
    "Naples" to "Group Stage • Maradona Bowl Mix",
    "Valencia" to "Group Stage • Mestalla Trivia",
    "Marseille" to "Group Stage • Vélodrome Mix",
    "Lyon" to "Group Stage • Rhône Valley Clash",
    "Eindhoven" to "Group Stage • Philips Arena Mix",
    "Rotterdam" to "Group Stage • De Kuip Mix",
    "Bruges" to "Group Stage • Belgian Nights",
    "Athens" to "Group Stage • Aegean Kickoff",
    "Istanbul" to "Group Stage • Bosphorus Mix",
    "Belgrade" to "Group Stage • Balkan Fire Mix",
    "Zagreb" to "Group Stage • Maksimir Mix",
    "Prague" to "Group Stage • Bohemian Cup Mix",
    "Vienna" to "Group Stage • Prater Kickoff",
    "Basel" to "Group Stage • St. Jakob Mix",
    "Zurich" to "Group Stage • Alpine Matchday",
    "Copenhagen" to "Group Stage • Parken Mix",
    "Stockholm" to "Group Stage • Nordic Kickoff",
    "Oslo" to "Group Stage • Scandinavian Mix",
    "Warsaw" to "Group Stage • National Arena Mix",
    "Kyiv" to "Group Stage • Olympic Bowl Mix",
    "Bucharest" to "Group Stage • Carpathian Mix",
    "Dublin" to "Group Stage • Aviva Kickoff",
    "Edinburgh" to "Group Stage • Scottish Heritage",
    "Cardiff" to "Group Stage • Principality Mix",
    "Bilbao" to "Group Stage • San Mamés Mix",
    "Villarreal" to "Group Stage • Yellow Sub Mix",
    "San Sebastián" to "Group Stage • Basque Clash",
    "Genoa" to "Group Stage • Marassi Mix",
    "Bologna" to "Group Stage • Dall'Ara Kickoff",
    "Florence" to "Group Stage • Franchi Mix",
    "Bergamo" to "Group Stage • Atalanta Surge",
    "Turin" to "Group Stage • Piedmont Mix",
    "Lille" to "Group Stage • Northern France Mix",
    "Nice" to "Group Stage • Riviera Kickoff",
    "Monaco" to "Group Stage • Louis II Mix",
    "Lens" to "Group Stage • Bollaert Mix",
    "Bremen" to "Group Stage • Weserstadion Mix",
    "Hamburg" to "Group Stage • Volkspark Mix",
    "Stuttgart" to "Group Stage • Neckar Arena Mix",
    "Frankfurt" to "Group Stage • Waldstadion Mix",
    "Leverkusen" to "Group Stage • BayArena Mix",
    "Leipzig" to "Group Stage • Saxony Press Mix",
    "Cologne" to "Group Stage • Rhine Derby Mix",
    "Freiburg" to "Group Stage • Black Forest Mix",
    "Brighton" to "Group Stage • South Coast Mix",
    "Newcastle" to "Group Stage • St. James' Mix",
    "Birmingham" to "Group Stage • Villa Park Mix",
    "Nottingham" to "Group Stage • City Ground Mix",
    "Leeds" to "Group Stage • Elland Road Mix",
    "Salzburg" to "Group Stage • Red Bull Arena Mix",
    "Braga" to "Group Stage • Quarry Stadium Mix"
)

private val roundOf16Themes: List<Pair<String, String>> = listOf(
    "Knockout • Madrid" to "Round of 16 • Mixed Duel",
    "Knockout • London" to "Round of 16 • Capital Mix",
    "Knockout • Milan" to "Round of 16 • Lombardy Mix",
    "Knockout • Munich" to "Round of 16 • Bavaria Mix",
    "Knockout • Paris" to "Round of 16 • Parc Mixed Test",
    "Knockout • Barcelona" to "Round of 16 • Catalan Mix",
    "Knockout • Liverpool" to "Round of 16 • Merseyside Mix",
    "Knockout • Manchester" to "Round of 16 • Northern Mix",
    "Knockout • Rome" to "Round of 16 • Eternal City Mix",
    "Knockout • Dortmund" to "Round of 16 • Yellow Wall Mix",
    "Knockout • Amsterdam" to "Round of 16 • Total Football Mix",
    "Knockout • Lisbon" to "Round of 16 • Luz Mixed Clash",
    "Knockout • Porto" to "Round of 16 • Dragão Mix",
    "Knockout • Naples" to "Round of 16 • Southern Fire Mix",
    "Knockout • Turin" to "Round of 16 • Bianconeri Mix",
    "Knockout • Seville" to "Round of 16 • Nervión Mix",
    "Knockout • Valencia" to "Round of 16 • Turia Mixed Duel",
    "Knockout • Bilbao" to "Round of 16 • Lions Mixed Test",
    "Knockout • Marseille" to "Round of 16 • Phocaean Mix",
    "Knockout • Lyon" to "Round of 16 • Lumière Mix",
    "Knockout • Monaco" to "Round of 16 • Principality Mix",
    "Knockout • Frankfurt" to "Round of 16 • Eagles Mix",
    "Knockout • Leverkusen" to "Round of 16 • Werkself Mix",
    "Knockout • Leipzig" to "Round of 16 • High-Tempo Mix",
    "Knockout • Eindhoven" to "Round of 16 • Brabant Mix",
    "Knockout • Rotterdam" to "Round of 16 • Harbour Mix",
    "Knockout • Glasgow" to "Round of 16 • Old Firm Mix",
    "Knockout • Istanbul" to "Round of 16 • Eurasia Mix",
    "Knockout • Athens" to "Round of 16 • Hellas Mix",
    "Knockout • Bruges" to "Round of 16 • Flanders Mix",
    "Knockout • Brussels" to "Round of 16 • Royal Cup Mix",
    "Knockout • Vienna" to "Round of 16 • Danube Mix",
    "Knockout • Prague" to "Round of 16 • Vltava Mix",
    "Knockout • Warsaw" to "Round of 16 • Vistula Mix",
    "Knockout • Zagreb" to "Round of 16 • Adriatic Mix",
    "Knockout • Belgrade" to "Round of 16 • Marakana Mix",
    "Knockout • Copenhagen" to "Round of 16 • Øresund Mix",
    "Knockout • Stockholm" to "Round of 16 • Nordic Knockouts",
    "Knockout • Dublin" to "Round of 16 • Emerald Mix",
    "Knockout • Cardiff" to "Round of 16 • Dragon Cup Mix",
    "Knockout • Newcastle" to "Round of 16 • Tyneside Mix",
    "Knockout • Birmingham" to "Round of 16 • Midlands Mix",
    "Knockout • Brighton" to "Round of 16 • Seagulls Mix",
    "Knockout • Villarreal" to "Round of 16 • Cerámica Mix",
    "Knockout • San Sebastián" to "Round of 16 • Anoeta Mix",
    "Knockout • Bergamo" to "Round of 16 • Goddess Mix",
    "Knockout • Florence" to "Round of 16 • Viola Mix",
    "Knockout • Bologna" to "Round of 16 • Rossoblù Mix",
    "Knockout • Stuttgart" to "Round of 16 • Swabian Mix",
    "Knockout • Hamburg" to "Round of 16 • Hanseatic Mix",
    "Knockout • Bremen" to "Round of 16 • North Sea Mix",
    "Knockout • Lille" to "Round of 16 • Mastiffs Mix",
    "Knockout • Nice" to "Round of 16 • Côte d'Azur Mix",
    "Knockout • Salzburg" to "Round of 16 • Mozart Cup Mix",
    "Knockout • Basel" to "Round of 16 • Swiss Knockout Mix"
)

private val quarterFinalThemes: List<Pair<String, String>> = listOf(
    "QF • Bernabéu Night" to "Quarter-Final • Mixed Pressure",
    "QF • Camp Nou Classic" to "Quarter-Final • Tiki-Taka Mix",
    "QF • Anfield Roar" to "Quarter-Final • European Mix",
    "QF • Old Trafford" to "Quarter-Final • Theatre Mix",
    "QF • San Siro Clash" to "Quarter-Final • Italian Mix",
    "QF • Allianz Arena" to "Quarter-Final • German Power Mix",
    "QF • Signal Iduna" to "Quarter-Final • Dortmund Mix",
    "QF • Parc des Princes" to "Quarter-Final • Parisian Mix",
    "QF • Stamford Bridge" to "Quarter-Final • West London Mix",
    "QF • Emirates Night" to "Quarter-Final • North London Mix",
    "QF • Etihad Arena" to "Quarter-Final • Possession Mix",
    "QF • Metropolitano" to "Quarter-Final • Grit & Steel Mix",
    "QF • Olimpico Rome" to "Quarter-Final • Gladiator Mix",
    "QF • Maradona Bowl" to "Quarter-Final • Vesuvius Mix",
    "QF • Juventus Arena" to "Quarter-Final • Old Lady Mix",
    "QF • Johan Cruyff" to "Quarter-Final • Dutch Masters Mix",
    "QF • Estádio da Luz" to "Quarter-Final • Eagles Mixed Test",
    "QF • Estádio Dragão" to "Quarter-Final • Dragons Mix",
    "QF • José Alvalade" to "Quarter-Final • Lisbon Lions Mix",
    "QF • Sánchez-Pizjuán" to "Quarter-Final • Europa Kings Mix",
    "QF • Mestalla Heat" to "Quarter-Final • Bat Crest Mix",
    "QF • San Mamés Fire" to "Quarter-Final • Basque Grit Mix",
    "QF • Vélodrome Storm" to "Quarter-Final • Mediterranean Mix",
    "QF • BayArena Rush" to "Quarter-Final • Invincible Mix",
    "QF • Waldstadion" to "Quarter-Final • Europa Surge Mix",
    "QF • Tottenham Bowl" to "Quarter-Final • White Hart Mix",
    "QF • St. James' Roar" to "Quarter-Final • Magpies Mix",
    "QF • Villa Park" to "Quarter-Final • 1982 Heritage Mix",
    "QF • Celtic Park" to "Quarter-Final • Paradise Mix",
    "QF • Ibrox Night" to "Quarter-Final • Glasgow Grit Mix",
    "QF • Atatürk Bowl" to "Quarter-Final • Istanbul Mix",
    "QF • Rams Park" to "Quarter-Final • Hellas & Asia Mix",
    "QF • De Kuip Storm" to "Quarter-Final • Dutch Cup Mix",
    "QF • Philips Arena" to "Quarter-Final • 1988 Glory Mix",
    "QF • Maracanã" to "Quarter-Final • Carioca Mix",
    "QF • La Bombonera" to "Quarter-Final • Libertadores Mix",
    "QF • Monumental" to "Quarter-Final • River Plate Mix",
    "QF • Azteca" to "Quarter-Final • Altitude Classic",
    "QF • Lusail Arena" to "Quarter-Final • Desert Glory Mix",
    "QF • Wembley Arch" to "Quarter-Final • Home of Football",
    "QF • Stade de France" to "Quarter-Final • Saint-Denis Mix",
    "QF • Olympiastadion" to "Quarter-Final • Berlin Wall Mix",
    "QF • Puskás Aréna" to "Quarter-Final • Magyar Magic Mix",
    "QF • Hampden Park" to "Quarter-Final • Volley Heritage",
    "QF • Ernst-Happel" to "Quarter-Final • Vienna Classic",
    "QF • Parken Arena" to "Quarter-Final • Danish Dynamite",
    "QF • Aviva Stadium" to "Quarter-Final • Dublin Night Mix",
    "QF • Principality" to "Quarter-Final • Roof Closed Mix",
    "QF • Red Bull Leipzig" to "Quarter-Final • Gegenpress Mix",
    "QF • Gewiss Arena" to "Quarter-Final • Bergamo Blitz",
    "QF • Artemio Franchi" to "Quarter-Final • Renaissance Mix",
    "QF • Anoeta Night" to "Quarter-Final • Txuri-Urdin Mix",
    "QF • La Cerámica" to "Quarter-Final • Giant Killer Mix",
    "QF • Louis II Night" to "Quarter-Final • 2004 Run Mix",
    "QF • Groupama Arena" to "Quarter-Final • Seven-in-a-Row Mix"
)

private val semiFinalThemes: List<Pair<String, String>> = listOf(
    "SF • Madrid Derby" to "Semi-Final • Boss Mixed Duel",
    "SF • El Clásico" to "Semi-Final • Heavyweight Mix",
    "SF • Der Klassiker" to "Semi-Final • German Titans Mix",
    "SF • Derby della Madonnina" to "Semi-Final • Milan Boss Mix",
    "SF • North-West Clash" to "Semi-Final • English Giants Mix",
    "SF • London Showdown" to "Semi-Final • Capital Boss Mix",
    "SF • Le Classique" to "Semi-Final • French Rivalry Mix",
    "SF • O Clássico" to "Semi-Final • Portuguese Boss Mix",
    "SF • De Klassieker" to "Semi-Final • Dutch Titans Mix",
    "SF • Superclásico" to "Semi-Final • South American Mix",
    "SF • Anfield Comeback" to "Semi-Final • 4-0 Miracle Mix",
    "SF • Bernabéu Remontada" to "Semi-Final • Late Drama Mix",
    "SF • Istanbul Prelude" to "Semi-Final • 2005 Road Mix",
    "SF • Camp Nou 2012" to "Semi-Final • 10-Man Wall Mix",
    "SF • Munich 2013" to "Semi-Final • Treble March Mix",
    "SF • Amsterdam 2019" to "Semi-Final • Stoppage Time Mix",
    "SF • Lisbon 2020" to "Semi-Final • Single-Leg Mix",
    "SF • Etihad 2023" to "Semi-Final • Treble Blitz Mix",
    "SF • Wembley 2024" to "Semi-Final • Road to London Mix",
    "SF • Munich 2025" to "Semi-Final • New Era Boss Mix",
    "SF • World Cup 1970" to "Semi-Final • Game of Century",
    "SF • World Cup 1982" to "Semi-Final • Seville Thriller",
    "SF • World Cup 1990" to "Semi-Final • Turin Shootout",
    "SF • World Cup 1998" to "Semi-Final • Saint-Denis Mix",
    "SF • World Cup 2006" to "Semi-Final • Dortmund 119' Mix",
    "SF • World Cup 2014" to "Semi-Final • Belo Horizonte Mix",
    "SF • World Cup 2018" to "Semi-Final • Moscow Extra Time",
    "SF • World Cup 2022" to "Semi-Final • Lusail Magic Mix",
    "SF • Euro 1984" to "Semi-Final • Platini Classic",
    "SF • Euro 1996" to "Semi-Final • Wembley Penalties",
    "SF • Euro 2000" to "Semi-Final • Amsterdam Shootout",
    "SF • Euro 2008" to "Semi-Final • Vienna Surge Mix",
    "SF • Euro 2012" to "Semi-Final • Warsaw Balotelli",
    "SF • Euro 2016" to "Semi-Final • Marseille Double",
    "SF • Euro 2020" to "Semi-Final • Wembley Shootout",
    "SF • Euro 2024" to "Semi-Final • Munich Wonderkid",
    "SF • Copa 2015" to "Semi-Final • Santiago Fire Mix",
    "SF • Copa 2019" to "Semi-Final • Mineirão Clash",
    "SF • Copa 2021" to "Semi-Final • Brasília Shootout",
    "SF • Copa 2024" to "Semi-Final • Charlotte Brawl",
    "SF • San Siro 2003" to "Semi-Final • Tactical Chess",
    "SF • Stamford 2009" to "Semi-Final • 93rd Minute Mix",
    "SF • Bernabéu 2011" to "Semi-Final • Solo Run Mix",
    "SF • Dortmund 2013" to "Semi-Final • Four-Goal Blitz",
    "SF • Turin 2015" to "Semi-Final • Morata Return Mix",
    "SF • Calderon 2016" to "Semi-Final • Simeone Fortress",
    "SF • Rome 2018" to "Semi-Final • Seven-Goal Storm",
    "SF • Paris 2021" to "Semi-Final • Counterattack Mix",
    "SF • Villarreal 2022" to "Semi-Final • Cerámica Scare",
    "SF • Milan 2023" to "Semi-Final • Derby Boss Mix",
    "SF • Munich 2024" to "Semi-Final • Joselu Double Mix",
    "SF • Europa Kings" to "Semi-Final • Thursday Legends",
    "SF • Golden Generation" to "Semi-Final • Icons Mix",
    "SF • Ballon d'Or Era" to "Semi-Final • Legends Duel",
    "SF • Treble Hunters" to "Semi-Final • Elite Trio Mix"
)

private val finalHardThemes: List<Pair<String, String>> = listOf(
    "FINAL • Wembley 1966" to "Championship • Harder Elite Mix",
    "FINAL • Azteca 1970" to "Championship • Pelé Crown Mix",
    "FINAL • Munich 1974" to "Championship • Kaiser vs Cruyff",
    "FINAL • Buenos Aires 1978" to "Championship • Kempes Gold Mix",
    "FINAL • Madrid 1982" to "Championship • Rossi Triumph Mix",
    "FINAL • Azteca 1986" to "Championship • Maradona Peak Mix",
    "FINAL • Rome 1990" to "Championship • Matthäus Crown",
    "FINAL • Pasadena 1994" to "Championship • Rose Bowl Shootout",
    "FINAL • Saint-Denis 1998" to "Championship • Zidane Double Mix",
    "FINAL • Yokohama 2002" to "Championship • Fenômeno Final",
    "FINAL • Berlin 2006" to "Championship • Azzurri Fourth Star",
    "FINAL • Soccer City 2010" to "Championship • Iniesta 116' Mix",
    "FINAL • Maracanã 2014" to "Championship • Götze Volley Mix",
    "FINAL • Luzhniki 2018" to "Championship • Six-Goal Final",
    "FINAL • Lusail 2022" to "Championship • Greatest Final Mix",
    "FINAL • Camp Nou 1999" to "Championship • Treble Miracle",
    "FINAL • Paris 2000" to "Championship • All-Spanish Final",
    "FINAL • Milan 2001" to "Championship • Kahn Shootout",
    "FINAL • Glasgow 2002" to "Championship • Zidane Volley Mix",
    "FINAL • Manchester 2003" to "Championship • All-Italian Final",
    "FINAL • Gelsenkirchen 2004" to "Championship • Mourinho Shock",
    "FINAL • Istanbul 2005" to "Championship • Miracle Night Mix",
    "FINAL • Paris 2006" to "Championship • Rainy Comeback",
    "FINAL • Athens 2007" to "Championship • Milan Revenge Mix",
    "FINAL • Moscow 2008" to "Championship • Rainy Shootout",
    "FINAL • Rome 2009" to "Championship • Pep's First Crown",
    "FINAL • Madrid 2010" to "Championship • Inter Treble Mix",
    "FINAL • Wembley 2011" to "Championship • Peak Tiki-Taka",
    "FINAL • Munich 2012" to "Championship • Drogba Night Mix",
    "FINAL • Wembley 2013" to "Championship • Robben 89' Mix",
    "FINAL • Lisbon 2014" to "Championship • La Décima Mix",
    "FINAL • Berlin 2015" to "Championship • MSN Treble Mix",
    "FINAL • Milan 2016" to "Championship • San Siro Shootout",
    "FINAL • Cardiff 2017" to "Championship • Back-to-Back Mix",
    "FINAL • Kyiv 2018" to "Championship • Bale Overhead Mix",
    "FINAL • Madrid 2019" to "Championship • Six Times Mix",
    "FINAL • Lisbon 2020" to "Championship • Bayern Perfect 11",
    "FINAL • Porto 2021" to "Championship • Havertz Crown Mix",
    "FINAL • Paris 2022" to "Championship • Courtois Wall Mix",
    "FINAL • Istanbul 2023" to "Championship • Rodri Treble Mix",
    "FINAL • Wembley 2024" to "Championship • 15th Crown Mix",
    "FINAL • Munich 2025" to "Championship • Paris Glory Mix",
    "FINAL • Munich 1988" to "Championship • Van Basten Volley",
    "FINAL • Gothenburg 1992" to "Championship • Danish Miracle",
    "FINAL • Wembley 1996" to "Championship • First Golden Goal",
    "FINAL • Rotterdam 2000" to "Championship • Trezeguet Strike",
    "FINAL • Lisbon 2004" to "Championship • Greek Odyssey Mix",
    "FINAL • Vienna 2008" to "Championship • Spanish Dawn Mix",
    "FINAL • Kyiv 2012" to "Championship • Four-Goal Masterclass",
    "FINAL • Paris 2016" to "Championship • Éder Thunder Mix",
    "FINAL • Wembley 2020" to "Championship • Donnarumma Hands",
    "FINAL • Berlin 2024" to "Championship • La Roja Fourth",
    "FINAL • Maracanã 2021" to "Championship • Di María Lob Mix",
    "FINAL • Miami 2024" to "Championship • Lautaro 112' Mix",
    "FINAL • Dublin 2024" to "Championship • Lookman Hat-Trick",
    "FINAL • Seville 1986" to "Championship • Four Saved Kicks",
    "FINAL • Bari 1991" to "Championship • Balkan Champions",
    "FINAL • Lisbon 1967" to "Championship • Lisbon Lions Mix",
    "FINAL • Rotterdam 1982" to "Championship • Villa European Cup",
    "FINAL • Munich 1997" to "Championship • Ricken Chip Mix"
)

private fun buildCrossModeRawQuestions(seed: Long): Map<String, List<RawRoadQuestion>> {
    val rng = Random(seed)

    val playerRaw = generatePlayerRound(count = 80, random = rng).mapIndexed { idx, q ->
        val clueText = "${q.nationality} • ${q.position} • ${q.league} • ${q.trophies}"
        RawRoadQuestion(
            id = "mx_pl_$idx",
            prompt = "Guess the footballer from this scout dossier",
            correctAnswer = q.correctPlayer,
            wrongAnswers = q.options.filter { it != q.correctPlayer },
            factNote = "${q.correctPlayer} — $clueText.",
            visual = RoadQuestionVisual.PlayerDossier(q)
        )
    }

    val stadiumRaw = generateStadiumRound(count = 80, random = rng).mapIndexed { idx, q ->
        RawRoadQuestion(
            id = "mx_st_$idx",
            prompt = "Identify this iconic football stadium",
            correctAnswer = q.correctStadium,
            wrongAnswers = q.options.filter { it != q.correctStadium },
            factNote = "${q.correctStadium} (${q.league}) — nicknamed ${q.nickname}, capacity ${q.capacity}.",
            visual = RoadQuestionVisual.StadiumCard(q)
        )
    }

    val numberRaw = generateShirtNumberRound(count = 80, random = rng).mapIndexed { idx, q ->
        RawRoadQuestion(
            id = "mx_num_$idx",
            prompt = "Which iconic shirt number did ${q.playerShortName} wear?",
            correctAnswer = "#${q.correctNumber}",
            wrongAnswers = q.options.filter { it != q.correctNumber }.map { "#$it" },
            factNote = "${q.playerShortName} famously wore #${q.correctNumber} for ${q.club} (${q.season}).",
            visual = RoadQuestionVisual.JerseyNumber(q)
        )
    }

    val careerRaw = generateCareerPathRound(count = 95, random = rng).mapIndexed { idx, q ->
        val trail = q.stops.joinToString(" → ") { it.club }
        RawRoadQuestion(
            id = "mx_cp_$idx",
            prompt = "Which footballer followed this career path?",
            correctAnswer = q.correctPlayer,
            wrongAnswers = q.options.filter { it != q.correctPlayer },
            factNote = "${q.correctPlayer} played for $trail.",
            visual = RoadQuestionVisual.CareerTimeline(q)
        )
    }

    val missingXiRaw = generateMissingXiRound(count = 45, random = rng).mapIndexed { idx, q ->
        RawRoadQuestion(
            id = "mx_xi_$idx",
            prompt = "Who is the missing starter in ${q.matchTitle}?",
            correctAnswer = q.missingPlayerName,
            wrongAnswers = q.options.filter { it != q.missingPlayerName },
            factNote = "${q.missingPlayerName} started in ${q.matchTitle} (${q.competitionBadge}).",
            visual = RoadQuestionVisual.MissingXiPitch(q)
        )
    }

    val transferRaw = generateTransferRound(count = 80, random = rng).mapIndexed { idx, q ->
        RawRoadQuestion(
            id = "mx_tr_$idx",
            prompt = "Guess the transfer fee bracket for ${q.playerName}",
            correctAnswer = q.correctRange,
            wrongAnswers = q.options.filter { it != q.correctRange },
            factNote = "${q.playerName} joined ${q.toClub} from ${q.fromClub} for ${q.confirmedFeeLabel}.",
            visual = RoadQuestionVisual.TransferTicket(q)
        )
    }

    val scoreRaw = generateScoreRound(count = 110, random = rng).mapIndexed { idx, q ->
        RawRoadQuestion(
            id = "mx_sc_$idx",
            prompt = "What was the final score of this historic match?",
            correctAnswer = q.correctScore,
            wrongAnswers = q.options.filter { it != q.correctScore },
            factNote = "${q.homeTeam} ${q.correctScore} ${q.awayTeam} (${q.venue}). ${q.note}",
            visual = RoadQuestionVisual.ScoreboardMatch(q)
        )
    }

    val finalScoresOnly = scoreRaw.filter {
        val v = it.visual as? RoadQuestionVisual.ScoreboardMatch
        val stage = v?.question?.stage.orEmpty()
        stage.contains("Final", ignoreCase = true) && !stage.contains("Semi", ignoreCase = true)
    }

    val impostorRaw = generateImpostorRound(count = 80, random = rng).mapIndexed { idx, q ->
        val impName = q.impostor.name
        RawRoadQuestion(
            id = "mx_imp_$idx",
            prompt = "Spot the IMPOSTOR who breaks the connection",
            correctAnswer = impName,
            wrongAnswers = q.candidates.map { it.name }.filter { it != impName },
            factNote = "$impName is the odd one out — ${q.explanation}",
            visual = RoadQuestionVisual.ImpostorGrid(q)
        )
    }

    return mapOf(
        "player" to playerRaw,
        "stadium" to stadiumRaw,
        "number" to numberRaw,
        "career" to careerRaw,
        "missing_xi" to missingXiRaw,
        "transfer" to transferRaw,
        "score" to scoreRaw,
        "final_score" to finalScoresOnly,
        "impostor" to impostorRaw
    )
}

private fun pickDistinctQuestions(
    sources: List<List<RawRoadQuestion>>,
    packIndex: Int,
    tierSalt: Int,
    questionsPerPack: Int = 8
): List<RawRoadQuestion> {
    val rng = Random(packIndex.toLong() * 31337L + tierSalt.toLong() * 7919L + 2026L)
    val chosen = ArrayList<RawRoadQuestion>(questionsPerPack)
    val usedKeys = HashSet<String>()

    // Round-robin across mixed categories so every quiz has genuine multi-mode variety
    val shuffledSources = sources.filter { it.isNotEmpty() }.map { it.shuffled(rng) }
    var cursor = 0
    var safety = 0
    while (chosen.size < questionsPerPack && safety < 240) {
        val bucket = shuffledSources[cursor % shuffledSources.size]
        val candidate = bucket[(packIndex + safety) % bucket.size]
        val uniqueKey = "${candidate.id}|${candidate.correctAnswer}|${candidate.factNote}"
        if (candidate.wrongAnswers.size >= 3 && usedKeys.add(uniqueKey)) {
            chosen.add(candidate.copy(id = "${candidate.id}_${tierSalt}_$packIndex"))
        }
        cursor += 1
        safety += 1
    }
    return chosen
}

private fun buildAllExtraRoadPacks(): List<RoadThemePack> {
    val pools = buildCrossModeRawQuestions(seed = 20261230L)
    val players = pools["player"].orEmpty()
    val stadiums = pools["stadium"].orEmpty()
    val numbers = pools["number"].orEmpty()
    val careers = pools["career"].orEmpty()
    val missingXis = pools["missing_xi"].orEmpty()
    val transfers = pools["transfer"].orEmpty()
    val scores = pools["score"].orEmpty()
    val finalScores = pools["final_score"].orEmpty().ifEmpty { scores }
    val impostors = pools["impostor"].orEmpty()

    val packs = ArrayList<RoadThemePack>(280)

    // 1. +55 Group Stage mixed quizzes (Easy-Medium mix)
    groupStageThemes.forEachIndexed { i, (venue, title) ->
        packs.add(
            RoadThemePack(
                id = "gs_mix_${(i + 1).toString().padStart(2, '0')}",
                venueTag = venue,
                challengeTitle = title,
                categoryLabel = "Mixed Group Stage",
                preferredTiers = setOf(RoadStageTier.GROUP_STAGE),
                rawQuestions = pickDistinctQuestions(
                    sources = listOf(players, stadiums, numbers, careers, scores, transfers),
                    packIndex = i,
                    tierSalt = 101,
                    questionsPerPack = 8
                )
            )
        )
    }

    // 2. +55 Round of 16 mixed quizzes (Medium mix)
    roundOf16Themes.forEachIndexed { i, (venue, title) ->
        packs.add(
            RoadThemePack(
                id = "r16_mix_${(i + 1).toString().padStart(2, '0')}",
                venueTag = venue,
                challengeTitle = title,
                categoryLabel = "Mixed Round of 16",
                preferredTiers = setOf(RoadStageTier.ROUND_OF_16),
                rawQuestions = pickDistinctQuestions(
                    sources = listOf(careers, players, stadiums, transfers, scores, numbers, impostors),
                    packIndex = i,
                    tierSalt = 202,
                    questionsPerPack = 8
                )
            )
        )
    }

    // 3. +55 Quarter-Final mixed quizzes (Medium-Hard mix)
    quarterFinalThemes.forEachIndexed { i, (venue, title) ->
        packs.add(
            RoadThemePack(
                id = "qf_mix_${(i + 1).toString().padStart(2, '0')}",
                venueTag = venue,
                challengeTitle = title,
                categoryLabel = "Mixed Quarter-Final",
                preferredTiers = setOf(RoadStageTier.QUARTER_FINAL),
                rawQuestions = pickDistinctQuestions(
                    sources = listOf(transfers, scores, careers, missingXis, impostors, numbers, hardChampionshipFinalQuestions),
                    packIndex = i,
                    tierSalt = 303,
                    questionsPerPack = 8
                )
            )
        )
    }

    // 4. +55 Semi-Final mixed quizzes (Hard mix)
    semiFinalThemes.forEachIndexed { i, (venue, title) ->
        packs.add(
            RoadThemePack(
                id = "sf_mix_${(i + 1).toString().padStart(2, '0')}",
                venueTag = venue,
                challengeTitle = title,
                categoryLabel = "Mixed Semi-Final",
                preferredTiers = setOf(RoadStageTier.SEMI_FINAL),
                rawQuestions = pickDistinctQuestions(
                    sources = listOf(hardChampionshipFinalQuestions, missingXis, scores, transfers, impostors, careers),
                    packIndex = i,
                    tierSalt = 404,
                    questionsPerPack = 8
                )
            )
        )
    }

    // 5. +60 Final mixed quizzes (Harder Championship Elite mix)
    finalHardThemes.forEachIndexed { i, (venue, title) ->
        packs.add(
            RoadThemePack(
                id = "fin_mix_${(i + 1).toString().padStart(2, '0')}",
                venueTag = venue,
                challengeTitle = title,
                categoryLabel = "Elite Mixed Final",
                preferredTiers = setOf(RoadStageTier.FINAL),
                rawQuestions = pickDistinctQuestions(
                    sources = listOf(
                        hardChampionshipFinalQuestions,
                        finalScores,
                        missingXis,
                        hardChampionshipFinalQuestions, // double-weighted for Championship-level difficulty
                        impostors,
                        transfers,
                        careers
                    ),
                    packIndex = i,
                    tierSalt = 505,
                    questionsPerPack = 8
                )
            )
        )
    }

    return packs
}
