package com.ktrpos.lite.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Transaction
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun observeProductsWithIngredients(): Flow<List<ProductWithIngredients>>

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products")
    fun observeProductCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductWithIngredients(productId: Long): ProductWithIngredients?

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("DELETE FROM ingredients WHERE productId = :productId")
    suspend fun deleteIngredientsByProductId(productId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<IngredientEntity>)

    @Query("UPDATE products SET currentStock = MAX(0, currentStock + :delta), updatedAt = :updatedAt WHERE id = :productId")
    suspend fun adjustStock(productId: Long, delta: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE products SET currentStock = MAX(0, currentStock - :quantity), updatedAt = :updatedAt WHERE id = :productId")
    suspend fun decrementStock(productId: Long, quantity: Int, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("UPDATE products SET currentStock = MAX(0, currentStock - :quantity), updatedAt = :updatedAt WHERE id = :productId AND currentStock >= :quantity")
    suspend fun decrementStockIfAvailable(productId: Long, quantity: Int, updatedAt: Long = System.currentTimeMillis()): Int

    @Transaction
    suspend fun saveProductWithIngredients(
        product: ProductEntity,
        ingredients: List<IngredientEntity>
    ): Long {
        val productId = if (product.id == 0L) {
            insertProduct(product)
        } else {
            updateProduct(product)
            deleteIngredientsByProductId(product.id)
            product.id
        }
        val mapped = ingredients.map { it.copy(id = 0L, productId = productId) }
        if (mapped.isNotEmpty()) {
            insertIngredients(mapped)
        }
        return productId
    }
}
