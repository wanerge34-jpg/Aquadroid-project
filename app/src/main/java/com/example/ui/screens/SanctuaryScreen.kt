package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AquaDroidEntity
import com.example.data.MarinePetEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.PetDialogueEngine
import com.example.i18n.localizedLabel
import com.example.i18n.localizedName
import com.example.i18n.localizedTitle
import com.example.model.AquaFoodCatalog
import com.example.model.AquaFoodItem
import com.example.model.DroidMood
import com.example.model.EvolutionStage
import com.example.model.GrowthStage
import com.example.model.MarineHomeTheme
import com.example.model.MarinePetSpecies
import com.example.model.PetCareAction
import com.example.model.SchoolCurriculumCatalog
import com.example.model.ShopCatalog
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.ThemeMode
import com.example.notifications.AquaNotificationHelper
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AeroLiquidMeter
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDroidAvatar
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.EmotionalGesture
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.components.MarinePetAvatar
import com.example.ui.components.shiftColorHue
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.AeroLime
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

private data class WaterRipple(val id: Long, val center: Offset, val color: Color)
private data class JoyParticle(val id: Long, val startX: Float, val color: Color, val isHeart: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanctuaryScreen(
    activeDroid: AquaDroidEntity?,
    allDroids: List<AquaDroidEntity>,
    progress: PlayerProgressEntity,
    ownedItemIds: Set<String>,
    marinePets: List<MarinePetEntity>,
    zenMode: Boolean,
    flyingFood: AquaFoodItem?,
    emotionalGesture: EmotionalGesture,
    liveTickMs: Long,
    onToggleZenMode: () -> Unit,
    onOpenHatchery: () -> Unit,
    onOpenBathroom: () -> Unit,
    onGoToShop: () -> Unit,
    onFeed: (AquaFoodItem) -> Unit,
    onToggleSleep: () -> Unit,
    onPet: () -> Unit,
    onTapEggOrPet: () -> Unit,
    onCleanPoop: () -> Unit,
    onToggleEquipOrPlay: (ShopItem) -> Unit,
    onUnequipElectronic: () -> Unit,
    onRespondFriendRequest: (Boolean) -> Unit,
    onBuyMarinePet: (MarinePetSpecies, String?) -> Unit,
    onCareMarinePet: (Long, PetCareAction) -> Unit,
    onUpdateHomeTheme: (MarineHomeTheme) -> Unit,
    onSelectDroid: (Long) -> Unit,
    onSetWorldTimeMs: (Long) -> Unit,
    onResetRealTime: () -> Unit,
    onSendTestNotification: () -> Unit,
    onUpdateSettings: (Boolean?, Boolean?, Boolean?, Boolean?, ThemeMode?, AppLanguage?, Boolean?) -> Unit,
    onSaveNow: () -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var showFoodSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showSwitchSheet by remember { mutableStateOf(false) }
    var showCalendarSheet by remember { mutableStateOf(false) }
    var showHomeCustomSheet by remember { mutableStateOf(false) }
    var showMarinePetsSheet by remember { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(AquaNotificationHelper.hasPermission(context))
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || AquaNotificationHelper.hasPermission(context)
        if (hasNotifPermission) {
            onUpdateSettings(null, null, null, true, null, null, null)
            onSendTestNotification()
        }
    }

    val worldNowMs = remember(progress.worldTimeOffsetMs, liveTickMs) {
        progress.currentWorldTimeMs(liveTickMs)
    }
    val worldHour = remember(worldNowMs) {
        Calendar.getInstance().apply { timeInMillis = worldNowMs }.get(Calendar.HOUR_OF_DAY)
    }

    if (zenMode) {
        BackHandler { onToggleZenMode() }
    }

    val homeTheme = progress.homeTheme
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val atmosphereColors = remember(isDark, worldHour, homeTheme) {
        when {
            isDark -> listOf(Color(0x55041324), Color(0x38082340), Color(0x77041120))
            worldHour in 19..23 || worldHour in 0..5 ->
                listOf(Color(0x550D2B52), Color(0x36183F6E), Color(0x660A203E))
            else ->
                listOf(homeTheme.wallTop, homeTheme.wallBottom, homeTheme.floorColor.copy(alpha = 0.28f))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Customizable Marine Home Interior Backdrop (changes artwork per selected theme!)
        Crossfade(
            targetState = homeTheme,
            animationSpec = tween(durationMillis = 550),
            label = "marine_home_bg_crossfade"
        ) { selectedTheme ->
            Image(
                painter = painterResource(id = selectedTheme.backgroundResId),
                contentDescription = "${stringResource(R.string.cd_marine_home_bg)} - ${selectedTheme.localizedName(strings.language)}",
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (isDark) 0.72f else 1f),
                contentScale = ContentScale.Crop
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = atmosphereColors))
        )

        AmbientAeroWaterOverlay(
            bubbleTint = activeDroid?.let { shiftColorHue(it.elementType.glowColor, it.hueShift) } ?: homeTheme.accentColor
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            val isWide = maxWidth >= 680.dp

            if (activeDroid == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AeroGlassCard { Text("AquaDroids...", style = MaterialTheme.typography.titleMedium) }
                }
            } else if (isWide && !zenMode) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1.15f).fillMaxHeight()) {
                        SanctuaryTopBar(
                            activeDroid = activeDroid,
                            droidCount = allDroids.size,
                            marinePetsCount = marinePets.size,
                            progress = progress,
                            worldNowMs = worldNowMs,
                            showNotifPill = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission,
                            onRequestNotifPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onOpenCalendar = { showCalendarSheet = true },
                            onOpenHomeTheme = { showHomeCustomSheet = true },
                            onOpenMarinePets = { showMarinePetsSheet = true },
                            onSwitchClick = { showSwitchSheet = true },
                            onOpenHatchery = onOpenHatchery,
                            onZenClick = onToggleZenMode,
                            onSettingsClick = { showSettingsSheet = true }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        MarineHomeAlertsStrip(
                            droid = activeDroid,
                            onOpenBathroom = onOpenBathroom,
                            onCleanPoop = onCleanPoop,
                            onUnequipElectronic = onUnequipElectronic,
                            onRespondFriendRequest = onRespondFriendRequest
                        )
                        InteractiveDroidStage(
                            droid = activeDroid,
                            marinePets = marinePets,
                            worldNowMs = worldNowMs,
                            flyingFood = flyingFood,
                            emotionalGesture = emotionalGesture,
                            hapticsEnabled = progress.hapticsEnabled,
                            onTapDroid = onTapEggOrPet,
                            onCleanPoop = onCleanPoop,
                            onTapMarinePet = { showMarinePetsSheet = true },
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(0.95f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        CareMetricsPanel(droid = activeDroid, worldNowMs = worldNowMs)
                        Spacer(modifier = Modifier.height(10.dp))
                        CareActionsDock(
                            droidName = activeDroid.name,
                            growthStage = activeDroid.growthStage,
                            isSleeping = activeDroid.isSleeping,
                            isDead = activeDroid.isDead,
                            hapticsEnabled = progress.hapticsEnabled,
                            onWarmEgg = onTapEggOrPet,
                            onOpenCalendar = { showCalendarSheet = true },
                            onOpenFood = { showFoodSheet = true },
                            onOpenBathroom = onOpenBathroom,
                            onToggleSleep = onToggleSleep,
                            onPet = onPet,
                            onResetDemo = onResetDemo
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    AnimatedVisibility(
                        visible = !zenMode,
                        enter = fadeIn() + scaleIn(initialScale = 0.94f),
                        exit = fadeOut() + scaleOut(targetScale = 0.94f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SanctuaryTopBar(
                                activeDroid = activeDroid,
                                droidCount = allDroids.size,
                                marinePetsCount = marinePets.size,
                                progress = progress,
                                worldNowMs = worldNowMs,
                                showNotifPill = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission,
                                onRequestNotifPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onOpenCalendar = { showCalendarSheet = true },
                                onOpenHomeTheme = { showHomeCustomSheet = true },
                                onOpenMarinePets = { showMarinePetsSheet = true },
                                onSwitchClick = { showSwitchSheet = true },
                                onOpenHatchery = onOpenHatchery,
                                onZenClick = onToggleZenMode,
                                onSettingsClick = { showSettingsSheet = true }
                            )
                            MarineHomeAlertsStrip(
                                droid = activeDroid,
                                onOpenBathroom = onOpenBathroom,
                                onCleanPoop = onCleanPoop,
                                onUnequipElectronic = onUnequipElectronic,
                                onRespondFriendRequest = onRespondFriendRequest
                            )
                        }
                    }

                    InteractiveDroidStage(
                        droid = activeDroid,
                        marinePets = marinePets,
                        worldNowMs = worldNowMs,
                        flyingFood = flyingFood,
                        emotionalGesture = emotionalGesture,
                        hapticsEnabled = progress.hapticsEnabled,
                        onTapDroid = onTapEggOrPet,
                        onCleanPoop = onCleanPoop,
                        onTapMarinePet = { showMarinePetsSheet = true },
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )

                    AnimatedVisibility(
                        visible = !zenMode,
                        enter = fadeIn() + scaleIn(initialScale = 0.96f),
                        exit = fadeOut() + scaleOut(targetScale = 0.96f)
                    ) {
                        Column(modifier = Modifier.padding(bottom = 4.dp)) {
                            CareMetricsPanel(droid = activeDroid, worldNowMs = worldNowMs)
                            Spacer(modifier = Modifier.height(8.dp))
                            CareActionsDock(
                                droidName = activeDroid.name,
                                growthStage = activeDroid.growthStage,
                                isSleeping = activeDroid.isSleeping,
                                isDead = activeDroid.isDead,
                                hapticsEnabled = progress.hapticsEnabled,
                                onWarmEgg = onTapEggOrPet,
                                onOpenCalendar = { showCalendarSheet = true },
                                onOpenFood = { showFoodSheet = true },
                                onOpenBathroom = onOpenBathroom,
                                onToggleSleep = onToggleSleep,
                                onPet = onPet,
                                onResetDemo = onResetDemo
                            )
                        }
                    }

                    if (zenMode) {
                        ZenModeItemBar(
                            activeDroid = activeDroid,
                            ownedItemIds = ownedItemIds,
                            onToggleEquipOrPlay = onToggleEquipOrPlay,
                            onGoToShop = onGoToShop,
                            onExitZen = onToggleZenMode
                        )
                    }
                }
            }
        }
    }

    if (showCalendarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCalendarSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            AeroCalendarSheetContent(
                currentWorldTimeMs = worldNowMs,
                activeDroid = activeDroid,
                hapticsEnabled = progress.hapticsEnabled,
                onApplyWorldTime = onSetWorldTimeMs,
                onResetToRealTime = onResetRealTime,
                onDismiss = { showCalendarSheet = false }
            )
        }
    }

    if (showHomeCustomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHomeCustomSheet = false },
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.customizeHomeTitle, style = MaterialTheme.typography.headlineSmall)
                MarineHomeTheme.entries.forEach { theme ->
                    val isSelected = theme == progress.homeTheme
                    AeroGlassCard(
                        onClick = { onUpdateHomeTheme(theme); showHomeCustomSheet = false },
                        accentGlow = if (isSelected) theme.accentColor else null,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("home_theme_${theme.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = theme.backgroundResId),
                                    contentDescription = theme.localizedName(strings.language),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 52.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) theme.accentColor else Color.White.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(theme.localizedName(strings.language), style = MaterialTheme.typography.titleMedium)
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = AeroMint)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMarinePetsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMarinePetsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            MarinePetsContent(
                marinePets = marinePets,
                progress = progress,
                onBuyPet = onBuyMarinePet,
                onCarePet = onCareMarinePet,
                modifier = Modifier.heightIn(max = 580.dp)
            )
        }
    }

    if (showFoodSheet && activeDroid != null) {
        ModalBottomSheet(
            onDismissRequest = { showFoodSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            FoodTraySheetContent(
                aquaDrops = progress.aquaDrops,
                onSelectFood = { item ->
                    onFeed(item)
                    showFoodSheet = false
                }
            )
        }
    }

    if (showSwitchSheet && activeDroid != null) {
        ModalBottomSheet(
            onDismissRequest = { showSwitchSheet = false },
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(strings.switchActiveDroid, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(allDroids, key = { it.id }) { droid ->
                        val isCurrent = droid.id == activeDroid.id
                        AeroGlassCard(
                            onClick = { onSelectDroid(droid.id); showSwitchSheet = false },
                            accentGlow = if (isCurrent) droid.elementType.glowColor else null,
                            modifier = Modifier.width(142.dp).testTag("switch_droid_${droid.id}")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                AquaDroidAvatar(
                                    elementType = droid.elementType,
                                    stage = droid.stage,
                                    growthStage = droid.growthStage,
                                    mood = droid.mood,
                                    boredom = droid.boredom,
                                    hueShift = droid.hueShift,
                                    eggProgress = droid.growthProgressFraction(worldNowMs),
                                    isNeglectedBadForm = droid.isNeglectedBadForm,
                                    neglectLevel = droid.neglectLevel,
                                    skinDirtFactor = droid.skinDirtFactor(worldNowMs),
                                    contaminationSeverity = droid.contaminationSeverity(worldNowMs),
                                    isDead = droid.isDead,
                                    equippedClothingId = droid.equippedClothingId,
                                    equippedAccessoryId = droid.equippedAccessoryId,
                                    equippedElectronicId = droid.equippedElectronicId,
                                    avatarSize = 72.dp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(droid.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    "Nv.${droid.level} · ${droid.growthStage.localizedName(strings.language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            SettingsAndSaveSheetContent(
                progress = progress,
                onUpdateSettings = { haptics, sound, dynColor, notif, theme, lang, music ->
                    hasNotifPermission = AquaNotificationHelper.hasPermission(context)
                    onUpdateSettings(haptics, sound, dynColor, notif, theme, lang, music)
                },
                onOpenCalendar = {
                    showSettingsSheet = false
                    showCalendarSheet = true
                },
                onSendTestNotification = onSendTestNotification,
                onSaveNow = onSaveNow,
                onExportBackup = onExportBackup,
                onImportBackup = onImportBackup,
                onShowMessage = onShowMessage,
                onResetDemo = { onResetDemo(); showSettingsSheet = false }
            )
        }
    }
}

@Composable
private fun MarineHomeAlertsStrip(
    droid: AquaDroidEntity,
    onOpenBathroom: () -> Unit,
    onCleanPoop: () -> Unit,
    onUnequipElectronic: () -> Unit,
    onRespondFriendRequest: (Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val pendingFriend = SchoolCurriculumCatalog.classmateById(droid.pendingFriendRequestId)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // 2-Button School Friend Request Prompt
        if (pendingFriend != null && !droid.isDead) {
            AeroGlassCard(
                accentGlow = AeroMint,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("home_friend_request_banner")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AquaDroidAvatar(
                            elementType = pendingFriend.elementType,
                            stage = EvolutionStage.NUCLEO,
                            growthStage = if (pendingFriend.isSecondary) GrowthStage.TEEN else GrowthStage.CHILD,
                            hueShift = pendingFriend.hueShift,
                            avatarSize = 46.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pendingFriend.name} (${pendingFriend.gradeLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(strings.friendRequestTitle, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExpressiveSpringButton(
                            text = strings.friendAccept,
                            icon = Icons.Rounded.Check,
                            onClick = { onRespondFriendRequest(true) },
                            containerColor = AeroMint,
                            testTag = "home_accept_friend",
                            modifier = Modifier.weight(1f)
                        )
                        ExpressiveSpringButton(
                            text = strings.friendReject,
                            icon = Icons.Rounded.Close,
                            onClick = { onRespondFriendRequest(false) },
                            containerColor = AeroCoral,
                            testTag = "home_reject_friend",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Floor Poop Quick Reminder
        if (droid.poopCount > 0 && !droid.isDead) {
            AeroGlassCard(
                onClick = onCleanPoop,
                accentGlow = AeroSolarAmber,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                modifier = Modifier.fillMaxWidth().testTag("poop_alert_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${strings.poopFloorHint} (x${droid.poopCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4A2E00),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.CleaningServices, contentDescription = strings.poopFloorHint, tint = AeroSolarAmber, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Staged Neglect Alert: Rebellious/Dirty (Day 1-4) vs Severely Contaminated (Day 5+)
        if (!droid.isDead && (droid.isNeglectedBadForm || droid.neglectLevel >= 2 || droid.cleanliness < 35)) {
            val alertText = when {
                droid.neglectLevel >= 3 || droid.isNeglectedBadForm -> strings.contaminatedAlertBanner
                droid.neglectLevel == 2 -> strings.rebelliousAlertBanner
                else -> strings.badFormAlertBanner
            }
            AeroGlassCard(
                accentGlow = AeroCoral,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxWidth().testTag("neglect_alert_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = alertText,
                        style = MaterialTheme.typography.labelSmall,
                        color = AeroCoral,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = onOpenBathroom, modifier = Modifier.testTag("alert_go_bath_button")) {
                        Text(strings.bathroomButton, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Electronic Screen Addiction Alert
        if (!droid.isDead && droid.equippedElectronicId != null && (droid.techAddiction >= 45 || droid.growthStage == GrowthStage.TEEN)) {
            AeroGlassCard(
                accentGlow = Color(0xFF6C5CE7),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxWidth().testTag("addiction_alert_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${strings.techAddictionLabel}: ${droid.techAddiction}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6C5CE7),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = onUnequipElectronic, modifier = Modifier.testTag("unequip_electronic_button")) {
                        Text(strings.unequipElectronicButton, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ZenModeItemBar(
    activeDroid: AquaDroidEntity,
    ownedItemIds: Set<String>,
    onToggleEquipOrPlay: (ShopItem) -> Unit,
    onGoToShop: () -> Unit,
    onExitZen: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ownedItems = remember(ownedItemIds) {
        ShopCatalog.items.filter { ownedItemIds.contains(it.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AeroGlassCard(
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("zen_items_bar")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (ownedItems.isEmpty()) strings.zenItemsEmpty else strings.zenItemsHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (ownedItems.isEmpty()) {
                    ExpressiveSpringButton(
                        text = strings.goToShop,
                        icon = Icons.Rounded.ShoppingBag,
                        onClick = {
                            onExitZen()
                            onGoToShop()
                        },
                        containerColor = AeroCyan,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ownedItems, key = { it.id }) { item ->
                            val isEquipped = activeDroid.equippedClothingId == item.id ||
                                activeDroid.equippedAccessoryId == item.id ||
                                activeDroid.equippedDecorId == item.id ||
                                activeDroid.activeToyId == item.id ||
                                activeDroid.equippedElectronicId == item.id

                            Surface(
                                onClick = { onToggleEquipOrPlay(item) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isEquipped) AeroMint.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.55f),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isEquipped) 2.dp else 1.dp,
                                    color = if (isEquipped) AeroMint else Color.White
                                ),
                                modifier = Modifier.testTag("zen_item_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (item.category) {
                                            ShopCategory.CLOTHING, ShopCategory.ACCESSORY -> Icons.Rounded.Checkroom
                                            ShopCategory.TOY -> Icons.Rounded.SportsEsports
                                            ShopCategory.DECOR -> Icons.Rounded.ShoppingBag
                                            ShopCategory.ELECTRONICS -> Icons.Rounded.PhoneAndroid
                                        },
                                        contentDescription = null,
                                        tint = item.primaryColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.localizedName(strings.language),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF072238)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ExpressiveSpringButton(
            text = strings.exitZen,
            icon = Icons.Rounded.Visibility,
            onClick = onExitZen,
            containerColor = AeroCyanDeep.copy(alpha = 0.88f),
            testTag = "exit_zen_button"
        )
    }
}

@Composable
private fun SanctuaryTopBar(
    activeDroid: AquaDroidEntity,
    droidCount: Int,
    marinePetsCount: Int,
    progress: PlayerProgressEntity,
    worldNowMs: Long,
    showNotifPill: Boolean,
    onRequestNotifPermission: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenHomeTheme: () -> Unit,
    onOpenMarinePets: () -> Unit,
    onSwitchClick: () -> Unit,
    onOpenHatchery: () -> Unit,
    onZenClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val xpFraction by animateFloatAsState(
        targetValue = (activeDroid.xp.toFloat() / activeDroid.xpForNextLevel.coerceAtLeast(1)).coerceIn(0.05f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "xp_bar"
    )
    val accent = shiftColorHue(activeDroid.elementType.primaryColor, activeDroid.hueShift)

    val calText = remember(worldNowMs, strings.language) {
        val cal = Calendar.getInstance().apply { timeInMillis = worldNowMs }
        val shortMonth = DateFormatSymbols(Locale(strings.language.code))
            .shortMonths.getOrNull(cal.get(Calendar.MONTH))
            ?.replaceFirstChar { it.uppercase() } ?: ""
        String.format(
            Locale.US,
            "%02d %s %d · %02d:%02d",
            cal.get(Calendar.DAY_OF_MONTH),
            shortMonth,
            cal.get(Calendar.YEAR),
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }

    AeroGlassCard(
        cornerRadius = 26.dp,
        accentGlow = accent,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = droidCount > 1, onClick = onSwitchClick)
                        .padding(vertical = 2.dp, horizontal = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color.White, accent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${activeDroid.level}", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(activeDroid.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                            if (droidCount > 1) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            "${activeDroid.growthStage.localizedName(strings.language)} · ${activeDroid.mood.localizedLabel(strings.language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AquaDropsBadge(drops = progress.aquaDrops)
                    IconButton(onClick = onOpenHomeTheme, modifier = Modifier.size(38.dp).testTag("home_customize_button")) {
                        Icon(Icons.Rounded.Home, contentDescription = strings.customizeHomeTitle, tint = progress.homeTheme.accentColor)
                    }
                    IconButton(onClick = onOpenMarinePets, modifier = Modifier.size(38.dp).testTag("home_pets_button")) {
                        Icon(
                            Icons.Rounded.Pets,
                            contentDescription = "${strings.marinePetsTitle} ($marinePetsCount)",
                            tint = AeroCoral
                        )
                    }
                    IconButton(onClick = onOpenHatchery, modifier = Modifier.size(38.dp).testTag("open_hatchery_button")) {
                        Icon(Icons.Rounded.Egg, contentDescription = strings.adoptAndRoster, tint = AeroSolarAmber)
                    }
                    IconButton(onClick = onZenClick, modifier = Modifier.size(38.dp).testTag("zen_mode_button")) {
                        Icon(Icons.Rounded.Spa, contentDescription = stringResource(R.string.cd_zen_mode), tint = AeroMint)
                    }
                    IconButton(onClick = onSettingsClick, modifier = Modifier.size(38.dp).testTag("settings_button")) {
                        Icon(Icons.Rounded.Tune, contentDescription = stringResource(R.string.cd_settings), tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Chrono-Calendar Pill + Element & Notification Permission Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenCalendar,
                    shape = CircleShape,
                    color = AeroCyan.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("open_calendar_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = strings.calendarTitle,
                            tint = AeroCyanDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = calText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(shape = CircleShape, color = accent.copy(alpha = 0.16f)) {
                    Text(
                        text = "${activeDroid.elementType.localizedName(strings.language)} · ${activeDroid.stage.localizedTitle(strings.language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        maxLines = 1
                    )
                }

                if (showNotifPill) {
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        onClick = onRequestNotifPermission,
                        shape = CircleShape,
                        color = AeroCoral.copy(alpha = 0.22f),
                        modifier = Modifier.testTag("request_notif_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = strings.notifPermissionButton,
                                tint = AeroCoral,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("XP ${activeDroid.xp}/${activeDroid.xpForNextLevel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(xpFraction)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(AeroCyan, accent)))
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveDroidStage(
    droid: AquaDroidEntity,
    marinePets: List<MarinePetEntity>,
    worldNowMs: Long,
    flyingFood: AquaFoodItem?,
    emotionalGesture: EmotionalGesture,
    hapticsEnabled: Boolean,
    onTapDroid: () -> Unit,
    onCleanPoop: () -> Unit,
    onTapMarinePet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val roamOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val dragOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var isDragging by remember { mutableStateOf(false) }
    var bubbleCycle by remember { mutableIntStateOf(0) }

    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }
    val tiltAnim = remember { Animatable(0f) }

    val ripples = remember { mutableStateListOf<WaterRipple>() }
    val joyParticles = remember { mutableStateListOf<JoyParticle>() }

    // Free-roaming gentle autonomous movement inside the Marine Home!
    LaunchedEffect(droid.id, droid.isSleeping, droid.isDead, droid.growthStageName, isDragging) {
        if (droid.isSleeping || droid.isDead || droid.growthStage == GrowthStage.EGG || isDragging) {
            roamOffset.animateTo(Offset.Zero, spring(stiffness = Spring.StiffnessVeryLow))
            return@LaunchedEffect
        }
        val maxX = with(density) { 58.dp.toPx() }
        val maxY = with(density) { 26.dp.toPx() }
        while (true) {
            delay(3200L)
            val tx = Random.nextFloat() * 2f * maxX - maxX
            val ty = Random.nextFloat() * 2f * maxY - maxY
            roamOffset.animateTo(
                targetValue = Offset(tx, ty),
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessVeryLow)
            )
            bubbleCycle = (bubbleCycle + 1) % 6
        }
    }

    LaunchedEffect(flyingFood) {
        if (flyingFood != null) {
            delay(360L)
            squashY.animateTo(0.84f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
            squashX.animateTo(1.15f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
            squashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            squashX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    fun triggerTapBounce() {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        bubbleCycle++
        onTapDroid()
        if (!droid.isDead) {
            joyParticles.add(
                JoyParticle(
                    System.nanoTime(),
                    ((-45)..45).random().toFloat(),
                    if (droid.growthStage == GrowthStage.EGG) AeroSolarAmber else AeroCoral,
                    isHeart = droid.growthStage != GrowthStage.EGG
                )
            )
            scope.launch {
                launch {
                    squashX.animateTo(1.18f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
                    squashX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
                launch {
                    squashY.animateTo(0.84f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium))
                    squashY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
            }
        }
    }

    val acceptedFriends = remember(droid.friendIdsCsv) {
        droid.friendIds().mapNotNull { SchoolCurriculumCatalog.classmateById(it) }
    }
    val speechBubble = remember(
        droid.growthStageName,
        droid.mood,
        droid.techAddiction,
        droid.isNeglectedBadForm,
        droid.neglectLevel,
        droid.poopCount,
        droid.isDead,
        droid.schoolGrade,
        droid.friendIdsCsv,
        strings.language,
        bubbleCycle
    ) {
        PetDialogueEngine.generateSpeechBubble(droid, strings.language, bubbleCycle)
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { tapOffset ->
                ripples.add(WaterRipple(System.nanoTime(), tapOffset, Color.White))
            }
        },
        contentAlignment = Alignment.Center
    ) {
        ripples.forEach { ripple ->
            RippleRingEffect(ripple = ripple, onFinished = { ripples.removeAll { it.id == ripple.id } })
        }

        // Accepted CPU School Friends staying in the Marine Home (Left)
        if (acceptedFriends.isNotEmpty() && droid.growthStage != GrowthStage.EGG) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
            ) {
                acceptedFriends.take(2).forEach { peer ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AquaDroidAvatar(
                            elementType = peer.elementType,
                            stage = EvolutionStage.NUCLEO,
                            growthStage = if (peer.isSecondary) GrowthStage.TEEN else GrowthStage.CHILD,
                            mood = DroidMood.FELIZ,
                            hueShift = peer.hueShift,
                            avatarSize = 68.dp
                        )
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.68f)) {
                            Text(peer.name, style = MaterialTheme.typography.labelSmall, color = Color(0xFF062038), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }
        }

        // Owned Marine Animal Pets swimming in Home (Right)
        if (marinePets.isNotEmpty() && droid.growthStage != GrowthStage.EGG) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp)
                    .clickable(onClick = onTapMarinePet)
                    .testTag("home_marine_pets_cluster")
            ) {
                marinePets.take(2).forEach { pet ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MarinePetAvatar(
                            speciesId = pet.speciesId,
                            cleanliness = pet.cleanliness,
                            happiness = pet.happiness,
                            isSleeping = pet.isSleeping,
                            avatarSize = 64.dp
                        )
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.68f)) {
                            Text(pet.name, style = MaterialTheme.typography.labelSmall, color = Color(0xFF062038), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }
        }

        // Active Free-Roaming AquaDroid + Scripted Personality Speech Bubble
        val totalX = (roamOffset.value.x + dragOffset.value.x).roundToInt()
        val totalY = (roamOffset.value.y + dragOffset.value.y).roundToInt()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset { IntOffset(totalX, totalY) }
        ) {
            if (speechBubble != null) {
                Surface(
                    onClick = { bubbleCycle++ },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    shadowElevation = 4.dp,
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, AeroCyanBright),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .testTag("pet_speech_bubble")
                ) {
                    Text(
                        text = speechBubble,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF062038),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Box(
                modifier = Modifier
                    .testTag("interactive_aquadroid_stage")
                    .pointerInput(droid.id) { detectTapGestures(onTap = { triggerTapBounce() }) }
                    .pointerInput(droid.id) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    val next = Offset(
                                        (dragOffset.value.x + dragAmount.x).coerceIn(-220f, 220f),
                                        (dragOffset.value.y + dragAmount.y).coerceIn(-180f, 180f)
                                    )
                                    dragOffset.snapTo(next)
                                    tiltAnim.snapTo((dragAmount.x * 0.7f).coerceIn(-18f, 18f))
                                }
                            },
                            onDragEnd = {
                                isDragging = false
                                scope.launch {
                                    launch {
                                        dragOffset.animateTo(Offset.Zero, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                                    }
                                    launch {
                                        tiltAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                    }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                AquaDroidAvatar(
                    elementType = droid.elementType,
                    stage = droid.stage,
                    growthStage = droid.growthStage,
                    mood = droid.mood,
                    boredom = droid.boredom,
                    hueShift = droid.hueShift,
                    scaleX = squashX.value,
                    scaleY = squashY.value,
                    tiltDegrees = tiltAnim.value,
                    eggProgress = droid.growthProgressFraction(worldNowMs),
                    isNeglectedBadForm = droid.isNeglectedBadForm,
                    neglectLevel = droid.neglectLevel,
                    skinDirtFactor = droid.skinDirtFactor(worldNowMs),
                    contaminationSeverity = droid.contaminationSeverity(worldNowMs),
                    isDead = droid.isDead,
                    equippedClothingId = droid.equippedClothingId,
                    equippedAccessoryId = droid.equippedAccessoryId,
                    equippedDecorId = droid.equippedDecorId,
                    activeToyId = droid.activeToyId,
                    equippedElectronicId = droid.equippedElectronicId,
                    emotionalGesture = emotionalGesture,
                    avatarSize = 192.dp
                )

                joyParticles.forEach { particle ->
                    FloatingJoyEffect(particle = particle, onFinished = { joyParticles.removeAll { it.id == particle.id } })
                }

                if (flyingFood != null) {
                    FlyingTreatOrb(food = flyingFood)
                }
            }
        }

        // Tappable accidental poop piles on the floor! Tap to clean!
        if (droid.poopCount > 0 && !droid.isDead && droid.growthStage != GrowthStage.EGG) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 34.dp)
            ) {
                repeat(droid.poopCount.coerceIn(1, 4)) { idx ->
                    MarinePoopPile(
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCleanPoop()
                        },
                        contentDescription = strings.poopFloorHint,
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("floor_poop_$idx")
                    )
                }
            }
        }

        val remainingMs = droid.remainingMsForNextGrowth(worldNowMs)
        val hintText = when {
            droid.isDead -> strings.deathTitle.replace("{name}", droid.name)
            droid.poopCount > 0 -> strings.poopFloorHint
            droid.growthStage == GrowthStage.EGG ->
                "${strings.sanctuaryEggHint} (${formatCountdown(remainingMs)})"
            droid.isSleeping -> strings.sanctuarySleepHint
            else -> strings.sanctuaryHint
        }

        Surface(
            shape = CircleShape,
            color = if (droid.isDead) AeroCoral.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.56f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
        ) {
            Text(
                text = hintText,
                style = MaterialTheme.typography.labelSmall,
                color = if (droid.isDead) Color.White else Color(0xFF062038),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MarinePoopPile(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.55f),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, AeroSolarAmber.copy(alpha = 0.85f)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val baseColor = Color(0xFF6B4423)
            val midColor = Color(0xFF7D522D)
            val topColor = Color(0xFF8E6038)

            // Bottom swirl
            drawOval(baseColor, Offset(w * 0.08f, h * 0.58f), Size(w * 0.84f, h * 0.34f))
            // Mid swirl
            drawOval(midColor, Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.30f))
            // Top tip
            val tip = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.42f)
                quadraticTo(cx, h * 0.10f, cx + w * 0.14f, h * 0.22f)
                quadraticTo(cx + w * 0.25f, h * 0.36f, cx + w * 0.22f, h * 0.44f)
                close()
            }
            drawPath(tip, topColor)
            // Glossy highlight + subtle stink line
            drawCircle(Color.White.copy(alpha = 0.55f), w * 0.06f, Offset(cx - w * 0.12f, h * 0.52f))
            drawLine(Color(0xFF70972B), Offset(cx - w * 0.16f, h * 0.06f), Offset(cx - w * 0.12f, h * 0.18f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(Color(0xFF70972B), Offset(cx + w * 0.16f, h * 0.05f), Offset(cx + w * 0.12f, h * 0.17f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun RippleRingEffect(ripple: WaterRipple, onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(ripple.id) {
        progress.animateTo(1f, tween(durationMillis = 750, easing = FastOutSlowInEasing))
        onFinished()
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = 16f + progress.value * 125f
        val alpha = (1f - progress.value).coerceIn(0f, 1f) * 0.7f
        drawCircle(ripple.color.copy(alpha = alpha), radius, ripple.center, style = Stroke(3.5f * (1f - progress.value * 0.6f)))
    }
}

@Composable
private fun FloatingJoyEffect(particle: JoyParticle, onFinished: () -> Unit) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(particle.id) {
        anim.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        onFinished()
    }
    val offsetY = (-30f - anim.value * 115f).roundToInt()
    val alpha = (1f - anim.value).coerceIn(0f, 1f)
    Icon(
        imageVector = if (particle.isHeart) Icons.Rounded.Favorite else Icons.Rounded.BubbleChart,
        contentDescription = null,
        tint = particle.color.copy(alpha = alpha),
        modifier = Modifier.offset { IntOffset(particle.startX.roundToInt(), offsetY) }.size((20f + anim.value * 8f).dp)
    )
}

@Composable
private fun FlyingTreatOrb(food: AquaFoodItem) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(food.id) {
        anim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    val yOffset = (160f * (1f - anim.value)).roundToInt()
    val scale = (1.25f - anim.value * 0.65f).coerceIn(0.3f, 1.3f)
    Box(
        modifier = Modifier
            .offset { IntOffset(0, yOffset) }
            .size((34f * scale).dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(food.coreColor, food.orbColor)))
            .border(1.5.dp, Color.White, CircleShape)
    )
}

@Composable
private fun CareMetricsPanel(droid: AquaDroidEntity, worldNowMs: Long) {
    val strings = LocalAppStrings.current
    val growthProgress = droid.growthProgressFraction(worldNowMs)
    val remainingMs = droid.remainingMsForNextGrowth(worldNowMs)
    val growthStatusText = when (droid.growthStage) {
        GrowthStage.EGG -> "${strings.hatchCountdownPrefix} ${formatCountdown(remainingMs)}"
        GrowthStage.BABY, GrowthStage.CHILD, GrowthStage.TEEN -> "${strings.nextGrowthPrefix} ${formatCountdown(remainingMs)}"
        GrowthStage.ADULT -> strings.maxGrowthReached
    }

    AeroGlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth().testTag("care_metrics_panel")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = strings.growthLabel,
                            tint = AeroMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${strings.growthLabel}: ${droid.growthStage.localizedName(strings.language)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = growthStatusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(growthProgress.coerceIn(0.04f, 1f))
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(AeroMint, AeroCyan)))
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AeroLiquidMeter(strings.happiness, droid.happiness, AeroCoral, Icons.Rounded.Favorite, Modifier.weight(1f))
                AeroLiquidMeter(
                    strings.boredom,
                    droid.boredom,
                    if (droid.boredom >= 60) AeroCoral else AeroSolarAmber,
                    Icons.Rounded.SentimentDissatisfied,
                    Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AeroLiquidMeter(strings.hunger, droid.hunger, AeroSolarAmber, Icons.Rounded.Restaurant, Modifier.weight(1f))
                AeroLiquidMeter(strings.hydration, droid.hydration, AeroCyan, Icons.Rounded.WaterDrop, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AeroLiquidMeter(strings.energy, droid.energy, AeroLime, Icons.Rounded.Bolt, Modifier.weight(1f))
                AeroLiquidMeter(strings.cleanliness, droid.cleanliness, AeroCyanBright, Icons.Rounded.CleaningServices, Modifier.weight(1f))
            }

            if (droid.techAddiction > 0 || droid.equippedElectronicId != null) {
                AeroLiquidMeter(
                    label = strings.techAddictionLabel,
                    value = droid.techAddiction,
                    barColor = if (droid.techAddiction >= 65) AeroCoral else Color(0xFF6C5CE7),
                    icon = Icons.Rounded.PhoneAndroid,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CareActionsDock(
    droidName: String,
    growthStage: GrowthStage,
    isSleeping: Boolean,
    isDead: Boolean,
    hapticsEnabled: Boolean,
    onWarmEgg: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenFood: () -> Unit,
    onOpenBathroom: () -> Unit,
    onToggleSleep: () -> Unit,
    onPet: () -> Unit,
    onResetDemo: () -> Unit
) {
    val strings = LocalAppStrings.current
    if (isDead) {
        AeroGlassCard(
            accentGlow = AeroCoral,
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("death_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = AeroCoral)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.deathTitle.replace("{name}", droidName),
                        style = MaterialTheme.typography.titleSmall,
                        color = AeroCoral,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = strings.deathBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ExpressiveSpringButton(
                    text = strings.restartGameButton,
                    icon = Icons.Rounded.Refresh,
                    onClick = onResetDemo,
                    containerColor = AeroCoral,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "death_restart_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else if (growthStage == GrowthStage.EGG) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpressiveSpringButton(
                text = strings.eggWarmButton,
                icon = Icons.Rounded.Whatshot,
                onClick = onWarmEgg,
                containerColor = AeroSolarAmber,
                contentColor = Color(0xFF281800),
                hapticsEnabled = hapticsEnabled,
                testTag = "warm_egg_button",
                modifier = Modifier.weight(1.2f)
            )
            ExpressiveSpringButton(
                text = strings.calendarTitle,
                icon = Icons.Rounded.CalendarMonth,
                onClick = onOpenCalendar,
                containerColor = AeroCyanDeep,
                hapticsEnabled = hapticsEnabled,
                testTag = "dock_calendar_button",
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpressiveSpringButton(strings.feed, Icons.Rounded.Restaurant, onOpenFood, Modifier.weight(1f), AeroSolarAmber, Color(0xFF281800), hapticsEnabled = hapticsEnabled, testTag = "feed_button")
                ExpressiveSpringButton(strings.bathroomButton, Icons.Rounded.Bathtub, onOpenBathroom, Modifier.weight(1f), AeroCyan, hapticsEnabled = hapticsEnabled, testTag = "spa_button")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpressiveSpringButton(if (isSleeping) strings.wakeUp else strings.zenNap, if (isSleeping) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime, onToggleSleep, Modifier.weight(1f), AeroMint, hapticsEnabled = hapticsEnabled, testTag = "sleep_button")
                ExpressiveSpringButton(strings.pamper, Icons.Rounded.Favorite, onPet, Modifier.weight(1f), AeroCoral, hapticsEnabled = hapticsEnabled, testTag = "pet_button")
            }
        }
    }
}

private fun formatCountdown(remainingMs: Long): String {
    val totalSecs = (remainingMs / 1000L).coerceAtLeast(0L)
    val hours = totalSecs / 3600L
    val mins = (totalSecs % 3600L) / 60L
    val secs = totalSecs % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%dh %02dm", hours, mins)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

@Composable
private fun FoodTraySheetContent(aquaDrops: Int, onSelectFood: (AquaFoodItem) -> Unit) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.foodTrayTitle, style = MaterialTheme.typography.headlineSmall)
                Text(strings.foodTraySubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AquaDropsBadge(drops = aquaDrops)
        }
        Spacer(modifier = Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.height(310.dp)
        ) {
            items(AquaFoodCatalog.items, key = { it.id }) { food ->
                val canAfford = aquaDrops >= food.cost
                AeroGlassCard(
                    onClick = if (canAfford) ({ onSelectFood(food) }) else null,
                    accentGlow = food.orbColor,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.alpha(if (canAfford) 1f else 0.52f).testTag("food_item_${food.id}")
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(food.coreColor, food.orbColor)))
                                    .border(1.2.dp, Color.White, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(food.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    if (food.cost == 0) strings.freeLabel else "${food.cost} ${strings.dropsUnit}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(food.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("+${food.hungerBoost} · +${food.xpGain} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
