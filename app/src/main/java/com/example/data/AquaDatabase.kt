package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AquaDroidEntity::class,
        PlayerProgressEntity::class,
        OwnedItemEntity::class,
        ChatMessageEntity::class,
        MarinePetEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AquaDatabase : RoomDatabase() {
    abstract fun aquaDao(): AquaDao

    companion object {
        @Volatile
        private var INSTANCE: AquaDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN boredom INTEGER NOT NULL DEFAULT 15")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN cleanliness INTEGER NOT NULL DEFAULT 92")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN growthStageName TEXT NOT NULL DEFAULT 'CHILD'")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN bornAtWorldMs INTEGER NOT NULL DEFAULT $now")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN stageUpdatedAtWorldMs INTEGER NOT NULL DEFAULT $now")

                db.execSQL("ALTER TABLE player_progress ADD COLUMN notificationsEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN worldTimeOffsetMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN hasCompletedStarterEgg INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN techAddiction INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN neglectCounter INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN isNeglectedBadForm INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN equippedElectronicId TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN isEnrolledElementary INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN isEnrolledHighSchool INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN schoolGrade INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN schoolStudyPoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN friendIdsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN pendingFriendRequestId TEXT DEFAULT NULL")
                db.execSQL("UPDATE aquadroids SET growthStageName = 'ADULT' WHERE growthStageName = 'SUPREME'")

                db.execSQL("ALTER TABLE player_progress ADD COLUMN soundEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN homeThemeId TEXT NOT NULL DEFAULT 'CORAL_VILLA'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS marine_pets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        speciesId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        hunger INTEGER NOT NULL DEFAULT 86,
                        hydration INTEGER NOT NULL DEFAULT 90,
                        energy INTEGER NOT NULL DEFAULT 88,
                        happiness INTEGER NOT NULL DEFAULT 88,
                        cleanliness INTEGER NOT NULL DEFAULT 92,
                        boredom INTEGER NOT NULL DEFAULT 14,
                        level INTEGER NOT NULL DEFAULT 1,
                        xp INTEGER NOT NULL DEFAULT 0,
                        isSleeping INTEGER NOT NULL DEFAULT 0,
                        adoptedAt INTEGER NOT NULL,
                        lastUpdatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN lastCaredAtWorldMs INTEGER NOT NULL DEFAULT $now")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN poopCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN neglectLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN isDead INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE aquadroids ADD COLUMN diedAtWorldMs INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE player_progress ADD COLUMN ambientMusicEnabled INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): AquaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AquaDatabase::class.java,
                    "aquadroids_sanctuary.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
