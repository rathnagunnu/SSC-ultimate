package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.FirebaseAiRepository
import com.example.data.firebase.CloudSyncRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AiServiceMode
import com.example.data.model.AppLanguage
import com.example.data.model.AppStrings
import com.example.data.model.ThemeMode
import com.example.ui.components.AmbientGlassBackground
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.NavTabItem
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExploreHubScreen
import com.example.ui.screens.MockTestAndPyqScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PracticeToolsScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.performFirebaseSignOut
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.SscCglUltimateTheme
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            SscCglUltimateRoot()
        }
    }
}

@Composable
fun SscCglUltimateRoot() {
    val context = LocalContext.current.applicationContext
    var authLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        SscCglUltimateTheme(themeMode = ThemeMode.DARK, fontScale = 1.0f) {
            AuthScreen(
                selectedLanguage = authLanguage,
                onSelectLanguage = { authLanguage = it }
            )
        }
    } else {
        key(user.uid) {
            val databaseId = remember(context) { context.getString(R.string.firestore_database_id) }
            val vm: MainViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        MainViewModel(
                            db = AppDatabase.getInstance(context),
                            prefsRepo = UserPreferencesRepository(context),
                            cloudSyncRepo = CloudSyncRepository(databaseId),
                            aiRepository = FirebaseAiRepository(),
                            currentUserId = user.uid,
                            currentUserName = user.displayName.orEmpty().ifBlank { "Aspirant" },
                            currentUserEmail = user.email.orEmpty()
                        )
                    }
                }
            )
            AuthenticatedSscCglApp(vm = vm)
        }
    }
}

@Composable
private fun AuthenticatedSscCglApp(vm: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val topicProgress by vm.topicProgress.collectAsStateWithLifecycle()
    val mockAttempts by vm.mockAttempts.collectAsStateWithLifecycle()
    val flashcardReviews by vm.flashcardReviews.collectAsStateWithLifecycle()
    val studyTasks by vm.studyTasks.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val destResults by vm.destResults.collectAsStateWithLifecycle()
    val savedQuestions by vm.savedQuestions.collectAsStateWithLifecycle()
    val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
    val aiStreamState by vm.aiStreamState.collectAsStateWithLifecycle()
    val selectedAiMode by vm.selectedAiMode.collectAsStateWithLifecycle()
    val learnerLevel by vm.learnerLevel.collectAsStateWithLifecycle()
    val pendingAiPrompt by vm.pendingAiPrompt.collectAsStateWithLifecycle()
    val generatedMcq by vm.generatedMcq.collectAsStateWithLifecycle()
    val isGeneratingMcq by vm.isGeneratingMcq.collectAsStateWithLifecycle()
    val mcqError by vm.mcqError.collectAsStateWithLifecycle()
    val cloudAiQuestions by vm.cloudAiQuestions.collectAsStateWithLifecycle()
    val cloudSyncStatus by vm.cloudSyncStatus.collectAsStateWithLifecycle()
    val analytics by vm.analytics.collectAsStateWithLifecycle()

    SscCglUltimateTheme(
        themeMode = prefs.themeMode,
        fontScale = prefs.fontScale
    ) {
        if (!prefs.onboardingCompleted) {
            OnboardingScreen(
                onComplete = { name, lang, hours, theme ->
                    vm.completeOnboarding(name, lang, hours, theme)
                }
            )
            return@SscCglUltimateTheme
        }

        val lang = prefs.language
        var currentRoute by remember { mutableStateOf("home") }
        var practiceInitialTool by remember { mutableStateOf("flashcards") }
        var exploreInitialSection by remember { mutableStateOf("analytics") }

        BackHandler(enabled = currentRoute != "home") {
            currentRoute = "home"
        }

        val navItems = listOf(
            NavTabItem("home", AppStrings.navHome.get(lang), Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
            NavTabItem("syllabus", AppStrings.navSyllabus.get(lang), Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
            NavTabItem("tests", AppStrings.navTests.get(lang), Icons.Rounded.Quiz, Icons.Outlined.Quiz),
            NavTabItem("practice", AppStrings.navStudy.get(lang), Icons.Rounded.School, Icons.Outlined.School),
            NavTabItem("tutor", AppStrings.navTutor.get(lang), Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavTabItem("explore", AppStrings.navExplore.get(lang), Icons.Rounded.Explore, Icons.Outlined.Explore)
        )

        AmbientGlassBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 700.dp
                val glass = LocalGlassPalette.current

                val mainContent: @Composable () -> Unit = {
                    when (currentRoute) {
                        "home" -> DashboardScreen(
                            prefs = prefs,
                            analytics = analytics,
                            tasks = studyTasks,
                            onCycleLanguage = {
                                val next = when (lang) {
                                    AppLanguage.ENGLISH -> AppLanguage.TELUGU
                                    AppLanguage.TELUGU -> AppLanguage.HINDI
                                    AppLanguage.HINDI -> AppLanguage.ENGLISH
                                }
                                vm.setLanguage(next)
                            },
                            onToggleTask = vm::toggleTaskCompleted,
                            onNavigate = { currentRoute = it },
                            onOpenPracticeTool = { tool ->
                                practiceInitialTool = tool
                                currentRoute = "practice"
                            },
                            onOpenExploreSection = { sec ->
                                exploreInitialSection = sec
                                currentRoute = "explore"
                            }
                        )
                        "syllabus" -> SyllabusScreen(
                            language = lang,
                            progressMap = topicProgress,
                            onToggleComplete = vm::toggleTopicCompleted,
                            onToggleBookmark = vm::toggleTopicBookmarked,
                            onScheduleRevision = vm::recordTopicRevision,
                            onAskAiTutor = { prompt ->
                                vm.queueAiPrompt(prompt, AiServiceMode.TUTOR)
                                currentRoute = "tutor"
                            }
                        )
                        "tests" -> MockTestAndPyqScreen(
                            language = lang,
                            attempts = mockAttempts,
                            savedQuestions = savedQuestions,
                            aiGeneratedQuestions = cloudAiQuestions,
                            weakSubjectId = analytics.weakSubjectId,
                            onToggleSaveQuestion = { vm.toggleSavedQuestion(it) },
                            onAskAiTutor = { prompt ->
                                vm.queueAiPrompt(prompt, AiServiceMode.WEAKNESS)
                                currentRoute = "tutor"
                            },
                            onSaveMockAttempt = vm::saveMockAttempt
                        )
                        "practice" -> PracticeToolsScreen(
                            initialTool = practiceInitialTool,
                            language = lang,
                            flashcardReviews = flashcardReviews,
                            tasks = studyTasks,
                            notes = notes,
                            destResults = destResults,
                            onFlashcardResponse = vm::recordFlashcardResponse,
                            onFlashcardBookmark = vm::toggleFlashcardBookmark,
                            onAddTask = { title, sub, day, time, mins ->
                                vm.addStudyTask(title, sub, day, time, mins)
                            },
                            onToggleTask = vm::toggleTaskCompleted,
                            onRescheduleTask = vm::rescheduleTask,
                            onDeleteTask = vm::deleteStudyTask,
                            onGenerateSmartPlan = vm::generateSmartStudyPlan,
                            onSaveNote = vm::saveNote,
                            onDeleteNote = vm::deleteNote,
                            onSaveDestResult = vm::saveDestResult
                        )
                        "tutor" -> AiTutorScreen(
                            language = lang,
                            selectedMode = selectedAiMode,
                            learnerLevel = learnerLevel,
                            messages = aiMessages,
                            streamState = aiStreamState,
                            generatedMcq = generatedMcq,
                            isGeneratingMcq = isGeneratingMcq,
                            mcqError = mcqError,
                            pendingPrompt = pendingAiPrompt,
                            onConsumePendingPrompt = vm::consumePendingAiPrompt,
                            onSelectMode = vm::setAiMode,
                            onSelectLevel = vm::setLearnerLevel,
                            onSelectLanguage = vm::setLanguage,
                            onSendQuery = vm::sendAiQuery,
                            onGenerateMcq = vm::generateStructuredMcq,
                            onSaveGeneratedMcq = vm::saveGeneratedMcqToCloud,
                            onSubmitAiFeedback = vm::submitAiFeedback,
                            onClearChat = vm::clearAiChat
                        )
                        else -> ExploreHubScreen(
                            initialSection = exploreInitialSection,
                            prefs = prefs,
                            analytics = analytics,
                            mockAttempts = mockAttempts,
                            accountName = vm.currentUserName,
                            accountEmail = vm.currentUserEmail,
                            cloudSyncStatus = cloudSyncStatus,
                            onSetLanguage = vm::setLanguage,
                            onSetThemeMode = vm::setThemeMode,
                            onSetFontScale = vm::setFontScale,
                            onSetDailyTargetHours = vm::setDailyTargetHours,
                            onUpdateNotificationPrefs = vm::updateNotificationPrefs,
                            onAskAiExplore = { prompt, mode ->
                                vm.queueAiPrompt(prompt, mode)
                                currentRoute = "tutor"
                            },
                            onSignOut = {
                                scope.launch { performFirebaseSignOut(context) }
                            },
                            onDeleteCloudAccount = {
                                scope.launch {
                                    vm.deleteCloudAccountData()
                                    performFirebaseSignOut(context)
                                }
                            }
                        )
                    }
                }

                if (isWideScreen) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = glass.navBarFill,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentRoute = item.route },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            mainContent()
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        mainContent()
                        FloatingGlassNavBar(
                            items = navItems,
                            selectedRoute = currentRoute,
                            onSelect = { currentRoute = it },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
