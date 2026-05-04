package com.example.fantasy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fantasy.R
import com.example.fantasy.data.model.Player
import com.example.fantasy.ui.theme.FantasyTheme
import com.example.fantasy.ui.theme.FantasyThemeExtras
import com.example.fantasy.ui.viewmodel.MarketUiState
import com.example.fantasy.ui.viewmodel.MarketViewModel

@Composable
fun MarketRoute(
    modifier: Modifier = Modifier,
    viewModel: MarketViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    MarketScreen(
        uiState = uiState,
        onRetry = viewModel::loadPlayers,
        modifier = modifier
    )
}

@Composable
fun MarketScreen(
    uiState: MarketUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            when (uiState) {
                MarketUiState.Loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = uiColors.accent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.market_loading),
                            color = colorScheme.onBackground
                        )
                    }
                }

                is MarketUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.market_error),
                            color = colorScheme.onBackground,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.message,
                            color = colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = uiColors.accent,
                                contentColor = colorScheme.onPrimary
                            )
                        ) {
                            Text(text = stringResource(R.string.market_retry))
                        }
                    }
                }

                is MarketUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = stringResource(R.string.market_title),
                            color = colorScheme.onBackground,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                R.string.market_subtitle,
                                uiState.players.size
                            ),
                            color = colorScheme.onBackground.copy(alpha = 0.72f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.players,
                                key = { "${it.team}_${it.name}_${it.position}" }
                            ) { player ->
                                MarketPlayerCard(player = player)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketPlayerCard(player: Player) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = uiColors.card),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = player.name,
                color = colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = player.team,
                color = uiColors.accent,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (player.position.isBlank()) {
                    stringResource(R.string.market_position_unknown)
                } else {
                    player.position
                },
                color = colorScheme.onSurface.copy(alpha = 0.72f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MarketScreenPreview() {
    FantasyTheme(dynamicColor = false) {
        MarketScreen(
            uiState = MarketUiState.Success(
                listOf(
                    Player(id = 1, name = "Edinson Cavani", position = "Attacker", team = "Boca Juniors"),
                    Player(id = 2, name = "Franco Armani", position = "Goalkeeper", team = "River Plate")
                )
            ),
            onRetry = {}
        )
    }
}
