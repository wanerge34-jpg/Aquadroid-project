package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.audio.AquaSoundEngine
import com.example.data.AquaDatabase
import com.example.data.AquaRepository
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.model.AppTab
import com.example.model.GrowthStage
import com.example.ui.screens.BathroomScreen
import com.example.ui.screens.EvolutionScreen
import com.example.ui.screens.HatcheryScreen
import com.example.ui.screens.MiniGamesScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.screens.SchoolScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.AquaDroidsTheme
import com.example.ui.viewmodel.AquaViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val database = AquaDatabase.getInstance(applicationContext)
        val repository = AquaRepository(database.aquaDao())
        val factory = AquaViewModel.Factory(applicationContext, repository)

        setContent {
            val viewModel: AquaViewModel = viewModel(factory = factory)
            AquaDroidsApp(viewModel = viewModel)
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelSelector: (AppStrings, Boolean) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(AppTab.SANCTUARY, { s, _ -> s.tabSanctuary }, Icons.Rounded.WaterDrop, Icons.Outlined.WaterDrop, "tab_sanctuary"),
    NavDestination(AppTab.SHOP, { s, _ -> s.tabShop }, Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag, "tab_shop"),
    NavDestination(AppTab.EVOLUTION, { s, _ -> s.tabEvolution }, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_evolution"),
    NavDestination(AppTab.GAMES, { s, _ -> s.tabGames }, Icons.Rounded.Games, Icons.Outlined.Games, "tab_games"),
    NavDestination(AppTab.SCHOOL, { s, isSecondary -> if (isSecondary) s.tabHighSchool else s.tabSchool }, Icons.Rounded.School, Icons.Outlined.School, "tab_school")
)

@Composable
fun AquaDroidsApp(viewModel: AquaViewModel) {
    val allDroids by viewModel.allDroids.collectAsStateWithLifecycle()
    val activeDroid by viewModel.activeDroid.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val ownedItemIds by viewModel.ownedItemIds.collectAsStateWithLifecycle()
    val marinePets by viewModel.marinePets.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val zenMode by viewModel.zenMode.collectAsStateWithLifecycle()
    val showHatchery by viewModel.showHatchery.collectAsStateWithLifecycle()
    val showBathroom by viewModel.showBathroom.collectAsStateWithLifecycle()
    val activeMiniGame by viewModel.activeMiniGame.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val flyingFood by viewModel.flyingFood.collectAsStateWithLifecycle()
    val evolutionBurstType by viewModel.evolutionBurstType.collectAsStateWithLifecycle()
    val emotionalGesture by viewModel.emotionalGesture.collectAsStateWithLifecycle()
    val liveTickMs by viewModel.liveTickMs.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> AquaSoundEngine.onAppForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> AquaSoundEngine.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            AquaSoundEngine.onAppForegroundChanged(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(progress.soundEnabled, progress.ambientMusicEnabled) {
        AquaSoundEngine.syncAudioPreferences(progress.soundEnabled, progress.ambientMusicEnabled)
    }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(2300L)
            viewModel.clearFeedback()
        }
    }

    if (selectedTab != AppTab.SANCTUARY && activeMiniGame == null && !showHatchery && !showBathroom) {
        BackHandler {
            viewModel.selectTab(AppTab.SANCTUARY)
        }
    }

    val localizedStrings = stringsFor(progress.language)
    val isSecondaryStage = activeDroid?.growthStage == GrowthStage.TEEN || activeDroid?.growthStage == GrowthStage.ADULT

    CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
        AquaDroidsTheme(
            themeMode = progress.themeMode,
            dynamicColor = progress.dynamicColorEnabled
        ) {
            val showChrome = !zenMode && activeMiniGame == null && !showHatchery && !showBathroom

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 680.dp

                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useRail && showChrome) {
                            AeroBottomNavigationBar(
                                selectedTab = selectedTab,
                                isSecondaryStage = isSecondaryStage,
                                strings = localizedStrings,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail && showChrome) {
                            AeroNavigationRail(
                                selectedTab = selectedTab,
                                isSecondaryStage = isSecondaryStage,
                                strings = localizedStrings,
                                onSelectTab = viewModel::selectTab
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                                        scaleIn(initialScale = 0.97f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)))
                                        .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                                },
                                label = "tab_content_transition"
                            ) { tab ->
                                when (tab) {
                                    AppTab.SANCTUARY -> SanctuaryScreen(
                                        activeDroid = activeDroid,
                                        allDroids = allDroids,
                                        progress = progress,
                                        ownedItemIds = ownedItemIds,
                                        marinePets = marinePets,
                                        zenMode = zenMode,
                                        flyingFood = flyingFood,
                                        emotionalGesture = emotionalGesture,
                                        liveTickMs = liveTickMs,
                                        onToggleZenMode = viewModel::toggleZenMode,
                                        onOpenHatchery = viewModel::openHatchery,
                                        onOpenBathroom = viewModel::openBathroom,
                                        onGoToShop = { viewModel.selectTab(AppTab.SHOP) },
                                        onFeed = viewModel::feedActiveDroid,
                                        onToggleSleep = viewModel::toggleSleepActiveDroid,
                                        onPet = viewModel::petActiveDroid,
                                        onTapEggOrPet = viewModel::tapEggOrPetActiveDroid,
                                        onCleanPoop = viewModel::cleanFloorPoop,
                                        onToggleEquipOrPlay = viewModel::toggleEquipOrUseItem,
                                        onUnequipElectronic = viewModel::unequipElectronic,
                                        onRespondFriendRequest = viewModel::respondToFriendRequest,
                                        onBuyMarinePet = viewModel::buyMarinePet,
                                        onCareMarinePet = viewModel::careForMarinePet,
                                        onUpdateHomeTheme = viewModel::updateHomeTheme,
                                        onSelectDroid = viewModel::setActiveDroid,
                                        onSetWorldTimeMs = viewModel::setWorldTimeMs,
                                        onResetRealTime = viewModel::resetToRealTime,
                                        onSendTestNotification = viewModel::sendLiveCareNotificationNow,
                                        onUpdateSettings = viewModel::updateSettings,
                                        onSaveNow = viewModel::saveProgressNow,
                                        onExportBackup = viewModel::exportBackupJson,
                                        onImportBackup = viewModel::importBackupJson,
                                        onShowMessage = { msg -> viewModel.showToastMessage(msg) },
                                        onResetDemo = viewModel::resetDemo
                                    )
                                    AppTab.SHOP -> ShopScreen(
                                        activeDroid = activeDroid,
                                        progress = progress,
                                        ownedItemIds = ownedItemIds,
                                        marinePets = marinePets,
                                        onBuyItem = viewModel::buyShopItem,
                                        onToggleEquipOrPlay = viewModel::toggleEquipOrUseItem,
                                        onBuyMarinePet = viewModel::buyMarinePet,
                                        onCareMarinePet = viewModel::careForMarinePet
                                    )
                                    AppTab.EVOLUTION -> EvolutionScreen(
                                        activeDroid = activeDroid,
                                        progress = progress,
                                        evolutionBurstType = evolutionBurstType,
                                        onClearEvolutionBurst = viewModel::clearEvolutionBurst,
                                        onEvolve = viewModel::evolveActiveDroid,
                                        onRename = viewModel::renameActiveDroid
                                    )
                                    AppTab.GAMES -> MiniGamesScreen(
                                        activeDroid = activeDroid,
                                        progress = progress,
                                        activeMiniGame = activeMiniGame,
                                        onLaunchGame = viewModel::launchMiniGame,
                                        onExitGame = viewModel::exitMiniGame,
                                        onSubmitResult = viewModel::submitMiniGameResult
                                    )
                                    AppTab.SCHOOL -> SchoolScreen(
                                        activeDroid = activeDroid,
                                        progress = progress,
                                        onEnroll = viewModel::enrollInSchool,
                                        onStudyLesson = viewModel::completeSchoolLesson,
                                        onMingleForFriend = viewModel::mingleAtSchoolRecess,
                                        onRespondFriendRequest = viewModel::respondToFriendRequest
                                    )
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = showBathroom,
                                enter = slideInVertically { it / 2 } + fadeIn(),
                                exit = slideOutVertically { it / 2 } + fadeOut()
                            ) {
                                BathroomScreen(
                                    activeDroid = activeDroid,
                                    progress = progress,
                                    onAction = viewModel::performBathroomAction,
                                    onBack = viewModel::closeBathroom
                                )
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = showHatchery,
                                enter = slideInVertically { it / 2 } + fadeIn(),
                                exit = slideOutVertically { it / 2 } + fadeOut()
                            ) {
                                HatcheryScreen(
                                    allDroids = allDroids,
                                    activeDroidId = activeDroid?.id,
                                    progress = progress,
                                    onAdoptCapsule = viewModel::adoptCapsule,
                                    onSelectDroid = viewModel::setActiveDroid,
                                    onBack = viewModel::closeHatchery
                                )
                            }

                            // Expressive Floating Glass Feedback Toast
                            androidx.compose.animation.AnimatedVisibility(
                                visible = feedbackMessage != null,
                                enter = slideInVertically { -it } + fadeIn() + scaleIn(initialScale = 0.9f),
                                exit = slideOutVertically { -it } + fadeOut() + scaleOut(targetScale = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(top = 86.dp, start = 20.dp, end = 20.dp)
                            ) {
                                feedbackMessage?.let { msg ->
                                    Surface(
                                        shape = CircleShape,
                                        color = AeroCyanDeep.copy(alpha = 0.92f),
                                        shadowElevation = 8.dp,
                                        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color.White.copy(alpha = 0.78f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = msg,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AeroBottomNavigationBar(
    selectedTab: AppTab,
    isSecondaryStage: Boolean,
    strings: AppStrings,
    onSelectTab: (AppTab) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val barBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xD90A223D), Color(0xF2061629)))
    } else {
        Brush.verticalGradient(listOf(Color(0xE6FFFFFF), Color(0xF0D9F6FF)))
    }

    Box(
        modifier = Modifier
            .background(barBg)
            .border(
                width = 1.dp,
                color = if (isDark) Color(0x556BE5FF) else Color(0xCCFFFFFF),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            navDestinations.forEach { dest ->
                val selected = selectedTab == dest.tab
                val label = dest.labelSelector(strings, isSecondaryStage)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(dest.tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = label
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = AeroCyan.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier.testTag(dest.testTag)
                )
            }
        }
    }
}

@Composable
private fun AeroNavigationRail(
    selectedTab: AppTab,
    isSecondaryStage: Boolean,
    strings: AppStrings,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.weight(0.4f))
        navDestinations.forEach { dest ->
            val selected = selectedTab == dest.tab
            val label = dest.labelSelector(strings, isSecondaryStage)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(dest.tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = AeroCyan.copy(alpha = 0.22f)
                ),
                modifier = Modifier.testTag(dest.testTag)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}
