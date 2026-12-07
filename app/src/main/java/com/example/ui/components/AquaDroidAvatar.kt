package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AquaElementType
import com.example.model.DroidMood
import com.example.model.EvolutionStage
import com.example.model.GrowthStage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class EmotionalGesture {
    NONE,
    HAPPY_HOP,
    LOVE_HEART_EYES,
    SPARKLE_EXCITED,
    PLAYING_TOY
}

@Composable
fun AquaDroidAvatar(
    elementType: AquaElementType,
    stage: EvolutionStage,
    growthStage: GrowthStage = GrowthStage.CHILD,
    mood: DroidMood = DroidMood.FELIZ,
    boredom: Int = 15,
    hueShift: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    tiltDegrees: Float = 0f,
    eggProgress: Float = 0f,
    isNeglectedBadForm: Boolean = false,
    neglectLevel: Int = 0,
    skinDirtFactor: Float = 0f,
    contaminationSeverity: Float = 0f,
    isDead: Boolean = false,
    equippedClothingId: String? = null,
    equippedAccessoryId: String? = null,
    equippedDecorId: String? = null,
    activeToyId: String? = null,
    equippedElectronicId: String? = null,
    emotionalGesture: EmotionalGesture = EmotionalGesture.NONE,
    avatarSize: Dp = 190.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "aquadroid_idle")
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_cycle"
    )
    val blinkClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink_cycle"
    )

    val rawPrimary = shiftColorHue(elementType.primaryColor, hueShift)
    val rawSecondary = shiftColorHue(elementType.secondaryColor, hueShift)
    val rawGlow = shiftColorHue(elementType.glowColor, hueShift)

    val isContaminated = isNeglectedBadForm || neglectLevel >= 3
    val sev = contaminationSeverity.coerceIn(0f, 1f)
    val dirt = skinDirtFactor.coerceIn(0f, 1f)

    // Progressive tinting: healthy -> muddy rebel skin -> toxic contaminated -> dead slate
    val primary = when {
        isDead -> Color(0xFF4F5559)
        isContaminated -> lerp(Color(0xFF5D6D47), Color(0xFF394225), sev)
        dirt > 0f -> lerp(rawPrimary, Color(0xFF6B6A49), dirt * 0.65f)
        else -> rawPrimary
    }
    val secondary = when {
        isDead -> Color(0xFF7B8286)
        isContaminated -> lerp(Color(0xFF98A17A), Color(0xFF5A633E), sev)
        dirt > 0f -> lerp(rawSecondary, Color(0xFF9C9975), dirt * 0.65f)
        else -> rawSecondary
    }
    val glow = when {
        isDead -> Color(0xFF647068)
        isContaminated -> lerp(Color(0xFF7D8B58), Color(0xFF4B572B), sev)
        dirt > 0f -> lerp(rawGlow, Color(0xFF7E8254), dirt * 0.65f)
        else -> rawGlow
    }
    val isBlinking = !isDead && mood != DroidMood.DORMIDO && blinkClock > 0.93f

    Canvas(modifier = modifier.size(avatarSize)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        if (growthStage == GrowthStage.EGG) {
            drawCrystalEgg(
                cx = cx,
                cy = h * 0.54f,
                r = minOf(w, h) * 0.28f,
                breath = breath,
                eggProgress = eggProgress,
                scaleX = scaleX,
                scaleY = scaleY,
                tiltDegrees = tiltDegrees,
                primary = primary,
                secondary = secondary,
                glow = glow
            )
            return@Canvas
        }

        val emotionHop = when {
            isDead -> 0f
            emotionalGesture == EmotionalGesture.HAPPY_HOP || emotionalGesture == EmotionalGesture.PLAYING_TOY ->
                -abs(sin(breath * 3f)) * (h * 0.055f)
            growthStage == GrowthStage.BABY -> -abs(sin(breath * 1.6f)) * (h * 0.032f)
            mood == DroidMood.RADIANTE -> -abs(sin(breath * 2f)) * (h * 0.03f)
            else -> 0f
        }
        val shake = when {
            isDead -> 0f
            mood == DroidMood.ENOJADO || mood == DroidMood.GROSERO -> sin(breath * 11f) * 2.6f
            mood == DroidMood.HAMBRIENTO || mood == DroidMood.SED -> sin(breath * 8f) * 2.2f
            else -> 0f
        }
        val floatOffset = if (isDead) sin(breath * 0.5f) * (h * 0.014f) + h * 0.06f else sin(breath) * (h * 0.025f) + emotionHop
        val cy = h * 0.54f + floatOffset

        val r = when (growthStage) {
            GrowthStage.BABY -> minOf(w, h) * 0.23f
            GrowthStage.CHILD -> minOf(w, h) * 0.24f
            GrowthStage.TEEN -> minOf(w, h) * 0.255f
            GrowthStage.ADULT -> minOf(w, h) * 0.265f
            GrowthStage.EGG -> minOf(w, h) * 0.28f
        }

        // 0. Habitat Decor behind/around AquaDroid
        drawEquippedDecor(equippedDecorId, cx, cy, r, breath)

        // 1. Radiant Frutiger Aero Backdrop Aura (toxic / ghostly when contaminated or dead)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = if (isDead) 0.30f else 0.44f), glow.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 2.18f
            ),
            radius = r * 2.18f,
            center = Offset(cx, cy)
        )

        val breathSquashX = if (isDead) 1.03f else 1f + sin(breath) * 0.026f
        val breathSquashY = if (isDead) 0.95f else 1f - sin(breath) * 0.026f
        val effectiveTilt = if (isDead) -24f + tiltDegrees * 0.3f else tiltDegrees + shake * 0.65f

        rotate(degrees = effectiveTilt, pivot = Offset(cx, cy)) {
            scale(scaleX = scaleX * breathSquashX, scaleY = scaleY * breathSquashY, pivot = Offset(cx, cy)) {

                if (growthStage == GrowthStage.BABY) {
                    val br = r * 1.06f
                    val sway = sin(breath * 1.5f) * br * 0.1f

                    drawEquippedClothingBack(equippedClothingId, cx, cy - br * 0.1f, br * 1.7f, br * 0.95f, br, breath)

                    for (dir in listOf(-1f, 1f)) {
                        val aStart = Offset(cx + dir * br * 0.35f, cy - br * 0.85f)
                        val aEnd = Offset(cx + dir * br * 0.56f + sway, cy - br * 1.34f)
                        drawLine(secondary, aStart, aEnd, br * 0.11f, StrokeCap.Round)
                        drawCircle(Brush.radialGradient(listOf(Color.White, glow)), br * 0.15f, aEnd)
                    }

                    val handBob = sin(breath * 2.5f) * br * 0.12f
                    drawCircle(Brush.radialGradient(listOf(Color.White, secondary)), br * 0.25f, Offset(cx - br * 1.08f, cy + br * 0.12f - handBob))
                    drawCircle(Brush.radialGradient(listOf(Color.White, secondary)), br * 0.25f, Offset(cx + br * 1.08f, cy + br * 0.12f + handBob))

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.9f), secondary.copy(alpha = 0.94f), primary.copy(alpha = 0.95f)),
                            center = Offset(cx - br * 0.3f, cy - br * 0.32f),
                            radius = br * 1.45f
                        ),
                        radius = br,
                        center = Offset(cx, cy)
                    )
                    // Liquid sloshing core wave inside Baby bubble
                    drawLiquidSloshWave(cx, cy + br * 0.22f, br * 0.82f, br * 0.32f, breath, glow)
                    drawCircle(Color.White.copy(alpha = 0.82f), br, Offset(cx, cy), style = Stroke(2.6f))
                    drawArc(
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), Color.Transparent)),
                        startAngle = 200f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(cx - br * 0.78f, cy - br * 0.78f),
                        size = Size(br * 1.56f, br * 1.2f),
                        style = Stroke(width = br * 0.16f, cap = StrokeCap.Round)
                    )

                    drawEquippedClothingFront(equippedClothingId, cx, cy - br * 0.05f, br * 1.72f, br * 0.98f, br)

                    val eyeY = cy - br * 0.1f
                    val eyeOffsetX = br * 0.36f
                    val eyeRadius = br * 0.15f
                    drawEmotionalEyes(
                        cx = cx,
                        eyeY = eyeY,
                        eyeOffsetX = eyeOffsetX,
                        eyeRadius = eyeRadius,
                        breath = breath,
                        mood = mood,
                        boredom = boredom,
                        isBlinking = isBlinking,
                        emotionalGesture = emotionalGesture,
                        isChildComplex = false,
                        isNeglected = isContaminated,
                        isDead = isDead
                    )
                    if (!isDead && !isContaminated && neglectLevel < 2 && mood != DroidMood.ENOJADO && mood != DroidMood.GROSERO) {
                        drawCircle(Color(0xFFFF7597).copy(alpha = 0.5f), br * 0.17f, Offset(cx - eyeOffsetX - br * 0.16f, eyeY + br * 0.2f))
                        drawCircle(Color(0xFFFF7597).copy(alpha = 0.5f), br * 0.17f, Offset(cx + eyeOffsetX + br * 0.16f, eyeY + br * 0.2f))
                    }
                    drawEmotionalMouth(cx, eyeY + br * 0.18f, br, mood, boredom, isBaby = true, isNeglected = isContaminated, isDead = isDead)

                    drawEquippedAccessory(equippedAccessoryId, cx, cy, cy - br, eyeY, eyeOffsetX, br)
                    drawActiveToy(activeToyId, cx, cy, br, breath)
                } else {
                    // ============================================================
                    // CHILD / TEEN / ADULT: Rich Liquid Proportions & Emotion!
                    // ============================================================
                    val isTeen = growthStage == GrowthStage.TEEN
                    val isAdult = growthStage == GrowthStage.ADULT

                    // Stage-based Orbiting Satellites & Adult Guardian Halo
                    val satCount = when {
                        isAdult || stage == EvolutionStage.SUPREMO -> 5
                        isTeen -> 3
                        else -> 2
                    }
                    for (i in 0 until satCount) {
                        val angle = breath * (if (isAdult) 1.2f else 1f) + i * (2f * PI.toFloat() / satCount)
                        val ox = cx + cos(angle) * r * (if (isAdult) 1.72f else 1.56f)
                        val oy = cy - r * 0.15f + sin(angle * 2f) * r * 0.36f
                        drawCircle(
                            brush = Brush.radialGradient(colors = listOf(Color.White, glow), center = Offset(ox, oy), radius = r * 0.17f),
                            radius = if (isAdult) r * 0.15f else r * 0.13f,
                            center = Offset(ox, oy)
                        )
                    }

                    // Adult Sovereign Crystal Wings
                    if (isAdult) {
                        val wingFlap = sin(breath * 1.4f) * r * 0.16f
                        for (dir in listOf(-1f, 1f)) {
                            val wing = Path().apply {
                                moveTo(cx + dir * r * 0.65f, cy - r * 0.25f)
                                quadraticTo(cx + dir * r * 1.95f, cy - r * 0.95f + wingFlap, cx + dir * r * 1.72f, cy + r * 0.25f)
                                quadraticTo(cx + dir * r * 1.25f, cy + r * 0.45f, cx + dir * r * 0.72f, cy + r * 0.45f)
                                close()
                            }
                            drawPath(wing, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), glow.copy(alpha = 0.55f))))
                            drawPath(wing, Color.White.copy(alpha = 0.85f), style = Stroke(2f))
                        }
                    }

                    drawTypeBackTraits(elementType, cx, cy, r, breath, primary, secondary, glow)

                    val bodyW = when {
                        isAdult -> r * 2.02f
                        isTeen -> r * 1.88f
                        else -> r * 1.94f
                    }
                    val bodyH = when {
                        isAdult -> r * 1.46f
                        isTeen -> r * 1.38f
                        else -> r * 1.25f
                    }
                    val bodyTop = cy - bodyH * 0.22f

                    drawEquippedClothingBack(equippedClothingId, cx, bodyTop, bodyW, bodyH, r, breath)

                    // Articulated Expressive Arms / Fins
                    val armCheer = when {
                        emotionalGesture == EmotionalGesture.HAPPY_HOP || emotionalGesture == EmotionalGesture.LOVE_HEART_EYES ->
                            -r * 0.38f + sin(breath * 4f) * r * 0.2f
                        mood == DroidMood.ABURRIDO || mood == DroidMood.TRISTE -> r * 0.25f
                        mood == DroidMood.ENOJADO || mood == DroidMood.GROSERO -> -r * 0.15f + sin(breath * 6f) * r * 0.08f
                        else -> sin(breath * 1.4f) * (r * 0.12f)
                    }
                    val armWidth = if (isTeen) r * 0.32f else r * 0.35f
                    val armHeight = if (isAdult) r * 0.92f else r * 0.84f
                    val armSpread = bodyW * 0.52f + r * 0.26f

                    for (dir in listOf(-1f, 1f)) {
                        val ax = if (dir < 0) cx - armSpread else cx + armSpread - armWidth
                        val ay = bodyTop + r * 0.06f + (if (dir < 0) armCheer else -armCheer * 0.7f)
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(secondary, primary)),
                            topLeft = Offset(ax, ay),
                            size = Size(armWidth, armHeight),
                            cornerRadius = CornerRadius(armWidth / 2f, armWidth / 2f)
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.52f),
                            topLeft = Offset(ax + armWidth * 0.15f, ay + armHeight * 0.06f),
                            size = Size(armWidth * 0.34f, armHeight * 0.55f),
                            cornerRadius = CornerRadius(armWidth / 4f, armWidth / 4f)
                        )
                    }

                    // Articulated Legs & Feet
                    val footW = r * 0.38f
                    val footH = if (isAdult || isTeen) r * 0.52f else r * 0.44f
                    val footY = bodyTop + bodyH - r * 0.12f
                    drawRoundRect(Brush.verticalGradient(listOf(primary, primary.copy(alpha = 0.78f))), Offset(cx - bodyW * 0.3f, footY), Size(footW, footH), CornerRadius(footW / 2f, footW / 2f))
                    drawRoundRect(Brush.verticalGradient(listOf(primary, primary.copy(alpha = 0.78f))), Offset(cx + bodyW * 0.3f - footW, footY), Size(footW, footH), CornerRadius(footW / 2f, footW / 2f))

                    // Glass Torso + Liquid Slosh Wave + Glowing Energy Core
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(secondary.copy(alpha = 0.92f), primary.copy(alpha = 0.94f)),
                            center = Offset(cx - r * 0.25f, bodyTop + bodyH * 0.25f),
                            radius = r * 1.65f
                        ),
                        topLeft = Offset(cx - bodyW / 2f, bodyTop),
                        size = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(r * 0.46f, r * 0.46f)
                    )
                    // Liquid Sine Meniscus Wave inside torso!
                    drawLiquidSloshWave(cx, bodyTop + bodyH * 0.55f, bodyW * 0.42f, bodyH * 0.28f, breath, glow)

                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.72f),
                        topLeft = Offset(cx - bodyW / 2f, bodyTop),
                        size = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(r * 0.46f, r * 0.46f),
                        style = Stroke(width = 2.4f)
                    )
                    drawLine(Color.White.copy(alpha = 0.65f), Offset(cx - bodyW * 0.44f, bodyTop + r * 0.04f), Offset(cx + bodyW * 0.44f, bodyTop + r * 0.04f), strokeWidth = 3.2f, cap = StrokeCap.Round)

                    // Core crystal (diamond for Adult, orb for Child/Teen)
                    val coreY = bodyTop + bodyH * 0.54f
                    if (isAdult) {
                        val coreGem = Path().apply {
                            moveTo(cx, coreY - r * 0.28f)
                            lineTo(cx + r * 0.24f, coreY)
                            lineTo(cx, coreY + r * 0.28f)
                            lineTo(cx - r * 0.24f, coreY)
                            close()
                        }
                        drawPath(coreGem, Brush.radialGradient(listOf(Color.White, glow)))
                        drawPath(coreGem, Color.White, style = Stroke(2f))
                    } else {
                        drawCircle(Brush.radialGradient(listOf(Color.White, glow), Offset(cx, coreY), r * 0.28f), r * 0.22f, Offset(cx, coreY))
                    }

                    drawEquippedClothingFront(equippedClothingId, cx, bodyTop, bodyW, bodyH, r)

                    // Head Dome & Type Antennae
                    val headCenterY = bodyTop - r * 0.14f
                    val headTop = headCenterY - (if (isTeen || isAdult) r * 0.92f else r * 0.88f)
                    drawTypeAntennae(elementType, stage, cx, headTop, r, breath, primary, secondary, glow)

                    val headLeft = cx - bodyW / 2f
                    val headHeight = (headCenterY - headTop) * 2.02f
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(secondary.copy(alpha = 0.96f), primary),
                            center = Offset(cx - r * 0.28f, headTop + r * 0.35f),
                            radius = r * 1.45f
                        ),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(headLeft, headTop),
                        size = Size(bodyW, headHeight)
                    )
                    drawArc(Color.White.copy(alpha = 0.78f), 180f, 180f, false, Offset(headLeft, headTop), Size(bodyW, headHeight), style = Stroke(width = 2.4f))
                    drawArc(
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.78f), Color.Transparent)),
                        startAngle = 198f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(headLeft + r * 0.22f, headTop + r * 0.14f),
                        size = Size(bodyW - r * 0.44f, headHeight * 0.65f),
                        style = Stroke(width = r * 0.16f, cap = StrokeCap.Round)
                    )

                    val eyeY = headCenterY - r * 0.22f
                    val eyeOffsetX = r * 0.40f
                    val eyeRadius = if (isTeen) r * 0.135f else r * 0.145f

                    drawEmotionalEyes(
                        cx = cx,
                        eyeY = eyeY,
                        eyeOffsetX = eyeOffsetX,
                        eyeRadius = eyeRadius,
                        breath = breath,
                        mood = mood,
                        boredom = boredom,
                        isBlinking = isBlinking,
                        emotionalGesture = emotionalGesture,
                        isChildComplex = true,
                        isNeglected = isContaminated,
                        isDead = isDead
                    )

                    if (!isDead && !isContaminated && neglectLevel < 2 && mood != DroidMood.ENOJADO && mood != DroidMood.GROSERO) {
                        val cheekAlpha = if (emotionalGesture == EmotionalGesture.LOVE_HEART_EYES) 0.68f else 0.42f
                        drawCircle(Color(0xFFFF7597).copy(alpha = cheekAlpha), r * 0.15f, Offset(cx - eyeOffsetX - r * 0.18f, eyeY + r * 0.16f))
                        drawCircle(Color(0xFFFF7597).copy(alpha = cheekAlpha), r * 0.15f, Offset(cx + eyeOffsetX + r * 0.18f, eyeY + r * 0.16f))
                    }

                    if (!isDead && (mood == DroidMood.ABURRIDO || mood == DroidMood.HAMBRIENTO || mood == DroidMood.SED || mood == DroidMood.TRISTE)) {
                        drawOval(Color(0xFF9BF6FF), Offset(cx + r * 0.62f, headTop + r * 0.34f), Size(r * 0.13f, r * 0.22f))
                    }

                    drawEmotionalMouth(cx, eyeY + r * 0.15f, r, mood, boredom, isBaby = false, isNeglected = isContaminated, isDead = isDead)

                    drawEquippedAccessory(equippedAccessoryId, cx, headCenterY, headTop, eyeY, eyeOffsetX, r)
                    drawActiveToy(activeToyId, cx, cy, r, breath)
                    drawEquippedElectronic(equippedElectronicId, cx, cy, r, breath)
                }

                // Dirty skin smudges during rebel/neglect day 1-4
                if (dirt > 0f || neglectLevel >= 2) {
                    drawSkinDirtSmudges(cx, cy, r, dirt.coerceAtLeast(if (neglectLevel >= 2) 0.45f else 0f))
                }

                // Progressive trash, toxic sludge drips, buzzing flies & ghost halo
                if (isContaminated || isDead) {
                    drawNeglectedTrashOverlay(cx, cy, r, breath, severity = if (isDead) 1f else sev.coerceAtLeast(0.35f), isDead = isDead)
                }
            }
        }
    }
}

private fun DrawScope.drawLiquidSloshWave(
    cx: Float,
    cy: Float,
    halfW: Float,
    ampH: Float,
    breath: Float,
    glow: Color
) {
    val wave = Path().apply {
        moveTo(cx - halfW, cy + ampH)
        val steps = 8
        for (i in 0..steps) {
            val t = i.toFloat() / steps.toFloat()
            val wx = (cx - halfW) + t * halfW * 2f
            val wy = cy + sin(breath * 2.2f + t * 5f) * ampH * 0.32f
            lineTo(wx, wy)
        }
        lineTo(cx + halfW, cy + ampH)
        close()
    }
    drawPath(wave, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.42f), glow.copy(alpha = 0.55f))))
}

private fun DrawScope.drawSkinDirtSmudges(
    cx: Float,
    cy: Float,
    r: Float,
    dirtFactor: Float
) {
    val alpha = (0.28f + dirtFactor * 0.45f).coerceIn(0.25f, 0.78f)
    drawCircle(Color(0xFF5D462B).copy(alpha = alpha), r * 0.19f, Offset(cx - r * 0.36f, cy + r * 0.28f))
    drawCircle(Color(0xFF4F5A29).copy(alpha = alpha), r * 0.16f, Offset(cx + r * 0.42f, cy - r * 0.14f))
    drawCircle(Color(0xFF634B30).copy(alpha = alpha * 0.85f), r * 0.13f, Offset(cx - r * 0.16f, cy - r * 0.52f))
    if (dirtFactor >= 0.55f) {
        drawCircle(Color(0xFF465224).copy(alpha = alpha), r * 0.22f, Offset(cx + r * 0.22f, cy + r * 0.44f))
    }
}

private fun DrawScope.drawNeglectedTrashOverlay(
    cx: Float,
    cy: Float,
    r: Float,
    breath: Float,
    severity: Float,
    isDead: Boolean
) {
    // Mud/grime splotches & toxic slime drips escalating with contamination severity
    drawCircle(Color(0xFF43321E).copy(alpha = 0.58f + severity * 0.25f), r * (0.22f + severity * 0.08f), Offset(cx - r * 0.38f, cy + r * 0.35f))
    drawCircle(Color(0xFF3E561B).copy(alpha = 0.54f + severity * 0.28f), r * (0.2f + severity * 0.08f), Offset(cx + r * 0.44f, cy - r * 0.05f))

    // Toxic ooze drip streaks
    val slimeColor = Color(0xFF70972B).copy(alpha = 0.55f + severity * 0.3f)
    drawRoundRect(slimeColor, Offset(cx - r * 0.48f, cy - r * 0.22f), Size(r * 0.12f, r * (0.38f + severity * 0.35f)), CornerRadius(8f, 8f))
    drawRoundRect(slimeColor, Offset(cx + r * 0.24f, cy - r * 0.18f), Size(r * 0.10f, r * (0.30f + severity * 0.32f)), CornerRadius(8f, 8f))

    // Crumpled trash can & fishbone nearby
    val trashX = cx - r * 1.45f
    val trashY = cy + r * 0.72f + sin(breath * 1.4f) * r * 0.08f
    drawRoundRect(Color(0xFF7D8597), Offset(trashX - r * 0.2f, trashY - r * 0.16f), Size(r * 0.4f, r * 0.32f), CornerRadius(6f, 6f))
    drawLine(Color(0xFF33415C), Offset(trashX - r * 0.15f, trashY), Offset(trashX + r * 0.15f, trashY), strokeWidth = 2.5f)

    // Fishbone
    val fx = cx + r * 1.42f
    val fy = cy + r * 0.78f
    drawLine(Color(0xFFE5E5E5), Offset(fx - r * 0.25f, fy), Offset(fx + r * 0.25f, fy), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(Color(0xFFE5E5E5), Offset(fx - r * 0.08f, fy - r * 0.12f), Offset(fx - r * 0.08f, fy + r * 0.12f), strokeWidth = 2.2f)
    drawLine(Color(0xFFE5E5E5), Offset(fx + r * 0.08f, fy - r * 0.12f), Offset(fx + r * 0.08f, fy + r * 0.12f), strokeWidth = 2.2f)

    // Toxic skull/bio-haze ring + buzzing flies scaling with severity
    val flyCount = (2 + (severity * 3f).toInt()).coerceIn(2, 5)
    for (i in 0 until flyCount) {
        val angle = breath * 3.5f + i * (2f * PI.toFloat() / flyCount)
        val bx = cx + cos(angle) * r * (1.08f + (i % 2) * 0.18f)
        val by = cy - r * 1.32f + sin(angle * 2f) * r * 0.18f
        drawCircle(Color(0xFF1E293B), r * 0.07f, Offset(bx, by))
        drawCircle(Color.White.copy(alpha = 0.7f), r * 0.05f, Offset(bx + r * 0.06f, by - r * 0.05f))
    }

    if (isDead) {
        // Pale translucent spirit halo drifting above contaminated body
        val haloY = cy - r * 1.62f + sin(breath) * r * 0.08f
        drawOval(
            color = Color(0xFFD8F3DC).copy(alpha = 0.72f),
            topLeft = Offset(cx - r * 0.45f, haloY),
            size = Size(r * 0.9f, r * 0.22f),
            style = Stroke(width = r * 0.08f)
        )
    }
}

private fun DrawScope.drawCrystalEgg(
    cx: Float,
    cy: Float,
    r: Float,
    breath: Float,
    eggProgress: Float,
    scaleX: Float,
    scaleY: Float,
    tiltDegrees: Float,
    primary: Color,
    secondary: Color,
    glow: Color
) {
    val wobble = sin(breath * (1.8f + eggProgress * 2.5f)) * (3f + eggProgress * 7f) + tiltDegrees
    drawCircle(
        brush = Brush.radialGradient(listOf(glow.copy(alpha = 0.55f), Color.Transparent)),
        radius = r * 2.1f,
        center = Offset(cx, cy)
    )
    rotate(degrees = wobble, pivot = Offset(cx, cy + r * 0.5f)) {
        scale(scaleX = scaleX * (1f + sin(breath) * 0.02f), scaleY = scaleY * (1f - sin(breath) * 0.02f), pivot = Offset(cx, cy)) {
            val eggPath = Path().apply {
                moveTo(cx, cy - r * 1.38f)
                cubicTo(cx + r * 1.05f, cy - r * 1.25f, cx + r * 1.15f, cy + r * 0.95f, cx, cy + r * 1.08f)
                cubicTo(cx - r * 1.15f, cy + r * 0.95f, cx - r * 1.05f, cy - r * 1.25f, cx, cy - r * 1.38f)
                close()
            }
            drawPath(
                eggPath,
                Brush.radialGradient(
                    colors = listOf(Color.White, secondary, primary),
                    center = Offset(cx - r * 0.25f, cy - r * 0.45f),
                    radius = r * 1.7f
                )
            )
            drawPath(eggPath, Color.White.copy(alpha = 0.85f), style = Stroke(3.2f))

            val pulse = 0.9f + 0.12f * sin(breath * 2.4f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, glow.copy(alpha = 0.8f), Color.Transparent)),
                radius = r * 0.46f * pulse,
                center = Offset(cx, cy + r * 0.08f)
            )

            drawCircle(Color.White.copy(alpha = 0.65f), r * 0.14f, Offset(cx - r * 0.35f, cy - r * 0.4f))
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.1f, Offset(cx + r * 0.38f, cy + r * 0.25f))
            drawCircle(Color.White.copy(alpha = 0.48f), r * 0.18f, Offset(cx + r * 0.25f, cy - r * 0.55f))

            if (eggProgress > 0.55f) {
                val crack = Path().apply {
                    moveTo(cx - r * 0.25f, cy - r * 0.18f)
                    lineTo(cx - r * 0.04f, cy - r * 0.04f)
                    lineTo(cx + r * 0.14f, cy - r * 0.22f)
                    lineTo(cx + r * 0.32f, cy - r * 0.06f)
                }
                drawPath(crack, Color.White.copy(alpha = (eggProgress - 0.4f).coerceIn(0.2f, 0.95f)), style = Stroke(3f, cap = StrokeCap.Round))
            }
        }
    }
}

private fun DrawScope.drawEmotionalEyes(
    cx: Float,
    eyeY: Float,
    eyeOffsetX: Float,
    eyeRadius: Float,
    breath: Float,
    mood: DroidMood,
    boredom: Int,
    isBlinking: Boolean,
    emotionalGesture: EmotionalGesture,
    isChildComplex: Boolean,
    isNeglected: Boolean,
    isDead: Boolean = false
) {
    val pupilDriftX = sin(breath * 0.8f) * eyeRadius * 0.3f

    if (isChildComplex && !isDead) {
        val browY = eyeY - eyeRadius * 1.48f
        for (dir in listOf(-1f, 1f)) {
            val bx = cx + dir * eyeOffsetX
            val tilt = when {
                isNeglected || mood == DroidMood.ENOJADO || mood == DroidMood.GROSERO -> dir * eyeRadius * 0.65f
                mood == DroidMood.TRISTE || mood == DroidMood.HAMBRIENTO || mood == DroidMood.SED -> dir * -eyeRadius * 0.48f
                mood == DroidMood.ABURRIDO -> 0f
                else -> dir * eyeRadius * 0.25f
            }
            drawLine(
                color = if (isNeglected || mood == DroidMood.ENOJADO) Color(0xFF062038) else Color.White.copy(alpha = 0.88f),
                start = Offset(bx - eyeRadius * 0.72f, browY - tilt),
                end = Offset(bx + eyeRadius * 0.72f, browY + tilt),
                strokeWidth = eyeRadius * 0.44f,
                cap = StrokeCap.Round
            )
        }
    }

    when {
        isDead || mood == DroidMood.MUERTO -> {
            // Classic X X eyes
            val xr = eyeRadius * 0.92f
            val stroke = eyeRadius * 0.42f
            for (ex in listOf(cx - eyeOffsetX, cx + eyeOffsetX)) {
                drawLine(Color(0xFF1A1E21), Offset(ex - xr, eyeY - xr), Offset(ex + xr, eyeY + xr), stroke, StrokeCap.Round)
                drawLine(Color(0xFF1A1E21), Offset(ex - xr, eyeY + xr), Offset(ex + xr, eyeY - xr), stroke, StrokeCap.Round)
            }
        }
        mood == DroidMood.DORMIDO -> {
            drawArc(Color.White, 20f, 140f, false, Offset(cx - eyeOffsetX - eyeRadius, eyeY - eyeRadius * 0.4f), Size(eyeRadius * 2f, eyeRadius * 1.2f), style = Stroke(eyeRadius * 0.55f, cap = StrokeCap.Round))
            drawArc(Color.White, 20f, 140f, false, Offset(cx + eyeOffsetX - eyeRadius, eyeY - eyeRadius * 0.4f), Size(eyeRadius * 2f, eyeRadius * 1.2f), style = Stroke(eyeRadius * 0.55f, cap = StrokeCap.Round))
        }
        emotionalGesture == EmotionalGesture.LOVE_HEART_EYES && !isNeglected && mood != DroidMood.ENOJADO -> {
            for (ex in listOf(cx - eyeOffsetX, cx + eyeOffsetX)) {
                drawCircle(Color(0xFFFF4D79), eyeRadius * 0.75f, Offset(ex - eyeRadius * 0.45f, eyeY - eyeRadius * 0.25f))
                drawCircle(Color(0xFFFF4D79), eyeRadius * 0.75f, Offset(ex + eyeRadius * 0.45f, eyeY - eyeRadius * 0.25f))
                val heartTip = Path().apply {
                    moveTo(ex - eyeRadius * 1.1f, eyeY)
                    lineTo(ex + eyeRadius * 1.1f, eyeY)
                    lineTo(ex, eyeY + eyeRadius * 1.25f)
                    close()
                }
                drawPath(heartTip, Color(0xFFFF4D79))
            }
        }
        isBlinking -> {
            drawLine(Color.White, Offset(cx - eyeOffsetX - eyeRadius, eyeY), Offset(cx - eyeOffsetX + eyeRadius, eyeY), eyeRadius * 0.55f, StrokeCap.Round)
            drawLine(Color.White, Offset(cx + eyeOffsetX - eyeRadius, eyeY), Offset(cx + eyeOffsetX + eyeRadius, eyeY), eyeRadius * 0.55f, StrokeCap.Round)
        }
        mood == DroidMood.ADICTO -> {
            // Hypnotic screen-glaze eyes
            for (ex in listOf(cx - eyeOffsetX, cx + eyeOffsetX)) {
                drawCircle(Color(0xFF062038), eyeRadius * 1.1f, Offset(ex, eyeY))
                drawRoundRect(Color(0xFF56E2FF), Offset(ex - eyeRadius * 0.45f, eyeY - eyeRadius * 0.3f), Size(eyeRadius * 0.9f, eyeRadius * 0.6f), CornerRadius(3f, 3f))
            }
        }
        mood == DroidMood.TRISTE -> {
            for (ex in listOf(cx - eyeOffsetX, cx + eyeOffsetX)) {
                drawCircle(Color(0xFF062038), eyeRadius * 0.95f, Offset(ex, eyeY))
                drawCircle(Color(0xFF9BF6FF), eyeRadius * 0.35f, Offset(ex, eyeY + eyeRadius * 1.2f))
                drawCircle(Color.White, eyeRadius * 0.38f, Offset(ex - eyeRadius * 0.25f, eyeY - eyeRadius * 0.25f))
            }
        }
        isNeglected || mood == DroidMood.ENOJADO || mood == DroidMood.GROSERO -> {
            for (ex in listOf(cx - eyeOffsetX, cx + eyeOffsetX)) {
                drawCircle(Color(0xFF062038), eyeRadius * 0.92f, Offset(ex + pupilDriftX, eyeY + eyeRadius * 0.12f))
                drawCircle(Color(0xFFFF595E), eyeRadius * 0.28f, Offset(ex + pupilDriftX, eyeY + eyeRadius * 0.12f))
            }
        }
        mood == DroidMood.ABURRIDO || boredom >= 70 -> {
            val sideLook = eyeRadius * 0.34f
            for (ex in listOf(cx - eyeOffsetX, cx + eyeOffsetX)) {
                drawCircle(Color.White.copy(alpha = 0.72f), eyeRadius * 1.05f, Offset(ex, eyeY))
                drawCircle(Color(0xFF062038), eyeRadius * 0.65f, Offset(ex + sideLook, eyeY + eyeRadius * 0.15f))
                // Heavy drooping half-eyelid
                drawArc(
                    color = Color(0xFF28557A).copy(alpha = 0.85f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(ex - eyeRadius * 1.08f, eyeY - eyeRadius * 1.08f),
                    size = Size(eyeRadius * 2.16f, eyeRadius * 1.65f)
                )
                drawLine(Color.White, Offset(ex - eyeRadius * 1.1f, eyeY - eyeRadius * 0.15f), Offset(ex + eyeRadius * 1.1f, eyeY - eyeRadius * 0.15f), eyeRadius * 0.42f, StrokeCap.Round)
            }
        }
        emotionalGesture == EmotionalGesture.SPARKLE_EXCITED || mood == DroidMood.RADIANTE || mood == DroidMood.EMOCIONADO -> {
            drawCircle(Color(0xFF062038), eyeRadius * 1.18f, Offset(cx - eyeOffsetX + pupilDriftX, eyeY))
            drawCircle(Color(0xFF062038), eyeRadius * 1.18f, Offset(cx + eyeOffsetX + pupilDriftX, eyeY))
            drawCircle(Color.White, eyeRadius * 0.5f, Offset(cx - eyeOffsetX - eyeRadius * 0.28f + pupilDriftX, eyeY - eyeRadius * 0.3f))
            drawCircle(Color.White, eyeRadius * 0.5f, Offset(cx + eyeOffsetX - eyeRadius * 0.28f + pupilDriftX, eyeY - eyeRadius * 0.3f))
            drawCircle(Color(0xFFFFEA9F), eyeRadius * 0.26f, Offset(cx - eyeOffsetX + eyeRadius * 0.35f, eyeY + eyeRadius * 0.3f))
            drawCircle(Color(0xFFFFEA9F), eyeRadius * 0.26f, Offset(cx + eyeOffsetX + eyeRadius * 0.35f, eyeY + eyeRadius * 0.3f))
        }
        else -> {
            drawCircle(Color(0xFF062038), eyeRadius, Offset(cx - eyeOffsetX + pupilDriftX, eyeY))
            drawCircle(Color(0xFF062038), eyeRadius, Offset(cx + eyeOffsetX + pupilDriftX, eyeY))
            drawCircle(Color.White, eyeRadius * 0.42f, Offset(cx - eyeOffsetX - eyeRadius * 0.28f + pupilDriftX, eyeY - eyeRadius * 0.28f))
            drawCircle(Color.White, eyeRadius * 0.42f, Offset(cx + eyeOffsetX - eyeRadius * 0.28f + pupilDriftX, eyeY - eyeRadius * 0.28f))
        }
    }
}

private fun DrawScope.drawEmotionalMouth(
    cx: Float,
    mouthY: Float,
    r: Float,
    mood: DroidMood,
    boredom: Int,
    isBaby: Boolean,
    isNeglected: Boolean,
    isDead: Boolean = false
) {
    when {
        isDead || mood == DroidMood.MUERTO -> {
            val wavy = Path().apply {
                moveTo(cx - r * 0.16f, mouthY + r * 0.04f)
                quadraticTo(cx - r * 0.08f, mouthY - r * 0.03f, cx, mouthY + r * 0.04f)
                quadraticTo(cx + r * 0.08f, mouthY + r * 0.11f, cx + r * 0.16f, mouthY + r * 0.04f)
            }
            drawPath(wavy, Color(0xFF1A1E21), style = Stroke(r * 0.06f, cap = StrokeCap.Round))
        }
        isNeglected || mood == DroidMood.GROSERO -> {
            // Grumpy frown + cheeky sticking-out tongue
            drawArc(Color(0xFF062038), 200f, 140f, false, Offset(cx - r * 0.16f, mouthY + r * 0.02f), Size(r * 0.32f, r * 0.18f), style = Stroke(r * 0.068f, cap = StrokeCap.Round))
            drawOval(Color(0xFFFF6B8B), Offset(cx + r * 0.04f, mouthY + r * 0.08f), Size(r * 0.14f, r * 0.16f))
        }
        mood == DroidMood.ENOJADO || mood == DroidMood.TRISTE -> {
            drawArc(Color(0xFF062038), 195f, 150f, false, Offset(cx - r * 0.15f, mouthY + r * 0.03f), Size(r * 0.3f, r * 0.18f), style = Stroke(r * 0.068f, cap = StrokeCap.Round))
        }
        mood == DroidMood.HAMBRIENTO || mood == DroidMood.SED -> {
            drawCircle(Color(0xFF062038), r * 0.08f, Offset(cx, mouthY + r * 0.04f))
        }
        mood == DroidMood.ABURRIDO || boredom >= 70 -> {
            drawLine(
                Color(0xFF062038),
                Offset(cx - r * 0.13f, mouthY + r * 0.05f),
                Offset(cx + r * 0.13f, mouthY + r * 0.03f),
                r * 0.065f,
                StrokeCap.Round
            )
        }
        mood == DroidMood.DORMIDO -> {
            drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.08f, mouthY + r * 0.04f), Offset(cx + r * 0.08f, mouthY + r * 0.04f), r * 0.06f, StrokeCap.Round)
        }
        else -> {
            val width = if (isBaby) r * 0.34f else r * 0.3f
            drawArc(Color(0xFF062038), 15f, 150f, false, Offset(cx - width / 2f, mouthY - r * 0.04f), Size(width, r * 0.2f), style = Stroke(r * 0.068f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawTypeBackTraits(
    elementType: AquaElementType,
    cx: Float,
    cy: Float,
    r: Float,
    breath: Float,
    primary: Color,
    secondary: Color,
    glow: Color
) {
    val flap = sin(breath * 1.5f) * (r * 0.1f)
    when (elementType) {
        AquaElementType.AERO -> {
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.45f, Offset(cx - r * 1.25f, cy - r * 0.25f + flap))
            drawCircle(Color.White.copy(alpha = 0.45f), r * 0.34f, Offset(cx - r * 1.58f, cy - r * 0.05f + flap))
            drawCircle(Color.White.copy(alpha = 0.55f), r * 0.45f, Offset(cx + r * 1.25f, cy - r * 0.25f + flap))
            drawCircle(Color.White.copy(alpha = 0.45f), r * 0.34f, Offset(cx + r * 1.58f, cy - r * 0.05f + flap))
        }
        AquaElementType.CORAL -> {
            val leftFin = Path().apply {
                moveTo(cx - r * 0.8f, cy)
                quadraticTo(cx - r * 1.75f, cy - r * 0.55f + flap, cx - r * 1.5f, cy + r * 0.55f)
                close()
            }
            val rightFin = Path().apply {
                moveTo(cx + r * 0.8f, cy)
                quadraticTo(cx + r * 1.75f, cy - r * 0.55f + flap, cx + r * 1.5f, cy + r * 0.55f)
                close()
            }
            drawPath(leftFin, secondary.copy(alpha = 0.65f))
            drawPath(rightFin, secondary.copy(alpha = 0.65f))
        }
        AquaElementType.COSMOS -> {
            rotate(degrees = -18f, pivot = Offset(cx, cy)) {
                drawOval(
                    brush = Brush.horizontalGradient(listOf(glow.copy(alpha = 0.25f), Color.White.copy(alpha = 0.8f), glow.copy(alpha = 0.25f))),
                    topLeft = Offset(cx - r * 1.85f, cy - r * 0.32f),
                    size = Size(r * 3.7f, r * 0.72f),
                    style = Stroke(width = r * 0.14f)
                )
            }
        }
        AquaElementType.SOLAR -> {
            for (i in 0 until 8) {
                val a = (i * 45f) + (breath * 12f)
                val rad = a * (PI / 180.0).toFloat()
                drawCircle(glow.copy(alpha = 0.42f), r * 0.22f, Offset(cx + cos(rad) * r * 1.32f, cy - r * 0.15f + sin(rad) * r * 1.32f))
            }
        }
        AquaElementType.GLACIAR -> {
            for (dir in listOf(-1f, 1f)) {
                val shard = Path().apply {
                    moveTo(cx + dir * r * 0.75f, cy - r * 0.25f)
                    lineTo(cx + dir * r * 1.65f, cy - r * 0.55f)
                    lineTo(cx + dir * r * 1.45f, cy + r * 0.35f)
                    close()
                }
                drawPath(shard, secondary.copy(alpha = 0.72f))
                drawPath(shard, Color.White.copy(alpha = 0.8f), style = Stroke(width = 1.6f))
            }
        }
        AquaElementType.TORMENTA -> {
            for (dir in listOf(-1f, 1f)) {
                val bolt = Path().apply {
                    moveTo(cx + dir * r * 0.9f, cy - r * 0.3f)
                    lineTo(cx + dir * r * 1.5f, cy - r * 0.55f + flap)
                    lineTo(cx + dir * r * 1.25f, cy + r * 0.05f)
                    lineTo(cx + dir * r * 1.7f, cy + r * 0.25f - flap)
                }
                drawPath(bolt, secondary, style = Stroke(width = r * 0.1f, cap = StrokeCap.Round))
            }
        }
        AquaElementType.ABISAL -> {
            for (i in 0..5) {
                val angle = breath * 0.8f + i * 1.05f
                drawCircle(glow.copy(alpha = 0.75f), r * 0.09f, Offset(cx + cos(angle) * r * 1.42f, cy + sin(angle * 1.3f) * r * 0.95f))
            }
        }
        AquaElementType.GOTITA -> {
            drawCircle(primary.copy(alpha = 0.24f), r * 1.32f + flap * 0.4f, Offset(cx, cy + r * 0.1f), style = Stroke(width = 2.5f))
        }
    }
}

private fun DrawScope.drawTypeAntennae(
    elementType: AquaElementType,
    stage: EvolutionStage,
    cx: Float,
    headTopY: Float,
    r: Float,
    breath: Float,
    primary: Color,
    secondary: Color,
    glow: Color
) {
    val sway = sin(breath * 1.2f) * r * 0.06f
    val stemWidth = r * 0.11f

    when (elementType) {
        AquaElementType.ABISAL -> {
            val lurePath = Path().apply {
                moveTo(cx, headTopY + r * 0.1f)
                quadraticTo(cx + r * 0.2f, headTopY - r * 0.75f, cx + r * 0.55f + sway, headTopY - r * 0.35f)
            }
            drawPath(lurePath, secondary, style = Stroke(width = stemWidth, cap = StrokeCap.Round))
            val orbCenter = Offset(cx + r * 0.55f + sway, headTopY - r * 0.35f)
            drawCircle(glow.copy(alpha = 0.45f), r * 0.28f, orbCenter)
            drawCircle(Color.White, r * 0.14f, orbCenter)
        }
        AquaElementType.SOLAR -> {
            for (dir in listOf(-1f, 1f)) {
                drawLine(primary, Offset(cx + dir * r * 0.35f, headTopY + r * 0.15f), Offset(cx + dir * r * 0.62f + sway, headTopY - r * 0.35f), stemWidth, StrokeCap.Round)
                drawOval(Brush.radialGradient(listOf(secondary, primary)), Offset(cx + dir * r * 0.55f + sway - r * 0.18f, headTopY - r * 0.55f), Size(r * 0.36f, r * 0.24f))
            }
        }
        AquaElementType.TORMENTA -> {
            for (dir in listOf(-1f, 1f)) {
                val path = Path().apply {
                    moveTo(cx + dir * r * 0.38f, headTopY + r * 0.16f)
                    lineTo(cx + dir * r * 0.65f, headTopY - r * 0.18f)
                    lineTo(cx + dir * r * 0.48f, headTopY - r * 0.20f)
                    lineTo(cx + dir * r * 0.78f + sway, headTopY - r * 0.54f)
                }
                drawPath(path, secondary, style = Stroke(width = stemWidth * 0.9f, cap = StrokeCap.Round))
            }
        }
        AquaElementType.GLACIAR -> {
            for (dir in listOf(-1f, 1f)) {
                drawLine(secondary, Offset(cx + dir * r * 0.42f, headTopY + r * 0.16f), Offset(cx + dir * r * 0.65f, headTopY - r * 0.36f), stemWidth, StrokeCap.Round)
                drawCircle(Color.White, r * 0.12f, Offset(cx + dir * r * 0.65f, headTopY - r * 0.36f))
            }
            val diamond = Path().apply {
                moveTo(cx, headTopY - r * 0.52f)
                lineTo(cx + r * 0.18f, headTopY - r * 0.22f)
                lineTo(cx, headTopY + r * 0.04f)
                lineTo(cx - r * 0.18f, headTopY - r * 0.22f)
                close()
            }
            drawPath(diamond, glow)
            drawPath(diamond, Color.White, style = Stroke(width = 2f))
        }
        else -> {
            for (dir in listOf(-1f, 1f)) {
                val start = Offset(cx + dir * r * 0.38f, headTopY + r * 0.18f)
                val end = Offset(cx + dir * r * 0.66f + sway, headTopY - r * 0.34f)
                drawLine(secondary, start, end, stemWidth, StrokeCap.Round)
                drawCircle(Brush.radialGradient(listOf(Color.White, glow)), r * 0.13f, end)
            }
        }
    }

    if (stage == EvolutionStage.SUPREMO) {
        drawOval(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.55f, headTopY - r * 0.62f + sway * 0.4f), Size(r * 1.1f, r * 0.24f), style = Stroke(r * 0.08f))
    }
}
