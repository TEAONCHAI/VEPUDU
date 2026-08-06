package com.example.ui.screens.partner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.BarChart
import com.example.ui.screens.partner.analytics.PartnerAnalyticsScreen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.MenuItem
import com.example.domain.model.Order

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerScreen(
    onLogoutClick: () -> Unit,
    viewModel: PartnerViewModel = viewModel(factory = PartnerViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.printingReceiptOrder != null) {
        val order = uiState.printingReceiptOrder!!
        AlertDialog(
            onDismissRequest = { viewModel.dismissThermalReceipt() },
            title = { Text("POS Thermal Printer Receipt") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("=============================", style = MaterialTheme.typography.labelMedium)
                            Text("       KITCHEN RECEIPT       ", fontWeight = FontWeight.Bold, style = MaterialTheme.colorScheme.onSurfaceVariant.let { MaterialTheme.typography.titleSmall })
                            Text("=============================", style = MaterialTheme.typography.labelMedium)
                            Text("Order ID: #${order.id}")
                            Text("Address: ${order.address}")
                            Text("Payment: ${order.paymentMethod}")
                            Text("-----------------------------")
                            order.items.forEach { cartItem ->
                                Text("${cartItem.quantity}x ${cartItem.name} - ₹${String.format("%.2f", cartItem.price * cartItem.quantity)}")
                            }
                            Text("-----------------------------")
                            Text("Subtotal: ₹${String.format("%.2f", order.subtotal)}")
                            Text("Tax: ₹${String.format("%.2f", order.tax)}")
                            Text("Total: ₹${String.format("%.2f", order.total)}", fontWeight = FontWeight.Bold)
                            Text("=============================")
                            Text("ESC/POS Thermal Status: CONNECTED", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.dismissThermalReceipt() }) {
                    Text("Print Receipt 🖨️")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissThermalReceipt() }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partner Dashboard", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    TextButton(onClick = onLogoutClick) {
                        Text("Logout", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = uiState.currentTab == 0,
                    onClick = { viewModel.setTab(0) },
                    icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Orders") },
                    label = { Text("Orders") }
                )
                NavigationBarItem(
                    selected = uiState.currentTab == 1,
                    onClick = { viewModel.setTab(1) },
                    icon = { Icon(Icons.Default.RestaurantMenu, contentDescription = "Menu") },
                    label = { Text("Menu") }
                )
                NavigationBarItem(
                    selected = uiState.currentTab == 2,
                    onClick = { viewModel.setTab(2) },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Analytics") },
                    label = { Text("Analytics") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Kitchen Pause Banner
            Surface(
                color = if (uiState.isKitchenPaused) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (uiState.isKitchenPaused) "Kitchen Status: PAUSED ⏸️" else "Kitchen Status: OPEN 🟢",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isKitchenPaused) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (uiState.isKitchenPaused) {
                            Text(
                                text = "Pausing new orders for ${uiState.pauseRemainingMinutes} mins",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Switch(
                        checked = !uiState.isKitchenPaused,
                        onCheckedChange = { isOpen ->
                            viewModel.toggleKitchenPause(!isOpen, 30)
                        }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else {
                    when (uiState.currentTab) {
                        0 -> OrdersList(
                            orders = uiState.activeOrders,
                            onUpdateStatus = viewModel::updateOrderStatus,
                            onPrintReceipt = viewModel::showThermalReceipt
                        )
                        1 -> MenuList(
                            menuItems = uiState.menuItems,
                            onToggleAvailability = viewModel::toggleMenuItemAvailability
                        )
                        2 -> PartnerAnalyticsScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersList(
    orders: List<Order>,
    onUpdateStatus: (String, String) -> Unit,
    onPrintReceipt: (Order) -> Unit
) {
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active orders")
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(orders) { order ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Order #${order.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(order.status, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Total: ₹${order.total}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { onPrintReceipt(order) }) {
                                Text("Thermal POS 🖨️", style = MaterialTheme.typography.labelSmall)
                            }

                            when (order.status) {
                                "Pending" -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onUpdateStatus(order.id, "Rejected") }) {
                                            Text("Reject")
                                        }
                                        Button(onClick = { onUpdateStatus(order.id, "Preparing") }) {
                                            Text("Accept")
                                        }
                                    }
                                }
                                "Preparing" -> {
                                    Button(
                                        onClick = { onUpdateStatus(order.id, "Ready for Pickup") }
                                    ) {
                                        Text("Ready for Pickup")
                                    }
                                }
                                "Ready for Pickup" -> {
                                    Text("Waiting for Rider...", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuList(menuItems: List<MenuItem>, onToggleAvailability: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(menuItems) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("₹${item.price}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (item.isAvailable) "Available" else "Out of Stock")
                        Switch(
                            checked = item.isAvailable,
                            onCheckedChange = { onToggleAvailability(item.id) },
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
