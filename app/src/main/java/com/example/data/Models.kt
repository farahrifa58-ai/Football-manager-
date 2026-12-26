package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class Position(val label: String) {
    GK("GK"),
    DEF("DEF"),
    MID("MID"),
    FWD("FWD")
}

@Serializable
data class FormationSlot(
    val index: Int,
    val role: String,
    val preferredPosition: Position,
    val x: Float, // 0f (left) .. 1f (right)
    val y: Float  // 0f (opponent goal / top) .. 1f (own goal / bottom)
)

@Serializable
enum class Formation(val displayName: String, val styleHint: String) {
    F433("4-3-3", "Wing Attack"),
    F442("4-4-2", "Classic Balanced"),
    F352("3-5-2", "Midfield Control"),
    F4231("4-2-3-1", "Modern Counter");

    val slots: List<FormationSlot>
        get() = when (this) {
            F433 -> listOf(
                FormationSlot(0, "GK", Position.GK, 0.50f, 0.89f),
                FormationSlot(1, "LB", Position.DEF, 0.14f, 0.69f),
                FormationSlot(2, "CB", Position.DEF, 0.37f, 0.72f),
                FormationSlot(3, "CB", Position.DEF, 0.63f, 0.72f),
                FormationSlot(4, "RB", Position.DEF, 0.86f, 0.69f),
                FormationSlot(5, "CM", Position.MID, 0.27f, 0.49f),
                FormationSlot(6, "CDM", Position.MID, 0.50f, 0.54f),
                FormationSlot(7, "CM", Position.MID, 0.73f, 0.49f),
                FormationSlot(8, "LW", Position.FWD, 0.19f, 0.24f),
                FormationSlot(9, "ST", Position.FWD, 0.50f, 0.17f),
                FormationSlot(10, "RW", Position.FWD, 0.81f, 0.24f)
            )
            F442 -> listOf(
                FormationSlot(0, "GK", Position.GK, 0.50f, 0.89f),
                FormationSlot(1, "LB", Position.DEF, 0.14f, 0.70f),
                FormationSlot(2, "CB", Position.DEF, 0.37f, 0.73f),
                FormationSlot(3, "CB", Position.DEF, 0.63f, 0.73f),
                FormationSlot(4, "RB", Position.DEF, 0.86f, 0.70f),
                FormationSlot(5, "LM", Position.MID, 0.14f, 0.46f),
                FormationSlot(6, "CM", Position.MID, 0.38f, 0.49f),
                FormationSlot(7, "CM", Position.MID, 0.62f, 0.49f),
                FormationSlot(8, "RM", Position.MID, 0.86f, 0.46f),
                FormationSlot(9, "ST", Position.FWD, 0.35f, 0.20f),
                FormationSlot(10, "ST", Position.FWD, 0.65f, 0.20f)
            )
            F352 -> listOf(
                FormationSlot(0, "GK", Position.GK, 0.50f, 0.89f),
                FormationSlot(1, "CB", Position.DEF, 0.26f, 0.72f),
                FormationSlot(2, "CB", Position.DEF, 0.50f, 0.74f),
                FormationSlot(3, "CB", Position.DEF, 0.74f, 0.72f),
                FormationSlot(4, "LWB", Position.MID, 0.12f, 0.49f),
                FormationSlot(5, "CM", Position.MID, 0.32f, 0.52f),
                FormationSlot(6, "CAM", Position.MID, 0.50f, 0.40f),
                FormationSlot(7, "CM", Position.MID, 0.68f, 0.52f),
                FormationSlot(8, "RWB", Position.MID, 0.88f, 0.49f),
                FormationSlot(9, "ST", Position.FWD, 0.35f, 0.20f),
                FormationSlot(10, "ST", Position.FWD, 0.65f, 0.20f)
            )
            F4231 -> listOf(
                FormationSlot(0, "GK", Position.GK, 0.50f, 0.89f),
                FormationSlot(1, "LB", Position.DEF, 0.14f, 0.70f),
                FormationSlot(2, "CB", Position.DEF, 0.37f, 0.73f),
                FormationSlot(3, "CB", Position.DEF, 0.63f, 0.73f),
                FormationSlot(4, "RB", Position.DEF, 0.86f, 0.70f),
                FormationSlot(5, "CDM", Position.MID, 0.36f, 0.55f),
                FormationSlot(6, "CDM", Position.MID, 0.64f, 0.55f),
                FormationSlot(7, "LAM", Position.MID, 0.20f, 0.35f),
                FormationSlot(8, "CAM", Position.MID, 0.50f, 0.34f),
                FormationSlot(9, "RAM", Position.MID, 0.80f, 0.35f),
                FormationSlot(10, "ST", Position.FWD, 0.50f, 0.16f)
            )
        }
}

@Serializable
enum class Mentality(val label: String, val attackMod: Float, val defenseMod: Float, val staminaDrain: Float) {
    DEFENSIVE("Defensive", 0.86f, 1.15f, 0.90f),
    BALANCED("Balanced", 1.00f, 1.00f, 1.00f),
    ATTACKING("Attacking", 1.14f, 0.90f, 1.10f),
    GEGENPRESS("Gegenpress", 1.22f, 0.94f, 1.25f)
}

@Serializable
enum class Tempo(val label: String, val shotRateMod: Float, val possessionMod: Float) {
    SLOW("Possession", 0.92f, 1.10f),
    STANDARD("Standard", 1.00f, 1.00f),
    FAST("Direct", 1.12f, 0.92f)
}

@Serializable
enum class Pressing(val label: String, val disruptionMod: Float, val cardRiskMod: Float) {
    LOW("Low Block", 0.92f, 0.80f),
    MID("Mid Block", 1.00f, 1.00f),
    HIGH("High Press", 1.12f, 1.25f)
}

@Serializable
enum class TrainingFocus(val label: String, val summary: String, val costM: Double) {
    ATTACK("Finishing Drill", "Boosts Shooting & Pace across attackers", 1.5),
    MIDFIELD("Rondo & Vision", "Improves Passing & Tactical Control", 1.5),
    DEFENSE("Defensive Shape", "Sharpens Defending & Physicality", 1.5),
    RECOVERY("Active Recovery", "Restores +20 Stamina & +8 Morale", 1.0)
}

@Serializable
data class Tactics(
    val formation: Formation = Formation.F433,
    val mentality: Mentality = Mentality.BALANCED,
    val tempo: Tempo = Tempo.STANDARD,
    val pressing: Pressing = Pressing.MID
)

@Serializable
data class Player(
    val id: String,
    val name: String,
    val age: Int,
    val nationality: String,
    val position: Position,
    val overall: Int,
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val defending: Int,
    val physical: Int,
    val stamina: Int = 92,
    val morale: Int = 82,
    val valueM: Double,
    val wageK: Int,
    val goals: Int = 0,
    val assists: Int = 0,
    val yellowCards: Int = 0,
    val matchesPlayed: Int = 0,
    val injuredWeeks: Int = 0
) {
    val isAvailable: Boolean get() = injuredWeeks == 0
    val shortName: String
        get() {
            val parts = name.trim().split(" ")
            return if (parts.size >= 2) "${parts.first().first()}. ${parts.last()}" else name
        }
}

@Serializable
data class Club(
    val id: String,
    val name: String,
    val shortName: String,
    val code: String,
    val city: String,
    val stadium: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val patternType: Int = 0, // 0=sash, 1=stripe, 2=halves, 3=chevron
    val budgetM: Double,
    val players: List<Player>,
    val startingIds: List<String>,
    val tactics: Tactics = Tactics(),
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val points: Int = 0,
    val formHistory: List<String> = emptyList() // "W", "D", "L"
) {
    val goalDifference: Int get() = goalsFor - goalsAgainst

    val startingPlayers: List<Player>
        get() {
            val byId = players.associateBy { it.id }
            return startingIds.mapNotNull { byId[it] }
        }

    val benchPlayers: List<Player>
        get() {
            val starterSet = startingIds.toSet()
            return players.filter { it.id !in starterSet }
                .sortedWith(compareBy<Player> { it.position.ordinal }.thenByDescending { it.overall })
        }

    val overallRating: Int
        get() {
            val starters = startingPlayers
            return if (starters.isEmpty()) 70 else starters.map { it.overall }.average().toInt()
        }

    val attackRating: Int
        get() {
            val attackers = startingPlayers.filter { it.position == Position.FWD || it.position == Position.MID }
            return if (attackers.isEmpty()) overallRating else attackers.map { (it.shooting * 0.6 + it.pace * 0.4).toInt() }.average().toInt()
        }

    val midfieldRating: Int
        get() {
            val mids = startingPlayers.filter { it.position == Position.MID }
            return if (mids.isEmpty()) overallRating else mids.map { (it.passing * 0.65 + it.physical * 0.35).toInt() }.average().toInt()
        }

    val defenseRating: Int
        get() {
            val defs = startingPlayers.filter { it.position == Position.DEF || it.position == Position.GK }
            return if (defs.isEmpty()) overallRating else defs.map { (it.defending * 0.65 + it.physical * 0.35).toInt() }.average().toInt()
        }

    val weeklyWagesK: Int get() = players.sumOf { it.wageK }

    val averageMorale: Int
        get() = if (players.isEmpty()) 75 else players.map { it.morale }.average().toInt()
}

@Serializable
data class GoalRecord(
    val minute: Int,
    val clubId: String,
    val scorerName: String,
    val assisterName: String? = null
)

@Serializable
data class Fixture(
    val id: String,
    val matchweek: Int,
    val homeClubId: String,
    val awayClubId: String,
    val homeGoals: Int? = null,
    val awayGoals: Int? = null,
    val played: Boolean = false,
    val goals: List<GoalRecord> = emptyList()
)

@Serializable
enum class MatchEventType {
    KICKOFF, GOAL, CHANCE, SAVE, WOODWORK, CARD_YELLOW, SUB, HALF_TIME, FULL_TIME, TACTICS
}

@Serializable
data class MatchEvent(
    val minute: Int,
    val type: MatchEventType,
    val clubId: String?,
    val headline: String,
    val detail: String
)

@Serializable
data class NewsItem(
    val id: String,
    val matchweek: Int,
    val category: String, // "MATCH", "TRANSFER", "TRAINING", "CLUB"
    val title: String,
    val body: String
)

@Serializable
data class SeasonTrophy(
    val season: Int,
    val clubName: String,
    val finishRank: Int,
    val points: Int,
    val topScorer: String,
    val topScorerGoals: Int
)

@Serializable
data class CareerSave(
    val managerName: String = "Alex Vance",
    val userClubId: String,
    val season: Int = 1,
    val currentMatchweek: Int = 1,
    val trainingUsedThisWeek: Boolean = false,
    val clubs: List<Club>,
    val fixtures: List<Fixture>,
    val transferMarket: List<Player>,
    val news: List<NewsItem>,
    val trophies: List<SeasonTrophy> = emptyList(),
    val seasonCompleted: Boolean = false
) {
    val userClub: Club get() = clubs.first { it.id == userClubId }

    val totalMatchweeks: Int get() = fixtures.maxOfOrNull { it.matchweek } ?: 14

    val sortedStandings: List<Club>
        get() = clubs.sortedWith(
            compareByDescending<Club> { it.points }
                .thenByDescending { it.goalDifference }
                .thenByDescending { it.goalsFor }
                .thenBy { it.name }
        )

    fun leaguePosition(clubId: String): Int {
        return sortedStandings.indexOfFirst { it.id == clubId }.takeIf { it >= 0 }?.plus(1) ?: 1
    }

    val nextUserFixture: Fixture?
        get() = fixtures
            .filter { !it.played && (it.homeClubId == userClubId || it.awayClubId == userClubId) }
            .minByOrNull { it.matchweek }
}

data class LiveMatchState(
    val fixtureId: String,
    val matchweek: Int,
    val homeClub: Club,
    val awayClub: Club,
    val isUserHome: Boolean,
    val minute: Int = 0,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val homeOnTarget: Int = 0,
    val awayOnTarget: Int = 0,
    val homePossession: Int = 50,
    val homeXg: Float = 0f,
    val awayXg: Float = 0f,
    val ballX: Float = 0.5f,
    val ballY: Float = 0.5f,
    val isPaused: Boolean = false,
    val speedMultiplier: Int = 2, // 1, 2, 4
    val isFinished: Boolean = false,
    val userMentality: Mentality = Mentality.BALANCED,
    val subsUsed: Int = 0,
    val activeHomeIds: List<String> = emptyList(),
    val activeAwayIds: List<String> = emptyList(),
    val events: List<MatchEvent> = emptyList(),
    val goals: List<GoalRecord> = emptyList(),
    val yellowCardPlayerIds: Set<String> = emptySet(),
    val matchPrizeM: Double = 0.0,
    val manOfMatch: String = ""
)

data class PlayerLeaderboardRow(
    val playerName: String,
    val clubShort: String,
    val clubCode: String,
    val primaryColorHex: String,
    val goals: Int,
    val assists: Int,
    val matches: Int
)

fun formatMoney(amountM: Double): String {
    return if (amountM >= 100.0) {
        "€${"%.0f".format(amountM)}M"
    } else {
        "€${"%.1f".format(amountM)}M"
    }
}

fun formatWage(wageK: Int): String = "€${wageK}k/w"
