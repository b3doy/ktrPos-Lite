package com.ktrpos.lite.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ktrpos.lite.data.remote.AppUpdateState
import com.ktrpos.lite.ui.components.DeveloperKeygenDialog
import com.ktrpos.lite.ui.components.ProLicenseDialog
import com.ktrpos.lite.ui.screens.KasirScreen
import com.ktrpos.lite.ui.screens.LaporanScreen
import com.ktrpos.lite.ui.screens.PanduanScreen
import com.ktrpos.lite.ui.screens.ProdukHppScreen
import com.ktrpos.lite.ui.viewmodel.KtrPosEvent
import com.ktrpos.lite.ui.viewmodel.KtrPosViewModel
import com.ktrpos.lite.util.LicenseManager
import com.ktrpos.lite.util.ReceiptHelper

private enum class KtrPosDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    KASIR(
        route = "kasir",
        label = "Kasir",
        selectedIcon = Icons.Rounded.PointOfSale,
        unselectedIcon = Icons.Outlined.PointOfSale
    ),
    PRODUK(
        route = "produk_hpp",
        label = "Produk",
        selectedIcon = Icons.Rounded.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2
    ),
    LAPORAN(
        route = "laporan",
        label = "Laporan",
        selectedIcon = Icons.Rounded.Assessment,
        unselectedIcon = Icons.Outlined.Assessment
    ),
    PANDUAN(
        route = "panduan",
        label = "Panduan",
        selectedIcon = Icons.Rounded.Help,
        unselectedIcon = Icons.Outlined.HelpOutline
    )
}

@Composable
fun KtrPosAppScaffold(viewModel: KtrPosViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val deviceId = remember(context) { LicenseManager.getDeviceId(context) }

    val storeProfile by viewModel.storeProfile.collectAsStateWithLifecycle()
    val isProActive by viewModel.isProActive.collectAsStateWithLifecycle()
    val todayTxCount by viewModel.todayTransactionCount.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.products.collectAsStateWithLifecycle()
    val masterIngredients by viewModel.masterIngredients.collectAsStateWithLifecycle()
    val cartEntries by viewModel.cartEntries.collectAsStateWithLifecycle()
    val cartItemCount by viewModel.cartItemCount.collectAsStateWithLifecycle()
    val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
    val isSavingCheckout by viewModel.isSavingCheckout.collectAsStateWithLifecycle()
    val reportSummary by viewModel.reportSummary.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val isUpdateDialogVisible by viewModel.isUpdateDialogVisible.collectAsStateWithLifecycle()

    var showProDialog by remember { mutableStateOf(false) }
    var proDialogReason by remember { mutableStateOf<String?>(null) }
    var showDevKeygen by remember { mutableStateOf(false) }
    var pendingOpenAddForm by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is KtrPosEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is KtrPosEvent.ShareWhatsAppReceipt -> {
                    ReceiptHelper.sendReceiptToWhatsApp(context, event.receiptText)
                }
                is KtrPosEvent.OpenProDialog -> {
                    proDialogReason = event.reason
                    showProDialog = true
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                KtrPosDestination.entries.forEach { dest ->
                    val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label
                            )
                        },
                        label = {
                            Text(
                                text = dest.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_${dest.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = KtrPosDestination.KASIR.route
            ) {
                composable(KtrPosDestination.KASIR.route) {
                    KasirScreen(
                        storeProfile = storeProfile,
                        isProActive = isProActive,
                        todayTxCount = todayTxCount,
                        searchQuery = searchQuery,
                        products = filteredProducts,
                        cartEntries = cartEntries,
                        cartItemCount = cartItemCount,
                        cartTotal = cartTotal,
                        isSavingCheckout = isSavingCheckout,
                        onSearchChange = viewModel::updateSearchQuery,
                        onAddToCart = viewModel::addToCart,
                        onDecrementCart = viewModel::decrementCartItem,
                        onClearCart = viewModel::clearCart,
                        onCompleteCheckout = viewModel::completeCheckout,
                        onOpenProDialog = {
                            proDialogReason = null
                            showProDialog = true
                        },
                        onNavigateToAddFirstProduct = {
                            pendingOpenAddForm = true
                            navController.navigate(KtrPosDestination.PRODUK.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onUpdateStoreProfile = { name, address, whatsapp, webSyncEnabled, webStoreSlug ->
                            viewModel.updateStoreProfile(
                                name = name,
                                address = address,
                                whatsapp = whatsapp,
                                webSyncEnabled = webSyncEnabled,
                                webStoreSlug = webStoreSlug
                            )
                        }
                    )
                }

                composable(KtrPosDestination.PRODUK.route) {
                    ProdukHppScreen(
                        products = allProducts,
                        masterIngredients = masterIngredients,
                        isProActive = isProActive,
                        openAddFormPending = pendingOpenAddForm,
                        onConsumeOpenAddForm = { pendingOpenAddForm = false },
                        onRequestAddProduct = viewModel::requestAddProduct,
                        onSaveProduct = viewModel::saveProduct,
                        onDeleteProduct = viewModel::deleteProduct,
                        onDeleteMasterIngredient = viewModel::deleteMasterIngredient,
                        onAdjustStock = viewModel::adjustStock
                    )
                }

                composable(KtrPosDestination.LAPORAN.route) {
                    LaporanScreen(
                        storeProfile = storeProfile,
                        isProActive = isProActive,
                        reportSummary = reportSummary,
                        onSelectPeriod = viewModel::setReportPeriod,
                        onSaveStoreProfile = { name, address, whatsapp ->
                            viewModel.updateStoreProfile(name, address, whatsapp)
                        },
                        onOpenProDialog = {
                            proDialogReason = null
                            showProDialog = true
                        },
                        onOpenDevKeygen = { showDevKeygen = true }
                    )
                }

                composable(KtrPosDestination.PANDUAN.route) {
                    PanduanScreen(
                        deviceId = deviceId,
                        isProActive = isProActive,
                        onOpenProDialog = {
                            proDialogReason = null
                            showProDialog = true
                        },
                        appUpdateState = appUpdateState,
                        onCheckForUpdate = { viewModel.checkForAppUpdate(manual = true) }
                    )
                }
            }
        }
    }

    if (showProDialog) {
        ProLicenseDialog(
            deviceId = deviceId,
            isProActive = isProActive,
            reasonMessage = proDialogReason,
            onDismiss = { showProDialog = false },
            onActivateKey = { key -> viewModel.activateProLicense(deviceId, key) }
        )
    }

    if (showDevKeygen) {
        DeveloperKeygenDialog(
            currentDeviceId = deviceId,
            onDismiss = { showDevKeygen = false }
        )
    }

    val updateAvailable = appUpdateState as? AppUpdateState.UpdateAvailable
    if (isUpdateDialogVisible && updateAvailable != null) {
        val info = updateAvailable.info
        val isMandatory = updateAvailable.isMandatory
        AlertDialog(
            onDismissRequest = {
                if (!isMandatory) {
                    viewModel.dismissUpdateDialog()
                }
            },
            title = {
                Text(
                    text = if (isMandatory) {
                        "Pembaruan Wajib (v${info.latestVersionName})"
                    } else {
                        "Pembaruan Tersedia (v${info.latestVersionName})"
                    }
                )
            },
            text = {
                val changelogText = if (info.changelog.isNotEmpty()) {
                    "\n\nYang baru:\n" + info.changelog.joinToString("\n") { "• $it" }
                } else {
                    ""
                }
                Text(
                    text = "Versi terbaru KTRPOS Lite (v${info.latestVersionName}) sudah tersedia.$changelogText"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(info.apkUrl))
                            )
                        }
                        if (!isMandatory) {
                            viewModel.dismissUpdateDialog()
                        }
                    }
                ) {
                    Text("Download Update")
                }
            },
            dismissButton = if (!isMandatory) {
                {
                    TextButton(onClick = { viewModel.dismissUpdateDialog() }) {
                        Text("Nanti Saja")
                    }
                }
            } else {
                null
            }
        )
    }
}
