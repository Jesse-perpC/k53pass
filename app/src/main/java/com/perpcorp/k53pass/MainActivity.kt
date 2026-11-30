package com.perpcorp.k53pass

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.perpcorp.k53pass.auth.AuthScreen
import com.perpcorp.k53pass.auth.signOut
import com.perpcorp.k53pass.data.ProgressSyncRepository
import com.perpcorp.k53pass.model.PracticeMode
import com.perpcorp.k53pass.model.UiState
import com.perpcorp.k53pass.model.VehicleCode
import com.perpcorp.k53pass.ui.screens.BookingScreen
import com.perpcorp.k53pass.ui.screens.FlashcardsScreen
import com.perpcorp.k53pass.ui.screens.HomeScreen
import com.perpcorp.k53pass.ui.screens.PracticeSessionScreen
import com.perpcorp.k53pass.ui.screens.ProgressScreen
import com.perpcorp.k53pass.ui.screens.ScoreResultScreen
import com.perpcorp.k53pass.ui.screens.TestsHubScreen
import com.perpcorp.k53pass.ui.theme.K53PassTheme
import com.perpcorp.k53pass.viewmodel.DashboardViewModel
import com.perpcorp.k53pass.viewmodel.PracticeSessionViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Initialises Firebase and returns a usable [FirebaseAuth], or `null` when the build carries no
 * Firebase configuration (no bundled `google-services.json`, e.g. CI or a fully offline build).
 *
 * Calling `Firebase.auth` without a default [FirebaseApp] throws, so the app must degrade to the
 * offline-only experience instead of crashing during Activity creation.
 */
private fun initializeFirebaseAuth(context: Context): FirebaseAuth? = runCatching {
    if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context) ?: return@runCatching null
    }
    FirebaseAuth.getInstance()
}.getOrNull()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val firebaseAuth = initializeFirebaseAuth(this)
        enableEdgeToEdge()
        setContent {
            K53PassTheme {
                K53AppRoot(auth = firebaseAuth)
            }
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TESTS(R.string.nav_practice, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tests"),
    SIGNS(R.string.nav_flashcards, Icons.Filled.Style, Icons.Outlined.Style, "nav_signs"),
    BOOK(R.string.nav_book, Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable, "nav_book"),
    PROGRESS(R.string.nav_progress, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_progress")
}

@Composable
fun K53AppRoot(auth: FirebaseAuth?) {
    if (auth == null) {
        // No Firebase configuration in this build: run entirely offline with no sign-in entry point.
        MainAppContent(
            currentUserId = null,
            userDisplayName = "",
            userEmail = "",
            onOpenOptionalSignIn = {},
            onSignOut = {}
        )
        return
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var showOptionalSignIn by rememberSaveable { mutableStateOf(false) }

    val user = currentUser
    if (showOptionalSignIn && user == null) {
        BackHandler { showOptionalSignIn = false }
        AuthScreen(
            onAuthSuccess = { showOptionalSignIn = false },
            onContinueOffline = { showOptionalSignIn = false }
        )
    } else {
        key(user?.uid ?: "offline_guest") {
            MainAppContent(
                currentUserId = user?.uid,
                userDisplayName = user?.displayName ?: "",
                userEmail = user?.email ?: "",
                onOpenOptionalSignIn = { showOptionalSignIn = true },
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun MainAppContent(
    currentUserId: String?,
    userDisplayName: String,
    userEmail: String,
    onOpenOptionalSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    val repoKey = currentUserId ?: "offline_guest"
    val dashboardViewModel: DashboardViewModel = viewModel(
        key = "dashboard_$repoKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                DashboardViewModel(
                    repository = ProgressSyncRepository(
                        context = app,
                        useCloud = !currentUserId.isNullOrBlank()
                    ),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    val practiceViewModel: PracticeSessionViewModel = viewModel(
        key = "practice_$repoKey",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                PracticeSessionViewModel(
                    repository = ProgressSyncRepository(
                        context = app,
                        useCloud = !currentUserId.isNullOrBlank()
                    ),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val dashboardState by dashboardViewModel.dashboardState.collectAsStateWithLifecycle()
    val transientMessage by dashboardViewModel.transientMessage.collectAsStateWithLifecycle()
    val sessionState by practiceViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(transientMessage) {
        transientMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            dashboardViewModel.clearMessage()
        }
    }

    val resultSummary = sessionState.resultSummary
    if (resultSummary != null) {
        ScoreResultScreen(
            result = resultSummary,
            onRetake = {
                if (resultSummary.mode == PracticeMode.MOCK_EXAM_68) {
                    practiceViewModel.startMockExam(resultSummary.vehicleCode)
                } else {
                    val section = resultSummary.sectionFilter ?: com.perpcorp.k53pass.model.K53Section.RULES
                    practiceViewModel.startQuickQuiz(resultSummary.vehicleCode, section)
                }
            },
            onDone = { practiceViewModel.exitSession() }
        )
        return
    }

    if (sessionState.active) {
        PracticeSessionScreen(
            state = sessionState,
            onSelectAnswer = practiceViewModel::selectAnswer,
            onToggleFlag = practiceViewModel::toggleFlag,
            onNext = practiceViewModel::nextQuestion,
            onPrevious = practiceViewModel::previousQuestion,
            onJumpToQuestion = practiceViewModel::jumpToQuestion,
            onSubmit = practiceViewModel::submitSession,
            onExitSession = practiceViewModel::exitSession
        )
        return
    }

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    BackHandler(enabled = currentTab != MainTab.HOME) {
        currentTab = MainTab.HOME
    }

    val selectedCode = (dashboardState as? UiState.Success)?.data?.selectedCode ?: VehicleCode.CODE_2
    val masteryMap = (dashboardState as? UiState.Success)?.data?.masteryMap ?: emptyMap()
    val bookings = (dashboardState as? UiState.Success)?.data?.bookings ?: emptyList()
    val isSignedIn = !currentUserId.isNullOrBlank()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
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
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                        when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                dashboardState = dashboardState,
                                isSignedIn = isSignedIn,
                                userDisplayName = userDisplayName,
                                onSelectCode = dashboardViewModel::selectVehicleCode,
                                onStartMockExam = practiceViewModel::startMockExam,
                                onStartQuickQuiz = practiceViewModel::startQuickQuiz,
                                onOpenFlashcards = { currentTab = MainTab.SIGNS },
                                onOpenBooking = { currentTab = MainTab.BOOK },
                                onOpenCloudSync = {
                                    if (isSignedIn) {
                                        currentTab = MainTab.PROGRESS
                                    } else {
                                        onOpenOptionalSignIn()
                                    }
                                }
                            )

                            MainTab.TESTS -> TestsHubScreen(
                                selectedCode = selectedCode,
                                onSelectCode = dashboardViewModel::selectVehicleCode,
                                onStartMockExam = practiceViewModel::startMockExam,
                                onStartQuickQuiz = practiceViewModel::startQuickQuiz
                            )

                            MainTab.SIGNS -> FlashcardsScreen(
                                masteryMap = masteryMap,
                                onRecordReview = dashboardViewModel::recordSignReview
                            )

                            MainTab.BOOK -> BookingScreen(
                                selectedCode = selectedCode,
                                userDisplayName = userDisplayName,
                                bookings = bookings,
                                onCreateBooking = dashboardViewModel::createBooking,
                                onCancelBooking = dashboardViewModel::cancelBooking,
                                onDeleteBooking = dashboardViewModel::deleteBooking
                            )

                            MainTab.PROGRESS -> ProgressScreen(
                                dashboardState = dashboardState,
                                isSignedIn = isSignedIn,
                                userEmail = userEmail,
                                userDisplayName = userDisplayName,
                                onDeleteAttempt = dashboardViewModel::deleteTestAttempt,
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}
