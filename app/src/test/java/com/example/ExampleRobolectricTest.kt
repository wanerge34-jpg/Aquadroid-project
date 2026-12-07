package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActionFeedback
import com.example.data.AquaDatabase
import com.example.data.AquaRepository
import com.example.i18n.AppLanguage
import com.example.i18n.PetDialogueEngine
import com.example.model.AquaElementType
import com.example.model.AquaFoodCatalog
import com.example.model.BathroomAction
import com.example.model.DroidMood
import com.example.model.GrowthStage
import com.example.model.HatcheryCatalog
import com.example.model.MarineHomeTheme
import com.example.model.MarinePetCatalog
import com.example.model.NeglectTimeline
import com.example.model.PetCareAction
import com.example.model.SchoolCurriculumCatalog
import com.example.model.ShopCatalog
import com.example.model.ShopCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AquaDroids", appName)
    }

    @Test
    fun `shop catalog has 70+ items including 34 baby items electronics teen and adult exclusives`() {
        assertTrue(ShopCatalog.items.size >= 70)
        assertEquals(34, ShopCatalog.items.count { it.isBabyItem })
        assertEquals(ShopCatalog.items.size, ShopCatalog.items.map { it.id }.toSet().size)

        ShopCategory.entries.forEach { category ->
            val inCategory = ShopCatalog.items.filter { it.category == category }
            assertTrue(inCategory.isNotEmpty())
            if (category == ShopCategory.ELECTRONICS) {
                assertTrue(inCategory.all { it.minGrowthStage.ordinal >= GrowthStage.CHILD.ordinal && it.addictionRisk > 0 })
            } else {
                assertTrue(inCategory.any { it.isBabyItem })
            }
        }

        assertTrue(ShopCatalog.items.any { it.minGrowthStage == GrowthStage.TEEN })
        assertTrue(ShopCatalog.items.any { it.minGrowthStage == GrowthStage.ADULT })
    }

    @Test
    fun `school curriculum has 100+ elementary 300+ total topics and 14 cpu classmates`() {
        assertTrue(SchoolCurriculumCatalog.elementaryTopics.size >= 100)
        assertTrue(SchoolCurriculumCatalog.allTopics.size >= 300)
        assertEquals(14, SchoolCurriculumCatalog.cpuClassmates.size)
        assertEquals(
            SchoolCurriculumCatalog.elementaryTopics.size,
            SchoolCurriculumCatalog.topicsForStage(GrowthStage.CHILD).size
        )
        assertEquals(
            SchoolCurriculumCatalog.allTopics.size,
            SchoolCurriculumCatalog.topicsForStage(GrowthStage.TEEN).size
        )
    }

    @Test
    fun `every marine home theme maps to a distinct drawable image`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resIds = MarineHomeTheme.entries.map { it.backgroundResId }
        assertEquals(MarineHomeTheme.entries.size, resIds.toSet().size)
        resIds.forEach { resId ->
            assertNotNull(context.getDrawable(resId))
        }
    }

    @Test
    fun `five growth stages egg 5m baby 1h child 24h teen 48h adult and stage gating`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AquaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AquaRepository(db.aquaDao())
            repo.ensureSeeded()

            val egg = repo.activeDroid.first()!!
            assertEquals(GrowthStage.EGG, egg.growthStage)
            assertFalse(repo.progress.first().hasCompletedStarterEgg)
            assertNull(PetDialogueEngine.generateSpeechBubble(egg, AppLanguage.ES, 0))

            // Child+ item locked while EGG
            val childGear = ShopCatalog.items.first { it.id == "cloth_glacier_armor" }
            assertTrue(repo.buyShopItem(childGear, egg.id) is ActionFeedback.StageLocked)

            // Advance world calendar +5 min -> BABY bubble with antennae
            val babyMilestones = repo.setCustomWorldTimeMs(egg.bornAtWorldMs + GrowthStage.EGG_DURATION_MS + 1000L)
            assertTrue(babyMilestones.any { it.newStage == GrowthStage.BABY })
            val baby = repo.activeDroid.first()!!
            assertEquals(GrowthStage.BABY, baby.growthStage)
            assertTrue(repo.progress.first().hasCompletedStarterEgg)
            assertNotNull(PetDialogueEngine.generateSpeechBubble(baby, AppLanguage.ES, 0))

            // Baby item succeeds while BABY, Child+ item & School still locked!
            val babyBib = ShopCatalog.items.first { it.isBabyItem && it.category == ShopCategory.CLOTHING }
            assertTrue(repo.buyShopItem(babyBib, baby.id) is ActionFeedback.Success)
            assertTrue(repo.buyShopItem(childGear, baby.id) is ActionFeedback.StageLocked)
            assertTrue(repo.enrollInSchool(baby.id, isHighSchool = false) is ActionFeedback.StageLocked)

            // Advance calendar +1 hour -> CHILD (24h) unlocks Child+ gear & Elementary School
            val childMilestones = repo.setCustomWorldTimeMs(baby.stageUpdatedAtWorldMs + GrowthStage.BABY_DURATION_MS + 1000L)
            assertTrue(childMilestones.any { it.newStage == GrowthStage.CHILD })
            val child = repo.activeDroid.first()!!
            assertEquals(GrowthStage.CHILD, child.growthStage)
            assertTrue(repo.buyShopItem(childGear, child.id) is ActionFeedback.Success)
            assertFalse(PetDialogueEngine.generateSpeechBubble(child, AppLanguage.ES, 0).isNullOrBlank())

            // Advance calendar +24 hours -> TEEN (48h) promotes schoolGrade >= 7 & unlocks Teen items
            val teenGear = ShopCatalog.items.first { it.id == "teen_cloth_skate_hoodie" }
            assertTrue(repo.buyShopItem(teenGear, child.id) is ActionFeedback.StageLocked)
            val teenMilestones = repo.setCustomWorldTimeMs(child.stageUpdatedAtWorldMs + GrowthStage.CHILD_DURATION_MS + 1000L)
            assertTrue(teenMilestones.any { it.newStage == GrowthStage.TEEN })
            val teen = repo.activeDroid.first()!!
            assertEquals(GrowthStage.TEEN, teen.growthStage)
            assertTrue(teen.schoolGrade >= 7)
            assertTrue(repo.buyShopItem(teenGear, teen.id) is ActionFeedback.Success)

            // Advance calendar +48 hours -> ADULT stage unlocks Adult exclusives
            val adultMilestones = repo.setCustomWorldTimeMs(teen.stageUpdatedAtWorldMs + GrowthStage.TEEN_DURATION_MS + 1000L)
            assertTrue(adultMilestones.any { it.newStage == GrowthStage.ADULT })
            val adult = repo.activeDroid.first()!!
            assertEquals(GrowthStage.ADULT, adult.growthStage)
            val adultGear = ShopCatalog.items.first { it.id == "adult_acc_aurora_halo" }
            assertTrue(repo.buyShopItem(adultGear, adult.id) is ActionFeedback.Success)
        } finally {
            db.close()
        }
    }

    @Test
    fun `teen electronics addiction spikes fast and detoxes when unequipped`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AquaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AquaRepository(db.aquaDao())
            repo.ensureSeeded()
            val start = repo.activeDroid.first()!!
            repo.setCustomWorldTimeMs(
                start.bornAtWorldMs +
                    GrowthStage.EGG_DURATION_MS +
                    GrowthStage.BABY_DURATION_MS +
                    GrowthStage.CHILD_DURATION_MS + 5_000L
            )

            val teen = repo.activeDroid.first()!!
            assertEquals(GrowthStage.TEEN, teen.growthStage)

            val aquaSwitch = ShopCatalog.items.first { it.id == "elec_aquaswitch" }
            assertTrue(repo.buyShopItem(aquaSwitch, teen.id) is ActionFeedback.Success)
            val equippedTeen = repo.activeDroid.first()!!
            assertEquals(aquaSwitch.id, equippedTeen.equippedElectronicId)
            assertTrue(equippedTeen.techAddiction > 0)

            // Tick care increases addiction by 5 per tick in TEEN stage
            val beforeTick = equippedTeen.techAddiction
            repo.gentleTickCare(teen.id)
            val afterTick = repo.activeDroid.first()!!
            assertEquals((beforeTick + 5).coerceAtMost(100), afterTick.techAddiction)

            // Advance 6 hours -> addiction hits high threshold & triggers ADICTO mood
            repo.setCustomWorldTimeMs(
                start.bornAtWorldMs +
                    GrowthStage.EGG_DURATION_MS +
                    GrowthStage.BABY_DURATION_MS +
                    GrowthStage.CHILD_DURATION_MS +
                    6 * 3_600_000L
            )
            val addictedTeen = repo.activeDroid.first()!!
            assertTrue(addictedTeen.techAddiction >= 75)
            assertEquals(DroidMood.ADICTO, addictedTeen.mood)

            // Unequip detoxes addiction
            repo.unequipElectronic(teen.id)
            val detoxed = repo.activeDroid.first()!!
            assertNull(detoxed.equippedElectronicId)
            assertTrue(detoxed.techAddiction < addictedTeen.techAddiction)
        } finally {
            db.close()
        }
    }

    @Test
    fun `neglect triggers bad dirty form and bathroom plus feeding cures it`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AquaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AquaRepository(db.aquaDao())
            repo.ensureSeeded()
            val starter = repo.activeDroid.first()!!
            repo.setCustomWorldTimeMs(starter.bornAtWorldMs + GrowthStage.EGG_DURATION_MS + GrowthStage.BABY_DURATION_MS + 10_000L)

            val child = repo.activeDroid.first()!!
            // Force deep neglect directly via DAO to verify bathroom recovery thresholds
            db.aquaDao().updateDroid(
                child.copy(
                    hunger = 15,
                    hydration = 15,
                    cleanliness = 12,
                    happiness = 22,
                    neglectCounter = 6,
                    isNeglectedBadForm = true
                )
            )
            val neglected = repo.activeDroid.first()!!
            assertTrue(neglected.isNeglectedBadForm)
            assertEquals(DroidMood.GROSERO, neglected.mood)

            // Basic free algae_pearl is refused while severely contaminated; reef coral_fruit succeeds!
            val basicFood = AquaFoodCatalog.items.first { it.id == "algae_pearl" }
            val reefFruit = AquaFoodCatalog.items.first { it.id == "coral_fruit" }
            assertTrue(repo.feedDroid(neglected.id, basicFood) is ActionFeedback.Refused)

            // Wash in Bathroom + Feed real reef fruit & Pet -> clears dirty bad form
            repo.bathroomCareAction(neglected.id, BathroomAction.SOAP)
            repo.bathroomCareAction(neglected.id, BathroomAction.RINSE)
            repo.bathroomCareAction(neglected.id, BathroomAction.BRUSH_TEETH)
            assertTrue(repo.feedDroid(neglected.id, reefFruit) is ActionFeedback.Success)
            assertTrue(repo.feedDroid(neglected.id, reefFruit) is ActionFeedback.Success)
            repo.petDroid(neglected.id)

            val recovered = repo.activeDroid.first()!!
            assertFalse(recovered.isNeglectedBadForm)
            assertTrue(recovered.cleanliness >= 68)
        } finally {
            db.close()
        }
    }

    @Test
    fun `staged neglect 4h poop 1d rebel 5d contaminated refusal 20d death and restart`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AquaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AquaRepository(db.aquaDao())
            repo.ensureSeeded()
            val egg = repo.activeDroid.first()!!

            // Hatch & reach CHILD stage, then mark baseline cared time
            val childStart = egg.bornAtWorldMs + GrowthStage.EGG_DURATION_MS + GrowthStage.BABY_DURATION_MS + 10_000L
            repo.setCustomWorldTimeWithEvents(childStart)
            repo.petDroid(egg.id)
            val caredChild = repo.activeDroid.first()!!
            val t0 = caredChild.lastCaredAtWorldMs

            // 1. After 4 hours uncared -> bored (ABURRIDO), neglectLevel 1 & accidental floor poop
            val res4h = repo.setCustomWorldTimeWithEvents(t0 + NeglectTimeline.BORED_POOP_MS + 5_000L)
            assertTrue(res4h.neglectEvents.any { it.newNeglectLevel == 1 && it.spawnedPoop })
            val at4h = repo.activeDroid.first()!!
            assertEquals(1, at4h.neglectLevel)
            assertEquals(DroidMood.ABURRIDO, at4h.mood)
            assertTrue(at4h.poopCount >= 1)

            // Tapping floor poop cleans it!
            assertTrue(repo.cleanPoop(at4h.id) is ActionFeedback.Success)
            val cleaned = repo.activeDroid.first()!!
            assertEquals(0, cleaned.poopCount)
            assertEquals(0, cleaned.neglectLevel)

            // Reset baseline t1 after cleaning
            val t1 = cleaned.lastCaredAtWorldMs

            // 2. After 1 day uncared (through next 4 days) -> rebellious/rude + dirty skin
            val res1d = repo.setCustomWorldTimeWithEvents(t1 + NeglectTimeline.REBEL_DIRTY_MS + 60_000L)
            assertTrue(res1d.neglectEvents.any { it.newNeglectLevel == 2 })
            val at1d = repo.activeDroid.first()!!
            assertEquals(2, at1d.neglectLevel)
            assertTrue(at1d.skinDirtFactor(t1 + NeglectTimeline.REBEL_DIRTY_MS + 60_000L) >= 0.35f)
            assertEquals(DroidMood.GROSERO, at1d.mood)

            // 3. After 5 days uncared -> bad contaminated evolution, escalates over next 15 days, refuses gear & basic food
            val res5d = repo.setCustomWorldTimeWithEvents(t1 + NeglectTimeline.CONTAMINATED_BAD_MS + 60_000L)
            assertTrue(res5d.neglectEvents.any { it.newNeglectLevel == 3 })
            val at5d = repo.activeDroid.first()!!
            assertEquals(3, at5d.neglectLevel)
            assertTrue(at5d.isNeglectedBadForm)
            val sevEarly = at5d.contaminationSeverity(t1 + NeglectTimeline.CONTAMINATED_BAD_MS + 60_000L)
            val sevLater = at5d.contaminationSeverity(t1 + NeglectTimeline.CONTAMINATED_BAD_MS + 10L * 24 * 3_600_000L)
            assertTrue(sevLater > sevEarly)

            val algae = AquaFoodCatalog.items.first { it.id == "algae_pearl" }
            assertTrue(repo.feedDroid(at5d.id, algae) is ActionFeedback.Refused)
            val toy = ShopCatalog.items.first { it.category == ShopCategory.TOY && it.isBabyItem }
            assertTrue(repo.toggleEquipOrUseItem(at5d.id, toy) is ActionFeedback.Refused)

            // 4. After 20 days total uncared (5d + 15d) -> dies by contamination, cannot feed/pet, resetDemo revives
            val res20d = repo.setCustomWorldTimeWithEvents(t1 + NeglectTimeline.DEATH_CONTAMINATION_MS + 60_000L)
            assertTrue(res20d.neglectEvents.any { it.newNeglectLevel == 4 })
            val deadDroid = repo.activeDroid.first()!!
            assertTrue(deadDroid.isDead)
            assertEquals(4, deadDroid.neglectLevel)
            assertEquals(DroidMood.MUERTO, deadDroid.mood)
            assertTrue(repo.petDroid(deadDroid.id) is ActionFeedback.Refused)

            repo.resetDemo()
            val revived = repo.activeDroid.first()!!
            assertFalse(revived.isDead)
            assertEquals(0, revived.neglectLevel)
            assertEquals(0, revived.poopCount)
        } finally {
            db.close()
        }
    }

    @Test
    fun `school enrollment study friend acceptance marine pets and v4 backup roundtrip`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AquaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AquaRepository(db.aquaDao())
            repo.ensureSeeded()
            val starter = repo.activeDroid.first()!!
            repo.setCustomWorldTimeMs(starter.bornAtWorldMs + GrowthStage.EGG_DURATION_MS + GrowthStage.BABY_DURATION_MS + 60_000L)

            val childDroid = repo.activeDroid.first()!!
            assertEquals(GrowthStage.CHILD, childDroid.growthStage)

            // Enroll in Elementary & study
            assertTrue(repo.enrollInSchool(childDroid.id, isHighSchool = false) is ActionFeedback.Success)
            assertTrue(repo.completeSchoolLesson(childDroid.id) is ActionFeedback.Success)
            assertEquals(1, repo.activeDroid.first()!!.schoolStudyPoints)

            // Deterministic friend request & accept
            val friendReq = repo.maybeTriggerRandomFriendRequest(childDroid.id, probabilityPercent = 100)
            assertNotNull(friendReq)
            val accepted = repo.respondToFriendRequest(childDroid.id, accept = true)
            assertEquals(friendReq!!.id, accepted?.id)
            assertTrue(repo.activeDroid.first()!!.friendIds().contains(friendReq.id))

            // Buy Marine Pet via Paw shop & care for it
            val seahorse = MarinePetCatalog.species.first()
            assertTrue(repo.buyMarinePet(seahorse, "BurbujaHippo") is ActionFeedback.Success)
            val pet = repo.marinePets.first().single()
            assertEquals("BurbujaHippo", pet.name)
            assertTrue(repo.careForMarinePet(pet.id, PetCareAction.WASH) is ActionFeedback.Success)

            // Customize Marine Home theme + sound & ambient music settings
            repo.updateHomeTheme(MarineHomeTheme.ABYSS_LOUNGE)
            repo.updateSettings(
                soundEnabled = false,
                language = AppLanguage.EN,
                notificationsEnabled = true,
                ambientMusicEnabled = false
            )

            // Mini-games & Evolution
            repo.evolveDroid(childDroid.id, AquaElementType.COSMOS, 15f)
            repo.recordMiniGameReward(childDroid.id, "bubble_rhythm", 210, 20, 26)

            // Adopt capsule
            assertTrue(repo.adoptCapsule(HatcheryCatalog.capsules.first(), "BrisaTest") is ActionFeedback.Success)
            assertEquals(2, repo.allDroids.first().size)

            // Export v5 JSON backup -> reset -> import v5 JSON backup
            val backupJson = repo.exportBackupJson()
            repo.resetDemo()
            assertEquals(1, repo.allDroids.first().size)
            assertTrue(repo.marinePets.first().isEmpty())

            assertTrue(repo.importBackupJson(backupJson))
            assertEquals(2, repo.allDroids.first().size)
            assertEquals(1, repo.marinePets.first().size)
            assertEquals("BurbujaHippo", repo.marinePets.first().first().name)
            val restoredProg = repo.progress.first()
            assertEquals(AppLanguage.EN, restoredProg.language)
            assertFalse(restoredProg.soundEnabled)
            assertFalse(restoredProg.ambientMusicEnabled)
            assertEquals(MarineHomeTheme.ABYSS_LOUNGE.id, restoredProg.homeThemeId)
            assertEquals(210, restoredProg.bubbleRhythmBest)
            val restoredCosmo = repo.allDroids.first().first { it.name == "Gotita Azul" }
            assertTrue(restoredCosmo.friendIds().contains(friendReq.id))
            assertTrue(restoredCosmo.isEnrolledElementary)
        } finally {
            db.close()
        }
    }

    @Test
    fun `legacy v2 json backup skips egg stage`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AquaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AquaRepository(db.aquaDao())
            val legacyV2Json = """
                {
                  "version": 2,
                  "progress": {
                    "aquaDrops": 250,
                    "languageCode": "es"
                  },
                  "droids": [
                    {
                      "name": "VeteranDroid",
                      "speciesType": "CORAL",
                      "level": 3,
                      "isActive": true
                    }
                  ]
                }
            """.trimIndent()

            assertTrue(repo.importBackupJson(legacyV2Json))
            val droid = repo.activeDroid.first()!!
            assertEquals("VeteranDroid", droid.name)
            assertEquals(GrowthStage.CHILD, droid.growthStage)
            assertTrue(repo.progress.first().hasCompletedStarterEgg)
        } finally {
            db.close()
        }
    }
}
