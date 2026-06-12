package com.example.data

import kotlinx.coroutines.flow.Flow

class FrexRepository(private val database: AppDatabase) {
    val userProfileFlow: Flow<UserProfile?> = database.userProfileDao().getProfileFlow()
    val allSessionsFlow: Flow<List<SessionRecord>> = database.sessionRecordDao().getAllSessionsFlow()
    val allErrorsFlow: Flow<List<RecurringError>> = database.recurringErrorDao().getAllErrorsFlow()
    val allVocabularyFlow: Flow<List<VocabularyItem>> = database.vocabularyItemDao().getAllVocabularyFlow()

    suspend fun getProfile(): UserProfile? = database.userProfileDao().getProfile()
    
    suspend fun saveProfile(profile: UserProfile) {
        database.userProfileDao().insertOrUpdate(profile)
    }

    suspend fun saveSession(record: SessionRecord) {
        database.sessionRecordDao().insert(record)
    }

    suspend fun clearSessions() {
        database.sessionRecordDao().clearAll()
    }

    suspend fun logError(original: String, corrected: String, explanation: String, clbImpact: String) {
        val existing = database.recurringErrorDao().getErrorByOriginal(original.trim())
        if (existing != null) {
            existing.count += 1
            database.recurringErrorDao().insertOrUpdate(existing)
        } else {
            val error = RecurringError(
                originalText = original.trim(),
                correctedText = corrected.trim(),
                explanation = explanation,
                clbImpact = clbImpact,
                count = 1
            )
            database.recurringErrorDao().insertOrUpdate(error)
        }
    }

    suspend fun deleteError(error: RecurringError) {
        database.recurringErrorDao().delete(error)
    }

    suspend fun clearErrors() {
        database.recurringErrorDao().clearAll()
    }

    suspend fun saveVocabulary(word: String, translation: String, example: String) {
        val item = VocabularyItem(
            word = word.trim(),
            translation = translation.trim(),
            exampleSentence = example.trim()
        )
        database.vocabularyItemDao().insert(item)
    }

    suspend fun deleteVocabulary(item: VocabularyItem) {
        database.vocabularyItemDao().delete(item)
    }

    suspend fun clearVocabulary() {
        database.vocabularyItemDao().clearAll()
    }
}
