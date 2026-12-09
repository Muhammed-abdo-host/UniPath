package com.example.unipath

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "unipath_session")

data class AppStartupState(
    val onboardingComplete: Boolean,
    val authenticationRequired: Boolean
)

object OnboardingStore {
    private val onboardingCompleteKey = booleanPreferencesKey("onboarding_complete")
    private val authenticationRequiredKey = booleanPreferencesKey("authentication_required_after_onboarding")

    suspend fun state(context: Context): AppStartupState {
        val preferences = context.applicationContext.sessionDataStore.data.first()
        return AppStartupState(
            onboardingComplete = preferences[onboardingCompleteKey] ?: false,
            authenticationRequired = preferences[authenticationRequiredKey] ?: false
        )
    }

    suspend fun complete(context: Context) {
        context.applicationContext.sessionDataStore.edit { preferences ->
            preferences[onboardingCompleteKey] = true
            preferences[authenticationRequiredKey] = true
        }
    }

    suspend fun authenticationSucceeded(context: Context) {
        context.applicationContext.sessionDataStore.edit { preferences ->
            preferences[authenticationRequiredKey] = false
        }
    }
}

object AuthStore {
    private val tokenKey = stringPreferencesKey("sanctum_token")

    fun tokenFlow(context: Context): Flow<String?> = context.sessionDataStore.data.map { it[tokenKey] }

    suspend fun token(context: Context): String? = tokenFlow(context).first()

    suspend fun save(context: Context, token: String) {
        context.sessionDataStore.edit { it[tokenKey] = token }
        LocalDatabase.get(context).cacheDao().clear()
    }

    suspend fun clear(context: Context) {
        context.sessionDataStore.edit { it.remove(tokenKey) }
        LocalDatabase.get(context).cacheDao().clear()
    }
}

@Entity(tableName = "api_cache")
data class CachedApiResponse(
    @PrimaryKey val cacheKey: String,
    val payload: String,
    val savedAtMillis: Long
)

@Dao
interface ApiCacheDao {
    @Query("SELECT * FROM api_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun find(key: String): CachedApiResponse?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(response: CachedApiResponse)

    @Query("DELETE FROM api_cache")
    suspend fun clear()
}

@Database(entities = [CachedApiResponse::class], version = 1, exportSchema = true)
abstract class UniPathDatabase : RoomDatabase() {
    abstract fun cacheDao(): ApiCacheDao
}

object LocalDatabase {
    @Volatile private var instance: UniPathDatabase? = null

    fun get(context: Context): UniPathDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(context.applicationContext, UniPathDatabase::class.java, "unipath.db")
            .build()
            .also { instance = it }
    }
}
