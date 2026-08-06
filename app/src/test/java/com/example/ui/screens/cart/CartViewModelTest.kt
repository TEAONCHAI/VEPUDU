package com.example.ui.screens.cart

import com.example.data.repository.CartRepository
import com.example.domain.model.CartItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var cartRepository: CartRepository
    private lateinit var remoteConfigManager: com.example.util.RemoteConfigManager
    private lateinit var viewModel: CartViewModel
    private lateinit var cartItemsFlow: MutableStateFlow<List<CartItem>>
    private lateinit var minimumOrderAmountFlow: MutableStateFlow<Double>

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        cartRepository = mock()
        remoteConfigManager = mock()
        
        cartItemsFlow = MutableStateFlow(emptyList())
        minimumOrderAmountFlow = MutableStateFlow(10.0)
        
        whenever(cartRepository.cartItems).thenReturn(cartItemsFlow)
        whenever(remoteConfigManager.minimumOrderAmount).thenReturn(minimumOrderAmountFlow)
        
        viewModel = CartViewModel(cartRepository, remoteConfigManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cartItems initially returns empty list`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.cartItems.collect {} }
        
        assertEquals(emptyList<CartItem>(), viewModel.cartItems.value)
        
        collectJob.cancel()
    }

    @Test
    fun `cartItems updates when repository updates`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.cartItems.collect {} }
        
        val item = CartItem(
            menuItemId = "1",
            restaurantId = "r1",
            name = "Burger",
            price = 10.0,
            quantity = 2
        )
        cartItemsFlow.value = listOf(item)

        assertEquals(listOf(item), viewModel.cartItems.value)
        
        collectJob.cancel()
    }

    @Test
    fun `totalPrice initially returns 0`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.totalPrice.collect {} }
        
        assertEquals(0.0, viewModel.totalPrice.value, 0.0)
        
        collectJob.cancel()
    }

    @Test
    fun `totalPrice returns 0 when cart is empty`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.totalPrice.collect {} }
        
        cartItemsFlow.value = emptyList()
        assertEquals(0.0, viewModel.totalPrice.value, 0.0)
        
        collectJob.cancel()
    }

    @Test
    fun `totalPrice is calculated correctly with single item`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.totalPrice.collect {} }
        
        val item = CartItem(
            menuItemId = "1",
            restaurantId = "r1",
            name = "Burger",
            price = 10.0,
            quantity = 2
        )
        cartItemsFlow.value = listOf(item)

        assertEquals(20.0, viewModel.totalPrice.value, 0.0)
        
        collectJob.cancel()
    }

    @Test
    fun `totalPrice is calculated correctly with multiple items`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.totalPrice.collect {} }
        
        val item1 = CartItem(
            menuItemId = "1",
            restaurantId = "r1",
            name = "Burger",
            price = 10.0,
            quantity = 2
        )
        val item2 = CartItem(
            menuItemId = "2",
            restaurantId = "r1",
            name = "Fries",
            price = 5.0,
            quantity = 3
        )
        cartItemsFlow.value = listOf(item1, item2)

        assertEquals(35.0, viewModel.totalPrice.value, 0.0)
        
        collectJob.cancel()
    }

    @Test
    fun `totalPrice handles fractional prices correctly`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.totalPrice.collect {} }
        
        val item1 = CartItem(
            menuItemId = "1",
            restaurantId = "r1",
            name = "Pizza",
            price = 12.50,
            quantity = 3
        )
        val item2 = CartItem(
            menuItemId = "2",
            restaurantId = "r1",
            name = "Soda",
            price = 2.25,
            quantity = 4
        )
        cartItemsFlow.value = listOf(item1, item2)

        // (12.50 * 3) + (2.25 * 4) = 37.50 + 9.0 = 46.50
        assertEquals(46.50, viewModel.totalPrice.value, 0.001)
        
        collectJob.cancel()
    }

    @Test
    fun `totalPrice handles zero quantity correctly`() = runTest {
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.totalPrice.collect {} }
        
        val item = CartItem(
            menuItemId = "1",
            restaurantId = "r1",
            name = "Burger",
            price = 10.0,
            quantity = 0
        )
        cartItemsFlow.value = listOf(item)

        assertEquals(0.0, viewModel.totalPrice.value, 0.0)
        
        collectJob.cancel()
    }

    @Test
    fun `updateQuantity calls repository updateQuantity`() = runTest {
        viewModel.updateQuantity("1", 3)
        verify(cartRepository).updateQuantity("1", 3)
    }

    @Test
    fun `updateQuantity with zero calls repository updateQuantity`() = runTest {
        viewModel.updateQuantity("1", 0)
        verify(cartRepository).updateQuantity("1", 0)
    }
}
