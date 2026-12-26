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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.CareerSave
import com.example.data.NewsItem
import com.example.data.formatMoney
import com.example.ui.components.ClubCrest
import com.example.ui.components.FormPill
import com.example.ui.components.StatMeterRow
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TacticalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ClubHubScreen(
    career: CareerSave,
    onPlayMatch: () -> Unit,
    onOpenSquad: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenClubPicker: () -> Unit,
    onStartNextSeason: () -> Unit,
    modifier: Modifier = Modifier
) {
    val club = career.userClub
    val rank = career.leaguePosition(club.id)
    val nextFixture = career.nextUserFixture
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_stadium_hero) else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stadium Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_stadium_hero,
                    contentDescription = stringResource(R.string.cd_stadium_hero),
                    placeholder = previewHero,
                    error = previewHero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x8C07110E),
                                    Color(0xB307110E),
                                    Color(0xEC07110E)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xCC0D4A36),
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = "SEASON ${career.season} · WEEK ${career.currentMatchweek}/${career.totalMatchweeks}",
                                color = FloodlightEmerald,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenClubPicker,
                            modifier = Modifier.testTag("switch_club_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = stringResource(R.string.cd_switch_club),
                                tint = TextPrimary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ClubCrest(club = club, size = 62.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = club.name,
                                style = MaterialTheme.typography.displayMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${club.stadium} · Mgr. ${career.managerName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Key Club Telemetry Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatTile("RANK", "#$rank", ChampionshipGold, Modifier.weight(1f))
                HeroStatTile("POINTS", "${club.points}", FloodlightEmerald, Modifier.weight(1f))
                HeroStatTile("OVR", "${club.overallRating}", TacticalSky, Modifier.weight(1f))
                HeroStatTile("BUDGET", formatMoney(club.budgetM), TextPrimary, Modifier.weight(1.25f))
            }
        }

        // Next Matchday Card or Season Complete CTA
        item {
            if (career.seasonCompleted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Season ${career.season} Complete", style = MaterialTheme.typography.headlineSmall, color = ChampionshipGold)
                                Text("Finished #$rank with ${club.points} pts", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onStartNextSeason,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_next_season_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold)
                        ) {
                            Text(stringResource(R.string.next_season), color = PitchObsidian, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (nextFixture != null) {
                val home = career.clubs.first { it.id == nextFixture.homeClubId }
                val away = career.clubs.first { it.id == nextFixture.awayClubId }
                val isHome = home.id == club.id
                val opp = if (isHome) away else home
                val homeRank = career.leaguePosition(home.id)
                val awayRank = career.leaguePosition(away.id)

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MATCHWEEK ${nextFixture.matchweek} · ${if (isHome) "HOME" else "AWAY"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = FloodlightEmerald
                            )
                            Text(
                                text = home.stadium,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                ClubCrest(home, size = 50.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(home.shortName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                                Text("#$homeRank · ${home.overallRating} OVR", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "VS",
                                    fontFamily = BarlowCondensedFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    color = ChampionshipGold
                                )
                                Text(
                                    if (club.overallRating >= opp.overallRating) "Edge +" + (club.overallRating - opp.overallRating) else "Underdog",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (club.overallRating >= opp.overallRating) FloodlightEmerald else TextSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                ClubCrest(away, size = 50.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(away.shortName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                                Text("#$awayRank · ${away.overallRating} OVR", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onPlayMatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("play_match_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PitchObsidian)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.play_match),
                                color = PitchObsidian,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Squad Power & Form Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Team Ratings & Form", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Formation ${club.tactics.formation.displayName} · ${club.tactics.mentality.label}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (club.formHistory.isEmpty()) {
                                Text("No matches yet", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            } else {
                                club.formHistory.forEach { res -> FormPill(res) }
                            }
                        }
                    }

                    StatMeterRow("ATTACK", club.attackRating, Color(0xFFF87171))
                    StatMeterRow("MIDFIELD", club.midfieldRating, FloodlightEmerald)
                    StatMeterRow("DEFENSE", club.defenseRating, TacticalSky)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onOpenSquad,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_tactics_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(Icons.Outlined.SportsSoccer, contentDescription = null, modifier = Modifier.size(18.dp), tint = FloodlightEmerald)
                            Spacer(Modifier.width(6.dp))
                            Text("Tactics", color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = onOpenMarket,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_market_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(Icons.Outlined.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp), tint = ChampionshipGold)
                            Spacer(Modifier.width(6.dp))
                            Text("Market", color = TextPrimary)
                        }
                    }
                }
            }
        }

        // News Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Club Feed", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text("${career.news.size} updates", style = MaterialTheme.typography.labelMedium, color = TextMuted)
            }
        }

        if (career.news.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Newspaper, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.empty_news_title), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(stringResource(R.string.empty_news_body), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        } else {
            items(career.news.take(6), key = { it.id }) { item ->
                NewsItemCard(item)
            }
        }
    }
}

@Composable
private fun HeroStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NewsItemCard(item: NewsItem) {
    val (icon, tint) = when (item.category) {
        "MATCH" -> Icons.Outlined.SportsSoccer to FloodlightEmerald
        "TRANSFER" -> Icons.Outlined.TrendingUp to ChampionshipGold
        "TRAINING" -> Icons.Outlined.FitnessCenter to TacticalSky
        else -> Icons.Default.Newspaper to TextSecondary
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.14f))
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = tint)
                    Text("MW ${item.matchweek}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                Spacer(Modifier.height(3.dp))
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(item.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
