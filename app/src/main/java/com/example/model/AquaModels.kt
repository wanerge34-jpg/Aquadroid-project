package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GrowthStage(
    val defaultTitle: String,
    val minElapsedMs: Long,
    val stageDurationMs: Long
) {
    EGG("Huevo Cristalino", 0L, 5 * 60 * 1000L), // 5 minutes
    BABY("Burbujita Bebé", 5 * 60 * 1000L, 60 * 60 * 1000L), // 1 hour
    CHILD("Niño Acuático", 65 * 60 * 1000L, 24 * 60 * 60 * 1000L), // 24 hours
    TEEN("Adolescente Aero", 25 * 60 * 60 * 1000L, 48 * 60 * 60 * 1000L), // 48 hours
    ADULT("Adulto Guardián", 73 * 60 * 60 * 1000L, Long.MAX_VALUE);

    companion object {
        const val EGG_DURATION_MS: Long = 5 * 60 * 1000L
        const val BABY_DURATION_MS: Long = 60 * 60 * 1000L
        const val CHILD_DURATION_MS: Long = 24 * 60 * 60 * 1000L
        const val TEEN_DURATION_MS: Long = 48 * 60 * 60 * 1000L

        fun fromName(raw: String): GrowthStage = when (raw) {
            "SUPREME" -> ADULT
            else -> entries.firstOrNull { it.name == raw } ?: CHILD
        }

        fun stageForAgeMs(elapsedSinceBirthMs: Long): GrowthStage = when {
            elapsedSinceBirthMs < EGG_DURATION_MS -> EGG
            elapsedSinceBirthMs < EGG_DURATION_MS + BABY_DURATION_MS -> BABY
            elapsedSinceBirthMs < EGG_DURATION_MS + BABY_DURATION_MS + CHILD_DURATION_MS -> CHILD
            elapsedSinceBirthMs < EGG_DURATION_MS + BABY_DURATION_MS + CHILD_DURATION_MS + TEEN_DURATION_MS -> TEEN
            else -> ADULT
        }
    }
}

enum class AquaElementType(
    val displayName: String,
    val badgeLabel: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val evolutionCost: Int,
    val passivePerk: String
) {
    GOTITA(
        displayName = "Gotita Pura",
        badgeLabel = "Acuático Base",
        description = "Cuerpo cristalino de agua viva. Equilibrado, juguetón y adaptable a cualquier flujo.",
        primaryColor = Color(0xFF00B4D8),
        secondaryColor = Color(0xFF90E0EF),
        glowColor = Color(0xFF48CAE4),
        evolutionCost = 0,
        passivePerk = "+10% Hidratación al acariciar"
    ),
    CORAL(
        displayName = "Arrecife Coral",
        badgeLabel = "Coralino",
        description = "Corona coralina y destellos nacarados. Adora los climas cálidos y las frutas marinas.",
        primaryColor = Color(0xFFFF6B8B),
        secondaryColor = Color(0xFFFFB3C6),
        glowColor = Color(0xFFFF8FAB),
        evolutionCost = 20,
        passivePerk = "+20% Saciedad al alimentarlo"
    ),
    ABISAL(
        displayName = "Luz Abisal",
        badgeLabel = "Bioluminiscente",
        description = "Antena luminosa de las profundidades con esporas neón que brillan en calma.",
        primaryColor = Color(0xFF0F4C81),
        secondaryColor = Color(0xFF2EC4B6),
        glowColor = Color(0xFF56F0D8),
        evolutionCost = 25,
        passivePerk = "Energía serena nocturna"
    ),
    AERO(
        displayName = "Brisa Aero",
        badgeLabel = "Celeste",
        description = "Aletas de nube translúcida y halo irisado estilo Frutiger Aero clásico.",
        primaryColor = Color(0xFF5EC8F2),
        secondaryColor = Color(0xFFE8FAFF),
        glowColor = Color(0xFF9BF6FF),
        evolutionCost = 20,
        passivePerk = "Flote extra en Flujo Aero"
    ),
    TORMENTA(
        displayName = "Volt Tormenta",
        badgeLabel = "Hidro-Volt",
        description = "Chispas turquesa y antenas relámpago llenas de energía cinética y reflejos rápidos.",
        primaryColor = Color(0xFF0096C7),
        secondaryColor = Color(0xFFFFD166),
        glowColor = Color(0xFF64DFDF),
        evolutionCost = 30,
        passivePerk = "+2 AcuaGotas en Atrapa Burbujas"
    ),
    GLACIAR(
        displayName = "Prisma Glaciar",
        badgeLabel = "Cristal Hielo",
        description = "Facetas de hielo puro que refractan la luz solar en destellos prismáticos.",
        primaryColor = Color(0xFF4CC9F0),
        secondaryColor = Color(0xFFDFF8FF),
        glowColor = Color(0xFFA9DEF9),
        evolutionCost = 30,
        passivePerk = "Hidratación dura el doble"
    ),
    SOLAR(
        displayName = "Loto Solar",
        badgeLabel = "Eco-Solar",
        description = "Brotes de loto esmeralda y núcleo cálido que transforma la luz en vitalidad.",
        primaryColor = Color(0xFF38B000),
        secondaryColor = Color(0xFF9EF01A),
        glowColor = Color(0xFFFFD166),
        evolutionCost = 25,
        passivePerk = "Siesta Zen recarga +30%"
    ),
    COSMOS(
        displayName = "Nebula Cosmos",
        badgeLabel = "Estelar",
        description = "Anillo orbital líquido y polvo estelar flotando en su vientre transparente.",
        primaryColor = Color(0xFF6C5CE7),
        secondaryColor = Color(0xFF48CAE4),
        glowColor = Color(0xFFA29BFE),
        evolutionCost = 40,
        passivePerk = "+25% XP en toda interacción"
    );

    companion object {
        fun fromName(raw: String): AquaElementType =
            entries.firstOrNull { it.name == raw } ?: GOTITA
    }
}

enum class EvolutionStage(val title: String, val minLevel: Int) {
    BROTE("Brote", 1),
    NUCLEO("Núcleo", 5),
    SUPREMO("Supremo", 10);

    companion object {
        fun forLevel(level: Int): EvolutionStage = when {
            level >= SUPREMO.minLevel -> SUPREMO
            level >= NUCLEO.minLevel -> NUCLEO
            else -> BROTE
        }
    }
}

enum class DroidMood(val label: String) {
    RADIANTE("Radiante"),
    FELIZ("Contento"),
    EMOCIONADO("¡Emocionado!"),
    HAMBRIENTO("Con hambre"),
    SED("Necesita agua"),
    ABURRIDO("Aburrido"),
    TRISTE("Triste"),
    ENOJADO("Enojado"),
    GROSERO("Grosero / Sucio"),
    ADICTO("Adicto a pantalla"),
    DORMIDO("Zen / Dormido"),
    MUERTO("Muerto por contaminación")
}

object NeglectTimeline {
    const val BORED_POOP_MS: Long = 4 * 60 * 60 * 1000L // 4 hours: gets bored + poops on floor
    const val REBEL_DIRTY_MS: Long = 24 * 60 * 60 * 1000L // 1 day: rebellious, rude, dirty skin
    const val CONTAMINATED_BAD_MS: Long = 5 * 24 * 60 * 60 * 1000L // 1 day + 4 days (Day 5): severely contaminated bad evolution
    const val DEATH_CONTAMINATION_MS: Long = 20 * 24 * 60 * 60 * 1000L // Day 5 + 15 days (Day 20): death by contamination
}

enum class DroidPersonality {
    DULCE,
    ESTUDIOSO,
    JUGUETON,
    TECH_ADICTO,
    REBELDE,
    GRUNON
}

enum class ThemeMode(val label: String) {
    LIGHT_AERO("Aero Día"),
    DARK_ABYSSAL("Abisal Noche"),
    SYSTEM("Sistema")
}

enum class AppTab {
    SANCTUARY,
    SHOP,
    EVOLUTION,
    GAMES,
    SCHOOL
}

enum class BathroomAction {
    SOAP,
    RINSE,
    BRUSH_TEETH,
    DRY
}

enum class PetCareAction {
    FEED,
    HYDRATE,
    WASH,
    PLAY,
    PAMPER,
    NAP
}

enum class MarineHomeTheme(
    val id: String,
    val defaultName: String,
    val wallTop: Color,
    val wallBottom: Color,
    val floorColor: Color,
    val accentColor: Color,
    @param:DrawableRes val backgroundResId: Int
) {
    CORAL_VILLA("CORAL_VILLA", "Villa Coral Aero", Color(0x28E5FAFF), Color(0x55BFF3FF), Color(0xFFD8F6FF), Color(0xFF00B4D8), R.drawable.img_marine_home_bg),
    AERO_ATRIUM("AERO_ATRIUM", "Atrio Cristalino", Color(0x24FFFFFF), Color(0x4D90E0EF), Color(0xFFEFFBFF), Color(0xFF48CAE4), R.drawable.img_home_aero_atrium),
    ABYSS_LOUNGE("ABYSS_LOUNGE", "Salón Abisal Neón", Color(0x38061E38), Color(0x5A0C325B), Color(0xFF103E6E), Color(0xFF2EC4B6), R.drawable.img_home_abyss_lounge),
    SOLAR_CABANA("SOLAR_CABANA", "Cabaña Eco-Solar", Color(0x26FFF5D6), Color(0x4AC8F7C5), Color(0xFFE7FDE2), Color(0xFF38B000), R.drawable.img_home_solar_cabana),
    COSMOS_DOME("COSMOS_DOME", "Domo Estelar", Color(0x331A1842), Color(0x55312A6E), Color(0xFF28245E), Color(0xFFA29BFE), R.drawable.img_home_cosmos_dome);

    companion object {
        fun fromId(id: String?): MarineHomeTheme =
            entries.firstOrNull { it.id == id } ?: CORAL_VILLA
    }
}

data class MarinePetSpecies(
    val id: String,
    val defaultName: String,
    val speciesLabel: String,
    val description: String,
    val cost: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color
)

object MarinePetCatalog {
    val species = listOf(
        MarinePetSpecies(
            id = "pet_seahorse",
            defaultName = "Hippo",
            speciesLabel = "Caballito Prisma",
            description = "Caballito de mar cristalino con aleta dorsal iridiscente.",
            cost = 25,
            primaryColor = Color(0xFFFFB703),
            secondaryColor = Color(0xFFFFEA9F),
            accentColor = Color(0xFF48CAE4)
        ),
        MarinePetSpecies(
            id = "pet_manta",
            defaultName = "Rayita",
            speciesLabel = "Mantarraya Aero",
            description = "Elegante mantarraya planeadora con patrones turquesa.",
            cost = 35,
            primaryColor = Color(0xFF00B4D8),
            secondaryColor = Color(0xFFE0FAFF),
            accentColor = Color(0xFF0077B6)
        ),
        MarinePetSpecies(
            id = "pet_octopus",
            defaultName = "Pulpi",
            speciesLabel = "Pulpito Nébula",
            description = "Pulpito de 6 tentáculos brillantes amante de los abrazos.",
            cost = 30,
            primaryColor = Color(0xFFFF6B8B),
            secondaryColor = Color(0xFFFFC2D1),
            accentColor = Color(0xFF7B61FF)
        ),
        MarinePetSpecies(
            id = "pet_turtle",
            defaultName = "Caparazón",
            speciesLabel = "Tortuga Cristal",
            description = "Tortuga marina con caparazón hexagonal de esmeralda viva.",
            cost = 40,
            primaryColor = Color(0xFF2EC4B6),
            secondaryColor = Color(0xFFB7E4C7),
            accentColor = Color(0xFF38B000)
        ),
        MarinePetSpecies(
            id = "pet_narwhal",
            defaultName = "Cuernito",
            speciesLabel = "Narval Solar",
            description = "Ballenita narval con cuerno espiral de cristal dorado.",
            cost = 50,
            primaryColor = Color(0xFF5EC8F2),
            secondaryColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFFFFD166)
        ),
        MarinePetSpecies(
            id = "pet_jelly_queen",
            defaultName = "Medusina",
            speciesLabel = "Medusa Emperatriz",
            description = "Medusa bioluminiscente con corona de luz y filamentos suaves.",
            cost = 55,
            primaryColor = Color(0xFF6C5CE7),
            secondaryColor = Color(0xFFA29BFE),
            accentColor = Color(0xFF56F0D8)
        )
    )

    fun byId(id: String?): MarinePetSpecies? = species.firstOrNull { it.id == id }
}

data class AquaFoodItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val cost: Int,
    val hungerBoost: Int,
    val hydrationBoost: Int,
    val happinessBoost: Int,
    val energyBoost: Int,
    val xpGain: Int,
    val orbColor: Color,
    val coreColor: Color
)

object AquaFoodCatalog {
    val items = listOf(
        AquaFoodItem(
            id = "algae_pearl",
            name = "Perla de Algas",
            subtitle = "Nutrición eco diaria (Gratis)",
            cost = 0,
            hungerBoost = 22,
            hydrationBoost = 8,
            happinessBoost = 8,
            energyBoost = 5,
            xpGain = 14,
            orbColor = Color(0xFF52B788),
            coreColor = Color(0xFFB7E4C7)
        ),
        AquaFoodItem(
            id = "honey_drop",
            name = "Gota Miel",
            subtitle = "Dulce burbuja energética",
            cost = 8,
            hungerBoost = 26,
            hydrationBoost = 12,
            happinessBoost = 20,
            energyBoost = 18,
            xpGain = 22,
            orbColor = Color(0xFFFFB703),
            coreColor = Color(0xFFFFEA9F)
        ),
        AquaFoodItem(
            id = "coral_fruit",
            name = "Fruta Coral",
            subtitle = "Crujiente del arrecife",
            cost = 12,
            hungerBoost = 38,
            hydrationBoost = 16,
            happinessBoost = 22,
            energyBoost = 10,
            xpGain = 30,
            orbColor = Color(0xFFFF6B8B),
            coreColor = Color(0xFFFFC2D1)
        ),
        AquaFoodItem(
            id = "aero_jelly",
            name = "Gelatina Aero",
            subtitle = "Refrescante y ultra hidratante",
            cost = 14,
            hungerBoost = 25,
            hydrationBoost = 40,
            happinessBoost = 24,
            energyBoost = 12,
            xpGain = 32,
            orbColor = Color(0xFF00B4D8),
            coreColor = Color(0xFFCAF0F8)
        ),
        AquaFoodItem(
            id = "abyssal_star",
            name = "Estrella Abisal",
            subtitle = "Destello de XP y felicidad",
            cost = 18,
            hungerBoost = 30,
            hydrationBoost = 25,
            happinessBoost = 35,
            energyBoost = 20,
            xpGain = 48,
            orbColor = Color(0xFF2EC4B6),
            coreColor = Color(0xFFA8FFF4)
        ),
        AquaFoodItem(
            id = "solar_nectar",
            name = "Néctar Solar",
            subtitle = "Festín completo de santuario",
            cost = 25,
            hungerBoost = 48,
            hydrationBoost = 42,
            happinessBoost = 40,
            energyBoost = 35,
            xpGain = 65,
            orbColor = Color(0xFF70E000),
            coreColor = Color(0xFFE9FF70)
        )
    )
}

data class EggCapsule(
    val id: String,
    val name: String,
    val subtitle: String,
    val defaultPetName: String,
    val speciesType: AquaElementType,
    val cost: Int,
    val shellColor: Color,
    val highlightColor: Color
)

object HatcheryCatalog {
    val capsules = listOf(
        EggCapsule(
            id = "cap_breeze",
            name = "Cápsula Brisa",
            subtitle = "Burbuja aérea ligera y juguetona",
            defaultPetName = "Nubecita",
            speciesType = AquaElementType.AERO,
            cost = 35,
            shellColor = Color(0xFF48CAE4),
            highlightColor = Color(0xFFE8FAFF)
        ),
        EggCapsule(
            id = "cap_reef",
            name = "Cápsula Arrecife",
            subtitle = "Núcleo rosado de coral vivo",
            defaultPetName = "Coralín",
            speciesType = AquaElementType.CORAL,
            cost = 40,
            shellColor = Color(0xFFFF6B8B),
            highlightColor = Color(0xFFFFDCE5)
        ),
        EggCapsule(
            id = "cap_lotus",
            name = "Cápsula Loto Eco",
            subtitle = "Brote solar de hojas brillantes",
            defaultPetName = "LotoBot",
            speciesType = AquaElementType.SOLAR,
            cost = 45,
            shellColor = Color(0xFF38B000),
            highlightColor = Color(0xFFD8FF9E)
        ),
        EggCapsule(
            id = "cap_abyss",
            name = "Cápsula Abismo",
            subtitle = "Bioluminiscencia profunda serena",
            defaultPetName = "Destello",
            speciesType = AquaElementType.ABISAL,
            cost = 55,
            shellColor = Color(0xFF0F4C81),
            highlightColor = Color(0xFF56F0D8)
        ),
        EggCapsule(
            id = "cap_cosmos",
            name = "Cápsula Prisma",
            subtitle = "Rara esfera cósmica iridiscente",
            defaultPetName = "Astral",
            speciesType = AquaElementType.COSMOS,
            cost = 75,
            shellColor = Color(0xFF6C5CE7),
            highlightColor = Color(0xFFA9DEF9)
        )
    )
}
