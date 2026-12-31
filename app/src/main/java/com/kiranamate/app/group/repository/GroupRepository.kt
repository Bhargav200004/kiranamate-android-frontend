package com.kiranamate.app.group.repository

import com.kiranamate.app.group.data.remote.dto.AddGroupRequest
import com.kiranamate.app.group.data.remote.dto.CreateGroupRequest
import com.kiranamate.app.group.model.Group

interface GroupRepository{
    suspend fun getGroups() : Result<List<Group>>

    suspend fun createGroup(createGroupRequest : CreateGroupRequest) : Result<Group>

    suspend fun addGroup(addGroupRequest: AddGroupRequest) : Result<Group>

    suspend fun deleteGroup(groupId : String) : Result<String>
}