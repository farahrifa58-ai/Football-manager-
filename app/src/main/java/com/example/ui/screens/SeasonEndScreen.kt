package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.CareerSave
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SeasonSummaryDialog(
    career: CareerSave,
    onStartNextSeason: () -> Unit,
    onClose: () -> Unit
) {
    val trophy = career.trophies.lastOrNull()
    val rank = career.leaguePosition(career.userClubId)
    val previewCup = if (LocalInspectionMode.current) painterResource(R.drawable.img_soccer_cup) else null

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_soccer_cup,
                        contentDescription = stringResource(R.string.cd_trophy_banner),
                        placeholder = previewCup,
                        error = previewCup,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xEE07110E), Color(0x4407110E))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp)
                    ) {
                        Text("SEASON ${career.season}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        Text(
                            text = if (rank == 1) "CHAMPIONS!" else "FINISHED #$rank",
                            fontFamily = BarlowCondensedFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp,
                            color = TextPrimary
                        )
                        Text(career.userClub.name, style = MaterialTheme.typography.titleSmall, color = FloodlightEmerald)
                    }
                }

                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SummaryPill("POINTS", "${career.userClub.points}", Modifier.weight(1f))
                        SummaryPill("RECORD", "${career.userClub.won}W ${career.userClub.drawn}D ${career.userClub.lost}L", Modifier.weight(1.3f))
                    }
                    if (trophy != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("GOLDEN BOOT", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    "${trophy.topScorer} · ${trophy.topScorerGoals} goals",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampionshipGold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onStartNextSeason,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dialog_next_season_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold)
                    ) {
                        Text(stringResource(R.string.next_season), color = PitchObsidian, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_view_table_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Inspect Final Table", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, fontFamily = BarlowCondensedFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary)
        }
    }
}
