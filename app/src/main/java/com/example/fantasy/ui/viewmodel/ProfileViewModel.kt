package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileUiState(
    val name: String,
    val rank: String,
    val totalPoints: Int,
    val globalPosition: Int
)

@HiltViewModel
class ProfileViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(
        ProfileUiState(
            name = "Facundo Pyznar",
            rank = "MVP del Clausura",
            totalPoints = 1248,
            globalPosition = 37
        )
    )

    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
}
