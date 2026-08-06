package com.example.ui.screens.restaurant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.domain.model.MenuItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantScreen(
    restaurantName: String,
    onNavigateUp: () -> Unit,
    onMenuItemClick: (String) -> Unit,
    viewModel: RestaurantViewModel = viewModel(factory = RestaurantViewModel.Factory)
) {
    val menuItems by viewModel.menuItems.collectAsStateWithLifecycle()
    var selectedDietaryFilter by remember { mutableStateOf("All") }

    val dietaryFilters = listOf("All", "Veg 🌱", "Vegan 🥗", "Gluten-Free 🌾")

    val filteredMenuItems = remember(menuItems, selectedDietaryFilter) {
        when (selectedDietaryFilter) {
            "Veg 🌱" -> menuItems.filter { it.name.contains("Veg", ignoreCase = true) || it.description.contains("Veg", ignoreCase = true) || it.name.contains("Salad", ignoreCase = true) }
            "Vegan 🥗" -> menuItems.filter { it.name.contains("Salad", ignoreCase = true) || it.description.contains("vegan", ignoreCase = true) || it.name.contains("Vegan", ignoreCase = true) }
            "Gluten-Free 🌾" -> menuItems.filter { it.description.contains("gluten", ignoreCase = true) || it.name.contains("Salad", ignoreCase = true) }
            else -> menuItems
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(restaurantName, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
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
            // Dietary Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("dietary_filters_row")
            ) {
                items(dietaryFilters) { filter ->
                    FilterChip(
                        selected = selectedDietaryFilter == filter,
                        onClick = { selectedDietaryFilter = filter },
                        label = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("dietary_filter_$filter")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredMenuItems) { item ->
                    MenuItemCard(
                        menuItem = item,
                        onClick = { onMenuItemClick(item.id) },
                        onAddToCart = { viewModel.addToCart(item) }
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuItemCard(
    menuItem: MenuItem,
    onClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = menuItem.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?q=80&w=200&auto=format&fit=crop" },
                contentDescription = menuItem.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = menuItem.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = menuItem.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "₹${String.format("%.2f", menuItem.price)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onAddToCart,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text("Add", fontWeight = FontWeight.Bold)
            }
        }
    }
}
