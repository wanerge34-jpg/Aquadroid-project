package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AquaDroidEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedLabel
import com.example.i18n.localizedName
import com.example.i18n.localizedTitle
import com.example.model.EggCapsule
import com.example.model.HatcheryCatalog
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDroidAvatar
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroMint

@Composable
fun HatcheryScreen(
    allDroids: List<AquaDroidEntity>,
    activeDroidId: Long?,
    progress: PlayerProgressEntity,
    onAdoptCapsule: (EggCapsule, String?) -> Unit,
    onSelectDroid: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var pendingCapsule by remember { mutableStateOf<EggCapsule?>(null) }

    BackHandler { onBack() }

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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("hatchery_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.backLabel
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(strings.hatcheryTitle, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                strings.hatcherySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    AquaDropsBadge(drops = progress.aquaDrops)
                }
            }

            // Frutiger Aero Hatchery Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(1.4.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_aero_hatchery_banner),
                        contentDescription = stringResource(R.string.cd_hatchery_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xAA003857), Color(0x330077B6), Color.Transparent)
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = strings.ecoBannerTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "${allDroids.size} AquaDroids",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            item {
                Text(strings.capsulesTitle, style = MaterialTheme.typography.titleMedium)
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(HatcheryCatalog.capsules, key = { it.id }) { capsule ->
                        val canAfford = progress.aquaDrops >= capsule.cost
                        AeroGlassCard(
                            accentGlow = capsule.shellColor,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.width(196.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(capsule.highlightColor, capsule.shellColor)
                                            )
                                        )
                                        .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Egg,
                                        contentDescription = capsule.name,
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(capsule.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(
                                    capsule.speciesType.localizedName(strings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = capsule.shellColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    capsule.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ExpressiveSpringButton(
                                    text = "${capsule.cost} ${strings.dropsUnit}",
                                    icon = Icons.Rounded.AddCircle,
                                    onClick = { pendingCapsule = capsule },
                                    containerColor = capsule.shellColor,
                                    enabled = canAfford,
                                    hapticsEnabled = progress.hapticsEnabled,
                                    testTag = "adopt_${capsule.id}",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(strings.rosterTitle, style = MaterialTheme.typography.titleMedium)
            }

            items(allDroids, key = { it.id }) { droid ->
                val isCurrent = droid.id == activeDroidId
                AeroGlassCard(
                    onClick = { onSelectDroid(droid.id) },
                    accentGlow = droid.elementType.glowColor,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("roster_droid_${droid.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AquaDroidAvatar(
                            elementType = droid.elementType,
                            stage = droid.stage,
                            growthStage = droid.growthStage,
                            mood = droid.mood,
                            boredom = droid.boredom,
                            hueShift = droid.hueShift,
                            isNeglectedBadForm = droid.isNeglectedBadForm,
                            equippedClothingId = droid.equippedClothingId,
                            equippedAccessoryId = droid.equippedAccessoryId,
                            equippedElectronicId = droid.equippedElectronicId,
                            avatarSize = 78.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(droid.name, style = MaterialTheme.typography.titleMedium)
                                if (isCurrent) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = strings.inSanctuary,
                                        tint = AeroMint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                "Lv.${droid.level} · ${droid.elementType.localizedName(strings.language)} (${droid.stage.localizedTitle(strings.language)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${strings.mood}: ${droid.mood.localizedLabel(strings.language)} · ${strings.hydration} ${droid.hydration}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isCurrent) AeroMint.copy(alpha = 0.22f) else AeroCyan.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (isCurrent) strings.inSanctuary else strings.activateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    pendingCapsule?.let { capsule ->
        var customName by remember(capsule.id) { mutableStateOf(capsule.defaultPetName) }
        AlertDialog(
            onDismissRequest = { pendingCapsule = null },
            title = { Text("${strings.hatchTitle} ${capsule.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        capsule.speciesType.localizedName(strings.language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = capsule.shellColor
                    )
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text(strings.nameLabel) },
                        singleLine = true,
                        modifier = Modifier.testTag("adopt_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdoptCapsule(capsule, customName)
                        pendingCapsule = null
                    },
                    modifier = Modifier.testTag("confirm_adopt_button")
                ) {
                    Text("${strings.adoptConfirm} (${capsule.cost} ${strings.dropsUnit})")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingCapsule = null },
                    modifier = Modifier.testTag("cancel_adopt_button")
                ) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}
