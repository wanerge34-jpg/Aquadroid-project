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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.MarinePetCatalog
import com.example.model.MarinePetSpecies
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MarinePetAvatar(
    speciesId: String,
    cleanliness: Int = 90,
    happiness: Int = 90,
    isSleeping: Boolean = false,
    avatarSize: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val species = MarinePetCatalog.byId(speciesId) ?: MarinePetCatalog.species.first()
    val infinite = rememberInfiniteTransition(label = "marine_pet_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "marine_pet_phase"
    )

    Canvas(modifier = modifier.size(avatarSize)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f + sin(phase) * h * 0.03f
        val r = minOf(w, h) * 0.28f

        // Soft Aero backdrop glow
        drawCircle(
            brush = Brush.radialGradient(listOf(species.accentColor.copy(alpha = 0.34f), Color.Transparent)),
            radius = r * 1.85f,
            center = Offset(cx, cy)
        )

        when (species.id) {
            "pet_seahorse" -> drawSeahorse(cx, cy, r, phase, species)
            "pet_manta" -> drawManta(cx, cy, r, phase, species)
            "pet_octopus" -> drawOctopus(cx, cy, r, phase, species)
            "pet_turtle" -> drawTurtle(cx, cy, r, phase, species)
            "pet_narwhal" -> drawNarwhal(cx, cy, r, phase, species)
            else -> drawJellyQueen(cx, cy, r, phase, species)
        }

        if (isSleeping) {
            drawCircle(Color.White.copy(alpha = 0.38f), r * 1.48f, Offset(cx, cy), style = Stroke(2f))
        }
        if (cleanliness < 45) {
            for (i in 0..2) {
                val gx = cx + cos(phase + i * 2.1f) * r * 1.15f
                val gy = cy + sin(phase + i * 2.1f) * r * 0.85f
                drawCircle(Color(0xFF7F5539).copy(alpha = 0.72f), r * 0.11f, Offset(gx, gy))
            }
        }
        if (happiness >= 85 && !isSleeping) {
            drawCircle(Color.White.copy(alpha = 0.8f), r * 0.09f, Offset(cx + r * 1.05f, cy - r * 0.9f))
        }
    }
}

private fun DrawScope.drawSeahorse(
    cx: Float,
    cy: Float,
    r: Float,
    phase: Float,
    s: MarinePetSpecies
) {
    val finWave = sin(phase * 2.5f) * r * 0.14f
    // Iridescent dorsal fin
    val fin = Path().apply {
        moveTo(cx - r * 0.2f, cy - r * 0.3f)
        quadraticTo(cx - r * 0.95f + finWave, cy - r * 0.1f, cx - r * 0.2f, cy + r * 0.45f)
        close()
    }
    drawPath(fin, s.accentColor.copy(alpha = 0.85f))

    // Curled tail
    drawArc(
        color = s.primaryColor,
        startAngle = 0f,
        sweepAngle = 225f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.22f, cy + r * 0.35f),
        size = Size(r * 0.82f, r * 0.82f),
        style = Stroke(width = r * 0.3f, cap = StrokeCap.Round)
    )

    // Belly & chest
    drawOval(
        brush = Brush.verticalGradient(listOf(s.secondaryColor, s.primaryColor)),
        topLeft = Offset(cx - r * 0.42f, cy - r * 0.38f),
        size = Size(r * 0.88f, r * 1.02f)
    )
    // Snout & Head
    drawRoundRect(
        color = s.primaryColor,
        topLeft = Offset(cx + r * 0.15f, cy - r * 0.82f),
        size = Size(r * 0.72f, r * 0.28f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawCircle(Brush.radialGradient(listOf(s.secondaryColor, s.primaryColor)), r * 0.48f, Offset(cx + r * 0.05f, cy - r * 0.76f))
    // Crown ridge
    for (i in -1..1) {
        drawCircle(s.accentColor, r * 0.11f, Offset(cx - r * 0.1f + i * r * 0.16f, cy - r * 1.22f))
    }
    drawCircle(Color(0xFF062038), r * 0.1f, Offset(cx + r * 0.18f, cy - r * 0.82f))
    drawCircle(Color.White, r * 0.04f, Offset(cx + r * 0.15f, cy - r * 0.85f))
}

private fun DrawScope.drawManta(
    cx: Float,
    cy: Float,
    r: Float,
    phase: Float,
    s: MarinePetSpecies
) {
    val wingFlap = sin(phase * 1.8f) * r * 0.28f
    // Tail whip
    drawLine(
        color = s.accentColor,
        start = Offset(cx, cy + r * 0.45f),
        end = Offset(cx + sin(phase) * r * 0.2f, cy + r * 1.38f),
        strokeWidth = r * 0.1f,
        cap = StrokeCap.Round
    )
    // Gliding diamond wings
    val body = Path().apply {
        moveTo(cx, cy - r * 0.78f)
        quadraticTo(cx + r * 1.1f, cy - r * 0.4f, cx + r * 1.55f, cy + r * 0.15f + wingFlap)
        quadraticTo(cx + r * 0.85f, cy + r * 0.42f, cx, cy + r * 0.65f)
        quadraticTo(cx - r * 0.85f, cy + r * 0.42f, cx - r * 1.55f, cy + r * 0.15f + wingFlap)
        quadraticTo(cx - r * 1.1f, cy - r * 0.4f, cx, cy - r * 0.78f)
        close()
    }
    drawPath(body, Brush.verticalGradient(listOf(s.primaryColor, s.accentColor)))
    drawPath(body, Color.White.copy(alpha = 0.8f), style = Stroke(2f))
    // White underbelly oval
    drawOval(s.secondaryColor.copy(alpha = 0.82f), Offset(cx - r * 0.48f, cy - r * 0.35f), Size(r * 0.96f, r * 0.82f))
    // Cephalic horns
    drawLine(s.primaryColor, Offset(cx - r * 0.28f, cy - r * 0.68f), Offset(cx - r * 0.38f, cy - r * 1.02f), r * 0.12f, StrokeCap.Round)
    drawLine(s.primaryColor, Offset(cx + r * 0.28f, cy - r * 0.68f), Offset(cx + r * 0.38f, cy - r * 1.02f), r * 0.12f, StrokeCap.Round)
    // Cute eyes
    drawCircle(Color(0xFF062038), r * 0.09f, Offset(cx - r * 0.34f, cy - r * 0.4f))
    drawCircle(Color(0xFF062038), r * 0.09f, Offset(cx + r * 0.34f, cy - r * 0.4f))
}

private fun DrawScope.drawOctopus(
    cx: Float,
    cy: Float,
    r: Float,
    phase: Float,
    s: MarinePetSpecies
) {
    // 6 curly tentacles
    for (i in -2..3) {
        val tx = cx + (i - 0.5f) * r * 0.4f
        val wiggle = sin(phase * 2f + i) * r * 0.16f
        val path = Path().apply {
            moveTo(tx, cy + r * 0.15f)
            quadraticTo(tx + wiggle, cy + r * 0.75f, tx - wiggle * 0.8f, cy + r * 1.18f)
        }
        drawPath(path, s.primaryColor, style = Stroke(width = r * 0.22f, cap = StrokeCap.Round))
        drawCircle(s.secondaryColor, r * 0.06f, Offset(tx - wiggle * 0.6f, cy + r * 1.08f))
    }
    // Bulbous head
    drawCircle(Brush.radialGradient(listOf(s.secondaryColor, s.primaryColor)), r * 0.86f, Offset(cx, cy - r * 0.25f))
    drawCircle(Color.White.copy(alpha = 0.78f), r * 0.86f, Offset(cx, cy - r * 0.25f), style = Stroke(2f))
    // Big sparkling eyes + blush
    drawCircle(Color(0xFF062038), r * 0.13f, Offset(cx - r * 0.32f, cy - r * 0.2f))
    drawCircle(Color(0xFF062038), r * 0.13f, Offset(cx + r * 0.32f, cy - r * 0.2f))
    drawCircle(Color.White, r * 0.05f, Offset(cx - r * 0.35f, cy - r * 0.24f))
    drawCircle(Color.White, r * 0.05f, Offset(cx + r * 0.29f, cy - r * 0.24f))
    drawCircle(s.accentColor.copy(alpha = 0.4f), r * 0.18f, Offset(cx + r * 0.42f, cy - r * 0.62f))
}

private fun DrawScope.drawTurtle(
    cx: Float,
    cy: Float,
    r: Float,
    phase: Float,
    s: MarinePetSpecies
) {
    val paddle = sin(phase * 2f) * r * 0.14f
    // Flippers
    drawOval(s.secondaryColor, Offset(cx - r * 1.25f, cy - r * 0.32f + paddle), Size(r * 0.62f, r * 0.34f))
    drawOval(s.secondaryColor, Offset(cx + r * 0.63f, cy - r * 0.32f + paddle), Size(r * 0.62f, r * 0.34f))
    drawOval(s.secondaryColor, Offset(cx - r * 0.78f, cy + r * 0.62f - paddle * 0.5f), Size(r * 0.38f, r * 0.44f))
    drawOval(s.secondaryColor, Offset(cx + r * 0.4f, cy + r * 0.62f - paddle * 0.5f), Size(r * 0.38f, r * 0.44f))
    // Head
    drawCircle(s.secondaryColor, r * 0.36f, Offset(cx, cy - r * 0.92f))
    drawCircle(Color(0xFF062038), r * 0.07f, Offset(cx - r * 0.15f, cy - r * 1.0f))
    drawCircle(Color(0xFF062038), r * 0.07f, Offset(cx + r * 0.15f, cy - r * 1.0f))
    // Crystal shell
    drawOval(Brush.radialGradient(listOf(s.secondaryColor, s.primaryColor, s.accentColor)), Offset(cx - r * 0.75f, cy - r * 0.7f), Size(r * 1.5f, r * 1.55f))
    drawOval(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.75f, cy - r * 0.7f), Size(r * 1.5f, r * 1.55f), style = Stroke(2.4f))
    // Shell hexagon
    drawCircle(Color.White.copy(alpha = 0.42f), r * 0.38f, Offset(cx, cy + r * 0.06f), style = Stroke(2.4f))
}

private fun DrawScope.drawNarwhal(
    cx: Float,
    cy: Float,
    r: Float,
    phase: Float,
    s: MarinePetSpecies
) {
    val tailWag = sin(phase * 2.2f) * 14f
    rotate(degrees = tailWag, pivot = Offset(cx - r * 0.8f, cy + r * 0.2f)) {
        drawOval(s.primaryColor, Offset(cx - r * 1.48f, cy - r * 0.15f), Size(r * 0.6f, r * 0.35f))
        drawOval(s.primaryColor, Offset(cx - r * 1.45f, cy + r * 0.15f), Size(r * 0.55f, r * 0.32f))
    }
    // Plump whale body
    drawOval(
        brush = Brush.radialGradient(listOf(s.secondaryColor, s.primaryColor)),
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.52f),
        size = Size(r * 1.95f, r * 1.24f)
    )
    drawOval(Color.White.copy(alpha = 0.8f), Offset(cx - r * 0.95f, cy - r * 0.52f), Size(r * 1.95f, r * 1.24f), style = Stroke(2.2f))
    // Spiral golden crystal horn
    val horn = Path().apply {
        moveTo(cx + r * 0.65f, cy - r * 0.28f)
        lineTo(cx + r * 1.52f, cy - r * 0.72f)
        lineTo(cx + r * 0.84f, cy - r * 0.02f)
        close()
    }
    drawPath(horn, Brush.linearGradient(listOf(s.accentColor, Color.White)))
    drawPath(horn, Color.White, style = Stroke(1.6f))
    // Cute eye & blush
    drawCircle(Color(0xFF062038), r * 0.1f, Offset(cx + r * 0.45f, cy + r * 0.02f))
    drawCircle(Color(0xFFFF7597).copy(alpha = 0.5f), r * 0.14f, Offset(cx + r * 0.28f, cy + r * 0.2f))
}

private fun DrawScope.drawJellyQueen(
    cx: Float,
    cy: Float,
    r: Float,
    phase: Float,
    s: MarinePetSpecies
) {
    // Bioluminescent trailing filaments
    for (t in -2..2) {
        val sx = cx + t * r * 0.26f
        val sway = sin(phase * 2.2f + t) * r * 0.18f
        val fPath = Path().apply {
            moveTo(sx, cy)
            quadraticTo(sx + sway, cy + r * 0.65f, sx - sway, cy + r * 1.28f)
        }
        drawPath(fPath, s.accentColor.copy(alpha = 0.85f), style = Stroke(width = r * 0.11f, cap = StrokeCap.Round))
    }
    // Crown bell
    drawArc(
        brush = Brush.verticalGradient(listOf(Color.White, s.secondaryColor, s.primaryColor)),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.92f, cy - r * 0.88f),
        size = Size(r * 1.84f, r * 1.65f)
    )
    drawArc(
        color = Color.White,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.92f, cy - r * 0.88f),
        size = Size(r * 1.84f, r * 1.65f),
        style = Stroke(2.2f)
    )
    // Crown jewel
    drawCircle(s.accentColor, r * 0.16f, Offset(cx, cy - r * 0.98f))
    drawCircle(Color(0xFF062038), r * 0.09f, Offset(cx - r * 0.28f, cy - r * 0.28f))
    drawCircle(Color(0xFF062038), r * 0.09f, Offset(cx + r * 0.28f, cy - r * 0.28f))
}
