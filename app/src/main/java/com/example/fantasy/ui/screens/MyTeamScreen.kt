package com.example.fantasy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.fantasy.ui.theme.FieldBackgroundDark
import com.example.fantasy.ui.theme.FieldBorder
import com.example.fantasy.ui.theme.FieldContent
import com.example.fantasy.ui.theme.FieldGrassDark
import com.example.fantasy.ui.theme.FieldGrassLight
import com.example.fantasy.ui.theme.FieldLines
import com.example.fantasy.ui.theme.PlayerAvatarBackground
import com.example.fantasy.ui.theme.PlayerBadgeBorder
import com.example.fantasy.ui.theme.PlayerLabelBackground
import com.example.fantasy.ui.theme.PlayerPointsBackground
import com.example.fantasy.ui.theme.StadiumOverlay
import com.example.fantasy.ui.viewmodel.PlayerViewModel

@Composable
fun MyTeamRoute(
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val players by viewModel.players.collectAsState()
    MyTeamScreen(players = players)
}

@Composable
fun MyTeamScreen(
    players: List<Player>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FieldBackgroundDark)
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
                .background(StadiumOverlay)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.my_team_title),
                    color = FieldContent,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(top = FantasyDimens.screenVerticalPadding)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FantasyDimens.fieldHeight)
                        .padding(FantasyDimens.contentPadding)
                        .graphicsLayer {
                            rotationX = 15f
                            cameraDistance = 12f * density
                        }
                ) {
                    FieldBackground()
                    FormationOverlay(players)
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {},
                    modifier = Modifier.padding(
                        start = FantasyDimens.contentPadding,
                        end = FantasyDimens.contentPadding,
                        bottom = FantasyDimens.screenVerticalPadding
                    )
                ) {
                    Text(text = stringResource(R.string.my_team_button))
                }
            }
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
            drawCircle(FieldLines, radius = w * 0.15f, center = Offset(w / 2, h / 2), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.2f, 0f), Size(w * 0.6f, h * 0.15f), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.2f, h * 0.85f), Size(w * 0.6f, h * 0.15f), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.35f, 0f), Size(w * 0.3f, h * 0.07f), style = Stroke(stroke))
            drawRect(FieldLines, Offset(w * 0.35f, h * 0.93f), Size(w * 0.3f, h * 0.07f), style = Stroke(stroke))
        }
    }
}

@Composable
fun FormationOverlay(players: List<Player>) {
    val forwards = players.filter { it.position in listOf("EI", "DC", "ED") }
    val mids = players.filter { it.position in listOf("MC", "MCD", "MCO") }
    val defs = players.filter { it.position in listOf("LI", "DFC", "LD") }
    val gk = players.firstOrNull { it.position == "POR" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = FantasyDimens.playerSectionVerticalPadding),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(
                    x = LineOffsets.forwards.x,
                    y = LineOffsets.forwards.y
                ),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            forwards.forEach { player ->
                val playerOffset = PlayerOffsets.forPlayer(player.name)
                PlayerFicha(
                    player = player,
                    modifier = Modifier.offset(
                        x = playerOffset.x,
                        y = playerOffset.y
                    )
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(
                    x = LineOffsets.midfielders.x,
                    y = LineOffsets.midfielders.y
                ),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            mids.forEach { player ->
                val playerOffset = PlayerOffsets.forPlayer(player.name)
                PlayerFicha(
                    player = player,
                    modifier = Modifier.offset(
                        x = playerOffset.x,
                        y = playerOffset.y
                    )
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(
                    x = LineOffsets.defenders.x,
                    y = LineOffsets.defenders.y
                ),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            defs.forEach { player ->
                val playerOffset = PlayerOffsets.forPlayer(player.name)
                PlayerFicha(
                    player = player,
                    modifier = Modifier.offset(
                        x = playerOffset.x,
                        y = playerOffset.y
                    )
                )
            }
        }
        gk?.let { player ->
            val lineOffset = LineOffsets.goalkeeper
            val playerOffset = PlayerOffsets.forPlayer(player.name)
            PlayerFicha(
                player = player,
                modifier = Modifier.offset(
                    x = lineOffset.x + playerOffset.x,
                    y = lineOffset.y + playerOffset.y
                )
            )
        }
    }
}

@Composable
fun PlayerFicha(
    player: Player,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            AsyncImage(
                model = "https://ui-avatars.com/api/?name=${player.name}&background=random&size=128",
                contentDescription = stringResource(R.string.player_image_description, player.name),
                modifier = Modifier
                    .size(FantasyDimens.playerImageSize)
                    .clip(CircleShape)
                    .background(PlayerAvatarBackground)
                    .border(FantasyDimens.playerImageBorder, PlayerBadgeBorder, CircleShape),
                contentScale = ContentScale.Crop
            )

            Surface(
                modifier = Modifier.offset(y = FantasyDimens.playerPointsOffset),
                color = PlayerPointsBackground,
                shape = CircleShape,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = stringResource(R.string.player_points_value),
                    color = FieldContent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = FantasyDimens.playerPointsHorizontalPadding)
                )
            }
        }

        Spacer(modifier = Modifier.height(FantasyDimens.playerInfoSpacing))

        Surface(
            color = PlayerLabelBackground,
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(
                text = player.name.uppercase(),
                color = FieldContent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    horizontal = FantasyDimens.playerNameHorizontalPadding,
                    vertical = FantasyDimens.playerNameVerticalPadding
                )
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MyTeamScreenPreview() {
    FantasyTheme(dynamicColor = false) {
        MyTeamScreen(
            players = listOf(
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
    }
}

private object LineOffsets {
    val forwards = DpOffset(x = 0.dp, y = 50.dp)
    val midfielders = DpOffset(x = 0.dp, y = 80.dp)
    val defenders = DpOffset(x = 0.dp, y = 70.dp)
    val goalkeeper = DpOffset(x = 0.dp, y = 10.dp)
}

private object PlayerOffsets {
    private val offsets = mapOf(
        "Mastantuono" to DpOffset(x = 0.dp, y = 0.dp),
        "Borja" to DpOffset(x = -10.dp, y = -40.dp),
        "Mura" to DpOffset(x = 0.dp, y = 0.dp),
        "Maroni" to DpOffset(x = 5.dp, y = 0.dp),
        "Nardoni" to DpOffset(x = 0.dp, y = -50.dp),
        "Braida" to DpOffset(x = -5.dp, y = 0.dp),
        "Blanco" to DpOffset(x = 0.dp, y = -20.dp),
        "Lollo" to DpOffset(x = 0.dp, y = 0.dp),
        "Rojo" to DpOffset(x = 0.dp, y = 0.dp),
        "Tripichio" to DpOffset(x = 0.dp, y = -20.dp),
        "Armani" to DpOffset(x = 0.dp, y = 0.dp)
    )

    fun forPlayer(name: String): DpOffset = offsets[name] ?: DpOffset(0.dp, 0.dp)
}
