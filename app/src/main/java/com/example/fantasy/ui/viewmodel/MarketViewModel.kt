package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fantasy.data.model.Player
import com.example.fantasy.data.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MarketUiState {
    data object Loading : MarketUiState
    data class Success(val players: List<Player>) : MarketUiState
    data class Error(val message: String) : MarketUiState
}

@HiltViewModel
class MarketViewModel @Inject constructor(
    private val playerRepository: PlayerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MarketUiState>(MarketUiState.Loading)
    val uiState: StateFlow<MarketUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            playerRepository.observeMarket().collect { players ->
                _uiState.value = if (players.isEmpty()) {
                    MarketUiState.Loading
                } else {
                    MarketUiState.Success(players)
                }
            }
        }
        loadPlayers()
    }

    fun loadPlayers() {
        viewModelScope.launch {
            _uiState.value = MarketUiState.Loading
            runCatching {
                playerRepository.refreshMarket()
            }.onFailure {
                _uiState.value = MarketUiState.Error(it.message ?: "Error")
            }
        }
    }
}
