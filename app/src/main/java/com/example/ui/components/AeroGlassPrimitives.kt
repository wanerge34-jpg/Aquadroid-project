package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.GlassDarkBorder
import com.example.ui.theme.GlassDarkMedium
import com.example.ui.theme.GlassWhiteBorder
import com.example.ui.theme.GlassWhiteStrong
import kotlin.math.PI
import kotlin.math.sin

fun shiftColorHue(color: Color, hueShiftDegrees: Float): Color {
    if (hueShiftDegrees == 0f) return color
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[0] = ((hsl[0] + hueShiftDegrees) % 360f + 360f) % 360f
    return Color(ColorUtils.HSLToColor(hsl))
}

@Composable
fun AeroGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    accentGlow: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val baseFill = if (isDark) GlassDarkMedium else GlassWhiteStrong
    val secondaryFill = if (isDark) Color(0x77091D33) else Color(0x88D9F6FF)
    val borderBrush = if (isDark) {
        Brush.verticalGradient(listOf(GlassDarkBorder, Color(0x2200B4D8)))
    } else {
        Brush.verticalGradient(listOf(GlassWhiteBorder, Color(0x558CE4FF)))
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "aero_card_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(listOf(baseFill, secondaryFill))
            )
            .drawBehind {
                // Frutiger Aero top glossy sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.16f else 0.55f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
                if (accentGlow != null) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentGlow.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.maxDimension * 0.65f
                        ),
                        radius = size.maxDimension * 0.65f,
                        center = Offset(size.width * 0.85f, size.height * 0.15f)
                    )
                }
            }
            .border(width = 1.2.dp, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = AeroCyan),
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun ExpressiveSpringButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = AeroCyan,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 0.96f
            isPressed -> 0.90f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "spring_btn_scale"
    )
    val cornerDp by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 26.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "spring_btn_corner"
    )

    val shape = RoundedCornerShape(cornerDp)
    val topColor = if (enabled) containerColor.copy(alpha = 0.92f) else containerColor.copy(alpha = 0.45f)
    val bottomColor = if (enabled) {
        Color(
            red = (containerColor.red * 0.78f).coerceIn(0f, 1f),
            green = (containerColor.green * 0.82f).coerceIn(0f, 1f),
            blue = (containerColor.blue * 0.94f).coerceIn(0f, 1f),
            alpha = 1f
        )
    } else containerColor.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .drawBehind {
                // Glossy Aero pill highlight at upper half
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.52f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.52f
                    ),
                    topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
                    size = Size(size.width - 6.dp.toPx(), size.height * 0.48f),
                    cornerRadius = CornerRadius(cornerDp.toPx(), cornerDp.toPx())
                )
            }
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.65f),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                onClick = {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onClick()
                }
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AeroLiquidMeter(
    label: String,
    value: Int,
    barColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val targetFraction = (value / 100f).coerceIn(0.04f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "liquid_meter_fill"
    )
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val trackColor = if (isDark) Color(0x55081B30) else Color(0x88D0F2FF)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(0.8.dp, Color.White.copy(alpha = 0.55f), CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(barColor.copy(alpha = 0.85f), barColor)
                        )
                    )
                    .drawBehind {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.45f),
                            topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                            size = Size((size.width - 4.dp.toPx()).coerceAtLeast(0f), size.height * 0.36f),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
            )
        }
    }
}

@Composable
fun AquaDropsBadge(
    drops: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = AeroCyanDeep.copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = "AcuaGotas",
                tint = AeroCyanBright,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "$drops",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AmbientAeroWaterOverlay(
    modifier: Modifier = Modifier,
    bubbleTint: Color = Color.White
) {
    val transition = rememberInfiniteTransition(label = "ambient_aero_water")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble_phase"
    )
    val sway by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "caustic_sway"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Sunlit Frutiger Aero diagonal light shafts
        for (i in 0..2) {
            val offsetX = w * (0.18f + i * 0.28f) + sin(sway + i) * 18f
            val beamPath = Path().apply {
                moveTo(offsetX - 30f, 0f)
                lineTo(offsetX + 55f, 0f)
                lineTo(offsetX + 185f, h * 0.72f)
                lineTo(offsetX + 35f, h * 0.72f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.72f
                )
            )
        }

        // Gentle rising glossy soap/water bubbles
        val bubbleSeeds = listOf(0.12f, 0.26f, 0.42f, 0.61f, 0.77f, 0.89f, 0.34f, 0.69f)
        bubbleSeeds.forEachIndexed { idx, xRatio ->
            val progress = (phase + idx * 0.13f) % 1f
            val y = h * (1.05f - progress * 1.15f)
            val x = w * xRatio + sin(sway + idx * 1.1f) * 16f
            val radius = (8f + (idx % 4) * 5.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        bubbleTint.copy(alpha = 0.05f),
                        bubbleTint.copy(alpha = 0.35f)
                    ),
                    center = Offset(x, y),
                    radius = radius
                ),
                radius = radius,
                center = Offset(x, y)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = radius,
                center = Offset(x, y),
                style = Stroke(width = 1.4f, cap = StrokeCap.Round)
            )
            // Specular highlight dot
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = radius * 0.25f,
                center = Offset(x - radius * 0.35f, y - radius * 0.35f)
            )
        }
    }
}
