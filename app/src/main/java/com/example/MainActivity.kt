package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppTab
import com.example.ui.FootballManagerViewModel
import com.example.ui.screens.ClubHubScreen
import com.example.ui.screens.ClubPickerSheet
import com.example.ui.screens.LeagueScreen
import com.example.ui.screens.LiveMatchScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.SeasonSummaryDialog
import com.example.ui.screens.SquadTacticsScreen
import com.example.ui.theme.FloodlightEmerald
import com.example.ui.theme.FootballManagerTheme
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.StadiumSlate
import com.example.ui.theme.TextMuted

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(AppTab.CLUB, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_club"),
    NavDestination(AppTab.SQUAD, R.string.nav_squad, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_squad"),
    NavDestination(AppTab.LEAGUE, R.string.nav_league, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_league"),
    NavDestination(AppTab.MARKET, R.string.nav_transfers, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_market")
)

class MainActivity : ComponentActivity() {
    private val viewModel: FootballManagerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FootballManagerTheme {
                FootballManagerApp(viewModel)
            }
        }
    }
}

@Composable
private fun FootballManagerApp(viewModel: FootballManagerViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val career = state.career
    if (state.isLoading || career == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchObsidian),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = FloodlightEmerald)
        }
        return
    }

    val liveMatch = state.liveMatch
    if (liveMatch != null) {
        LiveMatchScreen(
            state = liveMatch,
            onTogglePause = viewModel::toggleMatchPause,
            onSpeedChange = viewModel::setMatchSpeed,
            onSkipToFt = viewModel::skipMatchToFullTime,
            onMentalityChange = viewModel::setLiveMentality,
            onMakeSub = viewModel::makeLiveSubstitution,
            onFinishMatch = viewModel::completeLiveMatchAndReturn,
            onCancelMatch = viewModel::dismissLiveMatchWithoutSaving
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(PitchObsidian)) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = StadiumSlate,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.weight(1f))
                    navDestinations.forEach { dest ->
                        val selected = state.activeTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PitchObsidian,
                                selectedTextColor = FloodlightEmerald,
                                indicatorColor = FloodlightEmerald,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                }
                Scaffold(
                    containerColor = PitchObsidian,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        MainTabContent(
                            activeTab = state.activeTab,
                            career = career,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = PitchObsidian,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = StadiumSlate,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PitchObsidian,
                                    selectedTextColor = FloodlightEmerald,
                                    indicatorColor = FloodlightEmerald,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                MainTabContent(
                    activeTab = state.activeTab,
                    career = career,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }

    if (state.showClubPicker) {
        ClubPickerSheet(
            currentClubId = career.userClubId,
            currentManagerName = career.managerName,
            clubs = career.clubs,
            onStartCareer = viewModel::startNewCareer,
            onDismiss = { viewModel.toggleClubPicker(false) }
        )
    }

    if (state.showSeasonSummary) {
        SeasonSummaryDialog(
            career = career,
            onStartNextSeason = viewModel::startNextSeason,
            onClose = viewModel::dismissSeasonSummary
        )
    }
}

@Composable
private fun MainTabContent(
    activeTab: AppTab,
    career: com.example.data.CareerSave,
    viewModel: FootballManagerViewModel,
    modifier: Modifier = Modifier
) {
    Crossfade(targetState = activeTab, modifier = modifier, label = "tab_crossfade") { tab ->
        when (tab) {
            AppTab.CLUB -> ClubHubScreen(
                career = career,
                onPlayMatch = viewModel::playNextMatch,
                onOpenSquad = { viewModel.selectTab(AppTab.SQUAD) },
                onOpenMarket = { viewModel.selectTab(AppTab.MARKET) },
                onOpenClubPicker = { viewModel.toggleClubPicker(true) },
                onStartNextSeason = viewModel::startNextSeason
            )
            AppTab.SQUAD -> SquadTacticsScreen(
                career = career,
                onFormationChange = viewModel::updateFormation,
                onMentalityChange = viewModel::updateMentality,
                onTempoChange = viewModel::updateTempo,
                onPressingChange = viewModel::updatePressing,
                onSwapPlayers = viewModel::swapLineupPlayers,
                onSellPlayer = viewModel::sellPlayer
            )
            AppTab.LEAGUE -> LeagueScreen(career = career)
            AppTab.MARKET -> MarketScreen(
                career = career,
                onBuyPlayer = viewModel::buyPlayer,
                onRunTraining = viewModel::runTraining,
                onPromoteYouth = viewModel::promoteYouth
            )
        }
    }
}
