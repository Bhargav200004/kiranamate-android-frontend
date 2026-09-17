package com.example.kiranamate_android_frontend.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.item.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

// ─────────────────────────────────────────────────────────────────────────────
// State
// ─────────────────────────────────────────────────────────────────────────────

val dummyItems = listOf(
    Item("1", "Basmati Rice", "Premium aged basmati rice", 120.50, 5.0, QuantityTypeEnum.KILOGRAM, true, "user123", "2026-09-17T08:00:00Z", "2026-09-17T08:00:00Z"),
    Item("2", "Whole Wheat Flour", null, 45.00, 10.0, QuantityTypeEnum.KILOGRAM, true, "user123", "2026-09-16T10:30:00Z", "2026-09-16T10:30:00Z"),
    Item("3", "Organic Eggs", "Farm fresh brown eggs", 80.00, 1.0, QuantityTypeEnum.DOZEN, false, "user456", "2026-09-15T14:20:00Z", "2026-09-15T14:20:00Z"),
    Item("4", "Sunflower Oil", "Refined cooking oil", 150.00, 2.0, QuantityTypeEnum.LITER, true, "user123", "2026-09-14T09:15:00Z", "2026-09-14T09:15:00Z"),
    Item("5", "Table Salt", "Iodized salt", 25.00, 500.0, QuantityTypeEnum.GRAM, false, "user789", "2026-09-13T11:45:00Z", "2026-09-13T11:45:00Z"),
    Item("6", "Granulated Sugar", null, 40.00, 1.0, QuantityTypeEnum.KILOGRAM, true, "user123", "2026-09-12T16:05:00Z", "2026-09-12T16:05:00Z"),
    Item("7", "Fresh Milk", "Full cream cow milk", 66.00, 1.5, QuantityTypeEnum.LITER, true, "user456", "2026-09-11T07:30:00Z", "2026-09-11T07:30:00Z"),
    Item("8", "Toor Dal", "Yellow pigeon peas", 160.00, 1.0, QuantityTypeEnum.KILOGRAM, false, "user789", "2026-09-10T12:00:00Z", "2026-09-10T12:00:00Z"),
    Item("9", "Green Tea Bags", "Rich in antioxidants", 145.00, 1.0, QuantityTypeEnum.PIECE, true, "user123", "2026-09-09T08:25:00Z", "2026-09-09T08:25:00Z"),
    Item("10", "Bottled Water", null, 20.00, 500.0, QuantityTypeEnum.MILLILITER, false, "user456", "2026-09-08T15:10:00Z", "2026-09-08T15:10:00Z"),

    Item("11", "Red Apples", "Sweet Washington apples", 200.00, 1.0, QuantityTypeEnum.KILOGRAM, true, "user123", "2026-09-07T10:00:00Z", "2026-09-07T10:00:00Z"),
    Item("12", "Bananas", null, 60.00, 1.0, QuantityTypeEnum.HALFDOZEN, false, "user789", "2026-09-06T09:40:00Z", "2026-09-06T09:40:00Z"),
    Item("13", "Potatoes", "Locally sourced", 30.00, 2.0, QuantityTypeEnum.KILOGRAM, true, "user123", "2026-09-05T13:50:00Z", "2026-09-05T13:50:00Z"),
    Item("14", "Onions", null, 40.00, 3.0, QuantityTypeEnum.KILOGRAM, true, "user456", "2026-09-04T11:20:00Z", "2026-09-04T11:20:00Z"),
    Item("15", "Garlic", "Fresh garlic bulbs", 10.00, 250.0, QuantityTypeEnum.GRAM, false, "user123", "2026-09-03T14:30:00Z", "2026-09-03T14:30:00Z"),
    Item("16", "Ginger", null, 15.00, 100.0, QuantityTypeEnum.GRAM, true, "user789", "2026-09-02T16:15:00Z", "2026-09-02T16:15:00Z"),
    Item("17", "Coriander Bundle", "Freshly picked", 15.00, 1.0, QuantityTypeEnum.OTHER, false, "user123", "2026-09-01T08:05:00Z", "2026-09-01T08:05:00Z"),
    Item("18", "Tomatoes", "Hybrid red tomatoes", 50.00, 1.5, QuantityTypeEnum.KILOGRAM, true, "user456", "2026-08-31T09:55:00Z", "2026-08-31T09:55:00Z"),
    Item("19", "Cumin Seeds", "Jeera whole", 85.00, 200.0, QuantityTypeEnum.GRAM, true, "user123", "2026-08-30T10:45:00Z", "2026-08-30T10:45:00Z"),
    Item("20", "Turmeric Powder", null, 45.00, 250.0, QuantityTypeEnum.GRAM, false, "user789", "2026-08-29T12:35:00Z", "2026-08-29T12:35:00Z"),

    Item("21", "Red Chili Powder", "Spicy dark red chili", 65.00, 250.0, QuantityTypeEnum.GRAM, true, "user123", "2026-08-28T14:10:00Z", "2026-08-28T14:10:00Z"),
    Item("22", "Coffee Beans", "Roasted Arabica beans", 350.00, 500.0, QuantityTypeEnum.GRAM, false, "user456", "2026-08-27T15:25:00Z", "2026-08-27T15:25:00Z"),
    Item("23", "Digestive Biscuits", null, 40.00, 1.0, QuantityTypeEnum.PIECE, true, "user123", "2026-08-26T08:50:00Z", "2026-08-26T08:50:00Z"),
    Item("24", "Dishwashing Liquid", "Lemon breeze scent", 99.00, 750.0, QuantityTypeEnum.MILLILITER, true, "user789", "2026-08-25T11:00:00Z", "2026-08-25T11:00:00Z"),
    Item("25", "Laundry Detergent", "Front load matic", 450.00, 2.0, QuantityTypeEnum.KILOGRAM, false, "user123", "2026-08-24T13:40:00Z", "2026-08-24T13:40:00Z"),
    Item("26", "Bathing Soap", null, 35.00, 1.0, QuantityTypeEnum.PIECE, true, "user456", "2026-08-23T09:15:00Z", "2026-08-23T09:15:00Z"),
    Item("27", "Toothpaste", "Cavity protection", 85.00, 150.0, QuantityTypeEnum.GRAM, true, "user123", "2026-08-22T10:30:00Z", "2026-08-22T10:30:00Z"),
    Item("28", "Shampoo", "Anti-dandruff formula", 180.00, 340.0, QuantityTypeEnum.MILLILITER, false, "user789", "2026-08-21T16:50:00Z", "2026-08-21T16:50:00Z"),
    Item("29", "Brown Bread", "100% whole wheat", 55.00, 1.0, QuantityTypeEnum.PIECE, true, "user123", "2026-08-20T07:20:00Z", "2026-08-20T07:20:00Z"),
    Item("30", "Butter", "Salted table butter", 260.00, 500.0, QuantityTypeEnum.GRAM, false, "user456", "2026-08-19T14:05:00Z", "2026-08-19T14:05:00Z")
)

data class ItemListUiState(
    // ── List ──────────────────────────────────────────────────────────────────
    val isLoading: Boolean  = true,
    val items: List<Item>   =  emptyList(),
    val error: String?      = null,
    val sessionExpired: Boolean = false,

    // ── Bottom sheet ──────────────────────────────────────────────────────────
    val showSheet: Boolean  = false,
    /** null = Add mode, non-null = Edit mode. */
    val editingItem: Item?  = null,

    // ── Form fields ───────────────────────────────────────────────────────────
    val formName: String        = "",
    val formDescription: String = "",
    val formPrice: String       = "",
    val formQuantity: String    = "",
    val formError: String?      = null,
    val isFormSubmitting: Boolean = false,

    // ── Delete dialog ─────────────────────────────────────────────────────────
    val showDeleteDialog: Boolean = false,
    val pendingDeleteItem: Item?  = null
) {
    val isAddMode: Boolean get() = editingItem == null
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(FlowPreview::class)
@HiltViewModel
class ItemListViewModel @Inject constructor(
    private val itemRepository: ItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ItemListUiState())
    val uiState: StateFlow<ItemListUiState> = _uiState.asStateFlow()

    /** Search query — debounced 200 ms so filtering doesn't fire on every keystroke. */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** Client-side filtered list. Never triggers a network call. */
    val filteredItems: StateFlow<List<Item>> =
        combine(
            _uiState,
            _searchQuery.debounce(200.milliseconds)
        ) { state, query ->
            if (query.isBlank()) state.items
            else state.items.filter { item ->
                item.itemName.contains(query, ignoreCase = true) ||
                item.itemDescription?.contains(query, ignoreCase = true) == true
            }
        }.stateIn(
            scope   = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ── Init: single load on creation ─────────────────────────────────────────
    init { loadItems() }

    // ═══════════════════════════════════════════════════════════════════════════
    // List operations
    // ═══════════════════════════════════════════════════════════════════════════

    fun loadItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            delay(2000L.milliseconds)

//            _uiState.update { it.copy(isLoading = false, error = null , items = dummyItems) }

            itemRepository.getItems()
                .onSuccess { items ->
                    _uiState.update { it.copy(isLoading = false, items = items) }
                }
                .onFailure { e ->
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update {
                        it.copy(
                            isLoading      = false,
                            error          = if (is401) "Session expired." else e.localizedMessage ?: "Failed to load items.",
                            sessionExpired  = is401
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }
    fun clearError()                       { _uiState.update { it.copy(error = null) } }
    fun onSessionExpiredHandled()          { _uiState.update { it.copy(sessionExpired = false) } }

    // ═══════════════════════════════════════════════════════════════════════════
    // Bottom sheet — Add / Edit
    // ═══════════════════════════════════════════════════════════════════════════

    /** Open sheet in Add mode with blank form. */
    fun openAddSheet() {
        _uiState.update {
            it.copy(
                showSheet       = true,
                editingItem     = null,
                formName        = "",
                formDescription = "",
                formPrice       = "",
                formQuantity    = "",
                formError       = null
            )
        }
    }

    /** Open sheet in Edit mode pre-filled with [item]. */
    fun openEditSheet(item: Item) {
        _uiState.update {
            it.copy(
                showSheet       = true,
                editingItem     = item,
                formName        = item.itemName,
                formDescription = item.itemDescription ?: "",
                formPrice       = item.priceDisplay,
                formQuantity    = item.itemQuantity.toString(),
                formError       = null
            )
        }
    }

    fun closeSheet() {
        _uiState.update { it.copy(showSheet = false, editingItem = null, formError = null) }
    }

    // ── Form field updaters ───────────────────────────────────────────────────

    fun onFormNameChange(v: String)        { _uiState.update { it.copy(formName = v) } }
    fun onFormDescriptionChange(v: String) { _uiState.update { it.copy(formDescription = v) } }
    fun onFormPriceChange(v: String)       { _uiState.update { it.copy(formPrice = v) } }
    fun onFormQuantityChange(v: String)    { _uiState.update { it.copy(formQuantity = v) } }

    // ── Submit (Add or Edit) ──────────────────────────────────────────────────

    fun submitForm() {
        val state    = _uiState.value
        val price    = state.formPrice.toDoubleOrNull()
        val quantity = state.formQuantity.toDoubleOrNull()

        when {
            state.formName.isBlank() -> {
                _uiState.update { it.copy(formError = "Item name is required.") }; return
            }
            price == null || price <= 0 -> {
                _uiState.update { it.copy(formError = "Enter a valid price greater than 0.") }; return
            }
            quantity == null || quantity <= 0 -> {
                _uiState.update { it.copy(formError = "Enter a valid quantity greater than 0.") }; return
            }
        }

        if (state.isAddMode) addItem(state, price, quantity)
        else updateItem(state, price, quantity)
    }

    private fun addItem(state: ItemListUiState, price: Double, quantity: Double , itemQuantityType : QuantityTypeEnum = QuantityTypeEnum.OTHER) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            itemRepository.createItem(
                name        = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price       = price,
                quantity    = quantity,
                itemQuantityType = itemQuantityType
            ).onSuccess { newItem ->
                // Optimistic: prepend to local list — no GET call needed
                _uiState.update { it.copy(
                    isFormSubmitting = false,
                    showSheet        = false,
                    items            = listOf(newItem) + it.items
                )}
            }.onFailure { e ->
                _uiState.update { it.copy(isFormSubmitting = false, formError = e.localizedMessage ?: "Failed to add item.") }
            }
        }
    }

    private fun updateItem(state: ItemListUiState, price: Double, quantity: Double , itemQuantityType : QuantityTypeEnum = QuantityTypeEnum.OTHER) {
        val editingId = state.editingItem?.itemId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            itemRepository.updateItem(
                itemId      = editingId,
                name        = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price       = price,
                quantity    = quantity,
                itemQuantityType = itemQuantityType
            ).onSuccess { (_, updated) ->
                // Optimistic: replace in local list — no GET call needed
                _uiState.update { it.copy(
                    isFormSubmitting = false,
                    showSheet        = false,
                    items            = it.items.map { item ->
                        if (item.itemId == editingId) updated else item
                    }
                )}
            }.onFailure { e ->
                _uiState.update { it.copy(isFormSubmitting = false, formError = e.localizedMessage ?: "Update failed.") }
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Is-Buy toggle  (PATCH /v1/items/{item_id}/is-buy)
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Optimistically flips [item.isBuy] in the local list, then fires the PATCH.
     * On failure the local flag is reverted — same strategy as delete.
     */
    fun toggleIsBuy(itemId : String , currentIsBuy : Boolean) {

        val newValue = !currentIsBuy

        _uiState.update { state ->
            state.copy(items = state.items.map {
                if (it.itemId == itemId) it.copy(isBuy = newValue) else it
            })
        }
        // 2. API call — send CURRENT value; backend flips it server-side
        viewModelScope.launch {
            itemRepository.updateIsBuy(itemId, newValue)
                .onFailure { e ->
                    // 3. Revert on failure
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        state.copy(
                            items          = state.items.map {
                                if (it.itemId == itemId) it.copy(isBuy = newValue) else it
                            },
                            error          = if (is401) "Session expired." else e.localizedMessage ?: "Failed to update.",
                            sessionExpired  = is401
                        )
                    }
                }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // Delete
    // ═══════════════════════════════════════════════════════════════════════════

    fun requestDelete() {
        _uiState.update { it.copy(showDeleteDialog = true, pendingDeleteItem = it.editingItem) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(showDeleteDialog = false, pendingDeleteItem = null) }
    }

    fun confirmDelete() {
        val item = _uiState.value.pendingDeleteItem ?: return
        // Close dialogs immediately — optimistic removal
        _uiState.update { state ->
            state.copy(
                showDeleteDialog = false,
                showSheet        = false,
                pendingDeleteItem = null,
                items            = state.items.filterNot { it.itemId == item.itemId }
            )
        }
        viewModelScope.launch {
            itemRepository.deleteItem(item.itemId)
                .onFailure { e ->
                    // Restore item on failure
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        state.copy(
                            items          = (state.items + item).sortedBy { it.itemName },
                            error          = if (is401) "Session expired." else e.localizedMessage ?: "Delete failed.",
                            sessionExpired  = is401
                        )
                    }
                }
        }
    }
}
