package com.ktrpos.lite.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Production-safe local Room database for KTRPOS Lite.
 *
 * IMPORTANT: Starting from [version] = 4, destructive migration fallbacks are intentionally
 * disabled. Every future schema change MUST increment [version] and register an explicit
 * [Migration] in [ALL_MIGRATIONS] so user products, ingredients, master ingredients, and
 * transactions are never deleted on app updates.
 */
@Database(
    entities = [
        ProductEntity::class,
        IngredientEntity::class,
        MasterIngredientEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class KtrPosLiteDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun masterIngredientDao(): MasterIngredientDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: KtrPosLiteDatabase? = null

        /**
         * v1 -> v2: Schema unchanged (seed data removal only); preserve all user rows.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // No schema changes; intentionally preserve existing data.
            }
        }

        /**
         * v2 -> v3: Add master_ingredients table for reusable ingredients and time-based rates.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `master_ingredients` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `purchasePrice` REAL NOT NULL,
                        `packageQuantity` REAL NOT NULL,
                        `unit` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_master_ingredients_name` ON `master_ingredients` (`name`)"
                )
            }
        }

        /**
         * v3 -> v4: Production baseline lock; schema stable with zero destructive fallbacks.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // No schema changes; intentionally preserve existing data.
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4
        )

        fun getInstance(context: Context): KtrPosLiteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KtrPosLiteDatabase::class.java,
                    "ktrpos_lite.db"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
