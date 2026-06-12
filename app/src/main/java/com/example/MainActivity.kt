package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.ChatMessage
import com.example.ui.FrexViewModel
import com.example.ui.ParsedCorrection
import com.example.ui.ParsedEvaluation
import com.example.ui.ParsedVocab
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CorrectionBgGreen
import com.example.ui.theme.CorrectionBgRed
import com.example.ui.theme.CorrectionTextGreen
import com.example.ui.theme.CorrectionTextRed
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.FrenchBlue
import com.example.ui.theme.FrenchRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LightSlate
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkSlate)
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    FrexApp(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkSlate)
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun FrexApp(
    viewModel: FrexViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val activeMode by viewModel.activeMode.collectAsStateWithLifecycle()

    Box(modifier = modifier) {
        if (userProfile == null) {
            // Under Onboarding Mode
            OnboardingScreen(
                onComplete = { months, fresh, skill ->
                    viewModel.completeOnboarding(months, fresh, skill)
                }
            )
        } else {
            // Profile is established, load Elite Coach Dashboard and Interactive Simulator
            MainWorkspace(viewModel = viewModel, profile = userProfile!!)
        }
    }
}

// ONBOARDING SCREEN
@Composable
fun OnboardingScreen(
    onComplete: (months: Int, starterFresh: Boolean, weakSkill: String) -> Unit
) {
    var monthsToExam by remember { mutableStateOf(3) }
    var isFreshStarter by remember { mutableStateOf(true) }
    var weakestSkill by remember { mutableStateOf("Writing") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("onboarding_container"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            TricolorRibbon()
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "FREX",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 4.sp
            )
            Text(
                text = "Elite French Exam Coach",
                color = GoldAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Bonjour! I am FREX — your personal CLB 7 French coach. My only goal is to prepare and get you to pass the CLB 7 benchmark. Nothing more, nothing less.",
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "1. How many months before your exam?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..6).forEach { m ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (monthsToExam == m) FrenchBlue else LightSlate)
                                    .clickable { monthsToExam = m }
                                    .testTag("month_opt_$m"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$m",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = "Duration: $monthsToExam Month(s) left till final testing.",
                        color = GoldAccent,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "2. Prior exposure or starting fresh?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { isFreshStarter = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fresh_starter_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFreshStarter) FrenchBlue else LightSlate
                            )
                        ) {
                            Text("Starting Fresh", color = Color.White)
                        }
                        Button(
                            onClick = { isFreshStarter = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studied_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isFreshStarter) FrenchBlue else LightSlate
                            )
                        ) {
                            Text("Studied Before", color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "3. Which skill feels weakest right now?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    val skills = listOf("Speaking", "Listening", "Reading", "Writing")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        skills.forEach { skill ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (weakestSkill == skill) FrenchRed else LightSlate)
                                    .clickable { weakestSkill = skill }
                                    .padding(vertical = 10.dp)
                                    .testTag("weak_skill_$skill"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = skill,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { onComplete(monthsToExam, isFreshStarter, weakestSkill) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_continue_button"),
                colors = ButtonDefaults.buttonColors(containerColor = FrenchBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("COMMENCE TODAY'S DRILL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start")
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// MAIN ACTIVE WORKSPACE
@Composable
fun MainWorkspace(
    viewModel: FrexViewModel,
    profile: UserProfile
) {
    val activeMode by viewModel.activeMode.collectAsStateWithLifecycle()
    val errorLog by viewModel.errorLog.collectAsStateWithLifecycle()
    val vocabularyList by viewModel.vocabularyList.collectAsStateWithLifecycle()
    val sessionHistory by viewModel.sessionHistory.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Coach Room, 1: Error Vault, 2: Vocab Bank, 3: Roadmap

    Column(modifier = Modifier.fillMaxSize()) {
        // App top header
        TricolorRibbon()
        HeaderBar(profile = profile, activeMode = activeMode, onExit = { viewModel.selectMode(null) })

        // Tab Navigation
        ScrollableTabRow(
            selectedTabIndex = activeTab,
            containerColor = CardSlate,
            contentColor = Color.White,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = "Coach Classroom", sizeModifier(18))
                    Text("COACH ROOM", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    BadgedBox(badge = {
                        if (errorLog.isNotEmpty()) {
                            Badge(containerColor = FrenchRed) { Text("${errorLog.size}", color = Color.White) }
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Error, contentDescription = "Errors", sizeModifier(18))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ERROR VAULT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Book, contentDescription = "Vocab", sizeModifier(18))
                    Text("VOCAB BANK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.History, contentDescription = "Syllabus Progress", sizeModifier(18))
                    Text("SYLLABUS & HISTORY", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(DarkSlate)
        ) {
            when (activeTab) {
                0 -> CoachRoomTab(viewModel = viewModel, activeMode = activeMode, profile = profile)
                1 -> ErrorVaultTab(errorLog = errorLog, onDelete = { viewModel.deleteErrorItem(it) }, onReset = { viewModel.resetProgress() })
                2 -> VocabBankTab(vocabList = vocabularyList, onDelete = { viewModel.deleteVocabularyItem(it) }, onAddManual = { w, t, e -> viewModel.addManualVocab(w, t, e) })
                3 -> RoadmapTab(profile = profile, history = sessionHistory, onResetAll = { viewModel.resetProgress() })
            }
        }
    }
}

// 0: COACH ROOM TAB
@Composable
fun CoachRoomTab(
    viewModel: FrexViewModel,
    activeMode: String?,
    profile: UserProfile
) {
    if (activeMode == null) {
        // Show study metrics dashboard and Launcher mode buttons
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dashboard summary cards
            DashboardStatsCard(profile = profile)

            // Practice Mode Grid
            Text(
                text = "CHOOSE EXAM PRACTICE FOCUS",
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val modesList = listOf(
                    Triple("SPEAKING PRACTICE", "Type spoken responses in French; get strict feedback on vocabulary & fluencies.", Icons.Default.Mic),
                    Triple("LISTENING PRACTICE", "Simulate oral audio conversations, answers in English to grade fine details.", Icons.Default.Hearing),
                    Triple("READING PRACTICE", "CLB 7 articles with comprehension checks under a realistic 8-min timer.", Icons.Default.MenuBook),
                    Triple("WRITING PRACTICE", "Draft formal administrative texts; receive word count and formatted edits.", Icons.Default.Edit),
                    Triple("MOCK TEST", "Simulate full 4-phased consecutive exam sequence with detailed diagnostic reports.", Icons.Default.Assignment),
                    Triple("FREE CONVERSATION", "Fluid French conversation with inline error logs [Correction: error -> correct].", Icons.Default.Forum)
                )

                items(modesList) { (mode, desc, icon) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectMode(mode) }
                            .testTag("mode_card_${mode.replace(" ", "_")}"),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(FrenchBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = icon, contentDescription = null, tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = mode, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = desc, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                            }
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Go", tint = Color.DarkGray, modifier = sizeModifier(16))
                        }
                    }
                }
            }
        }
    } else {
        // Simulator / Streaming active feedback environment
        ActiveSimulationView(viewModel = viewModel, activeMode = activeMode)
    }
}

// SIMULATOR ACTIVE CHAT SCREEN
@Composable
fun ActiveSimulationView(
    viewModel: FrexViewModel,
    activeMode: String
) {
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val messageInput by viewModel.messageInput.collectAsStateWithLifecycle()
    val timerSeconds by viewModel.readingTimerSeconds.collectAsStateWithLifecycle()
    val mockStage by viewModel.mockTestStage.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Mode Header Indicators (e.g. Timer or Mock Test phases)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightSlate)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isLoading) GoldAccent else Color.Green)
                )
                Text(
                    text = "$activeMode SIMULATOR",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }

            // Display timer for reading
            if (activeMode == "READING PRACTICE") {
                val mins = timerSeconds / 60
                val secs = timerSeconds % 60
                val timerColor = if (timerSeconds < 60) FrenchRed else GoldAccent
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timer, contentDescription = "Timer", tint = timerColor, modifier = sizeModifier(16))
                    Text(
                        text = String.format("%02d:%02d LEFT", mins, secs),
                        color = timerColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Display stage indicator for mock tests
            if (activeMode == "MOCK TEST") {
                val stageLabel = when (mockStage) {
                    0 -> "STAGE 1/4: SPEAKING"
                    1 -> "STAGE 2/4: LISTENING"
                    2 -> "STAGE 3/4: READING"
                    3 -> "STAGE 4/4: WRITING"
                    else -> "COMPLETE"
                }
                Text(
                    text = stageLabel,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Live chat transcripts viewport
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(10.dp)) }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = FrenchBlue, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("FREX is writing correction...", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }

            items(chatMessages.reversed()) { msg ->
                MessageItem(message = msg)
            }
        }

        // Action controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = messageInput,
                    onValueChange = { viewModel.updateMessageInput(it) },
                    placeholder = { Text("Tapez en français / Type in French...", color = Color.Gray, fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text_field"),
                    maxLines = 4,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DarkSlate,
                        unfocusedContainerColor = DarkSlate,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = FrenchBlue,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { viewModel.sendMessage() })
                )

                FloatingActionButton(
                    onClick = { viewModel.sendMessage() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_button"),
                    containerColor = if (messageInput.trim().isNotEmpty()) FrenchBlue else LightSlate,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}

// CHAT MESSAGE ITEM BUBBLES
@Composable
fun MessageItem(message: ChatMessage) {
    val isUser = message.sender == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(0.85f),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) FrenchBlue else LightSlate
                ),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 0.dp,
                    bottomEnd = if (isUser) 0.dp else 16.dp
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Accent ribbon for coach responses
                    if (!isUser) {
                        Text(
                            text = "FREX COACH",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Text(
                        text = message.text,
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // If the response from FREX contains a structured evaluation block, render it as interactive cards!
        if (message.parsedEvaluation != null) {
            Spacer(modifier = Modifier.height(8.dp))
            EvaluationReportCard(evaluation = message.parsedEvaluation)
        }
    }
}

// EVALUATION CARDS
@Composable
fun EvaluationReportCard(evaluation: ParsedEvaluation) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2F)),
        border = BorderStroke(1.2.dp, GoldAccent),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Gold Title Ribbon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = "Scored", tint = GoldAccent)
                    Text("CLB 7 EVALUATION GRADE", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(FrenchRed)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = evaluation.clbLevel, color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Score Out of 10 slider representation
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Performance Index:", color = Color.Gray, fontSize = 12.sp)
                Text("${evaluation.score} / 10", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            LinearProgressIndicator(
                progress = { evaluation.score / 10f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (evaluation.score >= 7) Color.Green else GoldAccent,
                trackColor = LightSlate,
            )

            if (evaluation.summary.isNotEmpty()) {
                Text(
                    text = "Summary: ${evaluation.summary}",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Correction blocks
            if (evaluation.corrections.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = Color.DarkGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("STRICT EXAM CORRECTIONS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                evaluation.corrections.forEach { correction ->
                    CorrectionItem(correction = correction)
                }
            }

            // Vocabulary learned
            if (evaluation.vocabulary.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = Color.DarkGray, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text("EXAM VOCABULARY IN CONTEXT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                evaluation.vocabulary.forEach { vocab ->
                    VocabExplanationItem(vocab = vocab)
                }
            }

            // Homework assignment block
            if (evaluation.homework.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightSlate),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AssignmentLate, contentDescription = "Homework", tint = Color.White, modifier = sizeModifier(16))
                            Text("Assign Homework:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text(text = evaluation.homework, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

// CORRECTION ITEM CARD
@Composable
fun CorrectionItem(correction: ParsedCorrection) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Incorrect
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(CorrectionBgRed)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(imageVector = Icons.Default.Cancel, contentDescription = "Wrong", tint = CorrectionTextRed, modifier = sizeModifier(14))
                Text(
                    text = "Incorrect: " + correction.original,
                    color = CorrectionTextRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Corrected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(CorrectionBgGreen)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Corrected", tint = CorrectionTextGreen, modifier = sizeModifier(14))
                Text(
                    text = "Suggéré: " + correction.corrected,
                    color = CorrectionTextGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Explanatives
            Text(
                text = "Explanation: " + correction.explanation,
                color = Color.LightGray,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // CLB Impact
            Text(
                text = "CLB 7 Impact: " + correction.clbImpact,
                color = GoldAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

// VOCAB ITEM CARD
@Composable
fun VocabExplanationItem(vocab: ParsedVocab) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = vocab.word, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = vocab.translation, color = Color.White, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Contextual usage: " + vocab.example,
                color = Color.LightGray,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

// 1: ERROR VAULT TAB
@Composable
fun ErrorVaultTab(
    errorLog: List<RecurringError>,
    onDelete: (RecurringError) -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("MISTAKE VAULT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Spaced repetition logs & repeating errors count", color = Color.Gray, fontSize = 12.sp)
            }

            if (errorLog.isNotEmpty()) {
                Button(
                    onClick = onReset,
                    colors = ButtonDefaults.buttonColors(containerColor = FrenchRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Clear Logs", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        if (errorLog.isEmpty()) {
            EmptyListStatePlaceholder(
                text = "Excellent! You have zero logged repeat mistakes. Run speaking or writing test exercises to populate this notebook automatically.",
                icon = Icons.Default.CheckCircle
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(errorLog) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (item.count >= 2) FrenchRed else LightSlate)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (item.count >= 2) "RECURRING ERROR (${item.count}x)" else "Mistake (1x)",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = Color.DarkGray,
                                    modifier = Modifier
                                        .clickable { onDelete(item) }
                                        .testTag("delete_err_btn_${item.id}")
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Original incorrect
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CorrectionBgRed)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Your version: " + item.originalText,
                                    color = CorrectionTextRed,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            // Corrected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CorrectionBgGreen)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Correct French: " + item.correctedText,
                                    color = CorrectionTextGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Grammar: " + item.explanation, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "CLB 7 Impact: " + item.clbImpact, color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// 2: VOCABULARY BANK TAB
@Composable
fun VocabBankTab(
    vocabList: List<VocabularyItem>,
    onDelete: (VocabularyItem) -> Unit,
    onAddManual: (word: String, trans: String, ex: String) -> Unit
) {
    var isAddingManual by remember { mutableStateOf(false) }
    var word by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("VOCABULARY BANK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Word notebook paired with example sentences", color = Color.Gray, fontSize = 12.sp)
            }

            Button(
                onClick = { isAddingManual = !isAddingManual },
                colors = ButtonDefaults.buttonColors(containerColor = FrenchBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isAddingManual) "Cancel" else "Add Word", color = Color.White, fontSize = 12.sp)
            }
        }

        // Manual vocabulary adding sheet
        AnimatedVisibility(
            visible = isAddingManual,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Log Custom Vocabulary in Context", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    OutlinedTextField(
                        value = word,
                        onValueChange = { word = it },
                        label = { Text("French Word / expression", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = transparentTextFieldColors()
                    )
                    OutlinedTextField(
                        value = translation,
                        onValueChange = { translation = it },
                        label = { Text("English Translation", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = transparentTextFieldColors()
                    )
                    OutlinedTextField(
                        value = example,
                        onValueChange = { example = it },
                        label = { Text("French contextual sentence examples", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = transparentTextFieldColors()
                    )

                    Button(
                        onClick = {
                            if (word.isNotBlank() && translation.isNotBlank()) {
                                onAddManual(word, translation, example)
                                word = ""
                                translation = ""
                                example = ""
                                isAddingManual = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("vocab_save_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = FrenchBlue)
                    ) {
                        Text("Add to Database", color = Color.White)
                    }
                }
            }
        }

        if (vocabList.isEmpty()) {
            EmptyListStatePlaceholder(
                text = "No saved vocabulary. Practice in Speaking or Free Conversation. FREX will parse and populate your vocabulary notebook automatically.",
                icon = Icons.Default.Book
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(vocabList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = item.word, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = item.translation, color = Color.White, fontSize = 13.sp)
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.DarkGray,
                                        modifier = Modifier
                                            .clickable { onDelete(item) }
                                            .testTag("delete_vocab_btn_${item.id}")
                                    )
                                }
                            }
                            if (item.exampleSentence.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(DarkSlate)
                                        .padding(8.dp)
                                ) {
                                    Text(text = "Ex: " + item.exampleSentence, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3: ROADMAP & HISTORIC SESSIONS TAB
@Composable
fun RoadmapTab(
    profile: UserProfile,
    history: List<SessionRecord>,
    onResetAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("6-MONTH EXAM TRAINING STRATEGY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Dynamic syllabus matching your target timelines", color = Color.Gray, fontSize = 12.sp)
        }

        item {
            // Outline the 6-month roadmap
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val roadStages = listOf(
                        "Month 1" to "Phonetics, basic present tense, 500 core vocabulary words.",
                        "Month 2" to "Past tenses (passé composé + imparfait), simple paragraph writings.",
                        "Month 3" to "Subjunctive mood basics, conditional tenses, pronoun integrations.",
                        "Month 4" to "Topic expressivity, listening dialogs at near-native testing speeds.",
                        "Month 5" to "Intensive weakest-skill drilling, advanced letters structured layouts.",
                        "Month 6" to "Weekly mini mock test repeats, strategy adjustments, readiness secure."
                    )

                    roadStages.forEachIndexed { idx, pair ->
                        val isFinished = (profile.monthsToExam > (6 - idx))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isFinished) FrenchBlue else LightSlate),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isFinished) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = "Finished", tint = Color.White, modifier = sizeModifier(12))
                                } else {
                                    Text(text = "${idx + 1}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column {
                                Text(
                                    text = pair.first,
                                    color = if (isFinished) Color.White else Color.Gray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(text = pair.second, color = Color.LightGray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Divider(color = Color.DarkGray, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text("STUDY SESSION HISTORY LOGS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (history.isEmpty()) {
            item {
                EmptyListStatePlaceholder(
                    text = "No logs recorded yet. Begin practice inside Coach Room to log evaluations directly into the SQLite data logs.",
                    icon = Icons.Default.History
                )
            }
        } else {
            items(history) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = record.mode, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(FrenchBlue)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(text = record.estimatedClbProgress, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Summary: " + record.summary, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
                        if (record.homework.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Homework: " + record.homework, color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onResetAll,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_progress_button"),
                colors = ButtonDefaults.buttonColors(containerColor = FrenchRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("RESET ALL STUDENT DATA Progress", color = Color.White)
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// SHARED UTILITY DESIGNS
@Composable
fun DashboardStatsCard(profile: UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Student Profile", tint = GoldAccent)
                Text(text = "STUDENT PROFILE PROGRESS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Target Grade:", color = Color.Gray, fontSize = 11.sp)
                    Text("CLB 7", color = GoldAccent, fontWeight = FontWeight.Black, fontSize = 20.sp)
                }
                Column {
                    Text("Current Progress:", color = Color.Gray, fontSize = 11.sp)
                    Text(profile.estimatedCLB, color = Color.Green, fontWeight = FontWeight.Black, fontSize = 20.sp)
                }
                Column {
                    Text("Timeline Left:", color = Color.Gray, fontSize = 11.sp)
                    Text("${profile.monthsToExam} Month(s)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.DarkGray, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Text("Weakest Skill Anchor:", color = Color.Gray, fontSize = 11.sp)
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(FrenchRed))
                    Text(profile.weakestSkill, color = Color.LightGray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EmptyListStatePlaceholder(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = LightSlate, modifier = Modifier.size(40.dp))
            Text(
                text = text,
                color = Color.Gray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun HeaderBar(
    profile: UserProfile,
    activeMode: String?,
    onExit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSlate)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "FREX CLB 7",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            )
            Text(text = "Exclusively French Exam Grader", color = Color.LightGray, fontSize = 10.sp)
        }

        if (activeMode != null) {
            Button(
                onClick = onExit,
                modifier = Modifier.testTag("exit_session_button"),
                colors = ButtonDefaults.buttonColors(containerColor = FrenchRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Exit Drill", color = Color.White, fontSize = 12.sp)
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(FrenchBlue)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = "Target: CLB 7", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun TricolorRibbon() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(FrenchBlue)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(FrenchRed)
        )
    }
}

@Composable
fun transparentTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FrenchBlue,
    unfocusedBorderColor = LightSlate,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = Color.Gray,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = DarkSlate,
    unfocusedContainerColor = DarkSlate
)

fun sizeModifier(size: Int) = Modifier.size(size.dp)
