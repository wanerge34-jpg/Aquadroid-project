package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.AquaDroidEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedName
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDroidAvatar
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import com.example.ui.theme.AeroViolet
import com.example.ui.viewmodel.MiniGameKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun MiniGamesScreen(
    activeDroid: AquaDroidEntity?,
    progress: PlayerProgressEntity,
    activeMiniGame: MiniGameKind?,
    onLaunchGame: (MiniGameKind) -> Unit,
    onExitGame: () -> Unit,
    onSubmitResult: (MiniGameKind, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeMiniGame != null) {
        BackHandler { onExitGame() }
    }

    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF06162B), Color(0xFF0B2747), Color(0xFF051426)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFD6F7FF), Color(0xFFF0FBFF), Color(0xFFC8F2FF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        AmbientAeroWaterOverlay()

        when (activeMiniGame) {
            null -> MiniGamesHub(
                activeDroid = activeDroid,
                progress = progress,
                onLaunchGame = onLaunchGame
            )
            MiniGameKind.BUBBLE_CATCH -> BubbleCatchArena(
                hapticsEnabled = progress.hapticsEnabled,
                bestScore = progress.bubbleCatchBest,
                onExit = onExitGame,
                onFinish = { score, drops, xp -> onSubmitResult(MiniGameKind.BUBBLE_CATCH, score, drops, xp) }
            )
            MiniGameKind.CURRENT_DASH -> CurrentDashArena(
                activeDroid = activeDroid,
                hapticsEnabled = progress.hapticsEnabled,
                bestScore = progress.currentDashBest,
                onExit = onExitGame,
                onFinish = { score, drops, xp -> onSubmitResult(MiniGameKind.CURRENT_DASH, score, drops, xp) }
            )
            MiniGameKind.ECO_BOUNCE -> EcoBounceArena(
                hapticsEnabled = progress.hapticsEnabled,
                bestScore = progress.ecoBounceBest,
                onExit = onExitGame,
                onFinish = { score, drops, xp -> onSubmitResult(MiniGameKind.ECO_BOUNCE, score, drops, xp) }
            )
            MiniGameKind.CORAL_MEMORY -> CoralMemoryArena(
                hapticsEnabled = progress.hapticsEnabled,
                bestScore = progress.coralMemoryBest,
                onExit = onExitGame,
                onFinish = { score, drops, xp -> onSubmitResult(MiniGameKind.CORAL_MEMORY, score, drops, xp) }
            )
            MiniGameKind.STAR_RAIN -> StarRainArena(
                activeDroid = activeDroid,
                hapticsEnabled = progress.hapticsEnabled,
                bestScore = progress.starRainBest,
                onExit = onExitGame,
                onFinish = { score, drops, xp -> onSubmitResult(MiniGameKind.STAR_RAIN, score, drops, xp) }
            )
            MiniGameKind.BUBBLE_RHYTHM -> BubbleRhythmArena(
                hapticsEnabled = progress.hapticsEnabled,
                bestScore = progress.bubbleRhythmBest,
                onExit = onExitGame,
                onFinish = { score, drops, xp -> onSubmitResult(MiniGameKind.BUBBLE_RHYTHM, score, drops, xp) }
            )
        }
    }
}

private data class GameHubEntry(
    val kind: MiniGameKind,
    val title: String,
    val desc: String,
    val bestScore: Int,
    val accent: Color,
    val icon: ImageVector,
    val testTag: String
)

@Composable
private fun MiniGamesHub(
    activeDroid: AquaDroidEntity?,
    progress: PlayerProgressEntity,
    onLaunchGame: (MiniGameKind) -> Unit
) {
    val strings = LocalAppStrings.current
    val entries = listOf(
        GameHubEntry(MiniGameKind.BUBBLE_CATCH, strings.gameBubbleCatchTitle, strings.gameBubbleCatchDesc, progress.bubbleCatchBest, AeroCyan, Icons.Rounded.BubbleChart, "play_bubble_catch"),
        GameHubEntry(MiniGameKind.CURRENT_DASH, strings.gameCurrentDashTitle, strings.gameCurrentDashDesc, progress.currentDashBest, AeroMint, Icons.Rounded.Waves, "play_current_dash"),
        GameHubEntry(MiniGameKind.ECO_BOUNCE, strings.gameEcoBounceTitle, strings.gameEcoBounceDesc, progress.ecoBounceBest, AeroSolarAmber, Icons.Rounded.SportsTennis, "play_eco_bounce"),
        GameHubEntry(MiniGameKind.CORAL_MEMORY, strings.gameCoralMemoryTitle, strings.gameCoralMemoryDesc, progress.coralMemoryBest, AeroCoral, Icons.Rounded.Memory, "play_coral_memory"),
        GameHubEntry(MiniGameKind.STAR_RAIN, strings.gameStarRainTitle, strings.gameStarRainDesc, progress.starRainBest, AeroViolet, Icons.Rounded.AutoAwesome, "play_star_rain"),
        GameHubEntry(MiniGameKind.BUBBLE_RHYTHM, strings.gameBubbleRhythmTitle, strings.gameBubbleRhythmDesc, progress.bubbleRhythmBest, Color(0xFF0096C7), Icons.Rounded.GraphicEq, "play_bubble_rhythm")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.gamesTitle, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        strings.gamesSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                AquaDropsBadge(drops = progress.aquaDrops)
            }
        }

        if (activeDroid != null) {
            item {
                AeroGlassCard(
                    accentGlow = activeDroid.elementType.glowColor,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AquaDroidAvatar(
                            elementType = activeDroid.elementType,
                            stage = activeDroid.stage,
                            mood = activeDroid.mood,
                            hueShift = activeDroid.hueShift,
                            equippedClothingId = activeDroid.equippedClothingId,
                            equippedAccessoryId = activeDroid.equippedAccessoryId,
                            avatarSize = 60.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${strings.activePartner}: ${activeDroid.name}", style = MaterialTheme.typography.titleMedium)
                            Text(
                                activeDroid.elementType.localizedName(strings.language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        items(entries.size, key = { entries[it].kind.name }) { idx ->
            val game = entries[idx]
            AeroGlassCard(
                accentGlow = game.accent,
                cornerRadius = 26.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(game.icon, contentDescription = null, tint = game.accent, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(game.title, style = MaterialTheme.typography.titleLarge)
                        }
                        BestScoreChip(score = game.bestScore)
                    }
                    Text(
                        game.desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ExpressiveSpringButton(
                        text = "${strings.playLabel} ${game.title}",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onLaunchGame(game.kind) },
                        containerColor = game.accent,
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = game.testTag,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun BestScoreChip(score: Int) {
    Surface(shape = CircleShape, color = AeroSolarAmber.copy(alpha = 0.2f)) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AeroSolarAmber, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("$score", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

private enum class BubbleOrbKind { AQUA, GOLDEN, URCHIN }

private data class BubbleTarget(
    val id: Long,
    val x: Float,
    val y: Float,
    val radius: Float,
    val speedY: Float,
    val wobblePhase: Float,
    val kind: BubbleOrbKind
)

private data class PopRing(val id: Long, val center: Offset, val color: Color, val age: Float = 0f)

@Composable
private fun BubbleCatchArena(
    hapticsEnabled: Boolean,
    bestScore: Int,
    onExit: () -> Unit,
    onFinish: (score: Int, drops: Int, xp: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableFloatStateOf(25f) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(1) }
    var finished by remember { mutableStateOf(false) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }

    val targets = remember { mutableStateListOf<BubbleTarget>() }
    val pops = remember { mutableStateListOf<PopRing>() }
    var nextId by remember { mutableLongStateOf(1L) }

    LaunchedEffect(roundKey, arenaSize) {
        if (arenaSize.width == 0 || arenaSize.height == 0) return@LaunchedEffect
        timeLeft = 25f
        score = 0
        combo = 1
        finished = false
        targets.clear()
        pops.clear()

        var lastNanos = 0L
        var spawnTimer = 0f

        while (timeLeft > 0f) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                timeLeft = (timeLeft - dt).coerceAtLeast(0f)
                spawnTimer += dt

                if (spawnTimer >= 0.42f && targets.size < 10) {
                    spawnTimer = 0f
                    val roll = Random.nextFloat()
                    val kind = when {
                        roll < 0.16f -> BubbleOrbKind.URCHIN
                        roll < 0.34f -> BubbleOrbKind.GOLDEN
                        else -> BubbleOrbKind.AQUA
                    }
                    val radius = when (kind) {
                        BubbleOrbKind.GOLDEN -> 36f
                        BubbleOrbKind.URCHIN -> 34f
                        BubbleOrbKind.AQUA -> Random.nextFloat() * 14f + 38f
                    }
                    targets.add(
                        BubbleTarget(
                            id = nextId++,
                            x = Random.nextFloat() * (arenaSize.width - radius * 2.4f) + radius * 1.2f,
                            y = arenaSize.height + radius,
                            radius = radius,
                            speedY = Random.nextFloat() * 120f + 165f,
                            wobblePhase = Random.nextFloat() * 6.28f,
                            kind = kind
                        )
                    )
                }

                for (i in targets.indices.reversed()) {
                    val t = targets[i]
                    val ny = t.y - t.speedY * dt
                    val nx = (t.x + sin(ny * 0.015f + t.wobblePhase) * 35f * dt).coerceIn(t.radius, arenaSize.width - t.radius)
                    if (ny < -t.radius * 1.5f) {
                        targets.removeAt(i)
                    } else {
                        targets[i] = t.copy(x = nx, y = ny)
                    }
                }

                for (i in pops.indices.reversed()) {
                    val p = pops[i]
                    val nextAge = p.age + dt * 2.4f
                    if (nextAge >= 1f) pops.removeAt(i) else pops[i] = p.copy(age = nextAge)
                }
            }
        }
        finished = true
        onFinish(score, (score / 12).coerceAtLeast(5), (score / 6).coerceAtLeast(10))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        GameHudBar(
            title = strings.gameBubbleCatchTitle,
            score = score,
            extraLabel = "x$combo",
            timeSeconds = timeLeft.toInt(),
            onBack = onExit
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .onSizeChanged { arenaSize = it }
                .pointerInput(finished) {
                    if (!finished) {
                        detectTapGestures { tap ->
                            val hitIdx = targets.indexOfLast { t ->
                                hypot(tap.x - t.x, tap.y - t.y) <= t.radius * 1.38f
                            }
                            if (hitIdx >= 0) {
                                val hit = targets.removeAt(hitIdx)
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when (hit.kind) {
                                    BubbleOrbKind.AQUA -> {
                                        score += 10 * combo
                                        combo = (combo + 1).coerceAtMost(5)
                                        pops.add(PopRing(nextId++, Offset(hit.x, hit.y), AeroCyanBright))
                                    }
                                    BubbleOrbKind.GOLDEN -> {
                                        score += 25 * combo
                                        combo = (combo + 1).coerceAtMost(5)
                                        pops.add(PopRing(nextId++, Offset(hit.x, hit.y), AeroSolarAmber))
                                    }
                                    BubbleOrbKind.URCHIN -> {
                                        score = (score - 15).coerceAtLeast(0)
                                        combo = 1
                                        pops.add(PopRing(nextId++, Offset(hit.x, hit.y), AeroCoral))
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                targets.forEach { t ->
                    when (t.kind) {
                        BubbleOrbKind.AQUA, BubbleOrbKind.GOLDEN -> {
                            val base = if (t.kind == BubbleOrbKind.GOLDEN) AeroSolarAmber else AeroCyan
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.85f), base.copy(alpha = 0.72f)),
                                    center = Offset(t.x - t.radius * 0.25f, t.y - t.radius * 0.25f),
                                    radius = t.radius * 1.1f
                                ),
                                radius = t.radius,
                                center = Offset(t.x, t.y)
                            )
                            drawCircle(Color.White.copy(alpha = 0.85f), t.radius, Offset(t.x, t.y), style = Stroke(2.5f))
                            drawCircle(Color.White, t.radius * 0.24f, Offset(t.x - t.radius * 0.35f, t.y - t.radius * 0.35f))
                        }
                        BubbleOrbKind.URCHIN -> {
                            for (s in 0 until 8) {
                                val a = s * (PI / 4.0).toFloat()
                                drawLine(AeroCoral, Offset(t.x, t.y), Offset(t.x + cos(a) * t.radius * 1.2f, t.y + sin(a) * t.radius * 1.2f), 6f, StrokeCap.Round)
                            }
                            drawCircle(Color(0xFF9E1B3B), t.radius * 0.72f, Offset(t.x, t.y))
                        }
                    }
                }

                pops.forEach { p ->
                    drawCircle(p.color.copy(alpha = (1f - p.age) * 0.85f), 22f + p.age * 70f, p.center, style = Stroke(5f * (1f - p.age)))
                }
            }

            if (finished) {
                GameFinishedCard(
                    score = score,
                    bestScore = maxOf(bestScore, score),
                    dropsEarned = (score / 12).coerceAtLeast(5),
                    xpEarned = (score / 6).coerceAtLeast(10),
                    onReplay = { roundKey++ },
                    onBack = onExit,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

private data class DashNode(val id: Long, val x: Float, val yRatio: Float, val isRing: Boolean, val collected: Boolean = false)

@Composable
private fun CurrentDashArena(
    activeDroid: AquaDroidEntity?,
    hapticsEnabled: Boolean,
    bestScore: Int,
    onExit: () -> Unit,
    onFinish: (score: Int, drops: Int, xp: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableFloatStateOf(30f) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }

    var targetYRatio by remember { mutableFloatStateOf(0.5f) }
    val smoothYRatio by animateFloatAsState(
        targetValue = targetYRatio,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "dash_y_spring"
    )

    val nodes = remember { mutableStateListOf<DashNode>() }
    var nextId by remember { mutableLongStateOf(1L) }

    LaunchedEffect(roundKey, arenaSize) {
        if (arenaSize.width == 0 || arenaSize.height == 0) return@LaunchedEffect
        timeLeft = 30f
        score = 0
        finished = false
        targetYRatio = 0.5f
        nodes.clear()

        var lastNanos = 0L
        var spawnTimer = 0f

        while (timeLeft > 0f) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                timeLeft = (timeLeft - dt).coerceAtLeast(0f)
                spawnTimer += dt

                if (spawnTimer >= 0.72f) {
                    spawnTimer = 0f
                    nodes.add(DashNode(nextId++, arenaSize.width + 60f, Random.nextFloat() * 0.68f + 0.16f, Random.nextBoolean()))
                }

                val playerX = arenaSize.width * 0.22f
                val playerY = arenaSize.height * smoothYRatio

                for (i in nodes.indices.reversed()) {
                    val n = nodes[i]
                    val nx = n.x - 270f * dt
                    val ny = arenaSize.height * n.yRatio

                    if (!n.collected && hypot(nx - playerX, ny - playerY) < 62f) {
                        score += if (n.isRing) 15 else 10
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        nodes[i] = n.copy(x = nx, collected = true)
                    } else if (nx < -80f) {
                        nodes.removeAt(i)
                    } else {
                        nodes[i] = n.copy(x = nx)
                    }
                }
            }
        }
        finished = true
        onFinish(score, (score / 10).coerceAtLeast(6), (score / 5).coerceAtLeast(12))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        GameHudBar(
            title = strings.gameCurrentDashTitle,
            score = score,
            extraLabel = "Zen",
            timeSeconds = timeLeft.toInt(),
            onBack = onExit
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .onSizeChanged { arenaSize = it }
                .pointerInput(finished) {
                    if (!finished) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            if (arenaSize.height > 0) {
                                targetYRatio = (targetYRatio + dragAmount.y / arenaSize.height).coerceIn(0.12f, 0.88f)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                val w = size.width

                for (lane in 1..3) {
                    val ly = h * (lane * 0.25f)
                    drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, ly), Offset(w, ly), 2f)
                }

                nodes.forEach { n ->
                    if (!n.collected) {
                        val cy = h * n.yRatio
                        if (n.isRing) {
                            drawOval(AeroMint, Offset(n.x - 20f, cy - 38f), Size(40f, 76f), style = Stroke(7f))
                            drawOval(Color.White.copy(alpha = 0.85f), Offset(n.x - 16f, cy - 34f), Size(32f, 68f), style = Stroke(2.5f))
                        } else {
                            drawCircle(Brush.radialGradient(listOf(Color.White, AeroSolarAmber)), 20f, Offset(n.x, cy))
                        }
                    }
                }

                val px = w * 0.22f
                val py = h * smoothYRatio
                val wakePath = Path().apply {
                    moveTo(px - 10f, py)
                    lineTo(px - 120f, py - 14f)
                    lineTo(px - 120f, py + 14f)
                    close()
                }
                drawPath(wakePath, Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.45f))))
                val color = activeDroid?.elementType?.primaryColor ?: AeroCyan
                drawCircle(Brush.radialGradient(listOf(Color.White, color)), 30f, Offset(px, py))
                drawCircle(Color.White, 30f, Offset(px, py), style = Stroke(3f))
                drawCircle(Color(0xFF062038), 4.5f, Offset(px + 8f, py - 5f))
                drawCircle(Color(0xFF062038), 4.5f, Offset(px + 18f, py - 5f))
            }

            if (finished) {
                GameFinishedCard(
                    score = score,
                    bestScore = maxOf(bestScore, score),
                    dropsEarned = (score / 10).coerceAtLeast(6),
                    xpEarned = (score / 5).coerceAtLeast(12),
                    onReplay = { roundKey++ },
                    onBack = onExit,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
internal fun GameHudBar(
    title: String,
    score: Int,
    extraLabel: String,
    timeSeconds: Int,
    onBack: () -> Unit
) {
    AeroGlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("exit_game_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                }
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = CircleShape, color = AeroMint.copy(alpha = 0.22f)) {
                    Text(extraLabel, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
                Text("$score", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(shape = CircleShape, color = AeroCyan.copy(alpha = 0.2f)) {
                    Text("${timeSeconds}s", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
internal fun GameFinishedCard(
    score: Int,
    bestScore: Int,
    dropsEarned: Int,
    xpEarned: Int,
    onReplay: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    AeroGlassCard(
        cornerRadius = 30.dp,
        accentGlow = AeroSolarAmber,
        modifier = modifier.fillMaxWidth(0.92f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(strings.roundDone, style = MaterialTheme.typography.headlineSmall)
            Text(
                "$score ${strings.pointsLabel}",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${strings.recordLabel}: $bestScore · +$dropsEarned ${strings.dropsUnit} · +$xpEarned XP",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpressiveSpringButton(
                    text = strings.retryLabel,
                    icon = Icons.Rounded.Replay,
                    onClick = onReplay,
                    containerColor = AeroCyan,
                    modifier = Modifier.weight(1f)
                )
                ExpressiveSpringButton(
                    text = strings.backLabel,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    onClick = onBack,
                    containerColor = AeroMint,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
