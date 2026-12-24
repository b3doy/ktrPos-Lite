package com.ktrpos.lite.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ktrpos.lite.AppConfig
import com.ktrpos.lite.data.local.IngredientEntity
import com.ktrpos.lite.data.local.MasterIngredientEntity
import com.ktrpos.lite.data.local.ProductEntity
import com.ktrpos.lite.data.local.ProductWithIngredients
import com.ktrpos.lite.data.local.TransactionEntity
import com.ktrpos.lite.data.local.TransactionItemEntity
import com.ktrpos.lite.data.local.TransactionWithItems
import com.ktrpos.lite.data.prefs.StorePreferences
import com.ktrpos.lite.data.prefs.StoreProfile
import com.ktrpos.lite.data.remote.AppUpdateChecker
import com.ktrpos.lite.data.remote.AppUpdateState
import com.ktrpos.lite.data.repository.KtrPosRepository
import com.ktrpos.lite.util.CurrencyFormatter
import com.ktrpos.lite.util.LicenseManager
import com.ktrpos.lite.util.ReceiptHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReportPeriod(val label: String) {
    TODAY("Hari Ini"),
    MONTH("Bulan Ini")
}

data class CartEntry(
    val product: ProductEntity,
    val quantity: Int
) {
    val subtotal: Double get() = product.sellingPrice * quantity
    val subtotalHpp: Double get() = product.hppPerUnit * quantity
}

data class ReportSummary(
    val period: ReportPeriod = ReportPeriod.TODAY,
    val transactions: List<TransactionWithItems> = emptyList(),
    val totalRevenue: Double = 0.0,
    val totalHpp: Double = 0.0,
    val netProfit: Double = 0.0,
    val transactionCount: Int = 0
)

sealed interface KtrPosEvent {
    data class ShowMessage(val message: String) : KtrPosEvent
    data class ShareWhatsAppReceipt(val receiptText: String) : KtrPosEvent
    data class OpenProDialog(val reason: String) : KtrPosEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class KtrPosViewModel(
    private val repository: KtrPosRepository,
    private val storePreferences: StorePreferences
) : ViewModel() {

    val products: StateFlow<List<ProductWithIngredients>> = repository.productsWithIngredients
        .map { list -> list.sortedBy { it.product.name.lowercase() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val productCount: StateFlow<Int> = repository.productCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val masterIngredients: StateFlow<List<MasterIngredientEntity>> = repository.masterIngredients
        .map { list -> list.sortedBy { it.name.lowercase() } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val storeProfile: StateFlow<StoreProfile> = storePreferences.storeProfile
    val isProActive: StateFlow<Boolean> = storePreferences.isProActive

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val appUpdateChecker = AppUpdateChecker()
    private val _appUpdateState = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val appUpdateState: StateFlow<AppUpdateState> = _appUpdateState.asStateFlow()

    private val _isUpdateDialogVisible = MutableStateFlow(false)
    val isUpdateDialogVisible: StateFlow<Boolean> = _isUpdateDialogVisible.asStateFlow()

    init {
        checkForAppUpdate(manual = false)
    }

    fun checkForAppUpdate(manual: Boolean = true) {
        if (_appUpdateState.value is AppUpdateState.Checking) return
        viewModelScope.launch {
            if (manual) {
                _appUpdateState.value = AppUpdateState.Checking
            }
            val result = appUpdateChecker.checkForUpdate()
            if (result is AppUpdateState.UpdateAvailable) {
                _appUpdateState.value = result
                _isUpdateDialogVisible.value = true
            } else if (manual) {
                _appUpdateState.value = result
            }
        }
    }

    fun dismissUpdateDialog() {
        _isUpdateDialogVisible.value = false
    }

    val filteredProducts: StateFlow<List<ProductWithIngredients>> =
        combine(products, _searchQuery) { list, query ->
            val q = query.trim()
            val filtered = if (q.isEmpty()) list
            else list.filter { it.product.name.contains(q, ignoreCase = true) }
            filtered.sortedBy { it.product.name.lowercase() }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _cartQuantities = MutableStateFlow<Map<Long, Int>>(emptyMap())

    val cartEntries: StateFlow<List<CartEntry>> =
        combine(products, _cartQuantities) { allProducts, qtyMap ->
            val productMap = allProducts.associateBy { it.product.id }
            qtyMap.entries.mapNotNull { (productId, qty) ->
                val p = productMap[productId]?.product ?: return@mapNotNull null
                val clampedQty = qty.coerceAtMost(p.currentStock)
                if (clampedQty <= 0) null else CartEntry(p, clampedQty)
            }.sortedBy { it.product.name.lowercase() }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val cartItemCount: StateFlow<Int> = cartEntries
        .map { entries -> entries.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartTotal: StateFlow<Double> = cartEntries
        .map { entries -> entries.sumOf { it.subtotal } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _reportPeriod = MutableStateFlow(ReportPeriod.TODAY)
    val reportPeriod: StateFlow<ReportPeriod> = _reportPeriod.asStateFlow()

    private val todayRange = CurrencyFormatter.getStartAndEndOfToday()

    val todayTransactionCount: StateFlow<Int> = repository
        .observeTransactionCountInRange(todayRange.first, todayRange.second)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val reportSummary: StateFlow<ReportSummary> = _reportPeriod
        .flatMapLatest { period ->
            val (startMs, endMs) = when (period) {
                ReportPeriod.TODAY -> CurrencyFormatter.getStartAndEndOfToday()
                ReportPeriod.MONTH -> CurrencyFormatter.getStartAndEndOfCurrentMonth()
            }
            repository.observeTransactionsInRange(startMs, endMs).map { list ->
                val rev = list.sumOf { it.transaction.totalRevenue }
                val hpp = list.sumOf { it.transaction.totalHpp }
                val profit = list.sumOf { it.transaction.netProfit }
                ReportSummary(
                    period = period,
                    transactions = list,
                    totalRevenue = rev,
                    totalHpp = hpp,
                    netProfit = profit,
                    transactionCount = list.size
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReportSummary()
        )

    private val _events = MutableSharedFlow<KtrPosEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<KtrPosEvent> = _events.asSharedFlow()

    private val _isSavingCheckout = MutableStateFlow(false)
    val isSavingCheckout: StateFlow<Boolean> = _isSavingCheckout.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setReportPeriod(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    fun addToCart(product: ProductEntity) {
        if (product.currentStock <= 0) {
            _events.tryEmit(KtrPosEvent.ShowMessage("Stok ${product.name} sudah habis"))
            return
        }
        val current = _cartQuantities.value.toMutableMap()
        val nextQty = (current[product.id] ?: 0) + 1
        if (nextQty > product.currentStock) {
            _events.tryEmit(KtrPosEvent.ShowMessage("Maksimal sesuai sisa stok (${product.currentStock})"))
            return
        }
        current[product.id] = nextQty
        _cartQuantities.value = current
    }

    fun decrementCartItem(productId: Long) {
        val current = _cartQuantities.value.toMutableMap()
        val qty = current[productId] ?: return
        if (qty <= 1) current.remove(productId) else current[productId] = qty - 1
        _cartQuantities.value = current
    }

    fun clearCart() {
        _cartQuantities.value = emptyMap()
    }

    fun completeCheckout(paymentMethod: String, cashReceivedInput: Double) {
        val entries = cartEntries.value
        if (entries.isEmpty()) {
            _events.tryEmit(KtrPosEvent.ShowMessage("Keranjang masih kosong"))
            return
        }
        if (_isSavingCheckout.value) return

        val totalRevenue = entries.sumOf { it.subtotal }
        val totalHpp = entries.sumOf { it.subtotalHpp }
        val netProfit = totalRevenue - totalHpp
        val finalCashReceived = if (paymentMethod == "QRIS") totalRevenue else cashReceivedInput

        if (paymentMethod == "Tunai" && finalCashReceived < totalRevenue) {
            _events.tryEmit(KtrPosEvent.ShowMessage("Uang diterima kurang dari total belanja"))
            return
        }

        val changeAmount = (finalCashReceived - totalRevenue).coerceAtLeast(0.0)

        viewModelScope.launch {
            _isSavingCheckout.value = true
            try {
                val (startToday, endToday) = CurrencyFormatter.getStartAndEndOfToday()
                val txCountToday = repository.countTransactionsInRange(startToday, endToday)

                if (!isProActive.value && txCountToday >= AppConfig.FREE_MAX_DAILY_TRANSACTIONS) {
                    _events.emit(
                        KtrPosEvent.OpenProDialog(
                            "Batas versi gratis tercapai (${AppConfig.FREE_MAX_DAILY_TRANSACTIONS} transaksi/hari). Upgrade ke KTRPOS Lite Pro untuk transaksi tanpa batas!"
                        )
                    )
                    return@launch
                }

                val now = System.currentTimeMillis()
                val invoiceNumber = CurrencyFormatter.formatInvoiceNumber(now, txCountToday + 1)
                val transaction = TransactionEntity(
                    invoiceNumber = invoiceNumber,
                    timestamp = now,
                    totalRevenue = totalRevenue,
                    totalHpp = totalHpp,
                    netProfit = netProfit,
                    cashReceived = finalCashReceived,
                    changeAmount = changeAmount,
                    paymentMethod = paymentMethod
                )
                val items = entries.map { entry ->
                    TransactionItemEntity(
                        productId = entry.product.id,
                        productName = entry.product.name,
                        quantity = entry.quantity,
                        unitPrice = entry.product.sellingPrice,
                        unitHpp = entry.product.hppPerUnit
                    )
                }

                val savedId = repository.checkoutSale(transaction, items)
                val savedTx = transaction.copy(id = savedId)
                clearCart()

                val receiptText = ReceiptHelper.buildReceiptText(
                    storeProfile = storeProfile.value,
                    transaction = savedTx,
                    items = items
                )
                _events.emit(KtrPosEvent.ShowMessage("Transaksi $invoiceNumber tersimpan!"))
                _events.emit(KtrPosEvent.ShareWhatsAppReceipt(receiptText))
            } catch (e: Exception) {
                _events.emit(KtrPosEvent.ShowMessage(e.message ?: "Gagal menyimpan transaksi"))
            } finally {
                _isSavingCheckout.value = false
            }
        }
    }

    fun requestAddProduct(onAllowed: () -> Unit) {
        viewModelScope.launch {
            val currentCount = repository.getProductCount()
            if (!isProActive.value && currentCount >= AppConfig.FREE_MAX_PRODUCTS) {
                _events.emit(
                    KtrPosEvent.OpenProDialog(
                        "Batas versi gratis tercapai (maksimal ${AppConfig.FREE_MAX_PRODUCTS} produk). Upgrade ke KTRPOS Lite Pro untuk tambah produk tanpa batas!"
                    )
                )
            } else {
                onAllowed()
            }
        }
    }

    fun saveProduct(
        product: ProductEntity,
        ingredients: List<IngredientEntity>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (product.id == 0L && !isProActive.value) {
                    val count = repository.getProductCount()
                    if (count >= AppConfig.FREE_MAX_PRODUCTS) {
                        _events.emit(
                            KtrPosEvent.OpenProDialog(
                                "Batas versi gratis tercapai (maksimal ${AppConfig.FREE_MAX_PRODUCTS} produk). Upgrade ke KTRPOS Lite Pro untuk tambah produk tanpa batas!"
                            )
                        )
                        return@launch
                    }
                }
                repository.saveProduct(
                    product.copy(updatedAt = System.currentTimeMillis()),
                    ingredients
                )
                _events.emit(
                    KtrPosEvent.ShowMessage(
                        if (product.id == 0L) "Produk berhasil ditambahkan"
                        else "Produk & HPP berhasil diperbarui"
                    )
                )
                onSuccess()
            } catch (e: Exception) {
                _events.emit(KtrPosEvent.ShowMessage(e.message ?: "Gagal menyimpan produk"))
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            val current = _cartQuantities.value.toMutableMap()
            current.remove(product.id)
            _cartQuantities.value = current
            _events.emit(KtrPosEvent.ShowMessage("${product.name} dihapus"))
        }
    }

    fun deleteMasterIngredient(item: MasterIngredientEntity) {
        viewModelScope.launch {
            repository.deleteMasterIngredient(item)
            _events.emit(KtrPosEvent.ShowMessage("${item.name} dihapus dari Master"))
        }
    }

    fun adjustStock(productId: Long, delta: Int) {
        viewModelScope.launch {
            repository.adjustStock(productId, delta)
        }
    }

    fun updateStoreProfile(
        name: String,
        address: String,
        whatsapp: String,
        webSyncEnabled: Boolean? = null,
        webStoreSlug: String? = null
    ) {
        storePreferences.updateStoreProfile(name, address, whatsapp)
        if (webSyncEnabled != null && webStoreSlug != null) {
            storePreferences.updateWebSync(webSyncEnabled, webStoreSlug)
        }
        _events.tryEmit(KtrPosEvent.ShowMessage("Profil toko disimpan"))
    }

    fun activateProLicense(deviceId: String, inputKey: String): Boolean {
        val valid = LicenseManager.validateLicenseKey(deviceId, inputKey)
        if (valid) {
            val clean = inputKey.trim().uppercase().replace("-", "").replace(" ", "")
            storePreferences.setProActive(true, clean)
            _events.tryEmit(KtrPosEvent.ShowMessage("KTRPOS Lite Pro berhasil diaktifkan!"))
        } else {
            _events.tryEmit(KtrPosEvent.ShowMessage("Kode lisensi tidak valid untuk perangkat ini"))
        }
        return valid
    }

    class Factory(
        private val repository: KtrPosRepository,
        private val storePreferences: StorePreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(KtrPosViewModel::class.java)) {
                return KtrPosViewModel(repository, storePreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
