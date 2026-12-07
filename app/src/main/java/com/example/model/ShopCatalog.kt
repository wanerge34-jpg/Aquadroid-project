package com.example.model

import androidx.compose.ui.graphics.Color

enum class ShopCategory {
    CLOTHING,
    ACCESSORY,
    TOY,
    DECOR,
    ELECTRONICS
}

data class ShopItem(
    val id: String,
    val category: ShopCategory,
    val defaultName: String,
    val cost: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val happinessBoost: Int = 14,
    val minGrowthStage: GrowthStage = GrowthStage.BABY,
    val isBabyItem: Boolean = false,
    val addictionRisk: Int = 0
) {
    val isElectronic: Boolean get() = category == ShopCategory.ELECTRONICS
}

object ShopCatalog {
    val items = listOf(
        // ============================================================
        // 34 BABY ITEMS (BABY Stage+)
        // ============================================================

        // 9 Baby Clothing
        ShopItem("baby_cloth_bubble_bib", ShopCategory.CLOTHING, "Babero Burbuja", 8, Color(0xFF90E0EF), Color(0xFFFFFFFF), 15, GrowthStage.BABY, true),
        ShopItem("baby_cloth_cloud_diaper", ShopCategory.CLOTHING, "Pañal Nube", 6, Color(0xFFE0FAFF), Color(0xFF48CAE4), 14, GrowthStage.BABY, true),
        ShopItem("baby_cloth_star_pajama", ShopCategory.CLOTHING, "Pijama Estrellitas", 12, Color(0xFFA29BFE), Color(0xFFFFEA9F), 16, GrowthStage.BABY, true),
        ShopItem("baby_cloth_coral_romper", ShopCategory.CLOTHING, "Pelele Coralito", 14, Color(0xFFFF8FAB), Color(0xFFFFE5EC), 16, GrowthStage.BABY, true),
        ShopItem("baby_cloth_duck_poncho", ShopCategory.CLOTHING, "Poncho Patito", 15, Color(0xFFFFD166), Color(0xFFFFFFFF), 18, GrowthStage.BABY, true),
        ShopItem("baby_cloth_drop_bodysuit", ShopCategory.CLOTHING, "Body Gotita", 10, Color(0xFF4CC9F0), Color(0xFFCAF0F8), 15, GrowthStage.BABY, true),
        ShopItem("baby_cloth_mint_onesie", ShopCategory.CLOTHING, "Mameluco Menta", 12, Color(0xFF2EC4B6), Color(0xFFD8FFF7), 16, GrowthStage.BABY, true),
        ShopItem("baby_cloth_bear_hoodie", ShopCategory.CLOTHING, "Capucha Osito Mar", 16, Color(0xFF72EFDD), Color(0xFFFFFFFF), 18, GrowthStage.BABY, true),
        ShopItem("baby_cloth_foam_cape", ShopCategory.CLOTHING, "Capita Espuma", 14, Color(0xFFBDE0FE), Color(0xFFFFFFFF), 16, GrowthStage.BABY, true),

        // 9 Baby Accessories
        ShopItem("baby_acc_crystal_pacifier", ShopCategory.ACCESSORY, "Chupete Cristal", 8, Color(0xFF56E2FF), Color(0xFFFFFFFF), 18, GrowthStage.BABY, true),
        ShopItem("baby_acc_propeller_cap", ShopCategory.ACCESSORY, "Gorrito Hélice", 12, Color(0xFFFF6B8B), Color(0xFFFFD166), 18, GrowthStage.BABY, true),
        ShopItem("baby_acc_mini_antennae_bow", ShopCategory.ACCESSORY, "Lazo Antenitas", 9, Color(0xFFFF8FAB), Color(0xFFFFF0F5), 16, GrowthStage.BABY, true),
        ShopItem("baby_acc_bubble_bonnet", ShopCategory.ACCESSORY, "Gorrito Bebé", 10, Color(0xFF90E0EF), Color(0xFFFFFFFF), 15, GrowthStage.BABY, true),
        ShopItem("baby_acc_tiny_sunglasses", ShopCategory.ACCESSORY, "Gafitas Sol", 11, Color(0xFF00B4D8), Color(0xFFFFEA9F), 16, GrowthStage.BABY, true),
        ShopItem("baby_acc_milk_crown", ShopCategory.ACCESSORY, "Coronita Leche", 14, Color(0xFFFFF3B0), Color(0xFFFFFFFF), 18, GrowthStage.BABY, true),
        ShopItem("baby_acc_bell_collar", ShopCategory.ACCESSORY, "Cascabel Agua", 10, Color(0xFFFFB703), Color(0xFF9BF6FF), 17, GrowthStage.BABY, true),
        ShopItem("baby_acc_cloud_sleepmask", ShopCategory.ACCESSORY, "Antifaz Nube", 11, Color(0xFFA9DEF9), Color(0xFFFFFFFF), 15, GrowthStage.BABY, true),
        ShopItem("baby_acc_star_clip", ShopCategory.ACCESSORY, "Broche Estrellita", 9, Color(0xFFFFD166), Color(0xFF48CAE4), 16, GrowthStage.BABY, true),

        // 9 Baby Toys
        ShopItem("baby_toy_coral_rattle", ShopCategory.TOY, "Sonajero Coral", 8, Color(0xFFFF6B8B), Color(0xFFFFEA9F), 24, GrowthStage.BABY, true),
        ShopItem("baby_toy_bubble_mobile", ShopCategory.TOY, "Móvil Burbujas", 14, Color(0xFF48CAE4), Color(0xFFA29BFE), 25, GrowthStage.BABY, true),
        ShopItem("baby_toy_star_teether", ShopCategory.TOY, "Mordedor Estrella", 9, Color(0xFFFFD166), Color(0xFF9BF6FF), 22, GrowthStage.BABY, true),
        ShopItem("baby_toy_water_blocks", ShopCategory.TOY, "Cubos de Agua", 12, Color(0xFF00B4D8), Color(0xFF70E000), 23, GrowthStage.BABY, true),
        ShopItem("baby_toy_octo_plush", ShopCategory.TOY, "Peluche Pulpito", 16, Color(0xFFFF8FAB), Color(0xFFCAF0F8), 26, GrowthStage.BABY, true),
        ShopItem("baby_toy_foam_train", ShopCategory.TOY, "Tren Espuma", 15, Color(0xFF2EC4B6), Color(0xFFFFB703), 24, GrowthStage.BABY, true),
        ShopItem("baby_toy_rainbow_bottle", ShopCategory.TOY, "Biberón Arcoíris", 10, Color(0xFF9BF6FF), Color(0xFFFFC2D1), 22, GrowthStage.BABY, true),
        ShopItem("baby_toy_drop_drum", ShopCategory.TOY, "Tambor Gotita", 13, Color(0xFF7B61FF), Color(0xFFFFEA9F), 24, GrowthStage.BABY, true),
        ShopItem("baby_toy_windup_fish", ShopCategory.TOY, "Pececito Cuerda", 14, Color(0xFFFF9F1C), Color(0xFFCBF3F0), 25, GrowthStage.BABY, true),

        // 7 Baby Nursery / Habitat Decor
        ShopItem("baby_decor_bubble_crib", ShopCategory.DECOR, "Cuna Burbuja", 18, Color(0xFF90E0EF), Color(0xFFFFFFFF), 18, GrowthStage.BABY, true),
        ShopItem("baby_decor_star_mobile", ShopCategory.DECOR, "Carrusel Estelar", 16, Color(0xFFFFD166), Color(0xFFA29BFE), 17, GrowthStage.BABY, true),
        ShopItem("baby_decor_cloud_mat", ShopCategory.DECOR, "Alfombra Nube", 12, Color(0xFFE0FAFF), Color(0xFF72EFDD), 15, GrowthStage.BABY, true),
        ShopItem("baby_decor_moon_nightlight", ShopCategory.DECOR, "Lámpara Luna Bebé", 15, Color(0xFFFFEA9F), Color(0xFF6C5CE7), 16, GrowthStage.BABY, true),
        ShopItem("baby_decor_mini_pool", ShopCategory.DECOR, "Piscinita Bebé", 20, Color(0xFF00B4D8), Color(0xFFFFB3C6), 18, GrowthStage.BABY, true),
        ShopItem("baby_decor_coral_arch", ShopCategory.DECOR, "Arco Coralito", 14, Color(0xFFFF8FAB), Color(0xFF9BF6FF), 16, GrowthStage.BABY, true),
        ShopItem("baby_decor_rainbow_blanket", ShopCategory.DECOR, "Mantita Arcoíris", 13, Color(0xFF70E000), Color(0xFFFFD166), 16, GrowthStage.BABY, true),

        // ============================================================
        // CHILD & MULTI-STAGE BASICS (24 Items)
        // ============================================================
        ShopItem("cloth_aqua_jacket", ShopCategory.CLOTHING, "Chaqueta Aqua", 25, Color(0xFF00B4D8), Color(0xFFE0FAFF), 14, GrowthStage.CHILD),
        ShopItem("cloth_coral_poncho", ShopCategory.CLOTHING, "Poncho Coral", 30, Color(0xFFFF6B8B), Color(0xFFFFD6E0), 14, GrowthStage.BABY),
        ShopItem("cloth_star_cape", ShopCategory.CLOTHING, "Capa Estelar", 45, Color(0xFF6C5CE7), Color(0xFFA29BFE), 18, GrowthStage.CHILD),
        ShopItem("cloth_retro_diver", ShopCategory.CLOTHING, "Traje Buzo Aero", 35, Color(0xFFFFB703), Color(0xFF0077B6), 16, GrowthStage.CHILD),
        ShopItem("cloth_cloud_sweater", ShopCategory.CLOTHING, "Suéter Nube", 28, Color(0xFF90E0EF), Color(0xFFFFFFFF), 14, GrowthStage.BABY),
        ShopItem("cloth_glacier_armor", ShopCategory.CLOTHING, "Armadura Glaciar", 55, Color(0xFF4CC9F0), Color(0xFFDFF8FF), 20, GrowthStage.CHILD),

        ShopItem("acc_frutiger_shades", ShopCategory.ACCESSORY, "Gafas Frutiger", 20, Color(0xFF0096C7), Color(0xFFCAF0F8), 15, GrowthStage.CHILD),
        ShopItem("acc_royal_crown", ShopCategory.ACCESSORY, "Corona Real", 50, Color(0xFFFFB703), Color(0xFFFFEA9F), 18, GrowthStage.CHILD),
        ShopItem("acc_neon_phones", ShopCategory.ACCESSORY, "Audífonos Neón", 32, Color(0xFF2EC4B6), Color(0xFFA8FFF4), 16, GrowthStage.CHILD),
        ShopItem("acc_bubble_bow", ShopCategory.ACCESSORY, "Lazo Burbuja", 18, Color(0xFFFF8FAB), Color(0xFFFFE5EC), 14, GrowthStage.BABY),
        ShopItem("acc_prism_monocle", ShopCategory.ACCESSORY, "Monóculo Prisma", 38, Color(0xFF70E000), Color(0xFFE9FF70), 16, GrowthStage.CHILD),
        ShopItem("acc_cyber_visor", ShopCategory.ACCESSORY, "Visor Cyber", 42, Color(0xFF56E2FF), Color(0xFF0B223C), 18, GrowthStage.CHILD),

        ShopItem("toy_beach_ball", ShopCategory.TOY, "Pelota Playa", 15, Color(0xFFFF6B8B), Color(0xFFFFD166), 18, GrowthStage.BABY),
        ShopItem("toy_rubber_duck", ShopCategory.TOY, "Patito Hule", 22, Color(0xFFFFD166), Color(0xFFFF8C00), 20, GrowthStage.BABY),
        ShopItem("toy_bubble_wand", ShopCategory.TOY, "Varita Burbujas", 24, Color(0xFF48CAE4), Color(0xFFFFFFFF), 22, GrowthStage.BABY),
        ShopItem("toy_sea_ocarina", ShopCategory.TOY, "Ocarina Marina", 34, Color(0xFF2EC4B6), Color(0xFFD8FFF7), 24, GrowthStage.CHILD),
        ShopItem("toy_crystal_yoyo", ShopCategory.TOY, "Yo-Yo Cristal", 28, Color(0xFF7B61FF), Color(0xFFCAF0F8), 22, GrowthStage.CHILD),
        ShopItem("toy_fish_drone", ShopCategory.TOY, "Dron Pez", 48, Color(0xFF00B4D8), Color(0xFF70E000), 28, GrowthStage.CHILD),

        ShopItem("decor_jelly_lamp", ShopCategory.DECOR, "Lámpara Medusa", 36, Color(0xFFFF8FAB), Color(0xFF9BF6FF), 15, GrowthStage.BABY),
        ShopItem("decor_lotus_bloom", ShopCategory.DECOR, "Flor de Loto", 26, Color(0xFF38B000), Color(0xFFFFC2D1), 14, GrowthStage.BABY),
        ShopItem("decor_aero_rainbow", ShopCategory.DECOR, "Arcoíris Aero", 52, Color(0xFF48CAE4), Color(0xFFFFD166), 18, GrowthStage.CHILD),
        ShopItem("decor_treasure_chest", ShopCategory.DECOR, "Cofre Marino", 40, Color(0xFFFFB703), Color(0xFF9E5A14), 16, GrowthStage.CHILD),
        ShopItem("decor_disco_orb", ShopCategory.DECOR, "Esfera Disco Agua", 46, Color(0xFF56E2FF), Color(0xFFA29BFE), 18, GrowthStage.CHILD),
        ShopItem("decor_aurora_crystal", ShopCategory.DECOR, "Cristal Aurora", 60, Color(0xFF2EC4B6), Color(0xFFE0FAFF), 20, GrowthStage.CHILD),

        // ============================================================
        // FAMOUS ELECTRONICS (Addiction Risk — Higher for TEEN!)
        // ============================================================
        ShopItem("elec_aquaboy", ShopCategory.ELECTRONICS, "Consola AquaBoy", 28, Color(0xFF7B61FF), Color(0xFFCAF0F8), 22, GrowthStage.CHILD, addictionRisk = 12),
        ShopItem("elec_bubble_mp3", ShopCategory.ELECTRONICS, "Reproductor iBurbujas", 24, Color(0xFF48CAE4), Color(0xFFFFFFFF), 18, GrowthStage.CHILD, addictionRisk = 10),
        ShopItem("elec_aeropad", ShopCategory.ELECTRONICS, "Tablet AeroPad Pro", 38, Color(0xFF00B4D8), Color(0xFFE0FAFF), 24, GrowthStage.CHILD, addictionRisk = 14),
        ShopItem("elec_aquaswitch", ShopCategory.ELECTRONICS, "Nintenda AquaSwitch", 48, Color(0xFFFF4D6D), Color(0xFF00B4D8), 28, GrowthStage.TEEN, addictionRisk = 22),
        ShopItem("elec_pearpod_phone", ShopCategory.ELECTRONICS, "Smartphone PearPhone 16", 54, Color(0xFF2EC4B6), Color(0xFFFFFFFF), 26, GrowthStage.TEEN, addictionRisk = 25),
        ShopItem("elec_oceania_ps5", ShopCategory.ELECTRONICS, "PlayOcean Station 5", 68, Color(0xFFFFFFFF), Color(0xFF0077B6), 30, GrowthStage.TEEN, addictionRisk = 28),
        ShopItem("elec_vr_abyss", ShopCategory.ELECTRONICS, "Visor VR Abisal", 62, Color(0xFF6C5CE7), Color(0xFF56F0D8), 28, GrowthStage.TEEN, addictionRisk = 24),
        ShopItem("elec_prisma_pc", ShopCategory.ELECTRONICS, "PC Gamer Prisma RGB", 82, Color(0xFF0F4C81), Color(0xFF70E000), 32, GrowthStage.ADULT, addictionRisk = 20),

        // ============================================================
        // TEEN & ADULT STAGE EXCLUSIVE GEAR
        // ============================================================
        ShopItem("teen_cloth_skate_hoodie", ShopCategory.CLOTHING, "Sudadera Skate Ola", 44, Color(0xFFFF6B8B), Color(0xFF0B223C), 20, GrowthStage.TEEN),
        ShopItem("teen_cloth_varsity_jacket", ShopCategory.CLOTHING, "Chaqueta Secundaria", 48, Color(0xFF0077B6), Color(0xFFFFD166), 20, GrowthStage.TEEN),
        ShopItem("teen_acc_retro_beanie", ShopCategory.ACCESSORY, "Gorro Urbano Neón", 34, Color(0xFF70E000), Color(0xFF0B223C), 18, GrowthStage.TEEN),
        ShopItem("teen_toy_hydro_skate", ShopCategory.TOY, "Hidro-Patineta", 52, Color(0xFF00B4D8), Color(0xFFFF6B8B), 28, GrowthStage.TEEN),
        ShopItem("teen_decor_synth_desk", ShopCategory.DECOR, "Escritorio Gamer Marino", 58, Color(0xFF6C5CE7), Color(0xFF56E2FF), 22, GrowthStage.TEEN),

        ShopItem("adult_cloth_sovereign_coat", ShopCategory.CLOTHING, "Abrigo Soberano Aero", 72, Color(0xFF0F4C81), Color(0xFFFFD166), 24, GrowthStage.ADULT),
        ShopItem("adult_acc_aurora_halo", ShopCategory.ACCESSORY, "Halo Aurora Real", 68, Color(0xFF56F0D8), Color(0xFFFFFFFF), 24, GrowthStage.ADULT),
        ShopItem("adult_decor_palace_fountain", ShopCategory.DECOR, "Fuente Palacio Cristal", 85, Color(0xFF4CC9F0), Color(0xFFFFEA9F), 26, GrowthStage.ADULT)
    )

    fun byId(id: String?): ShopItem? = items.firstOrNull { it.id == id }
}
