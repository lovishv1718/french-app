package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile)
}

@Dao
interface SessionRecordDao {
    @Query("SELECT * FROM session_records ORDER BY timestamp DESC")
    fun getAllSessionsFlow(): Flow<List<SessionRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: SessionRecord)

    @Query("DELETE FROM session_records")
    suspend fun clearAll()
}

@Dao
interface RecurringErrorDao {
    @Query("SELECT * FROM recurring_errors ORDER BY count DESC, timestamp DESC")
    fun getAllErrorsFlow(): Flow<List<RecurringError>>

    @Query("SELECT * FROM recurring_errors WHERE originalText = :original LIMIT 1")
    suspend fun getErrorByOriginal(original: String): RecurringError?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(error: RecurringError)

    @Delete
    suspend fun delete(error: RecurringError)

    @Query("DELETE FROM recurring_errors")
    suspend fun clearAll()
}

@Dao
interface VocabularyItemDao {
    @Query("SELECT * FROM vocabulary_items ORDER BY timestamp DESC")
    fun getAllVocabularyFlow(): Flow<List<VocabularyItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VocabularyItem)

    @Delete
    suspend fun delete(item: VocabularyItem)

    @Query("DELETE FROM vocabulary_items")
    suspend fun clearAll()
}
