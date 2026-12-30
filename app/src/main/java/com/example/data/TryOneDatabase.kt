package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [HabitEntity::class, HabitEntryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class TryOneDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: TryOneDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN groupId TEXT NOT NULL DEFAULT 'custom'")
                db.execSQL("ALTER TABLE habits ADD COLUMN experimentId TEXT")
                db.execSQL("ALTER TABLE habits ADD COLUMN iconKey TEXT NOT NULL DEFAULT 'spark'")
                db.execSQL("ALTER TABLE habits ADD COLUMN accentHex INTEGER NOT NULL DEFAULT 4292220268")
                db.execSQL("ALTER TABLE habits ADD COLUMN baselineRating INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE habits ADD COLUMN ratingLabel TEXT NOT NULL DEFAULT 'Progress'")
                db.execSQL("ALTER TABLE habit_entries ADD COLUMN rating INTEGER")
            }
        }

        fun getInstance(context: Context): TryOneDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TryOneDatabase::class.java,
                    "tryone_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
