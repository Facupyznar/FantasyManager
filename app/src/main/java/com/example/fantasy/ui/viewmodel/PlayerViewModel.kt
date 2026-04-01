package com.example.fantasy.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.fantasy.data.model.Player
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
class PlayerViewModel @Inject constructor() : ViewModel() {
    private val _players = MutableStateFlow(
        listOf(
            Player("Mastantuono", "EI", "River Plate"),
            Player("Borja", "DC", "River Plate"),
            Player("Mura", "ED", "Racing Club"),
            Player("Maroni", "MC", "Independiente"),
            Player("Nardoni", "MCD", "Racing Club"),
            Player("Braida", "MCO", "San Lorenzo"),
            Player("Blanco", "LI", "Boca Juniors"),
            Player("Lollo", "DFC", "Racing Club"),
            Player("Rojo", "DFC", "Boca Juniors"),
            Player("Tripichio", "LD", "San Lorenzo"),
            Player("Armani", "POR", "River Plate")
        )
    )

    val players: StateFlow<List<Player>> = _players.asStateFlow()
}
