package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val monthsToExam: Int = 3,
    val isFreshStarter: Boolean = true,
    val weakestSkill: String = "Writing",
    val estimatedCLB: String = "CLB 5"
)

@Entity(tableName = "session_records")
data class SessionRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val mode: String,
    val skillsPracticed: String,
    val estimatedClbProgress: String,
    val summary: String,
    val homework: String
)

@Entity(tableName = "recurring_errors")
data class RecurringError(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val originalText: String,
    val correctedText: String,
    val explanation: String,
    val clbImpact: String,
    var count: Int = 1,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocabulary_items")
data class VocabularyItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val translation: String,
    val exampleSentence: String,
    val timestamp: Long = System.currentTimeMillis()
)
