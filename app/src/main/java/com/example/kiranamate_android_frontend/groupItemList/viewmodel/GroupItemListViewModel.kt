package com.example.kiranamate_android_frontend.groupItemList.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.groupItemList.model.GroupItem
import com.example.kiranamate_android_frontend.groupItemList.repository.GroupItemRepository
import com.example.kiranamate_android_frontend.item.data.remote.dto.QuantityTypeEnum
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// State
// ─────────────────────────────────────────────────────────────────────────────

data class GroupItemListUiState(
    // ── List ──────────────────────────────────────────────────────────────────
    val isLoading: Boolean  = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val currentOffset: Int = 0,

    val groupItems: List<GroupItem>   = emptyList(),
    val groupedGroupItems: Map<String, List<GroupItem>> = emptyMap(),
    val error: String?      = null,
    val sessionExpired: Boolean = false,

    val isModalOpen : Boolean = false,

    /** null = Add mode, non-null = Edit mode. */
    val editingGroupItem: GroupItem?  = null,

    // ── Form fields ───────────────────────────────────────────────────────────
    val formName: String        = "",
    val formDescription: String = "",
    val formPrice: String       = "",
    val formQuantity: String    = "",
    val formQuantityType : String = "OTHER",
    val formError: String?      = null,
    val isFormSubmitting: Boolean = false,

    // ── Delete dialog ─────────────────────────────────────────────────────────
    val showDeleteDialog: Boolean = false,
    val pendingDeleteItem: GroupItem?  = null
) {
    val isAddMode: Boolean get() = editingGroupItem == null

}

sealed class GrocerySyncEvent {
    data class ItemAdded(val item: GroupItem) : GrocerySyncEvent()
    data class ItemUpdated(val item: GroupItem) : GrocerySyncEvent()
    data class ItemDeleted(val groupId: String, val itemId: String) : GrocerySyncEvent()
    data class ItemIsBuyToggled(val groupId: String, val itemId: String, val isBuy: Boolean) : GrocerySyncEvent()
}

object GroceryEventManager {
    private val _syncEvents = MutableSharedFlow<GrocerySyncEvent>(extraBufferCapacity = 10)
    val syncEvents = _syncEvents.asSharedFlow()

    suspend fun emitEvent(event: GrocerySyncEvent) {
        _syncEvents.emit(event)
    }
}

private const val PAGE_LIMIT = 20

@OptIn(FlowPreview::class)
@HiltViewModel
class GroupItemListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val groupItemRepository: GroupItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupItemListUiState())
    val uiState: StateFlow<GroupItemListUiState> = _uiState.asStateFlow().stateIn(
        scope   = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupItemListUiState()
    )
    private val groupId: String = checkNotNull(savedStateHandle["groupId"])

    init {
        loadGroupItems(groupId = groupId ,isRefresh = true)
        observeActiveFCMUpdates(currentGroupId = groupId)
    }

    fun loadMoreGroupItems() {
        if (!_uiState.value.isLoadingMore && _uiState.value.hasMore){
            loadGroupItems(groupId = groupId, isRefresh = false)
        }
    }

    /**
     * Helper extension to automatically sync the raw list with the grouped map.
     * Since the heavy Date parsing was moved to the Mapper, `groupBy` is now an
     * extremely fast string comparison that won't block the main thread.
     */
    /**
     * Helper extension to automatically sync, sort, and group the list.
     */
    private fun GroupItemListUiState.withUpdatedGroupItems(newItems: List<GroupItem>): GroupItemListUiState {
        // 1. Sort purely by time first.
        // This guarantees the Date Headers (Today, Yesterday) stay in perfect top-to-bottom order.
        val purelyTimeSorted = newItems.sortedByDescending { it.createdAt }

        // 2. Group them into their date buckets using the perfect timeline
        val grouped = purelyTimeSorted.groupBy { it.dateHeaderDisplay }

        // 3. Sort the items INSIDE each specific date bucket
        // Purchased (true) stay at the top, Pending (false) sink to the bottom
        val properlySortedGroups = grouped.mapValues { (_, itemsInDate) ->
            itemsInDate.sortedWith(
                compareByDescending<GroupItem> { !it.isBuy }
                    .thenByDescending { it.createdAt }
            )
        }

        return this.copy(
            groupItems = purelyTimeSorted, // The raw list stays strictly chronological
            groupedGroupItems = properlySortedGroups // The UI map gets the internal sorting
        )
    }

    private fun loadGroupItems(groupId: String, isRefresh: Boolean) {
        viewModelScope.launch {
            if (groupId.isEmpty()) return@launch

            if (isRefresh) {
                _uiState.update { it.copy(isLoading = true, currentOffset = 0, hasMore = false) }
            } else {
                _uiState.update { it.copy(isLoadingMore = true) }
            }

            val offsetToFetch = _uiState.value.currentOffset

            groupItemRepository.getGroupItems(
                groupId = groupId,
                limit = PAGE_LIMIT,
                offset = offsetToFetch
            )
                .onSuccess { (fetchedGroupItems, hasMore) ->
                    _uiState.update { currentState ->
                        // If refreshing, replace the list. If paginating, append to the bottom.
                        val newRawList = if (isRefresh) {
                            fetchedGroupItems
                        } else {
                            (currentState.groupItems + fetchedGroupItems).distinctBy { it.itemId }
                        }

                        // withUpdatedItems handles the sorting and date-grouping automatically
                        currentState.withUpdatedGroupItems(newRawList).copy(
                            isLoading = false,
                            isLoadingMore = false,
                            hasMore = hasMore,
                            currentOffset = offsetToFetch + PAGE_LIMIT // Advance the offset
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = e.localizedMessage ?: "Failed to load items."
                        )
                    }
                }
        }
    }

    private fun observeActiveFCMUpdates(currentGroupId: String) {
        viewModelScope.launch {
            GroceryEventManager.syncEvents.collect { event ->
                when (event) {
                    is GrocerySyncEvent.ItemAdded -> {
                        if (event.item.groupId == currentGroupId) {
                            _uiState.update { currentState ->
                                if (currentState.groupItems.any { it.itemId == event.item.itemId }) {
                                    currentState
                                } else {
                                    val newItems = listOf(event.item) + currentState.groupItems
                                    currentState.withUpdatedGroupItems(newItems)
                                }
                            }
                        }
                    }
                    is GrocerySyncEvent.ItemUpdated -> {
                        if (event.item.groupId == currentGroupId) {
                            _uiState.update { currentState ->
                                val newItems = currentState.groupItems.map {
                                    if (it.itemId == event.item.itemId) event.item else it
                                }
                                currentState.withUpdatedGroupItems(newItems)
                            }
                        }
                    }
                    is GrocerySyncEvent.ItemDeleted -> {
                        if (event.groupId == currentGroupId) {
                            _uiState.update { currentState ->
                                val newItems = currentState.groupItems.filterNot { it.itemId == event.itemId }
                                currentState.withUpdatedGroupItems(newItems)
                            }
                        }
                    }
                    is GrocerySyncEvent.ItemIsBuyToggled -> {
                        if (event.groupId == currentGroupId) {
                            _uiState.update { currentState ->
                                val newItems = currentState.groupItems.map {
                                    if (it.itemId == event.itemId) it.copy(isBuy = event.isBuy) else it
                                }
                                currentState.withUpdatedGroupItems(newItems)
                            }
                        }
                    }
                }
            }
        }
    }

    fun clearError()              { _uiState.update { it.copy(error = null) } }
    fun onSessionExpiredHandled() { _uiState.update { it.copy(sessionExpired = false) } }
    fun isModelOpen()             { _uiState.update { it.copy(isModalOpen = true) } }
    fun isModelClose()            { _uiState.update { it.copy(isModalOpen = false) } }

    /** Open sheet in Add mode with blank form. */
    fun cleanForm() {
        _uiState.update {
            it.copy(
                editingGroupItem = null,
                formName         = "",
                formDescription  = "",
                formPrice        = "",
                formQuantity     = "",
                formError        = null
            )
        }
    }

    /** Open sheet in Edit mode pre-filled with [groupItem]. */
    fun openEditSheet(groupItem: GroupItem) {
        _uiState.update {
            it.copy(
                editingGroupItem = groupItem,
                formName         = groupItem.itemName,
                formDescription  = groupItem.itemDescription ?: "",
                formPrice        = groupItem.priceDisplay,
                formQuantity     = groupItem.itemQuantity.toString(),
                formError        = null
            )
        }
        isModelOpen()
    }

    // ── Form field updaters ───────────────────────────────────────────────────
    fun onFormNameChange(name: String)               { _uiState.update { it.copy(formName = name) } }
    fun onFormDescriptionChange(description: String) { _uiState.update { it.copy(formDescription = description) } }
    fun onFormPriceChange(price: String)             { _uiState.update { it.copy(formPrice = price) } }
    fun onFormQuantityChange(quantity: String)       { _uiState.update { it.copy(formQuantity = quantity) } }
    fun onFormQuantityTypeChange(quantityType: String) { _uiState.update { it.copy(formQuantityType = quantityType) } }

    // ── Submit (Add or Edit) ──────────────────────────────────────────────────
    fun submitForm() {
        val state    = _uiState.value
        val price    = state.formPrice.toDoubleOrNull()
        val quantity = state.formQuantity.toDoubleOrNull()
        val quantityType = state.formQuantityType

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

        if (state.isAddMode) addGroupItem(state, groupId, price, quantity, QuantityTypeEnum.valueOf(quantityType))
        else updateGroupItem(state, groupId, price, quantity, QuantityTypeEnum.valueOf(quantityType))
    }

    private fun addGroupItem(state: GroupItemListUiState, groupId: String, price: Double, quantity: Double, itemQuantityType: QuantityTypeEnum = QuantityTypeEnum.OTHER) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            groupItemRepository.createGroupItem(
                groupId = groupId,
                name = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price = price,
                quantity = quantity,
                itemQuantityType = itemQuantityType
            ).onSuccess { newGroupItem ->
                _uiState.update { currentState ->
                    val newItems = listOf(newGroupItem) + currentState.groupItems
                    currentState.withUpdatedGroupItems(newItems).copy(isFormSubmitting = false)
                }
                isModelClose()
            }.onFailure { e ->
                _uiState.update { it.copy(isFormSubmitting = false, formError = e.localizedMessage ?: "Failed to add item.") }
            }
        }
    }

    private fun updateGroupItem(state: GroupItemListUiState, groupId: String, price: Double, quantity: Double, itemQuantityType: QuantityTypeEnum = QuantityTypeEnum.OTHER) {
        val editingId = state.editingGroupItem?.itemId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isFormSubmitting = true, formError = null) }
            groupItemRepository.updateGroupItem(
                groupId = groupId,
                groupItemId = editingId,
                name = state.formName.trim(),
                description = state.formDescription.trim().ifBlank { null },
                price = price,
                quantity = quantity,
                itemQuantityType = itemQuantityType
            ).onSuccess { updatedGroupItem ->
                _uiState.update { currentState ->
                    val newItems = currentState.groupItems.map { groupItem ->
                        if (groupItem.itemId == editingId) updatedGroupItem else groupItem
                    }
                    currentState.withUpdatedGroupItems(newItems).copy(isFormSubmitting = false)
                }
                isModelClose()
            }.onFailure { e ->
                _uiState.update { it.copy(isFormSubmitting = false, formError = e.localizedMessage ?: "Update failed.") }
            }
        }
    }

    fun toggleIsBuy(itemId: String, currentIsBuy: Boolean) {
        val newIsBuyValue = !currentIsBuy

        // 1. Optimistic local update
        _uiState.update { state ->
            val newItems = state.groupItems.map {
                if (it.itemId == itemId) it.copy(isBuy = newIsBuyValue) else it
            }
            state.withUpdatedGroupItems(newItems)
        }

        // 2. API call
        viewModelScope.launch {
            groupItemRepository.updateGroupItemIsBuy(groupId = groupId, groupItemId = itemId, isBuy = newIsBuyValue)
                .onFailure { e ->
                    // 3. Revert on failure (FIXED: Reverting to `currentIsBuy`, not `newIsBuyValue`)
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        val revertedItems = state.groupItems.map {
                            if (it.itemId == itemId) it.copy(isBuy = currentIsBuy) else it
                        }
                        state.withUpdatedGroupItems(revertedItems).copy(
                            error = if (is401) "Session expired." else e.localizedMessage ?: "Failed to update.",
                            sessionExpired = is401
                        )
                    }
                }
        }
    }

    fun requestDelete(deleteItem: GroupItem) {
        _uiState.update { it.copy(showDeleteDialog = true, pendingDeleteItem = deleteItem) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(showDeleteDialog = false, pendingDeleteItem = null) }
    }

    fun confirmDelete() {
        val deletedItem = _uiState.value.pendingDeleteItem ?: return

        // Optimistic removal
        _uiState.update { state ->
            val newItems = state.groupItems.filterNot { it.itemId == deletedItem.itemId }
            state.withUpdatedGroupItems(newItems).copy(
                showDeleteDialog = false,
                pendingDeleteItem = null
            )
        }

        viewModelScope.launch {
            groupItemRepository.deleteGroupItem(groupId = groupId, groupItemId = deletedItem.itemId)
                .onFailure { e ->
                    // Restore item on failure
                    val is401 = e is HttpException && e.code() == 401
                    _uiState.update { state ->
                        val revertedItems = (state.groupItems + deletedItem).sortedBy { it.itemName }
                        state.withUpdatedGroupItems(revertedItems).copy(
                            error = if (is401) "Session expired." else e.localizedMessage ?: "Delete failed.",
                            sessionExpired = is401
                        )
                    }
                }
        }
    }
}
