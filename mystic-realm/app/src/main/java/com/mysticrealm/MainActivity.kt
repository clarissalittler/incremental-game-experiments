package com.mysticrealm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MysticRealmTheme {
                GameScreen()
            }
        }
    }
}

@Composable
fun MysticRealmTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF9C27B0),
            secondary = Color(0xFF673AB7),
            background = Color(0xFF1A0033),
            surface = Color(0xFF2D1B3D),
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFFE1BEE7),
            onSurface = Color(0xFFE1BEE7)
        ),
        content = content
    )
}

@Composable
fun GameScreen(viewModel: GameViewModel = viewModel()) {
    val gameState by viewModel.gameState.collectAsState()

    // Game loop
    LaunchedEffect(Unit) {
        while (true) {
            delay(100) // Update every 100ms
            viewModel.updateGame(0.1f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0033),
                        Color(0xFF2D1B3D),
                        Color(0xFF1A0033)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header with essence counter
            EssenceHeader(
                essence = gameState.essence,
                essencePerSecond = gameState.essencePerSecond,
                onEssenceClick = { viewModel.clickEssence() }
            )

            // Generators list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(gameState.generators) { index, generator ->
                    GeneratorCard(
                        generator = generator,
                        canAfford = gameState.essence >= generator.getCost(),
                        onBuy = { viewModel.buyGenerator(index) },
                        onBuyMax = { viewModel.buyMaxGenerator(index) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun EssenceHeader(
    essence: Double,
    essencePerSecond: Double,
    onEssenceClick: () -> Unit
) {
    var clickEffect by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (clickEffect) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        finishedListener = { clickEffect = false }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "✨ MYSTIC REALM ✨",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE1BEE7),
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Essence orb
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFBA68C8),
                            Color(0xFF9C27B0),
                            Color(0xFF7B1FA2)
                        )
                    )
                )
                .clickable {
                    clickEffect = true
                    onEssenceClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🔮",
                fontSize = 60.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = formatNumber(essence),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE1BEE7)
        )

        Text(
            text = "Essence",
            fontSize = 14.sp,
            color = Color(0xFFCE93D8)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (essencePerSecond > 0) {
            Text(
                text = "${formatNumber(essencePerSecond)}/s",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFBA68C8)
            )
        }
    }
}

@Composable
fun GeneratorCard(
    generator: GeneratorState,
    canAfford: Boolean,
    onBuy: () -> Unit,
    onBuyMax: () -> Unit
) {
    var showingMax by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = canAfford) {
                if (!showingMax) {
                    onBuy()
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = if (canAfford) Color(0xFF3D2A4D) else Color(0xFF2D1B3D)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = generator.generator.emoji,
                    fontSize = 32.sp
                )

                Column {
                    Text(
                        text = generator.generator.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canAfford) Color(0xFFE1BEE7) else Color(0xFF9575CD)
                    )

                    if (generator.count > 0) {
                        Text(
                            text = "Owned: ${generator.count}",
                            fontSize = 12.sp,
                            color = Color(0xFFBA68C8)
                        )
                        Text(
                            text = "${formatNumber(generator.getProduction())}/s",
                            fontSize = 12.sp,
                            color = Color(0xFF9C27B0)
                        )
                    } else {
                        Text(
                            text = generator.generator.description,
                            fontSize = 11.sp,
                            color = Color(0xFF9575CD)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9C27B0),
                        disabledContainerColor = Color(0xFF4A2659)
                    ),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = formatNumber(generator.getCost()),
                        fontSize = 12.sp
                    )
                }

                if (generator.count > 0 && canAfford) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onBuyMax,
                        modifier = Modifier.height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "Buy Max",
                            fontSize = 10.sp,
                            color = Color(0xFFBA68C8)
                        )
                    }
                }
            }
        }
    }
}

fun formatNumber(value: Double): String {
    return when {
        value < 1000 -> "%.0f".format(value)
        value < 1_000_000 -> "%.2fK".format(value / 1_000)
        value < 1_000_000_000 -> "%.2fM".format(value / 1_000_000)
        value < 1_000_000_000_000 -> "%.2fB".format(value / 1_000_000_000)
        value < 1_000_000_000_000_000 -> "%.2fT".format(value / 1_000_000_000_000)
        else -> "%.2fQ".format(value / 1_000_000_000_000_000)
    }
}
