package com.example.kiranamate_android_frontend.group.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.group.data.remote.dto.AddGroupRequest
import com.example.kiranamate_android_frontend.group.data.remote.dto.CreateGroupRequest
import com.example.kiranamate_android_frontend.group.model.Group
import com.example.kiranamate_android_frontend.group.repository.GroupRepository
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

data class GroupListUiState(
    val isLoading: Boolean  = true,
    val groups: List<Group>   =   emptyList(),
    val error: String?      = null,
    val sessionExpired: Boolean = false,

    val groupName : String = "",
    val inviteCode : String = "",

    val isError : Boolean = false,
    val errorText : String = "",

    val showDeleteDialog : Boolean = false,
    val showCreateDialog : Boolean = false,
    val showJoinDialog : Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class GroupListViewModel @Inject constructor(
    private val groupRepository : GroupRepository
) : ViewModel() {


    private val _uiState = MutableStateFlow(GroupListUiState())
    val uiState: StateFlow<GroupListUiState> = _uiState.asStateFlow().stateIn(
        scope   = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupListUiState()
    )

    init { loadGroup() }

    fun loadGroup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            groupRepository.getGroups()
                .onSuccess { groups ->
                    _uiState.update { it.copy(isLoading = false, groups = groups) }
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

    fun onSubmitCreateGroup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            groupRepository.createGroup(CreateGroupRequest(groupName = uiState.value.groupName))
                .onSuccess {group ->
                    _uiState.update {groupListUiState ->
                        groupListUiState.copy(
                            groups  = listOf(group) + groupListUiState.groups
                        )
                    }
                    _uiState.update { it.copy(
                        showCreateDialog = false,
                        groupName = "",
                        isError = false,
                        errorText = "",
                        isLoading = false
                    ) }
                }
                .onFailure {e ->
                    val is401 = e is HttpException && e.code() == 401

                    if (is401) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = "Session expired.",
                                sessionExpired = true,
                                isError = true,
                                errorText = "SomeThing Wrong"
                            )
                        }
                        return@launch
                    }

                }
        }
    }
    fun onSubmitAddGroup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            if(uiState.value.inviteCode.length != 6){
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isError = true,
                        errorText = "Invite code should be 6 character."
                    )
                }
                return@launch
            }

            groupRepository.addGroup(AddGroupRequest(inviteCode = uiState.value.inviteCode))
                .onSuccess {group ->
                    _uiState.update {groupListUiState ->
                        groupListUiState.copy(
                            groups  = listOf(group) + groupListUiState.groups
                        )
                    }
                    _uiState.update { it.copy(
                        showJoinDialog = false,
                        inviteCode = "",
                        isError = false,
                        errorText = "",
                        isLoading = false
                        ) }
                }
                .onFailure {e ->
                    when (e) {
                        is HttpException if e.code() == 401 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Session expired.",
                                    sessionExpired = true
                                )
                            }
                            return@launch
                        }

                        is HttpException if e.code() == 409 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isError = true,
                                    errorText = "User is already a member of this Group."
                                )
                            }
                        }

                        is HttpException if e.code() == 404 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isError = true,
                                    errorText = "Group is not found."
                                )
                            }
                        }
                    }


                }
        }
    }

    fun onDeleteGroup(groupId : String) {
        viewModelScope.launch {
            groupRepository.deleteGroup(groupId = groupId).onSuccess { groupId ->
                _uiState.update { groupListUiState ->
                    groupListUiState.copy(groups = groupListUiState.groups.filterNot{
                        it.groupId == groupId
                    } ,
                        showDeleteDialog = false)
                }

            }
                .onFailure { e->
                    when (e) {
                        is HttpException if e.code() == 401 -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Session expired.",
                                    sessionExpired = true
                                )
                            }
                            return@launch
                        }
                    is HttpException if e.code() == 404 -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isError = true,
                                errorText = "Group is not found."
                            )
                        }
                    }
                }
                }

        }
    }

    fun onDeleteDialogCancel() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun onShowDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun onCreateNameChange(groupName : String) {_uiState.update { it.copy(groupName = groupName) }}
    fun onAddInviteCodeChange(inviteCode : String) {_uiState.update { it.copy(inviteCode = inviteCode) }}

    fun onSessionExpiredHandled() { _uiState.update { it.copy(sessionExpired = false) } }



    fun onShowCreateDialogClick(currentStatusOfShowDialog : Boolean) { _uiState.update { it.copy(
        showCreateDialog = !currentStatusOfShowDialog,
        groupName = "",
        isError = false,
        errorText = ""
    ) }}
    fun onShowAddDialogClick(currentStatusOfAddDialog : Boolean) { _uiState.update {
        it.copy(
            showJoinDialog = !currentStatusOfAddDialog,
            inviteCode = "",
            isError = false,
            errorText = ""
        )
    }}
}