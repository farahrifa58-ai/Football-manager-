package com.example.data

import kotlin.math.abs
import kotlin.random.Random

object MatchEngine {

    private val chancePhrases = listOf(
        "cuts inside and curls a strike just wide of the far post!",
        "threads a clever through-ball into the box, shot deflected over!",
        "meets the corner cleanly with a towering header—inches high!",
        "bursts down the wing and fires a low cross across the six-yard box!",
        "tries an audacious volley from the edge of the area!"
    )

    private val savePhrases = listOf(
        "forces a brilliant fingertip save at full stretch!",
        "rifles it low toward the corner—parried bravely by the keeper!",
        "goes one-on-one with the keeper, who narrows the angle superbly!",
        "launches a dipping free kick clawed away from the top corner!"
    )

    private val goalPhrases = listOf(
        "coolly slots it past the rushing goalkeeper!",
        "unleashes an unstoppable rocket into the top corner!",
        "arrives late at the back post to bury the cross!",
        "bends a sensational strike off the inside of the post!",
        "finishes off a razor-sharp counter-attack!"
    )

    private fun teamEffectivePower(
        club: Club,
        activeIds: List<String>,
        isHome: Boolean,
        mentalityOverride: Mentality? = null
    ): Triple<Float, Float, Float> {
        val byId = club.players.associateBy { it.id }
        val xi = activeIds.mapNotNull { byId[it] }.ifEmpty { club.startingPlayers }
        val homeBoost = if (isHome) 3.0f else 0.0f
        val mentality = mentalityOverride ?: club.tactics.mentality
        val avgStamina = xi.map { it.stamina }.average().toFloat().coerceIn(50f, 100f)
        val fatiguePenalty = (100f - avgStamina) * 0.14f
        val avgMorale = xi.map { it.morale }.average().toFloat()
        val moraleBonus = (avgMorale - 75f) * 0.08f

        val baseAtk = xi.filter { it.position == Position.FWD || it.position == Position.MID }
            .ifEmpty { xi }
            .map { it.shooting * 0.55 + it.pace * 0.30 + it.passing * 0.15 }
            .average().toFloat()
        val baseMid = xi.filter { it.position == Position.MID }
            .ifEmpty { xi }
            .map { it.passing * 0.60 + it.physical * 0.25 + it.overall * 0.15 }
            .average().toFloat()
        val baseDef = xi.filter { it.position == Position.DEF || it.position == Position.GK }
            .ifEmpty { xi }
            .map { it.defending * 0.55 + it.physical * 0.25 + it.overall * 0.20 }
            .average().toFloat()

        val atk = (baseAtk + homeBoost + moraleBonus - fatiguePenalty) * mentality.attackMod
        val mid = (baseMid + homeBoost * 0.6f + moraleBonus - fatiguePenalty) * club.tactics.pressing.disruptionMod
        val def = (baseDef + homeBoost * 0.8f + moraleBonus - fatiguePenalty) * mentality.defenseMod
        return Triple(atk, mid, def)
    }

    fun startLiveMatch(fixture: Fixture, clubs: List<Club>, userClubId: String): LiveMatchState {
        val home = clubs.first { it.id == fixture.homeClubId }
        val away = clubs.first { it.id == fixture.awayClubId }
        val isUserHome = home.id == userClubId
        val userClub = if (isUserHome) home else away

        return LiveMatchState(
            fixtureId = fixture.id,
            matchweek = fixture.matchweek,
            homeClub = home,
            awayClub = away,
            isUserHome = isUserHome,
            userMentality = userClub.tactics.mentality,
            activeHomeIds = home.startingIds,
            activeAwayIds = away.startingIds,
            events = listOf(
                MatchEvent(
                    minute = 1,
                    type = MatchEventType.KICKOFF,
                    clubId = null,
                    headline = "Kick-off at ${home.stadium}",
                    detail = "${home.shortName} vs ${away.shortName} is underway under the floodlights!"
                )
            )
        )
    }

    fun simulateNextMinute(state: LiveMatchState, rng: Random = Random.Default): LiveMatchState {
        if (state.isFinished) return state
        val nextMin = state.minute + 1
        val homeMentality = if (state.isUserHome) state.userMentality else state.homeClub.tactics.mentality
        val awayMentality = if (!state.isUserHome) state.userMentality else state.awayClub.tactics.mentality

        val (hAtk, hMid, hDef) = teamEffectivePower(state.homeClub, state.activeHomeIds, true, homeMentality)
        val (aAtk, aMid, aDef) = teamEffectivePower(state.awayClub, state.activeAwayIds, false, awayMentality)

        val tempoHome = state.homeClub.tactics.tempo.possessionMod
        val tempoAway = state.awayClub.tactics.tempo.possessionMod
        val targetHomePoss = ((hMid * tempoHome) / (hMid * tempoHome + aMid * tempoAway) * 100f).toInt().coerceIn(30, 70)
        val possDrift = if (targetHomePoss > state.homePossession) 1 else if (targetHomePoss < state.homePossession) -1 else 0
        val newPoss = (state.homePossession + if (rng.nextFloat() < 0.35f) possDrift else 0).coerceIn(28, 72)

        val newEvents = state.events.toMutableList()
        var hGoals = state.homeGoals
        var aGoals = state.awayGoals
        var hShots = state.homeShots
        var aShots = state.awayShots
        var hOnT = state.homeOnTarget
        var aOnT = state.awayOnTarget
        var hXg = state.homeXg
        var aXg = state.awayXg
        val newGoalsList = state.goals.toMutableList()
        val newCards = state.yellowCardPlayerIds.toMutableSet()

        // Animate ball position around midfield / boxes
        var ballX = (0.5f + (rng.nextFloat() - 0.5f) * 0.72f).coerceIn(0.08f, 0.92f)
        var ballY = (0.5f + (rng.nextFloat() - 0.5f) * 0.65f).coerceIn(0.14f, 0.86f)

        if (nextMin == 45) {
            newEvents.add(
                0,
                MatchEvent(45, MatchEventType.HALF_TIME, null, "Half-Time Whistle", "${state.homeClub.shortName} $hGoals – $aGoals ${state.awayClub.shortName}")
            )
        }

        // Action chance per minute
        val shotRate = 0.24f * ((state.homeClub.tactics.tempo.shotRateMod + state.awayClub.tactics.tempo.shotRateMod) / 2f)
        if (nextMin != 45 && nextMin != 90 && rng.nextFloat() < shotRate) {
            val homeAttackShare = (hAtk / (hAtk + aAtk)).coerceIn(0.28f, 0.72f)
            val isHomeAtk = rng.nextFloat() < homeAttackShare
            val atkClub = if (isHomeAtk) state.homeClub else state.awayClub
            val defClub = if (isHomeAtk) state.awayClub else state.homeClub
            val atkIds = if (isHomeAtk) state.activeHomeIds else state.activeAwayIds
            val atkStrength = if (isHomeAtk) hAtk else aAtk
            val defStrength = if (isHomeAtk) aDef else hDef

            val byId = atkClub.players.associateBy { it.id }
            val candidates = atkIds.mapNotNull { byId[it] }
            val scorer = pickScorer(candidates, rng)
            val assister = pickAssister(candidates, scorer.id, rng)

            val xgValue = (0.08f + rng.nextFloat() * 0.22f + (atkStrength - defStrength) * 0.005f).coerceIn(0.05f, 0.48f)
            ballX = if (isHomeAtk) rng.nextFloat() * 0.16f + 0.78f else rng.nextFloat() * 0.16f + 0.06f
            ballY = rng.nextFloat() * 0.36f + 0.32f

            if (isHomeAtk) {
                hShots++
                hXg += xgValue
            } else {
                aShots++
                aXg += xgValue
            }

            val goalProb = (0.14f + (atkStrength - defStrength) * 0.0085f).coerceIn(0.07f, 0.32f)
            val roll = rng.nextFloat()
            when {
                roll < goalProb -> {
                    if (isHomeAtk) {
                        hGoals++
                        hOnT++
                    } else {
                        aGoals++
                        aOnT++
                    }
                    newGoalsList.add(GoalRecord(nextMin, atkClub.id, scorer.name, assister?.name))
                    val assistNote = assister?.let { " (Assist: ${it.shortName})" } ?: ""
                    newEvents.add(
                        0,
                        MatchEvent(
                            minute = nextMin,
                            type = MatchEventType.GOAL,
                            clubId = atkClub.id,
                            headline = "GOAL! ${scorer.shortName} ($hGoals-$aGoals)",
                            detail = "${atkClub.shortName}: ${scorer.name} ${goalPhrases[rng.nextInt(goalPhrases.size)]}$assistNote"
                        )
                    )
                    ballX = if (isHomeAtk) 0.94f else 0.06f
                    ballY = 0.50f
                }
                roll < goalProb + 0.30f -> {
                    if (isHomeAtk) hOnT++ else aOnT++
                    newEvents.add(
                        0,
                        MatchEvent(
                            minute = nextMin,
                            type = MatchEventType.SAVE,
                            clubId = atkClub.id,
                            headline = "Big Save · ${defClub.shortName}",
                            detail = "${scorer.shortName} ${savePhrases[rng.nextInt(savePhrases.size)]}"
                        )
                    )
                }
                roll < goalProb + 0.38f -> {
                    newEvents.add(
                        0,
                        MatchEvent(
                            minute = nextMin,
                            type = MatchEventType.WOODWORK,
                            clubId = atkClub.id,
                            headline = "Off the Bar!",
                            detail = "${scorer.name} rattles the woodwork for ${atkClub.shortName}!"
                        )
                    )
                }
                else -> {
                    newEvents.add(
                        0,
                        MatchEvent(
                            minute = nextMin,
                            type = MatchEventType.CHANCE,
                            clubId = atkClub.id,
                            headline = "${atkClub.shortName} Chance",
                            detail = "${scorer.shortName} ${chancePhrases[rng.nextInt(chancePhrases.size)]}"
                        )
                    )
                }
            }
        } else if (nextMin != 45 && nextMin != 90 && rng.nextFloat() < 0.032f) {
            // Yellow card event
            val isHomeFoul = rng.nextBoolean()
            val foulClub = if (isHomeFoul) state.homeClub else state.awayClub
            val ids = if (isHomeFoul) state.activeHomeIds else state.activeAwayIds
            val candidate = foulClub.players.filter { it.id in ids && it.position != Position.GK }
                .randomOrNull(rng)
            if (candidate != null && newCards.add(candidate.id)) {
                newEvents.add(
                    0,
                    MatchEvent(
                        minute = nextMin,
                        type = MatchEventType.CARD_YELLOW,
                        clubId = foulClub.id,
                        headline = "Yellow Card · ${candidate.shortName}",
                        detail = "Booked for a late tactical challenge by ${foulClub.shortName}."
                    )
                )
            }
        }

        val finished = nextMin >= 90
        var prize = state.matchPrizeM
        var motm = state.manOfMatch
        if (finished) {
            val userGoals = if (state.isUserHome) hGoals else aGoals
            val oppGoals = if (state.isUserHome) aGoals else hGoals
            prize = when {
                userGoals > oppGoals -> 2.8
                userGoals == oppGoals -> 1.1
                else -> 0.4
            }
            val topScorer = newGoalsList.groupBy { it.scorerName }.maxByOrNull { it.value.size }?.key
            motm = topScorer ?: run {
                val winningClub = if (hGoals >= aGoals) state.homeClub else state.awayClub
                winningClub.startingPlayers.maxByOrNull { it.overall }?.name ?: winningClub.shortName
            }
            newEvents.add(
                0,
                MatchEvent(
                    minute = 90,
                    type = MatchEventType.FULL_TIME,
                    clubId = null,
                    headline = "Full Time · ${state.homeClub.code} $hGoals – $aGoals ${state.awayClub.code}",
                    detail = "Man of the Match: $motm"
                )
            )
        }

        return state.copy(
            minute = nextMin,
            homeGoals = hGoals,
            awayGoals = aGoals,
            homeShots = hShots,
            awayShots = aShots,
            homeOnTarget = hOnT,
            awayOnTarget = aOnT,
            homePossession = newPoss,
            homeXg = hXg,
            awayXg = aXg,
            ballX = ballX,
            ballY = ballY,
            events = newEvents.take(45),
            goals = newGoalsList,
            yellowCardPlayerIds = newCards,
            isFinished = finished,
            matchPrizeM = prize,
            manOfMatch = motm
        )
    }

    fun skipToFullTime(state: LiveMatchState, rng: Random = Random.Default): LiveMatchState {
        var current = state
        while (!current.isFinished) {
            current = simulateNextMinute(current, rng)
        }
        return current
    }

    fun simulateQuickFixture(fixture: Fixture, clubs: List<Club>, rng: Random = Random.Default): Fixture {
        val home = clubs.first { it.id == fixture.homeClubId }
        val away = clubs.first { it.id == fixture.awayClubId }
        val (hAtk, _, hDef) = teamEffectivePower(home, home.startingIds, true)
        val (aAtk, _, aDef) = teamEffectivePower(away, away.startingIds, false)

        val hExpected = (1.35f + (hAtk - aDef) * 0.055f).coerceIn(0.45f, 3.2f)
        val aExpected = (1.10f + (aAtk - hDef) * 0.055f).coerceIn(0.35f, 2.9f)

        val hGoals = sampleGoals(hExpected, rng)
        val aGoals = sampleGoals(aExpected, rng)
        val records = mutableListOf<GoalRecord>()

        repeat(hGoals) {
            val s = pickScorer(home.startingPlayers, rng)
            val a = pickAssister(home.startingPlayers, s.id, rng)
            records.add(GoalRecord(rng.nextInt(3, 90), home.id, s.name, a?.name))
        }
        repeat(aGoals) {
            val s = pickScorer(away.startingPlayers, rng)
            val a = pickAssister(away.startingPlayers, s.id, rng)
            records.add(GoalRecord(rng.nextInt(3, 90), away.id, s.name, a?.name))
        }

        return fixture.copy(
            homeGoals = hGoals,
            awayGoals = aGoals,
            played = true,
            goals = records.sortedBy { it.minute }
        )
    }

    private fun sampleGoals(expected: Float, rng: Random): Int {
        var count = 0
        repeat(5) {
            if (rng.nextFloat() < expected / 5.0f) count++
        }
        return count.coerceIn(0, 6)
    }

    private fun pickScorer(players: List<Player>, rng: Random): Player {
        if (players.isEmpty()) error("No players available")
        val weights = players.map { p ->
            when (p.position) {
                Position.FWD -> 42 + (p.shooting - 65).coerceAtLeast(1)
                Position.MID -> 16 + (p.shooting - 65).coerceAtLeast(1) / 2
                Position.DEF -> 4
                Position.GK -> 1
            }
        }
        val total = weights.sum()
        var pick = rng.nextInt(total)
        players.forEachIndexed { idx, p ->
            pick -= weights[idx]
            if (pick < 0) return p
        }
        return players.last()
    }

    private fun pickAssister(players: List<Player>, scorerId: String, rng: Random): Player? {
        if (rng.nextFloat() < 0.24f) return null
        val pool = players.filter { it.id != scorerId && it.position != Position.GK }
        if (pool.isEmpty()) return null
        val weights = pool.map { p ->
            when (p.position) {
                Position.MID -> 36 + (p.passing - 65).coerceAtLeast(1)
                Position.FWD -> 22
                Position.DEF -> 10
                Position.GK -> 1
            }
        }
        val total = weights.sum()
        var pick = rng.nextInt(total)
        pool.forEachIndexed { idx, p ->
            pick -= weights[idx]
            if (pick < 0) return p
        }
        return pool.last()
    }
}
