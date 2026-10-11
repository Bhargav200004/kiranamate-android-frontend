package com.example.kiranamate_android_frontend.di

import com.example.kiranamate_android_frontend.auth.repository.AuthRepository
import com.example.kiranamate_android_frontend.auth.repository.AuthRepositoryImpl
import com.example.kiranamate_android_frontend.group.repository.GroupRepository
import com.example.kiranamate_android_frontend.group.repository.GroupRepositoryImpl
import com.example.kiranamate_android_frontend.groupItemList.repository.GroupItemRepository
import com.example.kiranamate_android_frontend.groupItemList.repository.GroupItemRepositoryImpl
import com.example.kiranamate_android_frontend.item.repository.ItemRepository
import com.example.kiranamate_android_frontend.item.repository.ItemRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that binds repository interfaces to their implementations.
 * Using [Binds] is more efficient than [Provides] for interface→impl bindings
 * because it avoids generating an extra factory class.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindItemRepository(
        impl: ItemRepositoryImpl
    ): ItemRepository

    @Binds
    @Singleton
    abstract fun bindGroupRepository(
        impl: GroupRepositoryImpl
    ): GroupRepository

    @Binds
    @Singleton
    abstract fun bindGroupItemRepository(
        impl : GroupItemRepositoryImpl
    ) : GroupItemRepository
}
