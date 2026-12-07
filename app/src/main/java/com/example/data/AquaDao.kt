package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AquaDao {
    @Query("SELECT * FROM aquadroids ORDER BY isActive DESC, createdAt ASC")
    fun observeAllDroids(): Flow<List<AquaDroidEntity>>

    @Query("SELECT * FROM aquadroids WHERE isActive = 1 LIMIT 1")
    fun observeActiveDroid(): Flow<AquaDroidEntity?>

    @Query("SELECT * FROM aquadroids ORDER BY isActive DESC, createdAt ASC")
    suspend fun getAllDroidsOnce(): List<AquaDroidEntity>

    @Query("SELECT * FROM aquadroids WHERE id = :id LIMIT 1")
    suspend fun getDroidById(id: Long): AquaDroidEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDroid(droid: AquaDroidEntity): Long

    @Update
    suspend fun updateDroid(droid: AquaDroidEntity)

    @Query("UPDATE aquadroids SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE aquadroids SET isActive = 1 WHERE id = :id")
    suspend fun markActive(id: Long)

    @Transaction
    suspend fun switchActiveDroid(id: Long) {
        clearActiveFlags()
        markActive(id)
    }

    @Query("DELETE FROM aquadroids")
    suspend fun deleteAllDroids()

    @Query("SELECT * FROM player_progress WHERE id = 1 LIMIT 1")
    fun observeProgress(): Flow<PlayerProgressEntity?>

    @Query("SELECT * FROM player_progress WHERE id = 1 LIMIT 1")
    suspend fun getProgressOnce(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: PlayerProgressEntity)

    // Shop Owned Items
    @Query("SELECT * FROM owned_items ORDER BY purchasedAt DESC")
    fun observeOwnedItems(): Flow<List<OwnedItemEntity>>

    @Query("SELECT * FROM owned_items")
    suspend fun getOwnedItemsOnce(): List<OwnedItemEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOwnedItem(item: OwnedItemEntity)

    @Query("DELETE FROM owned_items")
    suspend fun deleteAllOwnedItems()

    // Marine Pets (Paw Shop)
    @Query("SELECT * FROM marine_pets ORDER BY adoptedAt ASC")
    fun observeMarinePets(): Flow<List<MarinePetEntity>>

    @Query("SELECT * FROM marine_pets ORDER BY adoptedAt ASC")
    suspend fun getMarinePetsOnce(): List<MarinePetEntity>

    @Query("SELECT * FROM marine_pets WHERE id = :id LIMIT 1")
    suspend fun getMarinePetById(id: Long): MarinePetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarinePet(pet: MarinePetEntity): Long

    @Update
    suspend fun updateMarinePet(pet: MarinePetEntity)

    @Query("DELETE FROM marine_pets")
    suspend fun deleteAllMarinePets()

    // Legacy Chat History (kept for DB schema stability)
    @Query("SELECT * FROM chat_messages WHERE droidId = :droidId ORDER BY timestamp ASC, id ASC")
    fun observeChatForDroid(droidId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE droidId = :droidId ORDER BY timestamp ASC, id ASC")
    suspend fun getChatForDroidOnce(droidId: Long): List<ChatMessageEntity>

    @Insert
    suspend fun insertChatMessage(msg: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE droidId = :droidId")
    suspend fun clearChatForDroid(droidId: Long)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllChats()
}
