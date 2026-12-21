package com.ktrpos.lite.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "master_ingredients",
    indices = [Index(value = ["name"], unique = false)]
)
data class MasterIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val purchasePrice: Double,
    val packageQuantity: Double,
    val unit: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface MasterIngredientDao {
    @Query("SELECT * FROM master_ingredients ORDER BY name COLLATE NOCASE ASC")
    fun getAllMasterIngredients(): Flow<List<MasterIngredientEntity>>

    @Query("SELECT * FROM master_ingredients WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findByNameIgnoreCase(name: String): MasterIngredientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MasterIngredientEntity): Long

    @Update
    suspend fun update(item: MasterIngredientEntity)

    @Delete
    suspend fun delete(item: MasterIngredientEntity)

    @Transaction
    suspend fun upsertByName(item: MasterIngredientEntity) {
        val cleanName = item.name.trim()
        if (cleanName.isBlank()) return
        val existing = findByNameIgnoreCase(cleanName)
        val now = System.currentTimeMillis()
        if (existing != null) {
            update(
                existing.copy(
                    name = cleanName,
                    purchasePrice = item.purchasePrice,
                    packageQuantity = item.packageQuantity,
                    unit = item.unit,
                    updatedAt = now
                )
            )
        } else {
            insert(item.copy(id = 0L, name = cleanName, updatedAt = now))
        }
    }

    @Transaction
    suspend fun upsertAllByName(items: List<MasterIngredientEntity>) {
        for (item in items) {
            upsertByName(item)
        }
    }
}
