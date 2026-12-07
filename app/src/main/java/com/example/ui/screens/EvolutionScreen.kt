package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AquaDroidEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedName
import com.example.i18n.localizedTitle
import com.example.model.AquaElementType
import com.example.model.DroidMood
import com.example.model.EvolutionStage
import com.example.model.GrowthStage
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDroidAvatar
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.components.shiftColorHue
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroMint
import kotlinx.coroutines.delay

@Composable
fun EvolutionScreen(
    activeDroid: AquaDroidEntity?,
    progress: PlayerProgressEntity,
    evolutionBurstType: AquaElementType?,
    onClearEvolutionBurst: () -> Unit,
    onEvolve: (AquaElementType, Float) -> Unit,
    onRename: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeDroid == null) return
    val strings = LocalAppStrings.current

    var selectedType by remember(activeDroid.id) { mutableStateOf(activeDroid.elementType) }
    var previewHue by remember(activeDroid.id) { mutableFloatStateOf(activeDroid.hueShift) }
    var showRenameDialog by remember { mutableStateOf(false) }

    LaunchedEffect(activeDroid.speciesType, activeDroid.hueShift) {
        selectedType = activeDroid.elementType
        previewHue = activeDroid.hueShift
    }

    val previewScale by animateFloatAsState(
        targetValue = if (evolutionBurstType != null) 1.18f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "evo_preview_scale"
    )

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
        AmbientAeroWaterOverlay(bubbleTint = shiftColorHue(selectedType.glowColor, previewHue))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.evoTitle, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${activeDroid.name} · ${strings.evoSubtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AquaDropsBadge(drops = progress.aquaDrops)
                }
            }

            // Preview Chamber Card
            item {
                val accent = shiftColorHue(selectedType.primaryColor, previewHue)
                AeroGlassCard(
                    cornerRadius = 30.dp,
                    accentGlow = accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(activeDroid.name, style = MaterialTheme.typography.titleLarge)
                                IconButton(
                                    onClick = { showRenameDialog = true },
                                    modifier = Modifier.testTag("rename_droid_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = strings.renameDroid,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "${selectedType.badgeLabel} · ${activeDroid.stage.localizedTitle(strings.language)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Box(contentAlignment = Alignment.Center) {
                            AquaDroidAvatar(
                                elementType = selectedType,
                                stage = activeDroid.stage,
                                growthStage = activeDroid.growthStage,
                                mood = DroidMood.EMOCIONADO,
                                boredom = activeDroid.boredom,
                                hueShift = previewHue,
                                scaleX = previewScale,
                                scaleY = previewScale,
                                isNeglectedBadForm = activeDroid.isNeglectedBadForm,
                                equippedClothingId = activeDroid.equippedClothingId,
                                equippedAccessoryId = activeDroid.equippedAccessoryId,
                                equippedDecorId = activeDroid.equippedDecorId,
                                activeToyId = activeDroid.activeToyId,
                                equippedElectronicId = activeDroid.equippedElectronicId,
                                avatarSize = 185.dp
                            )
                        }

                        Text(
                            text = selectedType.localizedName(strings.language),
                            style = MaterialTheme.typography.titleLarge,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedType.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = AeroMint.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${strings.traitPrefix}: ${selectedType.passivePerk}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Aura Hue Customization Slider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = strings.prismaticHue,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.prismaticHue, style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(8.dp))
                            Slider(
                                value = previewHue,
                                onValueChange = { previewHue = it },
                                valueRange = -180f..180f,
                                colors = SliderDefaults.colors(
                                    thumbColor = accent,
                                    activeTrackColor = accent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("hue_slider")
                            )
                        }

                        val isSameType = selectedType == activeDroid.elementType
                        val evoCost = if (isSameType) 0 else selectedType.evolutionCost
                        val actionLabel = when {
                            isSameType && previewHue != activeDroid.hueShift -> strings.applyHueFree
                            isSameType -> strings.currentForm
                            else -> "${strings.evolveButton} ($evoCost ${strings.dropsUnit})"
                        }
                        val canExecute = (!isSameType && progress.aquaDrops >= evoCost) ||
                            (isSameType && previewHue != activeDroid.hueShift)

                        Spacer(modifier = Modifier.height(6.dp))
                        ExpressiveSpringButton(
                            text = actionLabel,
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = { onEvolve(selectedType, previewHue) },
                            containerColor = accent,
                            enabled = canExecute,
                            hapticsEnabled = progress.hapticsEnabled,
                            testTag = "evolve_confirm_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Text(
                    text = strings.evoMatrixTitle,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                val rows = (AquaElementType.entries.size + 1) / 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    userScrollEnabled = false,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((rows * 144).dp)
                ) {
                    items(AquaElementType.entries, key = { it.name }) { type ->
                        val isSelected = type == selectedType
                        val isCurrent = type == activeDroid.elementType
                        AeroGlassCard(
                            onClick = { selectedType = type },
                            accentGlow = if (isSelected) type.glowColor else null,
                            contentPadding = PaddingValues(10.dp),
                            modifier = Modifier
                                .height(134.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            2.dp,
                                            type.primaryColor,
                                            RoundedCornerShape(26.dp)
                                        )
                                    } else Modifier
                                )
                                .testTag("evo_type_${type.name}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isCurrent) strings.inSanctuary else "${type.evolutionCost}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) AeroMint else MaterialTheme.colorScheme.primary
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = strings.currentForm,
                                            tint = type.primaryColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                AquaDroidAvatar(
                                    elementType = type,
                                    stage = activeDroid.stage,
                                    growthStage = activeDroid.growthStage,
                                    mood = DroidMood.FELIZ,
                                    avatarSize = 68.dp
                                )
                                Text(
                                    text = type.localizedName(strings.language),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = evolutionBurstType != null,
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 1.15f)
        ) {
            evolutionBurstType?.let { evolvedTo ->
                EvolutionBurstOverlay(
                    elementType = evolvedTo,
                    prefix = strings.evoSuccessPrefix,
                    localizedTypeName = evolvedTo.localizedName(strings.language),
                    onFinished = onClearEvolutionBurst
                )
            }
        }
    }

    if (showRenameDialog) {
        var draftName by remember { mutableStateOf(activeDroid.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(strings.renameDroid) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text(strings.nameLabel) },
                    singleLine = true,
                    modifier = Modifier.testTag("rename_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRename(draftName)
                        showRenameDialog = false
                    },
                    modifier = Modifier.testTag("rename_save_button")
                ) {
                    Text(strings.saveLabel)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRenameDialog = false },
                    modifier = Modifier.testTag("rename_cancel_button")
                ) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}

@Composable
private fun EvolutionBurstOverlay(
    elementType: AquaElementType,
    prefix: String,
    localizedTypeName: String,
    onFinished: () -> Unit
) {
    val ringProgress = remember { Animatable(0f) }
    LaunchedEffect(elementType) {
        ringProgress.animateTo(1f, tween(durationMillis = 1200))
        delay(350L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9904182D)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0..2) {
                val p = ((ringProgress.value - i * 0.15f).coerceIn(0f, 1f))
                drawCircle(
                    color = elementType.glowColor.copy(alpha = (1f - p) * 0.7f),
                    radius = 40f + p * size.minDimension * 0.55f,
                    center = center,
                    style = Stroke(width = 12f * (1f - p))
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AquaDroidAvatar(
                elementType = elementType,
                stage = EvolutionStage.SUPREMO,
                growthStage = GrowthStage.ADULT,
                mood = DroidMood.RADIANTE,
                avatarSize = 210.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = CircleShape,
                color = AeroCyan.copy(alpha = 0.92f)
            ) {
                Text(
                    text = "$prefix $localizedTypeName!",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                )
            }
        }
    }
}
