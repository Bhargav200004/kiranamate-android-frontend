package com.example.kiranamate_android_frontend.item.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import com.example.kiranamate_android_frontend.item.model.Item
import com.example.kiranamate_android_frontend.item.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val currentOffset: Int = 0,

    val groupedItem: Map<String, List<Item>> = emptyMap(),
    val items: List<Item> = emptyList(),
    val error: String? = null,
    val sessionExpired: Boolean = false,

    val isModalOpen: Boolean = false,

    /** null = Add mode, non-null = Edit mode. */
    val editingItem: Item? = null,

    // ── Form fields ───────────────────────────────────────────────────────────
    val formName: String = "",
    val formDescription: String = "",
    val formPrice: String = "",
    val formQuantity: String = "",
    val formQuantityType: String = "OTHER",
    val formError: String? = null,
    val isFormSubmitting: Boolean = false,

    // ── Delete dialog ─────────────────────────────────────────────────────────
    val showDeleteDialog: Boolean = false,
    val pendingDeleteItem: Item? = null
) {
    val isAddMode: Boolean get() = editingItem == null
    val pendingItemCount: Int get() = items.count { !it.isBuy }
}

@OptIn(FlowPreview::class)
@HiltViewModel
class ItemListViewModel @Inject constructor(
    private val itemRepository: ItemRepository
) : ViewModel() {

    companion object {
        private const val PAGE_LIMIT = 20
    }

    private val _uiState = MutableStateFlow(ItemListUiState())
    val uiState: StateFlow<ItemListUiState> = _uiState.asStateFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ItemListUiState()
    )

    init {
        loadItems(isRefresh = true)
    }

    /**
     * Keeps [items] chronologically sorted and syncs [groupedItem] with
     * per-date internal sorting (purchased at top, pending at bottom).
     */
    private fun ItemListUiState.withUpdatedItems(newItems: List<Item>): ItemListUiState {
        val purelyTimeSorted = newItems.sortedByDescending { it.createdAt }
        val grouped = purelyTimeSorted.groupBy { it.dateHeaderDisplay }
        val properlySortedGroups = grouped.mapValues { (_, itemsInDate) ->
            itemsInDate.sortedWith(
                compareByDescending<Item> { !it.isBuy }
                    .thenByDescending { it.createdAt }
            )
        }
        return this.copy(
            items = purelyTimeSorted,
            groupedItem = properlySortedGroups
        )
    }

    fun loadMoreItem() {
        val state = _uiState.value
        if (!state.isLoadingMore && !state.isLoading && state.hasMore) {
            loadItems(isRefresh = false)
        }
    }

    fun loadItems(isRefresh: Boolean = true) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update {
                    it.copy(isLoading = true, error = null, currentOffset = 0, hasMore = false)
                }
            } else {
                _uiState.update { it.copy(isLoadingMore = true, error = null) }
            }

            val offsetToFetch = if (isRefresh) 0 else _uiState.value.currentOffset

            itemRepository.getItems(limit = PAGE_LIMIT, offset = offsetToFetch)
                .onSuccess { (fetchedItems, hasMore) ->
                    _uiState.update { currentState ->
                        val mergedList = if (isRefresh) {
                            fetchedItems
                        } else {
                            (currentState.items + fetchedItems).distinctBy { it.itemId }
                        }

                        currentState.withUpdatedItems(mergedList).copy(
                            isLoading = false,
                            isLoadingMore = false,
                            hasMore = hasMore,
                            currentOffset = offsetToFetch + PAGE_LIMIT
                        )
                    }
                }
                .onFailure { e ->
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = if (is401) "Session expired." else e.localizedMessage ?: "Failed to load items.",
                            sessionExpired = is401
                        )
                    }
                }
        }
    }

    fun clearError()              { _uiState.update { it.copy(error = null) } }
    fun onSessionExpiredHandled() { _uiState.update { it.copy(sessionExpired = false) } }
    fun isModelOpen()             { _uiState.update { it.copy(isModalOpen = true) } }
    fun isModelClose()            { _uiState.update { it.copy(isModalOpen = false) } }

    fun cleanForm() {
        _uiState.update {
            it.copy(
                editingItem = null,
                formName = "",
                formDescription = "",
                formPrice = "",
                formQuantity = "",
                formQuantityType = "OTHER",
                formError = null
            )
        }
    }

    fun openEditSheet(item: Item) {
        _uiState.update {
            it.copy(
                editingItem = item,
                formName = item.itemName,
                formDescription = item.itemDescription ?: "",
                formPrice = item.priceDisplay,
                formQuantity = item.itemQuantity.toString(),
                formQuantityType = item.itemQuantityType.name,
                formError = null
            )
        }
        isModelOpen()
    }

    // ── Form field updaters ───────────────────────────────────────────────────
    fun onFormNameChange(name: String)                  { _uiState.update { it.copy(formName = name) } }
    fun onFormDescriptionChange(description: String)    { _uiState.update { it.copy(formDescription = description) } }
    fun onFormPriceChange(price: String)                { _uiState.update { it.copy(formPrice = price) } }
    fun onFormQuantityChange(quantity: String)          { _uiState.update { it.copy(formQuantity = quantity) } }
    fun onFormQuantityTypeChange(quantityType: String)  { _uiState.update { it.copy(formQuantityType = quantityType) } }

    // ── Submit (Add or Edit) ──────────────────────────────────────────────────
    fun submitForm() {
        val state = _uiState.value
        val price = state.formPrice.toDoubleOrNull()
        val quantity = state.formQuantity.toDoubleOrNull()
        val quantityType = QuantityTypeEnum.valueOf(state.formQuantityType)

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

        if (state.isAddMode) addItem(state, price, quantity, quantityType)
        else updateItem(state, price, quantity, quantityType)
    }

    private fun addItem(
        state: ItemListUiState,
        price: Double,
        quantity: Double,
        itemQuantityType: QuantityTypeEnum = QuantityTypeEnum.OTHER
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            itemRepository.createItem(
                name = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price = price,
                quantity = quantity,
                itemQuantityType = itemQuantityType
            ).onSuccess { newItem ->
                _uiState.update { currentState ->
                    val newItems = (listOf(newItem) + currentState.items).distinctBy { it.itemId }
                    currentState.withUpdatedItems(newItems).copy(isFormSubmitting = false)
                }
                isModelClose()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isFormSubmitting = false, formError = e.localizedMessage ?: "Failed to add item.")
                }
            }
        }
    }

    private fun updateItem(
        state: ItemListUiState,
        price: Double,
        quantity: Double,
        itemQuantityType: QuantityTypeEnum = QuantityTypeEnum.OTHER
    ) {
        val editingId = state.editingItem?.itemId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            itemRepository.updateItem(
                itemId = editingId,
                name = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price = price,
                quantity = quantity,
                itemQuantityType = itemQuantityType
            ).onSuccess { (_, updated) ->
                _uiState.update { currentState ->
                    val newItems = currentState.items.map { item ->
                        if (item.itemId == editingId) updated else item
                    }
                    currentState.withUpdatedItems(newItems).copy(isFormSubmitting = false)
                }
                isModelClose()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isFormSubmitting = false, formError = e.localizedMessage ?: "Update failed.")
                }
            }
        }
    }

    fun toggleIsBuy(itemId: String, currentIsBuy: Boolean) {
        val newValue = !currentIsBuy

        _uiState.update { state ->
            val newItems = state.items.map {
                if (it.itemId == itemId) it.copy(isBuy = newValue) else it
            }
            state.withUpdatedItems(newItems)
        }

        viewModelScope.launch {
            itemRepository.updateIsBuy(itemId, newValue)
                .onFailure { e ->
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        val revertedItems = state.items.map {
                            // Fixed: revert to currentIsBuy instead of newValue
                            if (it.itemId == itemId) it.copy(isBuy = currentIsBuy) else it
                        }
                        state.withUpdatedItems(revertedItems).copy(
                            error = if (is401) "Session expired." else e.localizedMessage ?: "Failed to update.",
                            sessionExpired = is401
                        )
                    }
                }
        }
    }

    fun requestDelete(deleteItem: Item) {
        _uiState.update { it.copy(showDeleteDialog = true, pendingDeleteItem = deleteItem) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(showDeleteDialog = false, pendingDeleteItem = null) }
    }

    fun confirmDelete() {
        val item = _uiState.value.pendingDeleteItem ?: return
        _uiState.update { state ->
            val newItems = state.items.filterNot { it.itemId == item.itemId }
            state.withUpdatedItems(newItems).copy(
                showDeleteDialog = false,
                pendingDeleteItem = null
            )
        }
        viewModelScope.launch {
            itemRepository.deleteItem(item.itemId)
                .onFailure { e ->
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        val restoredItems = state.items + item
                        state.withUpdatedItems(restoredItems).copy(
                            error = if (is401) "Session expired." else e.localizedMessage ?: "Delete failed.",
                            sessionExpired = is401
                        )
                    }
                }
        }
    }
}
