package com.stepan.stepball.data

import com.stepan.stepball.model.Top5Question

internal val top5TournamentClubAndGlobalQuestions: List<Top5Question> = listOf(
    q5(
        "wc_alltime_goals", "World Cup",
        "Top 5 All-Time FIFA World Cup Goalscorers",
        listOf(
            e5(1, "Kylian Mbappé", "France", "22 goals"),
            e5(2, "Lionel Messi", "Argentina", "21 goals"),
            e5(3, "Miroslav Klose", "Germany", "16 goals"),
            e5(4, "Ronaldo Nazário", "Brazil", "15 goals"),
            e5(5, "Gerd Müller", "West Germany", "14 goals")
        ),
        listOf(nm5("Harry Kane", 6, "14 goals"), nm5("Just Fontaine", 7, "13 goals")),
        hint = "Mbappé and Messi both shattered Miroslav Klose's record at World Cup 2026."
    ),
    q5(
        "wc_2026_goals", "World Cup 2026",
        "Top 5 FIFA World Cup 2026 Goalscorers",
        listOf(
            e5(1, "Kylian Mbappé", "France", "10 goals"),
            e5(2, "Lionel Messi", "Argentina", "8 goals"),
            e5(3, "Jude Bellingham", "England", "7 goals"),
            e5(4, "Erling Haaland", "Norway", "7 goals"),
            e5(5, "Harry Kane", "England", "6 goals")
        ),
        listOf(nm5("Ousmane Dembélé", 6, "6 goals"), nm5("Mikel Oyarzabal", 7, "5 goals")),
        hint = "Mbappé defended his Golden Boot with 10 goals ahead of Messi on 8."
    ),
    q5(
        "wc_alltime_apps", "World Cup",
        "Top 5 All-Time World Cup Appearances",
        listOf(
            e5(1, "Lionel Messi", "Argentina", "26 apps"),
            e5(2, "Lothar Matthäus", "Germany", "25 apps"),
            e5(3, "Miroslav Klose", "Germany", "24 apps"),
            e5(4, "Paolo Maldini", "Italy", "23 apps"),
            e5(5, "Cristiano Ronaldo", "Portugal", "22 apps")
        ),
        listOf(nm5("Diego Maradona", 6, "21 apps"), nm5("Uwe Seeler", 7, "21 apps")),
        hint = "Messi broke Matthäus's record in the 2022 Final."
    ),
    q5(
        "wc_2022_goals", "World Cup 2022",
        "Top 5 FIFA World Cup 2022 Goalscorers",
        listOf(
            e5(1, "Kylian Mbappé", "France", "8 goals"),
            e5(2, "Lionel Messi", "Argentina", "7 goals"),
            e5(3, "Julián Álvarez", "Argentina", "4 goals"),
            e5(4, "Olivier Giroud", "France", "4 goals"),
            e5(5, "Richarlison", "Brazil", "3 goals")
        ),
        listOf(nm5("Cody Gakpo", 6, "3 goals"), nm5("Marcus Rashford", 7, "3 goals")),
        hint = "Both finalists put two strikers each inside the Top 4."
    ),
    q5(
        "wc_2018_goals", "World Cup 2018",
        "Top 5 FIFA World Cup 2018 Goalscorers",
        listOf(
            e5(1, "Harry Kane", "England", "6 goals"),
            e5(2, "Antoine Griezmann", "France", "4 goals"),
            e5(3, "Romelu Lukaku", "Belgium", "4 goals"),
            e5(4, "Kylian Mbappé", "France", "4 goals"),
            e5(5, "Cristiano Ronaldo", "Portugal", "4 goals")
        ),
        listOf(nm5("Denis Cheryshev", 6, "4 goals"), nm5("Eden Hazard", 7, "3 goals")),
        hint = "Harry Kane won the Golden Boot two goals ahead of a crowded 4-goal tier."
    ),
    q5(
        "wc_2014_goals", "World Cup 2014",
        "Top 5 FIFA World Cup 2014 Goalscorers",
        listOf(
            e5(1, "James Rodríguez", "Colombia", "6 goals"),
            e5(2, "Thomas Müller", "Germany", "5 goals"),
            e5(3, "Neymar", "Brazil", "4 goals"),
            e5(4, "Lionel Messi", "Argentina", "4 goals"),
            e5(5, "Robin van Persie", "Netherlands", "4 goals")
        ),
        listOf(nm5("Karim Benzema", 6, "3 goals"), nm5("Arjen Robben", 7, "3 goals")),
        hint = "Colombia's #10 lit up Brazil 2014 to claim the Golden Boot."
    ),
    q5(
        "wc_2010_goals", "World Cup 2010",
        "Top 5 FIFA World Cup 2010 Goalscorers",
        listOf(
            e5(1, "Thomas Müller", "Germany", "5 goals"),
            e5(2, "David Villa", "Spain", "5 goals"),
            e5(3, "Wesley Sneijder", "Netherlands", "5 goals"),
            e5(4, "Diego Forlán", "Uruguay", "5 goals"),
            e5(5, "Gonzalo Higuaín", "Argentina", "4 goals")
        ),
        listOf(nm5("Miroslav Klose", 6, "4 goals"), nm5("Robert Vittek", 7, "4 goals")),
        hint = "Four players finished tied on 5 goals in South Africa."
    ),
    q5(
        "wc_2006_goals", "World Cup 2006",
        "Top 5 FIFA World Cup 2006 Goalscorers",
        listOf(
            e5(1, "Miroslav Klose", "Germany", "5 goals"),
            e5(2, "Hernán Crespo", "Argentina", "3 goals"),
            e5(3, "Thierry Henry", "France", "3 goals"),
            e5(4, "Ronaldo Nazário", "Brazil", "3 goals"),
            e5(5, "Zinedine Zidane", "France", "3 goals")
        ),
        listOf(nm5("Lukas Podolski", 6, "3 goals"), nm5("Fernando Torres", 7, "3 goals")),
        hint = "Two French icons join Crespo, Ronaldo, and Golden Boot winner Klose."
    ),
    q5(
        "wc_2002_goals", "World Cup 2002",
        "Top 5 FIFA World Cup 2002 Goalscorers",
        listOf(
            e5(1, "Ronaldo Nazário", "Brazil", "8 goals"),
            e5(2, "Rivaldo", "Brazil", "5 goals"),
            e5(3, "Miroslav Klose", "Germany", "5 goals"),
            e5(4, "Jon Dahl Tomasson", "Denmark", "4 goals"),
            e5(5, "Christian Vieri", "Italy", "4 goals")
        ),
        listOf(nm5("Michael Ballack", 6, "3 goals"), nm5("Henrik Larsson", 7, "3 goals")),
        hint = "Brazil's iconic R9 and Rivaldo combined for 13 goals."
    ),
    q5(
        "wc_1998_goals", "World Cup 1998",
        "Top 5 FIFA World Cup 1998 Goalscorers",
        listOf(
            e5(1, "Davor Šuker", "Croatia", "6 goals"),
            e5(2, "Gabriel Batistuta", "Argentina", "5 goals"),
            e5(3, "Christian Vieri", "Italy", "5 goals"),
            e5(4, "Ronaldo Nazário", "Brazil", "4 goals"),
            e5(5, "Marcelo Salas", "Chile", "4 goals")
        ),
        listOf(nm5("Luis Hernández", 6, "4 goals"), nm5("Thierry Henry", 7, "3 goals")),
        hint = "Croatia's #9 carried his debut nation to third place."
    ),
    q5(
        "wc_alltime_assists", "World Cup",
        "Top 5 All-Time World Cup Assist Providers",
        listOf(
            e5(1, "Pelé", "Brazil", "10 assists"),
            e5(2, "Lionel Messi", "Argentina", "8 assists"),
            e5(3, "Diego Maradona", "Argentina", "8 assists"),
            e5(4, "Pierre Littbarski", "West Germany", "7 assists"),
            e5(5, "Thomas Müller", "Germany", "6 assists")
        ),
        listOf(nm5("Grzegorz Lato", 6, "6 assists"), nm5("David Beckham", 7, "6 assists")),
        hint = "Both Pelé and Maradona sit on the podium alongside Messi."
    ),
    q5(
        "wc_final_scorers", "World Cup Finals",
        "Top 5 FIFA World Cup Final Goalscorers",
        listOf(
            e5(1, "Kylian Mbappé", "France", "4 goals"),
            e5(2, "Geoff Hurst", "England", "3 goals"),
            e5(3, "Pelé", "Brazil", "3 goals"),
            e5(4, "Vavá", "Brazil", "3 goals"),
            e5(5, "Zinedine Zidane", "France", "3 goals")
        ),
        listOf(nm5("Lionel Messi", 6, "2 goals"), nm5("Ronaldo Nazário", 7, "2 goals")),
        hint = "Mbappé overtook everyone with his 2022 Final hat-trick."
    ),
    q5(
        "wc_2022_assists", "World Cup 2022",
        "Top 5 World Cup 2022 Assist Leaders",
        listOf(
            e5(1, "Lionel Messi", "Argentina", "3 assists"),
            e5(2, "Antoine Griezmann", "France", "3 assists"),
            e5(3, "Bruno Fernandes", "Portugal", "3 assists"),
            e5(4, "Harry Kane", "England", "3 assists"),
            e5(5, "Ivan Perišić", "Croatia", "3 assists")
        ),
        listOf(nm5("Kylian Mbappé", 6, "2 assists"), nm5("Ousmane Dembélé", 7, "2 assists")),
        hint = "All five finished locked on 3 assists each in Qatar."
    ),
    q5(
        "wc_brazil_scorers", "World Cup • Brazil",
        "Top 5 Brazil All-Time World Cup Goalscorers",
        listOf(
            e5(1, "Ronaldo Nazário", "Brazil", "15 goals"),
            e5(2, "Pelé", "Brazil", "12 goals"),
            e5(3, "Ademir", "Brazil", "9 goals"),
            e5(4, "Vavá", "Brazil", "9 goals"),
            e5(5, "Jairzinho", "Brazil", "9 goals")
        ),
        listOf(nm5("Neymar", 6, "8 goals"), nm5("Rivaldo", 7, "8 goals")),
        hint = "Neymar just missed the Top 5 with 8 World Cup goals."
    ),
    q5(
        "euro_alltime_goals", "UEFA Euro",
        "Top 5 All-Time UEFA Euro Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Portugal", "14 goals"),
            e5(2, "Michel Platini", "France", "9 goals"),
            e5(3, "Alan Shearer", "England", "7 goals"),
            e5(4, "Antoine Griezmann", "France", "7 goals"),
            e5(5, "Harry Kane", "England", "7 goals")
        ),
        listOf(nm5("Álvaro Morata", 6, "7 goals"), nm5("Zlatan Ibrahimović", 7, "6 goals")),
        hint = "Platini scored all 9 of his Euro goals in 1984 alone."
    ),
    q5(
        "euro_alltime_apps", "UEFA Euro",
        "Top 5 All-Time UEFA Euro Appearances",
        listOf(
            e5(1, "Cristiano Ronaldo", "Portugal", "30 apps"),
            e5(2, "Pepe", "Portugal", "23 apps"),
            e5(3, "João Moutinho", "Portugal", "19 apps"),
            e5(4, "Leonardo Bonucci", "Italy", "18 apps"),
            e5(5, "Bastian Schweinsteiger", "Germany", "18 apps")
        ),
        listOf(nm5("Manuel Neuer", 6, "20 apps"), nm5("Luka Modrić", 7, "16 apps")),
        hint = "Three Portuguese teammates dominate the top spots."
    ),
    q5(
        "euro_2024_goals", "Euro 2024",
        "Top 5 UEFA Euro 2024 Goalscorers",
        listOf(
            e5(1, "Dani Olmo", "Spain", "3 goals"),
            e5(2, "Harry Kane", "England", "3 goals"),
            e5(3, "Cody Gakpo", "Netherlands", "3 goals"),
            e5(4, "Jamal Musiala", "Germany", "3 goals"),
            e5(5, "Georges Mikautadze", "Georgia", "3 goals")
        ),
        listOf(nm5("Ivan Schranz", 6, "3 goals"), nm5("Fabián Ruiz", 7, "2 goals")),
        hint = "Six players shared the Golden Boot on 3 goals, including Georgia's striker."
    ),
    q5(
        "euro_2020_goals", "Euro 2020",
        "Top 5 UEFA Euro 2020 Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Portugal", "5 goals"),
            e5(2, "Patrik Schick", "Czech Republic", "5 goals"),
            e5(3, "Karim Benzema", "France", "4 goals"),
            e5(4, "Emil Forsberg", "Sweden", "4 goals"),
            e5(5, "Romelu Lukaku", "Belgium", "4 goals")
        ),
        listOf(nm5("Harry Kane", 6, "4 goals"), nm5("Raheem Sterling", 7, "3 goals")),
        hint = "Schick tied Ronaldo on 5 goals, including his halfway-line strike."
    ),
    q5(
        "euro_2016_goals", "Euro 2016",
        "Top 5 UEFA Euro 2016 Goalscorers",
        listOf(
            e5(1, "Antoine Griezmann", "France", "6 goals"),
            e5(2, "Cristiano Ronaldo", "Portugal", "3 goals"),
            e5(3, "Olivier Giroud", "France", "3 goals"),
            e5(4, "Dimitri Payet", "France", "3 goals"),
            e5(5, "Gareth Bale", "Wales", "3 goals")
        ),
        listOf(nm5("Nani", 6, "3 goals"), nm5("Álvaro Morata", 7, "3 goals")),
        hint = "Three Frenchmen plus Ronaldo and Bale make up the Top 5."
    ),
    q5(
        "euro_2012_goals", "Euro 2012",
        "Top 5 UEFA Euro 2012 Goalscorers",
        listOf(
            e5(1, "Fernando Torres", "Spain", "3 goals"),
            e5(2, "Mario Gómez", "Germany", "3 goals"),
            e5(3, "Alan Dzagoev", "Russia", "3 goals"),
            e5(4, "Mario Mandžukić", "Croatia", "3 goals"),
            e5(5, "Mario Balotelli", "Italy", "3 goals")
        ),
        listOf(nm5("Cristiano Ronaldo", 6, "3 goals"), nm5("Cesc Fàbregas", 7, "2 goals")),
        hint = "Three players named Mario scored 3 goals each in Poland/Ukraine!"
    ),
    q5(
        "euro_2024_assists", "Euro 2024",
        "Top 5 UEFA Euro 2024 Assist Leaders",
        listOf(
            e5(1, "Lamine Yamal", "Spain", "4 assists"),
            e5(2, "Xavi Simons", "Netherlands", "3 assists"),
            e5(3, "Dani Olmo", "Spain", "2 assists"),
            e5(4, "Fabián Ruiz", "Spain", "2 assists"),
            e5(5, "Nathan Aké", "Netherlands", "2 assists")
        ),
        listOf(nm5("Kylian Mbappé", 6, "2 assists"), nm5("Dennis Man", 7, "2 assists")),
        hint = "A 16-year-old Spanish winger broke the tournament assist record."
    ),
    q5(
        "copa_alltime_goals", "Copa América",
        "Top 5 All-Time Copa América Goalscorers",
        listOf(
            e5(1, "Norberto Méndez", "Argentina", "17 goals"),
            e5(2, "Zizinho", "Brazil", "17 goals"),
            e5(3, "Teodoro Fernández", "Peru", "15 goals"),
            e5(4, "Severino Varela", "Uruguay", "15 goals"),
            e5(5, "Lionel Messi", "Argentina", "14 goals")
        ),
        listOf(nm5("Gabriel Batistuta", 6, "13 goals"), nm5("Eduardo Vargas", 7, "14 goals")),
        hint = "Messi sits 3 goals shy of the all-time South American record."
    ),
    q5(
        "copa_alltime_apps", "Copa América",
        "Top 5 All-Time Copa América Appearances",
        listOf(
            e5(1, "Lionel Messi", "Argentina", "39 apps"),
            e5(2, "Sergio Livingstone", "Chile", "34 apps"),
            e5(3, "Zizinho", "Brazil", "33 apps"),
            e5(4, "Víctor Ugarte", "Bolivia", "30 apps"),
            e5(5, "Carlos Valderrama", "Colombia", "27 apps")
        ),
        listOf(nm5("Ángel Di María", 6, "28 apps"), nm5("Claudio Bravo", 7, "27 apps")),
        hint = "Messi set the all-time Copa América appearance record in 2024."
    ),
    q5(
        "copa_2024_goals", "Copa América 2024",
        "Top 5 Copa América 2024 Goalscorers",
        listOf(
            e5(1, "Lautaro Martínez", "Argentina", "5 goals"),
            e5(2, "Salomón Rondón", "Venezuela", "3 goals"),
            e5(3, "Julián Álvarez", "Argentina", "2 goals"),
            e5(4, "Jhon Córdoba", "Colombia", "2 goals"),
            e5(5, "Luis Díaz", "Colombia", "2 goals")
        ),
        listOf(nm5("Darwin Núñez", 6, "2 goals"), nm5("Eduard Bello", 7, "2 goals")),
        hint = "Lautaro scored the Extra-Time winner in the Final to finish on 5."
    ),
    q5(
        "copa_2021_goals", "Copa América 2021",
        "Top 5 Copa América 2021 Goalscorers",
        listOf(
            e5(1, "Lionel Messi", "Argentina", "4 goals"),
            e5(2, "Luis Díaz", "Colombia", "4 goals"),
            e5(3, "Gianluca Lapadula", "Peru", "3 goals"),
            e5(4, "Lautaro Martínez", "Argentina", "3 goals"),
            e5(5, "Neymar", "Brazil", "2 goals")
        ),
        listOf(nm5("Lucas Paquetá", 6, "2 goals"), nm5("Papu Gómez", 7, "2 goals")),
        hint = "Messi and Colombia's breakout winger shared the Golden Boot."
    ),
    q5(
        "euro_alltime_assists", "UEFA Euro",
        "Top 5 All-Time UEFA Euro Assist Providers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Portugal", "8 assists"),
            e5(2, "Karel Poborský", "Czech Republic", "8 assists"),
            e5(3, "Eden Hazard", "Belgium", "5 assists"),
            e5(4, "Cesc Fàbregas", "Spain", "5 assists"),
            e5(5, "David Beckham", "England", "5 assists")
        ),
        listOf(nm5("Lamine Yamal", 6, "4 assists"), nm5("Kevin De Bruyne", 7, "4 assists")),
        hint = "Ronaldo joined Czech winger Poborský on 8 Euro assists."
    ),

    q5(
        "real_madrid_alltime_goals", "Real Madrid",
        "Top 5 All-Time Real Madrid Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "2009–2018", "450 goals"),
            e5(2, "Karim Benzema", "2009–2023", "354 goals"),
            e5(3, "Raúl", "1994–2010", "323 goals"),
            e5(4, "Alfredo Di Stéfano", "1953–1964", "308 goals"),
            e5(5, "Santillana", "1971–1988", "290 goals")
        ),
        listOf(nm5("Ferenc Puskás", 6, "242 goals"), nm5("Hugo Sánchez", 7, "208 goals")),
        hint = "Two players scored over 350 goals for Los Blancos."
    ),
    q5(
        "barcelona_alltime_goals", "FC Barcelona",
        "Top 5 All-Time FC Barcelona Goalscorers",
        listOf(
            e5(1, "Lionel Messi", "2004–2021", "672 goals"),
            e5(2, "César Rodríguez", "1942–1955", "232 goals"),
            e5(3, "Luis Suárez", "2014–2020", "198 goals"),
            e5(4, "László Kubala", "1951–1961", "194 goals"),
            e5(5, "Josep Samitier", "1919–1932", "184 goals")
        ),
        listOf(nm5("Josep Escolà", 6, "167 goals"), nm5("Samuel Eto'o", 7, "130 goals")),
        hint = "Messi has more than 400 goals above #2."
    ),
    q5(
        "bayern_alltime_goals", "Bayern Munich",
        "Top 5 All-Time Bayern Munich Goalscorers",
        listOf(
            e5(1, "Gerd Müller", "1964–1979", "565 goals"),
            e5(2, "Robert Lewandowski", "2014–2022", "344 goals"),
            e5(3, "Thomas Müller", "2008–2025", "248 goals"),
            e5(4, "Karl-Heinz Rummenigge", "1974–1984", "217 goals"),
            e5(5, "Rainer Ohlhauser", "1961–1970", "215 goals")
        ),
        listOf(nm5("Roland Wohlfarth", 6, "155 goals"), nm5("Dieter Hoeneß", 7, "145 goals")),
        hint = "Two Müllers appear inside the Top 3."
    ),
    q5(
        "manutd_alltime_goals", "Manchester United",
        "Top 5 All-Time Man United Goalscorers",
        listOf(
            e5(1, "Wayne Rooney", "2004–2017", "253 goals"),
            e5(2, "Bobby Charlton", "1956–1973", "249 goals"),
            e5(3, "Denis Law", "1962–1973", "237 goals"),
            e5(4, "Jack Rowley", "1937–1955", "211 goals"),
            e5(5, "Dennis Viollet", "1953–1962", "179 goals")
        ),
        listOf(nm5("George Best", 6, "179 goals"), nm5("Ryan Giggs", 7, "168 goals")),
        hint = "Rooney broke Sir Bobby Charlton's 44-year club record."
    ),
    q5(
        "liverpool_alltime_goals", "Liverpool",
        "Top 5 All-Time Liverpool Goalscorers",
        listOf(
            e5(1, "Ian Rush", "1980–1996", "346 goals"),
            e5(2, "Roger Hunt", "1958–1969", "285 goals"),
            e5(3, "Mohamed Salah", "2017–2026", "245+ goals"),
            e5(4, "Gordon Hodgson", "1925–1936", "241 goals"),
            e5(5, "Billy Liddell", "1946–1961", "228 goals")
        ),
        listOf(nm5("Steven Gerrard", 6, "186 goals"), nm5("Robbie Fowler", 7, "183 goals")),
        hint = "Salah overtook Hodgson and Liddell to reach Liverpool's podium."
    ),
    q5(
        "arsenal_alltime_goals", "Arsenal",
        "Top 5 All-Time Arsenal Goalscorers",
        listOf(
            e5(1, "Thierry Henry", "1999–2012", "228 goals"),
            e5(2, "Ian Wright", "1991–1998", "185 goals"),
            e5(3, "Cliff Bastin", "1929–1947", "178 goals"),
            e5(4, "John Radford", "1964–1976", "149 goals"),
            e5(5, "Jimmy Brain", "1923–1931", "139 goals")
        ),
        listOf(nm5("Ted Drake", 6, "139 goals"), nm5("Robin van Persie", 7, "132 goals")),
        hint = "Henry and Wright lead Arsenal's modern scoring icons."
    ),
    q5(
        "chelsea_alltime_goals", "Chelsea",
        "Top 5 All-Time Chelsea Goalscorers",
        listOf(
            e5(1, "Frank Lampard", "2001–2014", "211 goals"),
            e5(2, "Bobby Tambling", "1959–1970", "202 goals"),
            e5(3, "Kerry Dixon", "1983–1992", "193 goals"),
            e5(4, "Didier Drogba", "2004–2015", "164 goals"),
            e5(5, "Roy Bentley", "1948–1956", "150 goals")
        ),
        listOf(nm5("Peter Osgood", 6, "150 goals"), nm5("Eden Hazard", 7, "110 goals")),
        hint = "A midfielder sits at #1 with 211 goals."
    ),
    q5(
        "mancity_alltime_goals", "Manchester City",
        "Top 5 All-Time Man City Goalscorers",
        listOf(
            e5(1, "Sergio Agüero", "2011–2021", "260 goals"),
            e5(2, "Eric Brook", "1927–1940", "177 goals"),
            e5(3, "Tommy Johnson", "1919–1930", "166 goals"),
            e5(4, "Colin Bell", "1966–1979", "153 goals"),
            e5(5, "Joe Hayes", "1953–1965", "152 goals")
        ),
        listOf(nm5("Raheem Sterling", 6, "131 goals"), nm5("Erling Haaland", 7, "120+ goals")),
        hint = "Agüero stands 83 goals clear of #2."
    ),
    q5(
        "tottenham_alltime_goals", "Tottenham",
        "Top 5 All-Time Tottenham Goalscorers",
        listOf(
            e5(1, "Harry Kane", "2011–2023", "280 goals"),
            e5(2, "Jimmy Greaves", "1961–1970", "266 goals"),
            e5(3, "Bobby Smith", "1955–1964", "208 goals"),
            e5(4, "Son Heung-min", "2015–2025", "173 goals"),
            e5(5, "Martin Chivers", "1968–1976", "174 goals")
        ),
        listOf(nm5("Cliff Jones", 6, "159 goals"), nm5("Jermain Defoe", 7, "143 goals")),
        hint = "Kane and Son both earned Top 5 Spurs legend status."
    ),
    q5(
        "psg_alltime_goals", "PSG",
        "Top 5 All-Time PSG Goalscorers",
        listOf(
            e5(1, "Kylian Mbappé", "2017–2024", "256 goals"),
            e5(2, "Edinson Cavani", "2013–2020", "200 goals"),
            e5(3, "Zlatan Ibrahimović", "2012–2016", "156 goals"),
            e5(4, "Neymar", "2017–2023", "118 goals"),
            e5(5, "Pauleta", "2003–2008", "109 goals")
        ),
        listOf(nm5("Dominique Rocheteau", 6, "100 goals"), nm5("Ángel Di María", 7, "93 goals")),
        hint = "Four QSI-era superstars sit ahead of Portuguese icon Pauleta."
    ),
    q5(
        "juventus_alltime_goals", "Juventus",
        "Top 5 All-Time Juventus Goalscorers",
        listOf(
            e5(1, "Alessandro Del Piero", "1993–2012", "290 goals"),
            e5(2, "Giampiero Boniperti", "1946–1961", "179 goals"),
            e5(3, "Roberto Bettega", "1970–1983", "178 goals"),
            e5(4, "David Trezeguet", "2000–2010", "171 goals"),
            e5(5, "Omar Sívori", "1957–1965", "167 goals")
        ),
        listOf(nm5("Felice Borel", 6, "158 goals"), nm5("Michel Platini", 7, "104 goals")),
        hint = "Del Piero is over 110 goals clear at the top."
    ),
    q5(
        "inter_alltime_goals", "Inter Milan",
        "Top 5 All-Time Inter Milan Goalscorers",
        listOf(
            e5(1, "Giuseppe Meazza", "1927–1947", "284 goals"),
            e5(2, "Alessandro Altobelli", "1977–1988", "209 goals"),
            e5(3, "Roberto Boninsegna", "1969–1976", "171 goals"),
            e5(4, "Sandro Mazzola", "1960–1977", "161 goals"),
            e5(5, "Luigi Cevenini", "1912–1927", "158 goals")
        ),
        listOf(nm5("Lautaro Martínez", 6, "150+ goals"), nm5("Benito Lorenzi", 7, "143 goals")),
        hint = "The stadium itself bears #1's name."
    ),
    q5(
        "acmilan_alltime_goals", "AC Milan",
        "Top 5 All-Time AC Milan Goalscorers",
        listOf(
            e5(1, "Gunnar Nordahl", "1949–1956", "221 goals"),
            e5(2, "Andriy Shevchenko", "1999–2009", "175 goals"),
            e5(3, "Gianni Rivera", "1960–1979", "164 goals"),
            e5(4, "José Altafini", "1958–1965", "161 goals"),
            e5(5, "Aldo Boffi", "1936–1945", "136 goals")
        ),
        listOf(nm5("Filippo Inzaghi", 6, "126 goals"), nm5("Marco van Basten", 7, "125 goals")),
        hint = "Shevchenko is the only post-1980 player in Milan's Top 5."
    ),
    q5(
        "dortmund_alltime_goals", "Borussia Dortmund",
        "Top 5 All-Time Borussia Dortmund Goalscorers",
        listOf(
            e5(1, "Alfred Preißler", "1946–1959", "177 goals"),
            e5(2, "Marco Reus", "2012–2024", "170 goals"),
            e5(3, "Michael Zorc", "1981–1998", "159 goals"),
            e5(4, "Manfred Burgsmüller", "1976–1983", "158 goals"),
            e5(5, "Timo Konietzka", "1958–1965", "155 goals")
        ),
        listOf(nm5("Pierre-Emerick Aubameyang", 6, "141 goals"), nm5("Robert Lewandowski", 7, "103 goals")),
        hint = "Marco Reus finished just 7 goals short of the all-time club record."
    ),
    q5(
        "atletico_alltime_goals", "Atlético Madrid",
        "Top 5 All-Time Atlético Madrid Goalscorers",
        listOf(
            e5(1, "Antoine Griezmann", "2014–2026", "197+ goals"),
            e5(2, "Luis Aragonés", "1964–1974", "173 goals"),
            e5(3, "Adrián Escudero", "1945–1958", "169 goals"),
            e5(4, "Paco Campos", "1939–1948", "158 goals"),
            e5(5, "Fernando Torres", "2001–2018", "129 goals")
        ),
        listOf(nm5("José Eulogio Gárate", 6, "136 goals"), nm5("Sergio Agüero", 7, "101 goals")),
        hint = "Griezmann passed Luis Aragonés to become Atlético's all-time top scorer."
    ),
    q5(
        "ajax_alltime_goals", "Ajax",
        "Top 5 All-Time Ajax Goalscorers",
        listOf(
            e5(1, "Piet van Reenen", "1929–1942", "273 goals"),
            e5(2, "Johan Cruyff", "1964–1983", "271 goals"),
            e5(3, "Sjaak Swart", "1956–1973", "228 goals"),
            e5(4, "Henk Groot", "1959–1969", "207 goals"),
            e5(5, "Piet Keizer", "1961–1974", "189 goals")
        ),
        listOf(nm5("Marco van Basten", 6, "152 goals"), nm5("Dušan Tadić", 7, "105 goals")),
        hint = "Johan Cruyff sits just two goals behind #1."
    ),
    q5(
        "benfica_alltime_goals", "Benfica",
        "Top 5 All-Time Benfica Goalscorers",
        listOf(
            e5(1, "Eusébio", "1960–1975", "473 goals"),
            e5(2, "Nené", "1968–1986", "359 goals"),
            e5(3, "José Águas", "1950–1963", "379 goals"),
            e5(4, "José Torres", "1959–1971", "227 goals"),
            e5(5, "Arsénio", "1943–1955", "220 goals")
        ),
        listOf(nm5("Óscar Cardozo", 6, "172 goals"), nm5("Jonas", 7, "137 goals")),
        hint = "The Black Panther leads Benfica with 473 goals."
    ),
    q5(
        "roma_alltime_goals", "AS Roma",
        "Top 5 All-Time AS Roma Goalscorers",
        listOf(
            e5(1, "Francesco Totti", "1993–2017", "307 goals"),
            e5(2, "Roberto Pruzzo", "1978–1988", "138 goals"),
            e5(3, "Edin Džeko", "2015–2021", "119 goals"),
            e5(4, "Amedeo Amadei", "1936–1948", "111 goals"),
            e5(5, "Rodolfo Volk", "1928–1933", "106 goals")
        ),
        listOf(nm5("Pedro Manfredini", 6, "104 goals"), nm5("Vincenzo Montella", 7, "102 goals")),
        hint = "Edin Džeko sits #3 behind Totti and Pruzzo."
    ),
    q5(
        "napoli_alltime_goals", "Napoli",
        "Top 5 All-Time Napoli Goalscorers",
        listOf(
            e5(1, "Dries Mertens", "2013–2022", "148 goals"),
            e5(2, "Lorenzo Insigne", "2010–2022", "122 goals"),
            e5(3, "Marek Hamšík", "2007–2019", "121 goals"),
            e5(4, "Diego Maradona", "1984–1991", "115 goals"),
            e5(5, "Attila Sallustro", "1926–1937", "108 goals")
        ),
        listOf(nm5("Edinson Cavani", 6, "104 goals"), nm5("Antonio Vojak", 7, "103 goals")),
        hint = "Three 2010s Napoli heroes all passed Diego Maradona."
    ),
    q5(
        "sevilla_alltime_goals", "Sevilla FC",
        "Top 5 All-Time Sevilla Goalscorers",
        listOf(
            e5(1, "Juan Arza", "1943–1959", "206 goals"),
            e5(2, "Guillermo Campanal", "1929–1946", "218 goals"),
            e5(3, "Frédéric Kanouté", "2005–2012", "136 goals"),
            e5(4, "Luis Fabiano", "2005–2011", "107 goals"),
            e5(5, "Youssef En-Nesyri", "2020–2024", "73 goals")
        ),
        listOf(nm5("Wissam Ben Yedder", 6, "70 goals"), nm5("Álvaro Negredo", 7, "85 goals")),
        hint = "Kanouté and Luis Fabiano starred in Sevilla's mid-2000s UEFA Cup glory."
    ),

    q5(
        "bayern_2425_goals", "Bayern • 24/25",
        "Top 5 Bayern Munich Scorers (2024–25, All Comps)",
        listOf(
            e5(1, "Harry Kane", "Bayern Munich", "41 goals"),
            e5(2, "Jamal Musiala", "Bayern Munich", "21 goals"),
            e5(3, "Michael Olise", "Bayern Munich", "20 goals"),
            e5(4, "Leroy Sané", "Bayern Munich", "13 goals"),
            e5(5, "Serge Gnabry", "Bayern Munich", "7 goals")
        ),
        listOf(nm5("Kingsley Coman", 6, "7 goals"), nm5("Thomas Müller", 7, "6 goals")),
        hint = "Kane hit 41 while Musiala and newcomer Olise both reached 20+."
    ),
    q5(
        "real_madrid_2425_goals", "Real Madrid • 24/25",
        "Top 5 Real Madrid Scorers (2024–25, All Comps)",
        listOf(
            e5(1, "Kylian Mbappé", "Real Madrid", "44 goals"),
            e5(2, "Vinícius Júnior", "Real Madrid", "22 goals"),
            e5(3, "Jude Bellingham", "Real Madrid", "15 goals"),
            e5(4, "Rodrygo", "Real Madrid", "14 goals"),
            e5(5, "Federico Valverde", "Real Madrid", "11 goals")
        ),
        listOf(nm5("Endrick", 6, "7 goals"), nm5("Brahim Díaz", 7, "6 goals")),
        hint = "Mbappé doubled #2 Vinícius in his debut Real Madrid campaign."
    ),
    q5(
        "barca_2425_goals", "Barcelona • 24/25",
        "Top 5 FC Barcelona Scorers (2024–25, All Comps)",
        listOf(
            e5(1, "Robert Lewandowski", "Barcelona", "42 goals"),
            e5(2, "Raphinha", "Barcelona", "34 goals"),
            e5(3, "Ferran Torres", "Barcelona", "19 goals"),
            e5(4, "Lamine Yamal", "Barcelona", "18 goals"),
            e5(5, "Dani Olmo", "Barcelona", "12 goals")
        ),
        listOf(nm5("Fermín López", 6, "8 goals"), nm5("Pedri", 7, "6 goals")),
        hint = "Lewandowski and Raphinha combined for 76 goals under Hansi Flick."
    ),
    q5(
        "real_madrid_2324_goals", "Real Madrid • 23/24",
        "Top 5 Real Madrid Scorers (2023–24, All Comps)",
        listOf(
            e5(1, "Vinícius Júnior", "Real Madrid", "24 goals"),
            e5(2, "Jude Bellingham", "Real Madrid", "23 goals"),
            e5(3, "Rodrygo", "Real Madrid", "17 goals"),
            e5(4, "Joselu", "Real Madrid", "17 goals"),
            e5(5, "Brahim Díaz", "Real Madrid", "12 goals")
        ),
        listOf(nm5("Federico Valverde", 6, "3 goals"), nm5("Luka Modrić", 7, "2 goals")),
        hint = "Vinícius edged Bellingham by just one goal in their double-winning year."
    ),
    q5(
        "barca_2324_goals", "Barcelona • 23/24",
        "Top 5 FC Barcelona Scorers (2023–24, All Comps)",
        listOf(
            e5(1, "Robert Lewandowski", "Barcelona", "26 goals"),
            e5(2, "Ferran Torres", "Barcelona", "11 goals"),
            e5(3, "Fermín López", "Barcelona", "11 goals"),
            e5(4, "João Félix", "Barcelona", "10 goals"),
            e5(5, "Raphinha", "Barcelona", "10 goals")
        ),
        listOf(nm5("Lamine Yamal", 6, "7 goals"), nm5("İlkay Gündoğan", 7, "5 goals")),
        hint = "Includes a La Masia midfielder who broke through with 11 goals."
    ),
    q5(
        "mancity_2223_goals", "Man City • 22/23",
        "Top 5 Man City Treble Scorers (2022–23, All Comps)",
        listOf(
            e5(1, "Erling Haaland", "Man City", "52 goals"),
            e5(2, "Julián Álvarez", "Man City", "17 goals"),
            e5(3, "Riyad Mahrez", "Man City", "15 goals"),
            e5(4, "Phil Foden", "Man City", "15 goals"),
            e5(5, "İlkay Gündoğan", "Man City", "11 goals")
        ),
        listOf(nm5("Kevin De Bruyne", 6, "10 goals"), nm5("Jack Grealish", 7, "5 goals")),
        hint = "Haaland smashed English football's scoring record with 52 goals."
    ),
    q5(
        "bayern_1920_goals", "Bayern • 19/20",
        "Top 5 Bayern Sextuple Scorers (2019–20, All Comps)",
        listOf(
            e5(1, "Robert Lewandowski", "Bayern Munich", "55 goals"),
            e5(2, "Serge Gnabry", "Bayern Munich", "23 goals"),
            e5(3, "Thomas Müller", "Bayern Munich", "14 goals"),
            e5(4, "Philippe Coutinho", "Bayern Munich", "11 goals"),
            e5(5, "Leon Goretzka", "Bayern Munich", "8 goals")
        ),
        listOf(nm5("Ivan Perišić", 6, "8 goals"), nm5("Kingsley Coman", 7, "8 goals")),
        hint = "A Brazilian loanee scored 11 including two against Barcelona."
    ),
    q5(
        "barca_1415_goals", "Barcelona • 14/15",
        "Top 5 Barcelona Treble Scorers (2014–15, All Comps)",
        listOf(
            e5(1, "Lionel Messi", "Barcelona", "58 goals"),
            e5(2, "Neymar", "Barcelona", "39 goals"),
            e5(3, "Luis Suárez", "Barcelona", "25 goals"),
            e5(4, "Pedro", "Barcelona", "11 goals"),
            e5(5, "Ivan Rakitić", "Barcelona", "8 goals")
        ),
        listOf(nm5("Gerard Piqué", 6, "7 goals"), nm5("Rafinha", 7, "2 goals")),
        hint = "MSN scored 122 goals combined ahead of Pedro and Rakitić."
    ),
    q5(
        "real_madrid_1617_goals", "Real Madrid • 16/17",
        "Top 5 Real Madrid Double Scorers (2016–17)",
        listOf(
            e5(1, "Cristiano Ronaldo", "Real Madrid", "42 goals"),
            e5(2, "Álvaro Morata", "Real Madrid", "20 goals"),
            e5(3, "Karim Benzema", "Real Madrid", "19 goals"),
            e5(4, "Isco", "Real Madrid", "11 goals"),
            e5(5, "James Rodríguez", "Real Madrid", "11 goals")
        ),
        listOf(nm5("Marco Asensio", 6, "10 goals"), nm5("Sergio Ramos", 7, "10 goals")),
        hint = "Super-sub Álvaro Morata outscored Benzema across all competitions."
    ),
    q5(
        "liverpool_1920_goals", "Liverpool • 19/20",
        "Top 5 Liverpool Title-Winning Scorers (2019–20)",
        listOf(
            e5(1, "Mohamed Salah", "Liverpool", "23 goals"),
            e5(2, "Sadio Mané", "Liverpool", "22 goals"),
            e5(3, "Roberto Firmino", "Liverpool", "12 goals"),
            e5(4, "Divock Origi", "Liverpool", "6 goals"),
            e5(5, "Alex Oxlade-Chamberlain", "Liverpool", "8 goals")
        ),
        listOf(nm5("Virgil van Dijk", 6, "5 goals"), nm5("Jordan Henderson", 7, "4 goals")),
        hint = "The iconic front three led Liverpool's first Premier League crown."
    ),
    q5(
        "real_madrid_alltime_apps", "Real Madrid",
        "Top 5 All-Time Real Madrid Appearances",
        listOf(
            e5(1, "Raúl", "1994–2010", "741 apps"),
            e5(2, "Iker Casillas", "1999–2015", "725 apps"),
            e5(3, "Manolo Sanchís", "1983–2001", "710 apps"),
            e5(4, "Sergio Ramos", "2005–2021", "671 apps"),
            e5(5, "Karim Benzema", "2009–2023", "648 apps")
        ),
        listOf(nm5("Santillana", 6, "645 apps"), nm5("Luka Modrić", 7, "590+ apps")),
        hint = "Raúl and Casillas both crossed 725 appearances for Madrid."
    ),
    q5(
        "barcelona_alltime_apps", "FC Barcelona",
        "Top 5 All-Time FC Barcelona Appearances",
        listOf(
            e5(1, "Lionel Messi", "2004–2021", "778 apps"),
            e5(2, "Xavi Hernández", "1998–2015", "767 apps"),
            e5(3, "Sergio Busquets", "2008–2023", "722 apps"),
            e5(4, "Andrés Iniesta", "2002–2018", "674 apps"),
            e5(5, "Gerard Piqué", "2008–2022", "616 apps")
        ),
        listOf(nm5("Carles Puyol", 6, "593 apps"), nm5("Migueli", 7, "549 apps")),
        hint = "All five won the 2009, 2011, and 2015 Champions Leagues together."
    ),
    q5(
        "manutd_alltime_apps", "Manchester United",
        "Top 5 All-Time Man United Appearances",
        listOf(
            e5(1, "Ryan Giggs", "1990–2014", "963 apps"),
            e5(2, "Bobby Charlton", "1956–1973", "758 apps"),
            e5(3, "Paul Scholes", "1993–2013", "718 apps"),
            e5(4, "Bill Foulkes", "1952–1970", "688 apps"),
            e5(5, "Gary Neville", "1992–2011", "602 apps")
        ),
        listOf(nm5("Wayne Rooney", 6, "559 apps"), nm5("David de Gea", 7, "545 apps")),
        hint = "Ryan Giggs nearly reached 1,000 games for one club."
    ),
    q5(
        "bayern_alltime_apps", "Bayern Munich",
        "Top 5 All-Time Bayern Munich Appearances",
        listOf(
            e5(1, "Thomas Müller", "2008–2025", "750+ apps"),
            e5(2, "Sepp Maier", "1962–1979", "709 apps"),
            e5(3, "Oliver Kahn", "1994–2008", "632 apps"),
            e5(4, "Gerd Müller", "1964–1979", "613 apps"),
            e5(5, "Franz Beckenbauer", "1964–1977", "584 apps")
        ),
        listOf(nm5("Manuel Neuer", 6, "550+ apps"), nm5("Philipp Lahm", 7, "517 apps")),
        hint = "Thomas Müller broke Sepp Maier's long-standing club record."
    ),

    q5(
        "global_intl_goals", "International",
        "Top 5 Men's All-Time International Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "Portugal", "146+ goals"),
            e5(2, "Lionel Messi", "Argentina", "126+ goals"),
            e5(3, "Ali Daei", "Iran", "108 goals"),
            e5(4, "Sunil Chhetri", "India", "94 goals"),
            e5(5, "Romelu Lukaku", "Belgium", "94+ goals")
        ),
        listOf(nm5("Robert Lewandowski", 6, "92+ goals"), nm5("Mokhtar Dahari", 7, "89 goals")),
        hint = "Lukaku surged past Mokhtar Dahari to join the all-time Top 5."
    ),
    q5(
        "global_intl_caps", "International",
        "Top 5 Men's All-Time International Caps",
        listOf(
            e5(1, "Cristiano Ronaldo", "Portugal", "219+ caps"),
            e5(2, "Bader Al-Mutawa", "Kuwait", "196 caps"),
            e5(3, "Soh Chin Ann", "Malaysia", "195 caps"),
            e5(4, "Lionel Messi", "Argentina", "191+ caps"),
            e5(5, "Luka Modrić", "Croatia", "186+ caps")
        ),
        listOf(nm5("Ahmed Hassan", 6, "184 caps"), nm5("Sergio Ramos", 7, "180 caps")),
        hint = "Three European/South American legends appear beside Kuwait and Malaysia icons."
    ),
    q5(
        "global_ballon_dor", "Ballon d'Or",
        "Top 5 Most Ballon d'Or Wins",
        listOf(
            e5(1, "Lionel Messi", "Argentina", "8 wins"),
            e5(2, "Cristiano Ronaldo", "Portugal", "5 wins"),
            e5(3, "Michel Platini", "France", "3 wins"),
            e5(4, "Johan Cruyff", "Netherlands", "3 wins"),
            e5(5, "Marco van Basten", "Netherlands", "3 wins")
        ),
        listOf(nm5("Franz Beckenbauer", 6, "2 wins"), nm5("Ronaldo Nazário", 7, "2 wins")),
        hint = "Two Dutchmen and one Frenchman are locked on 3 wins each."
    ),
    q5(
        "global_ballon_dor_2024", "Ballon d'Or 2024",
        "Top 5 Ballon d'Or 2024 Rankings",
        listOf(
            e5(1, "Rodri", "Man City • Spain", "1st"),
            e5(2, "Vinícius Júnior", "Real Madrid • Brazil", "2nd"),
            e5(3, "Jude Bellingham", "Real Madrid • England", "3rd"),
            e5(4, "Dani Carvajal", "Real Madrid • Spain", "4th"),
            e5(5, "Erling Haaland", "Man City • Norway", "5th")
        ),
        listOf(nm5("Kylian Mbappé", 6, "6th"), nm5("Lautaro Martínez", 7, "7th")),
        hint = "Three Real Madrid stars finished 2nd, 3rd, and 4th behind Rodri."
    ),
    q5(
        "global_ballon_dor_2025", "Ballon d'Or 2025",
        "Top 5 Ballon d'Or 2025 Rankings",
        listOf(
            e5(1, "Ousmane Dembélé", "PSG • France", "1st"),
            e5(2, "Lamine Yamal", "Barcelona • Spain", "2nd"),
            e5(3, "Vitinha", "PSG • Portugal", "3rd"),
            e5(4, "Mohamed Salah", "Liverpool • Egypt", "4th"),
            e5(5, "Raphinha", "Barcelona • Brazil", "5th")
        ),
        listOf(nm5("Achraf Hakimi", 6, "6th"), nm5("Kylian Mbappé", 7, "7th")),
        hint = "Two PSG stars and two Barcelona wingers joined Salah in the Top 5."
    ),
    q5(
        "global_ballon_dor_2026", "Ballon d'Or 2026",
        "Top 5 Ballon d'Or 2026 Rankings",
        listOf(
            e5(1, "Harry Kane", "Bayern Munich • England", "1st"),
            e5(2, "Kylian Mbappé", "Real Madrid • France", "2nd"),
            e5(3, "Lamine Yamal", "Barcelona • Spain", "3rd"),
            e5(4, "Rodri", "Man City / Barça • Spain", "4th"),
            e5(5, "Lionel Messi", "Inter Miami • Argentina", "5th")
        ),
        listOf(nm5("Jude Bellingham", 6, "6th"), nm5("Erling Haaland", 7, "7th")),
        hint = "Harry Kane claimed England's first Ballon d'Or since Michael Owen."
    ),
    q5(
        "global_ballon_dor_2023", "Ballon d'Or 2023",
        "Top 5 Ballon d'Or 2023 Rankings",
        listOf(
            e5(1, "Lionel Messi", "PSG / Inter Miami • ARG", "1st"),
            e5(2, "Erling Haaland", "Man City • NOR", "2nd"),
            e5(3, "Kylian Mbappé", "PSG • FRA", "3rd"),
            e5(4, "Kevin De Bruyne", "Man City • BEL", "4th"),
            e5(5, "Rodri", "Man City • ESP", "5th")
        ),
        listOf(nm5("Vinícius Júnior", 6, "6th"), nm5("Julián Álvarez", 7, "7th")),
        hint = "Three Manchester City treble winners made the Top 5."
    ),
    q5(
        "global_transfers", "Transfers",
        "Top 5 Most Expensive Football Transfers Ever",
        listOf(
            e5(1, "Neymar", "Barcelona → PSG (2017)", "€222M"),
            e5(2, "Kylian Mbappé", "Monaco → PSG (2018)", "€180M"),
            e5(3, "Philippe Coutinho", "Liverpool → Barça (2018)", "€135M"),
            e5(4, "Ousmane Dembélé", "Dortmund → Barça (2017)", "€135M"),
            e5(5, "João Félix", "Benfica → Atlético (2019)", "€127M")
        ),
        listOf(nm5("Enzo Fernández", 6, "€121M"), nm5("Antoine Griezmann", 7, "€120M")),
        hint = "Neymar's world record still stands €42M clear of Mbappé."
    ),
    q5(
        "global_free_kicks", "All-Time Records",
        "Top 5 All-Time Direct Free-Kick Goalscorers",
        listOf(
            e5(1, "Juninho Pernambucano", "Lyon • Vasco", "77 goals"),
            e5(2, "Pelé", "Santos • Brazil", "70 goals"),
            e5(3, "Victor Legrotaglie", "Gimnasia Mendoza", "66 goals"),
            e5(4, "Ronaldinho", "Barcelona • AC Milan", "66 goals"),
            e5(5, "Lionel Messi", "Barcelona • PSG • Inter Miami", "66+ goals")
        ),
        listOf(nm5("David Beckham", 6, "65 goals"), nm5("Cristiano Ronaldo", 7, "64 goals")),
        hint = "A Lyon knuckleball master leads with 77 free-kick goals."
    ),
    q5(
        "global_career_trophies", "All-Time Records",
        "Top 5 Most Decorated Footballers (Trophies)",
        listOf(
            e5(1, "Lionel Messi", "Argentina", "46+ trophies"),
            e5(2, "Dani Alves", "Brazil", "43 trophies"),
            e5(3, "Hossam Ashour", "Egypt", "39 trophies"),
            e5(4, "Andrés Iniesta", "Spain", "38 trophies"),
            e5(5, "Sergio Busquets", "Spain", "37 trophies")
        ),
        listOf(nm5("Maxwell", 6, "37 trophies"), nm5("Gerard Piqué", 7, "37 trophies")),
        hint = "Four members of Pep Guardiola's Barcelona occupy the Top 5."
    ),
    q5(
        "global_england_goals", "England NT",
        "Top 5 All-Time England Goalscorers",
        listOf(
            e5(1, "Harry Kane", "2015–Now", "71+ goals"),
            e5(2, "Wayne Rooney", "2003–2018", "53 goals"),
            e5(3, "Bobby Charlton", "1958–1970", "49 goals"),
            e5(4, "Gary Lineker", "1984–1992", "48 goals"),
            e5(5, "Jimmy Greaves", "1959–1967", "44 goals")
        ),
        listOf(nm5("Michael Owen", 6, "40 goals"), nm5("Nat Lofthouse", 7, "30 goals")),
        hint = "Kane passed Rooney by nearly 20 goals."
    ),
    q5(
        "global_france_goals", "France NT",
        "Top 5 All-Time France Goalscorers",
        listOf(
            e5(1, "Kylian Mbappé", "2017–Now", "67+ goals"),
            e5(2, "Olivier Giroud", "2011–2024", "57 goals"),
            e5(3, "Thierry Henry", "1997–2010", "51 goals"),
            e5(4, "Antoine Griezmann", "2014–2024", "44 goals"),
            e5(5, "Michel Platini", "1976–1987", "41 goals")
        ),
        listOf(nm5("Karim Benzema", 6, "37 goals"), nm5("David Trezeguet", 7, "34 goals")),
        hint = "Mbappé surpassed Giroud to become France's all-time leading scorer."
    ),
    q5(
        "global_brazil_goals", "Brazil NT",
        "Top 5 All-Time Brazil Goalscorers",
        listOf(
            e5(1, "Neymar", "2010–Now", "79 goals"),
            e5(2, "Pelé", "1957–1971", "77 goals"),
            e5(3, "Ronaldo Nazário", "1994–2011", "62 goals"),
            e5(4, "Romário", "1987–2005", "55 goals"),
            e5(5, "Zico", "1976–1986", "48 goals")
        ),
        listOf(nm5("Bebeto", 6, "39 goals"), nm5("Rivaldo", 7, "35 goals")),
        hint = "Neymar narrowly surpassed Pelé on 79 official FIFA goals."
    ),
    q5(
        "global_argentina_goals", "Argentina NT",
        "Top 5 All-Time Argentina Goalscorers",
        listOf(
            e5(1, "Lionel Messi", "2005–Now", "112+ goals"),
            e5(2, "Gabriel Batistuta", "1991–2002", "56 goals"),
            e5(3, "Sergio Agüero", "2006–2021", "41 goals"),
            e5(4, "Hernán Crespo", "1995–2007", "35 goals"),
            e5(5, "Diego Maradona", "1977–1994", "34 goals")
        ),
        listOf(nm5("Lautaro Martínez", 6, "32+ goals"), nm5("Gonzalo Higuaín", 7, "31 goals")),
        hint = "Messi has scored double the goals of #2 Batistuta."
    ),
    q5(
        "global_spain_goals", "Spain NT",
        "Top 5 All-Time Spain Goalscorers",
        listOf(
            e5(1, "David Villa", "2005–2017", "59 goals"),
            e5(2, "Raúl", "1996–2006", "44 goals"),
            e5(3, "Fernando Torres", "2003–2014", "38 goals"),
            e5(4, "Álvaro Morata", "2014–Now", "37+ goals"),
            e5(5, "David Silva", "2006–2018", "35 goals")
        ),
        listOf(nm5("Fernando Hierro", 6, "29 goals"), nm5("Fernando Morientes", 7, "27 goals")),
        hint = "Spain's 2010 World Cup striker still leads by 15 goals."
    ),
    q5(
        "global_germany_goals", "Germany NT",
        "Top 5 All-Time Germany Goalscorers",
        listOf(
            e5(1, "Miroslav Klose", "2001–2014", "71 goals"),
            e5(2, "Gerd Müller", "1966–1974", "68 goals"),
            e5(3, "Lukas Podolski", "2004–2017", "49 goals"),
            e5(4, "Rudi Völler", "1982–1994", "47 goals"),
            e5(5, "Jürgen Klinsmann", "1987–1998", "47 goals")
        ),
        listOf(nm5("Karl-Heinz Rummenigge", 6, "45 goals"), nm5("Thomas Müller", 7, "45 goals")),
        hint = "Klose and Gerd Müller sit well clear of the rest."
    ),
    q5(
        "global_portugal_goals", "Portugal NT",
        "Top 5 All-Time Portugal Goalscorers",
        listOf(
            e5(1, "Cristiano Ronaldo", "2003–Now", "136+ goals"),
            e5(2, "Pauleta", "1997–2006", "47 goals"),
            e5(3, "Eusébio", "1961–1973", "41 goals"),
            e5(4, "Luís Figo", "1991–2006", "32 goals"),
            e5(5, "Nuno Gomes", "1996–2011", "29 goals")
        ),
        listOf(nm5("Hélder Postiga", 6, "27 goals"), nm5("Bruno Fernandes", 7, "25+ goals")),
        hint = "Ronaldo has nearly triple the goals of #2 Pauleta."
    ),
    q5(
        "global_netherlands_goals", "Netherlands NT",
        "Top 5 All-Time Netherlands Goalscorers",
        listOf(
            e5(1, "Robin van Persie", "2005–2017", "50 goals"),
            e5(2, "Memphis Depay", "2013–Now", "47+ goals"),
            e5(3, "Klaas-Jan Huntelaar", "2006–2015", "42 goals"),
            e5(4, "Patrick Kluivert", "1994–2004", "40 goals"),
            e5(5, "Dennis Bergkamp", "1990–2000", "37 goals")
        ),
        listOf(nm5("Arjen Robben", 6, "37 goals"), nm5("Faas Wilkes", 7, "35 goals")),
        hint = "Memphis is closing in on Van Persie's 50-goal record."
    )
)
