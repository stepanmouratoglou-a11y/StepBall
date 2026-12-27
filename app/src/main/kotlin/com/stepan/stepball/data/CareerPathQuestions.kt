package com.stepan.stepball.data

import com.stepan.stepball.model.CareerPathQuestion
import com.stepan.stepball.model.CareerStop
import kotlin.random.Random

private data class CareerPathQuestionEntry(
    val id: String,
    val stops: List<CareerStop>,
    val correctPlayer: String
)

private val careerPathQuestionEntries: List<CareerPathQuestionEntry> = listOf(
    CareerPathQuestionEntry(
        id = "modric",
        stops = listOf(
            CareerStop("Dinamo Zagreb", "Croatia", "2003–08"),
            CareerStop("Tottenham Hotspur", "England", "2008–12"),
            CareerStop("Real Madrid", "Spain", "2012–25"),
            CareerStop("AC Milan", "Italy", "2025–Now")
        ),
        correctPlayer = "Luka Modrić"
    ),
    CareerPathQuestionEntry(
        id = "ronaldo",
        stops = listOf(
            CareerStop("Sporting CP", "Portugal", "2002–03"),
            CareerStop("Manchester United", "England", "2003–09"),
            CareerStop("Real Madrid", "Spain", "2009–18"),
            CareerStop("Juventus", "Italy", "2018–21"),
            CareerStop("Manchester United", "England", "2021–22"),
            CareerStop("Al-Nassr", "Saudi Arabia", "2023–Now")
        ),
        correctPlayer = "Cristiano Ronaldo"
    ),
    CareerPathQuestionEntry(
        id = "haaland",
        stops = listOf(
            CareerStop("Molde", "Norway", "2017–18"),
            CareerStop("Red Bull Salzburg", "Austria", "2019"),
            CareerStop("Borussia Dortmund", "Germany", "2020–22"),
            CareerStop("Manchester City", "England", "2022–Now")
        ),
        correctPlayer = "Erling Haaland"
    ),
    CareerPathQuestionEntry(
        id = "messi",
        stops = listOf(
            CareerStop("FC Barcelona", "Spain", "2004–21"),
            CareerStop("Paris Saint-Germain", "France", "2021–23"),
            CareerStop("Inter Miami", "United States", "2023–Now")
        ),
        correctPlayer = "Lionel Messi"
    ),
    CareerPathQuestionEntry(
        id = "mbappe",
        stops = listOf(
            CareerStop("AS Monaco", "France", "2015–17"),
            CareerStop("Paris Saint-Germain", "France", "2017–24"),
            CareerStop("Real Madrid", "Spain", "2024–Now")
        ),
        correctPlayer = "Kylian Mbappé"
    ),
    CareerPathQuestionEntry(
        id = "bellingham",
        stops = listOf(
            CareerStop("Birmingham City", "England", "2019–20"),
            CareerStop("Borussia Dortmund", "Germany", "2020–23"),
            CareerStop("Real Madrid", "Spain", "2023–Now")
        ),
        correctPlayer = "Jude Bellingham"
    ),
    CareerPathQuestionEntry(
        id = "neymar",
        stops = listOf(
            CareerStop("Santos", "Brazil", "2009–13"),
            CareerStop("FC Barcelona", "Spain", "2013–17"),
            CareerStop("Paris Saint-Germain", "France", "2017–23"),
            CareerStop("Al-Hilal", "Saudi Arabia", "2023–25"),
            CareerStop("Santos", "Brazil", "2025–Now")
        ),
        correctPlayer = "Neymar"
    ),
    CareerPathQuestionEntry(
        id = "lewandowski",
        stops = listOf(
            CareerStop("Lech Poznań", "Poland", "2008–10"),
            CareerStop("Borussia Dortmund", "Germany", "2010–14"),
            CareerStop("Bayern Munich", "Germany", "2014–22"),
            CareerStop("FC Barcelona", "Spain", "2022–26"),
            CareerStop("Chicago Fire", "United States", "2026–Now")
        ),
        correctPlayer = "Robert Lewandowski"
    ),
    CareerPathQuestionEntry(
        id = "kane",
        stops = listOf(
            CareerStop("Tottenham Hotspur", "England", "2011–13"),
            CareerStop("Leicester City", "England", "2013"),
            CareerStop("Tottenham Hotspur", "England", "2013–23"),
            CareerStop("Bayern Munich", "Germany", "2023–Now")
        ),
        correctPlayer = "Harry Kane"
    ),
    CareerPathQuestionEntry(
        id = "salah",
        stops = listOf(
            CareerStop("FC Basel", "Switzerland", "2012–14"),
            CareerStop("Chelsea", "England", "2014–15"),
            CareerStop("Fiorentina", "Italy", "2015"),
            CareerStop("AS Roma", "Italy", "2015–17"),
            CareerStop("Liverpool", "England", "2017–26"),
            CareerStop("Trabzonspor", "Turkey", "2026–Now")
        ),
        correctPlayer = "Mohamed Salah"
    ),
    CareerPathQuestionEntry(
        id = "de_bruyne",
        stops = listOf(
            CareerStop("KRC Genk", "Belgium", "2008–12"),
            CareerStop("Chelsea", "England", "2012–14"),
            CareerStop("VfL Wolfsburg", "Germany", "2014–15"),
            CareerStop("Manchester City", "England", "2015–25"),
            CareerStop("Napoli", "Italy", "2025–Now")
        ),
        correctPlayer = "Kevin De Bruyne"
    ),
    CareerPathQuestionEntry(
        id = "benzema",
        stops = listOf(
            CareerStop("Olympique Lyonnais", "France", "2004–09"),
            CareerStop("Real Madrid", "Spain", "2009–23"),
            CareerStop("Al-Ittihad", "Saudi Arabia", "2023–25"),
            CareerStop("Al-Hilal", "Saudi Arabia", "2025–26")
        ),
        correctPlayer = "Karim Benzema"
    ),
    CareerPathQuestionEntry(
        id = "ibrahimovic",
        stops = listOf(
            CareerStop("Malmö FF", "Sweden", "1999–2001"),
            CareerStop("Ajax", "Netherlands", "2001–04"),
            CareerStop("Juventus", "Italy", "2004–06"),
            CareerStop("Inter Milan", "Italy", "2006–09"),
            CareerStop("FC Barcelona", "Spain", "2009–11"),
            CareerStop("AC Milan", "Italy", "2010–12"),
            CareerStop("Paris Saint-Germain", "France", "2012–16"),
            CareerStop("Manchester United", "England", "2016–18"),
            CareerStop("LA Galaxy", "United States", "2018–19"),
            CareerStop("AC Milan", "Italy", "2020–23")
        ),
        correctPlayer = "Zlatan Ibrahimović"
    ),
    CareerPathQuestionEntry(
        id = "suarez",
        stops = listOf(
            CareerStop("Nacional", "Uruguay", "2005–06"),
            CareerStop("FC Groningen", "Netherlands", "2006–07"),
            CareerStop("Ajax", "Netherlands", "2007–11"),
            CareerStop("Liverpool", "England", "2011–14"),
            CareerStop("FC Barcelona", "Spain", "2014–20"),
            CareerStop("Atlético Madrid", "Spain", "2020–22"),
            CareerStop("Nacional", "Uruguay", "2022"),
            CareerStop("Grêmio", "Brazil", "2023"),
            CareerStop("Inter Miami", "United States", "2024–Now")
        ),
        correctPlayer = "Luis Suárez"
    ),
    CareerPathQuestionEntry(
        id = "ronaldo_nazario",
        stops = listOf(
            CareerStop("Cruzeiro", "Brazil", "1993–94"),
            CareerStop("PSV Eindhoven", "Netherlands", "1994–96"),
            CareerStop("FC Barcelona", "Spain", "1996–97"),
            CareerStop("Inter Milan", "Italy", "1997–2002"),
            CareerStop("Real Madrid", "Spain", "2002–07"),
            CareerStop("AC Milan", "Italy", "2007–08"),
            CareerStop("Corinthians", "Brazil", "2009–11")
        ),
        correctPlayer = "Ronaldo Nazário"
    ),
    CareerPathQuestionEntry(
        id = "zidane",
        stops = listOf(
            CareerStop("Cannes", "France", "1989–92"),
            CareerStop("Bordeaux", "France", "1992–96"),
            CareerStop("Juventus", "Italy", "1996–2001"),
            CareerStop("Real Madrid", "Spain", "2001–06")
        ),
        correctPlayer = "Zinedine Zidane"
    ),
    CareerPathQuestionEntry(
        id = "ronaldinho",
        stops = listOf(
            CareerStop("Grêmio", "Brazil", "1998–2001"),
            CareerStop("Paris Saint-Germain", "France", "2001–03"),
            CareerStop("FC Barcelona", "Spain", "2003–08"),
            CareerStop("AC Milan", "Italy", "2008–11"),
            CareerStop("Atlético Mineiro", "Brazil", "2012–14")
        ),
        correctPlayer = "Ronaldinho"
    ),
    CareerPathQuestionEntry(
        id = "henry",
        stops = listOf(
            CareerStop("AS Monaco", "France", "1994–99"),
            CareerStop("Juventus", "Italy", "1999"),
            CareerStop("Arsenal", "England", "1999–2007"),
            CareerStop("FC Barcelona", "Spain", "2007–10"),
            CareerStop("New York Red Bulls", "United States", "2010–14")
        ),
        correctPlayer = "Thierry Henry"
    ),
    CareerPathQuestionEntry(
        id = "beckham",
        stops = listOf(
            CareerStop("Manchester United", "England", "1992–2003"),
            CareerStop("Real Madrid", "Spain", "2003–07"),
            CareerStop("LA Galaxy", "United States", "2007–09"),
            CareerStop("AC Milan", "Italy", "2009–10"),
            CareerStop("LA Galaxy", "United States", "2010–12"),
            CareerStop("Paris Saint-Germain", "France", "2013")
        ),
        correctPlayer = "David Beckham"
    ),
    CareerPathQuestionEntry(
        id = "kaka",
        stops = listOf(
            CareerStop("São Paulo", "Brazil", "2001–03"),
            CareerStop("AC Milan", "Italy", "2003–09"),
            CareerStop("Real Madrid", "Spain", "2009–13"),
            CareerStop("AC Milan", "Italy", "2013–14"),
            CareerStop("Orlando City", "United States", "2015–17")
        ),
        correctPlayer = "Kaká"
    ),
    CareerPathQuestionEntry(
        id = "pirlo",
        stops = listOf(
            CareerStop("Brescia", "Italy", "1995–98"),
            CareerStop("Inter Milan", "Italy", "1998–2001"),
            CareerStop("AC Milan", "Italy", "2001–11"),
            CareerStop("Juventus", "Italy", "2011–15"),
            CareerStop("New York City FC", "United States", "2015–17")
        ),
        correctPlayer = "Andrea Pirlo"
    ),
    CareerPathQuestionEntry(
        id = "xavi",
        stops = listOf(
            CareerStop("FC Barcelona", "Spain", "1998–2015"),
            CareerStop("Al Sadd", "Qatar", "2015–19")
        ),
        correctPlayer = "Xavi Hernández"
    ),
    CareerPathQuestionEntry(
        id = "iniesta",
        stops = listOf(
            CareerStop("FC Barcelona", "Spain", "2002–18"),
            CareerStop("Vissel Kobe", "Japan", "2018–23"),
            CareerStop("Emirates Club", "UAE", "2023–24")
        ),
        correctPlayer = "Andrés Iniesta"
    ),
    CareerPathQuestionEntry(
        id = "bale",
        stops = listOf(
            CareerStop("Southampton", "England", "2006–07"),
            CareerStop("Tottenham Hotspur", "England", "2007–13"),
            CareerStop("Real Madrid", "Spain", "2013–22"),
            CareerStop("LAFC", "United States", "2022–23")
        ),
        correctPlayer = "Gareth Bale"
    ),
    CareerPathQuestionEntry(
        id = "hazard",
        stops = listOf(
            CareerStop("Lille OSC", "France", "2007–12"),
            CareerStop("Chelsea", "England", "2012–19"),
            CareerStop("Real Madrid", "Spain", "2019–23")
        ),
        correctPlayer = "Eden Hazard"
    ),
    CareerPathQuestionEntry(
        id = "robben",
        stops = listOf(
            CareerStop("FC Groningen", "Netherlands", "2000–02"),
            CareerStop("PSV Eindhoven", "Netherlands", "2002–04"),
            CareerStop("Chelsea", "England", "2004–07"),
            CareerStop("Real Madrid", "Spain", "2007–09"),
            CareerStop("Bayern Munich", "Germany", "2009–19")
        ),
        correctPlayer = "Arjen Robben"
    ),
    CareerPathQuestionEntry(
        id = "ribery",
        stops = listOf(
            CareerStop("Galatasaray", "Turkey", "2005"),
            CareerStop("Olympique de Marseille", "France", "2005–07"),
            CareerStop("Bayern Munich", "Germany", "2007–19"),
            CareerStop("Fiorentina", "Italy", "2019–21"),
            CareerStop("Salernitana", "Italy", "2021–22")
        ),
        correctPlayer = "Franck Ribéry"
    ),
    CareerPathQuestionEntry(
        id = "drogba",
        stops = listOf(
            CareerStop("Guingamp", "France", "2002–03"),
            CareerStop("Olympique de Marseille", "France", "2003–04"),
            CareerStop("Chelsea", "England", "2004–12"),
            CareerStop("Shanghai Shenhua", "China", "2012"),
            CareerStop("Galatasaray", "Turkey", "2013–14"),
            CareerStop("Chelsea", "England", "2014–15"),
            CareerStop("Montreal Impact", "Canada", "2015–16")
        ),
        correctPlayer = "Didier Drogba"
    ),
    CareerPathQuestionEntry(
        id = "etoo",
        stops = listOf(
            CareerStop("RCD Mallorca", "Spain", "2000–04"),
            CareerStop("FC Barcelona", "Spain", "2004–09"),
            CareerStop("Inter Milan", "Italy", "2009–11"),
            CareerStop("Anzhi Makhachkala", "Russia", "2011–13"),
            CareerStop("Chelsea", "England", "2013–14")
        ),
        correctPlayer = "Samuel Eto'o"
    ),
    CareerPathQuestionEntry(
        id = "aguero",
        stops = listOf(
            CareerStop("Independiente", "Argentina", "2003–06"),
            CareerStop("Atlético Madrid", "Spain", "2006–11"),
            CareerStop("Manchester City", "England", "2011–21"),
            CareerStop("FC Barcelona", "Spain", "2021")
        ),
        correctPlayer = "Sergio Agüero"
    ),
    CareerPathQuestionEntry(
        id = "rooney",
        stops = listOf(
            CareerStop("Everton", "England", "2002–04"),
            CareerStop("Manchester United", "England", "2004–17"),
            CareerStop("Everton", "England", "2017–18"),
            CareerStop("D.C. United", "United States", "2018–19"),
            CareerStop("Derby County", "England", "2020–21")
        ),
        correctPlayer = "Wayne Rooney"
    ),
    CareerPathQuestionEntry(
        id = "gerrard",
        stops = listOf(
            CareerStop("Liverpool", "England", "1998–2015"),
            CareerStop("LA Galaxy", "United States", "2015–16")
        ),
        correctPlayer = "Steven Gerrard"
    ),
    CareerPathQuestionEntry(
        id = "lampard",
        stops = listOf(
            CareerStop("West Ham United", "England", "1995–2001"),
            CareerStop("Chelsea", "England", "2001–14"),
            CareerStop("Manchester City", "England", "2014–15"),
            CareerStop("New York City FC", "United States", "2015–16")
        ),
        correctPlayer = "Frank Lampard"
    ),
    CareerPathQuestionEntry(
        id = "kroos",
        stops = listOf(
            CareerStop("Bayern Munich", "Germany", "2007–09"),
            CareerStop("Bayer Leverkusen", "Germany", "2009–10"),
            CareerStop("Bayern Munich", "Germany", "2010–14"),
            CareerStop("Real Madrid", "Spain", "2014–24")
        ),
        correctPlayer = "Toni Kroos"
    ),
    CareerPathQuestionEntry(
        id = "ramos",
        stops = listOf(
            CareerStop("Sevilla FC", "Spain", "2004–05"),
            CareerStop("Real Madrid", "Spain", "2005–21"),
            CareerStop("Paris Saint-Germain", "France", "2021–23"),
            CareerStop("Sevilla FC", "Spain", "2023–24"),
            CareerStop("Monterrey", "Mexico", "2025")
        ),
        correctPlayer = "Sergio Ramos"
    ),
    CareerPathQuestionEntry(
        id = "neuer",
        stops = listOf(
            CareerStop("Schalke 04", "Germany", "2006–11"),
            CareerStop("Bayern Munich", "Germany", "2011–Now")
        ),
        correctPlayer = "Manuel Neuer"
    ),
    CareerPathQuestionEntry(
        id = "buffon",
        stops = listOf(
            CareerStop("Parma", "Italy", "1995–2001"),
            CareerStop("Juventus", "Italy", "2001–18"),
            CareerStop("Paris Saint-Germain", "France", "2018–19"),
            CareerStop("Juventus", "Italy", "2019–21"),
            CareerStop("Parma", "Italy", "2021–23")
        ),
        correctPlayer = "Gianluigi Buffon"
    ),
    CareerPathQuestionEntry(
        id = "casillas",
        stops = listOf(
            CareerStop("Real Madrid", "Spain", "1999–2015"),
            CareerStop("FC Porto", "Portugal", "2015–20")
        ),
        correctPlayer = "Iker Casillas"
    ),
    CareerPathQuestionEntry(
        id = "courtois",
        stops = listOf(
            CareerStop("KRC Genk", "Belgium", "2009–11"),
            CareerStop("Atlético Madrid", "Spain", "2011–14"),
            CareerStop("Chelsea", "England", "2014–18"),
            CareerStop("Real Madrid", "Spain", "2018–Now")
        ),
        correctPlayer = "Thibaut Courtois"
    ),
    CareerPathQuestionEntry(
        id = "van_dijk",
        stops = listOf(
            CareerStop("FC Groningen", "Netherlands", "2011–13"),
            CareerStop("Celtic", "Scotland", "2013–15"),
            CareerStop("Southampton", "England", "2015–18"),
            CareerStop("Liverpool", "England", "2018–Now")
        ),
        correctPlayer = "Virgil van Dijk"
    ),
    CareerPathQuestionEntry(
        id = "mane",
        stops = listOf(
            CareerStop("Red Bull Salzburg", "Austria", "2012–14"),
            CareerStop("Southampton", "England", "2014–16"),
            CareerStop("Liverpool", "England", "2016–22"),
            CareerStop("Bayern Munich", "Germany", "2022–23"),
            CareerStop("Al-Nassr", "Saudi Arabia", "2023–Now")
        ),
        correctPlayer = "Sadio Mané"
    ),
    CareerPathQuestionEntry(
        id = "griezmann",
        stops = listOf(
            CareerStop("Real Sociedad", "Spain", "2009–14"),
            CareerStop("Atlético Madrid", "Spain", "2014–19"),
            CareerStop("FC Barcelona", "Spain", "2019–21"),
            CareerStop("Atlético Madrid", "Spain", "2021–26"),
            CareerStop("Orlando City", "United States", "2026–Now")
        ),
        correctPlayer = "Antoine Griezmann"
    ),
    CareerPathQuestionEntry(
        id = "dembele",
        stops = listOf(
            CareerStop("Stade Rennais", "France", "2015–16"),
            CareerStop("Borussia Dortmund", "Germany", "2016–17"),
            CareerStop("FC Barcelona", "Spain", "2017–23"),
            CareerStop("Paris Saint-Germain", "France", "2023–Now")
        ),
        correctPlayer = "Ousmane Dembélé"
    ),
    CareerPathQuestionEntry(
        id = "hakimi",
        stops = listOf(
            CareerStop("Real Madrid", "Spain", "2017–18"),
            CareerStop("Borussia Dortmund", "Germany", "2018–20"),
            CareerStop("Inter Milan", "Italy", "2020–21"),
            CareerStop("Paris Saint-Germain", "France", "2021–Now")
        ),
        correctPlayer = "Achraf Hakimi"
    ),
    CareerPathQuestionEntry(
        id = "cancelo",
        stops = listOf(
            CareerStop("Valencia CF", "Spain", "2014–17"),
            CareerStop("Inter Milan", "Italy", "2017–18"),
            CareerStop("Juventus", "Italy", "2018–19"),
            CareerStop("Manchester City", "England", "2019–23"),
            CareerStop("Bayern Munich", "Germany", "2023"),
            CareerStop("FC Barcelona", "Spain", "2023–24"),
            CareerStop("Al-Hilal", "Saudi Arabia", "2024–26"),
            CareerStop("FC Barcelona", "Spain", "2026–Now")
        ),
        correctPlayer = "João Cancelo"
    ),
    CareerPathQuestionEntry(
        id = "lukaku",
        stops = listOf(
            CareerStop("RSC Anderlecht", "Belgium", "2009–11"),
            CareerStop("Chelsea", "England", "2011–13"),
            CareerStop("Everton", "England", "2013–17"),
            CareerStop("Manchester United", "England", "2017–19"),
            CareerStop("Inter Milan", "Italy", "2019–21"),
            CareerStop("Chelsea", "England", "2021–22"),
            CareerStop("Inter Milan", "Italy", "2022–23"),
            CareerStop("AS Roma", "Italy", "2023–24"),
            CareerStop("Napoli", "Italy", "2024–26"),
            CareerStop("Fenerbahçe", "Turkey", "2026–Now")
        ),
        correctPlayer = "Romelu Lukaku"
    ),
    CareerPathQuestionEntry(
        id = "di_maria",
        stops = listOf(
            CareerStop("SL Benfica", "Portugal", "2007–10"),
            CareerStop("Real Madrid", "Spain", "2010–14"),
            CareerStop("Manchester United", "England", "2014–15"),
            CareerStop("Paris Saint-Germain", "France", "2015–22"),
            CareerStop("Juventus", "Italy", "2022–23"),
            CareerStop("SL Benfica", "Portugal", "2023–25"),
            CareerStop("Rosario Central", "Argentina", "2025–Now")
        ),
        correctPlayer = "Ángel Di María"
    ),
    CareerPathQuestionEntry(
        id = "morata",
        stops = listOf(
            CareerStop("Real Madrid", "Spain", "2010–14"),
            CareerStop("Juventus", "Italy", "2014–16"),
            CareerStop("Real Madrid", "Spain", "2016–17"),
            CareerStop("Chelsea", "England", "2017–19"),
            CareerStop("Atlético Madrid", "Spain", "2019–24"),
            CareerStop("AC Milan", "Italy", "2024–25"),
            CareerStop("Galatasaray", "Turkey", "2025"),
            CareerStop("Como", "Italy", "2025–26"),
            CareerStop("CD Leganés", "Spain", "2026–Now")
        ),
        correctPlayer = "Álvaro Morata"
    ),
    CareerPathQuestionEntry(
        id = "xabi_alonso",
        stops = listOf(
            CareerStop("Real Sociedad", "Spain", "1999–2004"),
            CareerStop("Liverpool", "England", "2004–09"),
            CareerStop("Real Madrid", "Spain", "2009–14"),
            CareerStop("Bayern Munich", "Germany", "2014–17")
        ),
        correctPlayer = "Xabi Alonso"
    ),
    CareerPathQuestionEntry(
        id = "fabregas",
        stops = listOf(
            CareerStop("Arsenal", "England", "2003–11"),
            CareerStop("FC Barcelona", "Spain", "2011–14"),
            CareerStop("Chelsea", "England", "2014–19"),
            CareerStop("AS Monaco", "France", "2019–22"),
            CareerStop("Como", "Italy", "2022–23")
        ),
        correctPlayer = "Cesc Fàbregas"
    ),
    CareerPathQuestionEntry(
        id = "ozil",
        stops = listOf(
            CareerStop("Schalke 04", "Germany", "2006–08"),
            CareerStop("Werder Bremen", "Germany", "2008–10"),
            CareerStop("Real Madrid", "Spain", "2010–13"),
            CareerStop("Arsenal", "England", "2013–21"),
            CareerStop("Fenerbahçe", "Turkey", "2021–22"),
            CareerStop("İstanbul Başakşehir", "Turkey", "2022–23")
        ),
        correctPlayer = "Mesut Özil"
    ),
    CareerPathQuestionEntry(
        id = "torres",
        stops = listOf(
            CareerStop("Atlético Madrid", "Spain", "2001–07"),
            CareerStop("Liverpool", "England", "2007–11"),
            CareerStop("Chelsea", "England", "2011–14"),
            CareerStop("AC Milan", "Italy", "2014"),
            CareerStop("Atlético Madrid", "Spain", "2015–18")
        ),
        correctPlayer = "Fernando Torres"
    ),
    CareerPathQuestionEntry(
        id = "villa",
        stops = listOf(
            CareerStop("Real Zaragoza", "Spain", "2003–05"),
            CareerStop("Valencia CF", "Spain", "2005–10"),
            CareerStop("FC Barcelona", "Spain", "2010–13"),
            CareerStop("Atlético Madrid", "Spain", "2013–14"),
            CareerStop("New York City FC", "United States", "2015–18")
        ),
        correctPlayer = "David Villa"
    ),
    CareerPathQuestionEntry(
        id = "van_persie",
        stops = listOf(
            CareerStop("Feyenoord", "Netherlands", "2001–04"),
            CareerStop("Arsenal", "England", "2004–12"),
            CareerStop("Manchester United", "England", "2012–15"),
            CareerStop("Fenerbahçe", "Turkey", "2015–18"),
            CareerStop("Feyenoord", "Netherlands", "2018–19")
        ),
        correctPlayer = "Robin van Persie"
    ),
    CareerPathQuestionEntry(
        id = "van_nistelrooy",
        stops = listOf(
            CareerStop("PSV Eindhoven", "Netherlands", "1998–2001"),
            CareerStop("Manchester United", "England", "2001–06"),
            CareerStop("Real Madrid", "Spain", "2006–10"),
            CareerStop("Hamburger SV", "Germany", "2010–11"),
            CareerStop("Málaga CF", "Spain", "2011–12")
        ),
        correctPlayer = "Ruud van Nistelrooy"
    ),
    CareerPathQuestionEntry(
        id = "shevchenko",
        stops = listOf(
            CareerStop("Dynamo Kyiv", "Ukraine", "1994–99"),
            CareerStop("AC Milan", "Italy", "1999–2006"),
            CareerStop("Chelsea", "England", "2006–08"),
            CareerStop("AC Milan", "Italy", "2008–09"),
            CareerStop("Dynamo Kyiv", "Ukraine", "2009–12")
        ),
        correctPlayer = "Andriy Shevchenko"
    ),
    CareerPathQuestionEntry(
        id = "sneijder",
        stops = listOf(
            CareerStop("Ajax", "Netherlands", "2002–07"),
            CareerStop("Real Madrid", "Spain", "2007–09"),
            CareerStop("Inter Milan", "Italy", "2009–13"),
            CareerStop("Galatasaray", "Turkey", "2013–17"),
            CareerStop("OGC Nice", "France", "2017")
        ),
        correctPlayer = "Wesley Sneijder"
    ),
    CareerPathQuestionEntry(
        id = "cavani",
        stops = listOf(
            CareerStop("Palermo", "Italy", "2007–10"),
            CareerStop("Napoli", "Italy", "2010–13"),
            CareerStop("Paris Saint-Germain", "France", "2013–20"),
            CareerStop("Manchester United", "England", "2020–22"),
            CareerStop("Valencia CF", "Spain", "2022–23"),
            CareerStop("Boca Juniors", "Argentina", "2023–26")
        ),
        correctPlayer = "Edinson Cavani"
    ),
    CareerPathQuestionEntry(
        id = "figo",
        stops = listOf(
            CareerStop("Sporting CP", "Portugal", "1989–95"),
            CareerStop("FC Barcelona", "Spain", "1995–2000"),
            CareerStop("Real Madrid", "Spain", "2000–05"),
            CareerStop("Inter Milan", "Italy", "2005–09")
        ),
        correctPlayer = "Luís Figo"
    ),
    CareerPathQuestionEntry(
        id = "vieira",
        stops = listOf(
            CareerStop("AC Milan", "Italy", "1995–96"),
            CareerStop("Arsenal", "England", "1996–2005"),
            CareerStop("Juventus", "Italy", "2005–06"),
            CareerStop("Inter Milan", "Italy", "2006–10"),
            CareerStop("Manchester City", "England", "2010–11")
        ),
        correctPlayer = "Patrick Vieira"
    ),
    CareerPathQuestionEntry(
        id = "seedorf",
        stops = listOf(
            CareerStop("Ajax", "Netherlands", "1992–95"),
            CareerStop("Sampdoria", "Italy", "1995–96"),
            CareerStop("Real Madrid", "Spain", "1996–99"),
            CareerStop("Inter Milan", "Italy", "1999–2002"),
            CareerStop("AC Milan", "Italy", "2002–12")
        ),
        correctPlayer = "Clarence Seedorf"
    ),
    CareerPathQuestionEntry(
        id = "cruyff",
        stops = listOf(
            CareerStop("Ajax", "Netherlands", "1964–73"),
            CareerStop("FC Barcelona", "Spain", "1973–78"),
            CareerStop("Ajax", "Netherlands", "1981–83"),
            CareerStop("Feyenoord", "Netherlands", "1983–84")
        ),
        correctPlayer = "Johan Cruyff"
    ),
    CareerPathQuestionEntry(
        id = "maradona",
        stops = listOf(
            CareerStop("Argentinos Juniors", "Argentina", "1976–81"),
            CareerStop("Boca Juniors", "Argentina", "1981–82"),
            CareerStop("FC Barcelona", "Spain", "1982–84"),
            CareerStop("Napoli", "Italy", "1984–91"),
            CareerStop("Sevilla FC", "Spain", "1992–93"),
            CareerStop("Newell's Old Boys", "Argentina", "1993–94"),
            CareerStop("Boca Juniors", "Argentina", "1995–97")
        ),
        correctPlayer = "Diego Maradona"
    )
    // Will Add more players here
)

/**
 * Builds all career path questions with 3 freshly randomized distractors from [famousPlayerPool].
 */
fun generateCareerPathQuestions(
    random: Random = Random(System.nanoTime())
): List<CareerPathQuestion> =
    careerPathQuestionEntries.map { entry ->
        CareerPathQuestion(
            id = entry.id,
            stops = entry.stops,
            correctPlayer = entry.correctPlayer,
            options = buildPlayerOptions(entry.correctPlayer, random)
        )
    }

/**
 * Builds a fresh randomized quiz round of up to [count] career path questions.
 */
fun generateCareerPathRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<CareerPathQuestion> =
    careerPathQuestionEntries
        .shuffled(random)
        .take(count)
        .map { entry ->
            CareerPathQuestion(
                id = entry.id,
                stops = entry.stops,
                correctPlayer = entry.correctPlayer,
                options = buildPlayerOptions(entry.correctPlayer, random)
            )
        }

/**
 * Returns the career path questions with freshly randomized options on every access.
 */
val careerPathQuestions: List<CareerPathQuestion>
    get() = generateCareerPathQuestions()
