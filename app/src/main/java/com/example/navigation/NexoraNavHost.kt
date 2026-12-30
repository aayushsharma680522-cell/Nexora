package com.example.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.ToolType
import com.example.presentation.NexoraAppViewModel
import com.example.presentation.ai.AiAssistantScreen
import com.example.presentation.auth.AuthScreen
import com.example.presentation.discover.DiscoverScreen
import com.example.presentation.home.HomeScreen
import com.example.presentation.notifications.NotificationsScreen
import com.example.presentation.onboarding.OnboardingScreen
import com.example.presentation.profile.ProfileScreen
import com.example.presentation.profile.SettingsScreen
import com.example.presentation.splash.SplashScreen
import com.example.presentation.tools.AgeCalculatorScreen
import com.example.presentation.tools.CalculatorScreen
import com.example.presentation.tools.NotesScreen
import com.example.presentation.tools.PasswordGeneratorScreen
import com.example.presentation.tools.PercentageCalculatorScreen
import com.example.presentation.tools.QrGeneratorScreen
import com.example.presentation.tools.QrScannerScreen
import com.example.presentation.tools.ScientificCalculatorScreen
import com.example.presentation.tools.SpeechToTextScreen
import com.example.presentation.tools.StopwatchScreen
import com.example.presentation.tools.TextToSpeechScreen
import com.example.presentation.tools.TimerScreen
import com.example.presentation.tools.TodoListScreen
import com.example.presentation.tools.ToolsHubScreen
import com.example.presentation.tools.UnitConverterScreen
import com.example.presentation.tools.WordCounterScreen
import com.example.ui.components.NexoraBackdrop
import com.example.ui.components.NexoraCreatorHeader
import com.example.ui.components.OfflineBanner
import com.example.ui.theme.ElectricCyan

@Composable
fun NexoraNavHost(viewModel: NexoraAppViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val currentRoute = currentDest?.route

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val recentTools by viewModel.recentTools.collectAsStateWithLifecycle()
    val chatSessions by viewModel.chatSessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val pendingAiPrompt by viewModel.pendingAiPrompt.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()

    val displayName = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: settings.localDisplayName
    val email = currentUser?.email
    val photoUrl = currentUser?.photoUrl?.toString()
    val isSignedIn = currentUser != null

    val bottomTabRoutes = BottomNavTab.entries.map { it.route }.toSet()
    val showMainChrome = currentRoute in bottomTabRoutes

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openTool(tool: ToolType) {
        viewModel.recordToolUsed(tool)
        navController.navigate(tool.route)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && showMainChrome

        NexoraBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showMainChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 8.dp
                        ) {
                            BottomNavTab.entries.forEach { tab ->
                                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = ElectricCyan.copy(alpha = 0.16f)
                                    ),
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
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            BottomNavTab.entries.forEach { tab ->
                                val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (showMainChrome || currentRoute?.startsWith("tool/") == true ||
                            currentRoute == NexoraRoutes.NOTIFICATIONS || currentRoute == NexoraRoutes.SETTINGS
                        ) {
                            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                                NexoraCreatorHeader()
                                OfflineBanner(isOnline = isOnline)
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = NexoraRoutes.SPLASH,
                            enterTransition = {
                                fadeIn(tween(220)) + slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Start,
                                    tween(220)
                                )
                            },
                            exitTransition = { fadeOut(tween(180)) },
                            popEnterTransition = { fadeIn(tween(200)) },
                            popExitTransition = {
                                fadeOut(tween(180)) + slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.End,
                                    tween(200)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (!showMainChrome &&
                                        currentRoute != NexoraRoutes.SPLASH &&
                                        currentRoute != NexoraRoutes.ONBOARDING &&
                                        currentRoute != NexoraRoutes.AUTH
                                    ) {
                                        Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            composable(NexoraRoutes.SPLASH) {
                                SplashScreen(
                                    onFinished = {
                                        val target = when {
                                            !settings.onboardingCompleted -> NexoraRoutes.ONBOARDING
                                            isSignedIn || settings.guestMode -> NexoraRoutes.HOME
                                            else -> NexoraRoutes.AUTH
                                        }
                                        navController.navigate(target) {
                                            popUpTo(NexoraRoutes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(NexoraRoutes.ONBOARDING) {
                                OnboardingScreen(
                                    onFinish = {
                                        viewModel.completeOnboarding()
                                        navController.navigate(NexoraRoutes.AUTH) {
                                            popUpTo(NexoraRoutes.ONBOARDING) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(NexoraRoutes.AUTH) {
                                AuthScreen(
                                    onGoogleSuccess = {
                                        viewModel.exitGuestMode()
                                        viewModel.syncProfileIfSignedIn()
                                        navController.navigate(NexoraRoutes.HOME) {
                                            popUpTo(NexoraRoutes.AUTH) { inclusive = true }
                                        }
                                    },
                                    onContinueGuest = {
                                        viewModel.enterGuestMode()
                                        navController.navigate(NexoraRoutes.HOME) {
                                            popUpTo(NexoraRoutes.AUTH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(NexoraRoutes.HOME) {
                                HomeScreen(
                                    displayName = displayName,
                                    photoUrl = photoUrl,
                                    isOnline = isOnline,
                                    isSignedIn = isSignedIn,
                                    notes = notes,
                                    tasks = tasks,
                                    notifications = notifications,
                                    unreadCount = unreadCount,
                                    recentToolEntities = recentTools,
                                    onOpenTool = ::openTool,
                                    onOpenAi = { navigateToTab(NexoraRoutes.AI) },
                                    onOpenToolsHub = { navigateToTab(NexoraRoutes.TOOLS) },
                                    onOpenDiscover = { navigateToTab(NexoraRoutes.DISCOVER) },
                                    onOpenNotifications = { navController.navigate(NexoraRoutes.NOTIFICATIONS) },
                                    onOpenProfile = { navigateToTab(NexoraRoutes.PROFILE) },
                                    onRefresh = { if (isSignedIn) viewModel.syncProfileIfSignedIn() }
                                )
                            }

                            composable(NexoraRoutes.DISCOVER) {
                                DiscoverScreen(
                                    onAskGemini = { prompt ->
                                        viewModel.queueAiPrompt(prompt)
                                        navigateToTab(NexoraRoutes.AI)
                                    }
                                )
                            }

                            composable(NexoraRoutes.AI) {
                                AiAssistantScreen(
                                    sessions = chatSessions,
                                    activeSessionId = activeSessionId,
                                    messages = activeMessages,
                                    aiState = aiState,
                                    isOnline = isOnline,
                                    pendingPrompt = pendingAiPrompt,
                                    onConsumePendingPrompt = viewModel::consumePendingAiPrompt,
                                    onSendMessage = viewModel::sendAiMessage,
                                    onNewChat = viewModel::startNewChat,
                                    onSelectSession = viewModel::selectChatSession,
                                    onDeleteSession = viewModel::deleteChatSession,
                                    onClearConversation = viewModel::clearActiveConversation,
                                    onDismissError = viewModel::dismissAiError
                                )
                            }

                            composable(NexoraRoutes.TOOLS) {
                                ToolsHubScreen(onOpenTool = ::openTool)
                            }

                            composable(NexoraRoutes.PROFILE) {
                                ProfileScreen(
                                    displayName = displayName,
                                    email = email,
                                    photoUrl = photoUrl,
                                    isSignedIn = isSignedIn,
                                    settings = settings,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onSetTheme = viewModel::setTheme,
                                    onSetLanguage = viewModel::setLanguage,
                                    onOpenSettings = { navController.navigate(NexoraRoutes.SETTINGS) },
                                    onSignedOut = {
                                        viewModel.exitGuestMode()
                                        navController.navigate(NexoraRoutes.AUTH) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    onGoogleSignedIn = {
                                        viewModel.exitGuestMode()
                                        viewModel.syncProfileIfSignedIn()
                                    }
                                )
                            }

                            composable(NexoraRoutes.SETTINGS) {
                                SettingsScreen(
                                    settings = settings,
                                    isSignedIn = isSignedIn,
                                    isSyncing = isSyncing,
                                    syncMessage = syncMessage,
                                    onSetTheme = viewModel::setTheme,
                                    onSetSound = viewModel::setSoundEnabled,
                                    onSetHaptics = viewModel::setHapticsEnabled,
                                    onSetFontScale = viewModel::setFontScale,
                                    onBackup = viewModel::backupToCloud,
                                    onRestore = viewModel::restoreFromCloud,
                                    onClearSyncMessage = viewModel::clearSyncMessage,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NexoraRoutes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    notifications = notifications,
                                    onMarkRead = viewModel::markNotificationRead,
                                    onMarkAllRead = viewModel::markAllNotificationsRead,
                                    onDelete = viewModel::deleteNotification,
                                    onClearAll = viewModel::clearAllNotifications,
                                    onCreateReminder = { title, body, push ->
                                        viewModel.addNotification(title, body, "REMINDER", push)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            // ---- All 15 Smart Tools ----
                            composable(ToolType.CALCULATOR.route) {
                                CalculatorScreen(
                                    soundEnabled = settings.soundEnabled,
                                    hapticsEnabled = settings.hapticsEnabled,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ToolType.SCIENTIFIC_CALC.route) {
                                ScientificCalculatorScreen(
                                    soundEnabled = settings.soundEnabled,
                                    hapticsEnabled = settings.hapticsEnabled,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ToolType.QR_GENERATOR.route) {
                                QrGeneratorScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.QR_SCANNER.route) {
                                QrScannerScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.NOTES.route) {
                                NotesScreen(
                                    notes = notes,
                                    onSaveNote = viewModel::saveNote,
                                    onTogglePin = viewModel::toggleNotePin,
                                    onDeleteNote = viewModel::deleteNote,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ToolType.TODO.route) {
                                TodoListScreen(
                                    tasks = tasks,
                                    onSaveTask = viewModel::saveTask,
                                    onToggleCompleted = viewModel::toggleTaskCompleted,
                                    onDeleteTask = viewModel::deleteTask,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ToolType.STOPWATCH.route) {
                                StopwatchScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.TIMER.route) {
                                TimerScreen(
                                    soundEnabled = settings.soundEnabled,
                                    hapticsEnabled = settings.hapticsEnabled,
                                    onTimerComplete = { title, msg ->
                                        viewModel.addNotification(title, msg, "REMINDER", pushSystem = true)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ToolType.UNIT_CONVERTER.route) {
                                UnitConverterScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.PASSWORD_GEN.route) {
                                PasswordGeneratorScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.TEXT_TO_SPEECH.route) {
                                TextToSpeechScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.SPEECH_TO_TEXT.route) {
                                SpeechToTextScreen(
                                    onSaveToNote = { text ->
                                        viewModel.saveNote(
                                            id = null,
                                            title = "Voice Note",
                                            content = text,
                                            category = "Personal",
                                            pinned = false,
                                            colorIndex = 4
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ToolType.WORD_COUNTER.route) {
                                WordCounterScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.AGE_CALCULATOR.route) {
                                AgeCalculatorScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ToolType.PERCENTAGE_CALC.route) {
                                PercentageCalculatorScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}
