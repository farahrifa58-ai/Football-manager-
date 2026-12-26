package com.example.data

import kotlin.math.roundToInt
import kotlin.random.Random

object LeagueSeed {

    private data class ClubBlueprint(
        val id: String,
        val name: String,
        val shortName: String,
        val code: String,
        val city: String,
        val stadium: String,
        val primaryHex: String,
        val secondaryHex: String,
        val pattern: Int,
        val budgetM: Double,
        val baseOvr: Int,
        val formation: Formation
    )

    private val blueprints = listOf(
        ClubBlueprint("verdant", "Verdant FC", "Verdant", "VFC", "Northhaven", "Emerald Park", "#10B981", "#FBBF24", 0, 58.0, 82, Formation.F433),
        ClubBlueprint("aurora", "Aurora United", "Aurora", "AUR", "Eastport", "Northern Dome", "#38BDF8", "#F8FAFC", 1, 64.0, 84, Formation.F4231),
        ClubBlueprint("sovereign", "Sovereign City", "Sovereign", "SOV", "Westbridge", "Crown Arena", "#F59E0B", "#0F172A", 2, 72.0, 85, Formation.F433),
        ClubBlueprint("crimson", "Crimson Rovers", "Crimson", "CRM", "Redford", "Ironworks Ground", "#EF4444", "#FDE68A", 3, 46.0, 80, Formation.F442),
        ClubBlueprint("coastal", "Coastal Athletic", "Coastal", "COA", "Bayview", "Harbour Stadium", "#06B6D4", "#083344", 0, 40.0, 79, Formation.F352),
        ClubBlueprint("valkyrie", "Valkyrie Albion", "Valkyrie", "VAL", "Highgate", "Summit Park", "#A855F7", "#F3E8FF", 1, 44.0, 80, Formation.F4231),
        ClubBlueprint("meridian", "Meridian Town", "Meridian", "MER", "Southwick", "Compass Field", "#F97316", "#1C1917", 2, 34.0, 77, Formation.F442),
        ClubBlueprint("atlas", "Atlas Rangers", "Atlas", "ATL", "Stonebridge", "Colossus Bowl", "#84CC16", "#14532D", 3, 38.0, 78, Formation.F352)
    )

    private val firstNames = listOf(
        "Lucas", "Mateo", "Julian", "Marco", "Soren", "Tariq", "Kieran", "Diego",
        "Rafael", "Leo", "Dante", "Elias", "Bram", "Hugo", "Nico", "Tomas",
        "Andre", "Samir", "Victor", "Oscar", "Milan", "Luka", "Gabriel", "Owen",
        "Felix", "Yusuf", "Caleb", "Iker", "Noah", "Bruno", "Theo", "Emil",
        "Rohan", "Arjun", "Kenji", "Santi", "Liam", "Declan", "Enzo", "Pablo"
    )

    private val lastNames = listOf(
        "Silva", "Moretti", "Vargas", "Lindqvist", "Bauer", "Haddad", "Navarro", "Kovacs",
        "Mendes", "Berg", "Almeida", "Costa", "Sterling", "Reyes", "Sato", "Diallo",
        "Novak", "Ferreira", "Jensen", "Ortega", "Romero", "Keller", "Mercer", "Vidal",
        "Serrano", "Bianchi", "Duran", "Houghton", "Okafor", "Petrov", "Torres", "Mora",
        "Lind", "Kante", "Alvarez", "Santoro", "Becker", "Gomez", "Benoit", "Caldwell"
    )

    private val nationalities = listOf(
        "ESP", "BRA", "ENG", "FRA", "GER", "NED", "POR", "ARG", "ITA", "BEL", "JPN", "NGA", "CRO", "SWE"
    )

    fun createNewCareer(
        userClubId: String = "verdant",
        managerName: String = "Alex Vance",
        seed: Long = System.currentTimeMillis()
    ): CareerSave {
        val rng = Random(seed)
        val usedNames = mutableSetOf<String>()

        fun nextUniqueName(): String {
            repeat(200) {
                val n = "${firstNames[rng.nextInt(firstNames.size)]} ${lastNames[rng.nextInt(lastNames.size)]}"
                if (usedNames.add(n)) return n
            }
            return "Player ${usedNames.size + 1}"
        }

        fun generatePlayer(id: String, pos: Position, targetOvr: Int, isWonderkid: Boolean = false): Player {
            val ovr = (targetOvr + rng.nextInt(-3, 4)).coerceIn(66, 93)
            val age = if (isWonderkid) rng.nextInt(18, 22) else rng.nextInt(20, 32)
            fun stat(bias: Int) = (ovr + bias + rng.nextInt(-4, 5)).coerceIn(45, 96)

            val pace = when (pos) {
                Position.FWD -> stat(4)
                Position.MID -> stat(1)
                Position.DEF -> stat(-1)
                Position.GK -> stat(-18)
            }
            val shooting = when (pos) {
                Position.FWD -> stat(5)
                Position.MID -> stat(-1)
                Position.DEF -> stat(-16)
                Position.GK -> stat(-30)
            }
            val passing = when (pos) {
                Position.MID -> stat(5)
                Position.FWD -> stat(-1)
                Position.DEF -> stat(-4)
                Position.GK -> stat(-12)
            }
            val defending = when (pos) {
                Position.DEF -> stat(5)
                Position.GK -> stat(4)
                Position.MID -> stat(-4)
                Position.FWD -> stat(-24)
            }
            val physical = when (pos) {
                Position.DEF -> stat(4)
                Position.GK -> stat(2)
                Position.FWD -> stat(1)
                Position.MID -> stat(-1)
            }

            val ageFactor = when {
                age <= 22 -> 1.32
                age <= 26 -> 1.15
                age <= 29 -> 0.96
                else -> 0.72
            }
            val baseVal = ((ovr - 58).coerceAtLeast(4) * (ovr - 58).coerceAtLeast(4)) / 18.0
            val valueM = (baseVal * ageFactor * (0.9 + rng.nextDouble(0.25))).coerceIn(2.0, 95.0)
            val wageK = (ovr * 1.45 - 62 + rng.nextInt(-8, 12)).roundToInt().coerceIn(18, 240)

            return Player(
                id = id,
                name = nextUniqueName(),
                age = age,
                nationality = nationalities[rng.nextInt(nationalities.size)],
                position = pos,
                overall = ovr,
                pace = pace,
                shooting = shooting,
                passing = passing,
                defending = defending,
                physical = physical,
                stamina = rng.nextInt(86, 100),
                morale = rng.nextInt(76, 94),
                valueM = (valueM * 10).roundToInt() / 10.0,
                wageK = wageK
            )
        }

        val clubs = blueprints.map { bp ->
            val roster = buildList {
                // 2 GK, 5 DEF, 5 MID, 4 FWD = 16 players per club
                add(generatePlayer("${bp.id}_gk1", Position.GK, bp.baseOvr))
                add(generatePlayer("${bp.id}_gk2", Position.GK, bp.baseOvr - 6))
                repeat(4) { add(generatePlayer("${bp.id}_def$it", Position.DEF, bp.baseOvr + if (it < 2) 1 else -1)) }
                add(generatePlayer("${bp.id}_def4", Position.DEF, bp.baseOvr - 5))
                repeat(4) { add(generatePlayer("${bp.id}_mid$it", Position.MID, bp.baseOvr + if (it < 2) 1 else -1)) }
                add(generatePlayer("${bp.id}_mid4", Position.MID, bp.baseOvr - 5, isWonderkid = true))
                repeat(3) { add(generatePlayer("${bp.id}_fwd$it", Position.FWD, bp.baseOvr + if (it == 0) 2 else 0)) }
                add(generatePlayer("${bp.id}_fwd3", Position.FWD, bp.baseOvr - 4, isWonderkid = true))
            }

            val startingIds = selectBestStartingIds(roster, bp.formation)
            Club(
                id = bp.id,
                name = bp.name,
                shortName = bp.shortName,
                code = bp.code,
                city = bp.city,
                stadium = bp.stadium,
                primaryColorHex = bp.primaryHex,
                secondaryColorHex = bp.secondaryHex,
                patternType = bp.pattern,
                budgetM = bp.budgetM,
                players = roster,
                startingIds = startingIds,
                tactics = Tactics(formation = bp.formation)
            )
        }

        // 28 transfer targets across all positions & price tiers
        val market = buildList {
            val positions = listOf(
                Position.GK, Position.GK, Position.GK, Position.GK,
                Position.DEF, Position.DEF, Position.DEF, Position.DEF, Position.DEF, Position.DEF, Position.DEF, Position.DEF,
                Position.MID, Position.MID, Position.MID, Position.MID, Position.MID, Position.MID, Position.MID, Position.MID,
                Position.FWD, Position.FWD, Position.FWD, Position.FWD, Position.FWD, Position.FWD, Position.FWD, Position.FWD
            )
            positions.forEachIndexed { idx, pos ->
                val tier = when (idx % 4) {
                    0 -> 86 // Marquee star
                    1 -> 81 // First-team starter
                    2 -> 77 // Squad rotation
                    else -> 74 // Wonderkid prospect
                }
                add(generatePlayer("mkt_$idx", pos, tier, isWonderkid = idx % 4 == 3))
            }
        }.sortedByDescending { it.overall }

        val fixtures = generateDoubleRoundRobin(clubs.map { it.id }, season = 1)
        val userClub = clubs.first { it.id == userClubId }

        val openingNews = listOf(
            NewsItem(
                id = "news_0",
                matchweek = 1,
                category = "CLUB",
                title = "Welcome to ${userClub.stadium}",
                body = "The board expects a bold title push this season. You have ${formatMoney(userClub.budgetM)} in transfer funds."
            ),
            NewsItem(
                id = "news_1",
                matchweek = 1,
                category = "TRANSFER",
                title = "Transfer Window Open",
                body = "${market.size} scouted targets are ready to negotiate in the Market tab."
            )
        )

        return CareerSave(
            managerName = managerName,
            userClubId = userClubId,
            season = 1,
            currentMatchweek = 1,
            clubs = clubs,
            fixtures = fixtures,
            transferMarket = market,
            news = openingNews
        )
    }

    fun selectBestStartingIds(players: List<Player>, formation: Formation): List<String> {
        val chosen = mutableListOf<String>()
        val used = mutableSetOf<String>()
        val available = players.filter { it.isAvailable }.ifEmpty { players }

        formation.slots.forEach { slot ->
            val bestFit = available
                .filter { it.id !in used }
                .maxByOrNull { player ->
                    val fitBonus = if (player.position == slot.preferredPosition) 12 else -10
                    player.overall + fitBonus + (player.stamina * 0.08).toInt()
                }
            if (bestFit != null) {
                chosen.add(bestFit.id)
                used.add(bestFit.id)
            }
        }
        // Fallback fill if fewer than 11
        if (chosen.size < 11) {
            players.filter { it.id !in used }.take(11 - chosen.size).forEach { chosen.add(it.id) }
        }
        return chosen
    }

    fun generateDoubleRoundRobin(clubIds: List<String>, season: Int): List<Fixture> {
        val n = clubIds.size
        val list = clubIds.toMutableList()
        val fixtures = mutableListOf<Fixture>()
        var fid = 0

        // First half: n-1 rounds
        for (round in 0 until n - 1) {
            val mw = round + 1
            for (i in 0 until n / 2) {
                val home = if (i == 0 && round % 2 == 1) list[n - 1 - i] else list[i]
                val away = if (i == 0 && round % 2 == 1) list[i] else list[n - 1 - i]
                fixtures.add(Fixture("s${season}_mw${mw}_${fid++}", mw, home, away))
            }
            // Rotate all except index 0
            val last = list.removeAt(list.lastIndex)
            list.add(1, last)
        }

        // Second half: mirrored home/away
        val firstHalfCount = fixtures.size
        for (idx in 0 until firstHalfCount) {
            val f = fixtures[idx]
            val mw = f.matchweek + (n - 1)
            fixtures.add(Fixture("s${season}_mw${mw}_${fid++}", mw, f.awayClubId, f.homeClubId))
        }
        return fixtures
    }

    fun generateYouthProspect(season: Int, index: Int, seed: Long = System.nanoTime()): Player {
        val rng = Random(seed)
        val pos = Position.entries[rng.nextInt(Position.entries.size)]
        val ovr = rng.nextInt(69, 76)
        val name = "${firstNames[rng.nextInt(firstNames.size)]} ${lastNames[rng.nextInt(lastNames.size)]}"
        return Player(
            id = "youth_${season}_${index}_${rng.nextInt(1000)}",
            name = name,
            age = rng.nextInt(17, 19),
            nationality = nationalities[rng.nextInt(nationalities.size)],
            position = pos,
            overall = ovr,
            pace = (ovr + rng.nextInt(0, 8)).coerceIn(55, 92),
            shooting = (ovr + rng.nextInt(-5, 6)).coerceIn(45, 90),
            passing = (ovr + rng.nextInt(-4, 7)).coerceIn(50, 90),
            defending = (ovr + rng.nextInt(-6, 6)).coerceIn(40, 88),
            physical = (ovr + rng.nextInt(-5, 4)).coerceIn(50, 88),
            stamina = 98,
            morale = 90,
            valueM = (rng.nextInt(35, 75) / 10.0),
            wageK = rng.nextInt(14, 24)
        )
    }

    val presetClubOptions: List<Triple<String, String, String>>
        get() = blueprints.map { Triple(it.id, it.name, "${it.city} · ${formatMoney(it.budgetM)} budget · ${it.baseOvr} OVR") }
}
