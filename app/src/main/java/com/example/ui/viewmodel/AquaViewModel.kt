package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AquaSoundEngine
import com.example.data.ActionFeedback
import com.example.data.AquaDroidEntity
import com.example.data.AquaRepository
import com.example.data.GrowthMilestone
import com.example.data.NeglectTransitionEvent
import com.example.data.MarinePetEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.AppLanguage
import com.example.i18n.localizedName
import com.example.i18n.stringsFor
import com.example.model.AppTab
import com.example.model.AquaElementType
import com.example.model.AquaFoodItem
import com.example.model.BathroomAction
import com.example.model.DroidMood
import com.example.model.EggCapsule
import com.example.model.GrowthStage
import com.example.model.MarineHomeTheme
import com.example.model.MarinePetSpecies
import com.example.model.PetCareAction
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.ThemeMode
import com.example.notifications.AquaNotificationHelper
import com.example.ui.components.EmotionalGesture
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MiniGameKind {
    BUBBLE_CATCH,
    CURRENT_DASH,
    ECO_BOUNCE,
    CORAL_MEMORY,
    STAR_RAIN,
    BUBBLE_RHYTHM
}

class AquaViewModel(
    private val appContext: Context,
    private val repository: AquaRepository
) : ViewModel() {

    val allDroids: StateFlow<List<AquaDroidEntity>> = repository.allDroids
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeDroid: StateFlow<AquaDroidEntity?> = repository.activeDroid
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val progress: StateFlow<PlayerProgressEntity> = repository.progress
        .onEach { AquaSoundEngine.syncAudioPreferences(it.soundEnabled, it.ambientMusicEnabled) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlayerProgressEntity())

    val ownedItemIds: StateFlow<Set<String>> = repository.ownedItemIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val marinePets: StateFlow<List<MarinePetEntity>> = repository.marinePets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _selectedTab = MutableStateFlow(AppTab.SANCTUARY)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _zenMode = MutableStateFlow(false)
    val zenMode: StateFlow<Boolean> = _zenMode.asStateFlow()

    private val _showHatchery = MutableStateFlow(false)
    val showHatchery: StateFlow<Boolean> = _showHatchery.asStateFlow()

    private val _showBathroom = MutableStateFlow(false)
    val showBathroom: StateFlow<Boolean> = _showBathroom.asStateFlow()

    private val _activeMiniGame = MutableStateFlow<MiniGameKind?>(null)
    val activeMiniGame: StateFlow<MiniGameKind?> = _activeMiniGame.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _flyingFood = MutableStateFlow<AquaFoodItem?>(null)
    val flyingFood: StateFlow<AquaFoodItem?> = _flyingFood.asStateFlow()

    private val _evolutionBurstType = MutableStateFlow<AquaElementType?>(null)
    val evolutionBurstType: StateFlow<AquaElementType?> = _evolutionBurstType.asStateFlow()

    private val _emotionalGesture = MutableStateFlow(EmotionalGesture.NONE)
    val emotionalGesture: StateFlow<EmotionalGesture> = _emotionalGesture.asStateFlow()

    private val _liveTickMs = MutableStateFlow(System.currentTimeMillis())
    val liveTickMs: StateFlow<Long> = _liveTickMs.asStateFlow()

    init {
        AquaNotificationHelper.ensureChannel(appContext)
        AquaNotificationHelper.schedulePeriodicChecks(appContext)

        viewModelScope.launch {
            repository.ensureSeeded()
            val advance = repository.syncWorldAndNeglect()
            handleMilestones(advance.growthMilestones)
            handleNeglectEvents(advance.neglectEvents)
        }

        // 1-second world clock tick for live Egg/Baby/Child/Teen progression, neglect & school friend alerts
        viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1000L)
                _liveTickMs.value = System.currentTimeMillis()
                tickCounter++
                if (tickCounter % 3 == 0) {
                    val advance = repository.syncWorldAndNeglect()
                    handleMilestones(advance.growthMilestones)
                    handleNeglectEvents(advance.neglectEvents)
                }
                if (tickCounter % 18 == 0) {
                    val current = activeDroid.value
                    if (current != null && !current.isDead && _activeMiniGame.value == null) {
                        val updated = repository.gentleTickCare(current.id)
                        if (updated != null) {
                            AquaNotificationHelper.evaluateAndNotifyCare(
                                context = appContext,
                                droid = updated,
                                languageCode = progress.value.languageCode,
                                notificationsEnabled = progress.value.notificationsEnabled,
                                forceSend = false
                            )
                            val classmate = repository.maybeTriggerRandomFriendRequest(
                                droidId = updated.id,
                                probabilityPercent = 18
                            )
                            if (classmate != null) {
                                AquaSoundEngine.playFriendPing()
                                AquaNotificationHelper.notifyFriendRequest(
                                    context = appContext,
                                    droidName = updated.name,
                                    classmateName = classmate.name,
                                    languageCode = progress.value.languageCode,
                                    notificationsEnabled = progress.value.notificationsEnabled
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun handleMilestones(milestones: List<GrowthMilestone>) {
        if (milestones.isEmpty()) return
        val strings = stringsFor(progress.value.language)
        AquaSoundEngine.playEvolveFanfare()
        milestones.forEach { m ->
            triggerGesture(EmotionalGesture.SPARKLE_EXCITED, 2200L)
            val msg = when (m.newStage) {
                GrowthStage.BABY -> strings.notifHatchedTitle.replace("{name}", m.droidName)
                GrowthStage.CHILD -> strings.notifChildTitle.replace("{name}", m.droidName)
                GrowthStage.TEEN -> strings.notifTeenTitle.replace("{name}", m.droidName)
                GrowthStage.ADULT -> strings.notifAdultTitle.replace("{name}", m.droidName)
                GrowthStage.EGG -> ""
            }
            if (msg.isNotEmpty()) showToast(msg)
            AquaNotificationHelper.notifyGrowthMilestone(
                context = appContext,
                droidName = m.droidName,
                newStage = m.newStage,
                languageCode = progress.value.languageCode,
                notificationsEnabled = progress.value.notificationsEnabled
            )
        }
    }

    private fun handleNeglectEvents(events: List<NeglectTransitionEvent>) {
        if (events.isEmpty()) return
        val strings = stringsFor(progress.value.language)
        events.forEach { event ->
            when {
                event.newNeglectLevel >= 4 -> {
                    AquaSoundEngine.playDeathToll()
                    showToast(strings.deathTitle.replace("{name}", event.droidName))
                    AquaNotificationHelper.notifyDeathByContamination(
                        context = appContext,
                        droidName = event.droidName,
                        languageCode = progress.value.languageCode,
                        notificationsEnabled = progress.value.notificationsEnabled
                    )
                }
                event.newNeglectLevel == 3 -> {
                    AquaSoundEngine.playContaminatedMutate()
                    showToast(strings.contaminatedAlertBanner)
                }
                event.newNeglectLevel == 2 -> {
                    AquaSoundEngine.playRebelliousGrowl()
                    showToast(strings.rebelliousAlertBanner)
                }
                event.newNeglectLevel == 1 || event.spawnedPoop -> {
                    if (event.spawnedPoop) AquaSoundEngine.playPoopPlop() else AquaSoundEngine.playBoredSigh()
                    showToast(strings.poopFloorHint)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        AquaSoundEngine.playTapBubble()
        _selectedTab.value = tab
        _showHatchery.value = false
        _showBathroom.value = false
        if (tab != AppTab.SANCTUARY) {
            _zenMode.value = false
        }
    }

    fun openHatchery() {
        AquaSoundEngine.playTapBubble()
        _showBathroom.value = false
        _showHatchery.value = true
    }

    fun closeHatchery() {
        _showHatchery.value = false
    }

    fun openBathroom() {
        val droid = activeDroid.value
        if (droid?.growthStage == GrowthStage.EGG) {
            AquaSoundEngine.playGrumpyBuzz()
            showToast(stringsFor(progress.value.language).eggLockHint)
            return
        }
        AquaSoundEngine.playSplashWash()
        _showHatchery.value = false
        _showBathroom.value = true
    }

    fun closeBathroom() {
        _showBathroom.value = false
    }

    fun toggleZenMode() {
        AquaSoundEngine.playTapBubble()
        _zenMode.value = !_zenMode.value
    }

    fun launchMiniGame(kind: MiniGameKind) {
        AquaSoundEngine.playTapBubble()
        _activeMiniGame.value = kind
    }

    fun exitMiniGame() {
        _activeMiniGame.value = null
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearEvolutionBurst() {
        _evolutionBurstType.value = null
    }

    private fun triggerGesture(gesture: EmotionalGesture, durationMs: Long = 1600L) {
        viewModelScope.launch {
            _emotionalGesture.value = gesture
            delay(durationMs)
            if (_emotionalGesture.value == gesture) {
                _emotionalGesture.value = EmotionalGesture.NONE
            }
        }
    }

    fun tapEggOrPetActiveDroid() {
        val droid = activeDroid.value ?: return
        if (droid.growthStage == GrowthStage.EGG) {
            AquaSoundEngine.playTapBubble()
            viewModelScope.launch {
                triggerGesture(EmotionalGesture.HAPPY_HOP, 900L)
                val milestones = repository.tapWarmEgg(droid.id)
                if (milestones.isNotEmpty()) {
                    handleMilestones(milestones)
                } else {
                    showToast(stringsFor(progress.value.language).eggWarmButton)
                }
            }
        } else {
            petActiveDroid()
        }
    }

    fun feedActiveDroid(food: AquaFoodItem) {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            val res = repository.feedDroid(droid.id, food)
            when (res) {
                is ActionFeedback.Success -> {
                    AquaSoundEngine.playFeedChime()
                    _flyingFood.value = food
                    triggerGesture(EmotionalGesture.SPARKLE_EXCITED, 1700L)
                    emitFeedback(res)
                    delay(900L)
                    _flyingFood.value = null
                }
                is ActionFeedback.Refused -> emitFeedback(res)
                else -> {
                    AquaSoundEngine.playGrumpyBuzz()
                    emitFeedback(res)
                }
            }
        }
    }

    fun cleanFloorPoop() {
        val droid = activeDroid.value ?: return
        if (droid.isDead || droid.poopCount <= 0) return
        viewModelScope.launch {
            val res = repository.cleanPoop(droid.id)
            if (res is ActionFeedback.Success) {
                AquaSoundEngine.playCleanSparkle()
                triggerGesture(EmotionalGesture.HAPPY_HOP, 1300L)
                showToast(stringsFor(progress.value.language).poopCleanedMsg)
            } else {
                emitFeedback(res)
            }
        }
    }

    fun spaWashActiveDroid() {
        performBathroomAction(BathroomAction.RINSE)
    }

    fun performBathroomAction(action: BathroomAction) {
        val droid = activeDroid.value ?: return
        val wasNeglected = droid.isNeglectedBadForm
        viewModelScope.launch {
            if (!droid.isDead && droid.growthStage != GrowthStage.EGG) {
                when (action) {
                    BathroomAction.SOAP, BathroomAction.RINSE, BathroomAction.DRY -> AquaSoundEngine.playSplashWash()
                    BathroomAction.BRUSH_TEETH -> AquaSoundEngine.playToothbrushScrub()
                }
                triggerGesture(EmotionalGesture.HAPPY_HOP, 1400L)
            }
            val res = repository.bathroomCareAction(droid.id, action)
            val refreshed = repository.activeDroid.first()
            if (wasNeglected && refreshed?.isNeglectedBadForm == false) {
                AquaSoundEngine.playEvolveFanfare()
                showToast(stringsFor(progress.value.language).bathBadFormCured)
            } else {
                emitFeedback(res)
            }
        }
    }

    fun toggleSleepActiveDroid() {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            val res = repository.toggleSleepDroid(droid.id)
            if (res is ActionFeedback.Success) {
                AquaSoundEngine.playTapBubble()
            }
            emitFeedback(res)
        }
    }

    fun petActiveDroid() {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            if (droid.isDead) {
                emitFeedback(ActionFeedback.Refused("DEAD", isDead = true))
                return@launch
            }
            when {
                droid.isNeglectedBadForm || droid.neglectLevel >= 2 || droid.mood == DroidMood.ENOJADO || droid.mood == DroidMood.GROSERO ->
                    AquaSoundEngine.playRebelliousGrowl()
                droid.mood == DroidMood.ABURRIDO ->
                    AquaSoundEngine.playBoredSigh()
                else ->
                    AquaSoundEngine.playPetHappy()
            }
            triggerGesture(EmotionalGesture.LOVE_HEART_EYES, 1500L)
            emitFeedback(repository.petDroid(droid.id))
        }
    }

    fun setWorldTimeMs(targetWorldMs: Long) {
        viewModelScope.launch {
            val advance = repository.setCustomWorldTimeWithEvents(targetWorldMs)
            handleMilestones(advance.growthMilestones)
            handleNeglectEvents(advance.neglectEvents)
            activeDroid.value?.let {
                AquaNotificationHelper.evaluateAndNotifyCare(
                    context = appContext,
                    droid = it,
                    languageCode = progress.value.languageCode,
                    notificationsEnabled = progress.value.notificationsEnabled,
                    forceSend = false
                )
            }
        }
    }

    fun resetToRealTime() {
        setWorldTimeMs(System.currentTimeMillis())
    }

    fun sendLiveCareNotificationNow() {
        val droid = activeDroid.value ?: return
        AquaNotificationHelper.evaluateAndNotifyCare(
            context = appContext,
            droid = droid,
            languageCode = progress.value.languageCode,
            notificationsEnabled = true,
            forceSend = true
        )
        showToast("🔔 ${droid.name}")
    }

    fun buyShopItem(item: ShopItem) {
        viewModelScope.launch {
            val res = repository.buyShopItem(item, activeDroid.value?.id)
            if (res is ActionFeedback.Success) {
                if (item.isElectronic) AquaSoundEngine.playElectronicBeep() else AquaSoundEngine.playShopBuy()
                triggerGesture(EmotionalGesture.HAPPY_HOP, 1700L)
            } else {
                AquaSoundEngine.playGrumpyBuzz()
            }
            emitFeedback(res)
        }
    }

    fun toggleEquipOrUseItem(item: ShopItem) {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            val res = repository.toggleEquipOrUseItem(droid.id, item)
            when (res) {
                is ActionFeedback.Success -> {
                    if (item.isElectronic) AquaSoundEngine.playElectronicBeep() else AquaSoundEngine.playTapBubble()
                    triggerGesture(
                        if (item.category == ShopCategory.TOY) EmotionalGesture.PLAYING_TOY else EmotionalGesture.SPARKLE_EXCITED,
                        1800L
                    )
                }
                is ActionFeedback.Refused -> Unit
                else -> AquaSoundEngine.playGrumpyBuzz()
            }
            emitFeedback(res)
        }
    }

    fun unequipElectronic() {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            AquaSoundEngine.playTapBubble()
            emitFeedback(repository.unequipElectronic(droid.id))
        }
    }

    fun enrollInSchool(isHighSchool: Boolean) {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            AquaSoundEngine.playSchoolBell()
            triggerGesture(EmotionalGesture.SPARKLE_EXCITED, 1800L)
            emitFeedback(repository.enrollInSchool(droid.id, isHighSchool))
        }
    }

    fun completeSchoolLesson() {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            AquaSoundEngine.playSchoolBell()
            triggerGesture(EmotionalGesture.HAPPY_HOP, 1400L)
            val res = repository.completeSchoolLesson(droid.id)
            emitFeedback(res)
            val classmate = repository.maybeTriggerRandomFriendRequest(droid.id, probabilityPercent = 28)
            if (classmate != null) {
                AquaSoundEngine.playFriendPing()
                AquaNotificationHelper.notifyFriendRequest(
                    context = appContext,
                    droidName = droid.name,
                    classmateName = classmate.name,
                    languageCode = progress.value.languageCode,
                    notificationsEnabled = progress.value.notificationsEnabled
                )
            }
        }
    }

    fun mingleAtSchoolRecess() {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            val classmate = repository.maybeTriggerRandomFriendRequest(droid.id, probabilityPercent = 55)
            if (classmate != null) {
                AquaSoundEngine.playFriendPing()
                AquaNotificationHelper.notifyFriendRequest(
                    context = appContext,
                    droidName = droid.name,
                    classmateName = classmate.name,
                    languageCode = progress.value.languageCode,
                    notificationsEnabled = progress.value.notificationsEnabled
                )
                showToast("🤝 ${classmate.name}!")
            } else {
                AquaSoundEngine.playTapBubble()
                showToast("${droid.name} ✨")
            }
        }
    }

    fun respondToFriendRequest(accept: Boolean) {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            val classmate = repository.respondToFriendRequest(droid.id, accept)
            if (accept && classmate != null) {
                AquaSoundEngine.playFriendPing()
                triggerGesture(EmotionalGesture.LOVE_HEART_EYES, 1800L)
                showToast("🏡 ${classmate.name} ♥")
            } else {
                AquaSoundEngine.playTapBubble()
            }
        }
    }

    fun buyMarinePet(species: MarinePetSpecies, customName: String? = null) {
        viewModelScope.launch {
            val res = repository.buyMarinePet(species, customName)
            if (res is ActionFeedback.Success) {
                AquaSoundEngine.playShopBuy()
            } else {
                AquaSoundEngine.playGrumpyBuzz()
            }
            emitFeedback(res)
        }
    }

    fun careForMarinePet(petId: Long, action: PetCareAction) {
        viewModelScope.launch {
            when (action) {
                PetCareAction.FEED -> AquaSoundEngine.playFeedChime()
                PetCareAction.WASH, PetCareAction.HYDRATE -> AquaSoundEngine.playSplashWash()
                else -> AquaSoundEngine.playPetHappy()
            }
            emitFeedback(repository.careForMarinePet(petId, action))
        }
    }

    fun updateHomeTheme(theme: MarineHomeTheme) {
        viewModelScope.launch {
            AquaSoundEngine.playTapBubble()
            repository.updateHomeTheme(theme)
            showToast("🏡 ${theme.localizedName(progress.value.language)}")
        }
    }

    fun evolveActiveDroid(targetType: AquaElementType, newHueShift: Float) {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            val res = repository.evolveDroid(droid.id, targetType, newHueShift)
            if (res is ActionFeedback.Success) {
                AquaSoundEngine.playEvolveFanfare()
                _evolutionBurstType.value = targetType
                triggerGesture(EmotionalGesture.SPARKLE_EXCITED, 2000L)
            } else {
                AquaSoundEngine.playGrumpyBuzz()
            }
            emitFeedback(res)
        }
    }

    fun renameActiveDroid(newName: String) {
        val droid = activeDroid.value ?: return
        viewModelScope.launch {
            repository.renameDroid(droid.id, newName)
            showToast("${newName.trim()} ✓")
        }
    }

    fun adoptCapsule(capsule: EggCapsule, customName: String? = null) {
        viewModelScope.launch {
            val res = repository.adoptCapsule(capsule, customName)
            emitFeedback(res)
            if (res is ActionFeedback.Success) {
                AquaSoundEngine.playShopBuy()
                _showHatchery.value = false
                _selectedTab.value = AppTab.SANCTUARY
            }
        }
    }

    fun setActiveDroid(droidId: Long) {
        viewModelScope.launch {
            AquaSoundEngine.playTapBubble()
            repository.setActiveDroid(droidId)
            _showHatchery.value = false
            _selectedTab.value = AppTab.SANCTUARY
        }
    }

    fun submitMiniGameResult(kind: MiniGameKind, score: Int, dropsEarned: Int, xpEarned: Int) {
        viewModelScope.launch {
            AquaSoundEngine.playEvolveFanfare()
            val key = when (kind) {
                MiniGameKind.BUBBLE_CATCH -> "bubble_catch"
                MiniGameKind.CURRENT_DASH -> "current_dash"
                MiniGameKind.ECO_BOUNCE -> "eco_bounce"
                MiniGameKind.CORAL_MEMORY -> "coral_memory"
                MiniGameKind.STAR_RAIN -> "star_rain"
                MiniGameKind.BUBBLE_RHYTHM -> "bubble_rhythm"
            }
            val droid = activeDroid.value
            val bonusDrops = if (kind == MiniGameKind.BUBBLE_CATCH && droid?.elementType == AquaElementType.TORMENTA) 2 else 0
            val res = repository.recordMiniGameReward(
                droidId = droid?.id,
                gameKey = key,
                score = score,
                dropsEarned = dropsEarned + bonusDrops,
                xpEarned = xpEarned
            )
            emitFeedback(res)
        }
    }

    fun updateSettings(
        hapticsEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
        dynamicColorEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null,
        themeMode: ThemeMode? = null,
        language: AppLanguage? = null,
        ambientMusicEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            val nextSfx = soundEnabled ?: progress.value.soundEnabled
            val nextMusic = ambientMusicEnabled ?: progress.value.ambientMusicEnabled
            AquaSoundEngine.syncAudioPreferences(nextSfx, nextMusic)
            repository.updateSettings(
                hapticsEnabled = hapticsEnabled,
                soundEnabled = soundEnabled,
                dynamicColorEnabled = dynamicColorEnabled,
                notificationsEnabled = notificationsEnabled,
                themeMode = themeMode,
                language = language,
                ambientMusicEnabled = ambientMusicEnabled
            )
        }
    }

    fun saveProgressNow() {
        viewModelScope.launch {
            AquaSoundEngine.playTapBubble()
            repository.saveProgressNow()
            showToast(stringsFor(progress.value.language).savedNowMsg)
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val ok = repository.importBackupJson(rawJson)
            val strings = stringsFor(progress.value.language)
            showToast(if (ok) strings.backupRestoredMsg else strings.backupInvalidMsg)
        }
    }

    fun resetDemo() {
        viewModelScope.launch {
            repository.resetDemo()
            AquaSoundEngine.playReviveSplash()
            _zenMode.value = false
            _showBathroom.value = false
            _showHatchery.value = false
            _activeMiniGame.value = null
            _selectedTab.value = AppTab.SANCTUARY
            showToast("🥚 AquaDroids")
        }
    }

    private fun emitFeedback(feedback: ActionFeedback) {
        val strings = stringsFor(progress.value.language)
        when (feedback) {
            is ActionFeedback.Success -> {
                val msg = if (feedback.leveledUp) {
                    "Lv.${feedback.newLevel}! ${feedback.message}"
                } else feedback.message
                showToast(msg)
            }
            is ActionFeedback.InsufficientDrops -> {
                showToast("${feedback.needed} ${strings.dropsUnit}")
            }
            is ActionFeedback.StageLocked -> {
                val msg = if (feedback.requiredStage == GrowthStage.BABY) {
                    strings.eggLockHint
                } else {
                    "${strings.childLockTag}: ${feedback.requiredStage.localizedName(strings.language)}"
                }
                showToast(msg)
            }
            is ActionFeedback.Refused -> {
                if (feedback.isDead) {
                    AquaSoundEngine.playDeathToll()
                    val name = activeDroid.value?.name ?: "AquaDroid"
                    showToast(strings.deathTitle.replace("{name}", name))
                } else {
                    AquaSoundEngine.playRebelliousGrowl()
                    val msg = when (feedback.reason) {
                        "CONTAMINATED_FOOD" -> strings.refusedContaminatedFoodMsg
                        "CONTAMINATED_GEAR" -> strings.refusedContaminatedGearMsg
                        else -> strings.contaminatedAlertBanner
                    }
                    showToast(msg)
                }
            }
        }
    }

    fun showToastMessage(message: String) {
        showToast(message)
    }

    private fun showToast(message: String) {
        _feedbackMessage.value = message
    }

    class Factory(
        private val appContext: Context,
        private val repository: AquaRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AquaViewModel(appContext.applicationContext, repository) as T
        }
    }
}
