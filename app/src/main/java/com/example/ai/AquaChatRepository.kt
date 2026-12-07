package com.example.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.AquaDroidEntity
import com.example.data.ChatMessageEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.AppLanguage
import com.example.model.ShopCatalog
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import java.text.DateFormat
import java.util.Date

private const val TAG = "AquaChatRepo"

sealed interface ChatStreamEvent {
    data class Chunk(val accumulatedText: String) : ChatStreamEvent
    data class Completed(val finalText: String) : ChatStreamEvent
    data class Error(val message: String) : ChatStreamEvent
}

class AquaChatRepository(private val context: Context) {

    private val model by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    fun isOnline(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: Exception) {
            true
        }
    }

    fun streamPetReply(
        userMessage: String,
        droid: AquaDroidEntity,
        progress: PlayerProgressEntity,
        recentHistory: List<ChatMessageEntity>,
        language: AppLanguage
    ): Flow<ChatStreamEvent> = flow {
        if (!isOnline()) {
            emit(ChatStreamEvent.Error("OFFLINE"))
            return@flow
        }

        val prompt = buildContextPrompt(
            userMessage = userMessage,
            droid = droid,
            progress = progress,
            recentHistory = recentHistory,
            language = language
        )

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                model.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(ChatStreamEvent.Chunk(accumulated.toString()))
                    }
                }
            }
            val result = accumulated.toString().trim()
            if (result.isNotEmpty()) {
                emit(ChatStreamEvent.Completed(result))
            } else {
                emit(ChatStreamEvent.Error("Gemini returned an empty response."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini chat timed out", e)
            emit(ChatStreamEvent.Error("Timeout: Gemini took longer than 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI chat failed", e)
            emit(ChatStreamEvent.Error(e.localizedMessage ?: "Connection to Gemini failed."))
        }
    }

    private fun buildContextPrompt(
        userMessage: String,
        droid: AquaDroidEntity,
        progress: PlayerProgressEntity,
        recentHistory: List<ChatMessageEntity>,
        language: AppLanguage
    ) = content {
        val equippedLabels = listOfNotNull(
            droid.equippedClothingId?.let { ShopCatalog.byId(it)?.defaultName },
            droid.equippedAccessoryId?.let { ShopCatalog.byId(it)?.defaultName },
            droid.equippedDecorId?.let { ShopCatalog.byId(it)?.defaultName },
            droid.activeToyId?.let { ShopCatalog.byId(it)?.defaultName }
        ).joinToString(", ").ifEmpty { "None" }

        val languageInstruction = when (language) {
            AppLanguage.ES -> "Spanish (Español)"
            AppLanguage.EN -> "English"
            AppLanguage.PT -> "Portuguese (Português)"
            AppLanguage.FR -> "French (Français)"
            AppLanguage.JA -> "Japanese (日本語)"
        }

        val worldDateStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
            .format(Date(progress.currentWorldTimeMs()))

        val persona = """
            You are roleplaying as "${droid.name}", a cute living water-droplet Bugdroid pet inside the Frutiger Aero game AquaDroids.
            Respond strictly in $languageInstruction, in 2 to 4 playful, affectionate, expressive sentences (no markdown code blocks).
            Your live game identity and status:
            - Growth Life Stage: ${droid.growthStage.defaultTitle} (${droid.growthStage.name}) — behave appropriately (if EGG, speak with gentle wiggles/bubbly telepathy from inside your shell; if BABY, talk like a joyful little baby bubble with tiny antennae; if CHILD or SUPREME, speak more curiously and expressively!).
            - Species/Element Type: ${droid.elementType.displayName} (${droid.elementType.badgeLabel}) — ${droid.elementType.description}
            - Evolution Tier: ${droid.stage.title}, Level ${droid.level} (${droid.xp}/${droid.xpForNextLevel} XP)
            - Current Mood: ${droid.mood.label} (Sleeping=${droid.isSleeping})
            - Live Stats: Happiness ${droid.happiness}%, Boredom ${droid.boredom}%, Hunger ${droid.hunger}%, Hydration ${droid.hydration}%, Cleanliness ${droid.cleanliness}%, Energy ${droid.energy}%
            - Equipped Gear & Active Toy: $equippedLabels
            - In-Game Calendar Date & Time: $worldDateStr
            - Player Wallet & Milestones: ${progress.aquaDrops} AcuaGotas, ${progress.totalFeedings} feedings, ${progress.totalEvolutions} evolutions.
            Let your personality, energy, cravings, boredom, and style reflect these exact stats and equipped gear!
            If Boredom >= 65, ask to play a mini-game or toy. If Hunger < 40 or Hydration < 40, gently mention wanting a treat or bubble spa.
        """.trimIndent()

        text(persona)

        if (recentHistory.isNotEmpty()) {
            val transcript = recentHistory.takeLast(8).joinToString("\n") { msg ->
                val speaker = if (msg.isFromUser) "Caretaker" else droid.name
                "$speaker: ${msg.text}"
            }
            text("Recent conversation:\n$transcript")
        }

        text("Caretaker says now: $userMessage\nReply directly as ${droid.name}:")
    }
}
