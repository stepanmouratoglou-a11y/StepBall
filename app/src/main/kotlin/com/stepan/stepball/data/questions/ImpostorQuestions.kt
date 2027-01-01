package com.stepan.stepball.data

import com.stepan.stepball.model.ImpostorCandidate
import com.stepan.stepball.model.ImpostorQuestion
import kotlin.random.Random

private data class CandidateSpec(
    val name: String,
    val shortName: String,
    val subtitle: String,
    val impostorTagline: String = "",
    val impostorReason: String = ""
)

private data class ConnectionGroup(
    val groupId: String,
    val connectionTitle: String,
    val trioTag: String,
    val clue: String,
    val trioVerb: String,
    val members: List<CandidateSpec>,
    val impostors: List<CandidateSpec>
)

private fun m(name: String, shortName: String, subtitle: String) =
    CandidateSpec(name = name, shortName = shortName, subtitle = subtitle)

private fun imp(
    name: String,
    shortName: String,
    subtitle: String,
    tagline: String,
    reason: String
) = CandidateSpec(
    name = name,
    shortName = shortName,
    subtitle = subtitle,
    impostorTagline = tagline,
    impostorReason = reason
)

private val connectionGroups: List<ConnectionGroup> = listOf(
    ConnectionGroup(
        groupId = "milan_and_inter",
        connectionTitle = "Played for both AC Milan & Inter Milan",
        trioTag = "Milan / Inter",
        clue = "Think about two Serie A rivals in the same city.",
        trioVerb = "all represented both Milan clubs",
        members = listOf(
            m("Zlatan Ibrahimović", "Ibrahimović", "Forward • SWE"),
            m("Andrea Pirlo", "A. Pirlo", "Midfielder • ITA"),
            m("Ronaldo Nazário", "Ronaldo", "Striker • BRA"),
            m("Clarence Seedorf", "Seedorf", "Midfielder • NED"),
            m("Roberto Baggio", "R. Baggio", "Forward • ITA"),
            m("Mario Balotelli", "Balotelli", "Striker • ITA")
        ),
        impostors = listOf(
            imp("Francesco Totti", "F. Totti", "Forward • ITA", "AS Roma • One-club legend", "Francesco Totti spent his entire career at AS Roma."),
            imp("Alessandro Del Piero", "Del Piero", "Forward • ITA", "Juventus icon • Never Milan", "Alessandro Del Piero never played for either Milan club."),
            imp("Paolo Maldini", "P. Maldini", "Defender • ITA", "AC Milan • One-club legend", "Paolo Maldini spent his entire career at AC Milan and never played for Inter."),
            imp("Javier Zanetti", "J. Zanetti", "Defender • ARG", "Inter Milan legend", "Javier Zanetti spent 19 years at Inter and never played for AC Milan.")
        )
    ),
    ConnectionGroup(
        groupId = "chelsea_ucl",
        connectionTitle = "Won the Champions League with Chelsea",
        trioTag = "Chelsea UCL",
        clue = "Think of Chelsea's 2012 and 2021 European triumphs.",
        trioVerb = "all lifted the Champions League trophy with Chelsea",
        members = listOf(
            m("Didier Drogba", "D. Drogba", "Striker • CIV"),
            m("Frank Lampard", "F. Lampard", "Midfielder • ENG"),
            m("N'Golo Kanté", "N. Kanté", "Midfielder • FRA"),
            m("Petr Čech", "P. Čech", "Goalkeeper • CZE"),
            m("Thiago Silva", "T. Silva", "Defender • BRA"),
            m("Kai Havertz", "K. Havertz", "Forward • GER")
        ),
        impostors = listOf(
            imp("Eden Hazard", "E. Hazard", "Winger • BEL", "Won UCL with Real Madrid", "Eden Hazard left Chelsea in 2019 and won the UCL with Real Madrid."),
            imp("Michael Ballack", "M. Ballack", "Midfielder • GER", "2008 UCL runner-up", "Michael Ballack lost the 2008 final with Chelsea and never won the UCL."),
            imp("Gianfranco Zola", "G. Zola", "Forward • ITA", "Chelsea legend • No UCL", "Gianfranco Zola never won the Champions League with Chelsea."),
            imp("Claude Makélélé", "Makélélé", "Midfielder • FRA", "Won UCL with Real Madrid", "Claude Makélélé won the UCL with Real Madrid in 2002, not with Chelsea.")
        )
    ),
    ConnectionGroup(
        groupId = "left_footed",
        connectionTitle = "Naturally left-footed players",
        trioTag = "Left-footed",
        clue = "Think about which foot they favour when striking the ball.",
        trioVerb = "are all naturally left-footed",
        members = listOf(
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Mohamed Salah", "M. Salah", "Winger • EGY"),
            m("Arjen Robben", "A. Robben", "Winger • NED"),
            m("Gareth Bale", "G. Bale", "Winger • WAL"),
            m("Roberto Carlos", "R. Carlos", "Defender • BRA"),
            m("Erling Haaland", "E. Haaland", "Striker • NOR")
        ),
        impostors = listOf(
            imp("Cristiano Ronaldo", "C. Ronaldo", "Forward • POR", "Right-footed icon", "Cristiano Ronaldo is naturally right-footed."),
            imp("Kylian Mbappé", "K. Mbappé", "Forward • FRA", "Right-footed star", "Kylian Mbappé is naturally right-footed."),
            imp("Thierry Henry", "T. Henry", "Striker • FRA", "Right-footed legend", "Thierry Henry was naturally right-footed."),
            imp("Neymar", "Neymar", "Forward • BRA", "Right-footed dribbler", "Neymar is naturally right-footed.")
        )
    ),
    ConnectionGroup(
        groupId = "barca_and_madrid",
        connectionTitle = "Played for both Barcelona & Real Madrid",
        trioTag = "Barça / Madrid",
        clue = "They crossed the biggest divide in Spanish football.",
        trioVerb = "all played for both FC Barcelona and Real Madrid",
        members = listOf(
            m("Luís Figo", "L. Figo", "Winger • POR"),
            m("Ronaldo Nazário", "Ronaldo", "Striker • BRA"),
            m("Luis Enrique", "L. Enrique", "Midfielder • ESP"),
            m("Samuel Eto'o", "S. Eto'o", "Striker • CMR"),
            m("Michael Laudrup", "M. Laudrup", "Midfielder • DEN")
        ),
        impostors = listOf(
            imp("Lionel Messi", "L. Messi", "Forward • ARG", "Barça legend only", "Lionel Messi never played for Real Madrid."),
            imp("Raúl González", "Raúl", "Striker • ESP", "Real Madrid icon", "Raúl González never played for FC Barcelona."),
            imp("Andrés Iniesta", "A. Iniesta", "Midfielder • ESP", "Barça legend only", "Andrés Iniesta never played for Real Madrid."),
            imp("Karim Benzema", "K. Benzema", "Striker • FRA", "Real Madrid legend", "Karim Benzema never played for FC Barcelona.")
        )
    ),
    ConnectionGroup(
        groupId = "ballon_dor_winners",
        connectionTitle = "Ballon d'Or winners",
        trioTag = "Ballon d'Or",
        clue = "Think about football's most prestigious individual award.",
        trioVerb = "have all won the Ballon d'Or",
        members = listOf(
            m("Luka Modrić", "L. Modrić", "Midfielder • CRO"),
            m("Karim Benzema", "K. Benzema", "Striker • FRA"),
            m("Rodri", "Rodri", "Midfielder • ESP"),
            m("Kaká", "Kaká", "Midfielder • BRA"),
            m("Ronaldinho", "Ronaldinho", "Forward • BRA"),
            m("Fabio Cannavaro", "Cannavaro", "Defender • ITA")
        ),
        impostors = listOf(
            imp("Thierry Henry", "T. Henry", "Striker • FRA", "2003 Runner-up", "Thierry Henry finished runner-up in 2003 and never won the Ballon d'Or."),
            imp("Andrés Iniesta", "A. Iniesta", "Midfielder • ESP", "2010 Runner-up", "Andrés Iniesta finished runner-up in 2010 and never won the Ballon d'Or."),
            imp("Robert Lewandowski", "Lewandowski", "Striker • POL", "2021 Runner-up", "Robert Lewandowski finished runner-up in 2021 and never won the Ballon d'Or."),
            imp("Xavi Hernández", "Xavi", "Midfielder • ESP", "3x Third place", "Xavi Hernández finished third three times and never won the Ballon d'Or.")
        )
    ),
    ConnectionGroup(
        groupId = "never_won_ucl",
        connectionTitle = "Legends who never won the Champions League",
        trioTag = "No UCL",
        clue = "One major European club trophy eluded three of them.",
        trioVerb = "all retired without ever winning the Champions League",
        members = listOf(
            m("Gianluigi Buffon", "G. Buffon", "Goalkeeper • ITA"),
            m("Ronaldo Nazário", "Ronaldo", "Striker • BRA"),
            m("Zlatan Ibrahimović", "Ibrahimović", "Striker • SWE"),
            m("Francesco Totti", "F. Totti", "Forward • ITA"),
            m("Dennis Bergkamp", "Bergkamp", "Forward • NED"),
            m("Diego Maradona", "Maradona", "Forward • ARG")
        ),
        impostors = listOf(
            imp("Thierry Henry", "T. Henry", "Striker • FRA", "2009 UCL Winner", "Thierry Henry won the Champions League with FC Barcelona in 2009."),
            imp("Andrea Pirlo", "A. Pirlo", "Midfielder • ITA", "2x UCL Winner", "Andrea Pirlo won the Champions League twice with AC Milan (2003 & 2007)."),
            imp("Steven Gerrard", "S. Gerrard", "Midfielder • ENG", "2005 UCL Winner", "Steven Gerrard captained Liverpool to the 2005 Champions League title."),
            imp("Didier Drogba", "D. Drogba", "Striker • CIV", "2012 UCL Winner", "Didier Drogba won the 2012 Champions League with Chelsea.")
        )
    ),
    ConnectionGroup(
        groupId = "wc_2018_france",
        connectionTitle = "Won the 2018 World Cup with France",
        trioTag = "France 2018",
        clue = "Think back to Les Bleus' triumph in Russia.",
        trioVerb = "all won the 2018 World Cup with France",
        members = listOf(
            m("Kylian Mbappé", "K. Mbappé", "Forward • FRA"),
            m("Antoine Griezmann", "Griezmann", "Forward • FRA"),
            m("N'Golo Kanté", "N. Kanté", "Midfielder • FRA"),
            m("Paul Pogba", "P. Pogba", "Midfielder • FRA"),
            m("Olivier Giroud", "O. Giroud", "Striker • FRA"),
            m("Raphaël Varane", "R. Varane", "Defender • FRA")
        ),
        impostors = listOf(
            imp("Karim Benzema", "K. Benzema", "Striker • FRA", "Not in 2018 squad", "Karim Benzema was not part of France's 2018 World Cup squad."),
            imp("Eduardo Camavinga", "Camavinga", "Midfielder • FRA", "Debuted in 2020", "Eduardo Camavinga made his France debut in 2020."),
            imp("Franck Ribéry", "F. Ribéry", "Winger • FRA", "Retired in 2014", "Franck Ribéry retired from international football in 2014."),
            imp("William Saliba", "W. Saliba", "Defender • FRA", "Debuted in 2022", "William Saliba was not in France's 2018 World Cup squad.")
        )
    ),
    ConnectionGroup(
        groupId = "wc_2022_argentina",
        connectionTitle = "Won the 2022 World Cup with Argentina",
        trioTag = "Argentina 22",
        clue = "Think of La Albiceleste's victory in Qatar.",
        trioVerb = "all won the 2022 World Cup with Argentina",
        members = listOf(
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Ángel Di María", "Di María", "Winger • ARG"),
            m("Julián Álvarez", "J. Álvarez", "Forward • ARG"),
            m("Emiliano Martínez", "E. Martínez", "Goalkeeper • ARG"),
            m("Enzo Fernández", "E. Fernández", "Midfielder • ARG"),
            m("Alexis Mac Allister", "Mac Allister", "Midfielder • ARG")
        ),
        impostors = listOf(
            imp("Sergio Agüero", "S. Agüero", "Striker • ARG", "Retired in 2021", "Sergio Agüero retired from football in 2021 before Qatar 2022."),
            imp("Carlos Tevez", "C. Tevez", "Forward • ARG", "Last cap in 2015", "Carlos Tevez last played for Argentina in 2015."),
            imp("Javier Zanetti", "J. Zanetti", "Defender • ARG", "Retired in 2014", "Javier Zanetti retired in 2014."),
            imp("Alejandro Garnacho", "Garnacho", "Winger • ARG", "Debuted in 2023", "Alejandro Garnacho was not in Argentina's 2022 World Cup squad.")
        )
    ),
    ConnectionGroup(
        groupId = "one_club_men",
        connectionTitle = "One-club men (entire senior career at one club)",
        trioTag = "One-club man",
        clue = "Three never wore another club's shirt at senior level.",
        trioVerb = "all spent their entire senior careers at a single club",
        members = listOf(
            m("Paolo Maldini", "P. Maldini", "Defender • ITA"),
            m("Francesco Totti", "F. Totti", "Forward • ITA"),
            m("Carles Puyol", "C. Puyol", "Defender • ESP"),
            m("Ryan Giggs", "R. Giggs", "Winger • WAL"),
            m("Jamie Carragher", "Carragher", "Defender • ENG")
        ),
        impostors = listOf(
            imp("Steven Gerrard", "S. Gerrard", "Midfielder • ENG", "Liverpool & LA Galaxy", "Steven Gerrard finished his playing career at LA Galaxy."),
            imp("Iker Casillas", "I. Casillas", "Goalkeeper • ESP", "Real Madrid & Porto", "Iker Casillas also played for FC Porto from 2015 to 2020."),
            imp("Xavi Hernández", "Xavi", "Midfielder • ESP", "Barça & Al Sadd", "Xavi Hernández finished his playing career at Al Sadd in Qatar."),
            imp("Frank Lampard", "F. Lampard", "Midfielder • ENG", "4 senior clubs", "Frank Lampard played for West Ham, Chelsea, Man City, and NYCFC.")
        )
    ),
    ConnectionGroup(
        groupId = "pl_golden_boot",
        connectionTitle = "Premier League Golden Boot winners",
        trioTag = "Golden Boot",
        clue = "Think about top scorers in an English Premier League season.",
        trioVerb = "all finished as top scorer of a Premier League season",
        members = listOf(
            m("Thierry Henry", "T. Henry", "Striker • FRA"),
            m("Alan Shearer", "A. Shearer", "Striker • ENG"),
            m("Mohamed Salah", "M. Salah", "Winger • EGY"),
            m("Harry Kane", "H. Kane", "Striker • ENG"),
            m("Erling Haaland", "E. Haaland", "Striker • NOR"),
            m("Didier Drogba", "D. Drogba", "Striker • CIV")
        ),
        impostors = listOf(
            imp("Wayne Rooney", "W. Rooney", "Forward • ENG", "Never top scorer", "Wayne Rooney never won the Premier League Golden Boot."),
            imp("Eden Hazard", "E. Hazard", "Winger • BEL", "Best: 16 goals", "Eden Hazard never won the Premier League Golden Boot."),
            imp("Steven Gerrard", "S. Gerrard", "Midfielder • ENG", "Best: 16 goals", "Steven Gerrard never won the Premier League Golden Boot."),
            imp("Frank Lampard", "F. Lampard", "Midfielder • ENG", "Best: 22 goals", "Frank Lampard never won the Premier League Golden Boot.")
        )
    ),
    ConnectionGroup(
        groupId = "real_madrid_3peat",
        connectionTitle = "Won the UCL 3-peat with Real Madrid (2016–18)",
        trioTag = "RMA 3-peat",
        clue = "Think of Zidane's three consecutive European titles.",
        trioVerb = "all won all three Champions Leagues from 2016 to 2018 with Real Madrid",
        members = listOf(
            m("Sergio Ramos", "S. Ramos", "Defender • ESP"),
            m("Luka Modrić", "L. Modrić", "Midfielder • CRO"),
            m("Toni Kroos", "T. Kroos", "Midfielder • GER"),
            m("Marcelo", "Marcelo", "Defender • BRA"),
            m("Karim Benzema", "K. Benzema", "Striker • FRA"),
            m("Casemiro", "Casemiro", "Midfielder • BRA")
        ),
        impostors = listOf(
            imp("Thibaut Courtois", "Courtois", "Goalkeeper • BEL", "Joined Aug 2018", "Thibaut Courtois joined Real Madrid in August 2018 after the 3-peat."),
            imp("Eden Hazard", "E. Hazard", "Winger • BEL", "Joined in 2019", "Eden Hazard did not join Real Madrid until 2019."),
            imp("Mesut Özil", "M. Özil", "Midfielder • GER", "Left in 2013", "Mesut Özil left Real Madrid for Arsenal in 2013."),
            imp("Ángel Di María", "Di María", "Winger • ARG", "Left in 2014", "Ángel Di María left Real Madrid in 2014 before the 3-peat.")
        )
    ),
    ConnectionGroup(
        groupId = "barca_2015_treble",
        connectionTitle = "Won the 2014–15 Treble with Barcelona",
        trioTag = "Barça 2015",
        clue = "Think of Luis Enrique's historic first season at Camp Nou.",
        trioVerb = "all won the 2014–15 Treble with FC Barcelona",
        members = listOf(
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Luis Suárez", "L. Suárez", "Striker • URU"),
            m("Neymar", "Neymar", "Forward • BRA"),
            m("Sergio Busquets", "Busquets", "Midfielder • ESP"),
            m("Gerard Piqué", "G. Piqué", "Defender • ESP"),
            m("Ivan Rakitić", "I. Rakitić", "Midfielder • CRO")
        ),
        impostors = listOf(
            imp("Cesc Fàbregas", "Fàbregas", "Midfielder • ESP", "Left in 2014", "Cesc Fàbregas left Barcelona for Chelsea in summer 2014."),
            imp("Carles Puyol", "C. Puyol", "Defender • ESP", "Retired in 2014", "Carles Puyol retired in 2014 before the 2014–15 season."),
            imp("Alexis Sánchez", "A. Sánchez", "Forward • CHI", "Left in 2014", "Alexis Sánchez joined Arsenal in summer 2014."),
            imp("Pedri", "Pedri", "Midfielder • ESP", "Joined in 2020", "Pedri joined Barcelona in 2020.")
        )
    ),
    ConnectionGroup(
        groupId = "bvb_and_bayern",
        connectionTitle = "Played for both Dortmund & Bayern Munich",
        trioTag = "BVB / Bayern",
        clue = "Think about Der Klassiker rivals in the Bundesliga.",
        trioVerb = "all played for both Borussia Dortmund and Bayern Munich",
        members = listOf(
            m("Robert Lewandowski", "Lewandowski", "Striker • POL"),
            m("Mats Hummels", "M. Hummels", "Defender • GER"),
            m("Mario Götze", "M. Götze", "Midfielder • GER"),
            m("Niklas Süle", "N. Süle", "Defender • GER"),
            m("Raphaël Guerreiro", "Guerreiro", "Defender • POR")
        ),
        impostors = listOf(
            imp("Marco Reus", "M. Reus", "Forward • GER", "BVB icon • Never Bayern", "Marco Reus never played for Bayern Munich."),
            imp("Thomas Müller", "T. Müller", "Forward • GER", "Bayern legend only", "Thomas Müller never played for Borussia Dortmund."),
            imp("Manuel Neuer", "M. Neuer", "Goalkeeper • GER", "Schalke & Bayern", "Manuel Neuer played for Schalke 04 and Bayern, never Dortmund."),
            imp("Philipp Lahm", "P. Lahm", "Defender • GER", "Stuttgart & Bayern", "Philipp Lahm played for Stuttgart and Bayern, never Dortmund.")
        )
    ),
    ConnectionGroup(
        groupId = "wc_and_ucl_winners",
        connectionTitle = "Won both the World Cup & Champions League",
        trioTag = "WC + UCL",
        clue = "They conquered both world football and European club football.",
        trioVerb = "have all won both the World Cup and the Champions League",
        members = listOf(
            m("Zinedine Zidane", "Z. Zidane", "Midfielder • FRA"),
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Toni Kroos", "T. Kroos", "Midfielder • GER"),
            m("Sergio Ramos", "S. Ramos", "Defender • ESP"),
            m("Thierry Henry", "T. Henry", "Striker • FRA"),
            m("Kaká", "Kaká", "Midfielder • BRA")
        ),
        impostors = listOf(
            imp("Cristiano Ronaldo", "C. Ronaldo", "Forward • POR", "5x UCL • No World Cup", "Cristiano Ronaldo has never won the FIFA World Cup."),
            imp("Luka Modrić", "L. Modrić", "Midfielder • CRO", "2018 WC Runner-up", "Luka Modrić finished runner-up at the 2018 World Cup."),
            imp("Neymar", "Neymar", "Forward • BRA", "1x UCL • No World Cup", "Neymar has never won the FIFA World Cup."),
            imp("Robert Lewandowski", "Lewandowski", "Striker • POL", "1x UCL • No World Cup", "Robert Lewandowski has never won the FIFA World Cup.")
        )
    ),
    ConnectionGroup(
        groupId = "arsenal_invincibles",
        connectionTitle = "Part of Arsenal's 2003–04 Invincibles",
        trioTag = "Invincibles",
        clue = "Think of Arsenal's unbeaten Premier League season.",
        trioVerb = "all played in Arsenal's unbeaten 2003–04 Premier League campaign",
        members = listOf(
            m("Thierry Henry", "T. Henry", "Striker • FRA"),
            m("Patrick Vieira", "P. Vieira", "Midfielder • FRA"),
            m("Dennis Bergkamp", "Bergkamp", "Forward • NED"),
            m("Robert Pirès", "R. Pirès", "Winger • FRA"),
            m("Sol Campbell", "S. Campbell", "Defender • ENG")
        ),
        impostors = listOf(
            imp("Robin van Persie", "Van Persie", "Striker • NED", "Joined May 2004", "Robin van Persie joined Arsenal right after the 2003–04 Invincibles season."),
            imp("Mesut Özil", "M. Özil", "Midfielder • GER", "Joined in 2013", "Mesut Özil joined Arsenal in 2013."),
            imp("Alexis Sánchez", "A. Sánchez", "Forward • CHI", "Joined in 2014", "Alexis Sánchez joined Arsenal in 2014."),
            imp("Bukayo Saka", "B. Saka", "Winger • ENG", "Debuted in 2018", "Bukayo Saka made his Arsenal debut in 2018.")
        )
    ),
    ConnectionGroup(
        groupId = "scored_wc_final",
        connectionTitle = "Scored in a Men's World Cup Final",
        trioTag = "WC Final Goal",
        clue = "Three found the net on football's biggest stage.",
        trioVerb = "all scored in a FIFA World Cup Final",
        members = listOf(
            m("Kylian Mbappé", "K. Mbappé", "Forward • FRA"),
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Zinedine Zidane", "Z. Zidane", "Midfielder • FRA"),
            m("Andrés Iniesta", "A. Iniesta", "Midfielder • ESP"),
            m("Mario Götze", "M. Götze", "Midfielder • GER"),
            m("Ángel Di María", "Di María", "Winger • ARG")
        ),
        impostors = listOf(
            imp("Neymar", "Neymar", "Forward • BRA", "No WC Final", "Neymar has never played in a FIFA World Cup Final."),
            imp("Cristiano Ronaldo", "C. Ronaldo", "Forward • POR", "No WC Final", "Cristiano Ronaldo has never played in a FIFA World Cup Final."),
            imp("Luka Modrić", "L. Modrić", "Midfielder • CRO", "0 goals in 2018 Final", "Luka Modrić played in the 2018 Final but did not score."),
            imp("Karim Benzema", "K. Benzema", "Striker • FRA", "No WC Final", "Karim Benzema has never played in a FIFA World Cup Final.")
        )
    ),
    ConnectionGroup(
        groupId = "african_poty",
        connectionTitle = "Won African Footballer of the Year",
        trioTag = "African POTY",
        clue = "Think of CAF's top individual award for African players.",
        trioVerb = "have all been crowned African Footballer of the Year",
        members = listOf(
            m("Didier Drogba", "D. Drogba", "Striker • CIV"),
            m("Samuel Eto'o", "S. Eto'o", "Striker • CMR"),
            m("Mohamed Salah", "M. Salah", "Winger • EGY"),
            m("Sadio Mané", "S. Mané", "Winger • SEN"),
            m("Yaya Touré", "Y. Touré", "Midfielder • CIV"),
            m("Riyad Mahrez", "R. Mahrez", "Winger • ALG")
        ),
        impostors = listOf(
            imp("Michael Essien", "M. Essien", "Midfielder • GHA", "Never won CAF POTY", "Michael Essien finished runner-up but never won African Footballer of the Year."),
            imp("Jay-Jay Okocha", "Okocha", "Midfielder • NGA", "2x Runner-up", "Jay-Jay Okocha finished runner-up twice but never won the award."),
            imp("Kalidou Koulibaly", "Koulibaly", "Defender • SEN", "Never won CAF POTY", "Kalidou Koulibaly has never won African Footballer of the Year."),
            imp("Wilfried Zaha", "W. Zaha", "Winger • CIV", "Never won CAF POTY", "Wilfried Zaha has never won African Footballer of the Year.")
        )
    ),
    ConnectionGroup(
        groupId = "euro_2024_spain",
        connectionTitle = "Won Euro 2024 with Spain",
        trioTag = "Spain 2024",
        clue = "Think of La Roja's triumphant summer in Germany.",
        trioVerb = "all won UEFA Euro 2024 with Spain",
        members = listOf(
            m("Lamine Yamal", "L. Yamal", "Winger • ESP"),
            m("Rodri", "Rodri", "Midfielder • ESP"),
            m("Pedri", "Pedri", "Midfielder • ESP"),
            m("Nico Williams", "N. Williams", "Winger • ESP"),
            m("Dani Olmo", "D. Olmo", "Midfielder • ESP"),
            m("Dani Carvajal", "Carvajal", "Defender • ESP")
        ),
        impostors = listOf(
            imp("Gavi", "Gavi", "Midfielder • ESP", "Injured (ACL)", "Gavi missed Euro 2024 due to an ACL injury."),
            imp("Sergio Ramos", "S. Ramos", "Defender • ESP", "Retired from Spain", "Sergio Ramos retired from international football in 2023."),
            imp("Marco Asensio", "Asensio", "Forward • ESP", "Not in 2024 squad", "Marco Asensio was not selected for Spain's Euro 2024 squad."),
            imp("Pau Cubarsí", "Cubarsí", "Defender • ESP", "Cut from final squad", "Pau Cubarsí did not make Spain's final Euro 2024 squad.")
        )
    ),
    ConnectionGroup(
        groupId = "gk_ucl_winners",
        connectionTitle = "Goalkeepers who won the Champions League",
        trioTag = "UCL GK",
        clue = "Three kept goal on the way to European club glory.",
        trioVerb = "have all won the UEFA Champions League",
        members = listOf(
            m("Iker Casillas", "I. Casillas", "Goalkeeper • ESP"),
            m("Manuel Neuer", "M. Neuer", "Goalkeeper • GER"),
            m("Thibaut Courtois", "Courtois", "Goalkeeper • BEL"),
            m("Alisson Becker", "Alisson", "Goalkeeper • BRA"),
            m("Petr Čech", "P. Čech", "Goalkeeper • CZE"),
            m("Edwin van der Sar", "Van der Sar", "Goalkeeper • NED")
        ),
        impostors = listOf(
            imp("Gianluigi Buffon", "G. Buffon", "Goalkeeper • ITA", "3x UCL Runner-up", "Gianluigi Buffon lost three UCL finals and never won the trophy."),
            imp("Jan Oblak", "J. Oblak", "Goalkeeper • SVN", "2016 UCL Runner-up", "Jan Oblak lost the 2016 final with Atlético and has never won the UCL."),
            imp("Hugo Lloris", "H. Lloris", "Goalkeeper • FRA", "2019 UCL Runner-up", "Hugo Lloris lost the 2019 final with Tottenham and never won the UCL."),
            imp("Emiliano Martínez", "E. Martínez", "Goalkeeper • ARG", "No UCL title", "Emiliano Martínez has never won the Champions League.")
        )
    ),
    ConnectionGroup(
        groupId = "copa_america_2021",
        connectionTitle = "Won Copa América 2021 with Argentina",
        trioTag = "Copa 2021",
        clue = "Think of Argentina's breakthrough title at the Maracanã.",
        trioVerb = "all won the 2021 Copa América with Argentina",
        members = listOf(
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Ángel Di María", "Di María", "Winger • ARG"),
            m("Lautaro Martínez", "Lautaro", "Striker • ARG"),
            m("Rodrigo De Paul", "De Paul", "Midfielder • ARG"),
            m("Emiliano Martínez", "E. Martínez", "Goalkeeper • ARG")
        ),
        impostors = listOf(
            imp("Enzo Fernández", "E. Fernández", "Midfielder • ARG", "Debuted in 2022", "Enzo Fernández did not make his Argentina debut until 2022."),
            imp("Alexis Mac Allister", "Mac Allister", "Midfielder • ARG", "Not in 2021 squad", "Alexis Mac Allister was not in Argentina's 2021 Copa América squad."),
            imp("Paulo Dybala", "P. Dybala", "Forward • ARG", "Not in 2021 squad", "Paulo Dybala was not selected for Argentina's 2021 Copa América squad."),
            imp("Mauro Icardi", "M. Icardi", "Striker • ARG", "Not in 2021 squad", "Mauro Icardi was not part of Argentina's 2021 Copa América squad.")
        )
    ),
    ConnectionGroup(
        groupId = "pl_and_laliga_winners",
        connectionTitle = "Won both the Premier League & La Liga",
        trioTag = "PL + La Liga",
        clue = "Three lifted league titles in both England and Spain.",
        trioVerb = "all won both the English Premier League and Spanish La Liga",
        members = listOf(
            m("Cristiano Ronaldo", "C. Ronaldo", "Forward • POR"),
            m("Gerard Piqué", "G. Piqué", "Defender • ESP"),
            m("Thibaut Courtois", "Courtois", "Goalkeeper • BEL"),
            m("Cesc Fàbregas", "Fàbregas", "Midfielder • ESP"),
            m("David Beckham", "D. Beckham", "Midfielder • ENG")
        ),
        impostors = listOf(
            imp("Lionel Messi", "L. Messi", "Forward • ARG", "Never played in PL", "Lionel Messi never played in the English Premier League."),
            imp("Wayne Rooney", "W. Rooney", "Forward • ENG", "Never played in Spain", "Wayne Rooney never played in La Liga."),
            imp("Karim Benzema", "K. Benzema", "Striker • FRA", "Never played in PL", "Karim Benzema never played in the Premier League."),
            imp("Steven Gerrard", "S. Gerrard", "Midfielder • ENG", "No PL or La Liga", "Steven Gerrard never won the Premier League or La Liga.")
        )
    ),
    ConnectionGroup(
        groupId = "scored_ucl_final",
        connectionTitle = "Scored in a Champions League Final",
        trioTag = "UCL Final Goal",
        clue = "Three got on the scoresheet in Europe's biggest club match.",
        trioVerb = "all scored in a UEFA Champions League Final",
        members = listOf(
            m("Cristiano Ronaldo", "C. Ronaldo", "Forward • POR"),
            m("Lionel Messi", "L. Messi", "Forward • ARG"),
            m("Gareth Bale", "G. Bale", "Winger • WAL"),
            m("Didier Drogba", "D. Drogba", "Striker • CIV"),
            m("Vinícius Júnior", "Vinícius Jr.", "Winger • BRA"),
            m("Sergio Ramos", "S. Ramos", "Defender • ESP")
        ),
        impostors = listOf(
            imp("Zlatan Ibrahimović", "Ibrahimović", "Striker • SWE", "Never played a final", "Zlatan Ibrahimović never played in a Champions League Final."),
            imp("Luka Modrić", "L. Modrić", "Midfielder • CRO", "0 UCL Final goals", "Luka Modrić won 6 UCL finals but never scored in one."),
            imp("Eden Hazard", "E. Hazard", "Winger • BEL", "Never played a final", "Eden Hazard never appeared in a Champions League Final."),
            imp("Dennis Bergkamp", "Bergkamp", "Forward • NED", "0 UCL Final goals", "Dennis Bergkamp was an unused sub in 2006 and never scored in a UCL Final.")
        )
    ),
    ConnectionGroup(
        groupId = "bayern_2020_treble",
        connectionTitle = "Won the 2019–20 Treble with Bayern Munich",
        trioTag = "Bayern 2020",
        clue = "Think of Hansi Flick's dominant 2020 Lisbon triumph.",
        trioVerb = "all won the 2019–20 Treble with Bayern Munich",
        members = listOf(
            m("Robert Lewandowski", "Lewandowski", "Striker • POL"),
            m("Manuel Neuer", "M. Neuer", "Goalkeeper • GER"),
            m("Thomas Müller", "T. Müller", "Forward • GER"),
            m("Joshua Kimmich", "J. Kimmich", "Midfielder • GER"),
            m("Alphonso Davies", "A. Davies", "Defender • CAN"),
            m("Leon Goretzka", "Goretzka", "Midfielder • GER")
        ),
        impostors = listOf(
            imp("Harry Kane", "H. Kane", "Striker • ENG", "Joined in 2023", "Harry Kane joined Bayern Munich in 2023."),
            imp("Sadio Mané", "S. Mané", "Winger • SEN", "Joined in 2022", "Sadio Mané joined Bayern Munich in 2022."),
            imp("Arjen Robben", "A. Robben", "Winger • NED", "Left Bayern in 2019", "Arjen Robben left Bayern Munich in summer 2019."),
            imp("Franck Ribéry", "F. Ribéry", "Winger • FRA", "Left Bayern in 2019", "Franck Ribéry left Bayern Munich in summer 2019.")
        )
    ),
    ConnectionGroup(
        groupId = "man_city_2023_treble",
        connectionTitle = "Won the 2022–23 Treble with Man City",
        trioTag = "City 2023",
        clue = "Think of Pep Guardiola's Istanbul triumph.",
        trioVerb = "all won the 2022–23 Treble with Manchester City",
        members = listOf(
            m("Erling Haaland", "E. Haaland", "Striker • NOR"),
            m("Kevin De Bruyne", "De Bruyne", "Midfielder • BEL"),
            m("Rodri", "Rodri", "Midfielder • ESP"),
            m("Bernardo Silva", "B. Silva", "Midfielder • POR"),
            m("İlkay Gündoğan", "Gündoğan", "Midfielder • GER"),
            m("Rúben Dias", "R. Dias", "Defender • POR")
        ),
        impostors = listOf(
            imp("Sergio Agüero", "S. Agüero", "Striker • ARG", "Left in 2021", "Sergio Agüero left Manchester City in 2021."),
            imp("Raheem Sterling", "R. Sterling", "Winger • ENG", "Left in 2022", "Raheem Sterling joined Chelsea in summer 2022."),
            imp("Joško Gvardiol", "Gvardiol", "Defender • CRO", "Joined Aug 2023", "Joško Gvardiol joined Manchester City after the 2022–23 Treble."),
            imp("Gabriel Jesus", "G. Jesus", "Striker • BRA", "Left in 2022", "Gabriel Jesus joined Arsenal in summer 2022.")
        )
    ),

    // =========================================================================
    // CLUBS (8 GROUPS = 80 CASES)
    // =========================================================================
    ConnectionGroup(
        groupId = "ucl_winning_clubs",
        connectionTitle = "Clubs that have won the Champions League",
        trioTag = "UCL Winner",
        clue = "Check their European Cup / Champions League trophy cabinets.",
        trioVerb = "have all lifted the European Cup / Champions League",
        members = listOf(
            m("Real Madrid", "R. Madrid", "Club • ESP"),
            m("AC Milan", "AC Milan", "Club • ITA"),
            m("Liverpool", "Liverpool", "Club • ENG"),
            m("Bayern Munich", "Bayern", "Club • GER"),
            m("Ajax", "Ajax", "Club • NED"),
            m("FC Porto", "FC Porto", "Club • POR")
        ),
        impostors = listOf(
            imp("Arsenal", "Arsenal", "Club • ENG", "2006 Runner-up", "Arsenal reached the 2006 final but have never won the Champions League."),
            imp("Atlético Madrid", "Atlético", "Club • ESP", "3x Runner-up", "Atlético Madrid have lost three UCL finals without winning one."),
            imp("Tottenham Hotspur", "Tottenham", "Club • ENG", "2019 Runner-up", "Tottenham lost the 2019 final and have never won the Champions League."),
            imp("AS Roma", "AS Roma", "Club • ITA", "1984 Runner-up", "AS Roma lost the 1984 final and have never won the Champions League.")
        )
    ),
    ConnectionGroup(
        groupId = "london_clubs",
        connectionTitle = "Football clubs based in London",
        trioTag = "London",
        clue = "Think about English geography and capital-city derbies.",
        trioVerb = "are all based in London",
        members = listOf(
            m("Arsenal", "Arsenal", "Club • ENG"),
            m("Chelsea", "Chelsea", "Club • ENG"),
            m("Tottenham Hotspur", "Tottenham", "Club • ENG"),
            m("West Ham United", "West Ham", "Club • ENG"),
            m("Crystal Palace", "C. Palace", "Club • ENG"),
            m("Fulham", "Fulham", "Club • ENG")
        ),
        impostors = listOf(
            imp("Aston Villa", "A. Villa", "Club • ENG", "Birmingham", "Aston Villa are based in Birmingham, not London."),
            imp("Everton", "Everton", "Club • ENG", "Liverpool", "Everton are based in Liverpool, not London."),
            imp("Newcastle United", "Newcastle", "Club • ENG", "Newcastle", "Newcastle United are based in north-east England, not London."),
            imp("Brighton & Hove", "Brighton", "Club • ENG", "East Sussex", "Brighton & Hove Albion are based on the south coast, not in London.")
        )
    ),
    ConnectionGroup(
        groupId = "treble_winning_clubs",
        connectionTitle = "Clubs that have won a Continental Treble",
        trioTag = "Treble Club",
        clue = "League + main domestic cup + Champions League in one season.",
        trioVerb = "have all won a Continental Treble",
        members = listOf(
            m("FC Barcelona", "Barcelona", "Club • ESP"),
            m("Bayern Munich", "Bayern", "Club • GER"),
            m("Inter Milan", "Inter", "Club • ITA"),
            m("Manchester United", "Man Utd", "Club • ENG"),
            m("Manchester City", "Man City", "Club • ENG"),
            m("Celtic", "Celtic", "Club • SCO")
        ),
        impostors = listOf(
            imp("Real Madrid", "R. Madrid", "Club • ESP", "Never won a Treble", "Despite 15 UCLs, Real Madrid have never won the Continental Treble."),
            imp("AC Milan", "AC Milan", "Club • ITA", "Never won a Treble", "AC Milan have never won Serie A, Coppa Italia, and the UCL in the same season."),
            imp("Juventus", "Juventus", "Club • ITA", "Never won a Treble", "Juventus have never completed the Continental Treble."),
            imp("Arsenal", "Arsenal", "Club • ENG", "No UCL title", "Arsenal have never won the Champions League or Continental Treble.")
        )
    ),
    ConnectionGroup(
        groupId = "never_relegated_pl",
        connectionTitle = "Ever-present Premier League clubs (since 1992)",
        trioTag = "PL Original",
        clue = "Three have never been relegated from the Premier League.",
        trioVerb = "have played in every single Premier League season since 1992",
        members = listOf(
            m("Arsenal", "Arsenal", "Club • ENG"),
            m("Chelsea", "Chelsea", "Club • ENG"),
            m("Everton", "Everton", "Club • ENG"),
            m("Liverpool", "Liverpool", "Club • ENG"),
            m("Manchester United", "Man Utd", "Club • ENG"),
            m("Tottenham Hotspur", "Tottenham", "Club • ENG")
        ),
        impostors = listOf(
            imp("Manchester City", "Man City", "Club • ENG", "Relegated 1996 & 2001", "Manchester City were relegated from the Premier League in 1996 and 2001."),
            imp("Newcastle United", "Newcastle", "Club • ENG", "Relegated 2009 & 2016", "Newcastle United were relegated in 2009 and 2016."),
            imp("Aston Villa", "A. Villa", "Club • ENG", "Relegated in 2016", "Aston Villa were relegated to the Championship in 2016."),
            imp("West Ham United", "West Ham", "Club • ENG", "Relegated 2003 & 2011", "West Ham United were relegated in 2003 and 2011.")
        )
    ),
    ConnectionGroup(
        groupId = "europa_league_clubs",
        connectionTitle = "Clubs that have won the Europa League / UEFA Cup",
        trioTag = "UEL Winner",
        clue = "Think about Europe's second-tier club competition.",
        trioVerb = "have all won the UEFA Cup or Europa League",
        members = listOf(
            m("Sevilla FC", "Sevilla", "Club • ESP"),
            m("Liverpool", "Liverpool", "Club • ENG"),
            m("Chelsea", "Chelsea", "Club • ENG"),
            m("Atlético Madrid", "Atlético", "Club • ESP"),
            m("Eintracht Frankfurt", "Frankfurt", "Club • GER"),
            m("Villarreal CF", "Villarreal", "Club • ESP")
        ),
        impostors = listOf(
            imp("Arsenal", "Arsenal", "Club • ENG", "2000 & 2019 Runner-up", "Arsenal lost both the 2000 and 2019 finals and have never won the trophy."),
            imp("FC Barcelona", "Barcelona", "Club • ESP", "Never won UEL", "FC Barcelona have never won the UEFA Cup or Europa League."),
            imp("AC Milan", "AC Milan", "Club • ITA", "Never won UEL", "AC Milan have never won the UEFA Cup or Europa League."),
            imp("AS Roma", "AS Roma", "Club • ITA", "1991 & 2023 Runner-up", "AS Roma lost the 1991 and 2023 finals and have never won the trophy.")
        )
    ),
    ConnectionGroup(
        groupId = "blue_home_kit_clubs",
        connectionTitle = "Clubs that famously wear blue home kits",
        trioTag = "Blue Kit",
        clue = "Picture the primary colour of each club's home jersey.",
        trioVerb = "all famously play in blue home shirts",
        members = listOf(
            m("Chelsea", "Chelsea", "Club • ENG"),
            m("Everton", "Everton", "Club • ENG"),
            m("Napoli", "Napoli", "Club • ITA"),
            m("Leicester City", "Leicester", "Club • ENG"),
            m("Schalke 04", "Schalke 04", "Club • GER"),
            m("Manchester City", "Man City", "Club • ENG")
        ),
        impostors = listOf(
            imp("Liverpool", "Liverpool", "Club • ENG", "All-red home kit", "Liverpool famously wear an all-red home kit."),
            imp("Arsenal", "Arsenal", "Club • ENG", "Red & white kit", "Arsenal wear red with white sleeves."),
            imp("Borussia Dortmund", "Dortmund", "Club • GER", "Yellow & black kit", "Borussia Dortmund wear yellow and black at home."),
            imp("Real Madrid", "R. Madrid", "Club • ESP", "All-white home kit", "Real Madrid famously wear an all-white home kit.")
        )
    ),
    ConnectionGroup(
        groupId = "la_liga_champions",
        connectionTitle = "Clubs that have won La Liga",
        trioTag = "La Liga",
        clue = "Think about Spanish top-flight champions.",
        trioVerb = "have all won the Spanish La Liga title",
        members = listOf(
            m("Real Madrid", "R. Madrid", "Club • ESP"),
            m("FC Barcelona", "Barcelona", "Club • ESP"),
            m("Atlético Madrid", "Atlético", "Club • ESP"),
            m("Valencia CF", "Valencia", "Club • ESP"),
            m("Athletic Club", "Athletic", "Club • ESP"),
            m("Sevilla FC", "Sevilla", "Club • ESP")
        ),
        impostors = listOf(
            imp("Villarreal CF", "Villarreal", "Club • ESP", "Best: 2nd place", "Villarreal have never won La Liga."),
            imp("Celta Vigo", "Celta Vigo", "Club • ESP", "Never won La Liga", "Celta Vigo have never won La Liga."),
            imp("Getafe CF", "Getafe", "Club • ESP", "Never won La Liga", "Getafe have never won La Liga."),
            imp("Rayo Vallecano", "Rayo", "Club • ESP", "Never won La Liga", "Rayo Vallecano have never won La Liga.")
        )
    ),
    ConnectionGroup(
        groupId = "bundesliga_champions",
        connectionTitle = "Clubs that have won the Bundesliga (since 1963)",
        trioTag = "Bundesliga",
        clue = "Think about German champions in the Bundesliga era.",
        trioVerb = "have all won the Bundesliga title since its 1963 founding",
        members = listOf(
            m("Bayern Munich", "Bayern", "Club • GER"),
            m("Borussia Dortmund", "Dortmund", "Club • GER"),
            m("Bayer Leverkusen", "Leverkusen", "Club • GER"),
            m("Werder Bremen", "W. Bremen", "Club • GER"),
            m("VfB Stuttgart", "Stuttgart", "Club • GER"),
            m("VfL Wolfsburg", "Wolfsburg", "Club • GER")
        ),
        impostors = listOf(
            imp("Schalke 04", "Schalke 04", "Club • GER", "Last title: 1958", "Schalke 04 have never won the Bundesliga since it began in 1963."),
            imp("RB Leipzig", "RB Leipzig", "Club • GER", "Never won Bundesliga", "RB Leipzig have never won the Bundesliga title."),
            imp("Eintracht Frankfurt", "Frankfurt", "Club • GER", "Last title: 1959", "Eintracht Frankfurt's only German title was in 1959, before the Bundesliga."),
            imp("SC Freiburg", "Freiburg", "Club • GER", "Never won Bundesliga", "SC Freiburg have never won the Bundesliga title.")
        )
    ),

    // =========================================================================
    // MANAGERS (8 GROUPS = 80 CASES)
    // =========================================================================
    ConnectionGroup(
        groupId = "ucl_winning_managers",
        connectionTitle = "Managers who won the Champions League",
        trioTag = "UCL Boss",
        clue = "Three guided their clubs to European club glory.",
        trioVerb = "have all won the Champions League as managers",
        members = listOf(
            m("Carlo Ancelotti", "Ancelotti", "Manager • ITA"),
            m("Pep Guardiola", "Guardiola", "Manager • ESP"),
            m("José Mourinho", "Mourinho", "Manager • POR"),
            m("Jürgen Klopp", "J. Klopp", "Manager • GER"),
            m("Zinedine Zidane", "Z. Zidane", "Manager • FRA"),
            m("Sir Alex Ferguson", "Ferguson", "Manager • SCO")
        ),
        impostors = listOf(
            imp("Arsène Wenger", "A. Wenger", "Manager • FRA", "2006 UCL Runner-up", "Arsène Wenger lost the 2006 final and never won the Champions League."),
            imp("Diego Simeone", "D. Simeone", "Manager • ARG", "2x UCL Runner-up", "Diego Simeone lost the 2014 and 2016 finals and has never won the UCL."),
            imp("Antonio Conte", "A. Conte", "Manager • ITA", "No UCL as manager", "Antonio Conte has never won the Champions League as a manager."),
            imp("Mauricio Pochettino", "Pochettino", "Manager • ARG", "2019 UCL Runner-up", "Mauricio Pochettino lost the 2019 final and has never won the UCL.")
        )
    ),
    ConnectionGroup(
        groupId = "managed_chelsea",
        connectionTitle = "Managers who coached Chelsea",
        trioTag = "Chelsea Boss",
        clue = "Three sat in the dugout at Stamford Bridge.",
        trioVerb = "all managed Chelsea",
        members = listOf(
            m("José Mourinho", "Mourinho", "Manager • POR"),
            m("Carlo Ancelotti", "Ancelotti", "Manager • ITA"),
            m("Thomas Tuchel", "T. Tuchel", "Manager • GER"),
            m("Antonio Conte", "A. Conte", "Manager • ITA"),
            m("Maurizio Sarri", "M. Sarri", "Manager • ITA"),
            m("Rafael Benítez", "R. Benítez", "Manager • ESP")
        ),
        impostors = listOf(
            imp("Pep Guardiola", "Guardiola", "Manager • ESP", "Never managed Chelsea", "Pep Guardiola has never managed Chelsea."),
            imp("Jürgen Klopp", "J. Klopp", "Manager • GER", "Liverpool • Never Chelsea", "Jürgen Klopp managed Liverpool in England, never Chelsea."),
            imp("Arsène Wenger", "A. Wenger", "Manager • FRA", "Arsenal legend only", "Arsène Wenger managed Arsenal for 22 years and never Chelsea."),
            imp("Unai Emery", "U. Emery", "Manager • ESP", "Arsenal & Aston Villa", "Unai Emery managed Arsenal and Aston Villa, never Chelsea.")
        )
    ),
    ConnectionGroup(
        groupId = "managed_real_madrid",
        connectionTitle = "Managers who coached Real Madrid",
        trioTag = "Madrid Boss",
        clue = "Three took charge at the Santiago Bernabéu.",
        trioVerb = "all managed Real Madrid",
        members = listOf(
            m("Carlo Ancelotti", "Ancelotti", "Manager • ITA"),
            m("Zinedine Zidane", "Z. Zidane", "Manager • FRA"),
            m("José Mourinho", "Mourinho", "Manager • POR"),
            m("Vicente del Bosque", "Del Bosque", "Manager • ESP"),
            m("Fabio Capello", "F. Capello", "Manager • ITA"),
            m("Manuel Pellegrini", "Pellegrini", "Manager • CHI")
        ),
        impostors = listOf(
            imp("Pep Guardiola", "Guardiola", "Manager • ESP", "Barça icon • Never RMA", "Pep Guardiola managed rivals FC Barcelona, never Real Madrid."),
            imp("Jürgen Klopp", "J. Klopp", "Manager • GER", "Never managed RMA", "Jürgen Klopp has never managed Real Madrid."),
            imp("Diego Simeone", "D. Simeone", "Manager • ARG", "Atlético Madrid boss", "Diego Simeone manages city rivals Atlético Madrid."),
            imp("Sir Alex Ferguson", "Ferguson", "Manager • SCO", "Man United legend", "Sir Alex Ferguson never managed Real Madrid.")
        )
    ),
    ConnectionGroup(
        groupId = "managed_barcelona",
        connectionTitle = "Managers who coached FC Barcelona",
        trioTag = "Barça Boss",
        clue = "Three led the Blaugrana from the Camp Nou touchline.",
        trioVerb = "all served as head coach of FC Barcelona",
        members = listOf(
            m("Pep Guardiola", "Guardiola", "Manager • ESP"),
            m("Luis Enrique", "L. Enrique", "Manager • ESP"),
            m("Johan Cruyff", "J. Cruyff", "Manager • NED"),
            m("Frank Rijkaard", "Rijkaard", "Manager • NED"),
            m("Xavi Hernández", "Xavi", "Manager • ESP"),
            m("Hansi Flick", "H. Flick", "Manager • GER")
        ),
        impostors = listOf(
            imp("Carlo Ancelotti", "Ancelotti", "Manager • ITA", "Real Madrid boss", "Carlo Ancelotti managed rivals Real Madrid, never Barcelona."),
            imp("José Mourinho", "Mourinho", "Manager • POR", "Never Barça head coach", "José Mourinho was an assistant at Barcelona, never head coach."),
            imp("Jürgen Klopp", "J. Klopp", "Manager • GER", "Never managed Barça", "Jürgen Klopp has never managed FC Barcelona."),
            imp("Zinedine Zidane", "Z. Zidane", "Manager • FRA", "Real Madrid legend", "Zinedine Zidane managed Real Madrid, never FC Barcelona.")
        )
    ),
    ConnectionGroup(
        groupId = "won_ucl_player_and_mgr",
        connectionTitle = "Won the European Cup / UCL as player & manager",
        trioTag = "Player+Mgr UCL",
        clue = "Three lifted Europe's biggest trophy both on the pitch and on the touchline.",
        trioVerb = "all won the European Cup / Champions League as both player and manager",
        members = listOf(
            m("Carlo Ancelotti", "Ancelotti", "Manager • ITA"),
            m("Pep Guardiola", "Guardiola", "Manager • ESP"),
            m("Zinedine Zidane", "Z. Zidane", "Manager • FRA"),
            m("Johan Cruyff", "J. Cruyff", "Manager • NED"),
            m("Frank Rijkaard", "Rijkaard", "Manager • NED"),
            m("Giovanni Trapattoni", "Trapattoni", "Manager • ITA")
        ),
        impostors = listOf(
            imp("José Mourinho", "Mourinho", "Manager • POR", "UCL only as manager", "José Mourinho never won the Champions League as a player."),
            imp("Jürgen Klopp", "J. Klopp", "Manager • GER", "UCL only as manager", "Jürgen Klopp never won the Champions League as a player."),
            imp("Sir Alex Ferguson", "Ferguson", "Manager • SCO", "UCL only as manager", "Sir Alex Ferguson never won the European Cup as a player."),
            imp("Thomas Tuchel", "T. Tuchel", "Manager • GER", "UCL only as manager", "Thomas Tuchel never won the Champions League as a player.")
        )
    ),
    ConnectionGroup(
        groupId = "won_pl_as_manager",
        connectionTitle = "Managers who won the Premier League",
        trioTag = "PL Champ",
        clue = "Three lifted the English Premier League trophy as head coach.",
        trioVerb = "have all won the Premier League title as managers",
        members = listOf(
            m("Sir Alex Ferguson", "Ferguson", "Manager • SCO"),
            m("Pep Guardiola", "Guardiola", "Manager • ESP"),
            m("José Mourinho", "Mourinho", "Manager • POR"),
            m("Arsène Wenger", "A. Wenger", "Manager • FRA"),
            m("Jürgen Klopp", "J. Klopp", "Manager • GER"),
            m("Claudio Ranieri", "Ranieri", "Manager • ITA")
        ),
        impostors = listOf(
            imp("Mauricio Pochettino", "Pochettino", "Manager • ARG", "2016–17 Runner-up", "Mauricio Pochettino never won the Premier League."),
            imp("Unai Emery", "U. Emery", "Manager • ESP", "No PL title", "Unai Emery has never won the Premier League."),
            imp("Brendan Rodgers", "B. Rodgers", "Manager • NIR", "2013–14 Runner-up", "Brendan Rodgers finished runner-up in 2013–14 and never won the PL."),
            imp("Erik ten Hag", "Ten Hag", "Manager • NED", "No PL title", "Erik ten Hag never won the Premier League.")
        )
    ),
    ConnectionGroup(
        groupId = "wc_winning_managers",
        connectionTitle = "Managers who won the Men's World Cup",
        trioTag = "WC Boss",
        clue = "Three coached their country to FIFA World Cup glory.",
        trioVerb = "all won the FIFA World Cup as head coaches",
        members = listOf(
            m("Didier Deschamps", "Deschamps", "Manager • FRA"),
            m("Lionel Scaloni", "L. Scaloni", "Manager • ARG"),
            m("Joachim Löw", "J. Löw", "Manager • GER"),
            m("Vicente del Bosque", "Del Bosque", "Manager • ESP"),
            m("Marcello Lippi", "M. Lippi", "Manager • ITA"),
            m("Luiz Felipe Scolari", "Scolari", "Manager • BRA")
        ),
        impostors = listOf(
            imp("Gareth Southgate", "Southgate", "Manager • ENG", "No World Cup title", "Gareth Southgate never won the FIFA World Cup with England."),
            imp("Pep Guardiola", "Guardiola", "Manager • ESP", "Club manager only", "Pep Guardiola has never managed a national team at a World Cup."),
            imp("José Mourinho", "Mourinho", "Manager • POR", "Club manager only", "José Mourinho has never managed a national team at a World Cup."),
            imp("Roberto Martínez", "R. Martínez", "Manager • ESP", "3rd in 2018", "Roberto Martínez finished third with Belgium in 2018 and never won it.")
        )
    ),
    ConnectionGroup(
        groupId = "managed_bayern",
        connectionTitle = "Managers who coached Bayern Munich",
        trioTag = "Bayern Boss",
        clue = "Three took charge of Germany's record champions.",
        trioVerb = "all managed Bayern Munich",
        members = listOf(
            m("Pep Guardiola", "Guardiola", "Manager • ESP"),
            m("Jupp Heynckes", "Heynckes", "Manager • GER"),
            m("Hansi Flick", "H. Flick", "Manager • GER"),
            m("Carlo Ancelotti", "Ancelotti", "Manager • ITA"),
            m("Thomas Tuchel", "T. Tuchel", "Manager • GER"),
            m("Louis van Gaal", "Van Gaal", "Manager • NED")
        ),
        impostors = listOf(
            imp("Jürgen Klopp", "J. Klopp", "Manager • GER", "Dortmund legend", "Jürgen Klopp managed rivals Borussia Dortmund, never Bayern Munich."),
            imp("José Mourinho", "Mourinho", "Manager • POR", "Never managed Bayern", "José Mourinho has never managed Bayern Munich."),
            imp("Arsène Wenger", "A. Wenger", "Manager • FRA", "Never managed Bayern", "Arsène Wenger never managed Bayern Munich."),
            imp("Zinedine Zidane", "Z. Zidane", "Manager • FRA", "Never managed Bayern", "Zinedine Zidane has never managed Bayern Munich.")
        )
    ),
    ConnectionGroup(
        groupId = "juventus_and_milan",
        connectionTitle = "Played for both Juventus & AC Milan",
        trioTag = "Juve / Milan",
        clue = "Think of stars who wore both black-and-white stripes in Turin and red-and-black in Milan.",
        trioVerb = "all played for both Juventus and AC Milan",
        members = listOf(
            m("Andrea Pirlo", "A. Pirlo", "Midfielder • ITA"),
            m("Zlatan Ibrahimović", "Ibrahimović", "Forward • SWE"),
            m("Leonardo Bonucci", "L. Bonucci", "Defender • ITA"),
            m("Filippo Inzaghi", "F. Inzaghi", "Striker • ITA"),
            m("Roberto Baggio", "R. Baggio", "Forward • ITA"),
            m("Edgar Davids", "E. Davids", "Midfielder • NED")
        ),
        impostors = listOf(
            imp("Alessandro Del Piero", "Del Piero", "Forward • ITA", "Juventus icon • Never Milan", "Alessandro Del Piero spent 19 seasons at Juventus and never played for AC Milan."),
            imp("Paolo Maldini", "P. Maldini", "Defender • ITA", "AC Milan • One-club legend", "Paolo Maldini spent his entire career at AC Milan and never played for Juventus."),
            imp("Francesco Totti", "F. Totti", "Forward • ITA", "AS Roma • One-club legend", "Francesco Totti played exclusively for AS Roma."),
            imp("Gianluigi Buffon", "G. Buffon", "Goalkeeper • ITA", "Never played for AC Milan", "Gianluigi Buffon played for Parma, Juventus, and PSG, never AC Milan.")
        )
    ),
    ConnectionGroup(
        groupId = "euro_2020_italy",
        connectionTitle = "Won UEFA Euro 2020 with Italy",
        trioTag = "Euro 2020",
        clue = "Think of Roberto Mancini's unbeaten Italy champions at Wembley.",
        trioVerb = "all won UEFA Euro 2020 with Italy",
        members = listOf(
            m("Gianluigi Donnarumma", "Donnarumma", "Goalkeeper • ITA"),
            m("Giorgio Chiellini", "Chiellini", "Defender • ITA"),
            m("Leonardo Bonucci", "L. Bonucci", "Defender • ITA"),
            m("Nicolò Barella", "N. Barella", "Midfielder • ITA"),
            m("Federico Chiesa", "F. Chiesa", "Winger • ITA"),
            m("Jorginho", "Jorginho", "Midfielder • ITA")
        ),
        impostors = listOf(
            imp("Sandro Tonali", "S. Tonali", "Midfielder • ITA", "Not in Euro 2020 squad", "Sandro Tonali was not selected for Italy's Euro 2020 squad."),
            imp("Gianluigi Buffon", "G. Buffon", "Goalkeeper • ITA", "Retired from Italy in 2018", "Gianluigi Buffon retired from international football in 2018."),
            imp("Mario Balotelli", "Balotelli", "Striker • ITA", "Not in Euro 2020 squad", "Mario Balotelli was not part of Italy's Euro 2020 squad."),
            imp("Federico Dimarco", "F. Dimarco", "Defender • ITA", "Italy debut in 2022", "Federico Dimarco made his senior Italy debut in 2022, after Euro 2020.")
        )
    ),
    ConnectionGroup(
        groupId = "scored_world_cup_hat_trick",
        connectionTitle = "Scored a FIFA World Cup hat-trick",
        trioTag = "WC Hat-Trick",
        clue = "Think of players who netted three goals in a single World Cup match.",
        trioVerb = "all scored a hat-trick in a FIFA World Cup match",
        members = listOf(
            m("Kylian Mbappé", "K. Mbappé", "Forward • FRA"),
            m("Cristiano Ronaldo", "C. Ronaldo", "Forward • POR"),
            m("Harry Kane", "H. Kane", "Striker • ENG"),
            m("Thomas Müller", "T. Müller", "Forward • GER"),
            m("Gabriel Batistuta", "Batistuta", "Striker • ARG"),
            m("Miroslav Klose", "M. Klose", "Striker • GER")
        ),
        impostors = listOf(
            imp("Lionel Messi", "L. Messi", "Forward • ARG", "Max 2 goals in a WC match", "Lionel Messi has never scored a hat-trick in a single World Cup match."),
            imp("Neymar", "Neymar", "Forward • BRA", "No World Cup hat-trick", "Neymar has never scored a hat-trick in a World Cup match."),
            imp("Ronaldo Nazário", "Ronaldo", "Striker • BRA", "15 WC goals • No hat-trick", "Ronaldo Nazário scored 15 World Cup goals but never a hat-trick in one game."),
            imp("Zinedine Zidane", "Z. Zidane", "Midfielder • FRA", "Max 2 goals in a WC match", "Zinedine Zidane scored twice in the 1998 final but never a World Cup hat-trick.")
        )
    )
)

private fun computeCandidateInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "QB"
    }
}

private fun CandidateSpec.toCandidate(isImpostor: Boolean): ImpostorCandidate =
    ImpostorCandidate(
        name = name,
        shortName = shortName,
        initials = computeCandidateInitials(name),
        subtitle = subtitle,
        isImpostor = isImpostor
    )

/**
 * Generates 10 verified distinct cases per connection group (43 groups × 10 = 430 verified cases).
 */
private fun buildAllCases(random: Random): List<ImpostorQuestion> {
    val allCases = ArrayList<ImpostorQuestion>(connectionGroups.size * 10)

    connectionGroups.forEach { group ->
        // Enumerate all valid 3-member combinations from this group
        val trios = mutableListOf<List<CandidateSpec>>()
        val mList = group.members
        for (i in 0 until mList.size) {
            for (j in i + 1 until mList.size) {
                for (k in j + 1 until mList.size) {
                    trios.add(listOf(mList[i], mList[j], mList[k]))
                }
            }
        }

        // Take 10 distinct (trio, impostor) pairings so each group contributes exactly 10 cases
        for (caseIndex in 0 until 10) {
            val trio = trios[caseIndex % trios.size]
            val impSpec = group.impostors[caseIndex % group.impostors.size]

            val trioNames = "${trio[0].shortName}, ${trio[1].shortName}, and ${trio[2].shortName}"
            val explanation = "$trioNames ${group.trioVerb}. ${impSpec.impostorReason}"

            val candidates = (trio.map { it.toCandidate(isImpostor = false) } +
                impSpec.toCandidate(isImpostor = true)).shuffled(random)

            allCases.add(
                ImpostorQuestion(
                    id = "${group.groupId}_$caseIndex",
                    groupId = group.groupId,
                    clue = group.clue,
                    connectionTitle = group.connectionTitle,
                    trioTag = group.trioTag,
                    impostorTagline = impSpec.impostorTagline,
                    explanation = explanation,
                    candidates = candidates
                )
            )
        }
    }

    return allCases
}

/**
 * Builds all 430 verified Who's the Impostor cases with freshly shuffled 2x2 candidate grids.
 */
fun generateImpostorQuestions(
    random: Random = Random(System.nanoTime())
): List<ImpostorQuestion> = buildAllCases(random)

/**
 * Selects [count] random Impostor questions from the 43-group (430-case) pool,
 * dynamically picking a random trio and random impostor per group and shuffling
 * the 2x2 grid so every round has randomized questions, options, and order.
 */
fun generateImpostorRound(
    count: Int = 10,
    random: Random = Random(System.nanoTime())
): List<ImpostorQuestion> =
    connectionGroups
        .shuffled(random)
        .take(count)
        .map { group ->
            val trio = group.members.shuffled(random).take(3)
            val impSpec = group.impostors.random(random)
            val trioNames = "${trio[0].shortName}, ${trio[1].shortName}, and ${trio[2].shortName}"
            val explanation = "$trioNames ${group.trioVerb}. ${impSpec.impostorReason}"
            val candidates = (trio.map { it.toCandidate(isImpostor = false) } +
                impSpec.toCandidate(isImpostor = true)).shuffled(random)

            ImpostorQuestion(
                id = "${group.groupId}_${random.nextInt(100_000)}",
                groupId = group.groupId,
                clue = group.clue,
                connectionTitle = group.connectionTitle,
                trioTag = group.trioTag,
                impostorTagline = impSpec.impostorTagline,
                explanation = explanation,
                candidates = candidates
            )
        }

val impostorQuestions: List<ImpostorQuestion>
    get() = generateImpostorQuestions()
