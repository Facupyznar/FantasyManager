package com.example.fantasy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.fantasy.R
import com.example.fantasy.data.model.Player
import com.example.fantasy.ui.theme.FantasyDimens
import com.example.fantasy.ui.theme.FantasyTheme
import com.example.fantasy.ui.theme.FieldBorder
import com.example.fantasy.ui.theme.FieldGrassDark
import com.example.fantasy.ui.theme.FieldGrassLight
import com.example.fantasy.ui.theme.FieldLines
import com.example.fantasy.ui.theme.FantasyThemeExtras
import com.example.fantasy.ui.theme.PlayerAvatarBackground
import com.example.fantasy.ui.theme.PositionAttack
import com.example.fantasy.ui.theme.PositionDefense
import com.example.fantasy.ui.theme.PositionGoalkeeper
import com.example.fantasy.ui.theme.PositionMidfield
import com.example.fantasy.ui.theme.PositionUnknown
import com.example.fantasy.ui.theme.TeamBocaPrimary
import com.example.fantasy.ui.theme.TeamBocaSecondary
import com.example.fantasy.ui.theme.TeamFallbackPrimary
import com.example.fantasy.ui.theme.TeamFallbackSecondary
import com.example.fantasy.ui.theme.TeamIndependientePrimary
import com.example.fantasy.ui.theme.TeamIndependienteSecondary
import com.example.fantasy.ui.theme.TeamRacingPrimary
import com.example.fantasy.ui.theme.TeamRacingSecondary
import com.example.fantasy.ui.theme.TeamRiverPrimary
import com.example.fantasy.ui.theme.TeamRiverSecondary
import com.example.fantasy.ui.theme.TeamSanLorenzoPrimary
import com.example.fantasy.ui.theme.TeamSanLorenzoSecondary
import com.example.fantasy.ui.viewmodel.PlayerUiState
import com.example.fantasy.ui.viewmodel.PlayerViewModel
import com.example.fantasy.ui.viewmodel.TeamSlot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTeamRoute(
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTeam by viewModel.selectedTeam.collectAsState()
    var activeSlot by remember { mutableStateOf<TeamSlot?>(null) }

    val availablePlayers = activeSlot?.let(viewModel::getAvailablePlayersForSlot).orEmpty()

    MyTeamScreen(
        uiState = uiState,
        selectedTeam = selectedTeam,
        activeSlot = activeSlot,
        availablePlayers = availablePlayers,
        onSlotClick = { activeSlot = it },
        onDismissSheet = { activeSlot = null },
        onSelectPlayer = { slot, player ->
            viewModel.selectPlayer(slot, player)
            activeSlot = null
        },
        onRemovePlayer = { slot ->
            viewModel.removePlayer(slot)
            activeSlot = null
        },
        onSaveTeam = viewModel::saveTeam,
        onRetry = viewModel::loadInitialMarket
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTeamScreen(
    uiState: PlayerUiState,
    selectedTeam: Map<TeamSlot, Player?>,
    activeSlot: TeamSlot?,
    availablePlayers: List<Player>,
    onSlotClick: (TeamSlot) -> Unit,
    onDismissSheet: () -> Unit,
    onSelectPlayer: (TeamSlot, Player) -> Unit,
    onRemovePlayer: (TeamSlot) -> Unit,
    onSaveTeam: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPoints = selectedTeam.values.filterNotNull().sumOf(::playerPoints)
    val uiColors = FantasyThemeExtras.colors

    ScreenBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TeamHeader(totalPoints = totalPoints)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(640.dp)
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        rotationX = 18f
                        cameraDistance = 12f * density
                    }
            ) {
                FieldBackground()
                FormationOverlay(
                    selectedTeam = selectedTeam,
                    onSlotClick = onSlotClick
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSaveTeam,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = stringResource(R.string.my_team_button))
            }
        }
    }

    if (activeSlot != null) {
        TransferMarketSheet(
            slot = activeSlot,
            uiState = uiState,
            players = availablePlayers,
            selectedPlayer = selectedTeam[activeSlot],
            onDismiss = onDismissSheet,
            onSelectPlayer = { onSelectPlayer(activeSlot, it) },
            onRemovePlayer = { onRemovePlayer(activeSlot) },
            onRetry = onRetry
        )
    }
}

@Composable
private fun TeamHeader(totalPoints: Int) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.my_team_title),
                color = colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                text = stringResource(R.string.my_team_subtitle),
                color = colorScheme.onBackground.copy(alpha = 0.68f),
                fontSize = 14.sp
            )
        }

        Surface(
            color = ScoreCardBackground,
            shape = RoundedCornerShape(18.dp),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.my_team_points_label),
                    color = colorScheme.onSurface.copy(alpha = 0.55f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = totalPoints.toString(),
                    color = uiColors.accent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TransferMarketSheet(
    slot: TeamSlot,
    uiState: PlayerUiState,
    players: List<Player>,
    selectedPlayer: Player?,
    onDismiss: () -> Unit,
    onSelectPlayer: (Player) -> Unit,
    onRemovePlayer: () -> Unit,
    onRetry: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors
    var query by rememberSaveable(slot.name) { mutableStateOf("") }
    val allFilter = stringResource(R.string.my_team_filter_all)
    var selectedFilter by rememberSaveable(slot.name) { mutableStateOf(allFilter) }
    val filters = remember(slot, allFilter) { listOf(allFilter) + slot.allowedPositions.distinct() }

    val filteredPlayers = remember(players, query, selectedFilter) {
        players.filter { player ->
            val matchesFilter = selectedFilter == allFilter || player.position == selectedFilter
            val searchable = "${player.name} ${player.team}".lowercase()
            matchesFilter && searchable.contains(query.trim().lowercase())
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.background,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FantasyDimens.screenHorizontalPadding, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = uiColors.overlaySubtle,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = colorScheme.onBackground,
                        modifier = Modifier
                            .size(42.dp)
                            .padding(10.dp)
                            .clickable(onClick = onDismiss)
                    )
                }

                Text(
                    text = stringResource(R.string.my_team_market_screen_title),
                    color = colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.market_bank_label),
                        color = colorScheme.onBackground.copy(alpha = 0.45f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.market_bank_value),
                        color = uiColors.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.my_team_market_title, stringResource(slot.labelRes)),
                color = colorScheme.onBackground,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = stringResource(R.string.market_search_placeholder),
                        color = colorScheme.onBackground.copy(alpha = 0.35f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = uiColors.overlaySubtle,
                    unfocusedContainerColor = uiColors.overlaySubtle,
                    focusedBorderColor = uiColors.overlayStrong,
                    unfocusedBorderColor = uiColors.overlayMedium,
                    focusedTextColor = colorScheme.onBackground,
                    unfocusedTextColor = colorScheme.onBackground,
                    cursorColor = uiColors.accent
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    AssistChip(
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isSelected) uiColors.accent else uiColors.overlaySubtle,
                            labelColor = if (isSelected) colorScheme.onPrimary else colorScheme.onBackground
                        ),
                        border = AssistChipDefaults.assistChipBorder(
                            enabled = true,
                            borderColor = if (isSelected) uiColors.accent else uiColors.overlayMedium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (selectedPlayer != null) {
                Button(
                    onClick = onRemovePlayer,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(text = stringResource(R.string.my_team_remove_player))
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            when (uiState) {
                PlayerUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = uiColors.accent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.my_team_loading),
                            color = colorScheme.onBackground
                        )
                    }
                }

                is PlayerUiState.Error -> {
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = uiState.message,
                            color = colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRetry, shape = RoundedCornerShape(18.dp)) {
                            Text(text = stringResource(R.string.my_team_retry))
                        }
                    }
                }

                is PlayerUiState.Success -> {
                    if (filteredPlayers.isEmpty()) {
                        Text(
                            text = stringResource(R.string.my_team_no_players),
                            color = colorScheme.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(
                                items = filteredPlayers,
                                key = { "${it.team}_${it.name}_${it.position}" }
                            ) { player ->
                                PlayerMarketItem(
                                    player = player,
                                    onClick = { onSelectPlayer(player) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerMarketItem(
    player: Player,
    onClick: () -> Unit
) {
    val (primary, secondary) = teamColors(player.team)
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable(onClick = onClick),
        color = FantasyThemeExtras.colors.card,
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(primary, secondary))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = shortTeamName(player.team),
                    color = colorScheme.onPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = positionColor(player.position).copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = player.position,
                            color = positionColor(player.position),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = player.team,
                        color = colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = playerPrice(player),
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = FantasyThemeExtras.colors.secondaryAccent,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = colorScheme.onPrimary,
                        modifier = Modifier
                            .size(36.dp)
                            .padding(6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val uiColors = FantasyThemeExtras.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(uiColors.background)
    ) {
        Image(
            painter = painterResource(id = R.drawable.fondo_estadio),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(uiColors.stadiumOverlay)
        ) {
            content()
        }
    }
}

@Composable
fun FieldBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(FantasyDimens.fieldCornerRadius))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(FieldGrassLight, FieldGrassDark)
                )
            )
            .border(
                FantasyDimens.fieldBorderWidth,
                FieldBorder,
                RoundedCornerShape(FantasyDimens.fieldCornerRadius)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stroke = FantasyDimens.fieldLineWidth.toPx()

            drawLine(FieldLines, Offset(0f, h / 2), Offset(w, h / 2), strokeWidth = stroke)
            drawCircle(FieldLines, radius = w * 0.16f, center = Offset(w / 2, h / 2), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.2f, 0f), Size(w * 0.6f, h * 0.16f), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.2f, h * 0.84f), Size(w * 0.6f, h * 0.16f), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.36f, 0f), Size(w * 0.28f, h * 0.08f), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.36f, h * 0.92f), Size(w * 0.28f, h * 0.08f), style = Stroke(stroke))
        }
    }
}

@Composable
fun FormationOverlay(
    selectedTeam: Map<TeamSlot, Player?>,
    onSlotClick: (TeamSlot) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = FantasyDimens.playerSectionVerticalPadding),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TacticalRow(
            slots = listOf(TeamSlot.EI, TeamSlot.DC, TeamSlot.ED),
            selectedTeam = selectedTeam,
            lineOffset = LineOffsets.forwards,
            onSlotClick = onSlotClick
        )
        TacticalRow(
            slots = listOf(TeamSlot.MC, TeamSlot.MCD, TeamSlot.MCO),
            selectedTeam = selectedTeam,
            lineOffset = LineOffsets.midfielders,
            onSlotClick = onSlotClick
        )
        TacticalRow(
            slots = listOf(TeamSlot.LI, TeamSlot.DFC1, TeamSlot.DFC2, TeamSlot.LD),
            selectedTeam = selectedTeam,
            lineOffset = LineOffsets.defenders,
            onSlotClick = onSlotClick
        )
        SlotItem(
            slot = TeamSlot.POR,
            player = selectedTeam[TeamSlot.POR],
            modifier = Modifier.offset(LineOffsets.goalkeeper.x, LineOffsets.goalkeeper.y),
            onClick = { onSlotClick(TeamSlot.POR) }
        )
    }
}

@Composable
private fun TacticalRow(
    slots: List<TeamSlot>,
    selectedTeam: Map<TeamSlot, Player?>,
    lineOffset: DpOffset,
    onSlotClick: (TeamSlot) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = lineOffset.x, y = lineOffset.y),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        slots.forEach { slot ->
            val playerOffset = PlayerOffsets.forSlot(slot)
            SlotItem(
                slot = slot,
                player = selectedTeam[slot],
                modifier = Modifier.offset(playerOffset.x, playerOffset.y),
                onClick = { onSlotClick(slot) }
            )
        }
    }
}

@Composable
private fun SlotItem(
    slot: TeamSlot,
    player: Player?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (player == null) {
        EmptySlot(
            slot = slot,
            modifier = modifier,
            onClick = onClick
        )
    } else {
        PlayerFicha(
            player = player,
            modifier = modifier.clickable(onClick = onClick)
        )
    }
}

@Composable
private fun EmptySlot(
    slot: TeamSlot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(uiColors.overlayMedium)
                    .border(1.dp, uiColors.overlayStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
            Text(
                text = stringResource(R.string.my_team_slot_add),
                color = colorScheme.onBackground,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = uiColors.labelBackground,
            shape = RoundedCornerShape(999.dp)
        ) {
            Text(
                text = stringResource(slot.labelRes),
                color = colorScheme.onBackground,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
fun PlayerFicha(
    player: Player,
    modifier: Modifier = Modifier
) {
    val (primary, secondary) = teamColors(player.team)
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(FantasyDimens.playerImageSize + 4.dp)
                    .clip(CircleShape)
                    .background(uiColors.overlayMedium)
                    .border(1.dp, uiColors.overlayStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = "https://ui-avatars.com/api/?name=${player.name.replace(" ", "+")}&background=0F1210&color=ffffff&size=128",
                    contentDescription = stringResource(R.string.player_image_description, player.name),
                    modifier = Modifier
                        .size(FantasyDimens.playerImageSize)
                        .clip(CircleShape)
                        .background(PlayerAvatarBackground),
                    contentScale = ContentScale.Crop
                )
            }

            Surface(
                modifier = Modifier.offset(x = 6.dp, y = (-6).dp),
                color = positionColor(player.position),
                shape = CircleShape
            ) {
                Text(
                    text = playerPoints(player).toString(),
                    color = colorScheme.onPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }

            Box(
                modifier = Modifier
                    .offset(x = (-8).dp, y = 46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(primary, secondary)))
            ) {
                Text(
                    text = shortTeamName(player.team),
                    color = colorScheme.onPrimary,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = uiColors.labelBackground,
            shape = RoundedCornerShape(999.dp)
        ) {
            Text(
                text = player.name.uppercase(),
                color = colorScheme.onBackground,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MyTeamScreenPreview() {
    FantasyTheme(dynamicColor = false) {
        MyTeamScreen(
            uiState = PlayerUiState.Success(
                listOf(
                    Player(1, "Mastantuono", "EI", "River Plate"),
                    Player(2, "Armani", "POR", "River Plate"),
                    Player(3, "Braida", "MC", "San Lorenzo")
                )
            ),
            selectedTeam = mapOf(
                TeamSlot.EI to Player(1, "Mastantuono", "EI", "River Plate"),
                TeamSlot.DC to null,
                TeamSlot.ED to null,
                TeamSlot.MC to Player(3, "Braida", "MC", "San Lorenzo"),
                TeamSlot.MCD to null,
                TeamSlot.MCO to null,
                TeamSlot.LI to null,
                TeamSlot.DFC1 to null,
                TeamSlot.DFC2 to null,
                TeamSlot.LD to null,
                TeamSlot.POR to Player(2, "Armani", "POR", "River Plate")
            ),
            activeSlot = null,
            availablePlayers = emptyList(),
            onSlotClick = {},
            onDismissSheet = {},
            onSelectPlayer = { _, _ -> },
            onRemovePlayer = {},
            onSaveTeam = {},
            onRetry = {}
        )
    }
}

private fun playerPoints(player: Player): Int =
    ((player.name.length * 7) + player.team.length + player.position.length * 3) % 18 + 5

private fun playerPrice(player: Player): String {
    val rawValue = (((player.name.length * 11) + player.team.length * 3) % 90 + 55) / 10.0
    return "$" + String.format("%.1fM", rawValue)
}

private fun teamColors(team: String): Pair<Color, Color> = when (team) {
    "River Plate" -> TeamRiverPrimary to TeamRiverSecondary
    "Boca Juniors" -> TeamBocaPrimary to TeamBocaSecondary
    "Racing Club" -> TeamRacingPrimary to TeamRacingSecondary
    "Independiente" -> TeamIndependientePrimary to TeamIndependienteSecondary
    "San Lorenzo" -> TeamSanLorenzoPrimary to TeamSanLorenzoSecondary
    else -> TeamFallbackPrimary to TeamFallbackSecondary
}

private fun shortTeamName(team: String): String = when (team) {
    "River Plate" -> "RIV"
    "Boca Juniors" -> "BOC"
    "Racing Club" -> "RAC"
    "Independiente" -> "IND"
    "San Lorenzo" -> "CASLA"
    else -> team.take(3).uppercase()
}

private fun positionColor(position: String): Color = when (position) {
    "POR" -> PositionGoalkeeper
    "LI", "DFC", "LD" -> PositionDefense
    "MC", "MCD", "MCO" -> PositionMidfield
    "EI", "DC", "ED" -> PositionAttack
    else -> PositionUnknown
}

private object LineOffsets {
    val forwards = DpOffset(x = 0.dp, y = 44.dp)
    val midfielders = DpOffset(x = 0.dp, y = 70.dp)
    val defenders = DpOffset(x = 0.dp, y = 62.dp)
    val goalkeeper = DpOffset(x = 0.dp, y = 6.dp)
}

private object PlayerOffsets {
    private val offsets = mapOf(
        TeamSlot.EI to DpOffset(x = 0.dp, y = 0.dp),
        TeamSlot.DC to DpOffset(x = -10.dp, y = -36.dp),
        TeamSlot.ED to DpOffset(x = 0.dp, y = 0.dp),
        TeamSlot.MC to DpOffset(x = 4.dp, y = 0.dp),
        TeamSlot.MCD to DpOffset(x = 0.dp, y = -42.dp),
        TeamSlot.MCO to DpOffset(x = -4.dp, y = 0.dp),
        TeamSlot.LI to DpOffset(x = 0.dp, y = -18.dp),
        TeamSlot.DFC1 to DpOffset(x = 0.dp, y = 0.dp),
        TeamSlot.DFC2 to DpOffset(x = 0.dp, y = 0.dp),
        TeamSlot.LD to DpOffset(x = 0.dp, y = -18.dp),
        TeamSlot.POR to DpOffset(x = 0.dp, y = 0.dp)
    )

    fun forSlot(slot: TeamSlot): DpOffset = offsets[slot] ?: DpOffset(0.dp, 0.dp)
}

private val ScoreCardBackground
    @Composable get() = FantasyThemeExtras.colors.card
