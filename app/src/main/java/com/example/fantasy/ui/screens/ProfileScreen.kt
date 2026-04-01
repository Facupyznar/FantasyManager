package com.example.fantasy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fantasy.R
import com.example.fantasy.ui.theme.FieldBackgroundDark
import com.example.fantasy.ui.theme.FieldContent
import com.example.fantasy.ui.theme.FantasyTheme
import com.example.fantasy.ui.viewmodel.ProfileUiState
import com.example.fantasy.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileRoute(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    ProfileScreen(uiState = uiState, modifier = modifier)
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FieldBackgroundDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FieldBackgroundDark)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                color = FieldContent,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            AvatarSection()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = uiState.name,
                color = FieldContent,
                fontSize = 24.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MorfiCardColor),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = uiState.rank,
                    color = MorfiAccent,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.profile_total_points),
                    value = uiState.totalPoints.toString()
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.profile_global_position),
                    value = uiState.globalPosition.toString()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            InfoCard(
                label = stringResource(R.string.profile_rank_label),
                value = uiState.rank
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorfiAccent,
                    contentColor = FieldBackgroundDark
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = stringResource(R.string.profile_edit_button))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorfiDanger,
                    contentColor = FieldContent
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(text = stringResource(R.string.profile_logout_button))
            }
        }
    }
}

@Composable
private fun AvatarSection() {
    Box(
        modifier = Modifier
            .size(132.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(MorfiAccent, MorfiAccentSecondary)
                ),
                shape = CircleShape
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(FieldBackgroundDark)
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(R.string.profile_avatar_content_description),
                tint = MorfiAccent,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MorfiCardColor),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = FieldContent.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                color = MorfiAccent,
                fontSize = 30.sp
            )
        }
    }
}

@Composable
private fun InfoCard(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MorfiCardColor),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Text(
                text = label,
                color = FieldContent.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = FieldContent,
                fontSize = 20.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    FantasyTheme(dynamicColor = false) {
        ProfileScreen(
            uiState = ProfileUiState(
                name = "Facundo Pyznar",
                rank = "MVP del Clausura",
                totalPoints = 1248,
                globalPosition = 37
            )
        )
    }
}

private val MorfiAccent = Color(0xFFE9F76B)
private val MorfiAccentSecondary = Color(0xFF7FEA63)
private val MorfiCardColor = Color(0xFF171B18)
private val MorfiDanger = Color(0x66D9544D)
