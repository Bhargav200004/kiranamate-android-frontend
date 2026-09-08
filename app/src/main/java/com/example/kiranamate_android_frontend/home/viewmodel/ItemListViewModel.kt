package com.example.kiranamate_android_frontend.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.item.data.remote.dto.UpdateItemRequest
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.item.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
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

// ─────────────────────────────────────────────────────────────────────────────
// State
// ─────────────────────────────────────────────────────────────────────────────

data class ItemListUiState(
    // ── List ──────────────────────────────────────────────────────────────────
    val isLoading: Boolean  = true,
    val items: List<Item>   = emptyList(),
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
            _searchQuery.debounce(200)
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
                formPrice       = item.itemPrice,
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
        val quantity = state.formQuantity.toIntOrNull()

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

        if (state.isAddMode) addItem(state, price!!, quantity!!)
        else updateItem(state, price!!, quantity!!)
    }

    private fun addItem(state: ItemListUiState, price: Double, quantity: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            itemRepository.createItem(
                name        = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price       = price,
                quantity    = quantity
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

    private fun updateItem(state: ItemListUiState, price: Double, quantity: Int) {
        val editingId = state.editingItem?.itemId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            itemRepository.updateItem(
                itemId      = editingId,
                name        = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price       = price,
                quantity    = quantity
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
    fun toggleIsBuy(item: Item) {
        val newValue = !item.isBuy
        // 1. Optimistic update — instant UI response
        _uiState.update { state ->
            state.copy(items = state.items.map {
                if (it.itemId == item.itemId) it.copy(isBuy = newValue) else it
            })
        }
        // 2. API call — send CURRENT value; backend flips it server-side
        viewModelScope.launch {
            itemRepository.updateIsBuy(item.itemId, item.isBuy)
                .onFailure { e ->
                    // 3. Revert on failure
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        state.copy(
                            items          = state.items.map {
                                if (it.itemId == item.itemId) it.copy(isBuy = !newValue) else it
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
