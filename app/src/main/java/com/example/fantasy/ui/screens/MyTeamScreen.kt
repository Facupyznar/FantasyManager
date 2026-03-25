package com.example.fantasy.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class PlayerUi(
    val name: String,
    val position: String
)

private val forwards = listOf(
    PlayerUi("Vinicius", "EI"),
    PlayerUi("Haaland", "DC"),
    PlayerUi("Messi", "ED")
)

private val midfielders = listOf(
    PlayerUi("Bellingham", "MC"),
    PlayerUi("Rodri", "MCD"),
    PlayerUi("De Bruyne", "MC")
)

private val defenders = listOf(
    PlayerUi("Theo", "LI"),
    PlayerUi("Ruben Dias", "DFC"),
    PlayerUi("Van Dijk", "DFC"),
    PlayerUi("Hakimi", "LD")
)

private val goalkeeper = PlayerUi("Alisson", "POR")

@Composable
fun MyTeamScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF091B10))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3E9D4A),
                            Color(0xFF2F8740),
                            Color(0xFF276F35)
                        )
                    )
                )
                .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val fieldWidth = size.width
                val fieldHeight = size.height
                val stripeHeight = fieldHeight / 10f
                val lineColor = Color.White.copy(alpha = 0.92f)
                val softLineColor = Color.White.copy(alpha = 0.18f)
                val strokeWidth = 5.dp.toPx()
                val thinStroke = 2.dp.toPx()
                val centerY = fieldHeight / 2f
                val centerX = fieldWidth / 2f

                for (index in 0..9) {
                    if (index % 2 == 0) {
                        drawRect(
                            color = Color.White.copy(alpha = 0.045f),
                            topLeft = Offset(0f, index * stripeHeight),
                            size = Size(fieldWidth, stripeHeight)
                        )
                    }
                }

                drawLine(
                    color = lineColor,
                    start = Offset(0f, centerY),
                    end = Offset(fieldWidth, centerY),
                    strokeWidth = strokeWidth
                )

                drawCircle(
                    color = lineColor,
                    radius = fieldWidth * 0.13f,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = strokeWidth)
                )

                drawCircle(
                    color = lineColor,
                    radius = 7.dp.toPx(),
                    center = Offset(centerX, centerY)
                )

                val penaltyAreaWidth = fieldWidth * 0.58f
                val penaltyAreaHeight = fieldHeight * 0.18f
                val smallAreaWidth = fieldWidth * 0.28f
                val smallAreaHeight = fieldHeight * 0.08f

                drawRect(
                    color = lineColor,
                    topLeft = Offset((fieldWidth - penaltyAreaWidth) / 2f, 0f),
                    size = Size(penaltyAreaWidth, penaltyAreaHeight),
                    style = Stroke(width = strokeWidth)
                )

                drawRect(
                    color = lineColor,
                    topLeft = Offset((fieldWidth - penaltyAreaWidth) / 2f, fieldHeight - penaltyAreaHeight),
                    size = Size(penaltyAreaWidth, penaltyAreaHeight),
                    style = Stroke(width = strokeWidth)
                )

                drawRect(
                    color = lineColor,
                    topLeft = Offset((fieldWidth - smallAreaWidth) / 2f, 0f),
                    size = Size(smallAreaWidth, smallAreaHeight),
                    style = Stroke(width = strokeWidth)
                )

                drawRect(
                    color = lineColor,
                    topLeft = Offset((fieldWidth - smallAreaWidth) / 2f, fieldHeight - smallAreaHeight),
                    size = Size(smallAreaWidth, smallAreaHeight),
                    style = Stroke(width = strokeWidth)
                )

                drawLine(
                    color = lineColor,
                    start = Offset(fieldWidth * 0.38f, 0f),
                    end = Offset(fieldWidth * 0.62f, 0f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )

                drawLine(
                    color = lineColor,
                    start = Offset(fieldWidth * 0.38f, fieldHeight),
                    end = Offset(fieldWidth * 0.62f, fieldHeight),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )

                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = Offset(centerX, fieldHeight * 0.12f)
                )

                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = Offset(centerX, fieldHeight * 0.88f)
                )

                drawArc(
                    color = softLineColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(centerX - fieldWidth * 0.15f, penaltyAreaHeight - fieldWidth * 0.12f),
                    size = Size(fieldWidth * 0.3f, fieldWidth * 0.24f),
                    style = Stroke(width = thinStroke)
                )

                drawArc(
                    color = softLineColor,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(centerX - fieldWidth * 0.15f, fieldHeight - penaltyAreaHeight - fieldWidth * 0.12f),
                    size = Size(fieldWidth * 0.3f, fieldWidth * 0.24f),
                    style = Stroke(width = thinStroke)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MY TEAM",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Formacion 4-3-3",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(22.dp))
                FormationRow(players = forwards)
                Spacer(modifier = Modifier.height(34.dp))
                FormationRow(players = midfielders)
                Spacer(modifier = Modifier.height(36.dp))
                FormationRow(players = defenders)
                Spacer(modifier = Modifier.weight(1f))
                PlayerItem(
                    name = goalkeeper.name,
                    position = goalkeeper.position
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun FormationRow(players: List<PlayerUi>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        players.forEach { player ->
            PlayerItem(
                name = player.name,
                position = player.position
            )
        }
    }
}

@Composable
fun PlayerItem(name: String, position: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            color = Color.White,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = position,
            color = Color(0xFFE9F76B),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MyTeamScreenPreview() {
    MyTeamScreen()
}
