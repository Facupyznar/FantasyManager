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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fantasy.R
import com.example.fantasy.ui.theme.FantasyTheme
import com.example.fantasy.ui.theme.FieldBackgroundDark
import com.example.fantasy.ui.theme.FieldContent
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
    val tabs = listOf(
        stringResource(R.string.results_tab_real_matches),
        stringResource(R.string.results_tab_user_ranking)
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FieldBackgroundDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FieldBackgroundDark)
                .padding(innerPadding)
        ) {
            Text(
                text = stringResource(R.string.results_title),
                color = FieldContent,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
            )

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = FieldBackgroundDark,
                contentColor = ResultsAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = ResultsAccent
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        selectedContentColor = ResultsAccent,
                        unselectedContentColor = FieldContent.copy(alpha = 0.6f)
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> RealMatchesList(realMatches = realMatches)
                else -> UserRankingList(userRanking = userRanking)
            }
        }
    }
}

@Composable
private fun RealMatchesList(realMatches: List<RealMatchUiModel>) {
    val matchesByDate = realMatches
        .groupBy { it.matchday }
        .toSortedMap(compareByDescending { it })

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        matchesByDate.forEach { (matchday, matches) ->
            item(key = "matchday_$matchday") {
                MatchdayHeader(matchday = matchday)
            }
            itemsIndexed(
                items = matches,
                key = { index, match -> "${matchday}_${match.homeTeam}_${match.awayTeam}_$index" }
            ) { _, match ->
                MatchCard(match = match)
            }
        }
    }
}

@Composable
private fun MatchdayHeader(matchday: Int) {
    Text(
        text = stringResource(R.string.results_matchday_title, matchday),
        color = ResultsAccent,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp, start = 4.dp)
    )
}

@Composable
private fun MatchCard(match: RealMatchUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ResultsCardColor),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = stringResource(R.string.results_home_team_icon_description),
                    tint = ResultsAccent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = match.homeTeam,
                    color = FieldContent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = match.homeGoals.toString(),
                    color = ResultsAccent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(24.dp)
                )
            }

            Text(
                text = stringResource(R.string.results_match_separator),
                color = FieldContent.copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = match.awayGoals.toString(),
                    color = ResultsAccent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(24.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = match.awayTeam,
                    color = FieldContent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = stringResource(R.string.results_away_team_icon_description),
                    tint = ResultsAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun UserRankingList(userRanking: List<UserRankingUiModel>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(userRanking) { user ->
            RankingCard(user = user)
        }
    }
}

@Composable
private fun RankingCard(user: UserRankingUiModel) {
    val containerColor = if (user.isCurrentUser) CurrentUserBackground else ResultsCardColor
    val borderColor = if (user.isCurrentUser) ResultsAccent else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = user.position.toString(),
                color = ResultsAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.size(28.dp)
            )

            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AvatarBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (user.position == 1) Icons.Default.EmojiEvents else Icons.Default.Star,
                    contentDescription = stringResource(R.string.results_user_avatar_description),
                    tint = ResultsAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = user.userName,
                color = FieldContent,
                fontSize = 16.sp,
                fontWeight = if (user.isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )

            Text(
                text = stringResource(R.string.results_points_value, user.matchdayPoints),
                color = ResultsAccent,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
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

private val ResultsAccent = Color(0xFFE9F76B)
private val ResultsCardColor = Color(0xFF171B18)
private val AvatarBackground = Color(0xFF232925)
private val CurrentUserBackground = Color(0xFF3E9D4A)
