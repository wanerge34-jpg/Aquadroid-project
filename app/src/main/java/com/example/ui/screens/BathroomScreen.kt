package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CleanHands
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WaterDrop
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AquaDroidEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.model.BathroomAction
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AeroLiquidMeter
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDroidAvatar
import com.example.ui.components.EmotionalGesture
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import kotlin.math.sin

private data class BathParticle(
    val id: Long,
    val xFrac: Float,
    val yFrac: Float,
    val color: Color,
    val isBrushStroke: Boolean
)

@Composable
fun BathroomScreen(
    activeDroid: AquaDroidEntity?,
    progress: PlayerProgressEntity,
    onAction: (BathroomAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeDroid == null) return
    val strings = LocalAppStrings.current
    BackHandler { onBack() }

    var activeEffect by remember { mutableStateOf<BathroomAction?>(null) }
    var effectTrigger by remember { mutableIntStateOf(0) }
    val particles = remember { mutableStateListOf<BathParticle>() }
    val animProgress = remember { Animatable(0f) }

    val squashScale by animateFloatAsState(
        targetValue = if (activeEffect != null) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "bath_squash"
    )

    LaunchedEffect(effectTrigger) {
        if (effectTrigger > 0 && activeEffect != null) {
            particles.clear()
            val color = when (activeEffect) {
                BathroomAction.SOAP -> Color.White
                BathroomAction.RINSE -> AeroCyanBright
                BathroomAction.BRUSH_TEETH -> AeroMint
                BathroomAction.DRY, null -> Color(0xFFFFF3B0)
            }
            repeat(18) { idx ->
                particles.add(
                    BathParticle(
                        id = System.nanoTime() + idx,
                        xFrac = 0.2f + (idx % 6) * 0.12f,
                        yFrac = 0.25f + (idx / 6) * 0.2f,
                        color = color,
                        isBrushStroke = activeEffect == BathroomAction.BRUSH_TEETH
                    )
                )
            }
            animProgress.snapTo(0f)
            animProgress.animateTo(1f, tween(900))
            activeEffect = null
            particles.clear()
        }
    }

    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val tileBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF07213B), Color(0xFF0C3559), Color(0xFF08223C)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE0FAFF), Color(0xFFBDF2FF), Color(0xFFE9FCFF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tileBg)
    ) {
        // Glass Mosaic Tile Pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 58.dp.toPx()
            val lineColor = Color.White.copy(alpha = if (isDark) 0.08f else 0.35f)
            var x = 0f
            while (x < size.width) {
                drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), 1.5f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1.5f)
                y += step
            }
        }

        AmbientAeroWaterOverlay(bubbleTint = Color.White)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("bathroom_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backLabel
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.bathroomTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        strings.bathroomSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Shower Tub & Interactive Character Stage
            AeroGlassCard(
                accentGlow = if (activeDroid.isNeglectedBadForm) AeroSolarAmber else AeroCyanBright,
                cornerRadius = 30.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    // Decorative Showerhead at top
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        val sx = size.width / 2f
                        drawLine(Color(0xFF90E0EF), Offset(sx, 0f), Offset(sx, 28f), 10f, StrokeCap.Round)
                        drawCircle(Color.White, 28f, Offset(sx, 36f))
                        drawCircle(AeroCyan, 22f, Offset(sx, 36f))
                        if (activeEffect == BathroomAction.RINSE) {
                            for (i in -3..3) {
                                val dropY = 58f + animProgress.value * 160f
                                drawLine(
                                    AeroCyanBright,
                                    Offset(sx + i * 18f, 48f),
                                    Offset(sx + i * 24f, dropY),
                                    4f,
                                    StrokeCap.Round
                                )
                            }
                        }
                    }

                    // Bubble Tub Floor
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(64.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.65f), AeroCyanBright.copy(alpha = 0.45f), Color.White.copy(alpha = 0.65f))),
                                RoundedCornerShape(32.dp)
                            )
                            .border(2.dp, Color.White, RoundedCornerShape(32.dp))
                    )

                    AquaDroidAvatar(
                        elementType = activeDroid.elementType,
                        stage = activeDroid.stage,
                        growthStage = activeDroid.growthStage,
                        mood = activeDroid.mood,
                        boredom = activeDroid.boredom,
                        hueShift = activeDroid.hueShift,
                        scaleX = squashScale,
                        scaleY = squashScale,
                        isNeglectedBadForm = activeDroid.isNeglectedBadForm,
                        equippedClothingId = activeDroid.equippedClothingId,
                        equippedAccessoryId = activeDroid.equippedAccessoryId,
                        equippedElectronicId = activeDroid.equippedElectronicId,
                        emotionalGesture = if (activeEffect != null) EmotionalGesture.HAPPY_HOP else EmotionalGesture.NONE,
                        avatarSize = 210.dp
                    )

                    // Animated Soap / Toothbrush / Dryer FX overlay
                    if (particles.isNotEmpty()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val p = animProgress.value
                            particles.forEachIndexed { idx, part ->
                                val px = size.width * part.xFrac + sin(p * 12f + idx) * 20f
                                val py = size.height * part.yFrac - p * 45f
                                val r = if (part.isBrushStroke) 12f else (18f + (idx % 3) * 8f) * (1f - p * 0.4f)
                                drawCircle(part.color.copy(alpha = (1f - p).coerceIn(0f, 0.9f)), r, Offset(px, py))
                                drawCircle(Color.White.copy(alpha = (1f - p) * 0.8f), r, Offset(px, py), style = Stroke(2f))
                            }
                        }
                    }

                    if (!activeDroid.isNeglectedBadForm && activeDroid.cleanliness >= 90) {
                        Surface(
                            shape = CircleShape,
                            color = AeroMint.copy(alpha = 0.9f),
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("100%", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Cleanliness & Hydration Meters
            AeroGlassCard(contentPadding = PaddingValues(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AeroLiquidMeter(strings.cleanliness, activeDroid.cleanliness, AeroCyanBright, Icons.Rounded.CleaningServices, Modifier.weight(1f))
                    AeroLiquidMeter(strings.hydration, activeDroid.hydration, AeroCyan, Icons.Rounded.WaterDrop, Modifier.weight(1f))
                }
            }

            // 4 Interactive Bathroom Actions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExpressiveSpringButton(
                        text = strings.bathSoap,
                        icon = Icons.Rounded.BubbleChart,
                        onClick = {
                            activeEffect = BathroomAction.SOAP
                            effectTrigger++
                            onAction(BathroomAction.SOAP)
                        },
                        containerColor = Color(0xFF4CC9F0),
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = "bath_soap_button",
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveSpringButton(
                        text = strings.bathRinse,
                        icon = Icons.Rounded.Shower,
                        onClick = {
                            activeEffect = BathroomAction.RINSE
                            effectTrigger++
                            onAction(BathroomAction.RINSE)
                        },
                        containerColor = AeroCyanDeep,
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = "bath_rinse_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExpressiveSpringButton(
                        text = strings.bathBrushTeeth,
                        icon = Icons.Rounded.CleanHands,
                        onClick = {
                            activeEffect = BathroomAction.BRUSH_TEETH
                            effectTrigger++
                            onAction(BathroomAction.BRUSH_TEETH)
                        },
                        containerColor = AeroMint,
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = "bath_brush_button",
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveSpringButton(
                        text = strings.bathDry,
                        icon = Icons.Rounded.Air,
                        onClick = {
                            activeEffect = BathroomAction.DRY
                            effectTrigger++
                            onAction(BathroomAction.DRY)
                        },
                        containerColor = AeroSolarAmber,
                        contentColor = Color(0xFF281800),
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = "bath_dry_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
