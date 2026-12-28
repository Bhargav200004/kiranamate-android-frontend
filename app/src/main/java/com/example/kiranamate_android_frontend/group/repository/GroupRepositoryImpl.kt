package com.example.kiranamate_android_frontend.group.repository

import com.example.kiranamate_android_frontend.group.data.GroupApi
import com.example.kiranamate_android_frontend.group.data.remote.dto.AddGroupRequest
import com.example.kiranamate_android_frontend.group.data.remote.dto.CreateGroupRequest
import com.example.kiranamate_android_frontend.group.model.Group
import com.example.kiranamate_android_frontend.group.model.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepositoryImpl @Inject constructor(
    private val api : GroupApi
): GroupRepository {
    override suspend fun getGroups(): Result<List<Group>> {
        return withContext(Dispatchers.IO){
            runCatching { api.getUserEnrollGroupList().groupEnroll.map {groupDto -> groupDto.toDomain() } }
        }
    }

    override suspend fun createGroup(createGroupRequest: CreateGroupRequest): Result<Group> {
        return withContext(Dispatchers.IO){
            runCatching { api.createUserGroup(createGroupRequest = createGroupRequest).groupEnroll.toDomain() }
        }
    }

    override suspend fun addGroup(addGroupRequest: AddGroupRequest): Result<Group> {
        return withContext(Dispatchers.IO){
            runCatching { api.addUserGroup(addGroupRequest = addGroupRequest).groupEnroll.toDomain() }
        }
    }

    override suspend fun deleteGroup(groupId: String): Result<String> {
        return withContext(Dispatchers.IO){
            runCatching { api.deleteUserGroup(groupId = groupId).groupId }
        }
    }

}