package com.example.ui

import android.app.Application
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.api.PromptFactory
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "FREX"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val parsedEvaluation: ParsedEvaluation? = null
)

data class ParsedEvaluation(
    val clbLevel: String,
    val score: Int,
    val skillsPracticed: String,
    val summary: String,
    val corrections: List<ParsedCorrection>,
    val vocabulary: List<ParsedVocab>,
    val homework: String
)

data class ParsedCorrection(
    val original: String,
    val corrected: String,
    val explanation: String,
    val clbImpact: String
)

data class ParsedVocab(
    val word: String,
    val translation: String,
    val example: String
)

class FrexViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FrexRepository

    // Database Observables
    val userProfile: StateFlow<UserProfile?>
    val sessionHistory: StateFlow<List<SessionRecord>>
    val errorLog: StateFlow<List<RecurringError>>
    val vocabularyList: StateFlow<List<VocabularyItem>>

    // UI States
    private val _activeMode = MutableStateFlow<String?>(null)
    val activeMode: StateFlow<String?> = _activeMode.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _messageInput = MutableStateFlow("")
    val messageInput: StateFlow<String> = _messageInput.asStateFlow()

    // Countdown timer for 8-min Reading Practice
    private val _readingTimerSeconds = MutableStateFlow(480)
    val readingTimerSeconds: StateFlow<Int> = _readingTimerSeconds.asStateFlow()
    private var readingTimer: CountDownTimer? = null

    // For Mock Test phase tracking
    private val _mockTestStage = MutableStateFlow(0) // 0: Speaking, 1: Listening, 2: Reading, 3: Writing, 4: Complete
    val mockTestStage: StateFlow<Int> = _mockTestStage.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = FrexRepository(database)

        userProfile = repository.userProfileFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        sessionHistory = repository.allSessionsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        errorLog = repository.allErrorsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        vocabularyList = repository.allVocabularyFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Save profile or Onboarding completion
    fun completeOnboarding(months: Int, starterFresh: Boolean, weakSkill: String) {
        viewModelScope.launch {
            val profile = UserProfile(
                id = 1,
                monthsToExam = months,
                isFreshStarter = starterFresh,
                weakestSkill = weakSkill,
                estimatedCLB = "CLB 5"
            )
            repository.saveProfile(profile)
        }
    }

    // Select standard study/simulator Mode
    fun selectMode(mode: String?) {
        _activeMode.value = mode
        _chatMessages.value = emptyList()
        _readingTimerSeconds.value = 480
        readingTimer?.cancel()

        if (mode != null) {
            startSessionInGemini(mode)
        }
    }

    fun updateMessageInput(input: String) {
        _messageInput.value = input
    }

    private fun startSessionInGemini(mode: String) {
        _isLoading.value = true
        val introUserPrompt = when (mode) {
            "SPEAKING PRACTICE" -> "Bonjour FREX! Please present my speaking practice prompt under the CLB 7 Speaking format. I am ready to practice speaking by typing my French response."
            "LISTENING PRACTICE" -> "Bonjour FREX! Let's start LISTENING PRACTICE. Output a simulated exam French transit audio conversation with 3 English comprehension questions."
            "READING PRACTICE" -> "Bonjour FREX! Create a CLB 7 Reading text passage (150-250 words) with 4 comprehension questions in English. Start the 8 minutes timer."
            "WRITING PRACTICE" -> "Bonjour FREX! Initiate a CLB 7 writing task prompt so I can construct a cohesive paragraph answer."
            "MOCK TEST" -> {
                _mockTestStage.value = 0
                "Bonjour FREX! I am ready to undergo the complete CLB 7 Mini-Mock Exam covering Speaking, Listening, Reading, and Writing stages sequentially. Generate Stage 1 (Speaking) task."
            }
            "FREE CONVERSATION" -> "Bonjour FREX! Let's speak French freely regarding professional careers or neighborhood life. Encourage and correct me!"
            else -> "Bonjour FREX! Let's study French."
        }

        val systemInstruction = getSystemInstructionForMode(mode)

        viewModelScope.launch(Dispatchers.IO) {
            val response = GeminiClient.generateContent(
                prompt = introUserPrompt,
                systemInstruction = systemInstruction
            )
            viewModelScope.launch(Dispatchers.Main) {
                _chatMessages.value = listOf(
                    ChatMessage(sender = "FREX", text = cleanXmlFromResponse(response))
                )
                _isLoading.value = false

                if (mode == "READING PRACTICE") {
                    startReadingTimer()
                }
            }
        }
    }

    private fun getSystemInstructionForMode(mode: String): String {
        return when (mode) {
            "SPEAKING PRACTICE" -> PromptFactory.getSpeakingPromptInstruction()
            "LISTENING PRACTICE" -> PromptFactory.getListeningPromptInstruction()
            "READING PRACTICE" -> PromptFactory.getReadingPromptInstruction()
            "WRITING PRACTICE" -> PromptFactory.getWritingPromptInstruction()
            "MOCK TEST" -> PromptFactory.getMockTestInstruction()
            "FREE CONVERSATION" -> PromptFactory.getFreeConversationInstruction()
            else -> PromptFactory.getFreeConversationInstruction()
        }
    }

    // Main user messaging function to converse with Coach
    fun sendMessage() {
        val text = _messageInput.value.trim()
        if (text.isEmpty() || _isLoading.value) return

        val userMsg = ChatMessage(sender = "user", text = text)
        val currentMsgs = _chatMessages.value + userMsg
        _chatMessages.value = currentMsgs
        _messageInput.value = ""
        _isLoading.value = true

        val mode = _activeMode.value ?: "FREE CONVERSATION"
        val systemInstruction = getSystemInstructionForMode(mode)

        // Cancel reading timer if they submitted
        if (mode == "READING PRACTICE") {
            readingTimer?.cancel()
        }

        // Gather history for context conversation (exclude large messages or just last 6 messages to prevent token bloat)
        val historyList = currentMsgs.dropLast(1).takeLast(6).map {
            Pair(if (it.sender == "user") it.text else "", if (it.sender == "FREX") it.text else "")
        }.filter { it.first.isNotEmpty() || it.second.isNotEmpty() }

        viewModelScope.launch(Dispatchers.IO) {
            val rawResponse = GeminiClient.generateContent(
                prompt = text,
                systemInstruction = systemInstruction,
                history = historyList
            )

            // Parse any evaluation blocks from the model's response
            val evaluation = parseEvaluationBlock(rawResponse)

            viewModelScope.launch(Dispatchers.Main) {
                val cleanedText = cleanXmlFromResponse(rawResponse)
                
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    sender = "FREX",
                    text = cleanedText,
                    parsedEvaluation = evaluation
                )
                _isLoading.value = false

                // If evaluation JSON is present, persist scores/metrics in the SQLite database automatically
                if (evaluation != null) {
                    saveEvaluationResult(evaluation)
                }

                // Advancing stages for Mock test state machine
                if (mode == "MOCK TEST") {
                    val nextStage = _mockTestStage.value + 1
                    if (nextStage <= 4) {
                        _mockTestStage.value = nextStage
                    }
                }
            }
        }
    }

    private fun startReadingTimer() {
        readingTimer?.cancel()
        _readingTimerSeconds.value = 480
        readingTimer = object : CountDownTimer(480000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _readingTimerSeconds.value = (millisUntilFinished / 1000).toInt()
            }

            override fun onFinish() {
                _readingTimerSeconds.value = 0
                // Push an automatic submit request if the user ran out of time
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    sender = "user",
                    text = "Times up! Let's submit my draft for evaluation."
                )
                sendMessage()
            }
        }.start()
    }

    private fun parseEvaluationBlock(text: String): ParsedEvaluation? {
        try {
            val startTag = "<evaluation_json>"
            val endTag = "</evaluation_json>"
            val startIndex = text.indexOf(startTag)
            val endIndex = text.indexOf(endTag)
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                val jsonStr = text.substring(startIndex + startTag.length, endIndex).trim()
                val obj = JSONObject(jsonStr)

                val correctionsList = mutableListOf<ParsedCorrection>()
                val correctionsArr = obj.optJSONArray("corrections")
                if (correctionsArr != null) {
                    for (i in 0 until correctionsArr.length()) {
                        val c = correctionsArr.getJSONObject(i)
                        correctionsList.add(
                            ParsedCorrection(
                                original = c.optString("original"),
                                corrected = c.optString("corrected"),
                                explanation = c.optString("explanation"),
                                clbImpact = c.optString("clbImpact")
                            )
                        )
                    }
                }

                val vocabList = mutableListOf<ParsedVocab>()
                val vocabArr = obj.optJSONArray("vocabulary")
                if (vocabArr != null) {
                    for (i in 0 until vocabArr.length()) {
                        val v = vocabArr.getJSONObject(i)
                        vocabList.add(
                            ParsedVocab(
                                word = v.optString("word"),
                                translation = v.optString("translation"),
                                example = v.optString("example")
                            )
                        )
                    }
                }

                return ParsedEvaluation(
                    clbLevel = obj.optString("clbLevel", "CLB 7"),
                    score = obj.optInt("score", 0),
                    skillsPracticed = obj.optString("skillsPracticed", "Bilingual Session"),
                    summary = obj.optString("summary", ""),
                    corrections = correctionsList,
                    vocabulary = vocabList,
                    homework = obj.optString("homework", "Revise today's corrections")
                )
            }
        } catch (e: Exception) {
            Log.e("Parser", "Error parsing evaluation XML json block", e)
        }
        return null
    }

    private fun cleanXmlFromResponse(text: String): String {
        val startTag = "<evaluation_json>"
        val endTag = "</evaluation_json>"
        val startIndex = text.indexOf(startTag)
        val endIndex = text.indexOf(endTag)
        return if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            // Cut evaluation JSON out of layout text for polished visual rendering
            text.substring(0, startIndex).trim() + "\n" + text.substring(endIndex + endTag.length).trim()
        } else {
            text
        }
    }

    private fun saveEvaluationResult(evaluation: ParsedEvaluation) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Session record
            repository.saveSession(
                SessionRecord(
                    mode = _activeMode.value ?: "FLEX COACH",
                    skillsPracticed = evaluation.skillsPracticed,
                    estimatedClbProgress = evaluation.clbLevel,
                    summary = evaluation.summary,
                    homework = evaluation.homework
                )
            )

            // 2. Map & log active mistakes
            for (c in evaluation.corrections) {
                if (c.original.isNotEmpty() && c.corrected.isNotEmpty()) {
                    repository.logError(
                        original = c.original,
                        corrected = c.corrected,
                        explanation = c.explanation,
                        clbImpact = c.clbImpact
                    )
                }
            }

            // 3. Map & log vocabulary items
            for (v in evaluation.vocabulary) {
                if (v.word.isNotEmpty()) {
                    repository.saveVocabulary(
                        word = v.word,
                        translation = v.translation,
                        example = v.example
                    )
                }
            }

            // 4. Update the user's performance level mapping
            userProfile.value?.let { profile ->
                repository.saveProfile(profile.copy(estimatedCLB = evaluation.clbLevel))
            }
        }
    }

    // Manual DB controls
    fun deleteErrorItem(item: RecurringError) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteError(item)
        }
    }

    fun deleteVocabularyItem(item: VocabularyItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteVocabulary(item)
        }
    }

    fun addManualVocab(word: String, trans: String, ex: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveVocabulary(word, trans, ex)
        }
    }

    fun resetProgress() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearSessions()
            repository.clearErrors()
            repository.clearVocabulary()
            repository.saveProfile(UserProfile(id = 1))
        }
    }

    override fun onCleared() {
        super.onCleared()
        readingTimer?.cancel()
    }
}
