package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CareerSave
import com.example.data.Formation
import com.example.data.Mentality
import com.example.data.Player
import com.example.data.Pressing
import com.example.data.Tempo
import com.example.data.formatMoney
import com.example.ui.components.FormationPitchCanvas
import com.example.ui.components.OvrBadge
import com.example.ui.components.PlayerDetailSheet
import com.example.ui.components.PositionBadge
import com.example.ui.components.StatMeterRow
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TacticalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SquadTacticsScreen(
    career: CareerSave,
    onFormationChange: (Formation) -> Unit,
    onMentalityChange: (Mentality) -> Unit,
    onTempoChange: (Tempo) -> Unit,
    onPressingChange: (Pressing) -> Unit,
    onSwapPlayers: (outgoingId: String, incomingId: String) -> Unit,
    onSellPlayer: (Player) -> Unit,
    modifier: Modifier = Modifier
) {
    val club = career.userClub
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Lineup, 1 = Tactics
    var inspectedPlayer by remember { mutableStateOf<Player?>(null) }
    var swapPendingOutId by remember { mutableStateOf<String?>(null) }

    val starterSet = remember(club.startingIds) { club.startingIds.toSet() }
    val pendingOutPlayer = remember(swapPendingOutId, club.players) {
        club.players.find { it.id == swapPendingOutId }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Squad & Tactics", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text(
                        "${club.players.size} players · XI OVR ${club.overallRating} · Morale ${club.averageMorale}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                OvrBadge(club.overallRating)
            }
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Pitch & XI", "Tactics").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = FloodlightEmerald,
                            activeContentColor = PitchObsidian,
                            inactiveContainerColor = MaterialTheme.colorScheme.surface,
                            inactiveContentColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("squad_tab_$idx")
                    ) {
                        Text(label, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Swap mode banner
                if (pendingOutPlayer != null) {
                    item {
                        Surface(
                            color = ChampionshipGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { swapPendingOutId = null }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = ChampionshipGold)
                                    Text(
                                        "Tap a bench player to replace ${pendingOutPlayer.shortName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampionshipGold
                                    )
                                }
                                Text("Cancel", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                            }
                        }
                    }
                }

                // Interactive Formation Pitch
                item {
                    FormationPitchCanvas(
                        club = club,
                        selectedPlayerId = swapPendingOutId,
                        onPlayerClick = { clicked ->
                            if (swapPendingOutId != null && swapPendingOutId != clicked.id) {
                                swapPendingOutId = clicked.id
                            } else {
                                inspectedPlayer = clicked
                            }
                        }
                    )
                }

                // Bench header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Substitutes & Reserves", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text("${club.benchPlayers.size} available", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                }

                items(club.benchPlayers, key = { it.id }) { player ->
                    SquadPlayerRow(
                        player = player,
                        isHighlighted = swapPendingOutId != null,
                        onClick = {
                            if (swapPendingOutId != null) {
                                onSwapPlayers(swapPendingOutId!!, player.id)
                                swapPendingOutId = null
                            } else {
                                inspectedPlayer = player
                            }
                        }
                    )
                }

                // Starters list header
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Starting XI", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                }
                items(club.startingPlayers, key = { "xi_${it.id}" }) { player ->
                    SquadPlayerRow(
                        player = player,
                        isStarter = true,
                        onClick = { inspectedPlayer = player }
                    )
                }
            }
        } else {
            // Tactics Board
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Projected Match Strength", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            StatMeterRow("ATTACK", (club.attackRating * club.tactics.mentality.attackMod).toInt().coerceIn(50, 99), AlertCrimson)
                            StatMeterRow("CONTROL", (club.midfieldRating * club.tactics.tempo.possessionMod).toInt().coerceIn(50, 99), FloodlightEmerald)
                            StatMeterRow("DEFENSE", (club.defenseRating * club.tactics.mentality.defenseMod).toInt().coerceIn(50, 99), TacticalSky)
                        }
                    }
                }

                item {
                    TacticSectionCard(title = "Formation", subtitle = club.tactics.formation.styleHint) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Formation.entries.forEach { f ->
                                FilterChip(
                                    selected = club.tactics.formation == f,
                                    onClick = { onFormationChange(f) },
                                    label = { Text(f.displayName, fontFamily = BarlowCondensedFamily, fontSize = 16.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FloodlightEmerald,
                                        selectedLabelColor = PitchObsidian
                                    ),
                                    modifier = Modifier.testTag("formation_${f.name}")
                                )
                            }
                        }
                    }
                }

                item {
                    TacticSectionCard(title = "Mentality", subtitle = "Balances risk, pressing & stamina drain") {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Mentality.entries.forEach { m ->
                                FilterChip(
                                    selected = club.tactics.mentality == m,
                                    onClick = { onMentalityChange(m) },
                                    label = { Text(m.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FloodlightEmerald,
                                        selectedLabelColor = PitchObsidian
                                    ),
                                    modifier = Modifier.testTag("mentality_${m.name}")
                                )
                            }
                        }
                    }
                }

                item {
                    TacticSectionCard(title = "Passing Tempo", subtitle = "Controls build-up patience vs direct counters") {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Tempo.entries.forEach { t ->
                                FilterChip(
                                    selected = club.tactics.tempo == t,
                                    onClick = { onTempoChange(t) },
                                    label = { Text(t.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ChampionshipGold,
                                        selectedLabelColor = PitchObsidian
                                    ),
                                    modifier = Modifier.testTag("tempo_${t.name}")
                                )
                            }
                        }
                    }
                }

                item {
                    TacticSectionCard(title = "Pressing Intensity", subtitle = "Higher press wins the ball higher up the pitch") {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Pressing.entries.forEach { p ->
                                FilterChip(
                                    selected = club.tactics.pressing == p,
                                    onClick = { onPressingChange(p) },
                                    label = { Text(p.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TacticalSky,
                                        selectedLabelColor = PitchObsidian
                                    ),
                                    modifier = Modifier.testTag("pressing_${p.name}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedPlayer?.let { player ->
        val isStarter = player.id in starterSet
        PlayerDetailSheet(
            player = player,
            isStarter = isStarter,
            isOwnedByUser = true,
            canBuy = false,
            budgetM = club.budgetM,
            onDismiss = { inspectedPlayer = null },
            onSwapRequest = if (isStarter) {
                {
                    swapPendingOutId = player.id
                    inspectedPlayer = null
                }
            } else {
                {
                    // Quick swap into best matching position starter
                    val matchStarter = club.startingPlayers
                        .firstOrNull { it.position == player.position }
                        ?: club.startingPlayers.lastOrNull()
                    if (matchStarter != null) {
                        onSwapPlayers(matchStarter.id, player.id)
                    }
                    inspectedPlayer = null
                }
            },
            onSell = {
                onSellPlayer(player)
                inspectedPlayer = null
            }
        )
    }
}

@Composable
private fun TacticSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun SquadPlayerRow(
    player: Player,
    isStarter: Boolean = false,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        color = if (isHighlighted) ChampionshipGold.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isHighlighted) ChampionshipGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("squad_row_${player.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PositionBadge(player.position, modifier = Modifier.width(42.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isStarter) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(FloodlightEmerald.copy(alpha = 0.16f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text("XI", style = MaterialTheme.typography.labelSmall, color = FloodlightEmerald, fontSize = 9.sp)
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${player.age} yrs · ${formatMoney(player.valueM)}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    if (player.goals > 0) {
                        Text("${player.goals}G", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                    }
                }
            }
            // Stamina mini bar
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(46.dp)) {
                Text("${player.stamina}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Spacer(Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { player.stamina / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = when {
                        player.stamina >= 80 -> FloodlightEmerald
                        player.stamina >= 65 -> ChampionshipGold
                        else -> AlertCrimson
                    },
                    trackColor = Color(0xFF1F382E)
                )
            }
            OvrBadge(player.overall)
        }
    }
}
