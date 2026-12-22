package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BizInfo
import com.example.data.OrderEntity
import com.example.data.OrderRepository
import com.example.domain.AnviConstants
import com.example.domain.DashboardSummary
import com.example.domain.FormatUtils
import com.example.domain.OrderCalculator
import com.example.domain.OrderStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AnviTab {
    NEW_ORDER,
    ORDER_BOOK,
    MATERIAL,
    DASHBOARD,
}

data class OrderFormState(
    val editingOrderId: String? = null,
    val editingCreatedAt: Long? = null,
    val orderNo: String = "AF-1001",
    val customerName: String = "",
    val phone: String = "",
    val dateIso: String = FormatUtils.todayIso(),
    val timeSlot: String = "સાંજે",
    val eventType: String = "લગ્ન પ્રસંગ",
    val venue: String = "",
    val flavor: String = AnviConstants.FLAVOR_SALTED,
    val guestsText: String = AnviConstants.DEFAULT_GUESTS.toString(),
    val rateText: String = FormatUtils.formatRate(AnviConstants.DEFAULT_MATERIAL_RATE),
    val advanceText: String = "0",
    val workersText: String = "1",
    val machinesText: String = "1",
    val vehicleCostText: String = AnviConstants.DEFAULT_VEHICLE_COST.toString(),
) {
    val guests: Int get() = guestsText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val rate: Double get() = rateText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val advance: Int get() = advanceText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val workers: Int get() = workersText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val machines: Int get() = machinesText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val vehicleCost: Int get() = vehicleCostText.toIntOrNull()?.coerceAtLeast(0) ?: 0

    val stats: OrderStats
        get() = OrderCalculator.calculateStats(
            guests = guests,
            rate = rate,
            advance = advance,
            flavor = flavor,
            workers = workers,
            machines = machines,
            vehicleCost = vehicleCost,
        )

    fun toOrderEntity(idOverride: String? = null, createdAtOverride: Long? = null): OrderEntity {
        val s = stats
        val mode = if (s.isLumpsum) "lumpsum" else "material"
        return OrderEntity(
            id = idOverride ?: editingOrderId ?: "id_${System.currentTimeMillis()}",
            orderNo = orderNo,
            mode = mode,
            customerName = customerName.trim().ifBlank { "ગ્રાહક" },
            phone = phone.trim(),
            dateIso = dateIso.ifBlank { FormatUtils.todayIso() },
            timeSlot = timeSlot.ifBlank { "સાંજે" },
            eventType = eventType.trim(),
            venue = venue.trim(),
            flavor = flavor,
            guests = s.guests,
            rate = s.rate,
            workers = s.workers,
            machines = s.machines,
            vehicleCost = s.vehicleCost,
            machineCost = s.machineCost,
            opsCost = s.opsCost,
            matCost = s.matCost,
            revenue = s.revenue,
            advance = s.advance,
            balance = s.balance,
            profit = s.profit,
            createdAt = createdAtOverride ?: editingCreatedAt ?: System.currentTimeMillis(),
        )
    }
}

sealed class UiEvent {
    data class ShowMessage(val text: String) : UiEvent()
}

class MainViewModel(
    private val repository: OrderRepository,
) : ViewModel() {

    private val _currentTab = MutableStateFlow(AnviTab.NEW_ORDER)
    val currentTab: StateFlow<AnviTab> = _currentTab.asStateFlow()

    private val _formState = MutableStateFlow(
        OrderFormState(orderNo = repository.getNextOrderNo()),
    )
    val formState: StateFlow<OrderFormState> = _formState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeReceipt = MutableStateFlow<OrderEntity?>(null)
    val activeReceipt: StateFlow<OrderEntity?> = _activeReceipt.asStateFlow()

    private val _orderPendingDelete = MutableStateFlow<OrderEntity?>(null)
    val orderPendingDelete: StateFlow<OrderEntity?> = _orderPendingDelete.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val bizInfo: StateFlow<BizInfo> = repository.bizInfo

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val filteredOrders: StateFlow<List<OrderEntity>> = combine(allOrders, _searchQuery) { orders, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            orders
        } else {
            orders.filter {
                it.customerName.lowercase().contains(q) ||
                    it.phone.lowercase().contains(q) ||
                    it.orderNo.lowercase().contains(q) ||
                    it.venue.lowercase().contains(q)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val dashboardSummary: StateFlow<DashboardSummary> = allOrders
        .map { OrderCalculator.summarizeOrders(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardSummary(),
        )

    fun selectTab(tab: AnviTab) {
        _currentTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCustomerName(value: String) {
        _formState.update { it.copy(customerName = value) }
    }

    fun updatePhone(value: String) {
        val cleaned = value.filter { it.isDigit() || it == ' ' || it == '+' || it == '-' }.take(15)
        _formState.update { it.copy(phone = cleaned) }
    }

    fun updateDateIso(iso: String) {
        _formState.update { it.copy(dateIso = iso) }
    }

    fun updateTimeSlot(slot: String) {
        _formState.update { it.copy(timeSlot = slot) }
    }

    fun updateEventType(eventType: String) {
        _formState.update { it.copy(eventType = eventType) }
    }

    fun updateVenue(venue: String) {
        _formState.update { it.copy(venue = venue) }
    }

    fun updateGuests(text: String) {
        val filtered = text.filter { it.isDigit() }.take(7)
        _formState.update { it.copy(guestsText = filtered) }
    }

    fun updateFlavor(newFlavor: String) {
        _formState.update { current ->
            val currentRate = current.rateText.toDoubleOrNull()
            val updatedRate = when {
                newFlavor == AnviConstants.FLAVOR_LUMPSUM && currentRate == AnviConstants.DEFAULT_MATERIAL_RATE -> {
                    FormatUtils.formatRate(AnviConstants.DEFAULT_LUMPSUM_RATE)
                }
                newFlavor != AnviConstants.FLAVOR_LUMPSUM && currentRate == AnviConstants.DEFAULT_LUMPSUM_RATE -> {
                    FormatUtils.formatRate(AnviConstants.DEFAULT_MATERIAL_RATE)
                }
                else -> current.rateText
            }
            current.copy(flavor = newFlavor, rateText = updatedRate)
        }
    }

    fun updateRate(text: String) {
        val filtered = sanitizeDecimalInput(text)
        _formState.update { it.copy(rateText = filtered) }
    }

    fun updateAdvance(text: String) {
        val filtered = text.filter { it.isDigit() }.take(9)
        _formState.update { it.copy(advanceText = filtered) }
    }

    fun updateWorkers(text: String) {
        val filtered = text.filter { it.isDigit() }.take(4)
        _formState.update { it.copy(workersText = filtered) }
    }

    fun updateMachines(text: String) {
        val filtered = text.filter { it.isDigit() }.take(4)
        _formState.update { it.copy(machinesText = filtered) }
    }

    fun updateVehicleCost(text: String) {
        val filtered = text.filter { it.isDigit() }.take(7)
        _formState.update { it.copy(vehicleCostText = filtered) }
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val out = StringBuilder()
        var hasDot = false
        for (ch in raw) {
            if (ch.isDigit()) {
                out.append(ch)
            } else if (ch == '.' && !hasDot) {
                hasDot = true
                out.append(ch)
            }
        }
        return out.toString().take(8)
    }

    fun resetFormAndGoNew() {
        _formState.value = OrderFormState(orderNo = repository.getNextOrderNo())
        _currentTab.value = AnviTab.NEW_ORDER
    }

    fun editOrder(order: OrderEntity) {
        _formState.value = OrderFormState(
            editingOrderId = order.id,
            editingCreatedAt = order.createdAt,
            orderNo = order.orderNo,
            customerName = if (order.customerName == "ગ્રાહક") "" else order.customerName,
            phone = order.phone,
            dateIso = order.dateIso,
            timeSlot = order.timeSlot,
            eventType = order.eventType.ifBlank { "લગ્ન પ્રસંગ" },
            venue = order.venue,
            flavor = order.flavor,
            guestsText = order.guests.toString(),
            rateText = FormatUtils.formatRate(order.rate),
            advanceText = order.advance.toString(),
            workersText = order.workers.toString(),
            machinesText = order.machines.toString(),
            vehicleCostText = order.vehicleCost.toString(),
        )
        _currentTab.value = AnviTab.NEW_ORDER
    }

    fun previewCurrentReceipt() {
        _activeReceipt.value = _formState.value.toOrderEntity()
    }

    fun openReceipt(order: OrderEntity) {
        _activeReceipt.value = order
    }

    fun closeReceipt() {
        _activeReceipt.value = null
    }

    fun saveOrder() {
        val current = _formState.value
        val isEditing = current.editingOrderId != null
        val order = current.toOrderEntity()

        viewModelScope.launch {
            if (isEditing) {
                repository.updateExistingOrder(order)
                _events.emit(UiEvent.ShowMessage("ઓર્ડર સફળતાપૂર્વક અપડેટ થયો!"))
            } else {
                repository.saveNewOrder(order)
                _events.emit(UiEvent.ShowMessage("ઓર્ડર સફળતાપૂર્વક સેવ થયો!"))
            }
            // Prepare next order number & keep user's receipt open right after save
            _formState.value = OrderFormState(orderNo = repository.getNextOrderNo())
            _activeReceipt.value = order
        }
    }

    fun requestDeleteOrder(order: OrderEntity) {
        _orderPendingDelete.value = order
    }

    fun dismissDeleteDialog() {
        _orderPendingDelete.value = null
    }

    fun confirmDeleteOrder() {
        val order = _orderPendingDelete.value ?: return
        _orderPendingDelete.value = null
        viewModelScope.launch {
            repository.deleteOrder(order.id)
            if (_formState.value.editingOrderId == order.id) {
                _formState.value = OrderFormState(orderNo = repository.getNextOrderNo())
            }
            _events.emit(UiEvent.ShowMessage("ઓર્ડર કાઢી નાખવામાં આવ્યો."))
        }
    }

    fun updateBizPhone(phone: String) {
        repository.updateBizInfo(phone = phone, address = bizInfo.value.address)
    }

    fun updateBizAddress(address: String) {
        repository.updateBizInfo(phone = bizInfo.value.phone, address = address)
    }

    class Factory(private val repository: OrderRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
