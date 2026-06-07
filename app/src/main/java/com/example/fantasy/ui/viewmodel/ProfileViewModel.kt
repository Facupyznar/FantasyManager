package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fantasy.data.repository.AuthRepository
import com.example.fantasy.notification.NotificationScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String,
    val rank: String,
    val totalPoints: Int,
    val globalPosition: Int
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val notificationScheduler: NotificationScheduler
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        ProfileUiState(
            name = "",
            rank = "",
            totalPoints = 0,
            globalPosition = 0
        )
    )

    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.activeUser
                .combine(authRepository.observeUsers()) { user, users ->
                    val globalPosition = user?.let { activeUser ->
                        users.indexOfFirst { it.id == activeUser.id }
                            .takeIf { it >= 0 }
                            ?.plus(1)
                            ?: 0
                    } ?: 0
                    ProfileUiState(
                        name = user?.name.orEmpty(),
                        rank = rankForPoints(user?.totalPoints ?: 0),
                        totalPoints = user?.totalPoints ?: 0,
                        globalPosition = globalPosition
                    )
                }
                .collect { uiState ->
                    _uiState.value = uiState
                }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun scheduleTeamReminder() = notificationScheduler.scheduleReminder()

    private fun rankForPoints(totalPoints: Int): String =
        when {
            totalPoints >= 80 -> "Elite Manager"
            totalPoints >= 40 -> "Pro Manager"
            totalPoints >= 15 -> "Gold Manager"
            else -> "Rookie Manager"
        }
}
