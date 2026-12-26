package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LiveMatchState
import com.example.data.MatchEvent
import com.example.data.MatchEventType
import com.example.data.Mentality
import com.example.data.formatMoney
import com.example.ui.components.ClubCrest
import com.example.ui.components.MiniMatchRadarCanvas
import com.example.ui.components.OvrBadge
import com.example.ui.components.PositionBadge
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TacticalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveMatchScreen(
    state: LiveMatchState,
    onTogglePause: () -> Unit,
    onSpeedChange: (Int) -> Unit,
    onSkipToFt: () -> Unit,
    onMentalityChange: (Mentality) -> Unit,
    onMakeSub: (outgoingId: String, incomingId: String) -> Unit,
    onFinishMatch: () -> Unit,
    onCancelMatch: () -> Unit
) {
    var showSubSheet by remember { mutableStateOf(false) }
    var selectedOutId by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (state.isFinished) onFinishMatch() else onCancelMatch()
    }

    val userClub = if (state.isUserHome) state.homeClub else state.awayClub
    val userActiveIds = if (state.isUserHome) state.activeHomeIds else state.activeAwayIds
    val activePlayers = userClub.players.filter { it.id in userActiveIds }
    val benchPlayers = userClub.players.filter { it.id !in userActiveIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B1F17), PitchObsidian)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp)
    ) {
        // Top Broadcast Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.isFinished) ChampionshipGold else AlertCrimson)
                )
                Text(
                    text = if (state.isFinished) "FULL TIME" else "LIVE · MW${state.matchweek}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.isFinished) ChampionshipGold else TextPrimary
                )
            }
            if (!state.isFinished) {
                IconButton(onClick = onCancelMatch, modifier = Modifier.testTag("close_match_button")) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = TextSecondary)
                }
            }
        }

        // Scoreboard Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, if (state.isFinished) ChampionshipGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        ClubCrest(state.homeClub, size = 48.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(state.homeClub.shortName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.homeGoals} – ${state.awayGoals}",
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            color = TextPrimary
                        )
                        Surface(
                            color = if (state.isFinished) ChampionshipGold.copy(alpha = 0.18f) else FloodlightEmerald.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = if (state.isFinished) "FT" else "${state.minute}'",
                                fontFamily = BarlowCondensedFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (state.isFinished) ChampionshipGold else FloodlightEmerald,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        ClubCrest(state.awayClub, size = 48.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(state.awayClub.shortName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                    }
                }

                Spacer(Modifier.height(12.dp))
                MiniMatchRadarCanvas(
                    ballX = state.ballX,
                    ballY = state.ballY,
                    homeColorHex = state.homeClub.primaryColorHex,
                    awayColorHex = state.awayClub.primaryColorHex
                )

                Spacer(Modifier.height(12.dp))
                // Compact Live Stats Bars
                MatchStatCompareRow("POSSESSION", "${state.homePossession}%", "${100 - state.homePossession}%", state.homePossession / 100f)
                Spacer(Modifier.height(6.dp))
                val totalShots = (state.homeShots + state.awayShots).coerceAtLeast(1)
                MatchStatCompareRow("SHOTS (ON TARGET)", "${state.homeShots} (${state.homeOnTarget})", "${state.awayShots} (${state.awayOnTarget})", state.homeShots.toFloat() / totalShots)
                Spacer(Modifier.height(6.dp))
                val totalXg = (state.homeXg + state.awayXg).coerceAtLeast(0.1f)
                MatchStatCompareRow("xG", "%.2f".format(state.homeXg), "%.2f".format(state.awayXg), state.homeXg / totalXg)
            }
        }

        Spacer(Modifier.height(12.dp))

        // Speed & Action Controls OR Full Time Summary
        AnimatedVisibility(visible = !state.isFinished) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .testTag("match_pause_button")
                    ) {
                        Icon(
                            imageVector = if (state.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (state.isPaused) stringResource(R.string.cd_play) else stringResource(R.string.cd_pause),
                            tint = FloodlightEmerald
                        )
                    }
                    listOf(1, 2, 4).forEach { speed ->
                        val active = state.speedMultiplier == speed
                        Surface(
                            color = if (active) FloodlightEmerald else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onSpeedChange(speed) }
                                .testTag("match_speed_${speed}x")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "${speed}x",
                                    fontFamily = BarlowCondensedFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = if (active) PitchObsidian else TextSecondary
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onSkipToFt,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("match_skip_button"),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = stringResource(R.string.cd_skip_ft), tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("FT", color = ChampionshipGold, fontWeight = FontWeight.Bold)
                    }
                }

                // In-match Tactical Shout & Substitutions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(Mentality.DEFENSIVE, Mentality.BALANCED, Mentality.ATTACKING).forEach { m ->
                        FilterChip(
                            selected = state.userMentality == m,
                            onClick = { onMentalityChange(m) },
                            label = {
                                Text(
                                    when (m) {
                                        Mentality.DEFENSIVE -> "Defend"
                                        Mentality.BALANCED -> "Balanced"
                                        else -> "Attack"
                                    },
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold,
                                selectedLabelColor = PitchObsidian
                            ),
                            modifier = Modifier.testTag("live_mentality_${m.name}")
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(
                        color = if (state.subsUsed < 3) TacticalSky.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (state.subsUsed < 3) TacticalSky.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(enabled = state.subsUsed < 3) { showSubSheet = true }
                            .padding(horizontal = 10.dp)
                            .testTag("live_sub_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Substitutions", tint = if (state.subsUsed < 3) TacticalSky else TextMuted, modifier = Modifier.size(18.dp))
                            Text("Sub ${3 - state.subsUsed}", style = MaterialTheme.typography.labelMedium, color = if (state.subsUsed < 3) TacticalSky else TextMuted)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = state.isFinished) {
            Surface(
                color = FloodlightEmerald.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, FloodlightEmerald.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MOTM: ${state.manOfMatch}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Matchday Bonus: +${formatMoney(state.matchPrizeM)}", style = MaterialTheme.typography.bodySmall, color = FloodlightEmerald)
                    }
                    Button(
                        onClick = onFinishMatch,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("confirm_full_time_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald)
                    ) {
                        Text("Continue", color = PitchObsidian, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("Match Commentary", style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Spacer(Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.events, key = { "${it.minute}_${it.type}_${it.headline}_${it.detail.hashCode()}" }) { ev ->
                CommentaryEventRow(ev)
            }
        }
    }

    if (showSubSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showSubSheet = false
                selectedOutId = null
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = if (selectedOutId == null) "Select player to sub OFF" else "Select substitute to bring ON",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text("${3 - state.subsUsed} substitutions remaining", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Spacer(Modifier.height(12.dp))
                val list = if (selectedOutId == null) activePlayers else benchPlayers
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(list, key = { it.id }) { p ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (selectedOutId == null) {
                                        selectedOutId = p.id
                                    } else {
                                        onMakeSub(selectedOutId!!, p.id)
                                        selectedOutId = null
                                        showSubSheet = false
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PositionBadge(p.position, modifier = Modifier.width(42.dp))
                                Text(p.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                OvrBadge(p.overall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchStatCompareRow(label: String, homeText: String, awayText: String, homeRatio: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(homeText, style = MaterialTheme.typography.labelMedium, color = FloodlightEmerald)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(awayText, style = MaterialTheme.typography.labelMedium, color = TacticalSky)
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { homeRatio.coerceIn(0.05f, 0.95f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = FloodlightEmerald,
            trackColor = TacticalSky.copy(alpha = 0.65f)
        )
    }
}

@Composable
private fun CommentaryEventRow(ev: MatchEvent) {
    val accent = when (ev.type) {
        MatchEventType.GOAL -> FloodlightEmerald
        MatchEventType.WOODWORK -> ChampionshipGold
        MatchEventType.CARD_YELLOW -> Color(0xFFFACC15)
        MatchEventType.SUB -> TacticalSky
        MatchEventType.FULL_TIME -> ChampionshipGold
        else -> TextMuted
    }
    val highlightBg = if (ev.type == MatchEventType.GOAL) FloodlightEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface

    Surface(
        color = highlightBg,
        border = BorderStroke(1.dp, if (ev.type == MatchEventType.GOAL) FloodlightEmerald.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    "${ev.minute}'",
                    fontFamily = BarlowCondensedFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = accent
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (ev.type == MatchEventType.GOAL) {
                        Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = FloodlightEmerald, modifier = Modifier.size(16.dp))
                    } else if (ev.type == MatchEventType.CARD_YELLOW) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(15.dp))
                    }
                    Text(ev.headline, style = MaterialTheme.typography.titleSmall, color = if (ev.type == MatchEventType.GOAL) FloodlightEmerald else TextPrimary)
                }
                Spacer(Modifier.height(2.dp))
                Text(ev.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
