package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.random.Random

class CareerRepository(context: Context) {

    private val saveFile = File(context.filesDir, "football_manager_career_v1.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun loadOrCreateCareer(): CareerSave = withContext(Dispatchers.IO) {
        if (saveFile.exists()) {
            try {
                val raw = saveFile.readText()
                return@withContext json.decodeFromString<CareerSave>(raw)
            } catch (_: Exception) {
                // Corrupted or legacy save — start fresh
            }
        }
        val fresh = LeagueSeed.createNewCareer()
        persist(fresh)
        fresh
    }

    suspend fun saveCareer(save: CareerSave) = withContext(Dispatchers.IO) {
        persist(save)
    }

    private fun persist(save: CareerSave) {
        saveFile.writeText(json.encodeToString(save))
    }

    fun applyMatchweekResults(save: CareerSave, finishedMatch: LiveMatchState): CareerSave {
        val mw = finishedMatch.matchweek
        val updatedFixtures = save.fixtures.toMutableList()
        val updatedClubs = save.clubs.toMutableList()
        val clubMap = updatedClubs.associateBy { it.id }.toMutableMap()

        // Apply user's live match fixture
        val userFixtureIdx = updatedFixtures.indexOfFirst { it.id == finishedMatch.fixtureId }
        if (userFixtureIdx >= 0) {
            val playedUserFixture = updatedFixtures[userFixtureIdx].copy(
                homeGoals = finishedMatch.homeGoals,
                awayGoals = finishedMatch.awayGoals,
                played = true,
                goals = finishedMatch.goals
            )
            updatedFixtures[userFixtureIdx] = playedUserFixture
            applyFixtureToClubs(playedUserFixture, clubMap, finishedMatch.yellowCardPlayerIds)
        }

        // Apply prize money to user club & deduct wages lightly? Keep prize bonus exciting!
        val userClubAfter = clubMap[save.userClubId]!!
        clubMap[save.userClubId] = userClubAfter.copy(
            budgetM = ((userClubAfter.budgetM + finishedMatch.matchPrizeM) * 10).toInt() / 10.0
        )

        // Simulate all other unplayed fixtures in the same matchweek
        val rng = Random.Default
        updatedFixtures.forEachIndexed { idx, fixture ->
            if (fixture.matchweek == mw && !fixture.played && fixture.id != finishedMatch.fixtureId) {
                val simmed = MatchEngine.simulateQuickFixture(fixture, clubMap.values.toList(), rng)
                updatedFixtures[idx] = simmed
                applyFixtureToClubs(simmed, clubMap, emptySet())
            }
        }

        // Passive recovery for non-starting players + slight stamina drain for starters
        clubMap.keys.forEach { cid ->
            val club = clubMap[cid]!!
            val starterSet = club.startingIds.toSet()
            val drain = (6 * club.tactics.mentality.staminaDrain).toInt()
            val adjustedPlayers = club.players.map { p ->
                val newStamina = if (p.id in starterSet) {
                    (p.stamina - drain).coerceIn(52, 100)
                } else {
                    (p.stamina + 9).coerceIn(60, 100)
                }
                val newInj = (p.injuredWeeks - 1).coerceAtLeast(0)
                p.copy(stamina = newStamina, injuredWeeks = newInj)
            }
            clubMap[cid] = club.copy(players = adjustedPlayers)
        }

        val finalClubs = save.clubs.map { clubMap[it.id]!! }
        val userWon = if (finishedMatch.isUserHome) finishedMatch.homeGoals > finishedMatch.awayGoals else finishedMatch.awayGoals > finishedMatch.homeGoals
        val isDraw = finishedMatch.homeGoals == finishedMatch.awayGoals
        val oppClub = if (finishedMatch.isUserHome) finishedMatch.awayClub else finishedMatch.homeClub
        val resultWord = when {
            userWon -> "Victory"
            isDraw -> "Draw"
            else -> "Defeat"
        }

        val newNews = listOf(
            NewsItem(
                id = "news_mw${mw}_${System.currentTimeMillis()}",
                matchweek = mw,
                category = "MATCH",
                title = "MW$mw $resultWord: ${finishedMatch.homeClub.code} ${finishedMatch.homeGoals}-${finishedMatch.awayGoals} ${finishedMatch.awayClub.code}",
                body = "MOTM: ${finishedMatch.manOfMatch}. Club earned ${formatMoney(finishedMatch.matchPrizeM)} matchday bonus against ${oppClub.shortName}."
            )
        ) + save.news

        val nextMw = mw + 1
        val seasonDone = updatedFixtures.all { it.played }
        val newTrophies = if (seasonDone) {
            val standings = finalClubs.sortedWith(
                compareByDescending<Club> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
            )
            val rank = standings.indexOfFirst { it.id == save.userClubId } + 1
            val userC = standings.first { it.id == save.userClubId }
            val topScorer = finalClubs.flatMap { it.players }.maxByOrNull { it.goals }
            save.trophies + SeasonTrophy(
                season = save.season,
                clubName = userC.name,
                finishRank = rank,
                points = userC.points,
                topScorer = topScorer?.name ?: "—",
                topScorerGoals = topScorer?.goals ?: 0
            )
        } else save.trophies

        return save.copy(
            currentMatchweek = nextMw.coerceAtMost(save.totalMatchweeks),
            trainingUsedThisWeek = false,
            clubs = finalClubs,
            fixtures = updatedFixtures,
            news = newNews.take(20),
            trophies = newTrophies,
            seasonCompleted = seasonDone
        )
    }

    private fun applyFixtureToClubs(
        fixture: Fixture,
        clubMap: MutableMap<String, Club>,
        yellowIds: Set<String>
    ) {
        val hg = fixture.homeGoals ?: return
        val ag = fixture.awayGoals ?: return
        val home = clubMap[fixture.homeClubId] ?: return
        val away = clubMap[fixture.awayClubId] ?: return

        val homeGoalsByName = fixture.goals.filter { it.clubId == home.id }.groupingBy { it.scorerName }.eachCount()
        val homeAssistsByName = fixture.goals.filter { it.clubId == home.id }.mapNotNull { it.assisterName }.groupingBy { it }.eachCount()
        val awayGoalsByName = fixture.goals.filter { it.clubId == away.id }.groupingBy { it.scorerName }.eachCount()
        val awayAssistsByName = fixture.goals.filter { it.clubId == away.id }.mapNotNull { it.assisterName }.groupingBy { it }.eachCount()

        fun updateClub(c: Club, gf: Int, ga: Int, gMap: Map<String, Int>, aMap: Map<String, Int>): Club {
            val w = if (gf > ga) 1 else 0
            val d = if (gf == ga) 1 else 0
            val l = if (gf < ga) 1 else 0
            val resChar = when {
                w == 1 -> "W"
                d == 1 -> "D"
                else -> "L"
            }
            val moraleDelta = when {
                w == 1 -> 4
                d == 1 -> 0
                else -> -4
            }
            val starters = c.startingIds.toSet()
            val updatedPlayers = c.players.map { p ->
                val playedNow = if (p.id in starters) 1 else 0
                val yc = if (p.id in yellowIds) 1 else 0
                p.copy(
                    goals = p.goals + (gMap[p.name] ?: 0),
                    assists = p.assists + (aMap[p.name] ?: 0),
                    yellowCards = p.yellowCards + yc,
                    matchesPlayed = p.matchesPlayed + playedNow,
                    morale = (p.morale + moraleDelta).coerceIn(40, 100)
                )
            }
            return c.copy(
                played = c.played + 1,
                won = c.won + w,
                drawn = c.drawn + d,
                lost = c.lost + l,
                goalsFor = c.goalsFor + gf,
                goalsAgainst = c.goalsAgainst + ga,
                points = c.points + w * 3 + d,
                formHistory = (c.formHistory + resChar).takeLast(5),
                players = updatedPlayers
            )
        }

        clubMap[home.id] = updateClub(home, hg, ag, homeGoalsByName, homeAssistsByName)
        clubMap[away.id] = updateClub(away, ag, hg, awayGoalsByName, awayAssistsByName)
    }

    fun startNextSeason(save: CareerSave): CareerSave {
        val standings = save.sortedStandings
        val userRank = standings.indexOfFirst { it.id == save.userClubId } + 1
        val prizeMoney = when (userRank) {
            1 -> 38.0
            2 -> 28.0
            3 -> 22.0
            4 -> 16.0
            else -> 12.0
        }

        val agedClubs = save.clubs.map { club ->
            val bonus = if (club.id == save.userClubId) prizeMoney else 14.0
            val nextPlayers = club.players.map { p ->
                val nextAge = p.age + 1
                val ovrDelta = when {
                    nextAge <= 22 -> Random.nextInt(1, 3)
                    nextAge <= 27 -> Random.nextInt(0, 2)
                    nextAge >= 31 -> Random.nextInt(-2, 0)
                    else -> 0
                }
                val newOvr = (p.overall + ovrDelta).coerceIn(66, 95)
                p.copy(
                    age = nextAge,
                    overall = newOvr,
                    pace = (p.pace + ovrDelta).coerceIn(45, 97),
                    shooting = (p.shooting + ovrDelta).coerceIn(45, 97),
                    passing = (p.passing + ovrDelta).coerceIn(45, 97),
                    defending = (p.defending + ovrDelta).coerceIn(45, 97),
                    physical = (p.physical + ovrDelta).coerceIn(45, 97),
                    stamina = 96,
                    morale = 84,
                    goals = 0,
                    assists = 0,
                    yellowCards = 0,
                    matchesPlayed = 0,
                    injuredWeeks = 0
                )
            }
            club.copy(
                budgetM = ((club.budgetM + bonus) * 10).toInt() / 10.0,
                players = nextPlayers,
                played = 0,
                won = 0,
                drawn = 0,
                lost = 0,
                goalsFor = 0,
                goalsAgainst = 0,
                points = 0,
                formHistory = emptyList()
            )
        }

        val newSeason = save.season + 1
        val newFixtures = LeagueSeed.generateDoubleRoundRobin(agedClubs.map { it.id }, newSeason)
        val newNews = listOf(
            NewsItem(
                id = "news_s${newSeason}_start",
                matchweek = 1,
                category = "CLUB",
                title = "Season $newSeason Underway",
                body = "Board awarded ${formatMoney(prizeMoney)} after finishing #$userRank last season."
            )
        ) + save.news

        return save.copy(
            season = newSeason,
            currentMatchweek = 1,
            trainingUsedThisWeek = false,
            clubs = agedClubs,
            fixtures = newFixtures,
            news = newNews.take(20),
            seasonCompleted = false
        )
    }

    fun swapStartingPlayer(club: Club, outgoingId: String, incomingId: String): Club {
        val nextIds = club.startingIds.toMutableList()
        val idx = nextIds.indexOf(outgoingId)
        if (idx >= 0 && incomingId !in nextIds) {
            nextIds[idx] = incomingId
        }
        return club.copy(startingIds = nextIds)
    }

    fun updateTactics(club: Club, tactics: Tactics): Club {
        val newIds = if (tactics.formation != club.tactics.formation) {
            LeagueSeed.selectBestStartingIds(club.players, tactics.formation)
        } else club.startingIds
        return club.copy(tactics = tactics, startingIds = newIds)
    }

    fun buyPlayer(save: CareerSave, player: Player): Result<CareerSave> {
        val club = save.userClub
        if (club.budgetM < player.valueM) {
            return Result.failure(IllegalStateException("Insufficient budget for ${player.name}"))
        }
        val updatedClub = club.copy(
            budgetM = ((club.budgetM - player.valueM) * 10).toInt() / 10.0,
            players = club.players + player.copy(morale = 90, stamina = 96)
        )
        val updatedMarket = save.transferMarket.filterNot { it.id == player.id }
        val news = listOf(
            NewsItem(
                id = "news_buy_${player.id}_${System.currentTimeMillis()}",
                matchweek = save.currentMatchweek,
                category = "TRANSFER",
                title = "Signed ${player.name} (${player.overall} OVR)",
                body = "${club.shortName} completed a ${formatMoney(player.valueM)} deal for the ${player.age}-year-old ${player.position.label}."
            )
        ) + save.news

        return Result.success(
            save.copy(
                clubs = save.clubs.map { if (it.id == club.id) updatedClub else it },
                transferMarket = updatedMarket,
                news = news.take(20)
            )
        )
    }

    fun sellPlayer(save: CareerSave, player: Player): Result<CareerSave> {
        val club = save.userClub
        if (club.players.size <= 14) {
            return Result.failure(IllegalStateException("Squad must keep at least 14 players"))
        }
        val saleValue = ((player.valueM * 0.92) * 10).toInt() / 10.0
        val remaining = club.players.filterNot { it.id == player.id }
        val nextStarting = if (player.id in club.startingIds) {
            val replacement = remaining.filter { it.id !in club.startingIds }
                .maxByOrNull { (if (it.position == player.position) 12 else 0) + it.overall }
            club.startingIds.map { if (it == player.id && replacement != null) replacement.id else it }
        } else club.startingIds

        val updatedClub = club.copy(
            budgetM = ((club.budgetM + saleValue) * 10).toInt() / 10.0,
            players = remaining,
            startingIds = nextStarting
        )
        val news = listOf(
            NewsItem(
                id = "news_sell_${player.id}_${System.currentTimeMillis()}",
                matchweek = save.currentMatchweek,
                category = "TRANSFER",
                title = "Sold ${player.name} for ${formatMoney(saleValue)}",
                body = "Transfer funds added to ${club.shortName}'s budget."
            )
        ) + save.news

        return Result.success(
            save.copy(
                clubs = save.clubs.map { if (it.id == club.id) updatedClub else it },
                transferMarket = (listOf(player.copy(goals = 0, assists = 0, matchesPlayed = 0)) + save.transferMarket)
                    .sortedByDescending { it.overall },
                news = news.take(20)
            )
        )
    }

    fun runTrainingSession(save: CareerSave, focus: TrainingFocus): Result<CareerSave> {
        val club = save.userClub
        if (save.trainingUsedThisWeek) {
            return Result.failure(IllegalStateException("Already trained this matchweek"))
        }
        if (club.budgetM < focus.costM) {
            return Result.failure(IllegalStateException("Need ${formatMoney(focus.costM)} for this camp"))
        }
        val updatedPlayers = club.players.map { p ->
            when (focus) {
                TrainingFocus.ATTACK -> if (p.position == Position.FWD || p.position == Position.MID) {
                    val s = (p.shooting + 2).coerceAtMost(98)
                    val pa = (p.pace + 1).coerceAtMost(98)
                    val bump = if ((p.shooting % 2 == 0) && p.overall < 95) 1 else 0
                    p.copy(shooting = s, pace = pa, overall = p.overall + bump, stamina = (p.stamina - 4).coerceAtLeast(60))
                } else p
                TrainingFocus.MIDFIELD -> if (p.position == Position.MID || p.position == Position.DEF) {
                    val ps = (p.passing + 2).coerceAtMost(98)
                    val bump = if ((p.passing % 2 == 0) && p.overall < 95) 1 else 0
                    p.copy(passing = ps, overall = p.overall + bump, stamina = (p.stamina - 3).coerceAtLeast(60))
                } else p
                TrainingFocus.DEFENSE -> if (p.position == Position.DEF || p.position == Position.GK) {
                    val d = (p.defending + 2).coerceAtMost(98)
                    val ph = (p.physical + 1).coerceAtMost(98)
                    val bump = if ((p.defending % 2 == 0) && p.overall < 95) 1 else 0
                    p.copy(defending = d, physical = ph, overall = p.overall + bump, stamina = (p.stamina - 4).coerceAtLeast(60))
                } else p
                TrainingFocus.RECOVERY -> p.copy(
                    stamina = (p.stamina + 20).coerceAtMost(100),
                    morale = (p.morale + 8).coerceAtMost(100)
                )
            }
        }
        val updatedClub = club.copy(
            budgetM = ((club.budgetM - focus.costM) * 10).toInt() / 10.0,
            players = updatedPlayers
        )
        val news = listOf(
            NewsItem(
                id = "news_trn_${save.currentMatchweek}_${System.currentTimeMillis()}",
                matchweek = save.currentMatchweek,
                category = "TRAINING",
                title = "${focus.label} Complete",
                body = focus.summary
            )
        ) + save.news

        return Result.success(
            save.copy(
                trainingUsedThisWeek = true,
                clubs = save.clubs.map { if (it.id == club.id) updatedClub else it },
                news = news.take(20)
            )
        )
    }

    fun promoteYouthPlayer(save: CareerSave): Result<CareerSave> {
        val club = save.userClub
        val cost = 2.0
        if (club.budgetM < cost) {
            return Result.failure(IllegalStateException("Need €2.0M to promote a youth prospect"))
        }
        val prospect = LeagueSeed.generateYouthProspect(save.season, club.players.size)
        val updatedClub = club.copy(
            budgetM = ((club.budgetM - cost) * 10).toInt() / 10.0,
            players = club.players + prospect
        )
        val news = listOf(
            NewsItem(
                id = "news_youth_${prospect.id}",
                matchweek = save.currentMatchweek,
                category = "CLUB",
                title = "Academy Graduate: ${prospect.name}",
                body = "${prospect.age}-year-old ${prospect.position.label} (${prospect.overall} OVR) promoted to the senior squad."
            )
        ) + save.news

        return Result.success(
            save.copy(
                clubs = save.clubs.map { if (it.id == club.id) updatedClub else it },
                news = news.take(20)
            )
        )
    }
}
