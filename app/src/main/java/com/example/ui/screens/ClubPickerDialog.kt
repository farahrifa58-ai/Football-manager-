package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Club
import com.example.data.LeagueSeed
import com.example.data.formatMoney
import com.example.ui.components.ClubCrest
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubPickerSheet(
    currentClubId: String,
    currentManagerName: String,
    clubs: List<Club>,
    onStartCareer: (clubId: String, managerName: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClubId by remember { mutableStateOf(currentClubId) }
    var managerName by remember { mutableStateOf(currentManagerName) }
    val presets = remember { LeagueSeed.presetClubOptions }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
        ) {
            Text("Start New Career", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text("Pick a club and reset the league to Season 1.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = managerName,
                onValueChange = { managerName = it },
                label = { Text("Manager Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manager_name_input")
            )

            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.height(290.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presets, key = { it.first }) { (id, name, subtitle) ->
                    val club = clubs.find { it.id == id }
                    val isSelected = selectedClubId == id
                    Surface(
                        color = if (isSelected) FloodlightEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isSelected) FloodlightEmerald else MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedClubId = id }
                            .testTag("pick_club_$id")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (club != null) ClubCrest(club, size = 40.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = club?.let { "${it.city} · ${formatMoney(it.budgetM)} · ${it.overallRating} OVR" } ?: subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FloodlightEmerald)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onStartCareer(selectedClubId, managerName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_new_career_button"),
                colors = ButtonDefaults.buttonColors(containerColor = FloodlightEmerald)
            ) {
                Text("Launch Career", color = PitchObsidian, fontWeight = FontWeight.Bold)
            }
        }
    }
}
