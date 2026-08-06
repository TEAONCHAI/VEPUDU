package com.example.ui.screens.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.testTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onNavigateUp: () -> Unit,
    onOrderSuccess: (String) -> Unit,
    viewModel: CheckoutViewModel = viewModel(factory = CheckoutViewModel.Factory),
    couponViewModel: CouponViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val summary by viewModel.orderSummary.collectAsStateWithLifecycle()
    val couponState by couponViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(couponState.discountPercent, couponState.code) {
        viewModel.setDiscount(couponState.discountPercent, couponState.code)
    }
    
    LaunchedEffect(uiState.orderId) {
        uiState.orderId?.let {
            onOrderSuccess(it)
            viewModel.resetState()
        }
    }

    if (uiState.showPaymentGateway) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelPayment() },
            title = { Text("Complete Payment", fontWeight = FontWeight.Bold) },
            text = { 
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pay with ${uiState.paymentMethod}")
                    Text("Total: ₹${String.format("%.2f", summary["total"] ?: 0.0)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("Please enter your card details below to complete the mock transaction.")
                    OutlinedTextField(
                        value = "4111 1111 1111 1111",
                        onValueChange = {},
                        label = { Text("Card Number") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = "12/26",
                            onValueChange = {},
                            label = { Text("Expiry") },
                            modifier = Modifier.weight(1f),
                            enabled = false
                        )
                        OutlinedTextField(
                            value = "123",
                            onValueChange = {},
                            label = { Text("CVV") },
                            modifier = Modifier.weight(1f),
                            enabled = false
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::placeOrder) {
                    Text("Pay Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelPayment() }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total to Pay", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹${String.format("%.2f", summary["total"] ?: 0.0)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Button(
                        onClick = viewModel::initiatePayment,
                        enabled = !uiState.isProcessing,
                        modifier = Modifier.width(150.dp)
                    ) {
                        if (uiState.isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Place Order", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Address Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Delivery Address", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                var showMapPicker by remember { mutableStateOf(false) }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { viewModel.reverseGeocodeCoordinates(37.7749, -122.4194) },
                        modifier = Modifier.testTag("reverse_geocode_button")
                    ) {
                        Text("GPS Pin 📍")
                    }

                    TextButton(
                        onClick = { showMapPicker = true },
                        modifier = Modifier.testTag("pick_on_map_button")
                    ) {
                        Text("Pick on Map 🗺️")
                    }
                }

                if (showMapPicker) {
                    val presetAddresses = listOf(
                        "Home: 742 Evergreen Terrace, Springfield",
                        "Office: 500 Market St, San Francisco, CA",
                        "Gym: 120 Fitness Blvd, San Jose, CA",
                        "San Francisco GPS Pin (37.7749, -122.4194)",
                        "New York GPS Pin (40.7128, -74.0060)"
                    )
                    AlertDialog(
                        onDismissRequest = { showMapPicker = false },
                        title = { Text("Google Places & Geocoding Picker") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Select address or pin location for reverse geocoding:", style = MaterialTheme.typography.bodyMedium)
                                presetAddresses.forEach { preset ->
                                    OutlinedButton(
                                        onClick = {
                                            if (preset.contains("GPS Pin")) {
                                                if (preset.contains("San Francisco")) {
                                                    viewModel.reverseGeocodeCoordinates(37.7749, -122.4194)
                                                } else {
                                                    viewModel.reverseGeocodeCoordinates(40.7128, -74.0060)
                                                }
                                            } else {
                                                viewModel.updateAddress(preset.substringAfter(": ").trim())
                                            }
                                            showMapPicker = false
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(preset, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showMapPicker = false }) {
                                Text("Close")
                            }
                        }
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = uiState.address,
                    onValueChange = { newAddr ->
                        viewModel.updateAddress(newAddr)
                        viewModel.searchPlaces(newAddr)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("address_input"),
                    label = { Text("Search Places or enter address") },
                    trailingIcon = {
                        if (uiState.isSearchingPlaces || uiState.isGeocodingLocation) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("📍", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                )

                if (uiState.placePredictions.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column {
                            uiState.placePredictions.take(4).forEach { prediction ->
                                TextButton(
                                    onClick = { viewModel.selectPlacePrediction(prediction) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            prediction.primaryText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (prediction.secondaryText.isNotEmpty()) {
                                            Text(
                                                prediction.secondaryText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                uiState.selectedLocation?.let { loc ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = "Geocoded Data: Lat: ${String.format("%.4f", loc.latitude)}, Lng: ${String.format("%.4f", loc.longitude)} • ${loc.city}, ${loc.state}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(6.dp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Instructions Section
            Text("Order Instructions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = uiState.instructions,
                onValueChange = viewModel::updateInstructions,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. Leave at door, extra napkins...") }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))


            // Payment Method Section
            Text("Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FilterChip(
                    selected = uiState.paymentMethod == "Stripe",
                    onClick = { viewModel.updatePaymentMethod("Stripe") },
                    label = { Text("Stripe") }
                )
                FilterChip(
                    selected = uiState.paymentMethod == "Razorpay",
                    onClick = { viewModel.updatePaymentMethod("Razorpay") },
                    label = { Text("Razorpay") }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Coupons Section
            Text("Coupons", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                var couponInput by remember { mutableStateOf("") }
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = { couponInput = it },
                    label = { Text("Enter Code (try SAVE20)") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { couponViewModel.applyCoupon(couponInput) }) {
                    Text("Apply")
                }
            }
            if (couponState.message != null) {
                Text(
                    text = couponState.message!!,
                    color = if (couponState.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            uiState.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Tip Section
            Text("Add Tip", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            var showCustomTipDialog by remember { mutableStateOf(false) }
            val tipOptions = listOf(30.0, 50.0, 100.0)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                tipOptions.forEach { tip ->
                    FilterChip(
                        selected = uiState.tipAmount == tip,
                        onClick = { viewModel.setTipAmount(tip) },
                        label = { Text("₹${String.format("%.0f", tip)}") }
                    )
                }
                FilterChip(
                    selected = uiState.tipAmount !in tipOptions && uiState.tipAmount > 0.0,
                    onClick = { showCustomTipDialog = true },
                    label = { 
                        if (uiState.tipAmount !in tipOptions && uiState.tipAmount > 0.0) 
                            Text("₹${String.format("%.2f", uiState.tipAmount)}")
                        else 
                            Text("Custom") 
                    }
                )
            }
            if (showCustomTipDialog) {
                var customTipInput by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showCustomTipDialog = false },
                    title = { Text("Custom Tip") },
                    text = {
                        OutlinedTextField(
                            value = customTipInput,
                            onValueChange = { customTipInput = it },
                            label = { Text("Enter Amount in ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    },
                    confirmButton = {
                        Button(onClick = { 
                            customTipInput.toDoubleOrNull()?.let { viewModel.setTipAmount(it) }
                            showCustomTipDialog = false 
                        }) {
                            Text("Apply")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCustomTipDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Order Summary Section
            Text("Order Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OrderSummaryRow("Subtotal", summary["subtotal"])
            if ((summary["discount"] ?: 0.0) > 0) {
                OrderSummaryRow("Discount", -(summary["discount"] ?: 0.0), color = MaterialTheme.colorScheme.primary)
            }
            OrderSummaryRow("Taxes", summary["tax"])
            OrderSummaryRow("Delivery Fee", summary["delivery"])
            if ((summary["tip"] ?: 0.0) > 0) {
                OrderSummaryRow("Tip", summary["tip"])
            }
        }
    }
}

@Composable
fun OrderSummaryRow(label: String, amount: Double?, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = color)
        Text("₹${String.format("%.2f", amount ?: 0.0)}", color = color, fontWeight = FontWeight.SemiBold)
    }
}
