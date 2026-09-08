package com.example.kiranamate_android_frontend.auth.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Extension property — single DataStore instance per process
private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kiranamate_token_store"
)

private val KEY_JWT = stringPreferencesKey("kiranamate_jwt")

/**
 * Handles secure local persistence of the JWT using Jetpack DataStore Preferences.
 *
 * Replaces the deprecated [EncryptedSharedPreferences] approach.
 * The DataStore file is stored in the app's private internal storage
 * (protected by Android's file-system sandboxing).
 */
@Singleton
class TokenDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** Emits the current JWT, or null when no token is stored. */
    val jwtFlow: Flow<String?> = context.tokenDataStore.data
        .map { prefs -> prefs[KEY_JWT] }

    /** Persist the JWT. Suspends until the write is committed. */
    suspend fun saveJwt(jwt: String) {
        context.tokenDataStore.edit { prefs ->
            prefs[KEY_JWT] = jwt
        }
    }

    /** Remove the stored JWT (sign-out). */
    suspend fun clearJwt() {
        context.tokenDataStore.edit { prefs ->
            prefs.remove(KEY_JWT)
        }
    }
}
