package com.example.ui.screens.partner.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyRevenue(val date: String, val revenue: Float)
data class MenuItemPopularity(val name: String, val count: Int)

data class AnalyticsUiState(
    val dailyRevenue: List<DailyRevenue> = emptyList(),
    val popularItems: List<MenuItemPopularity> = emptyList(),
    val totalOrders: Int = 0,
    val totalRevenue: Float = 0f
)

class AnalyticsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        val calendar = Calendar.getInstance()
        val format = SimpleDateFormat("EEE", Locale.getDefault())
        val mockRevenue = mutableListOf<DailyRevenue>()
        
        // Go back 6 days
        calendar.add(Calendar.DAY_OF_YEAR, -6)
        
        val revenues = listOf(150f, 200f, 180f, 300f, 250f, 350f, 400f)
        for (i in 0 until 7) {
            val dayName = format.format(calendar.time)
            mockRevenue.add(DailyRevenue(dayName, revenues[i]))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        val mockPopularItems = listOf(
            MenuItemPopularity("Burger", 120),
            MenuItemPopularity("Pizza", 95),
            MenuItemPopularity("Salad", 40),
            MenuItemPopularity("Fries", 150)
        )

        _uiState.value = AnalyticsUiState(
            dailyRevenue = mockRevenue,
            popularItems = mockPopularItems,
            totalOrders = 345,
            totalRevenue = 1830f
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AnalyticsViewModel() as T
            }
        }
    }
}
