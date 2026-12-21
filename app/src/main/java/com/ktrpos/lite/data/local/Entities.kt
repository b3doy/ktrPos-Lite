package com.ktrpos.lite.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val batchYield: Int,
    val packagingCostPerUnit: Double,
    val operationalCostPerBatch: Double,
    val hppPerUnit: Double,
    val targetMarginPercent: Double,
    val marketplaceFeePercent: Double,
    val sellingPrice: Double,
    val currentStock: Int,
    val minStockAlert: Int = 5,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long = 0L,
    val name: String,
    val purchasePrice: Double,
    val packageQuantity: Double,
    val unit: String,
    val usedQuantity: Double
) {
    val costPerBatch: Double
        get() = if (packageQuantity > 0.0) (usedQuantity / packageQuantity) * purchasePrice else 0.0
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val invoiceNumber: String,
    val timestamp: Long,
    val totalRevenue: Double,
    val totalHpp: Double,
    val netProfit: Double,
    val cashReceived: Double,
    val changeAmount: Double,
    val paymentMethod: String
)

@Entity(
    tableName = "transaction_items",
    foreignKeys = [
        ForeignKey(
            entity = TransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["transactionId"])]
)
data class TransactionItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val transactionId: Long = 0L,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val unitHpp: Double
)

data class ProductWithIngredients(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val ingredients: List<IngredientEntity>
)

data class TransactionWithItems(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId"
    )
    val items: List<TransactionItemEntity>
)
