package com.ktrpos.lite.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProductEntity::class,
        IngredientEntity::class,
        MasterIngredientEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class KtrPosLiteDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun masterIngredientDao(): MasterIngredientDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: KtrPosLiteDatabase? = null

        fun getInstance(context: Context): KtrPosLiteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KtrPosLiteDatabase::class.java,
                    "ktrpos_lite.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
