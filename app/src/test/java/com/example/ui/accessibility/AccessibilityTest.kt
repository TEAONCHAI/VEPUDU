package com.example.ui.accessibility

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
import com.example.domain.model.Restaurant
import com.example.ui.screens.home.RestaurantCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AccessibilityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun restaurantCard_hasScreenReaderSemantics() {
        val testRestaurant = Restaurant(
            id = "1",
            name = "Test Kitchen",
            imageUrl = "https://example.com/image.jpg",
            cuisine = "Italian",
            rating = 4.5,
            isHomeKitchen = false
        )

        composeTestRule.setContent {
            RestaurantCard(restaurant = testRestaurant, onClick = { _, _ -> })
        }

        // Verify the restaurant name is displayed
        composeTestRule.onNodeWithText("Test Kitchen").assertIsDisplayed()
        
        // Verify the image has a content description for screen readers (WCAG 1.1.1 Non-text Content)
        composeTestRule.onNodeWithContentDescription("Test Kitchen").assertIsDisplayed()

        // Verify the rating icon has a content description
        composeTestRule.onNodeWithContentDescription("Rating").assertIsDisplayed()
        
        // Print semantics tree for debugging if needed
        composeTestRule.onRoot().printToLog("AccessibilityTest")
    }
}
