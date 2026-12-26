package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CareerRepository
import com.example.data.CareerSave
import com.example.data.Formation
import com.example.data.LeagueSeed
import com.example.data.LiveMatchState
import com.example.data.MatchEngine
import com.example.data.MatchEvent
import com.example.data.MatchEventType
import com.example.data.Mentality
import com.example.data.Player
import com.example.data.Pressing
import com.example.data.Tactics
import com.example.data.Tempo
import com.example.data.TrainingFocus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppTab {
    CLUB, SQUAD, LEAGUE, MARKET
}

data class MainUiState(
    val isLoading: Boolean = true,
    val career: CareerSave? = null,
    val activeTab: AppTab = AppTab.CLUB,
    val liveMatch: LiveMatchState? = null,
    val showClubPicker: Boolean = false,
    val showSeasonSummary: Boolean = false
)

class FootballManagerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CareerRepository(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>()
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    private var matchTickerJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.loadOrCreateCareer()
            _uiState.value = MainUiState(
                isLoading = false,
                career = loaded,
                showSeasonSummary = loaded.seasonCompleted
            )
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }

    fun toggleClubPicker(visible: Boolean) {
        _uiState.value = _uiState.value.copy(showClubPicker = visible)
    }

    fun startNewCareer(clubId: String, managerName: String) {
        matchTickerJob?.cancel()
        viewModelScope.launch {
            val fresh = LeagueSeed.createNewCareer(
                userClubId = clubId,
                managerName = managerName.trim().ifBlank { "Alex Vance" }
            )
            repository.saveCareer(fresh)
            _uiState.value = MainUiState(
                isLoading = false,
                career = fresh,
                activeTab = AppTab.CLUB,
                showClubPicker = false,
                showSeasonSummary = false
            )
            _snackbar.emit("New career started at ${fresh.userClub.name}!")
        }
    }

    fun updateFormation(formation: Formation) {
        updateUserTactics { it.copy(formation = formation) }
    }

    fun updateMentality(mentality: Mentality) {
        updateUserTactics { it.copy(mentality = mentality) }
    }

    fun updateTempo(tempo: Tempo) {
        updateUserTactics { it.copy(tempo = tempo) }
    }

    fun updatePressing(pressing: Pressing) {
        updateUserTactics { it.copy(pressing = pressing) }
    }

    private fun updateUserTactics(transform: (Tactics) -> Tactics) {
        val current = _uiState.value.career ?: return
        val club = current.userClub
        val updatedClub = repository.updateTactics(club, transform(club.tactics))
        commitCareer(current.copy(clubs = current.clubs.map { if (it.id == club.id) updatedClub else it }))
    }

    fun swapLineupPlayers(outgoingId: String, incomingId: String) {
        val current = _uiState.value.career ?: return
        val club = current.userClub
        val updatedClub = repository.swapStartingPlayer(club, outgoingId, incomingId)
        commitCareer(current.copy(clubs = current.clubs.map { if (it.id == club.id) updatedClub else it }))
        emitMessage("Starting XI updated")
    }

    fun buyPlayer(player: Player) {
        val current = _uiState.value.career ?: return
        repository.buyPlayer(current, player)
            .onSuccess { updated ->
                commitCareer(updated)
                emitMessage("Signed ${player.name}!")
            }
            .onFailure { emitMessage(it.message ?: "Unable to complete transfer") }
    }

    fun sellPlayer(player: Player) {
        val current = _uiState.value.career ?: return
        repository.sellPlayer(current, player)
            .onSuccess { updated ->
                commitCareer(updated)
                emitMessage("Sold ${player.name}")
            }
            .onFailure { emitMessage(it.message ?: "Unable to sell player") }
    }

    fun runTraining(focus: TrainingFocus) {
        val current = _uiState.value.career ?: return
        repository.runTrainingSession(current, focus)
            .onSuccess { updated ->
                commitCareer(updated)
                emitMessage("${focus.label} completed!")
            }
            .onFailure { emitMessage(it.message ?: "Training unavailable") }
    }

    fun promoteYouth() {
        val current = _uiState.value.career ?: return
        repository.promoteYouthPlayer(current)
            .onSuccess { updated ->
                commitCareer(updated)
                val latest = updated.userClub.players.last()
                emitMessage("Promoted ${latest.name} (${latest.overall} OVR)")
            }
            .onFailure { emitMessage(it.message ?: "Unable to promote youth player") }
    }

    fun playNextMatch() {
        val current = _uiState.value.career ?: return
        val nextFixture = current.nextUserFixture ?: return
        val live = MatchEngine.startLiveMatch(nextFixture, current.clubs, current.userClubId)
        _uiState.value = _uiState.value.copy(liveMatch = live)
        startMatchTicker()
    }

    private fun startMatchTicker() {
        matchTickerJob?.cancel()
        matchTickerJob = viewModelScope.launch {
            while (true) {
                val match = _uiState.value.liveMatch ?: break
                if (match.isFinished) break
                val waitMs = when (match.speedMultiplier) {
                    1 -> 620L
                    2 -> 280L
                    else -> 115L
                }
                delay(waitMs)
                val latest = _uiState.value.liveMatch ?: break
                if (!latest.isPaused && !latest.isFinished) {
                    val stepped = MatchEngine.simulateNextMinute(latest)
                    _uiState.value = _uiState.value.copy(liveMatch = stepped)
                    if (stepped.isFinished) break
                }
            }
        }
    }

    fun toggleMatchPause() {
        val live = _uiState.value.liveMatch ?: return
        _uiState.value = _uiState.value.copy(liveMatch = live.copy(isPaused = !live.isPaused))
    }

    fun setMatchSpeed(multiplier: Int) {
        val live = _uiState.value.liveMatch ?: return
        _uiState.value = _uiState.value.copy(liveMatch = live.copy(speedMultiplier = multiplier))
    }

    fun setLiveMentality(mentality: Mentality) {
        val live = _uiState.value.liveMatch ?: return
        if (live.isFinished) return
        val userClub = if (live.isUserHome) live.homeClub else live.awayClub
        val event = MatchEvent(
            minute = live.minute.coerceAtLeast(1),
            type = MatchEventType.TACTICS,
            clubId = userClub.id,
            headline = "Touchline Shout: ${mentality.label}",
            detail = "${userClub.shortName} shifts to a ${mentality.label.lowercase()} shape."
        )
        _uiState.value = _uiState.value.copy(
            liveMatch = live.copy(
                userMentality = mentality,
                events = (listOf(event) + live.events).take(45)
            )
        )
    }

    fun makeLiveSubstitution(outgoingId: String, incomingId: String) {
        val live = _uiState.value.liveMatch ?: return
        if (live.isFinished || live.subsUsed >= 3) return
        val userClub = if (live.isUserHome) live.homeClub else live.awayClub
        val outPlayer = userClub.players.find { it.id == outgoingId } ?: return
        val inPlayer = userClub.players.find { it.id == incomingId } ?: return

        val nextHome = if (live.isUserHome) {
            live.activeHomeIds.map { if (it == outgoingId) incomingId else it }
        } else live.activeHomeIds

        val nextAway = if (!live.isUserHome) {
            live.activeAwayIds.map { if (it == outgoingId) incomingId else it }
        } else live.activeAwayIds

        val event = MatchEvent(
            minute = live.minute.coerceAtLeast(1),
            type = MatchEventType.SUB,
            clubId = userClub.id,
            headline = "Sub: ${inPlayer.shortName} ON",
            detail = "${inPlayer.name} replaces ${outPlayer.name} for ${userClub.shortName}."
        )
        _uiState.value = _uiState.value.copy(
            liveMatch = live.copy(
                activeHomeIds = nextHome,
                activeAwayIds = nextAway,
                subsUsed = live.subsUsed + 1,
                events = (listOf(event) + live.events).take(45)
            )
        )
    }

    fun skipMatchToFullTime() {
        val live = _uiState.value.liveMatch ?: return
        matchTickerJob?.cancel()
        val finished = MatchEngine.skipToFullTime(live)
        _uiState.value = _uiState.value.copy(liveMatch = finished)
    }

    fun completeLiveMatchAndReturn() {
        val current = _uiState.value.career ?: return
        val live = _uiState.value.liveMatch ?: return
        matchTickerJob?.cancel()
        val updated = repository.applyMatchweekResults(current, live)
        _uiState.value = _uiState.value.copy(
            career = updated,
            liveMatch = null,
            showSeasonSummary = updated.seasonCompleted
        )
        viewModelScope.launch { repository.saveCareer(updated) }
    }

    fun dismissLiveMatchWithoutSaving() {
        matchTickerJob?.cancel()
        _uiState.value = _uiState.value.copy(liveMatch = null)
    }

    fun startNextSeason() {
        val current = _uiState.value.career ?: return
        val next = repository.startNextSeason(current)
        _uiState.value = _uiState.value.copy(
            career = next,
            showSeasonSummary = false,
            activeTab = AppTab.CLUB
        )
        viewModelScope.launch { repository.saveCareer(next) }
        emitMessage("Season ${next.season} kicks off!")
    }

    fun dismissSeasonSummary() {
        _uiState.value = _uiState.value.copy(showSeasonSummary = false)
    }

    private fun commitCareer(updated: CareerSave) {
        _uiState.value = _uiState.value.copy(career = updated)
        viewModelScope.launch { repository.saveCareer(updated) }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch { _snackbar.emit(message) }
    }
}
