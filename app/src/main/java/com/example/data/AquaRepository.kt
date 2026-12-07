package com.example.data

import com.example.i18n.AppLanguage
import com.example.model.AquaElementType
import com.example.model.AquaFoodItem
import com.example.model.BathroomAction
import com.example.model.CpuClassmate
import com.example.model.EggCapsule
import com.example.model.GrowthStage
import com.example.model.MarineHomeTheme
import com.example.model.MarinePetCatalog
import com.example.model.MarinePetSpecies
import com.example.model.PetCareAction
import com.example.model.SchoolCurriculumCatalog
import com.example.model.ShopCatalog
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.min
import kotlin.random.Random

sealed interface ActionFeedback {
    data class Success(val message: String, val leveledUp: Boolean = false, val newLevel: Int = 1) : ActionFeedback
    data class InsufficientDrops(val needed: Int) : ActionFeedback
    data class StageLocked(val requiredStage: GrowthStage) : ActionFeedback
    data class Refused(val reason: String, val isDead: Boolean = false) : ActionFeedback
}

data class GrowthMilestone(
    val droidId: Long,
    val droidName: String,
    val newStage: GrowthStage
)

data class NeglectTransitionEvent(
    val droidId: Long,
    val droidName: String,
    val newNeglectLevel: Int,
    val spawnedPoop: Boolean
)

data class WorldAdvanceResult(
    val growthMilestones: List<GrowthMilestone> = emptyList(),
    val neglectEvents: List<NeglectTransitionEvent> = emptyList()
)

class AquaRepository(private val dao: AquaDao) {

    val allDroids: Flow<List<AquaDroidEntity>> = dao.observeAllDroids()

    val activeDroid: Flow<AquaDroidEntity?> = dao.observeActiveDroid()

    val progress: Flow<PlayerProgressEntity> = dao.observeProgress().map { it ?: PlayerProgressEntity() }

    val ownedItemIds: Flow<Set<String>> = dao.observeOwnedItems().map { list -> list.map { it.itemId }.toSet() }

    val marinePets: Flow<List<MarinePetEntity>> = dao.observeMarinePets()

    suspend fun ensureSeeded() {
        val progressExisting = dao.getProgressOnce()
        val progress = progressExisting ?: PlayerProgressEntity().also { dao.upsertProgress(it) }
        val worldNow = progress.currentWorldTimeMs()

        val existingDroids = dao.getAllDroidsOnce()
        if (existingDroids.isEmpty()) {
            val initialStage = if (progress.hasCompletedStarterEgg) GrowthStage.CHILD else GrowthStage.EGG
            dao.insertDroid(
                AquaDroidEntity(
                    name = "Gotita Azul",
                    speciesType = AquaElementType.GOTITA.name,
                    level = 1,
                    xp = 15,
                    hunger = 84,
                    hydration = 88,
                    energy = 90,
                    happiness = 88,
                    boredom = 12,
                    cleanliness = 94,
                    hueShift = 0f,
                    growthStageName = initialStage.name,
                    bornAtWorldMs = worldNow,
                    stageUpdatedAtWorldMs = worldNow,
                    lastCaredAtWorldMs = worldNow,
                    isActive = true
                )
            )
        } else if (existingDroids.none { it.isActive }) {
            dao.switchActiveDroid(existingDroids.first().id)
        }
    }

    suspend fun syncGrowthStages(): List<GrowthMilestone> {
        val progress = dao.getProgressOnce() ?: return emptyList()
        val worldNow = progress.currentWorldTimeMs()
        val droids = dao.getAllDroidsOnce()
        val milestones = mutableListOf<GrowthMilestone>()
        var starterEggFinishedNow = false

        for (droid in droids) {
            if (droid.isDead) continue
            var currentStage = droid.growthStage
            var stageUpdatedAt = droid.stageUpdatedAtWorldMs
            var hatchedFromEgg = false
            var changed = false

            if (currentStage == GrowthStage.EGG) {
                val ageMs = worldNow - droid.bornAtWorldMs
                if (ageMs >= GrowthStage.EGG_DURATION_MS) {
                    currentStage = GrowthStage.BABY
                    stageUpdatedAt = droid.bornAtWorldMs + GrowthStage.EGG_DURATION_MS
                    hatchedFromEgg = true
                    changed = true
                    starterEggFinishedNow = true
                }
            }

            if (currentStage == GrowthStage.BABY) {
                val babyElapsed = worldNow - stageUpdatedAt
                if (babyElapsed >= GrowthStage.BABY_DURATION_MS) {
                    currentStage = GrowthStage.CHILD
                    stageUpdatedAt += GrowthStage.BABY_DURATION_MS
                    changed = true
                }
            }

            if (currentStage == GrowthStage.CHILD) {
                val childElapsed = worldNow - stageUpdatedAt
                if (childElapsed >= GrowthStage.CHILD_DURATION_MS) {
                    currentStage = GrowthStage.TEEN
                    stageUpdatedAt += GrowthStage.CHILD_DURATION_MS
                    changed = true
                }
            }

            if (currentStage == GrowthStage.TEEN) {
                val teenElapsed = worldNow - stageUpdatedAt
                if (teenElapsed >= GrowthStage.TEEN_DURATION_MS) {
                    currentStage = GrowthStage.ADULT
                    stageUpdatedAt += GrowthStage.TEEN_DURATION_MS
                    changed = true
                }
            }

            if (changed) {
                val nextGrade = when (currentStage) {
                    GrowthStage.TEEN -> maxOf(droid.schoolGrade, 7)
                    GrowthStage.ADULT -> maxOf(droid.schoolGrade, 10)
                    else -> droid.schoolGrade
                }
                val updated = droid.copy(
                    growthStageName = currentStage.name,
                    stageUpdatedAtWorldMs = stageUpdatedAt,
                    lastCaredAtWorldMs = if (hatchedFromEgg) stageUpdatedAt else droid.lastCaredAtWorldMs,
                    schoolGrade = nextGrade,
                    happiness = (droid.happiness + 18).coerceIn(0, 100),
                    boredom = (droid.boredom - 15).coerceIn(0, 100),
                    lastUpdatedAt = System.currentTimeMillis()
                )
                dao.updateDroid(updated)
                milestones.add(GrowthMilestone(updated.id, updated.name, currentStage))
            }
        }

        if (starterEggFinishedNow && !progress.hasCompletedStarterEgg) {
            dao.upsertProgress(progress.copy(hasCompletedStarterEgg = true, lastSavedAt = System.currentTimeMillis()))
        }

        return milestones
    }

    suspend fun evaluateNeglectTimelineAll(): List<NeglectTransitionEvent> {
        val progress = dao.getProgressOnce() ?: return emptyList()
        val worldNow = progress.currentWorldTimeMs()
        val droids = dao.getAllDroidsOnce()
        val events = mutableListOf<NeglectTransitionEvent>()

        for (droid in droids) {
            if (droid.growthStage == GrowthStage.EGG || droid.isDead) continue
            val elapsed = (worldNow - droid.lastCaredAtWorldMs).coerceAtLeast(0L)
            val prevLevel = droid.neglectLevel
            val prevPoops = droid.poopCount

            val updated = when {
                elapsed >= com.example.model.NeglectTimeline.DEATH_CONTAMINATION_MS -> {
                    droid.copy(
                        isDead = true,
                        diedAtWorldMs = worldNow,
                        neglectLevel = 4,
                        isNeglectedBadForm = true,
                        hunger = 0,
                        hydration = 0,
                        energy = 0,
                        happiness = 0,
                        cleanliness = 0,
                        boredom = 100,
                        poopCount = maxOf(droid.poopCount, 4),
                        isSleeping = false,
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                }
                elapsed >= com.example.model.NeglectTimeline.CONTAMINATED_BAD_MS -> {
                    val span = (com.example.model.NeglectTimeline.DEATH_CONTAMINATION_MS -
                        com.example.model.NeglectTimeline.CONTAMINATED_BAD_MS).toFloat()
                    val severity = ((elapsed - com.example.model.NeglectTimeline.CONTAMINATED_BAD_MS).toFloat() / span).coerceIn(0f, 1f)
                    val targetPoops = if (severity > 0.5f) 4 else 3
                    droid.copy(
                        neglectLevel = 3,
                        isNeglectedBadForm = true,
                        neglectCounter = maxOf(droid.neglectCounter, 6),
                        poopCount = maxOf(droid.poopCount, targetPoops).coerceAtMost(4),
                        cleanliness = minOf(droid.cleanliness, (18 - (severity * 15)).toInt().coerceIn(2, 18)),
                        happiness = minOf(droid.happiness, (22 - (severity * 18)).toInt().coerceIn(3, 22)),
                        hunger = minOf(droid.hunger, (24 - (severity * 18)).toInt().coerceIn(4, 24)),
                        hydration = minOf(droid.hydration, (24 - (severity * 18)).toInt().coerceIn(4, 24)),
                        boredom = maxOf(droid.boredom, (88 + (severity * 12)).toInt().coerceAtMost(100)),
                        equippedAccessoryId = null,
                        equippedElectronicId = null,
                        activeToyId = null,
                        isSleeping = false,
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                }
                elapsed >= com.example.model.NeglectTimeline.REBEL_DIRTY_MS -> {
                    val span = (com.example.model.NeglectTimeline.CONTAMINATED_BAD_MS -
                        com.example.model.NeglectTimeline.REBEL_DIRTY_MS).toFloat()
                    val dayFrac = ((elapsed - com.example.model.NeglectTimeline.REBEL_DIRTY_MS).toFloat() / span).coerceIn(0f, 1f)
                    droid.copy(
                        neglectLevel = 2,
                        neglectCounter = maxOf(droid.neglectCounter, 3),
                        poopCount = maxOf(droid.poopCount, if (dayFrac > 0.5f) 3 else 2).coerceAtMost(4),
                        cleanliness = minOf(droid.cleanliness, (38 - (dayFrac * 18)).toInt().coerceIn(16, 38)),
                        happiness = minOf(droid.happiness, (34 - (dayFrac * 12)).toInt().coerceIn(18, 34)),
                        boredom = maxOf(droid.boredom, (78 + (dayFrac * 14)).toInt().coerceAtMost(94)),
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                }
                elapsed >= com.example.model.NeglectTimeline.BORED_POOP_MS -> {
                    droid.copy(
                        neglectLevel = maxOf(droid.neglectLevel, 1),
                        poopCount = maxOf(droid.poopCount, 1).coerceAtMost(4),
                        boredom = maxOf(droid.boredom, 78),
                        cleanliness = minOf(droid.cleanliness, 68),
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                }
                else -> droid
            }

            if (updated != droid) {
                dao.updateDroid(updated)
                if (updated.neglectLevel > prevLevel || updated.poopCount > prevPoops) {
                    events.add(
                        NeglectTransitionEvent(
                            droidId = updated.id,
                            droidName = updated.name,
                            newNeglectLevel = updated.neglectLevel,
                            spawnedPoop = updated.poopCount > prevPoops
                        )
                    )
                }
            }
        }

        return events
    }

    suspend fun syncWorldAndNeglect(): WorldAdvanceResult {
        val milestones = syncGrowthStages()
        val neglectEvents = evaluateNeglectTimelineAll()
        return WorldAdvanceResult(growthMilestones = milestones, neglectEvents = neglectEvents)
    }

    suspend fun setCustomWorldTimeWithEvents(targetWorldMs: Long): WorldAdvanceResult {
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val prevWorldNow = progress.currentWorldTimeMs()
        val deltaMs = targetWorldMs - prevWorldNow
        val newOffset = targetWorldMs - System.currentTimeMillis()

        dao.upsertProgress(
            progress.copy(
                worldTimeOffsetMs = newOffset,
                lastSavedAt = System.currentTimeMillis()
            )
        )

        val milestones = syncGrowthStages()

        if (deltaMs > 10 * 60_000L) {
            val hoursPassed = (deltaMs / 3_600_000.0).coerceIn(0.2, 12.0)
            val droids = dao.getAllDroidsOnce()
            for (droid in droids) {
                if (droid.growthStage == GrowthStage.EGG || droid.isDead) continue
                val hungerDrop = (hoursPassed * 6).toInt()
                val hydrationDrop = if (droid.elementType == AquaElementType.GLACIAR) (hoursPassed * 2).toInt() else (hoursPassed * 5).toInt()
                val boredomGain = if (droid.equippedElectronicId != null) (hoursPassed * 2).toInt() else (hoursPassed * 7).toInt()
                val cleanDrop = (hoursPassed * 5).toInt()

                val nextHunger = (droid.hunger - hungerDrop).coerceIn(10, 100)
                val nextHydration = (droid.hydration - hydrationDrop).coerceIn(12, 100)
                val nextClean = (droid.cleanliness - cleanDrop).coerceIn(10, 100)
                val nextBoredom = (droid.boredom + boredomGain).coerceIn(0, 96)

                val badConditions = listOf(nextHunger < 28, nextHydration < 28, nextClean < 28, droid.happiness < 35).count { it }
                val nextNeglect = if (badConditions >= 2) (droid.neglectCounter + (hoursPassed / 2).toInt().coerceAtLeast(1)).coerceAtMost(8) else droid.neglectCounter
                val nextHappy = if (badConditions >= 2) (droid.happiness - (hoursPassed * 5).toInt()).coerceIn(10, 100) else droid.happiness

                // Electronics addiction climbs significantly faster during TEEN stage if left equipped!
                val elecItem = ShopCatalog.byId(droid.equippedElectronicId)
                val nextAddiction = if (elecItem != null) {
                    val teenMultiplier = if (droid.growthStage == GrowthStage.TEEN) 2.5 else 1.0
                    val gain = (hoursPassed * (elecItem.addictionRisk * 0.8) * teenMultiplier).toInt().coerceAtLeast(4)
                    (droid.techAddiction + gain).coerceIn(0, 100)
                } else {
                    (droid.techAddiction - (hoursPassed * 6).toInt()).coerceIn(0, 100)
                }

                dao.updateDroid(
                    droid.copy(
                        hunger = nextHunger,
                        hydration = nextHydration,
                        boredom = nextBoredom,
                        cleanliness = nextClean,
                        happiness = nextHappy,
                        neglectCounter = nextNeglect,
                        techAddiction = nextAddiction,
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                )
            }

            // Marine pets also experience gentle time passage
            val pets = dao.getMarinePetsOnce()
            for (pet in pets) {
                dao.updateMarinePet(
                    pet.copy(
                        hunger = (pet.hunger - (hoursPassed * 4).toInt()).coerceIn(18, 100),
                        hydration = (pet.hydration - (hoursPassed * 4).toInt()).coerceIn(20, 100),
                        cleanliness = (pet.cleanliness - (hoursPassed * 3).toInt()).coerceIn(20, 100),
                        boredom = (pet.boredom + (hoursPassed * 5).toInt()).coerceIn(0, 92),
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                )
            }
        }

        val neglectEvents = evaluateNeglectTimelineAll()
        return WorldAdvanceResult(growthMilestones = milestones, neglectEvents = neglectEvents)
    }

    suspend fun setCustomWorldTimeMs(targetWorldMs: Long): List<GrowthMilestone> {
        return setCustomWorldTimeWithEvents(targetWorldMs).growthMilestones
    }

    suspend fun tapWarmEgg(droidId: Long): List<GrowthMilestone> {
        val droid = dao.getDroidById(droidId) ?: return emptyList()
        if (droid.growthStage != GrowthStage.EGG) return emptyList()
        dao.updateDroid(
            droid.copy(
                bornAtWorldMs = droid.bornAtWorldMs - 25_000L,
                happiness = (droid.happiness + 2).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
        return syncGrowthStages()
    }

    suspend fun cleanPoop(droidId: Long): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.isDead) return ActionFeedback.Refused("DEAD", isDead = true)
        if (droid.poopCount <= 0) return ActionFeedback.Success("${droid.name} ✨")

        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val worldNow = progress.currentWorldTimeMs()
        val nextPoops = (droid.poopCount - 1).coerceAtLeast(0)
        val candidate = droid.copy(
            poopCount = nextPoops,
            cleanliness = (droid.cleanliness + 14).coerceIn(0, 100),
            happiness = (droid.happiness + 6).coerceIn(0, 100),
            boredom = (droid.boredom - 12).coerceIn(0, 100),
            neglectCounter = (droid.neglectCounter - 1).coerceAtLeast(0),
            lastUpdatedAt = System.currentTimeMillis()
        )
        val recovered = checkAndClearNeglect(candidate, worldNow)
        val updated = applyXpAndClamp(recovered, xpGain = 5)
        dao.updateDroid(updated.first)
        dao.upsertProgress(progress.copy(aquaDrops = progress.aquaDrops + 1, lastSavedAt = System.currentTimeMillis()))
        return ActionFeedback.Success("+1 AcuaGota ✨", leveledUp = updated.second, newLevel = updated.first.level)
    }

    suspend fun feedDroid(droidId: Long, food: AquaFoodItem): ActionFeedback {
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val worldNow = progress.currentWorldTimeMs()
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.isDead) return ActionFeedback.Refused("DEAD", isDead = true)
        if (droid.growthStage == GrowthStage.EGG) {
            return ActionFeedback.StageLocked(GrowthStage.BABY)
        }
        // Severely contaminated bad evolution rejects simple/basic foods!
        if ((droid.isNeglectedBadForm || droid.neglectLevel >= 3) &&
            (food.id == "algae_pearl" || food.id == "honey_drop")
        ) {
            return ActionFeedback.Refused("CONTAMINATED_FOOD")
        }
        if (progress.aquaDrops < food.cost) {
            return ActionFeedback.InsufficientDrops(food.cost)
        }

        val hungerBonus = if (droid.elementType == AquaElementType.CORAL) (food.hungerBoost * 1.2f).toInt() else food.hungerBoost
        val xpBonus = if (droid.elementType == AquaElementType.COSMOS) (food.xpGain * 1.25f).toInt() else food.xpGain

        val candidate = droid.copy(
            hunger = (droid.hunger + hungerBonus).coerceIn(0, 100),
            hydration = (droid.hydration + food.hydrationBoost).coerceIn(0, 100),
            happiness = (droid.happiness + food.happinessBoost).coerceIn(0, 100),
            boredom = (droid.boredom - 10).coerceIn(0, 100),
            energy = (droid.energy + food.energyBoost).coerceIn(0, 100),
            neglectCounter = (droid.neglectCounter - 1).coerceAtLeast(0),
            isSleeping = false,
            lastUpdatedAt = System.currentTimeMillis()
        )
        val recovered = checkAndClearNeglect(candidate, worldNow)
        val updated = applyXpAndClamp(recovered, xpGain = xpBonus)
        dao.updateDroid(updated.first)
        dao.upsertProgress(
            progress.copy(
                aquaDrops = (progress.aquaDrops - food.cost).coerceAtLeast(0),
                totalFeedings = progress.totalFeedings + 1,
                lastSavedAt = System.currentTimeMillis()
            )
        )
        return ActionFeedback.Success(
            message = "${droid.name} +${food.xpGain} XP",
            leveledUp = updated.second,
            newLevel = updated.first.level
        )
    }

    suspend fun spaWashDroid(droidId: Long): ActionFeedback {
        return bathroomCareAction(droidId, BathroomAction.RINSE)
    }

    suspend fun bathroomCareAction(droidId: Long, action: BathroomAction): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.isDead) return ActionFeedback.Refused("DEAD", isDead = true)
        if (droid.growthStage == GrowthStage.EGG) {
            return ActionFeedback.StageLocked(GrowthStage.BABY)
        }
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val worldNow = progress.currentWorldTimeMs()
        val (cleanDelta, hydDelta, happyDelta, xpBase, dropsGain) = when (action) {
            BathroomAction.SOAP -> listOf(24, 6, 12, 8, 1)
            BathroomAction.RINSE -> listOf(42, 34, 18, 14, 2)
            BathroomAction.BRUSH_TEETH -> listOf(26, 10, 16, 12, 2)
            BathroomAction.DRY -> listOf(16, 4, 14, 8, 1)
        }
        val xpGain = if (droid.elementType == AquaElementType.COSMOS) (xpBase * 1.25f).toInt() else xpBase

        val candidate = droid.copy(
            hydration = (droid.hydration + hydDelta).coerceIn(0, 100),
            cleanliness = (droid.cleanliness + cleanDelta).coerceIn(0, 100),
            happiness = (droid.happiness + happyDelta).coerceIn(0, 100),
            boredom = (droid.boredom - 12).coerceIn(0, 100),
            poopCount = if (action == BathroomAction.RINSE) 0 else droid.poopCount,
            neglectCounter = if (action == BathroomAction.RINSE || action == BathroomAction.BRUSH_TEETH) {
                (droid.neglectCounter - 2).coerceAtLeast(0)
            } else {
                (droid.neglectCounter - 1).coerceAtLeast(0)
            },
            isSleeping = false,
            lastUpdatedAt = System.currentTimeMillis()
        )
        val recovered = checkAndClearNeglect(candidate, worldNow)
        val updated = applyXpAndClamp(recovered, xpGain = xpGain)
        dao.updateDroid(updated.first)
        dao.upsertProgress(
            progress.copy(
                aquaDrops = progress.aquaDrops + dropsGain,
                lastSavedAt = System.currentTimeMillis()
            )
        )
        return ActionFeedback.Success(
            message = "+$dropsGain AcuaGotas · +$xpGain XP",
            leveledUp = updated.second,
            newLevel = updated.first.level
        )
    }

    suspend fun toggleSleepDroid(droidId: Long): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.isDead) return ActionFeedback.Refused("DEAD", isDead = true)
        if (droid.growthStage == GrowthStage.EGG) {
            return ActionFeedback.StageLocked(GrowthStage.BABY)
        }
        val nowSleeping = !droid.isSleeping
        val energyGain = if (nowSleeping) {
            if (droid.elementType == AquaElementType.SOLAR) 34 else 26
        } else 0
        val updated = applyXpAndClamp(
            droid.copy(
                isSleeping = nowSleeping,
                energy = (droid.energy + energyGain).coerceIn(0, 100),
                happiness = (droid.happiness + if (nowSleeping) 10 else 4).coerceIn(0, 100),
                techAddiction = if (nowSleeping && droid.equippedElectronicId == null) {
                    (droid.techAddiction - 10).coerceAtLeast(0)
                } else droid.techAddiction,
                lastUpdatedAt = System.currentTimeMillis()
            ),
            xpGain = if (nowSleeping) 10 else 2
        )
        dao.updateDroid(updated.first)
        return ActionFeedback.Success(
            message = if (nowSleeping) "Zzz... +$energyGain" else "${droid.name} ✨",
            leveledUp = updated.second,
            newLevel = updated.first.level
        )
    }

    suspend fun petDroid(droidId: Long): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.isDead) return ActionFeedback.Refused("DEAD", isDead = true)
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val worldNow = progress.currentWorldTimeMs()
        val hydrationBoost = if (droid.elementType == AquaElementType.GOTITA) 8 else 3
        val xpGain = if (droid.elementType == AquaElementType.COSMOS) 10 else 7
        val candidate = droid.copy(
            happiness = (droid.happiness + 12).coerceIn(0, 100),
            boredom = (droid.boredom - 14).coerceIn(0, 100),
            hydration = (droid.hydration + hydrationBoost).coerceIn(0, 100),
            neglectCounter = (droid.neglectCounter - 1).coerceAtLeast(0),
            isSleeping = false,
            lastUpdatedAt = System.currentTimeMillis()
        )
        val recovered = checkAndClearNeglect(candidate, worldNow)
        val updated = applyXpAndClamp(recovered, xpGain = xpGain)
        dao.updateDroid(updated.first)
        dao.upsertProgress(progress.copy(aquaDrops = progress.aquaDrops + 1, lastSavedAt = System.currentTimeMillis()))
        return ActionFeedback.Success(
            message = "+1 AcuaGota ♥",
            leveledUp = updated.second,
            newLevel = updated.first.level
        )
    }

    suspend fun buyShopItem(item: ShopItem, droidId: Long?): ActionFeedback {
        val droid = droidId?.let { dao.getDroidById(it) }
        if (droid != null && droid.growthStage.ordinal < item.minGrowthStage.ordinal) {
            return ActionFeedback.StageLocked(item.minGrowthStage)
        }

        val owned = dao.getOwnedItemsOnce().any { it.itemId == item.id }
        if (owned) {
            return ActionFeedback.Success(item.defaultName)
        }
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        if (progress.aquaDrops < item.cost) {
            return ActionFeedback.InsufficientDrops(item.cost)
        }
        dao.insertOwnedItem(OwnedItemEntity(itemId = item.id))
        dao.upsertProgress(
            progress.copy(
                aquaDrops = (progress.aquaDrops - item.cost).coerceAtLeast(0),
                lastSavedAt = System.currentTimeMillis()
            )
        )
        if (droidId != null) {
            toggleEquipOrUseItem(droidId, item)
        }
        return ActionFeedback.Success("${item.defaultName} ✓")
    }

    suspend fun toggleEquipOrUseItem(droidId: Long, item: ShopItem): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.isDead) return ActionFeedback.Refused("DEAD", isDead = true)
        if (droid.growthStage.ordinal < item.minGrowthStage.ordinal) {
            return ActionFeedback.StageLocked(item.minGrowthStage)
        }
        // Severely contaminated AquaDroid refuses equipping electronics, toys, clothing, or accessories until cleaned
        val isUnequipping = (item.id == droid.equippedClothingId ||
            item.id == droid.equippedAccessoryId ||
            item.id == droid.equippedDecorId ||
            item.id == droid.equippedElectronicId)
        if (!isUnequipping && (droid.isNeglectedBadForm || droid.neglectLevel >= 3) &&
            item.category != ShopCategory.DECOR
        ) {
            return ActionFeedback.Refused("CONTAMINATED_GEAR")
        }
        val updatedDroid = when (item.category) {
            ShopCategory.CLOTHING -> droid.copy(
                equippedClothingId = if (droid.equippedClothingId == item.id) null else item.id,
                happiness = (droid.happiness + 8).coerceIn(0, 100),
                boredom = (droid.boredom - 10).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
            ShopCategory.ACCESSORY -> droid.copy(
                equippedAccessoryId = if (droid.equippedAccessoryId == item.id) null else item.id,
                happiness = (droid.happiness + 8).coerceIn(0, 100),
                boredom = (droid.boredom - 10).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
            ShopCategory.DECOR -> droid.copy(
                equippedDecorId = if (droid.equippedDecorId == item.id) null else item.id,
                happiness = (droid.happiness + 7).coerceIn(0, 100),
                boredom = (droid.boredom - 8).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
            ShopCategory.ELECTRONICS -> {
                val removing = droid.equippedElectronicId == item.id
                if (removing) {
                    val grumpyWithdraw = if (droid.techAddiction >= 60) -6 else 0
                    droid.copy(
                        equippedElectronicId = null,
                        techAddiction = (droid.techAddiction - 12).coerceAtLeast(0),
                        happiness = (droid.happiness + grumpyWithdraw).coerceIn(10, 100),
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                } else {
                    val teenRisk = if (droid.growthStage == GrowthStage.TEEN) (item.addictionRisk * 1.5f).toInt() else item.addictionRisk
                    droid.copy(
                        equippedElectronicId = item.id,
                        happiness = (droid.happiness + item.happinessBoost).coerceIn(0, 100),
                        boredom = (droid.boredom - 26).coerceIn(0, 100),
                        techAddiction = (droid.techAddiction + teenRisk).coerceIn(0, 100),
                        isSleeping = false,
                        lastUpdatedAt = System.currentTimeMillis()
                    )
                }
            }
            ShopCategory.TOY -> {
                val res = applyXpAndClamp(
                    droid.copy(
                        activeToyId = if (droid.activeToyId == item.id) null else item.id,
                        happiness = (droid.happiness + item.happinessBoost).coerceIn(0, 100),
                        boredom = (droid.boredom - 26).coerceIn(0, 100),
                        techAddiction = (droid.techAddiction - 8).coerceAtLeast(0),
                        isSleeping = false,
                        lastUpdatedAt = System.currentTimeMillis()
                    ),
                    xpGain = 12
                )
                dao.updateDroid(res.first)
                return ActionFeedback.Success(
                    message = "${item.defaultName} +12 XP",
                    leveledUp = res.second,
                    newLevel = res.first.level
                )
            }
        }
        dao.updateDroid(updatedDroid)
        return ActionFeedback.Success("${item.defaultName} ✨")
    }

    suspend fun unequipElectronic(droidId: Long): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        val item = ShopCatalog.byId(droid.equippedElectronicId) ?: return ActionFeedback.Success("Sin electrónico")
        return toggleEquipOrUseItem(droidId, item)
    }

    // ============================================================
    // MARINE SCHOOL (Primaria -> Secundaria) & CPU FRIENDSHIPS
    // ============================================================

    suspend fun enrollInSchool(droidId: Long, isHighSchool: Boolean): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.growthStage == GrowthStage.EGG || droid.growthStage == GrowthStage.BABY) {
            return ActionFeedback.StageLocked(GrowthStage.CHILD)
        }
        val updated = if (isHighSchool) {
            droid.copy(
                isEnrolledElementary = true,
                isEnrolledHighSchool = true,
                schoolGrade = maxOf(droid.schoolGrade, 7),
                happiness = (droid.happiness + 12).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
        } else {
            droid.copy(
                isEnrolledElementary = true,
                schoolGrade = maxOf(droid.schoolGrade, 1),
                happiness = (droid.happiness + 10).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
        }
        dao.updateDroid(updated)
        return ActionFeedback.Success("${droid.name} 🎓")
    }

    suspend fun completeSchoolLesson(droidId: Long): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        if (droid.growthStage == GrowthStage.EGG || droid.growthStage == GrowthStage.BABY) {
            return ActionFeedback.StageLocked(GrowthStage.CHILD)
        }
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val nextPoints = droid.schoolStudyPoints + 1
        val maxGrade = if (droid.growthStage == GrowthStage.TEEN || droid.growthStage == GrowthStage.ADULT) 10 else 6
        val computedGrade = (1 + (nextPoints / 3)).coerceIn(droid.schoolGrade, maxGrade)
        val xpGain = if (droid.elementType == AquaElementType.COSMOS) 22 else 16
        val dropsGain = if (droid.growthStage == GrowthStage.TEEN || droid.growthStage == GrowthStage.ADULT) 8 else 5

        val res = applyXpAndClamp(
            droid.copy(
                schoolStudyPoints = nextPoints,
                schoolGrade = computedGrade,
                boredom = (droid.boredom - 18).coerceIn(0, 100),
                happiness = (droid.happiness + 10).coerceIn(0, 100),
                techAddiction = (droid.techAddiction - 6).coerceAtLeast(0),
                isSleeping = false,
                lastUpdatedAt = System.currentTimeMillis()
            ),
            xpGain = xpGain
        )
        dao.updateDroid(res.first)
        dao.upsertProgress(
            progress.copy(
                aquaDrops = progress.aquaDrops + dropsGain,
                lastSavedAt = System.currentTimeMillis()
            )
        )
        return ActionFeedback.Success(
            message = "+$dropsGain AcuaGotas · +$xpGain XP",
            leveledUp = res.second,
            newLevel = res.first.level
        )
    }

    suspend fun maybeTriggerRandomFriendRequest(
        droidId: Long,
        probabilityPercent: Int = 22
    ): CpuClassmate? {
        val droid = dao.getDroidById(droidId) ?: return null
        val isEligibleStage = droid.growthStage.ordinal >= GrowthStage.CHILD.ordinal
        val isEnrolled = droid.isEnrolledElementary || droid.isEnrolledHighSchool
        if (!isEligibleStage || !isEnrolled || droid.pendingFriendRequestId != null) return null

        val currentFriends = droid.friendIds().toSet()
        val available = SchoolCurriculumCatalog.classmatesForStage(droid.growthStage)
            .filter { !currentFriends.contains(it.id) }
        if (available.isEmpty()) return null

        if (Random.nextInt(100) >= probabilityPercent) return null

        val chosen = available.random()
        dao.updateDroid(droid.copy(pendingFriendRequestId = chosen.id, lastUpdatedAt = System.currentTimeMillis()))
        return chosen
    }

    suspend fun respondToFriendRequest(droidId: Long, accept: Boolean): CpuClassmate? {
        val droid = dao.getDroidById(droidId) ?: return null
        val reqId = droid.pendingFriendRequestId ?: return null
        val classmate = SchoolCurriculumCatalog.classmateById(reqId)
        val nextFriends = if (accept && classmate != null) {
            (droid.friendIds() + classmate.id).distinct().joinToString(",")
        } else {
            droid.friendIdsCsv
        }
        dao.updateDroid(
            droid.copy(
                friendIdsCsv = nextFriends,
                pendingFriendRequestId = null,
                happiness = (droid.happiness + if (accept) 18 else -2).coerceIn(0, 100),
                boredom = (droid.boredom - if (accept) 20 else 0).coerceIn(0, 100),
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
        return classmate
    }

    // ============================================================
    // MARINE PET SHOP (Paw Icon) & CARE
    // ============================================================

    suspend fun buyMarinePet(species: MarinePetSpecies, customName: String? = null): ActionFeedback {
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        if (progress.aquaDrops < species.cost) {
            return ActionFeedback.InsufficientDrops(species.cost)
        }
        val cleanName = customName?.trim()?.take(20)?.takeIf { it.isNotEmpty() } ?: species.defaultName
        dao.insertMarinePet(
            MarinePetEntity(
                speciesId = species.id,
                name = cleanName
            )
        )
        dao.upsertProgress(
            progress.copy(
                aquaDrops = (progress.aquaDrops - species.cost).coerceAtLeast(0),
                lastSavedAt = System.currentTimeMillis()
            )
        )
        return ActionFeedback.Success("$cleanName 🐾")
    }

    suspend fun careForMarinePet(petId: Long, action: PetCareAction): ActionFeedback {
        val pet = dao.getMarinePetById(petId) ?: return ActionFeedback.Success("Mascota no encontrada")
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()

        val updated = when (action) {
            PetCareAction.FEED -> pet.copy(
                hunger = (pet.hunger + 28).coerceIn(0, 100),
                happiness = (pet.happiness + 12).coerceIn(0, 100),
                isSleeping = false
            )
            PetCareAction.HYDRATE -> pet.copy(
                hydration = (pet.hydration + 32).coerceIn(0, 100),
                happiness = (pet.happiness + 8).coerceIn(0, 100)
            )
            PetCareAction.WASH -> pet.copy(
                cleanliness = (pet.cleanliness + 36).coerceIn(0, 100),
                hydration = (pet.hydration + 16).coerceIn(0, 100),
                happiness = (pet.happiness + 14).coerceIn(0, 100),
                boredom = (pet.boredom - 10).coerceIn(0, 100)
            )
            PetCareAction.PLAY -> pet.copy(
                boredom = (pet.boredom - 30).coerceIn(0, 100),
                happiness = (pet.happiness + 20).coerceIn(0, 100),
                energy = (pet.energy - 6).coerceIn(10, 100),
                isSleeping = false
            )
            PetCareAction.PAMPER -> pet.copy(
                happiness = (pet.happiness + 18).coerceIn(0, 100),
                boredom = (pet.boredom - 14).coerceIn(0, 100)
            )
            PetCareAction.NAP -> pet.copy(
                isSleeping = !pet.isSleeping,
                energy = (pet.energy + if (!pet.isSleeping) 28 else 4).coerceIn(0, 100)
            )
        }
        val nextXp = updated.xp + 12
        val leveledUp = nextXp >= 40 + (updated.level - 1) * 20
        val finalPet = if (leveledUp) {
            updated.copy(level = updated.level + 1, xp = nextXp - (40 + (updated.level - 1) * 20), lastUpdatedAt = System.currentTimeMillis())
        } else {
            updated.copy(xp = nextXp, lastUpdatedAt = System.currentTimeMillis())
        }
        dao.updateMarinePet(finalPet)
        dao.upsertProgress(progress.copy(aquaDrops = progress.aquaDrops + 2, lastSavedAt = System.currentTimeMillis()))
        return ActionFeedback.Success("${pet.name} +2 AcuaGotas", leveledUp = leveledUp, newLevel = finalPet.level)
    }

    // ============================================================
    // EVOLUTION, HATCHERY & MINIGAMES
    // ============================================================

    suspend fun evolveDroid(
        droidId: Long,
        targetType: AquaElementType,
        newHueShift: Float
    ): ActionFeedback {
        val droid = dao.getDroidById(droidId) ?: return ActionFeedback.Success("Mascota no encontrada")
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val cost = if (droid.elementType == targetType) 0 else targetType.evolutionCost
        if (progress.aquaDrops < cost) {
            return ActionFeedback.InsufficientDrops(cost)
        }
        val xpGain = if (droid.elementType != targetType) 35 else 5
        val updated = applyXpAndClamp(
            droid.copy(
                speciesType = targetType.name,
                hueShift = newHueShift,
                happiness = 100,
                boredom = (droid.boredom - 25).coerceIn(0, 100),
                hydration = min(100, droid.hydration + 20),
                isSleeping = false,
                lastUpdatedAt = System.currentTimeMillis()
            ),
            xpGain = xpGain
        )
        dao.updateDroid(updated.first)
        dao.upsertProgress(
            progress.copy(
                aquaDrops = (progress.aquaDrops - cost).coerceAtLeast(0),
                totalEvolutions = progress.totalEvolutions + if (droid.elementType != targetType) 1 else 0,
                lastSavedAt = System.currentTimeMillis()
            )
        )
        return ActionFeedback.Success(
            message = "${droid.name} -> ${targetType.displayName}",
            leveledUp = updated.second,
            newLevel = updated.first.level
        )
    }

    suspend fun renameDroid(droidId: Long, newName: String) {
        val clean = newName.trim().take(20)
        if (clean.isEmpty()) return
        val droid = dao.getDroidById(droidId) ?: return
        dao.updateDroid(droid.copy(name = clean, lastUpdatedAt = System.currentTimeMillis()))
    }

    suspend fun adoptCapsule(capsule: EggCapsule, customName: String? = null): ActionFeedback {
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        if (progress.aquaDrops < capsule.cost) {
            return ActionFeedback.InsufficientDrops(capsule.cost)
        }
        val worldNow = progress.currentWorldTimeMs()
        val finalName = customName?.trim()?.take(20)?.takeIf { it.isNotEmpty() } ?: capsule.defaultPetName
        val newId = dao.insertDroid(
            AquaDroidEntity(
                name = finalName,
                speciesType = capsule.speciesType.name,
                level = 1,
                xp = 10,
                hunger = 90,
                hydration = 95,
                energy = 92,
                happiness = 95,
                boredom = 5,
                cleanliness = 98,
                hueShift = 0f,
                growthStageName = GrowthStage.EGG.name,
                bornAtWorldMs = worldNow,
                stageUpdatedAtWorldMs = worldNow,
                isActive = false
            )
        )
        dao.switchActiveDroid(newId)
        dao.upsertProgress(
            progress.copy(
                aquaDrops = (progress.aquaDrops - capsule.cost).coerceAtLeast(0),
                lastSavedAt = System.currentTimeMillis()
            )
        )
        return ActionFeedback.Success("$finalName ✨")
    }

    suspend fun setActiveDroid(droidId: Long) {
        dao.switchActiveDroid(droidId)
    }

    suspend fun recordMiniGameReward(
        droidId: Long?,
        gameKey: String,
        score: Int,
        dropsEarned: Int,
        xpEarned: Int
    ): ActionFeedback {
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val updatedProgress = when (gameKey) {
            "bubble_catch" -> progress.copy(aquaDrops = progress.aquaDrops + dropsEarned, bubbleCatchBest = maxOf(progress.bubbleCatchBest, score))
            "current_dash" -> progress.copy(aquaDrops = progress.aquaDrops + dropsEarned, currentDashBest = maxOf(progress.currentDashBest, score))
            "eco_bounce" -> progress.copy(aquaDrops = progress.aquaDrops + dropsEarned, ecoBounceBest = maxOf(progress.ecoBounceBest, score))
            "coral_memory" -> progress.copy(aquaDrops = progress.aquaDrops + dropsEarned, coralMemoryBest = maxOf(progress.coralMemoryBest, score))
            "star_rain" -> progress.copy(aquaDrops = progress.aquaDrops + dropsEarned, starRainBest = maxOf(progress.starRainBest, score))
            else -> progress.copy(aquaDrops = progress.aquaDrops + dropsEarned, bubbleRhythmBest = maxOf(progress.bubbleRhythmBest, score))
        }.copy(lastSavedAt = System.currentTimeMillis())

        dao.upsertProgress(updatedProgress)

        var leveledUp = false
        var newLevel = 1
        if (droidId != null) {
            val droid = dao.getDroidById(droidId)
            if (droid != null && !droid.isDead) {
                val worldNow = progress.currentWorldTimeMs()
                val xpBonus = if (droid.elementType == AquaElementType.COSMOS) (xpEarned * 1.25f).toInt() else xpEarned
                val candidate = droid.copy(
                    happiness = (droid.happiness + 18).coerceIn(0, 100),
                    boredom = (droid.boredom - 30).coerceIn(0, 100),
                    energy = (droid.energy - 6).coerceIn(15, 100),
                    techAddiction = (droid.techAddiction - 10).coerceAtLeast(0),
                    isSleeping = false,
                    lastUpdatedAt = System.currentTimeMillis()
                )
                val res = applyXpAndClamp(checkAndClearNeglect(candidate, worldNow), xpGain = xpBonus)
                dao.updateDroid(res.first)
                leveledUp = res.second
                newLevel = res.first.level
            }
        }
        return ActionFeedback.Success(
            message = "+$dropsEarned AcuaGotas · +$xpEarned XP",
            leveledUp = leveledUp,
            newLevel = newLevel
        )
    }

    suspend fun gentleTickCare(droidId: Long): AquaDroidEntity? {
        val droid = dao.getDroidById(droidId) ?: return null
        if (droid.growthStage == GrowthStage.EGG || droid.isDead) return droid
        val hydrationDrain = if (droid.elementType == AquaElementType.GLACIAR) 0 else 1
        val nextEnergy = if (droid.isSleeping) {
            (droid.energy + 4).coerceIn(0, 100)
        } else {
            (droid.energy - 1).coerceIn(10, 100)
        }
        val elecItem = ShopCatalog.byId(droid.equippedElectronicId)
        val nextBoredom = when {
            droid.isSleeping -> droid.boredom
            elecItem != null -> (droid.boredom - 1).coerceIn(0, 100)
            else -> (droid.boredom + 2).coerceIn(0, 100)
        }
        val nextCleanliness = (droid.cleanliness - 1).coerceIn(8, 100)
        val nextHunger = (droid.hunger - 1).coerceIn(8, 100)
        val nextHydration = (droid.hydration - hydrationDrain).coerceIn(8, 100)

        val badNeeds = listOf(nextHunger < 25, nextHydration < 25, nextBoredom > 75, nextCleanliness < 25).count { it }
        val nextHappiness = if (badNeeds >= 1) (droid.happiness - 2).coerceIn(8, 100) else droid.happiness
        val nextNeglect = if (badNeeds >= 3) (droid.neglectCounter + 1).coerceAtMost(8) else droid.neglectCounter
        val badForm = droid.isNeglectedBadForm || nextNeglect >= 4 || (nextHunger < 20 && nextHydration < 20 && nextCleanliness < 20)

        // Electronics addiction increases on tick (2.5x faster in TEEN stage!)
        val nextAddiction = if (elecItem != null) {
            val step = if (droid.growthStage == GrowthStage.TEEN) 5 else 2
            (droid.techAddiction + step).coerceIn(0, 100)
        } else {
            (droid.techAddiction - 1).coerceAtLeast(0)
        }

        val updated = droid.copy(
            hunger = nextHunger,
            hydration = nextHydration,
            energy = nextEnergy,
            boredom = nextBoredom,
            cleanliness = nextCleanliness,
            happiness = nextHappiness,
            neglectCounter = nextNeglect,
            isNeglectedBadForm = badForm,
            techAddiction = nextAddiction,
            lastUpdatedAt = System.currentTimeMillis()
        )
        dao.updateDroid(updated)
        evaluateNeglectTimelineAll()

        // Gentle care tick on marine pets too
        val pets = dao.getMarinePetsOnce()
        pets.forEach { pet ->
            dao.updateMarinePet(
                pet.copy(
                    hunger = (pet.hunger - 1).coerceIn(12, 100),
                    hydration = (pet.hydration - 1).coerceIn(12, 100),
                    cleanliness = (pet.cleanliness - 1).coerceIn(12, 100),
                    boredom = (pet.boredom + 1).coerceIn(0, 100),
                    lastUpdatedAt = System.currentTimeMillis()
                )
            )
        }
        return dao.getDroidById(droid.id) ?: updated
    }

    suspend fun updateHomeTheme(theme: MarineHomeTheme) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(homeThemeId = theme.id, lastSavedAt = System.currentTimeMillis()))
    }

    suspend fun updateSettings(
        hapticsEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
        dynamicColorEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null,
        themeMode: ThemeMode? = null,
        language: AppLanguage? = null,
        ambientMusicEnabled: Boolean? = null
    ) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(
            current.copy(
                hapticsEnabled = hapticsEnabled ?: current.hapticsEnabled,
                soundEnabled = soundEnabled ?: current.soundEnabled,
                ambientMusicEnabled = ambientMusicEnabled ?: current.ambientMusicEnabled,
                dynamicColorEnabled = dynamicColorEnabled ?: current.dynamicColorEnabled,
                notificationsEnabled = notificationsEnabled ?: current.notificationsEnabled,
                themeModeName = themeMode?.name ?: current.themeModeName,
                languageCode = language?.code ?: current.languageCode,
                lastSavedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveProgressNow() {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.upsertProgress(current.copy(lastSavedAt = System.currentTimeMillis()))
    }

    suspend fun exportBackupJson(): String {
        val progress = dao.getProgressOnce() ?: PlayerProgressEntity()
        val droids = dao.getAllDroidsOnce()
        val owned = dao.getOwnedItemsOnce()
        val pets = dao.getMarinePetsOnce()

        val root = JSONObject()
        root.put("version", 5)
        root.put("exportedAt", System.currentTimeMillis())

        val progJson = JSONObject().apply {
            put("aquaDrops", progress.aquaDrops)
            put("bubbleCatchBest", progress.bubbleCatchBest)
            put("currentDashBest", progress.currentDashBest)
            put("ecoBounceBest", progress.ecoBounceBest)
            put("coralMemoryBest", progress.coralMemoryBest)
            put("starRainBest", progress.starRainBest)
            put("bubbleRhythmBest", progress.bubbleRhythmBest)
            put("totalEvolutions", progress.totalEvolutions)
            put("totalFeedings", progress.totalFeedings)
            put("hapticsEnabled", progress.hapticsEnabled)
            put("soundEnabled", progress.soundEnabled)
            put("ambientMusicEnabled", progress.ambientMusicEnabled)
            put("dynamicColorEnabled", progress.dynamicColorEnabled)
            put("notificationsEnabled", progress.notificationsEnabled)
            put("worldTimeOffsetMs", progress.worldTimeOffsetMs)
            put("hasCompletedStarterEgg", progress.hasCompletedStarterEgg)
            put("homeThemeId", progress.homeThemeId)
            put("themeModeName", progress.themeModeName)
            put("languageCode", progress.languageCode)
        }
        root.put("progress", progJson)

        val droidsArr = JSONArray()
        droids.forEach { d ->
            droidsArr.put(
                JSONObject().apply {
                    put("name", d.name)
                    put("speciesType", d.speciesType)
                    put("level", d.level)
                    put("xp", d.xp)
                    put("hunger", d.hunger)
                    put("hydration", d.hydration)
                    put("energy", d.energy)
                    put("happiness", d.happiness)
                    put("boredom", d.boredom)
                    put("cleanliness", d.cleanliness)
                    put("techAddiction", d.techAddiction)
                    put("neglectCounter", d.neglectCounter)
                    put("isNeglectedBadForm", d.isNeglectedBadForm)
                    put("lastCaredAtWorldMs", d.lastCaredAtWorldMs)
                    put("poopCount", d.poopCount)
                    put("neglectLevel", d.neglectLevel)
                    put("isDead", d.isDead)
                    put("diedAtWorldMs", d.diedAtWorldMs ?: -1L)
                    put("hueShift", d.hueShift.toDouble())
                    put("growthStageName", d.growthStageName)
                    put("bornAtWorldMs", d.bornAtWorldMs)
                    put("stageUpdatedAtWorldMs", d.stageUpdatedAtWorldMs)
                    put("equippedClothingId", d.equippedClothingId ?: "")
                    put("equippedAccessoryId", d.equippedAccessoryId ?: "")
                    put("equippedDecorId", d.equippedDecorId ?: "")
                    put("activeToyId", d.activeToyId ?: "")
                    put("equippedElectronicId", d.equippedElectronicId ?: "")
                    put("isEnrolledElementary", d.isEnrolledElementary)
                    put("isEnrolledHighSchool", d.isEnrolledHighSchool)
                    put("schoolGrade", d.schoolGrade)
                    put("schoolStudyPoints", d.schoolStudyPoints)
                    put("friendIdsCsv", d.friendIdsCsv)
                    put("isActive", d.isActive)
                    put("isSleeping", d.isSleeping)
                }
            )
        }
        root.put("droids", droidsArr)

        val ownedArr = JSONArray()
        owned.forEach { ownedArr.put(it.itemId) }
        root.put("ownedItems", ownedArr)

        val petsArr = JSONArray()
        pets.forEach { p ->
            petsArr.put(
                JSONObject().apply {
                    put("speciesId", p.speciesId)
                    put("name", p.name)
                    put("hunger", p.hunger)
                    put("hydration", p.hydration)
                    put("energy", p.energy)
                    put("happiness", p.happiness)
                    put("cleanliness", p.cleanliness)
                    put("boredom", p.boredom)
                    put("level", p.level)
                    put("xp", p.xp)
                }
            )
        }
        root.put("marinePets", petsArr)

        return root.toString()
    }

    suspend fun importBackupJson(rawJson: String): Boolean {
        return try {
            val root = JSONObject(rawJson.trim())
            val progJson = root.getJSONObject("progress")
            val droidsArr = root.getJSONArray("droids")
            if (droidsArr.length() == 0) return false

            dao.deleteAllDroids()
            dao.deleteAllOwnedItems()
            dao.deleteAllMarinePets()
            dao.deleteAllChats()

            val now = System.currentTimeMillis()
            dao.upsertProgress(
                PlayerProgressEntity(
                    id = 1,
                    aquaDrops = progJson.optInt("aquaDrops", 180),
                    bubbleCatchBest = progJson.optInt("bubbleCatchBest", 0),
                    currentDashBest = progJson.optInt("currentDashBest", 0),
                    ecoBounceBest = progJson.optInt("ecoBounceBest", 0),
                    coralMemoryBest = progJson.optInt("coralMemoryBest", 0),
                    starRainBest = progJson.optInt("starRainBest", 0),
                    bubbleRhythmBest = progJson.optInt("bubbleRhythmBest", 0),
                    totalEvolutions = progJson.optInt("totalEvolutions", 0),
                    totalFeedings = progJson.optInt("totalFeedings", 0),
                    hapticsEnabled = progJson.optBoolean("hapticsEnabled", true),
                    soundEnabled = progJson.optBoolean("soundEnabled", true),
                    ambientMusicEnabled = progJson.optBoolean("ambientMusicEnabled", true),
                    dynamicColorEnabled = progJson.optBoolean("dynamicColorEnabled", false),
                    notificationsEnabled = progJson.optBoolean("notificationsEnabled", true),
                    worldTimeOffsetMs = progJson.optLong("worldTimeOffsetMs", 0L),
                    hasCompletedStarterEgg = progJson.optBoolean("hasCompletedStarterEgg", true),
                    homeThemeId = progJson.optString("homeThemeId", MarineHomeTheme.CORAL_VILLA.id),
                    themeModeName = progJson.optString("themeModeName", ThemeMode.LIGHT_AERO.name),
                    languageCode = progJson.optString("languageCode", AppLanguage.ES.code),
                    lastSavedAt = now
                )
            )

            var hasActive = false
            for (i in 0 until droidsArr.length()) {
                val obj = droidsArr.getJSONObject(i)
                val active = obj.optBoolean("isActive", false) && !hasActive
                if (active) hasActive = true
                val diedRaw = obj.optLong("diedAtWorldMs", -1L)
                dao.insertDroid(
                    AquaDroidEntity(
                        name = obj.optString("name", "Gotita Azul"),
                        speciesType = obj.optString("speciesType", AquaElementType.GOTITA.name),
                        level = obj.optInt("level", 1),
                        xp = obj.optInt("xp", 0),
                        hunger = obj.optInt("hunger", 80),
                        hydration = obj.optInt("hydration", 85),
                        energy = obj.optInt("energy", 85),
                        happiness = obj.optInt("happiness", 85),
                        boredom = obj.optInt("boredom", 15),
                        cleanliness = obj.optInt("cleanliness", 92),
                        techAddiction = obj.optInt("techAddiction", 0),
                        neglectCounter = obj.optInt("neglectCounter", 0),
                        isNeglectedBadForm = obj.optBoolean("isNeglectedBadForm", false),
                        lastCaredAtWorldMs = obj.optLong("lastCaredAtWorldMs", now),
                        poopCount = obj.optInt("poopCount", 0),
                        neglectLevel = obj.optInt("neglectLevel", 0),
                        isDead = obj.optBoolean("isDead", false),
                        diedAtWorldMs = if (diedRaw > 0L) diedRaw else null,
                        hueShift = obj.optDouble("hueShift", 0.0).toFloat(),
                        growthStageName = GrowthStage.fromName(obj.optString("growthStageName", GrowthStage.CHILD.name)).name,
                        bornAtWorldMs = obj.optLong("bornAtWorldMs", now),
                        stageUpdatedAtWorldMs = obj.optLong("stageUpdatedAtWorldMs", now),
                        equippedClothingId = obj.optString("equippedClothingId").takeIf { it.isNotBlank() && ShopCatalog.byId(it) != null },
                        equippedAccessoryId = obj.optString("equippedAccessoryId").takeIf { it.isNotBlank() && ShopCatalog.byId(it) != null },
                        equippedDecorId = obj.optString("equippedDecorId").takeIf { it.isNotBlank() && ShopCatalog.byId(it) != null },
                        activeToyId = obj.optString("activeToyId").takeIf { it.isNotBlank() && ShopCatalog.byId(it) != null },
                        equippedElectronicId = obj.optString("equippedElectronicId").takeIf { it.isNotBlank() && ShopCatalog.byId(it) != null },
                        isEnrolledElementary = obj.optBoolean("isEnrolledElementary", false),
                        isEnrolledHighSchool = obj.optBoolean("isEnrolledHighSchool", false),
                        schoolGrade = obj.optInt("schoolGrade", 1),
                        schoolStudyPoints = obj.optInt("schoolStudyPoints", 0),
                        friendIdsCsv = obj.optString("friendIdsCsv", ""),
                        isActive = active,
                        isSleeping = obj.optBoolean("isSleeping", false)
                    )
                )
            }
            if (!hasActive) {
                val first = dao.getAllDroidsOnce().firstOrNull()
                if (first != null) dao.switchActiveDroid(first.id)
            }

            val ownedArr = root.optJSONArray("ownedItems")
            if (ownedArr != null) {
                for (i in 0 until ownedArr.length()) {
                    val itemId = ownedArr.optString(i)
                    if (ShopCatalog.byId(itemId) != null) {
                        dao.insertOwnedItem(OwnedItemEntity(itemId = itemId))
                    }
                }
            }

            val petsArr = root.optJSONArray("marinePets")
            if (petsArr != null) {
                for (i in 0 until petsArr.length()) {
                    val obj = petsArr.getJSONObject(i)
                    val spId = obj.optString("speciesId")
                    if (MarinePetCatalog.byId(spId) != null) {
                        dao.insertMarinePet(
                            MarinePetEntity(
                                speciesId = spId,
                                name = obj.optString("name", "Mascota"),
                                hunger = obj.optInt("hunger", 85),
                                hydration = obj.optInt("hydration", 85),
                                energy = obj.optInt("energy", 85),
                                happiness = obj.optInt("happiness", 85),
                                cleanliness = obj.optInt("cleanliness", 90),
                                boredom = obj.optInt("boredom", 15),
                                level = obj.optInt("level", 1),
                                xp = obj.optInt("xp", 0)
                            )
                        )
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun resetDemo() {
        dao.deleteAllDroids()
        dao.deleteAllOwnedItems()
        dao.deleteAllMarinePets()
        dao.deleteAllChats()
        dao.upsertProgress(PlayerProgressEntity(hasCompletedStarterEgg = false, worldTimeOffsetMs = 0L))
        ensureSeeded()
    }

    private fun checkAndClearNeglect(droid: AquaDroidEntity, worldNowMs: Long): AquaDroidEntity {
        if (droid.isDead) return droid
        val isCured = when {
            droid.isNeglectedBadForm || droid.neglectLevel >= 3 ->
                droid.poopCount == 0 && droid.cleanliness >= 72 && droid.hunger >= 55 && droid.hydration >= 55 && droid.happiness >= 50
            droid.neglectLevel == 2 ->
                droid.poopCount == 0 && droid.cleanliness >= 62 && droid.hunger >= 48
            else ->
                droid.poopCount == 0
        }
        return if (isCured) {
            droid.copy(
                isNeglectedBadForm = false,
                neglectCounter = 0,
                neglectLevel = 0,
                lastCaredAtWorldMs = worldNowMs
            )
        } else {
            droid
        }
    }

    private fun applyXpAndClamp(droid: AquaDroidEntity, xpGain: Int): Pair<AquaDroidEntity, Boolean> {
        var curLevel = droid.level
        var curXp = droid.xp + xpGain
        var leveledUp = false
        while (curXp >= (50 + (curLevel - 1) * 30)) {
            curXp -= (50 + (curLevel - 1) * 30)
            curLevel += 1
            leveledUp = true
        }
        return droid.copy(level = curLevel, xp = curXp) to leveledUp
    }
}
