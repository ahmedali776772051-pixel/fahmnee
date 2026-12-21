package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOut
import com.example.data.FahhemniRepository
import com.example.data.GeminiAiRepository
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.ui.components.ProComparisonSheet
import com.example.ui.screens.AnalyzerScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudyPlanScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.theme.FahhemniTheme
import com.example.viewmodel.AppDataViewModel
import com.example.viewmodel.TutorAndDocsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class AppDest(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TUTOR(R.string.nav_tutor, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tutor"),
    ANALYZE(R.string.nav_analyze, Icons.Rounded.DocumentScanner, Icons.Outlined.DocumentScanner, "nav_analyze"),
    PRACTICE(R.string.nav_practice, Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_practice"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun FahhemniApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        FahhemniTheme(themeMode = ThemeMode.SYSTEM) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            AuthenticatedShell(currentUserId = uid)
        }
    }
}

@Composable
private fun AuthenticatedShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val repo = remember(currentUserId) { FahhemniRepository(context) }
    val aiRepo = remember { GeminiAiRepository() }

    val dataVm: AppDataViewModel = viewModel(
        key = "data_$currentUserId",
        factory = viewModelFactory {
            initializer { AppDataViewModel(repo, aiRepo) }
        }
    )
    val tutorVm: TutorAndDocsViewModel = viewModel(
        key = "tutor_$currentUserId",
        factory = viewModelFactory {
            initializer { TutorAndDocsViewModel(repo, aiRepo) }
        }
    )

    val profileState by dataVm.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val themeOverride by dataVm.themeOverride.collectAsStateWithLifecycle()
    val activeTheme = themeOverride ?: ThemeMode.fromWire(profile?.themeMode)

    val activitiesState by dataVm.activitiesState.collectAsStateWithLifecycle()
    val activities = (activitiesState as? UiState.Success)?.data.orEmpty()
    val quizzesState by dataVm.quizzesState.collectAsStateWithLifecycle()
    val quizzes = (quizzesState as? UiState.Success)?.data.orEmpty()
    val flashcardsState by dataVm.flashcardsState.collectAsStateWithLifecycle()
    val flashcards = (flashcardsState as? UiState.Success)?.data.orEmpty()
    val plansState by dataVm.studyPlansState.collectAsStateWithLifecycle()
    val plans = (plansState as? UiState.Success)?.data.orEmpty()

    val quizGenState by dataVm.quizGenerationState.collectAsStateWithLifecycle()
    val gradingInProgress by dataVm.gradingInProgress.collectAsStateWithLifecycle()
    val flashcardGenState by dataVm.flashcardGenState.collectAsStateWithLifecycle()
    val planGenState by dataVm.planGenState.collectAsStateWithLifecycle()
    val snackbarMsg by dataVm.snackbarMessage.collectAsStateWithLifecycle()

    val convsState by tutorVm.conversationsState.collectAsStateWithLifecycle()
    val conversations = (convsState as? UiState.Success)?.data.orEmpty()
    val activeConvId by tutorVm.activeConversationId.collectAsStateWithLifecycle()
    val messages by tutorVm.messagesState.collectAsStateWithLifecycle()
    val streamingReply by tutorVm.streamingReply.collectAsStateWithLifecycle()
    val isSending by tutorVm.isSending.collectAsStateWithLifecycle()
    val tutorError by tutorVm.tutorError.collectAsStateWithLifecycle()
    val tutorSubject by tutorVm.selectedSubject.collectAsStateWithLifecycle()

    val docsState by tutorVm.documentsState.collectAsStateWithLifecycle()
    val savedDocs = (docsState as? UiState.Success)?.data.orEmpty()
    val loadedMedia by tutorVm.loadedMedia.collectAsStateWithLifecycle()
    val mediaLoading by tutorVm.mediaLoading.collectAsStateWithLifecycle()
    val analysisState by tutorVm.analysisState.collectAsStateWithLifecycle()

    var currentDest by remember { mutableStateOf(AppDest.HOME) }
    var practiceTab by remember { mutableIntStateOf(0) }
    var showStudyPlanScreen by remember { mutableStateOf(false) }
    var showProSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        val m = snackbarMsg
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            dataVm.consumeSnackbar()
        }
    }

    // Back handler returns from secondary sub-screens to Home
    if (!showStudyPlanScreen && currentDest != AppDest.HOME) {
        BackHandler { currentDest = AppDest.HOME }
    }

    FahhemniTheme(themeMode = activeTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail && !showStudyPlanScreen) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            AppDest.entries.forEach { dest ->
                                val selected = currentDest == dest
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        showStudyPlanScreen = false
                                        currentDest = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                ) {
                    if (useRail && !showStudyPlanScreen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppDest.entries.forEach { dest ->
                                val selected = currentDest == dest
                                val label = stringResource(dest.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        showStudyPlanScreen = false
                                        currentDest = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (showStudyPlanScreen) {
                            StudyPlanScreen(
                                studyPlans = plans,
                                genState = planGenState,
                                onClearGenState = dataVm::clearPlanGenState,
                                onGeneratePlan = dataVm::generateStudyPlan,
                                onToggleTask = dataVm::toggleTaskCompleted,
                                onEditTask = dataVm::updateTask,
                                onDeletePlan = dataVm::deletePlan,
                                onBack = { showStudyPlanScreen = false }
                            )
                        } else {
                            when (currentDest) {
                                AppDest.HOME -> HomeScreen(
                                    profile = profile,
                                    themeMode = activeTheme,
                                    activities = activities,
                                    quizzes = quizzes,
                                    flashcards = flashcards,
                                    studyPlans = plans,
                                    onToggleTheme = {
                                        val next = when (activeTheme) {
                                            ThemeMode.DARK -> ThemeMode.LIGHT
                                            else -> ThemeMode.DARK
                                        }
                                        dataVm.setThemeMode(next)
                                    },
                                    onQuickAsk = { q ->
                                        tutorVm.startNewConversation()
                                        currentDest = AppDest.TUTOR
                                        tutorVm.sendMessage(q, dataVm.canUseAi())
                                    },
                                    onOpenTutor = { currentDest = AppDest.TUTOR },
                                    onOpenCameraAnalysis = { currentDest = AppDest.ANALYZE },
                                    onOpenPdfAnalysis = { currentDest = AppDest.ANALYZE },
                                    onOpenQuiz = {
                                        practiceTab = 0
                                        currentDest = AppDest.PRACTICE
                                    },
                                    onOpenFlashcards = {
                                        practiceTab = 1
                                        currentDest = AppDest.PRACTICE
                                    },
                                    onOpenStudyPlan = { showStudyPlanScreen = true },
                                    onOpenProSheet = { showProSheet = true }
                                )

                                AppDest.TUTOR -> TutorScreen(
                                    conversations = conversations,
                                    activeConversationId = activeConvId,
                                    messages = messages,
                                    streamingReply = streamingReply,
                                    isSending = isSending,
                                    tutorError = tutorError,
                                    selectedSubject = tutorSubject,
                                    onSelectSubject = tutorVm::selectSubject,
                                    onSelectConversation = tutorVm::selectConversation,
                                    onNewConversation = tutorVm::startNewConversation,
                                    onDeleteConversation = tutorVm::deleteConversation,
                                    onSendMessage = { txt -> tutorVm.sendMessage(txt, dataVm.canUseAi()) },
                                    onClearError = tutorVm::clearTutorError,
                                    onNotify = dataVm::postMessage
                                )

                                AppDest.ANALYZE -> AnalyzerScreen(
                                    loadedMedia = loadedMedia,
                                    mediaLoading = mediaLoading,
                                    analysisState = analysisState,
                                    savedDocuments = savedDocs,
                                    onImageSelected = { uri -> tutorVm.loadImage(context, uri) },
                                    onPdfSelected = { uri -> tutorVm.loadPdf(context, uri) },
                                    onClearMedia = tutorVm::clearLoadedMedia,
                                    onAnalyze = { mode, subj ->
                                        tutorVm.analyzeCurrentMedia(mode, subj, dataVm.canUseAnalysis())
                                    },
                                    onOpenSaved = tutorVm::openSavedDocument,
                                    onDeleteSaved = tutorVm::deleteDocument,
                                    onCreateQuizFromDoc = { doc ->
                                        val source = buildString {
                                            appendLine(doc.summary)
                                            appendLine(doc.explanation)
                                            appendLine(doc.extractedText)
                                        }
                                        practiceTab = 0
                                        currentDest = AppDest.PRACTICE
                                        dataVm.generateQuiz(
                                            subject = doc.subject.ifBlank { "عام" },
                                            topic = doc.title,
                                            difficulty = "medium",
                                            count = 5,
                                            types = listOf("mcq", "tf"),
                                            sourceContent = source
                                        )
                                    },
                                    onCreateFlashcardsFromDoc = { doc ->
                                        val source = buildString {
                                            appendLine(doc.summary)
                                            appendLine(doc.keyPoints.joinToString("\n"))
                                            appendLine(doc.explanation)
                                        }
                                        practiceTab = 1
                                        currentDest = AppDest.PRACTICE
                                        dataVm.generateFlashcardsFromText(
                                            subject = doc.subject.ifBlank { "عام" },
                                            sourceTitle = doc.title,
                                            content = source
                                        )
                                    },
                                    onNotify = dataVm::postMessage
                                )

                                AppDest.PRACTICE -> PracticeScreen(
                                    selectedTab = practiceTab,
                                    onSelectTab = { practiceTab = it },
                                    savedQuizzes = quizzes,
                                    activeQuizState = quizGenState,
                                    gradingInProgress = gradingInProgress,
                                    onGenerateQuiz = { subj, topic, diff, count, types ->
                                        dataVm.generateQuiz(subj, topic, diff, count, types)
                                    },
                                    onSubmitQuiz = dataVm::submitQuiz,
                                    onClearActiveQuiz = dataVm::clearActiveQuiz,
                                    onOpenSavedQuiz = dataVm::openSavedQuiz,
                                    onDeleteQuiz = dataVm::deleteQuiz,
                                    flashcards = flashcards,
                                    flashcardGenState = flashcardGenState,
                                    onClearFlashcardGenState = dataVm::clearFlashcardGenState,
                                    onAddManualFlashcard = dataVm::addManualFlashcard,
                                    onGenerateFlashcardsFromText = { subj, title, content ->
                                        dataVm.generateFlashcardsFromText(subj, title, content)
                                    },
                                    onReviewFlashcard = dataVm::reviewFlashcard,
                                    onDeleteFlashcard = dataVm::deleteFlashcard
                                )

                                AppDest.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    themeMode = activeTheme,
                                    quizzes = quizzes,
                                    onChangeTheme = dataVm::setThemeMode,
                                    onUpdateProfile = { name, level, favs ->
                                        dataVm.updateProfile(name, level, favs)
                                    },
                                    onOpenStudyPlan = { showStudyPlanScreen = true },
                                    onOpenProSheet = { showProSheet = true },
                                    onSignOut = {
                                        signOut(credentialManager = credentialManager, scope = scope)
                                    },
                                    onDeleteAccount = {
                                        dataVm.deleteAccount(
                                            onComplete = {
                                                signOut(credentialManager = credentialManager, scope = scope)
                                            },
                                            onError = { err -> dataVm.postMessage(err) }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showProSheet) {
                ProComparisonSheet(onDismiss = { showProSheet = false })
            }
        }
    }
}
