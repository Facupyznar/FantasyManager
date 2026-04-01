package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
class ResultsViewModel @Inject constructor() : ViewModel() {
    private val _realMatches = MutableStateFlow(
        listOf(
            RealMatchUiModel(3, "River Plate", "Racing Club", 2, 1),
            RealMatchUiModel(3, "Boca Juniors", "San Lorenzo", 1, 1),
            RealMatchUiModel(2, "Independiente", "Estudiantes", 3, 2),
            RealMatchUiModel(2, "Rosario Central", "Newell's", 0, 0),
            RealMatchUiModel(1, "Lanus", "Velez", 1, 2),
            RealMatchUiModel(1, "Huracan", "Talleres", 2, 2)
        )
    )
    val realMatches: StateFlow<List<RealMatchUiModel>> = _realMatches.asStateFlow()

    private val _userRanking = MutableStateFlow(
        listOf(
            UserRankingUiModel(1, "La Maquina", 86, false),
            UserRankingUiModel(2, "Facundo Pyznar", 81, true),
            UserRankingUiModel(3, "Pipa FC", 77, false),
            UserRankingUiModel(4, "Gambeta Team", 74, false),
            UserRankingUiModel(5, "Tiki Taka Sur", 69, false)
        )
    )
    val userRanking: StateFlow<List<UserRankingUiModel>> = _userRanking.asStateFlow()
}
