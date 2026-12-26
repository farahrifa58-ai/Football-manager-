package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.R
import com.example.data.Club
import com.example.data.Formation
import com.example.data.Player
import com.example.data.Position
import com.example.data.formatMoney
import com.example.data.formatWage
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BarlowCondensedFamily
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.DrawAmber
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchGrassDark
import com.example.ui.theme.PitchGrassLight
import com.example.ui.theme.TacticalSky
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

fun parseHexColor(hex: String, fallback: Color = FloodlightEmerald): Color {
    return try {
        Color(hex.toColorInt())
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun ClubCrest(
    club: Club,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    ClubCrestRaw(
        code = club.code,
        primaryHex = club.primaryColorHex,
        secondaryHex = club.secondaryColorHex,
        patternType = club.patternType,
        size = size,
        description = "${club.name} ${stringResource(R.string.cd_club_crest)}",
        modifier = modifier
    )
}

@Composable
fun ClubCrestRaw(
    code: String,
    primaryHex: String,
    secondaryHex: String,
    patternType: Int,
    size: Dp = 44.dp,
    description: String = "Club crest",
    modifier: Modifier = Modifier
) {
    val primary = parseHexColor(primaryHex)
    val secondary = parseHexColor(secondaryHex, ChampionshipGold)
    val fontSize = (size.value * 0.27f).coerceAtLeast(9f).sp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.90f, h * 0.18f)
                lineTo(w * 0.86f, h * 0.58f)
                cubicTo(w * 0.82f, h * 0.78f, w * 0.65f, h * 0.90f, w * 0.50f, h * 0.96f)
                cubicTo(w * 0.35f, h * 0.90f, w * 0.18f, h * 0.78f, w * 0.14f, h * 0.58f)
                lineTo(w * 0.10f, h * 0.18f)
                close()
            }

            clipPath(shield) {
                drawRect(color = primary)
                when (patternType % 4) {
                    0 -> { // Diagonal sash
                        val sash = Path().apply {
                            moveTo(0f, h * 0.78f)
                            lineTo(w, h * 0.12f)
                            lineTo(w, h * 0.34f)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(sash, color = secondary.copy(alpha = 0.85f))
                    }
                    1 -> { // Center vertical stripe
                        drawRect(
                            color = secondary.copy(alpha = 0.85f),
                            topLeft = Offset(w * 0.36f, 0f),
                            size = Size(w * 0.28f, h)
                        )
                    }
                    2 -> { // Halves
                        drawRect(
                            color = secondary.copy(alpha = 0.85f),
                            topLeft = Offset(w * 0.50f, 0f),
                            size = Size(w * 0.50f, h)
                        )
                    }
                    else -> { // Chevron
                        val chev = Path().apply {
                            moveTo(0f, h * 0.36f)
                            lineTo(w * 0.50f, h * 0.62f)
                            lineTo(w, h * 0.36f)
                            lineTo(w, h * 0.54f)
                            lineTo(w * 0.50f, h * 0.80f)
                            lineTo(0f, h * 0.54f)
                            close()
                        }
                        drawPath(chev, color = secondary.copy(alpha = 0.85f))
                    }
                }
                // Dark scrim band for sharp code legibility
                drawRect(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(0f, h * 0.30f),
                    size = Size(w, h * 0.36f)
                )
            }
            drawPath(
                path = shield,
                color = secondary.copy(alpha = 0.9f),
                style = Stroke(width = w * 0.055f)
            )
        }
        Text(
            text = code.take(3),
            color = Color.White,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            maxLines = 1
        )
    }
}

@Composable
fun OvrBadge(ovr: Int, modifier: Modifier = Modifier) {
    val bg = when {
        ovr >= 85 -> ChampionshipGold
        ovr >= 80 -> FloodlightEmerald
        ovr >= 75 -> TacticalSky
        else -> Color(0xFF476359)
    }
    val fg = if (ovr >= 75) Color(0xFF07110E) else TextPrimary
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = "$ovr",
            color = fg,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun PositionBadge(position: Position, modifier: Modifier = Modifier) {
    val tint = when (position) {
        Position.GK -> ChampionshipGold
        Position.DEF -> TacticalSky
        Position.MID -> FloodlightEmerald
        Position.FWD -> AlertCrimson
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(tint.copy(alpha = 0.16f))
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = position.label,
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp
        )
    }
}

@Composable
fun FormPill(result: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (result) {
        "W" -> FloodlightEmerald to Color(0xFF07110E)
        "D" -> DrawAmber to Color(0xFF07110E)
        else -> AlertCrimson to Color(0xFF07110E)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
    ) {
        Text(
            text = result,
            color = fg,
            fontFamily = BarlowCondensedFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
fun StatMeterRow(
    label: String,
    value: Int,
    accent: Color = FloodlightEmerald,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(
                "$value",
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = accent,
            trackColor = Color(0xFF1F382E)
        )
    }
}

@Composable
fun FormationPitchCanvas(
    club: Club,
    selectedPlayerId: String?,
    onPlayerClick: (Player) -> Unit,
    modifier: Modifier = Modifier
) {
    val formation = club.tactics.formation
    val byId = club.players.associateBy { it.id }
    val primaryColor = parseHexColor(club.primaryColorHex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(410.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.5.dp, Color(0xFF2B5943), RoundedCornerShape(22.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Lush mowed football pitch markings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stripeCount = 10
            val stripeH = h / stripeCount
            for (i in 0 until stripeCount) {
                drawRect(
                    color = if (i % 2 == 0) PitchGrassDark else PitchGrassLight,
                    topLeft = Offset(0f, i * stripeH),
                    size = Size(w, stripeH + 1f)
                )
            }
            // Vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
                    center = Offset(w / 2f, h / 2f),
                    radius = h * 0.72f
                )
            )
            val stroke = Stroke(width = 3f)
            val pad = w * 0.04f
            // Outer touchline
            drawRoundRect(
                color = ChalkWhite,
                topLeft = Offset(pad, pad),
                size = Size(w - pad * 2, h - pad * 2),
                cornerRadius = CornerRadius(12f, 12f),
                style = stroke
            )
            // Halfway line
            drawLine(ChalkWhite, Offset(pad, h / 2f), Offset(w - pad, h / 2f), strokeWidth = 3f)
            // Center circle & spot
            drawCircle(ChalkWhite, radius = w * 0.14f, center = Offset(w / 2f, h / 2f), style = stroke)
            drawCircle(ChalkWhite, radius = 5f, center = Offset(w / 2f, h / 2f))
            // Top penalty box
            val boxW = w * 0.50f
            val boxH = h * 0.16f
            drawRect(ChalkWhite, topLeft = Offset((w - boxW) / 2f, pad), size = Size(boxW, boxH), style = stroke)
            drawRect(ChalkWhite, topLeft = Offset((w - w * 0.24f) / 2f, pad), size = Size(w * 0.24f, h * 0.06f), style = stroke)
            // Bottom penalty box
            drawRect(ChalkWhite, topLeft = Offset((w - boxW) / 2f, h - pad - boxH), size = Size(boxW, boxH), style = stroke)
            drawRect(ChalkWhite, topLeft = Offset((w - w * 0.24f) / 2f, h - pad - h * 0.06f), size = Size(w * 0.24f, h * 0.06f), style = stroke)
        }

        // Player Tokens
        formation.slots.forEachIndexed { idx, slot ->
            val player = club.startingIds.getOrNull(idx)?.let { byId[it] } ?: return@forEachIndexed
            val isSelected = player.id == selectedPlayerId
            val animX by animateFloatAsState(targetValue = slot.x, animationSpec = spring(), label = "px_$idx")
            val animY by animateFloatAsState(targetValue = slot.y, animationSpec = spring(), label = "py_$idx")

            val tokenSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { 56.dp.toPx() }
            val offsetX = (animX * widthPx - tokenSizePx / 2f).roundToInt()
            val offsetY = (animY * heightPx - tokenSizePx / 2f).roundToInt()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .width(60.dp)
                    .clickable { onPlayerClick(player) }
                    .testTag("pitch_player_${player.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (isSelected) 42.dp else 38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) ChampionshipGold else primaryColor
                        )
                        .border(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.85f),
                            shape = CircleShape
                        )
                ) {
                    Text(
                        text = "${player.overall}",
                        color = if (isSelected) Color(0xFF07110E) else Color.White,
                        fontFamily = BarlowCondensedFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xD907110E))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = player.name.substringAfterLast(" "),
                        color = if (isSelected) ChampionshipGold else TextPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Formation label pill
        Surface(
            color = Color(0xD107110E),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                text = formation.displayName,
                color = FloodlightEmerald,
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
fun MiniMatchRadarCanvas(
    ballX: Float,
    ballY: Float,
    homeColorHex: String,
    awayColorHex: String,
    modifier: Modifier = Modifier
) {
    val animX by animateFloatAsState(targetValue = ballX, animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f), label = "bx")
    val animY by animateFloatAsState(targetValue = ballY, animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f), label = "by")
    val hColor = parseHexColor(homeColorHex)
    val aColor = parseHexColor(awayColorHex, TacticalSky)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF284F3C), RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        val stripes = 8
        val sw = w / stripes
        for (i in 0 until stripes) {
            drawRect(
                color = if (i % 2 == 0) PitchGrassDark else PitchGrassLight,
                topLeft = Offset(i * sw, 0f),
                size = Size(sw + 1f, h)
            )
        }
        val st = Stroke(width = 2f)
        drawRect(ChalkWhite.copy(alpha = 0.7f), Offset(6f, 6f), Size(w - 12f, h - 12f), style = st)
        drawLine(ChalkWhite.copy(alpha = 0.7f), Offset(w / 2f, 6f), Offset(w / 2f, h - 6f), strokeWidth = 2f)
        drawCircle(ChalkWhite.copy(alpha = 0.7f), radius = h * 0.24f, center = Offset(w / 2f, h / 2f), style = st)
        drawRect(ChalkWhite.copy(alpha = 0.65f), Offset(6f, h * 0.24f), Size(w * 0.12f, h * 0.52f), style = st)
        drawRect(ChalkWhite.copy(alpha = 0.65f), Offset(w - 6f - w * 0.12f, h * 0.24f), Size(w * 0.12f, h * 0.52f), style = st)

        // Attack heat glow around the ball
        val ballPos = Offset(animX * w, animY * h)
        val activeColor = if (animX >= 0.5f) hColor else aColor
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(activeColor.copy(alpha = 0.55f), Color.Transparent),
                center = ballPos,
                radius = h * 0.65f
            ),
            radius = h * 0.65f,
            center = ballPos
        )
        // Outer ping ring
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = 11f,
            center = ballPos,
            style = Stroke(width = 2f)
        )
        // Match ball
        drawCircle(color = Color.White, radius = 6.5f, center = ballPos)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailSheet(
    player: Player,
    isStarter: Boolean,
    isOwnedByUser: Boolean,
    canBuy: Boolean,
    budgetM: Double,
    onDismiss: () -> Unit,
    onBuy: (() -> Unit)? = null,
    onSell: (() -> Unit)? = null,
    onSwapRequest: (() -> Unit)? = null
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PositionBadge(player.position)
                        Text(
                            text = "${player.nationality} · ${player.age} yrs",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        if (isOwnedByUser) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isStarter) FloodlightEmerald.copy(alpha = 0.16f) else Color(0xFF283E35))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isStarter) "XI" else "BENCH",
                                    color = if (isStarter) FloodlightEmerald else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(player.name, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                OvrBadge(player.overall)
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard("VALUE", formatMoney(player.valueM), Modifier.weight(1f))
                StatChipCard("WAGE", formatWage(player.wageK), Modifier.weight(1f))
                StatChipCard("G / A", "${player.goals} / ${player.assists}", Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            StatMeterRow("PACE", player.pace, TacticalSky)
            Spacer(Modifier.height(8.dp))
            StatMeterRow("SHOOTING", player.shooting, AlertCrimson)
            Spacer(Modifier.height(8.dp))
            StatMeterRow("PASSING", player.passing, FloodlightEmerald)
            Spacer(Modifier.height(8.dp))
            StatMeterRow("DEFENDING", player.defending, ChampionshipGold)
            Spacer(Modifier.height(8.dp))
            StatMeterRow("PHYSICAL", player.physical, Color(0xFFC084FC))

            if (isOwnedByUser) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    StatChipCard("STAMINA", "${player.stamina}%", Modifier.weight(1f))
                    StatChipCard("MORALE", "${player.morale}%", Modifier.weight(1f))
                    StatChipCard("APPS", "${player.matchesPlayed}", Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(20.dp))
            if (isOwnedByUser) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (onSwapRequest != null) {
                        Button(
                            onClick = onSwapRequest,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sheet_swap_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald)
                        ) {
                            Text(if (isStarter) "Sub Out" else "Move to XI", color = Color(0xFF07110E))
                        }
                    }
                    if (onSell != null) {
                        val sellPrice = ((player.valueM * 0.92) * 10).toInt() / 10.0
                        OutlinedButton(
                            onClick = onSell,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sheet_sell_button"),
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f))
                        ) {
                            Text("Sell ${formatMoney(sellPrice)}", color = AlertCrimson)
                        }
                    }
                }
            } else if (onBuy != null) {
                Button(
                    onClick = onBuy,
                    enabled = canBuy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sheet_buy_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald)
                ) {
                    Text(
                        text = if (canBuy) "Sign for ${formatMoney(player.valueM)}" else "Need ${formatMoney(player.valueM - budgetM)} more",
                        color = if (canBuy) Color(0xFF07110E) else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChipCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(2.dp))
            Text(
                value,
                fontFamily = BarlowCondensedFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
        }
    }
}
