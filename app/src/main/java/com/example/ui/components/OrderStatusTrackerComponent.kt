package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class TrackingStep(
    val key: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

val defaultTrackingSteps = listOf(
    TrackingStep(
        key = "Confirmed",
        title = "Order Confirmed",
        description = "Restaurant received your order",
        icon = Icons.Default.CheckCircle
    ),
    TrackingStep(
        key = "Preparing",
        title = "Preparing",
        description = "Kitchen is cooking your meal",
        icon = Icons.Default.Restaurant
    ),
    TrackingStep(
        key = "Out for Delivery",
        title = "Out for Delivery",
        description = "Courier picked up your order and is en route",
        icon = Icons.Default.DirectionsCar
    ),
    TrackingStep(
        key = "Delivered",
        title = "Delivered",
        description = "Enjoy your food!",
        icon = Icons.Default.Home
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderStatusTrackerComponent(
    currentStatus: String,
    eta: String,
    isFirestoreConnected: Boolean = true,
    lastUpdatedText: String? = null,
    onSimulateStatusUpdate: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val currentIndex = remember(currentStatus) {
        when (currentStatus) {
            "Confirmed" -> 0
            "Preparing" -> 1
            "Out for Delivery" -> 2
            "Delivered" -> 3
            else -> 0
        }
    }

    val isCancelled = currentStatus == "Cancelled"

    val progress by animateFloatAsState(
        targetValue = if (isCancelled) 0f else (currentIndex.toFloat() / (defaultTrackingSteps.size - 1).coerceAtLeast(1)),
        label = "progressAnimation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_status_tracker"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row with Firestore Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = "Real-time sync",
                        tint = if (isFirestoreConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                    Column {
                        Text(
                            text = "Real-Time Tracking",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (lastUpdatedText != null) {
                            Text(
                                text = "Synced: $lastUpdatedText",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                AssistChip(
                    onClick = { },
                    label = {
                        Text(
                            text = if (isFirestoreConnected) "Firestore Live" else "Offline Cache",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isFirestoreConnected) Color(0xFF4CAF50) else Color.Gray)
                        )
                    },
                    modifier = Modifier.testTag("firestore_live_badge")
                )
            }

            // ETA and Main Status Banner
            Surface(
                color = if (isCancelled) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isCancelled) "Order Cancelled" else currentStatus,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCancelled) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (!isCancelled && currentStatus != "Delivered") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Estimated arrival in $eta",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            if (!isCancelled) {
                // Progress Bar
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                // Step-by-Step Stepper
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    defaultTrackingSteps.forEachIndexed { index, step ->
                        val isDone = index < currentIndex
                        val isCurrent = index == currentIndex
                        val isFuture = index > currentIndex

                        val iconColor by animateColorAsState(
                            targetValue = when {
                                isDone || isCurrent -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            },
                            label = "stepColor"
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("step_row_${step.key}")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isDone || isCurrent -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Default.CheckCircle else step.icon,
                                        contentDescription = step.title,
                                        tint = iconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isFuture) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = step.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (isCurrent) {
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text("Active", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            // Developer / Simulation Quick Action Bar
            if (onSimulateStatusUpdate != null && !isCancelled) {
                HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Simulate Firestore Update (Test Mode):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val availableSteps = listOf("Confirmed", "Preparing", "Out for Delivery", "Delivered")
                        availableSteps.forEach { stepName ->
                            OutlinedButton(
                                onClick = { onSimulateStatusUpdate(stepName) },
                                modifier = Modifier.testTag("simulate_step_$stepName"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (currentStatus == stepName) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                            ) {
                                Text(stepName, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
