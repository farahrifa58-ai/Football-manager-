package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CareerSave
import com.example.data.Player
import com.example.data.Position
import com.example.data.TrainingFocus
import com.example.data.formatMoney
import com.example.data.formatWage
import com.example.ui.components.OvrBadge
import com.example.ui.components.PlayerDetailSheet
import com.example.ui.components.PositionBadge
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TacticalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MarketScreen(
    career: CareerSave,
    onBuyPlayer: (Player) -> Unit,
    onRunTraining: (TrainingFocus) -> Unit,
    onPromoteYouth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val club = career.userClub
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Transfers, 1=Training & Youth
    var searchQuery by remember { mutableStateOf("") }
    var posFilter by remember { mutableStateOf<Position?>(null) }
    var inspectedTarget by remember { mutableStateOf<Player?>(null) }

    val filteredMarket = remember(career.transferMarket, searchQuery, posFilter) {
        career.transferMarket.filter { p ->
            val matchesPos = posFilter == null || p.position == posFilter
            val matchesQuery = searchQuery.isBlank() ||
                p.name.contains(searchQuery.trim(), ignoreCase = true) ||
                p.nationality.contains(searchQuery.trim(), ignoreCase = true)
            matchesPos && matchesQuery
        }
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
                    Text("Market & Camp", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("Wage bill ${formatWage(club.weeklyWagesK)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Surface(
                    color = ChampionshipGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.End) {
                        Text("BUDGET", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontSize = 9.sp)
                        Text(
                            formatMoney(club.budgetM),
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Transfers", "Training & Youth").forEachIndexed { idx, label ->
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
                        modifier = Modifier.testTag("market_tab_$idx")
                    ) {
                        Text(label, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (selectedTab == 0) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search name or nationality") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cd_search)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("market_search_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = posFilter == null,
                        onClick = { posFilter = null },
                        label = { Text("All (${career.transferMarket.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FloodlightEmerald,
                            selectedLabelColor = PitchObsidian
                        ),
                        modifier = Modifier.testTag("market_filter_all")
                    )
                    Position.entries.forEach { pos ->
                        FilterChip(
                            selected = posFilter == pos,
                            onClick = { posFilter = pos },
                            label = { Text(pos.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FloodlightEmerald,
                                selectedLabelColor = PitchObsidian
                            ),
                            modifier = Modifier.testTag("market_filter_${pos.name}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (filteredMarket.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.empty_market_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.empty_market_body), style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredMarket, key = { it.id }) { target ->
                        val affordable = club.budgetM >= target.valueM
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { inspectedTarget = target }
                                .testTag("market_player_${target.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PositionBadge(target.position, modifier = Modifier.width(42.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(target.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${target.nationality} · ${target.age} yrs · ${formatWage(target.wageK)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        formatMoney(target.valueM),
                                        fontFamily = BarlowCondensedFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = if (affordable) ChampionshipGold else TextMuted
                                    )
                                    Text(
                                        if (affordable) "Affordable" else "Over budget",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (affordable) FloodlightEmerald else TextMuted,
                                        fontSize = 9.sp
                                    )
                                }
                                OvrBadge(target.overall)
                            }
                        }
                    }
                }
            }
        } else {
            // Training & Youth Academy
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = FloodlightEmerald)
                                Column {
                                    Text("Weekly Training Session", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        if (career.trainingUsedThisWeek) "Session completed — resets after next match" else "Choose 1 camp focus before Matchweek ${career.currentMatchweek}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (career.trainingUsedThisWeek) ChampionshipGold else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                items(TrainingFocus.entries, key = { it.name }) { focus ->
                    val canRun = !career.trainingUsedThisWeek && club.budgetM >= focus.costM
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(focus.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Spacer(Modifier.height(2.dp))
                                Text(focus.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text("Fee: ${formatMoney(focus.costM)}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                            }
                            Button(
                                onClick = { onRunTraining(focus) },
                                enabled = canRun,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("train_${focus.name}"),
                                colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald)
                            ) {
                                Text(if (career.trainingUsedThisWeek) "Done" else "Train", color = PitchObsidian, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, TacticalSky.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.School, contentDescription = null, tint = TacticalSky, modifier = Modifier.size(28.dp))
                                Column {
                                    Text("Youth Academy", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("Promote a 17–18 yr old prospect straight to the senior squad.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onPromoteYouth,
                                enabled = club.budgetM >= 2.0,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("promote_youth_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = TacticalSky)
                            ) {
                                Text("Promote Prospect (€2.0M)", color = PitchObsidian, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedTarget?.let { target ->
        PlayerDetailSheet(
            player = target,
            isStarter = false,
            isOwnedByUser = false,
            canBuy = club.budgetM >= target.valueM,
            budgetM = club.budgetM,
            onDismiss = { inspectedTarget = null },
            onBuy = {
                onBuyPlayer(target)
                inspectedTarget = null
            }
        )
    }
}
