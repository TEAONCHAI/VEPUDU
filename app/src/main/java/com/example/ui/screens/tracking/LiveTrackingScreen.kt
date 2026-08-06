package com.example.ui.screens.tracking

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.OrderStatusTrackerComponent
import com.example.ui.screens.orderhistory.RatingDialog
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTrackingScreen(
    orderId: String,
    onNavigateUp: () -> Unit,
    onChatSupport: (String) -> Unit,
    viewModel: TrackingViewModel = viewModel(factory = TrackingViewModel.Factory)
) {
    LaunchedEffect(orderId) {
        viewModel.startTracking(orderId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    
    var showRatingDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }
    
    if (showRatingDialog) {
        RatingDialog(
            onDismiss = { showRatingDialog = false },
            onSubmit = { rating, review ->
                viewModel.submitRating(orderId, rating, review)
                showRatingDialog = false
            }
        )
    }
    
    if (showCancelDialog) {
        CancelOrderDialog(
            onDismiss = { showCancelDialog = false },
            onConfirm = { reason ->
                viewModel.cancelOrder(orderId, reason)
                showCancelDialog = false
            }
        )
    }

    // Interpolated animated LatLng position for smooth real-time rider marker movement
    val animatedLat by animateFloatAsState(
        targetValue = uiState.riderLocation.latitude.toFloat(),
        animationSpec = tween(durationMillis = 1800, easing = LinearEasing),
        label = "riderLat"
    )
    val animatedLng by animateFloatAsState(
        targetValue = uiState.riderLocation.longitude.toFloat(),
        animationSpec = tween(durationMillis = 1800, easing = LinearEasing),
        label = "riderLng"
    )
    val currentRiderLatLng = remember(animatedLat, animatedLng) {
        LatLng(animatedLat.toDouble(), animatedLng.toDouble())
    }

    // Camera position state
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(uiState.riderLocation, 14.5f)
    }
    
    var autoFollowRider by remember { mutableStateOf(true) }

    // Smoothly animate camera when rider updates position if autoFollow is enabled
    LaunchedEffect(currentRiderLatLng, autoFollowRider) {
        if (autoFollowRider) {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(currentRiderLatLng, 15f),
                durationMs = 1200
            )
        }
    }

    // Pulsing animation for active delivery partner marker
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val riderMarkerState = rememberMarkerState(position = currentRiderLatLng)
    LaunchedEffect(currentRiderLatLng) {
        riderMarkerState.position = currentRiderLatLng
    }

    val destinationMarkerState = rememberMarkerState(position = uiState.destinationLocation)
    LaunchedEffect(uiState.destinationLocation) {
        destinationMarkerState.position = uiState.destinationLocation
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Track Order", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateUp,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Animated Google Map View (Top half)
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxWidth()
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isBuildingEnabled = true,
                        isIndoorEnabled = true
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = false,
                        compassEnabled = true,
                        mapToolbarEnabled = false
                    )
                ) {
                    // Outer route outline / casing
                    if (uiState.route.isNotEmpty()) {
                        Polyline(
                            points = uiState.route,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                            width = 16f
                        )
                        Polyline(
                            points = uiState.route,
                            color = MaterialTheme.colorScheme.primary,
                            width = 10f
                        )
                    }

                    // Custom Animated Delivery Partner Marker
                    MarkerComposable(
                        state = riderMarkerState,
                        title = uiState.driverName,
                        snippet = "Delivery Partner (${uiState.eta})"
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(72.dp)
                        ) {
                            // Pulsing aura ring
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha))
                            )
                            // Main pin container
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                tonalElevation = 8.dp,
                                shadowElevation = 8.dp,
                                border = androidx.compose.foundation.BorderStroke(2.5.dp, Color.White),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.TwoWheeler,
                                        contentDescription = "Rider Icon",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Custom Destination Marker
                    MarkerComposable(
                        state = destinationMarkerState,
                        title = "Your Location",
                        snippet = "Delivery Address"
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.error,
                                shadowElevation = 6.dp,
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Destination",
                                        tint = MaterialTheme.colorScheme.onError,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Overlay Status Badge (Top-left of Map)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    shadowElevation = 6.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (uiState.status == "Delivered") MaterialTheme.colorScheme.primary else Color(0xFF10B981))
                        )
                        Text(
                            text = if (uiState.status == "Delivered") "Arrived!" else "Est. Arrival: ${uiState.eta}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Map Floating Action Buttons (Top-right of Map)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Recenter on Rider Button
                    FloatingActionButton(
                        onClick = {
                            autoFollowRider = true
                            coroutineScope.launch {
                                cameraPositionState.animate(
                                    update = CameraUpdateFactory.newLatLngZoom(currentRiderLatLng, 15.5f),
                                    durationMs = 800
                                )
                            }
                        },
                        containerColor = if (autoFollowRider) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (autoFollowRider) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.GpsFixed, contentDescription = "Recenter Rider", modifier = Modifier.size(20.dp))
                    }

                    // Fit Both Markers (Fit Route) Button
                    FloatingActionButton(
                        onClick = {
                            autoFollowRider = false
                            coroutineScope.launch {
                                try {
                                    val bounds = LatLngBounds.builder()
                                        .include(currentRiderLatLng)
                                        .include(uiState.destinationLocation)
                                        .build()
                                    cameraPositionState.animate(
                                        update = CameraUpdateFactory.newLatLngBounds(bounds, 120),
                                        durationMs = 800
                                    )
                                } catch (e: Exception) {
                                    // Fallback
                                }
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = "Fit Route", modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Tracking Info (Bottom half with real-time Firestore OrderStatusTrackerComponent)
            Surface(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Order #${orderId.take(8)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = uiState.status,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    
                    // Real-Time Firestore Order Status Tracker Component
                    OrderStatusTrackerComponent(
                        currentStatus = uiState.status,
                        eta = uiState.eta,
                        isFirestoreConnected = uiState.isFirestoreConnected,
                        lastUpdatedText = uiState.lastUpdatedText,
                        onSimulateStatusUpdate = { newStatus ->
                            viewModel.updateStatusInFirestore(orderId, newStatus)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = uiState.driverName.take(1),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(uiState.driverName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Your Delivery Partner • 4.9 ★", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    
                    if (uiState.status != "Delivered" && uiState.status != "Cancelled") {
                        Button(
                            onClick = { onChatSupport(orderId) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_support_button")
                        ) {
                            Text("Contact Chat Support", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showCancelDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cancel_order_button"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Cancel Order", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    
                    if (uiState.status == "Delivered" && !uiState.hasRated) {
                        Button(
                            onClick = { showRatingDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rate_order_button")
                        ) {
                            Text("Rate your order", fontWeight = FontWeight.Bold)
                        }
                    } else if (uiState.hasRated) {
                        Text(
                            text = "Thank you for rating your delivery!",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun StatusStepper(currentStatus: String) {
    if (currentStatus == "Cancelled") {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Cancelled", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Order Cancelled", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        }
        return
    }

    val statuses = listOf("Confirmed", "Preparing", "Out for Delivery", "Delivered")
    val currentIndex = statuses.indexOf(currentStatus).coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        statuses.forEachIndexed { index, status ->
            val isCompleted = index <= currentIndex
            val isLast = index == statuses.size - 1

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = status,
                    tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .height(2.dp)
                        .background(if (index < currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CancelOrderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedReason by remember { mutableStateOf("") }
    var otherReason by remember { mutableStateOf("") }
    val reasons = listOf("Ordered by mistake", "Taking too long", "Changed my mind", "Other")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cancel Order", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Please select a reason for cancellation:")
                reasons.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                if (selectedReason == "Other") {
                    OutlinedTextField(
                        value = otherReason,
                        onValueChange = { otherReason = it },
                        label = { Text("Please specify") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val reason = if (selectedReason == "Other") otherReason else selectedReason
                    onConfirm(reason)
                },
                enabled = selectedReason.isNotEmpty() && (selectedReason != "Other" || otherReason.isNotBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Cancel Order", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Order")
            }
        }
    )
}

