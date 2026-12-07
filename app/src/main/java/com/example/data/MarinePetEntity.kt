package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.MarinePetCatalog
import com.example.model.MarinePetSpecies

@Entity(tableName = "marine_pets")
data class MarinePetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val speciesId: String,
    val name: String,
    val hunger: Int = 86,
    val hydration: Int = 90,
    val energy: Int = 88,
    val happiness: Int = 88,
    val cleanliness: Int = 92,
    val boredom: Int = 14,
    val level: Int = 1,
    val xp: Int = 0,
    val isSleeping: Boolean = false,
    val adoptedAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis()
) {
    val species: MarinePetSpecies?
        get() = MarinePetCatalog.byId(speciesId)
}
