package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.BookingInclusion
import com.example.model.DiningCategory
import com.example.model.DishItem
import com.example.model.ResortCatalog
import com.example.model.ResortNotification
import com.example.model.Suite
import com.example.model.TrackedOrderLine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PortalMode {
    STAY,
    DINE
}

enum class DeliveryDestinationMode {
    ROOM,
    OUTSIDE
}

data class ToastBannerState(
    val title: String,
    val subtitle: String
)

data class ResortUiState(
    val selectedLocation: String = "Goa / Bali",
    val portalMode: PortalMode = PortalMode.STAY,
    val suites: List<Suite> = ResortCatalog.suites,
    val selectedSuiteId: String = "villa_108",
    val favoriteSuiteIds: Set<String> = emptySet(),
    val guestAdults: Int = 2,
    val guestChildren: Int = 1,
    val selectedMonthIndex: Int = 0, // 0 = October 2024, 1 = November 2024
    val checkInDay: Int = 24,
    val checkOutDay: Int = 28,
    val selectedFilterTag: String = "Full Week (10% VIP Off)",
    val selectedInclusionIds: Set<String> = setOf("inc_wine", "inc_dinner"),
    val selectedPaymentMethod: String = "AGY Sovereign Vault (Centurion ••918)",
    val reservationConfirmed: Boolean = false,
    val confirmedReferenceCode: String? = null,
    // Dining state
    val deliveryMode: DeliveryDestinationMode = DeliveryDestinationMode.ROOM,
    val deliveryRoomLabel: String = "Villa 108 • Royal Ocean Sanctuary",
    val outsideAddressQuery: String = "",
    val selectedDiningCategory: DiningCategory = DiningCategory.CHEF_SPECIALS,
    val cartQuantities: Map<String, Int> = mapOf(
        "dish_biryani" to 1,
        "dish_risotto" to 1
    ),
    val diningSpecialNote: String = "Sunset Pool Deck Table with Linen",
    // Live Order Tracker state
    val activeOrderNumber: String = "#AGY-8492",
    val activeStage: Int = 2,
    val countdownSeconds: Int = 14 * 60,
    val trackedOrderItems: List<TrackedOrderLine> = listOf(
        TrackedOrderLine(1, "Royal Dum Gosht Biryani", "Aged Basmati, Slow-Braised Lamb, Saffron Foil", 58),
        TrackedOrderLine(1, "Smoked Saffron Risotto", "Acquerello Carnaroli, Morel Jus, Gold Leaf", 46),
        TrackedOrderLine(2, "Artisanal Botanical Elixirs", "Lemongrass, Wild Kaffir, Smoked Sea Salt", 20)
    ),
    val orderDetailsExpanded: Boolean = true,
    // VIP & Butler state
    val suiteDoorUnlocked: Boolean = false,
    val notifications: List<ResortNotification> = ResortCatalog.initialNotifications,
    val butlerChatHistory: List<Pair<Boolean, String>> = listOf(
        false to "Good evening, Lord Sterling. Villa 108's infinity pool is heated to 30°C and your chilled Krug cuvée awaits."
    ),
    val toastBanner: ToastBannerState? = null
) {
    val selectedSuite: Suite
        get() = suites.firstOrNull { it.id == selectedSuiteId } ?: suites.first()

    val nightsCount: Int
        get() = (checkOutDay - checkInDay).coerceAtLeast(1)

    val totalGuests: Int
        get() = guestAdults + guestChildren

    val occupancyLabel: String
        get() = buildString {
            append("$guestAdults Adult")
            if (guestAdults != 1) append("s")
            if (guestChildren > 0) {
                append(", $guestChildren Child")
                if (guestChildren > 1) append("ren")
            }
        }

    val monthTitle: String
        get() = if (selectedMonthIndex == 0) "October 2024" else "November 2024"

    val shortMonthName: String
        get() = if (selectedMonthIndex == 0) "Oct" else "Nov"

    val dateRangeLabel: String
        get() = "$shortMonthName $checkInDay — $shortMonthName $checkOutDay"

    val roomSubtotal: Int
        get() = selectedSuite.pricePerNight * nightsCount

    val inclusionsTotal: Int
        get() = ResortCatalog.bookingInclusions
            .filter { selectedInclusionIds.contains(it.id) }
            .sumOf { it.price }

    val loyaltyDiscount: Int
        get() = (roomSubtotal * 0.10).toInt()

    val ecoMarineLevy: Int = 120

    val totalInvestment: Int
        get() = roomSubtotal + inclusionsTotal - loyaltyDiscount + ecoMarineLevy

    val depositDueToday: Int
        get() = selectedSuite.pricePerNight

    val cartItemCount: Int
        get() = cartQuantities.values.sum()

    val cartTotalPrice: Int
        get() = cartQuantities.entries.sumOf { (id, qty) ->
            val dish = ResortCatalog.dishes.firstOrNull { it.id == id }
            (dish?.price ?: 0) * qty
        }

    val filteredDishes: List<DishItem>
        get() = if (selectedDiningCategory == DiningCategory.CHEF_SPECIALS) {
            ResortCatalog.dishes.filter { it.category == DiningCategory.CHEF_SPECIALS }
        } else {
            val primary = ResortCatalog.dishes.filter { it.category == selectedDiningCategory }
            val secondary = ResortCatalog.dishes.filter { it.category == DiningCategory.CHEF_SPECIALS }
            (primary + secondary).take(4)
        }

    val trackedSubtotal: Int
        get() = trackedOrderItems.sumOf { it.totalPrice }

    val trackedServiceFee: Int
        get() = (trackedSubtotal * 0.10).toInt()

    val trackedFolioTotal: Int
        get() = trackedSubtotal + trackedServiceFee

    val unreadNotificationCount: Int
        get() = notifications.count { it.unread }
}

class ResortViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ResortUiState())
    val uiState: StateFlow<ResortUiState> = _uiState.asStateFlow()

    init {
        startCountdownTicker()
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    if (state.countdownSeconds > 0) {
                        state.copy(countdownSeconds = state.countdownSeconds - 1)
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun setPortalMode(mode: PortalMode) {
        _uiState.update { it.copy(portalMode = mode) }
    }

    fun toggleLocation() {
        _uiState.update { state ->
            val next = when (state.selectedLocation) {
                "Goa / Bali" -> "Goa Sanctuary"
                "Goa Sanctuary" -> "Bali Sanctuary"
                else -> "Goa / Bali"
            }
            state.copy(selectedLocation = next)
        }
    }

    fun selectSuite(suiteId: String) {
        _uiState.update { it.copy(selectedSuiteId = suiteId) }
    }

    fun toggleFavoriteSuite(suiteId: String) {
        _uiState.update { state ->
            val updated = state.favoriteSuiteIds.toMutableSet()
            val added = if (updated.contains(suiteId)) {
                updated.remove(suiteId)
                false
            } else {
                updated.add(suiteId)
                true
            }
            val suiteName = state.suites.firstOrNull { it.id == suiteId }?.shortName ?: "Suite"
            state.copy(
                favoriteSuiteIds = updated,
                toastBanner = ToastBannerState(
                    title = if (added) "Saved to Sanctuary Wishlist" else "Removed from Wishlist",
                    subtitle = "$suiteName ${if (added) "added to" else "removed from"} your private collection."
                )
            )
        }
    }

    fun adjustGuests(delta: Int) {
        _uiState.update { state ->
            val total = state.totalGuests + delta
            if (total < 1 || total > 6) return@update state
            if (delta > 0) {
                if (state.guestAdults < 4) state.copy(guestAdults = state.guestAdults + 1)
                else state.copy(guestChildren = state.guestChildren + 1)
            } else {
                if (state.guestChildren > 0) state.copy(guestChildren = state.guestChildren - 1)
                else state.copy(guestAdults = (state.guestAdults - 1).coerceAtLeast(1))
            }
        }
    }

    fun cycleSuiteTier() {
        _uiState.update { state ->
            val ids = state.suites.map { it.id }
            val currentIdx = ids.indexOf(state.selectedSuiteId).coerceAtLeast(0)
            val nextId = ids[(currentIdx + 1) % ids.size]
            state.copy(selectedSuiteId = nextId)
        }
    }

    fun switchMonth(delta: Int) {
        _uiState.update { state ->
            val nextMonth = (state.selectedMonthIndex + delta).coerceIn(0, 1)
            state.copy(selectedMonthIndex = nextMonth)
        }
    }

    fun selectCalendarDay(day: Int) {
        if (day < 21 && _uiState.value.selectedMonthIndex == 0) return
        _uiState.update { state ->
            // Toggle between setting check-in/check-out cleanly
            if (day <= state.checkInDay || (state.checkOutDay - state.checkInDay) >= 7 || day == state.checkOutDay) {
                val nextOut = (day + 3).coerceAtMost(31)
                state.copy(checkInDay = day, checkOutDay = nextOut.coerceAtLeast(day + 1))
            } else {
                state.copy(checkOutDay = day)
            }
        }
    }

    fun applyQuickDateFilter(filterName: String) {
        _uiState.update { state ->
            when (filterName) {
                "Next Weekend" -> state.copy(
                    selectedFilterTag = filterName,
                    selectedMonthIndex = 0,
                    checkInDay = 25,
                    checkOutDay = 27
                )
                "Full Week (10% VIP Off)" -> state.copy(
                    selectedFilterTag = filterName,
                    selectedMonthIndex = 0,
                    checkInDay = 24,
                    checkOutDay = 28
                )
                else -> state.copy(
                    selectedFilterTag = filterName,
                    selectedMonthIndex = 1,
                    checkInDay = 21,
                    checkOutDay = 25
                )
            }
        }
    }

    fun toggleInclusion(inclusionId: String) {
        _uiState.update { state ->
            val updated = state.selectedInclusionIds.toMutableSet()
            if (updated.contains(inclusionId)) updated.remove(inclusionId)
            else updated.add(inclusionId)
            state.copy(selectedInclusionIds = updated)
        }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun confirmReservation() {
        _uiState.update { state ->
            state.copy(
                reservationConfirmed = true,
                confirmedReferenceCode = "AGY-${state.selectedSuite.suiteNumber}-VIP",
                toastBanner = ToastBannerState(
                    title = "Villa ${state.selectedSuite.suiteNumber} Locked",
                    subtitle = "24/7 Butler dispatch notification sent to Julian Vance."
                )
            )
        }
    }

    fun dismissReservationDialog() {
        _uiState.update { it.copy(reservationConfirmed = false) }
    }

    // Dining actions
    fun setDeliveryMode(mode: DeliveryDestinationMode) {
        _uiState.update { it.copy(deliveryMode = mode) }
    }

    fun updateOutsideAddress(query: String) {
        _uiState.update { it.copy(outsideAddressQuery = query) }
    }

    fun cycleDeliveryRoom() {
        _uiState.update { state ->
            val options = listOf(
                "Villa 108 • Royal Ocean Sanctuary",
                "Pavilion 204 • Emerald Lagoon",
                "Penthouse 501 • Rooftop Crown"
            )
            val idx = options.indexOf(state.deliveryRoomLabel)
            state.copy(deliveryRoomLabel = options[(idx + 1) % options.size])
        }
    }

    fun selectDiningCategory(category: DiningCategory) {
        _uiState.update { it.copy(selectedDiningCategory = category) }
    }

    fun addDishToCart(dish: DishItem) {
        _uiState.update { state ->
            val updated = state.cartQuantities.toMutableMap()
            updated[dish.id] = (updated[dish.id] ?: 0) + 1
            state.copy(
                cartQuantities = updated,
                toastBanner = ToastBannerState(
                    title = "${dish.name} Added",
                    subtitle = "${updated.values.sum()} items in your in-suite order"
                )
            )
        }
    }

    fun updateDishQuantity(dishId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.cartQuantities.toMutableMap()
            val next = (updated[dishId] ?: 0) + delta
            if (next <= 0) updated.remove(dishId) else updated[dishId] = next
            state.copy(cartQuantities = updated)
        }
    }

    fun updateDiningNote(note: String) {
        _uiState.update { it.copy(diningSpecialNote = note) }
    }

    fun placeDiningOrder(): Boolean {
        val current = _uiState.value
        if (current.cartQuantities.isEmpty()) return false
        val newLines = current.cartQuantities.entries.mapNotNull { (id, qty) ->
            val dish = ResortCatalog.dishes.firstOrNull { it.id == id } ?: return@mapNotNull null
            TrackedOrderLine(
                quantity = qty,
                title = dish.name,
                subtitle = dish.description,
                totalPrice = dish.price * qty
            )
        }
        _uiState.update { state ->
            state.copy(
                activeOrderNumber = "#AGY-${8500 + (state.cartItemCount % 99)}",
                activeStage = 2,
                countdownSeconds = 18 * 60,
                trackedOrderItems = newLines,
                toastBanner = ToastBannerState(
                    title = "In-Suite Order Dispatched",
                    subtitle = "Master Chef has received your culinary selection."
                )
            )
        }
        return true
    }

    // Order Status actions
    fun toggleOrderAccordion() {
        _uiState.update { it.copy(orderDetailsExpanded = !it.orderDetailsExpanded) }
    }

    fun advanceOrderStage(stage: Int) {
        _uiState.update { state ->
            state.copy(
                activeStage = stage.coerceIn(1, 4),
                toastBanner = ToastBannerState(
                    title = "Concierge Sequence Updated",
                    subtitle = ResortCatalog.orderStages.first { it.stageNumber == stage.coerceIn(1, 4) }.title
                )
            )
        }
    }

    fun requestDiningTablePlacement() {
        _uiState.update { state ->
            state.copy(
                toastBanner = ToastBannerState(
                    title = "Table Placement Scheduled",
                    subtitle = "Julian Vance is preparing your ${state.diningSpecialNote}."
                )
            )
        }
    }

    // VIP & Butler actions
    fun tapDigitalSuiteKey() {
        _uiState.update { state ->
            state.copy(
                suiteDoorUnlocked = true,
                toastBanner = ToastBannerState(
                    title = "Villa ${state.selectedSuite.suiteNumber} Unlocked",
                    subtitle = "NFC encrypted handshake verified successfully."
                )
            )
        }
    }

    fun summonButler() {
        _uiState.update {
            it.copy(
                toastBanner = ToastBannerState(
                    title = "Butler Notified",
                    subtitle = "Julian Vance has received your priority beacon."
                )
            )
        }
    }

    fun requestButlerService(serviceTitle: String) {
        _uiState.update {
            it.copy(
                toastBanner = ToastBannerState(
                    title = "$serviceTitle Requested",
                    subtitle = "Your request has been dispatched to Julian Vance."
                )
            )
        }
    }

    fun sendButlerMessage(message: String) {
        if (message.isBlank()) return
        _uiState.update { state ->
            val updated = state.butlerChatHistory + (true to message.trim()) +
                (false to "Right away, Lord Sterling. I am arranging \"$message\" for Villa ${state.selectedSuite.suiteNumber} immediately.")
            state.copy(butlerChatHistory = updated)
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(unread = false) })
        }
    }

    fun showToast(title: String, subtitle: String) {
        _uiState.update { it.copy(toastBanner = ToastBannerState(title, subtitle)) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastBanner = null) }
    }
}
