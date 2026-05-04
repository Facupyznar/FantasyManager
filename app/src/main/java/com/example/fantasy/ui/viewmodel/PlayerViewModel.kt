package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fantasy.R
import com.example.fantasy.data.model.Player
import com.example.fantasy.data.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PlayerUiState {
    data object Loading : PlayerUiState
    data class Success(val players: List<Player>) : PlayerUiState
    data class Error(val message: String) : PlayerUiState
}

enum class TeamSlot(val labelRes: Int, val allowedPositions: List<String>) {
    EI(R.string.slot_ei, listOf("EI", "ED", "DC")),
    DC(R.string.slot_dc, listOf("DC", "EI", "ED")),
    ED(R.string.slot_ed, listOf("ED", "EI", "DC")),
    MC(R.string.slot_mc, listOf("MC", "MCD", "MCO")),
    MCD(R.string.slot_mcd, listOf("MCD", "MC", "MCO")),
    MCO(R.string.slot_mco, listOf("MCO", "MC", "MCD")),
    LI(R.string.slot_li, listOf("LI", "DFC", "LD")),
    DFC1(R.string.slot_dfc_1, listOf("DFC", "LI", "LD")),
    DFC2(R.string.slot_dfc_2, listOf("DFC", "LI", "LD")),
    LD(R.string.slot_ld, listOf("LD", "DFC", "LI")),
    POR(R.string.slot_por, listOf("POR"))
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerRepository: PlayerRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val _selectedTeam = MutableStateFlow(
        TeamSlot.entries.associateWith { null as Player? }
    )
    val selectedTeam: StateFlow<Map<TeamSlot, Player?>> = _selectedTeam.asStateFlow()

    init {
        viewModelScope.launch {
            playerRepository.observeMarket().collect { market ->
                _uiState.value = if (market.isEmpty()) {
                    PlayerUiState.Loading
                } else {
                    PlayerUiState.Success(market)
                }
            }
        }
        viewModelScope.launch {
            playerRepository.observeSelectedTeam().collect { team ->
                _selectedTeam.value = team
            }
        }
        loadInitialMarket()
    }

    fun loadInitialMarket() {
        viewModelScope.launch {
            runCatching {
                playerRepository.refreshMarket()
            }.onSuccess {
                _uiState.value = PlayerUiState.Success(
                    (uiState.value as? PlayerUiState.Success)?.players.orEmpty()
                )
            }.onFailure { throwable ->
                _uiState.value = PlayerUiState.Error(
                    throwable.message ?: "Unknown network error"
                )
            }
        }
    }

    fun getAvailablePlayersForSlot(slot: TeamSlot): List<Player> {
        val market = (uiState.value as? PlayerUiState.Success)?.players.orEmpty()
        val selectedElsewhere = _selectedTeam.value
            .filterKeys { it != slot }
            .values
            .filterNotNull()
            .map { "${it.name}_${it.team}" }
            .toSet()

        return market
            .filter { it.position in slot.allowedPositions }
            .filterNot { "${it.name}_${it.team}" in selectedElsewhere }
            .sortedWith(compareBy<Player> { it.team }.thenBy { it.name })
    }

    fun selectPlayer(slot: TeamSlot, player: Player) {
        val updated = _selectedTeam.value.toMutableMap()
        updated.entries
            .firstOrNull { it.key != slot && it.value == player }
            ?.let { duplicateEntry -> updated[duplicateEntry.key] = null }
        updated[slot] = player
        _selectedTeam.value = updated.toMap()
    }

    fun removePlayer(slot: TeamSlot) {
        val updated = _selectedTeam.value.toMutableMap()
        updated[slot] = null
        _selectedTeam.value = updated.toMap()
    }

    fun saveTeam() {
        viewModelScope.launch {
            playerRepository.saveTeam(_selectedTeam.value)
        }
    }
}
