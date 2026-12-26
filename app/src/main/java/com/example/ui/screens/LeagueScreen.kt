package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CareerSave
import com.example.data.Club
import com.example.data.Fixture
import com.example.data.PlayerLeaderboardRow
import com.example.ui.components.ClubCrest
import com.example.ui.components.ClubCrestRaw
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LeagueScreen(
    career: CareerSave,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Table, 1=Fixtures, 2=Scorers
    var viewedWeek by remember(career.currentMatchweek) { mutableIntStateOf(career.currentMatchweek) }
    val standings = remember(career.clubs) { career.sortedStandings }
    val clubById = remember(career.clubs) { career.clubs.associateBy { it.id } }

    val scorers = remember(career.clubs) {
        career.clubs.flatMap { club ->
            club.players
                .filter { it.goals > 0 || it.assists > 0 }
                .map { p ->
                    PlayerLeaderboardRow(
                        playerName = p.name,
                        clubShort = club.shortName,
                        clubCode = club.code,
                        primaryColorHex = club.primaryColorHex,
                        goals = p.goals,
                        assists = p.assists,
                        matches = p.matchesPlayed
                    )
                }
        }.sortedWith(compareByDescending<PlayerLeaderboardRow> { it.goals }.thenByDescending { it.assists })
            .take(20)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("Premier Division", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Text("Season ${career.season} · Matchweek ${career.currentMatchweek} of ${career.totalMatchweeks}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Table", "Fixtures", "Scorers").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, 3),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = FloodlightEmerald,
                            activeContentColor = PitchObsidian,
                            inactiveContainerColor = MaterialTheme.colorScheme.surface,
                            inactiveContentColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("league_tab_$idx")
                    ) {
                        Text(label, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                // Table header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp))
                                    Text("CLUB", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                                    Text("MP", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                                    Text("W", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                                    Text("D", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                                    Text("L", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                                    Text("GD", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(34.dp), textAlign = TextAlign.Center)
                                    Text("PTS", style = MaterialTheme.typography.labelSmall, color = FloodlightEmerald, modifier = Modifier.width(36.dp), textAlign = TextAlign.End)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                standings.forEachIndexed { idx, club ->
                                    StandingsRow(rank = idx + 1, club = club, isUser = club.id == career.userClubId)
                                    if (idx < standings.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }

                    // Legend
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            LegendDot("Champion", ChampionshipGold)
                            LegendDot("European Spot", FloodlightEmerald)
                            LegendDot("Danger Zone", AlertCrimson)
                        }
                    }

                    if (career.trophies.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text("Club Honours", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        }
                        items(career.trophies.reversed(), key = { "tr_${it.season}" }) { tr ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionshipGold)
                                    Column {
                                        Text("Season ${tr.season} · #${tr.finishRank} (${tr.points} pts)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("Top Scorer: ${tr.topScorer} (${tr.topScorerGoals}G)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val weekFixtures = career.fixtures.filter { it.matchweek == viewedWeek }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { if (viewedWeek > 1) viewedWeek-- },
                                    enabled = viewedWeek > 1,
                                    modifier = Modifier.testTag("fixtures_prev_week")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.cd_prev_week))
                                }
                                Text(
                                    "Matchweek $viewedWeek",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = if (viewedWeek == career.currentMatchweek) FloodlightEmerald else TextPrimary
                                )
                                IconButton(
                                    onClick = { if (viewedWeek < career.totalMatchweeks) viewedWeek++ },
                                    enabled = viewedWeek < career.totalMatchweeks,
                                    modifier = Modifier.testTag("fixtures_next_week")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.cd_next_week))
                                }
                            }
                        }
                    }

                    items(weekFixtures, key = { it.id }) { fixture ->
                        val home = clubById[fixture.homeClubId] ?: return@items
                        val away = clubById[fixture.awayClubId] ?: return@items
                        FixtureCard(fixture, home, away, isUserMatch = home.id == career.userClubId || away.id == career.userClubId)
                    }
                }
            }

            else -> {
                if (scorers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionshipGold.copy(alpha = 0.7f), modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(stringResource(R.string.empty_scorers_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(R.string.empty_scorers_body), style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(scorers, key = { idx, r -> "${idx}_${r.playerName}" }) { idx, row ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "${idx + 1}",
                                        fontFamily = BarlowCondensedFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = if (idx == 0) ChampionshipGold else TextMuted,
                                        modifier = Modifier.width(22.dp)
                                    )
                                    ClubCrestRaw(row.clubCode, row.primaryColorHex, "#FFFFFF", 0, size = 30.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(row.playerName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${row.clubShort} · ${row.matches} apps", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${row.goals} G", fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = FloodlightEmerald)
                                        Text("${row.assists} A", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingsRow(rank: Int, club: Club, isUser: Boolean) {
    val barColor = when {
        rank == 1 -> ChampionshipGold
        rank <= 3 -> FloodlightEmerald
        rank >= 7 -> AlertCrimson
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isUser) FloodlightEmerald.copy(alpha = 0.11f) else Color.Transparent)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(barColor)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            "$rank",
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (isUser) FloodlightEmerald else TextPrimary,
            modifier = Modifier.width(18.dp)
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClubCrest(club, size = 26.dp)
            Text(
                club.shortName,
                style = MaterialTheme.typography.titleSmall,
                color = if (isUser) FloodlightEmerald else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text("${club.played}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
        Text("${club.won}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
        Text("${club.drawn}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
        Text("${club.lost}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
        val gdText = if (club.goalDifference > 0) "+${club.goalDifference}" else "${club.goalDifference}"
        Text(gdText, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(34.dp), textAlign = TextAlign.Center)
        Text(
            "${club.points}",
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = if (isUser) FloodlightEmerald else TextPrimary,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun FixtureCard(fixture: Fixture, home: Club, away: Club, isUserMatch: Boolean) {
    Surface(
        color = if (isUserMatch) FloodlightEmerald.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isUserMatch) FloodlightEmerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClubCrest(home, size = 32.dp)
                    Text(home.shortName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(68.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 5.dp)
                ) {
                    Text(
                        text = if (fixture.played) "${fixture.homeGoals} – ${fixture.awayGoals}" else "TBD",
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (fixture.played) TextPrimary else TextMuted
                    )
                }
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    Text(away.shortName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    ClubCrest(away, size = 32.dp)
                }
            }
            if (fixture.played && fixture.goals.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = fixture.goals.joinToString(" · ") { "${it.scorerName.substringAfterLast(" ")} ${it.minute}'" },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}
