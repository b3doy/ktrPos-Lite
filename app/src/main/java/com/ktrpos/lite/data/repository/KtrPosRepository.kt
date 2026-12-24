package com.ktrpos.lite.data.repository

import com.ktrpos.lite.data.local.IngredientEntity
import com.ktrpos.lite.data.local.MasterIngredientDao
import com.ktrpos.lite.data.local.MasterIngredientEntity
import com.ktrpos.lite.data.local.ProductDao
import com.ktrpos.lite.data.local.ProductEntity
import com.ktrpos.lite.data.local.ProductWithIngredients
import com.ktrpos.lite.data.local.TransactionDao
import com.ktrpos.lite.data.local.TransactionEntity
import com.ktrpos.lite.data.local.TransactionItemEntity
import com.ktrpos.lite.data.local.TransactionWithItems
import com.ktrpos.lite.data.prefs.StorePreferences
import com.ktrpos.lite.data.remote.SupabaseSync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class KtrPosRepository(
    private val productDao: ProductDao,
    private val masterIngredientDao: MasterIngredientDao,
    private val transactionDao: TransactionDao,
    private val storePreferences: StorePreferences,
    private val syncScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    val productsWithIngredients: Flow<List<ProductWithIngredients>> =
        productDao.observeProductsWithIngredients()

    val masterIngredients: Flow<List<MasterIngredientEntity>> =
        masterIngredientDao.getAllMasterIngredients()

    val productCount: Flow<Int> = productDao.observeProductCount()

    val allTransactions: Flow<List<TransactionWithItems>> =
        transactionDao.observeAllTransactions()

    fun observeTransactionsInRange(startMs: Long, endMs: Long): Flow<List<TransactionWithItems>> =
        transactionDao.observeTransactionsInRange(startMs, endMs)

    fun observeTransactionCountInRange(startMs: Long, endMs: Long): Flow<Int> =
        transactionDao.observeTransactionCountInRange(startMs, endMs)

    suspend fun getProductCount(): Int = productDao.getProductCount()

    suspend fun countTransactionsInRange(startMs: Long, endMs: Long): Int =
        transactionDao.countTransactionsInRange(startMs, endMs)

    suspend fun saveProduct(product: ProductEntity, ingredients: List<IngredientEntity>): Long {
        val productId = productDao.saveProductWithIngredients(product, ingredients)
        val masterItems = ingredients
            .filter { it.name.isNotBlank() }
            .map { ing ->
                MasterIngredientEntity(
                    name = ing.name.trim(),
                    purchasePrice = ing.purchasePrice,
                    packageQuantity = ing.packageQuantity,
                    unit = ing.unit
                )
            }
        if (masterItems.isNotEmpty()) {
            masterIngredientDao.upsertAllByName(masterItems)
        }
        if (storePreferences.isWebSyncActive()) {
            val storeSlug = storePreferences.getWebStoreSlug()
            syncScope.launch {
                runCatching {
                    SupabaseSync.upsertProduct(
                        storeSlug = storeSlug,
                        posProductId = productId,
                        name = product.name,
                        price = product.sellingPrice,
                        stock = product.currentStock
                    )
                }
            }
        }
        return productId
    }

    suspend fun deleteMasterIngredient(item: MasterIngredientEntity) =
        masterIngredientDao.delete(item)

    suspend fun deleteProduct(product: ProductEntity) = productDao.deleteProduct(product)

    suspend fun adjustStock(productId: Long, delta: Int) {
        productDao.adjustStock(productId, delta)
        if (storePreferences.isWebSyncActive()) {
            val storeSlug = storePreferences.getWebStoreSlug()
            syncScope.launch {
                runCatching {
                    val updatedProduct = productDao.getProductById(productId) ?: return@runCatching
                    SupabaseSync.updateStock(
                        storeSlug = storeSlug,
                        posProductId = productId,
                        newStock = updatedProduct.currentStock
                    )
                }
            }
        }
    }

    suspend fun checkoutSale(
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>
    ): Long {
        val txId = transactionDao.recordSaleAndDecrementStock(transaction, items, productDao)
        if (storePreferences.isWebSyncActive()) {
            val storeSlug = storePreferences.getWebStoreSlug()
            val productIds = items.map { it.productId }.distinct()
            syncScope.launch {
                productIds.forEach { productId ->
                    runCatching {
                        val updatedProduct = productDao.getProductById(productId) ?: return@runCatching
                        SupabaseSync.updateStock(
                            storeSlug = storeSlug,
                            posProductId = productId,
                            newStock = updatedProduct.currentStock
                        )
                    }
                }
            }
        }
        return txId
    }
}
