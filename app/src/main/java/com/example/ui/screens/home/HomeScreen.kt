package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Language
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.Restaurant
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.delay
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import com.example.R
import coil.compose.AsyncImage
import com.example.ui.components.VepuduLogoBadge


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
    onLogoutClick: () -> Unit = {},
    onRestaurantClick: (String, String) -> Unit = { _, _ -> },
    onCartClick: () -> Unit = {},
    onOrderHistoryClick: () -> Unit = {}
    , onProfileClick: () -> Unit = {}
) {
    val restaurants by viewModel.uiState.collectAsStateWithLifecycle()
    val isHomeKitchen by viewModel.isHomeKitchenFilter.collectAsStateWithLifecycle()
    val isVegan by viewModel.isVeganFilter.collectAsStateWithLifecycle()
    val isGlutenFree by viewModel.isGlutenFreeFilter.collectAsStateWithLifecycle()
    val isKeto by viewModel.isKetoFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cuisines by viewModel.cuisines.collectAsStateWithLifecycle()
    val selectedCuisine by viewModel.selectedCuisine.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val promotionalBannerUrl by viewModel.promotionalBannerUrl.collectAsStateWithLifecycle()
    var languageMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VepuduLogoBadge(size = 38.dp, showSubtitle = false)
                        Column {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Authentic Indian Fried Snacks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    Box {
                        IconButton(onClick = { languageMenuExpanded = true }) {
                            Icon(Icons.Default.Language, contentDescription = "Language")
                        }
                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "en") "English (Selected)" else "English") },
                                onClick = {
                                    viewModel.setLanguage("en")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "es") "Español (Selected)" else "Español") },
                                onClick = {
                                    viewModel.setLanguage("es")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "fr") "Français (Selected)" else "Français") },
                                onClick = {
                                    viewModel.setLanguage("fr")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "te") "తెలుగు (Telugu - Selected)" else "తెలుగు (Telugu)") },
                                onClick = {
                                    viewModel.setLanguage("te")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "kn") "ಕನ್ನಡ (Kannada - Selected)" else "ಕನ್ನಡ (Kannada)") },
                                onClick = {
                                    viewModel.setLanguage("kn")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "hi") "हिन्दी (Hindi - Selected)" else "हिन्दी (Hindi)") },
                                onClick = {
                                    viewModel.setLanguage("hi")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "ta") "தமிழ் (Tamil - Selected)" else "தமிழ் (Tamil)") },
                                onClick = {
                                    viewModel.setLanguage("ta")
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (currentLanguage == "ml") "മലയാളം (Malayalam - Selected)" else "മലയാളം (Malayalam)") },
                                onClick = {
                                    viewModel.setLanguage("ml")
                                    languageMenuExpanded = false
                                }
                            )
                        }
                    }
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                    IconButton(onClick = onOrderHistoryClick) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Order History")
                    }
                    TextButton(onClick = onLogoutClick) {
                        Text("Logout", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCartClick) {
                Icon(Icons.Default.ShoppingCart, contentDescription = "View Cart")
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isExpanded = maxWidth > 600.dp
            
            Column(modifier = Modifier.fillMaxSize()) {
                PromotionsCarousel(promotionalBannerUrl = promotionalBannerUrl)
                Spacer(modifier = Modifier.height(16.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search by name...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )

                // Toggle Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !isHomeKitchen,
                        onClick = { viewModel.setHomeKitchenFilter(false) },
                        label = { Text("Restaurants") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    FilterChip(
                        selected = isHomeKitchen,
                        onClick = { viewModel.setHomeKitchenFilter(true) },
                        label = { Text("Home Kitchens") }
                    )
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 0.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = isVegan,
                        onClick = { viewModel.toggleVeganFilter() },
                        label = { Text("Vegan") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    FilterChip(
                        selected = isGlutenFree,
                        onClick = { viewModel.toggleGlutenFreeFilter() },
                        label = { Text("Gluten-Free") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    FilterChip(
                        selected = isKeto,
                        onClick = { viewModel.toggleKetoFilter() },
                        label = { Text("Keto") }
                    )
                }

                if (cuisines.isNotEmpty()) {
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCuisine == null,
                                onClick = { viewModel.setSelectedCuisine(null) },
                                label = { Text("All") }
                            )
                        }
                        items(cuisines) { cuisine ->
                            FilterChip(
                                selected = selectedCuisine == cuisine,
                                onClick = { viewModel.setSelectedCuisine(cuisine) },
                                label = { Text(cuisine) }
                            )
                        }
                    }
                }

                // Adaptive layout
                if (isExpanded) {
                    // Tablet layout
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            RestaurantList(restaurants, onRestaurantClick)
                        }
                        Box(modifier = Modifier.weight(1f).padding(16.dp), contentAlignment = Alignment.Center) {
                            Text("Select an item to see details", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                } else {
                    // Phone layout
                    RestaurantList(restaurants, onRestaurantClick)
                }
            }
        }
    }
}


@Composable
fun RestaurantList(restaurants: List<Restaurant>, onRestaurantClick: (String, String) -> Unit) {
    if (restaurants.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No options available.", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(restaurants) { restaurant ->
                RestaurantCard(restaurant, onRestaurantClick)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantCard(restaurant: Restaurant, onClick: (String, String) -> Unit) {
    Card(
        onClick = { onClick(restaurant.id, restaurant.name) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            AsyncImage(
                model = restaurant.imageUrl,
                contentDescription = restaurant.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = restaurant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = restaurant.rating.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = restaurant.cuisine,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("•", color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "₹30 Delivery",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

data class Promotion(val title: String, val subtitle: String, val color: Color)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PromotionsCarousel(promotionalBannerUrl: String? = null) {
    if (promotionalBannerUrl != null) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            AsyncImage(
                model = promotionalBannerUrl,
                contentDescription = "Promotional Banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    } else {
        val promotions = listOf(
            Promotion("50% Off First Order", "Use code: WELCOME50", MaterialTheme.colorScheme.primaryContainer),
            Promotion("Free Delivery", "On orders over ₹200", MaterialTheme.colorScheme.secondaryContainer),
            Promotion("Special Snack Offer", "Buy 1 Get 1 Free on Vepudu Specials", MaterialTheme.colorScheme.tertiaryContainer)
        )
        
        val pagerState = rememberPagerState(pageCount = { promotions.size })
        
        LaunchedEffect(pagerState) {
            while (true) {
                delay(3000)
                val nextPage = (pagerState.currentPage + 1) % promotions.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
        
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(160.dp),
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 16.dp
        ) { page ->
            val promo = promotions[page]
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = promo.color),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = promo.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = promo.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
