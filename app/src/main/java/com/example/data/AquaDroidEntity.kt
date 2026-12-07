package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AquaElementType
import com.example.model.DroidMood
import com.example.model.DroidPersonality
import com.example.model.EvolutionStage
import com.example.model.GrowthStage
import com.example.model.NeglectTimeline

@Entity(tableName = "aquadroids")
data class AquaDroidEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val speciesType: String = AquaElementType.GOTITA.name,
    val level: Int = 1,
    val xp: Int = 0,
    val hunger: Int = 82,
    val hydration: Int = 86,
    val energy: Int = 88,
    val happiness: Int = 85,
    val boredom: Int = 15,
    val cleanliness: Int = 92,
    val techAddiction: Int = 0,
    val neglectCounter: Int = 0,
    val isNeglectedBadForm: Boolean = false,
    val lastCaredAtWorldMs: Long = System.currentTimeMillis(),
    val poopCount: Int = 0,
    val neglectLevel: Int = 0,
    val isDead: Boolean = false,
    val diedAtWorldMs: Long? = null,
    val hueShift: Float = 0f,
    val growthStageName: String = GrowthStage.EGG.name,
    val bornAtWorldMs: Long = System.currentTimeMillis(),
    val stageUpdatedAtWorldMs: Long = System.currentTimeMillis(),
    val equippedClothingId: String? = null,
    val equippedAccessoryId: String? = null,
    val equippedDecorId: String? = null,
    val activeToyId: String? = null,
    val equippedElectronicId: String? = null,
    val isEnrolledElementary: Boolean = false,
    val isEnrolledHighSchool: Boolean = false,
    val schoolGrade: Int = 1,
    val schoolStudyPoints: Int = 0,
    val friendIdsCsv: String = "",
    val pendingFriendRequestId: String? = null,
    val isActive: Boolean = false,
    val isSleeping: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis()
) {
    val elementType: AquaElementType
        get() = AquaElementType.fromName(speciesType)

    val stage: EvolutionStage
        get() = EvolutionStage.forLevel(level)

    val growthStage: GrowthStage
        get() = GrowthStage.fromName(growthStageName)

    val xpForNextLevel: Int
        get() = 50 + (level - 1) * 30

    val mood: DroidMood
        get() = when {
            isDead || neglectLevel >= 4 -> DroidMood.MUERTO
            isSleeping -> DroidMood.DORMIDO
            isNeglectedBadForm || neglectLevel >= 3 -> DroidMood.GROSERO
            neglectLevel == 2 -> if (happiness < 22) DroidMood.ENOJADO else DroidMood.GROSERO
            techAddiction >= 72 && equippedElectronicId != null -> DroidMood.ADICTO
            neglectLevel == 1 || boredom >= 70 -> DroidMood.ABURRIDO
            neglectCounter >= 3 || (happiness < 28 && hunger < 35) -> DroidMood.ENOJADO
            happiness < 36 || cleanliness < 28 -> DroidMood.TRISTE
            hunger < 34 -> DroidMood.HAMBRIENTO
            hydration < 34 -> DroidMood.SED
            happiness >= 90 && energy >= 70 && boredom <= 25 && cleanliness >= 70 -> DroidMood.RADIANTE
            happiness >= 75 -> DroidMood.EMOCIONADO
            else -> DroidMood.FELIZ
        }

    fun friendIds(): List<String> =
        friendIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun neglectElapsedMs(worldNowMs: Long): Long =
        if (growthStage == GrowthStage.EGG) 0L else (worldNowMs - lastCaredAtWorldMs).coerceAtLeast(0L)

    fun skinDirtFactor(worldNowMs: Long): Float {
        if (growthStage == GrowthStage.EGG) return 0f
        val elapsed = neglectElapsedMs(worldNowMs)
        return when {
            isDead || neglectLevel >= 3 -> 1f
            neglectLevel == 2 || elapsed >= NeglectTimeline.REBEL_DIRTY_MS -> {
                val frac = ((elapsed - NeglectTimeline.REBEL_DIRTY_MS).toFloat() /
                    (NeglectTimeline.CONTAMINATED_BAD_MS - NeglectTimeline.REBEL_DIRTY_MS).toFloat()).coerceIn(0f, 1f)
                0.35f + frac * 0.55f
            }
            cleanliness < 45 -> 0.25f
            else -> 0f
        }
    }

    fun contaminationSeverity(worldNowMs: Long): Float {
        if (isDead) return 1f
        if (!isNeglectedBadForm && neglectLevel < 3) return 0f
        val elapsed = neglectElapsedMs(worldNowMs)
        val span = (NeglectTimeline.DEATH_CONTAMINATION_MS - NeglectTimeline.CONTAMINATED_BAD_MS).toFloat()
        val frac = ((elapsed - NeglectTimeline.CONTAMINATED_BAD_MS).toFloat() / span).coerceIn(0f, 1f)
        return (0.28f + frac * 0.72f).coerceIn(0.28f, 1f)
    }

    fun derivedPersonality(): DroidPersonality = when {
        isNeglectedBadForm || neglectLevel >= 3 || mood == DroidMood.ENOJADO -> DroidPersonality.GRUNON
        neglectLevel == 2 -> DroidPersonality.REBELDE
        techAddiction >= 55 -> DroidPersonality.TECH_ADICTO
        growthStage == GrowthStage.TEEN && happiness < 55 -> DroidPersonality.REBELDE
        schoolStudyPoints >= 4 -> DroidPersonality.ESTUDIOSO
        boredom <= 25 && activeToyId != null -> DroidPersonality.JUGUETON
        else -> DroidPersonality.DULCE
    }

    fun remainingMsForNextGrowth(worldNowMs: Long): Long {
        return when (growthStage) {
            GrowthStage.EGG -> (GrowthStage.EGG_DURATION_MS - (worldNowMs - bornAtWorldMs)).coerceAtLeast(0L)
            GrowthStage.BABY -> (GrowthStage.BABY_DURATION_MS - (worldNowMs - stageUpdatedAtWorldMs)).coerceAtLeast(0L)
            GrowthStage.CHILD -> (GrowthStage.CHILD_DURATION_MS - (worldNowMs - stageUpdatedAtWorldMs)).coerceAtLeast(0L)
            GrowthStage.TEEN -> (GrowthStage.TEEN_DURATION_MS - (worldNowMs - stageUpdatedAtWorldMs)).coerceAtLeast(0L)
            GrowthStage.ADULT -> 0L
        }
    }

    fun growthProgressFraction(worldNowMs: Long): Float {
        return when (growthStage) {
            GrowthStage.EGG -> ((worldNowMs - bornAtWorldMs).toFloat() / GrowthStage.EGG_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            GrowthStage.BABY -> ((worldNowMs - stageUpdatedAtWorldMs).toFloat() / GrowthStage.BABY_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            GrowthStage.CHILD -> ((worldNowMs - stageUpdatedAtWorldMs).toFloat() / GrowthStage.CHILD_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            GrowthStage.TEEN -> ((worldNowMs - stageUpdatedAtWorldMs).toFloat() / GrowthStage.TEEN_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            GrowthStage.ADULT -> 1f
        }
    }
}
