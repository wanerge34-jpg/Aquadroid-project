package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.AquaDroidEntity
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroLime
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

// 1. Eco-Rebote Pong
private data class BounceTarget(val id: Long, val x: Float, val y: Float, val radius: Float, val color: Color)

@Composable
fun EcoBounceArena(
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
    var combo by remember { mutableIntStateOf(1) }
    var finished by remember { mutableStateOf(false) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }

    var paddleXRatio by remember { mutableFloatStateOf(0.5f) }
    val smoothPaddleX by animateFloatAsState(
        targetValue = paddleXRatio,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "eco_paddle_x"
    )
    var ballPos by remember { mutableStateOf(Offset.Zero) }
    var ballVel by remember { mutableStateOf(Offset(260f, -340f)) }
    val targets = remember { mutableStateListOf<BounceTarget>() }
    var nextId by remember { mutableLongStateOf(1L) }

    LaunchedEffect(roundKey, arenaSize) {
        if (arenaSize.width == 0 || arenaSize.height == 0) return@LaunchedEffect
        timeLeft = 30f
        score = 0
        combo = 1
        finished = false
        paddleXRatio = 0.5f
        ballPos = Offset(arenaSize.width / 2f, arenaSize.height * 0.6f)
        ballVel = Offset(250f, -360f)
        targets.clear()

        fun refillTargets() {
            val cols = listOf(AeroCyanBright, AeroSolarAmber, AeroMint, AeroCoral)
            while (targets.size < 5) {
                targets.add(
                    BounceTarget(
                        id = nextId++,
                        x = Random.nextFloat() * (arenaSize.width - 120f) + 60f,
                        y = Random.nextFloat() * (arenaSize.height * 0.38f) + 70f,
                        radius = 30f,
                        color = cols.random()
                    )
                )
            }
        }
        refillTargets()

        var lastNanos = 0L
        while (timeLeft > 0f) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)
                lastNanos = nanos
                timeLeft = (timeLeft - dt).coerceAtLeast(0f)

                var nx = ballPos.x + ballVel.x * dt
                var ny = ballPos.y + ballVel.y * dt
                var vx = ballVel.x
                var vy = ballVel.y
                val br = 20f

                if (nx < br) { nx = br; vx = abs(vx) }
                if (nx > arenaSize.width - br) { nx = arenaSize.width - br; vx = -abs(vx) }
                if (ny < br) { ny = br; vy = abs(vy) }

                // Paddle collision
                val pCenterX = arenaSize.width * smoothPaddleX
                val pY = arenaSize.height * 0.86f
                val pHalfW = 86f
                if (vy > 0f && ny + br >= pY && ny - br <= pY + 26f && abs(nx - pCenterX) <= pHalfW + br) {
                    ny = pY - br
                    val offsetFactor = ((nx - pCenterX) / pHalfW).coerceIn(-1f, 1f)
                    vx = offsetFactor * 420f
                    vy = -abs(vy).coerceAtLeast(360f)
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }

                // Missed bottom -> gentle respawn without frustration
                if (ny > arenaSize.height + 30f) {
                    combo = 1
                    nx = arenaSize.width / 2f
                    ny = arenaSize.height * 0.55f
                    vy = -340f
                }

                // Target hits
                for (i in targets.indices.reversed()) {
                    val t = targets[i]
                    if (hypot(nx - t.x, ny - t.y) <= t.radius + br) {
                        score += 15 * combo
                        combo = (combo + 1).coerceAtMost(5)
                        vy = -vy
                        targets.removeAt(i)
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
                if (targets.size < 4) refillTargets()

                ballPos = Offset(nx, ny)
                ballVel = Offset(vx, vy)
            }
        }
        finished = true
        onFinish(score, (score / 12).coerceAtLeast(6), (score / 6).coerceAtLeast(12))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        GameHudBar(
            title = strings.gameEcoBounceTitle,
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
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            if (arenaSize.width > 0) {
                                paddleXRatio = (paddleXRatio + dragAmount.x / arenaSize.width).coerceIn(0.12f, 0.88f)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                targets.forEach { t ->
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color.White, t.color)),
                        radius = t.radius,
                        center = Offset(t.x, t.y)
                    )
                    drawCircle(Color.White, t.radius, Offset(t.x, t.y), style = Stroke(2.5f))
                }

                val px = size.width * smoothPaddleX
                val py = size.height * 0.86f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(AeroCyanBright, AeroMint, AeroCyanBright)),
                    topLeft = Offset(px - 86f, py),
                    size = Size(172f, 24f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(px - 86f, py),
                    size = Size(172f, 24f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(2.5f)
                )

                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, AeroCyan)),
                    radius = 20f,
                    center = ballPos
                )
                drawCircle(Color.White, 20f, ballPos, style = Stroke(2.5f))
            }

            if (finished) {
                GameFinishedCard(
                    score = score,
                    bestScore = maxOf(bestScore, score),
                    dropsEarned = (score / 12).coerceAtLeast(6),
                    xpEarned = (score / 6).coerceAtLeast(12),
                    onReplay = { roundKey++ },
                    onBack = onExit,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// 2. Memoria Coralina (Musical Simon-Says Coral Orbs)
@Composable
fun CoralMemoryArena(
    hapticsEnabled: Boolean,
    bestScore: Int,
    onExit: () -> Unit,
    onFinish: (score: Int, drops: Int, xp: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    val padColors = listOf(AeroCyan, AeroCoral, AeroMint, AeroSolarAmber)

    var roundKey by remember { mutableIntStateOf(0) }
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var inputIndex by remember { mutableIntStateOf(0) }
    var activeLitPad by remember { mutableIntStateOf(-1) }
    var isPlayingBack by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(1) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(roundKey) {
        score = 0
        level = 1
        finished = false
        sequence = listOf(Random.nextInt(4))
        inputIndex = 0
        isPlayingBack = true
    }

    LaunchedEffect(sequence, roundKey) {
        if (sequence.isEmpty() || finished) return@LaunchedEffect
        isPlayingBack = true
        delay(450L)
        for (pad in sequence) {
            activeLitPad = pad
            delay(380L)
            activeLitPad = -1
            delay(180L)
        }
        isPlayingBack = false
        inputIndex = 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        GameHudBar(
            title = strings.gameCoralMemoryTitle,
            score = score,
            extraLabel = "Lv.$level",
            timeSeconds = sequence.size,
            onBack = onExit
        )
        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.55f)) {
                    Text(
                        text = if (isPlayingBack) "..." else "${inputIndex}/${sequence.size}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    for (row in 0..1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            for (col in 0..1) {
                                val padIndex = row * 2 + col
                                val isLit = activeLitPad == padIndex
                                val scale by animateFloatAsState(
                                    targetValue = if (isLit) 1.14f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                                    label = "coral_pad_$padIndex"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(124.dp)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    if (isLit) Color.White else padColors[padIndex].copy(alpha = 0.72f),
                                                    padColors[padIndex]
                                                )
                                            )
                                        )
                                        .border(
                                            width = if (isLit) 4.dp else 2.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable(enabled = !isPlayingBack && !finished) {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (sequence[inputIndex] == padIndex) {
                                                score += 15 * level
                                                inputIndex++
                                                if (inputIndex >= sequence.size) {
                                                    if (level >= 6) {
                                                        finished = true
                                                        onFinish(score, (score / 15).coerceAtLeast(8), (score / 8).coerceAtLeast(15))
                                                    } else {
                                                        level++
                                                        sequence = sequence + Random.nextInt(4)
                                                    }
                                                }
                                            } else {
                                                finished = true
                                                onFinish(score, (score / 15).coerceAtLeast(5), (score / 8).coerceAtLeast(10))
                                            }
                                        }
                                        .testTag("coral_pad_$padIndex"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${padIndex + 1}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (finished) {
                GameFinishedCard(
                    score = score,
                    bestScore = maxOf(bestScore, score),
                    dropsEarned = (score / 15).coerceAtLeast(5),
                    xpEarned = (score / 8).coerceAtLeast(10),
                    onReplay = { roundKey++ },
                    onBack = onExit
                )
            }
        }
    }
}

// 3. Lluvia Estelar (Starlight Rain)
private enum class FallingKind { STAR, SHELL, JELLY }
private data class FallingItem(val id: Long, val x: Float, val y: Float, val speed: Float, val kind: FallingKind)

@Composable
fun StarRainArena(
    activeDroid: AquaDroidEntity?,
    hapticsEnabled: Boolean,
    bestScore: Int,
    onExit: () -> Unit,
    onFinish: (score: Int, drops: Int, xp: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableFloatStateOf(28f) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }

    var playerXRatio by remember { mutableFloatStateOf(0.5f) }
    val smoothPlayerX by animateFloatAsState(
        targetValue = playerXRatio,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "star_rain_x"
    )
    val falling = remember { mutableStateListOf<FallingItem>() }
    var nextId by remember { mutableLongStateOf(1L) }

    LaunchedEffect(roundKey, arenaSize) {
        if (arenaSize.width == 0 || arenaSize.height == 0) return@LaunchedEffect
        timeLeft = 28f
        score = 0
        finished = false
        playerXRatio = 0.5f
        falling.clear()

        var lastNanos = 0L
        var spawnTimer = 0f
        while (timeLeft > 0f) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                timeLeft = (timeLeft - dt).coerceAtLeast(0f)
                spawnTimer += dt

                if (spawnTimer >= 0.45f) {
                    spawnTimer = 0f
                    val roll = Random.nextFloat()
                    val kind = when {
                        roll < 0.22f -> FallingKind.JELLY
                        roll < 0.42f -> FallingKind.SHELL
                        else -> FallingKind.STAR
                    }
                    falling.add(
                        FallingItem(
                            id = nextId++,
                            x = Random.nextFloat() * (arenaSize.width - 80f) + 40f,
                            y = -30f,
                            speed = Random.nextFloat() * 140f + 220f,
                            kind = kind
                        )
                    )
                }

                val px = arenaSize.width * smoothPlayerX
                val py = arenaSize.height * 0.85f
                for (i in falling.indices.reversed()) {
                    val f = falling[i]
                    val ny = f.y + f.speed * dt
                    if (hypot(f.x - px, ny - py) < 58f) {
                        when (f.kind) {
                            FallingKind.STAR -> score += 15
                            FallingKind.SHELL -> score += 30
                            FallingKind.JELLY -> score = (score - 15).coerceAtLeast(0)
                        }
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        falling.removeAt(i)
                    } else if (ny > arenaSize.height + 40f) {
                        falling.removeAt(i)
                    } else {
                        falling[i] = f.copy(y = ny)
                    }
                }
            }
        }
        finished = true
        onFinish(score, (score / 12).coerceAtLeast(6), (score / 6).coerceAtLeast(12))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        GameHudBar(
            title = strings.gameStarRainTitle,
            score = score,
            extraLabel = "★",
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
                            if (arenaSize.width > 0) {
                                playerXRatio = (playerXRatio + dragAmount.x / arenaSize.width).coerceIn(0.1f, 0.9f)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                falling.forEach { f ->
                    val col = when (f.kind) {
                        FallingKind.STAR -> AeroSolarAmber
                        FallingKind.SHELL -> AeroMint
                        FallingKind.JELLY -> AeroCoral
                    }
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color.White, col)),
                        radius = 24f,
                        center = Offset(f.x, f.y)
                    )
                    drawCircle(Color.White, 24f, Offset(f.x, f.y), style = Stroke(2f))
                }

                val px = size.width * smoothPlayerX
                val py = size.height * 0.85f
                val petCol = activeDroid?.elementType?.primaryColor ?: AeroCyan
                drawCircle(Brush.radialGradient(listOf(Color.White, petCol)), 38f, Offset(px, py))
                drawCircle(Color.White, 38f, Offset(px, py), style = Stroke(3f))
                drawCircle(Color(0xFF062038), 5f, Offset(px - 10f, py - 6f))
                drawCircle(Color(0xFF062038), 5f, Offset(px + 10f, py - 6f))
            }

            if (finished) {
                GameFinishedCard(
                    score = score,
                    bestScore = maxOf(bestScore, score),
                    dropsEarned = (score / 12).coerceAtLeast(6),
                    xpEarned = (score / 6).coerceAtLeast(12),
                    onReplay = { roundKey++ },
                    onBack = onExit,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// 4. Ritmo Burbuja (Zen Rhythm Tap)
private data class RhythmNote(val id: Long, val lane: Int, val progress: Float)

@Composable
fun BubbleRhythmArena(
    hapticsEnabled: Boolean,
    bestScore: Int,
    onExit: () -> Unit,
    onFinish: (score: Int, drops: Int, xp: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    var roundKey by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableFloatStateOf(28f) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(1) }
    var finished by remember { mutableStateOf(false) }
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }

    val notes = remember { mutableStateListOf<RhythmNote>() }
    var nextId by remember { mutableLongStateOf(1L) }
    val laneColors = listOf(AeroCyan, AeroMint, AeroSolarAmber)

    LaunchedEffect(roundKey, arenaSize) {
        if (arenaSize.width == 0 || arenaSize.height == 0) return@LaunchedEffect
        timeLeft = 28f
        score = 0
        combo = 1
        finished = false
        notes.clear()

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
                    notes.add(RhythmNote(nextId++, Random.nextInt(3), 0f))
                }

                for (i in notes.indices.reversed()) {
                    val nextP = notes[i].progress + dt * 0.65f
                    if (nextP > 1.15f) {
                        notes.removeAt(i)
                        combo = 1
                    } else {
                        notes[i] = notes[i].copy(progress = nextP)
                    }
                }
            }
        }
        finished = true
        onFinish(score, (score / 12).coerceAtLeast(6), (score / 6).coerceAtLeast(12))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        GameHudBar(
            title = strings.gameBubbleRhythmTitle,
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
                            val laneCenters = listOf(0.22f, 0.5f, 0.78f).map { arenaSize.width * it }
                            val cy = arenaSize.height * 0.55f
                            val tappedLane = laneCenters.indices.minByOrNull { idx ->
                                hypot(tap.x - laneCenters[idx], tap.y - cy)
                            } ?: return@detectTapGestures

                            val hitIdx = notes.indexOfFirst { it.lane == tappedLane && it.progress in 0.58f..1.12f }
                            if (hitIdx >= 0) {
                                val n = notes.removeAt(hitIdx)
                                val perfect = abs(n.progress - 0.92f) < 0.14f
                                score += (if (perfect) 25 else 12) * combo
                                combo = (combo + 1).coerceAtMost(5)
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val laneCenters = listOf(0.22f, 0.5f, 0.78f).map { size.width * it }
                val cy = size.height * 0.55f
                val targetRadius = 56f

                laneCenters.forEachIndexed { idx, cx ->
                    drawCircle(
                        color = laneColors[idx].copy(alpha = 0.25f),
                        radius = targetRadius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = targetRadius,
                        center = Offset(cx, cy),
                        style = Stroke(4f)
                    )
                }

                notes.forEach { n ->
                    val cx = laneCenters[n.lane]
                    val approachR = targetRadius * (2.3f - n.progress * 1.38f).coerceAtLeast(0.4f)
                    drawCircle(
                        color = laneColors[n.lane].copy(alpha = 0.88f),
                        radius = approachR,
                        center = Offset(cx, cy),
                        style = Stroke(7f)
                    )
                }
            }

            if (finished) {
                GameFinishedCard(
                    score = score,
                    bestScore = maxOf(bestScore, score),
                    dropsEarned = (score / 12).coerceAtLeast(6),
                    xpEarned = (score / 6).coerceAtLeast(12),
                    onReplay = { roundKey++ },
                    onBack = onExit,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
