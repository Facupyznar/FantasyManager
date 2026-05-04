package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fantasy.data.repository.AuthRepository
import com.example.fantasy.data.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RealMatchUiModel(
    val matchday: Int,
    val homeTeam: String,
    val awayTeam: String,
    val homeGoals: Int,
    val awayGoals: Int
)

data class UserRankingUiModel(
    val position: Int,
    val userName: String,
    val matchdayPoints: Int,
    val isCurrentUser: Boolean
)

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {
    private val _realMatches = MutableStateFlow<List<RealMatchUiModel>>(emptyList())
    val realMatches: StateFlow<List<RealMatchUiModel>> = _realMatches.asStateFlow()

    private val _userRanking = MutableStateFlow<List<UserRankingUiModel>>(emptyList())
    val userRanking: StateFlow<List<UserRankingUiModel>> = _userRanking.asStateFlow()

    init {
        viewModelScope.launch {
            playerRepository.observeMatches().collect { matches ->
                _realMatches.value = matches.map { match ->
                    RealMatchUiModel(
                        matchday = match.matchday,
                        homeTeam = match.homeTeam,
                        awayTeam = match.awayTeam,
                        homeGoals = match.homeGoals,
                        awayGoals = match.awayGoals
                    )
                }
            }
        }
        viewModelScope.launch {
            authRepository.observeUsers()
                .combine(authRepository.activeUser) { users, activeUser ->
                    users.mapIndexed { index, user ->
                    UserRankingUiModel(
                        position = index + 1,
                        userName = user.name,
                        matchdayPoints = user.totalPoints,
                        isCurrentUser = activeUser?.id == user.id
                    )
                }
                }
                .collect { ranking ->
                    _userRanking.value = ranking
                }
        }
        viewModelScope.launch {
            runCatching { playerRepository.refreshResults() }
        }
    }
}
