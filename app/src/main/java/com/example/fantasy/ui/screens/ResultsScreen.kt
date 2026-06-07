package com.example.fantasy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fantasy.R
import com.example.fantasy.ui.theme.FantasyDimens
import com.example.fantasy.ui.theme.FantasyTheme
import com.example.fantasy.ui.theme.FantasyThemeExtras
import com.example.fantasy.ui.theme.TeamBocaPrimary
import com.example.fantasy.ui.theme.TeamBocaSecondary
import com.example.fantasy.ui.theme.TeamFallbackDeep
import com.example.fantasy.ui.theme.TeamFallbackPrimary
import com.example.fantasy.ui.theme.TeamIndependientePrimary
import com.example.fantasy.ui.theme.TeamIndependienteSecondary
import com.example.fantasy.ui.theme.TeamRacingPrimary
import com.example.fantasy.ui.theme.TeamRacingSecondary
import com.example.fantasy.ui.theme.TeamRiverPrimary
import com.example.fantasy.ui.theme.TeamRiverSecondary
import com.example.fantasy.ui.theme.TeamSanLorenzoPrimary
import com.example.fantasy.ui.theme.TeamSanLorenzoSecondary
import com.example.fantasy.ui.viewmodel.RealMatchUiModel
import com.example.fantasy.ui.viewmodel.ResultsViewModel
import com.example.fantasy.ui.viewmodel.UserRankingUiModel

@Composable
fun ResultsRoute(
    modifier: Modifier = Modifier,
    viewModel: ResultsViewModel = hiltViewModel()
) {
    val realMatches by viewModel.realMatches.collectAsState()
    val userRanking by viewModel.userRanking.collectAsState()
    ResultsScreen(
        realMatches = realMatches,
        userRanking = userRanking,
        modifier = modifier
    )
}

@Composable
fun ResultsScreen(
    realMatches: List<RealMatchUiModel>,
    userRanking: List<UserRankingUiModel>,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .padding(innerPadding)
        ) {
            ResultsHeader()

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = colorScheme.background,
                contentColor = ResultsAccent,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = ResultsAccent
                    )
                }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    selectedContentColor = colorScheme.onBackground,
                    unselectedContentColor = colorScheme.onBackground.copy(alpha = 0.45f),
                    text = { Text(stringResource(R.string.results_tab_matches), fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    selectedContentColor = colorScheme.onBackground,
                    unselectedContentColor = colorScheme.onBackground.copy(alpha = 0.45f),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (selectedTabIndex == 1) ResultsAccent else colorScheme.onBackground.copy(alpha = 0.45f)
                        )
                    },
                    text = { Text(stringResource(R.string.results_tab_ranking), fontWeight = FontWeight.SemiBold) }
                )
            }

            if (selectedTabIndex == 0) {
                RealMatchesList(realMatches)
            } else {
                UserRankingList(userRanking)
            }
        }
    }
}

@Composable
private fun ResultsHeader() {
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FantasyDimens.screenHorizontalPadding, vertical = FantasyDimens.screenVerticalPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(FantasyDimens.iconButtonSize))
        Text(
            text = stringResource(R.string.results_title),
            color = colorScheme.onBackground,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .size(FantasyDimens.iconButtonSize)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(uiColors.overlaySubtle)
                .border(1.dp, uiColors.overlayMedium, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun RealMatchesList(realMatches: List<RealMatchUiModel>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = FantasyDimens.contentPadding, vertical = FantasyDimens.contentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(realMatches) { match ->
            MatchCard(match)
        }
    }
}

@Composable
private fun MatchCard(match: RealMatchUiModel) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ResultsCardColor),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(FantasyDimens.cardCornerRadius)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamSide(
                team = match.homeTeam,
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier.padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(FantasyDimens.pillCornerRadius))
                        .background(ResultsAccent.copy(alpha = 0.12f))
                ) {
                    Text(
                        text = stringResource(R.string.results_matchday_title, match.matchday),
                        color = ResultsAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = FantasyDimens.matchdayChipHorizontal,
                            vertical = FantasyDimens.matchdayChipVertical
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = match.homeGoals.toString(),
                        color = colorScheme.onSurface,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = stringResource(R.string.results_score_separator),
                        color = colorScheme.onSurface.copy(alpha = 0.35f),
                        fontSize = 24.sp,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    Text(
                        text = match.awayGoals.toString(),
                        color = colorScheme.onSurface,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.results_match_status_final),
                    color = colorScheme.onSurface.copy(alpha = 0.45f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            TeamSide(
                team = match.awayTeam,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TeamSide(
    team: String,
    modifier: Modifier = Modifier
) {
    val colors = resultTeamColors(team)
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(FantasyDimens.resultTeamBadgeSize)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(Brush.linearGradient(colors))
                .border(1.dp, uiColors.overlayMedium, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = resultTeamInitials(team),
                color = colorScheme.onPrimary,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                fontSize = 13.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = team,
            color = colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun UserRankingList(userRanking: List<UserRankingUiModel>) {
    val colorScheme = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = FantasyDimens.contentPadding, vertical = FantasyDimens.contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.results_global_league),
                    color = colorScheme.onSurface.copy(alpha = 0.55f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(FantasyDimens.pillCornerRadius))
                        .background(ResultsAccent.copy(alpha = 0.12f))
                ) {
                    Text(
                        text = stringResource(R.string.results_current_matchday),
                        color = ResultsAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = FantasyDimens.matchdayChipHorizontal,
                            vertical = FantasyDimens.matchdayChipVertical
                        )
                    )
                }
            }
        }

        items(userRanking) { user ->
            RankingCard(user)
        }
    }
}

@Composable
private fun RankingCard(user: UserRankingUiModel) {
    val isCurrentUser = user.isCurrentUser
    val colorScheme = MaterialTheme.colorScheme
    val uiColors = FantasyThemeExtras.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isCurrentUser) 1.5.dp else 0.dp,
                color = if (isCurrentUser) CurrentUserBorder else Color.Transparent,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) CurrentUserCard else ResultsCardColor
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = user.position.toString(),
                color = if (user.position <= 3) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.45f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.width(28.dp)
            )

            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(FantasyDimens.rankingAvatarSize)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(uiColors.overlaySubtle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (user.position == 1) Icons.Default.EmojiEvents else Icons.Default.Star,
                    contentDescription = null,
                    tint = ResultsAccent
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = user.userName,
                    color = colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Medium
                )
                if (isCurrentUser) {
                    Text(
                        text = stringResource(R.string.results_current_user_position),
                        color = CurrentUserBorder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = user.matchdayPoints.toString(),
                    color = if (isCurrentUser) colorScheme.onSurface else ResultsAccent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = stringResource(R.string.results_points_abbreviation),
                    color = colorScheme.onSurface.copy(alpha = 0.45f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultsScreenPreview() {
    FantasyTheme(dynamicColor = false) {
        ResultsScreen(
            realMatches = listOf(
                RealMatchUiModel(3, "River Plate", "Racing Club", 2, 1),
                RealMatchUiModel(3, "Boca Juniors", "San Lorenzo", 1, 1),
                RealMatchUiModel(2, "Independiente", "Estudiantes", 3, 2)
            ),
            userRanking = listOf(
                UserRankingUiModel(1, "La Maquina", 86, false),
                UserRankingUiModel(2, "Facundo Pyznar", 81, true),
                UserRankingUiModel(3, "Pipa FC", 77, false)
            )
        )
    }
}

private fun resultTeamInitials(team: String): String = team
    .split(" ")
    .take(2)
    .joinToString("") { it.take(1).uppercase() }

private fun resultTeamColors(team: String): List<Color> = when (team) {
    "River Plate" -> listOf(TeamRiverPrimary, TeamRiverSecondary)
    "Boca Juniors" -> listOf(TeamBocaPrimary, TeamBocaSecondary)
    "Racing Club" -> listOf(TeamRacingPrimary, TeamRacingSecondary)
    "Independiente" -> listOf(TeamIndependientePrimary, TeamIndependienteSecondary)
    "San Lorenzo" -> listOf(TeamSanLorenzoPrimary, TeamSanLorenzoSecondary)
    else -> listOf(TeamFallbackPrimary, TeamFallbackDeep)
}

private val ResultsAccent
    @Composable get() = FantasyThemeExtras.colors.accent

private val ResultsCardColor
    @Composable get() = FantasyThemeExtras.colors.card

private val CurrentUserCard
    @Composable get() = FantasyThemeExtras.colors.highlightCard

private val CurrentUserBorder
    @Composable get() = FantasyThemeExtras.colors.highlightBorder
