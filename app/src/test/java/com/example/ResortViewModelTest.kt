package com.example

import com.example.model.DiningCategory
import com.example.model.ResortCatalog
import com.example.viewmodel.PortalMode
import com.example.viewmodel.ResortViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ResortViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial folio calculation matches design totals`() {
        val vm = ResortViewModel()
        val state = vm.uiState.value

        assertEquals(4, state.nightsCount)
        assertEquals(5800, state.roomSubtotal)
        assertEquals(500, state.inclusionsTotal)
        assertEquals(580, state.loyaltyDiscount)
        assertEquals(120, state.ecoMarineLevy)
        assertEquals(5840, state.totalInvestment)
        assertEquals(1450, state.depositDueToday)
    }

    @Test
    fun `toggle inclusion and quick filter updates folio investment`() {
        val vm = ResortViewModel()
        vm.toggleInclusion("inc_catamaran")
        assertEquals(6080, vm.uiState.value.totalInvestment)

        vm.applyQuickDateFilter("Next Weekend")
        assertEquals(2, vm.uiState.value.nightsCount)
        assertEquals(25, vm.uiState.value.checkInDay)
        assertEquals(27, vm.uiState.value.checkOutDay)
    }

    @Test
    fun `dining cart updates and dispatches order to live tracker`() {
        val vm = ResortViewModel()
        assertEquals(2, vm.uiState.value.cartItemCount)
        assertEquals(78, vm.uiState.value.cartTotalPrice)

        val seabass = ResortCatalog.dishes.first { it.id == "dish_seabass" }
        vm.addDishToCart(seabass)
        assertEquals(3, vm.uiState.value.cartItemCount)
        assertEquals(136, vm.uiState.value.cartTotalPrice)

        val dispatched = vm.placeDiningOrder()
        assertTrue(dispatched)
        assertEquals(136, vm.uiState.value.trackedSubtotal)
        assertEquals(2, vm.uiState.value.activeStage)

        vm.selectDiningCategory(DiningCategory.COASTAL_SEAFOOD)
        assertTrue(vm.uiState.value.filteredDishes.any { it.category == DiningCategory.COASTAL_SEAFOOD })
    }

    @Test
    fun `digital suite key unlock and portal mode switch`() {
        val vm = ResortViewModel()
        assertFalse(vm.uiState.value.suiteDoorUnlocked)

        vm.tapDigitalSuiteKey()
        assertTrue(vm.uiState.value.suiteDoorUnlocked)

        vm.setPortalMode(PortalMode.DINE)
        assertEquals(PortalMode.DINE, vm.uiState.value.portalMode)
    }
}
