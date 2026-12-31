package com.kiranamate.app.di

import com.kiranamate.app.BuildConfig
import com.kiranamate.app.auth.data.remote.KiranaAuthApi
import com.kiranamate.app.group.data.GroupApi
import com.kiranamate.app.groupItemList.data.remote.GroupItemApi
import com.kiranamate.app.item.data.remote.ItemApi
import com.kiranamate.app.network.ServerStatusInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

/** Base URL for the Kiranamate backend. Change this to your production URL before release. */
private const val BASE_URL = BuildConfig.BASE_URL;

//    "http://192.168.0.170:8000/" //"https://stage.bhargav200004.me/" // "http://192.168.0.170:8000/"  // "http://10.0.2.2:8000/" //
//"https://stage.bhargav200004.me/"


/**
 * Hilt module that provides all network-layer singletons:
 *  - [AuthInterceptor]  adds JWT header to every request
 *  - [OkHttpClient]     with auth + logging interceptors
 *  - [Retrofit]         singleton instance
 *  - [KiranaAuthApi]    auth Retrofit service
 *  - [ItemApi]          items Retrofit service
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("baseUrl")
    fun provideBaseUrl(): String = BASE_URL

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        serverStatusInterceptor: ServerStatusInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(serverStatusInterceptor)                // server availability detection
            .addInterceptor(authInterceptor)                        // JWT header
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY       // debug logging
                }
            )
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideKiranaAuthApi(retrofit: Retrofit): KiranaAuthApi =
        retrofit.create(KiranaAuthApi::class.java)

    @Provides
    @Singleton
    fun provideItemApi(retrofit: Retrofit): ItemApi =
        retrofit.create(ItemApi::class.java)

    @Provides
    @Singleton
    fun provideGroupApi(retrofit: Retrofit) : GroupApi =
        retrofit.create(GroupApi::class.java)

    @Provides
    @Singleton
    fun provideGroupItemApi(retrofit: Retrofit) : GroupItemApi =
        retrofit.create(GroupItemApi::class.java)
}
