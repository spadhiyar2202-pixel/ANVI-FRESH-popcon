package com.example

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.OrderRepository
import com.example.ui.AnviTab
import com.example.ui.MainViewModel
import com.example.ui.UiEvent
import com.example.ui.components.AnviTopHeader
import com.example.ui.components.ReceiptDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MaterialScreen
import com.example.ui.screens.NewOrderScreen
import com.example.ui.screens.OrderBookScreen
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberRich
import com.example.ui.theme.AnviFreshTheme
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.RoastedBrown
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.StoneMuted
import com.example.utils.ReceiptActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )

        val database = AppDatabase.getInstance(applicationContext)
        val repository = OrderRepository(database.orderDao(), applicationContext)

        setContent {
            AnviFreshTheme {
                val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(repository))
                AnviFreshApp(viewModel = vm)
            }
        }
    }
}

private data class NavDestination(
    val tab: AnviTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val navDestinations = listOf(
    NavDestination(
        tab = AnviTab.NEW_ORDER,
        labelRes = R.string.nav_new,
        selectedIcon = Icons.Rounded.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline,
        testTag = "nav_new_order",
    ),
    NavDestination(
        tab = AnviTab.ORDER_BOOK,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_orders",
    ),
    NavDestination(
        tab = AnviTab.MATERIAL,
        labelRes = R.string.nav_material,
        selectedIcon = Icons.Rounded.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_material",
    ),
    NavDestination(
        tab = AnviTab.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Rounded.PieChart,
        unselectedIcon = Icons.Outlined.PieChart,
        testTag = "nav_dashboard",
    ),
)

@Composable
private fun AnviFreshApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val filteredOrders by viewModel.filteredOrders.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val bizInfo by viewModel.bizInfo.collectAsStateWithLifecycle()
    val activeReceipt by viewModel.activeReceipt.collectAsStateWithLifecycle()
    val orderPendingDelete by viewModel.orderPendingDelete.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var isGeneratingPdf by remember { mutableStateOf(false) }

    // Legacy fallback (Android 7–9 / API 24–28): zero-permission Storage Access Framework picker
    var pendingSafFileName by remember { mutableStateOf<String?>(null) }
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        val order = activeReceipt
        val savedName = pendingSafFileName ?: "ANVI_FRESH.pdf"
        pendingSafFileName = null
        if (uri != null && order != null) {
            isGeneratingPdf = true
            coroutineScope.launch {
                val success = withContext(Dispatchers.IO) {
                    ReceiptActions.writePdfToUri(context, uri, order, bizInfo)
                }
                isGeneratingPdf = false
                if (success) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.msg_pdf_saved, savedName),
                        Toast.LENGTH_LONG,
                    ).show()
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.msg_pdf_saved, savedName),
                        actionLabel = context.getString(R.string.btn_open_pdf),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        ReceiptActions.openPdf(context, uri)
                    }
                } else {
                    Toast.makeText(context, context.getString(R.string.msg_pdf_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }

    // Handle system back on secondary tabs to return to New Order tab
    if (currentTab != AnviTab.NEW_ORDER) {
        BackHandler {
            viewModel.selectTab(AnviTab.NEW_ORDER)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = CreamBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                AnviTopHeader(onNewOrderClick = viewModel::resetFormAndGoNew)
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = RoastedBrown,
                        contentColor = Color.White,
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoastedBrown,
                                    selectedTextColor = RoastedBrown,
                                    indicatorColor = CreamWarmCard,
                                    unselectedIconColor = StoneMuted,
                                    unselectedTextColor = StoneMuted,
                                ),
                                icon = {
                                    NavTabIcon(
                                        dest = dest,
                                        selected = selected,
                                        orderCount = allOrders.size,
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoastedBrown,
                                    selectedTextColor = RoastedBrown,
                                    indicatorColor = CreamWarmCard,
                                    unselectedIconColor = StoneMuted,
                                    unselectedTextColor = StoneMuted,
                                ),
                                icon = {
                                    NavTabIcon(
                                        dest = dest,
                                        selected = selected,
                                        orderCount = allOrders.size,
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                    )
                                },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = currentTab,
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            AnviTab.NEW_ORDER -> NewOrderScreen(
                                formState = formState,
                                onNameChange = viewModel::updateCustomerName,
                                onPhoneChange = viewModel::updatePhone,
                                onDateChange = viewModel::updateDateIso,
                                onTimeChange = viewModel::updateTimeSlot,
                                onEventTypeChange = viewModel::updateEventType,
                                onVenueChange = viewModel::updateVenue,
                                onGuestsChange = viewModel::updateGuests,
                                onFlavorChange = viewModel::updateFlavor,
                                onRateChange = viewModel::updateRate,
                                onAdvanceChange = viewModel::updateAdvance,
                                onPreviewReceipt = viewModel::previewCurrentReceipt,
                                onSaveOrder = viewModel::saveOrder,
                            )

                            AnviTab.ORDER_BOOK -> OrderBookScreen(
                                orders = filteredOrders,
                                searchQuery = searchQuery,
                                onSearchChange = viewModel::updateSearchQuery,
                                onViewReceipt = viewModel::openReceipt,
                                onEditOrder = viewModel::editOrder,
                                onDeleteClick = viewModel::requestDeleteOrder,
                            )

                            AnviTab.MATERIAL -> MaterialScreen(
                                formState = formState,
                                onWorkersChange = viewModel::updateWorkers,
                                onMachinesChange = viewModel::updateMachines,
                                onVehicleCostChange = viewModel::updateVehicleCost,
                            )

                            AnviTab.DASHBOARD -> DashboardScreen(
                                summary = dashboardSummary,
                                bizInfo = bizInfo,
                                onBizPhoneChange = viewModel::updateBizPhone,
                                onBizAddressChange = viewModel::updateBizAddress,
                            )
                        }
                    }
                }
            }
        }
    }

    // Printable, PDF-Downloadable & WhatsApp Shareable Receipt Modal
    activeReceipt?.let { receiptOrder ->
        ReceiptDialog(
            order = receiptOrder,
            bizInfo = bizInfo,
            isGeneratingPdf = isGeneratingPdf,
            onDownloadPdf = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    isGeneratingPdf = true
                    coroutineScope.launch {
                        val saved = withContext(Dispatchers.IO) {
                            ReceiptActions.savePdfToDownloads(context, receiptOrder, bizInfo)
                        }
                        isGeneratingPdf = false
                        if (saved != null) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.msg_pdf_saved, saved.fileName),
                                Toast.LENGTH_LONG,
                            ).show()
                            ReceiptActions.openPdf(context, saved.uri)
                        } else {
                            Toast.makeText(
                                context,
                                context.getString(R.string.msg_pdf_error),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    }
                } else {
                    val fileName = ReceiptActions.buildPdfFileName(receiptOrder)
                    pendingSafFileName = fileName
                    createPdfLauncher.launch(fileName)
                }
            },
            onPrint = { ReceiptActions.printReceipt(context, receiptOrder, bizInfo) },
            onShareWhatsApp = { ReceiptActions.shareToWhatsApp(context, receiptOrder, bizInfo) },
            onDismiss = viewModel::closeReceipt,
        )
    }

    // Delete Order Confirmation Dialog
    orderPendingDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            containerColor = Color.White,
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = RoastedBrown,
                )
            },
            text = {
                Text(
                    text = "${pending.orderNo} (${pending.customerName})\n${stringResource(R.string.dialog_delete_msg)}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmDeleteOrder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosePrimary,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(stringResource(R.string.btn_delete), fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteDialog) {
                    Text(stringResource(R.string.btn_cancel), color = StoneMuted)
                }
            },
        )
    }
}

@Composable
private fun NavTabIcon(
    dest: NavDestination,
    selected: Boolean,
    orderCount: Int,
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.tab == AnviTab.ORDER_BOOK) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = AmberRich,
                    contentColor = Color.White,
                ) {
                    Text(
                        text = orderCount.toString(),
                        maxLines = 1,
                    )
                }
            },
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(dest.labelRes),
            )
        }
    } else {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(dest.labelRes),
        )
    }
}
