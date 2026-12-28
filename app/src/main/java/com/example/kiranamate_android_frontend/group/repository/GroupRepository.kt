package com.example.kiranamate_android_frontend.group.repository

import com.example.kiranamate_android_frontend.group.data.remote.dto.AddGroupRequest
import com.example.kiranamate_android_frontend.group.data.remote.dto.CreateGroupRequest
import com.example.kiranamate_android_frontend.group.model.Group

interface GroupRepository{
    suspend fun getGroups() : Result<List<Group>>

    suspend fun createGroup(createGroupRequest : CreateGroupRequest) : Result<Group>

    suspend fun addGroup(addGroupRequest: AddGroupRequest) : Result<Group>

    suspend fun deleteGroup(groupId : String) : Result<String>
}