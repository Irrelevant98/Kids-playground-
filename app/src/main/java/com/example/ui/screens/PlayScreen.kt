package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.GameItem
import com.example.ui.components.AssetDrawables
import com.example.viewmodel.PlaygroundViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun PlayScreen(
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    val games by viewModel.approvedGames.collectAsStateWithLifecycle()
    var activeBuiltInGame by remember { mutableStateOf<String?>(null) }

    if (activeBuiltInGame != null) {
        BackHandler { activeBuiltInGame = null }
        when (activeBuiltInGame) {
            "memory" -> MemoryMatchGame(
                onExit = { activeBuiltInGame = null },
                onWinScore = { score -> viewModel.updateGameHighScore("memory", score) },
                onTone = viewModel::playGameCue,
            )
            "math" -> QuickMathGame(
                onExit = { activeBuiltInGame = null },
                onFinishScore = { score -> viewModel.updateGameHighScore("math", score) },
                onTone = viewModel::playGameCue,
            )
            "pattern" -> ColorEchoGame(
                onExit = { activeBuiltInGame = null },
                onFinishScore = { score -> viewModel.updateGameHighScore("pattern", score) },
                onTone = viewModel::playGameCue,
            )
            else -> activeBuiltInGame = null
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 230.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Play", style = MaterialTheme.typography.displaySmall)
                        Text(
                            "Mini-games & adult-approved web activities",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onOpenAdultGate) {
                        Icon(Icons.Filled.Lock, contentDescription = "Adult Controls")
                    }
                }
            }

            // Hero Spotlight Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF14182B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clickable { activeBuiltInGame = "memory" },
                ) {
                    Box {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(AssetDrawables.gameIsland)
                        } else null
                        AsyncImage(
                            model = AssetDrawables.gameIsland,
                            contentDescription = "Featured game island",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF10152E).copy(alpha = 0.88f),
                                            Color(0xFF10152E).copy(alpha = 0.15f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                color = Color(0xFFFFB020),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    "FEATURED • OFFLINE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1C1300),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                "Tile Match Blitz",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                            )
                            Text(
                                "Tap to play right away",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            items(games, key = { it.id }) { game ->
                GameLibraryCard(
                    game = game,
                    onLaunch = {
                        if (game.builtInKey != null) {
                            activeBuiltInGame = game.builtInKey
                        } else if (!game.externalUrl.isNullOrBlank()) {
                            viewModel.openUrlInExplore(game.externalUrl)
                        }
                    },
                    onToggleFav = { viewModel.toggleGameFavorite(game) },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GameLibraryCard(
    game: GameItem,
    onLaunch: () -> Unit,
    onToggleFav: () -> Unit,
) {
    val accent = Color(game.accentHex)
    val icon = when (game.builtInKey) {
        "memory" -> Icons.Filled.Extension
        "math" -> Icons.Filled.Calculate
        "pattern" -> Icons.Filled.Bolt
        else -> Icons.Filled.OpenInBrowser
    }
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLaunch)
            .testTag("game_card_${game.builtInKey ?: game.id}"),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.65f)))),
            ) {
                val res = AssetDrawables.byKey(game.artworkKey)
                if (res != null) {
                    val previewPainter = if (LocalInspectionMode.current) painterResource(res) else null
                    AsyncImage(
                        model = res,
                        contentDescription = game.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        alpha = 0.55f,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center),
                )
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite game",
                        tint = Color.White,
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = game.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    game.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    game.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (game.builtInKey != null && game.highScore > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFB020),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            "Best: ${game.highScore}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// BUILT-IN GAME 1: Memory Match Blitz
// ---------------------------------------------------------------------------
private data class MemCard(
    val id: Int,
    val pairId: Int,
    val icon: ImageVector,
    val color: Color,
    val flipped: Boolean = false,
    val matched: Boolean = false,
)

@Composable
private fun MemoryMatchGame(
    onExit: () -> Unit,
    onWinScore: (Int) -> Unit,
    onTone: (Double, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val pool = remember {
        listOf(
            Icons.Filled.RocketLaunch to Color(0xFF3762FE),
            Icons.Filled.Pets to Color(0xFFFF5D73),
            Icons.Filled.MusicNote to Color(0xFF14B894),
            Icons.Filled.Palette to Color(0xFFFFB020),
            Icons.Filled.SportsEsports to Color(0xFF7B61FF),
            Icons.Filled.Public to Color(0xFF0EA5E9),
        )
    }

    fun newDeck(): List<MemCard> = (pool + pool)
        .mapIndexed { idx, (icon, color) ->
            MemCard(id = idx, pairId = idx % pool.size, icon = icon, color = color)
        }
        .shuffled()

    var cards by remember { mutableStateOf(newDeck()) }
    var firstIdx by remember { mutableStateOf<Int?>(null) }
    var lockBoard by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var won by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Play")
            }
            Text("Tile Match Blitz", style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = {
                cards = newDeck()
                firstIdx = null
                lockBoard = false
                moves = 0
                won = false
            }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Restart")
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(50),
        ) {
            Text(
                if (won) "You won in $moves moves! Score: ${(240 - moves * 8).coerceAtLeast(50)}"
                else "Moves: $moves",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            items(cards.size) { index ->
                val card = cards[index]
                val revealed = card.flipped || card.matched
                val bg by animateColorAsState(
                    targetValue = if (revealed) card.color else MaterialTheme.colorScheme.surfaceVariant,
                    label = "card_color",
                )
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable(enabled = !lockBoard && !revealed) {
                            onTone(440.0 + card.pairId * 75.0, 120)
                            val updated = cards.toMutableList()
                            updated[index] = card.copy(flipped = true)
                            cards = updated
                            val prev = firstIdx
                            if (prev == null) {
                                firstIdx = index
                            } else {
                                moves++
                                val prevCard = updated[prev]
                                if (prevCard.pairId == card.pairId) {
                                    onTone(784.0, 180)
                                    updated[prev] = prevCard.copy(matched = true)
                                    updated[index] = updated[index].copy(matched = true)
                                    cards = updated
                                    firstIdx = null
                                    if (updated.all { it.matched }) {
                                        won = true
                                        onWinScore((240 - moves * 8).coerceAtLeast(50))
                                    }
                                } else {
                                    lockBoard = true
                                    scope.launch {
                                        delay(650)
                                        val reset = cards.toMutableList()
                                        reset[prev] = reset[prev].copy(flipped = false)
                                        reset[index] = reset[index].copy(flipped = false)
                                        cards = reset
                                        firstIdx = null
                                        lockBoard = false
                                    }
                                }
                            }
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (revealed) {
                            Icon(
                                imageVector = card.icon,
                                contentDescription = "Revealed tile",
                                tint = Color.White,
                                modifier = Modifier.size(38.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Hidden tile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }

        if (won) {
            Button(
                onClick = {
                    cards = newDeck()
                    firstIdx = null
                    moves = 0
                    won = false
                },
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Play Again")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// BUILT-IN GAME 2: Quick Math Pop
// ---------------------------------------------------------------------------
private data class MathQuestion(val prompt: String, val answer: Int, val choices: List<Int>)

private fun makeMathQuestion(): MathQuestion {
    val a = Random.nextInt(3, 16)
    val b = Random.nextInt(2, 12)
    val isAdd = Random.nextBoolean()
    val ans = if (isAdd) a + b else maxOf(a, b) - minOf(a, b)
    val prompt = if (isAdd) "$a + $b = ?" else "${maxOf(a, b)} − ${minOf(a, b)} = ?"
    val opts = mutableSetOf(ans)
    while (opts.size < 4) {
        opts.add((ans + Random.nextInt(-5, 6)).coerceAtLeast(0))
    }
    return MathQuestion(prompt, ans, opts.shuffled())
}

@Composable
private fun QuickMathGame(
    onExit: () -> Unit,
    onFinishScore: (Int) -> Unit,
    onTone: (Double, Int) -> Unit,
) {
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf(makeMathQuestion()) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        finished = true
        onFinishScore(score)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Play")
            }
            Text("Quick Math Pop", style = MaterialTheme.typography.headlineMedium)
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    "${timeLeft}s",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp)) {
                Text(
                    "Score: $score",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(16.dp)) {
                Text(
                    "Streak: ${streak}x",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        }

        if (finished) {
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFFFB020), modifier = Modifier.size(56.dp))
                    Text("Time's Up!", style = MaterialTheme.typography.displaySmall)
                    Text("Final Score: $score", style = MaterialTheme.typography.headlineMedium)
                    Button(onClick = {
                        timeLeft = 30
                        score = 0
                        streak = 0
                        question = makeMathQuestion()
                        finished = false
                    }) {
                        Text("Play Again")
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
            ) {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.displayLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 42.dp, horizontal = 20.dp),
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(max = 460.dp),
            ) {
                question.choices.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        row.forEach { choice ->
                            Button(
                                onClick = {
                                    if (choice == question.answer) {
                                        streak++
                                        score += 10 + (streak * 2)
                                        onTone(659.25, 130)
                                    } else {
                                        streak = 0
                                        onTone(240.0, 160)
                                    }
                                    question = makeMathQuestion()
                                },
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp),
                            ) {
                                Text(choice.toString(), style = MaterialTheme.typography.headlineLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// BUILT-IN GAME 3: Color Echo (Simon sequence)
// ---------------------------------------------------------------------------
@Composable
private fun ColorEchoGame(
    onExit: () -> Unit,
    onFinishScore: (Int) -> Unit,
    onTone: (Double, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val padColors = remember {
        listOf(
            Color(0xFF3762FE) to 329.63,
            Color(0xFFFF5D73) to 440.00,
            Color(0xFF14B894) to 523.25,
            Color(0xFFFFB020) to 659.25,
        )
    }

    val sequence = remember { mutableStateListOf<Int>() }
    var userIndex by remember { mutableIntStateOf(0) }
    var litPad by remember { mutableStateOf<Int?>(null) }
    var showing by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun playRoundSequence() {
        showing = true
        scope.launch {
            delay(450)
            for (idx in sequence) {
                litPad = idx
                onTone(padColors[idx].second, 240)
                delay(380)
                litPad = null
                delay(180)
            }
            userIndex = 0
            showing = false
        }
    }

    fun startNewGame() {
        sequence.clear()
        sequence.add(Random.nextInt(4))
        round = 1
        gameOver = false
        playRoundSequence()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Play")
            }
            Text("Color Echo", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.size(48.dp))
        }

        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
            Text(
                when {
                    gameOver -> "Oops! Reached Round $round"
                    round == 0 -> "Press Start to play!"
                    showing -> "Watch carefully..."
                    else -> "Your turn! Round $round"
                },
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
        ) {
            listOf(0 to 1, 2 to 3).forEach { (a, b) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    listOf(a, b).forEach { padIdx ->
                        val (baseColor, freq) = padColors[padIdx]
                        val isLit = litPad == padIdx
                        val renderedColor by animateColorAsState(
                            targetValue = if (isLit) Color.White else baseColor,
                            label = "pad_$padIdx",
                        )
                        Surface(
                            color = renderedColor,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable(enabled = !showing && round > 0 && !gameOver) {
                                    onTone(freq, 180)
                                    litPad = padIdx
                                    scope.launch {
                                        delay(160)
                                        litPad = null
                                    }
                                    if (sequence[userIndex] == padIdx) {
                                        userIndex++
                                        if (userIndex == sequence.size) {
                                            round++
                                            onFinishScore(round * 10)
                                            sequence.add(Random.nextInt(4))
                                            playRoundSequence()
                                        }
                                    } else {
                                        gameOver = true
                                        onFinishScore((round - 1) * 10)
                                    }
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Brush,
                                    contentDescription = "Pad ${padIdx + 1}",
                                    tint = Color.White.copy(alpha = if (isLit) 0.9f else 0.25f),
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (round == 0 || gameOver) {
            Button(
                onClick = { startNewGame() },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
            ) {
                Text(if (gameOver) "Try Again" else "Start Game", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
