package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PhoneActionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.CosmicSurfaceHighest
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.DeepOnAccent
import com.example.ui.theme.StarlightSecondary

const val ROUTE_HOME = "home"
const val ROUTE_PHONE = "phone_actions"
const val ROUTE_SETTINGS = "settings"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavDestinationItem(
        route = ROUTE_HOME,
        labelRes = R.string.nav_assistant,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_home"
    ),
    NavDestinationItem(
        route = ROUTE_PHONE,
        labelRes = R.string.nav_phone,
        selectedIcon = Icons.Filled.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        testTag = "nav_phone"
    ),
    NavDestinationItem(
        route = ROUTE_SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun ArjunApp(
    viewModel: ArjunViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var showMicRationaleDialog by remember { mutableStateOf(false) }
    var startVoiceAfterGrant by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            if (startVoiceAfterGrant) {
                startVoiceAfterGrant = false
                viewModel.startVoiceListening()
            } else {
                viewModel.notifyMessage("Microphone permission granted.")
            }
        } else {
            startVoiceAfterGrant = false
            viewModel.notifyMessage("Microphone permission denied. You can still type your questions.")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showMicRationaleDialog) {
        AlertDialog(
            onDismissRequest = {
                showMicRationaleDialog = false
                startVoiceAfterGrant = false
            },
            containerColor = CosmicSurfaceElevated,
            title = { Text(stringResource(R.string.mic_permission_title)) },
            text = { Text(stringResource(R.string.mic_permission_rationale)) },
            confirmButton = {
                Button(
                    onClick = {
                        showMicRationaleDialog = false
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraCyan,
                        contentColor = DeepOnAccent
                    ),
                    modifier = Modifier.testTag("mic_rationale_allow_button")
                ) {
                    Text("Allow Microphone")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showMicRationaleDialog = false
                        startVoiceAfterGrant = false
                    }
                ) {
                    Text("Not Now")
                }
            }
        )
    }

    fun requestMicAndListen(startListening: Boolean) {
        val currentlyGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        hasMicPermission = currentlyGranted
        if (currentlyGranted) {
            if (startListening) viewModel.startVoiceListening()
        } else {
            startVoiceAfterGrant = startListening
            showMicRationaleDialog = true
        }
    }

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = CosmicVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = CosmicSurface,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AuroraCyan,
                                    selectedTextColor = AuroraCyan,
                                    indicatorColor = CosmicSurfaceHighest,
                                    unselectedIconColor = StarlightSecondary,
                                    unselectedTextColor = StarlightSecondary
                                ),
                                modifier = Modifier.testTag(item.testTag)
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
                if (useNavRail) {
                    NavigationRail(containerColor = CosmicSurface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AuroraCyan,
                                    selectedTextColor = AuroraCyan,
                                    indicatorColor = CosmicSurfaceHighest,
                                    unselectedIconColor = StarlightSecondary,
                                    unselectedTextColor = StarlightSecondary
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onSendMessage = { viewModel.sendMessage(it, fromVoice = false) },
                            onVoiceTranscriptReady = { transcript, lang ->
                                viewModel.sendVoiceMessage(transcript, lang)
                            },
                            onStopSpeaking = { viewModel.stopSpeaking() },
                            onStopListening = { viewModel.stopVoiceListening() },
                            onCancelListening = { viewModel.cancelVoiceListening() },
                            onDismissVoiceError = { viewModel.dismissVoiceError() },
                            onDismissAiError = { viewModel.dismissAiError() },
                            onToggleSpeakMessage = { viewModel.toggleSpeakMessage(it) },
                            onExecuteSuggestedAction = { viewModel.executeSuggestedAction(it) },
                            onClearHistory = { viewModel.clearChatHistory() },
                            onToggleOfflinePreview = { viewModel.setForceOfflineMode(it) },
                            onOpenPhoneTab = { navigateToRoute(ROUTE_PHONE) },
                            onCopiedToast = { viewModel.notifyMessage("Copied to clipboard.") }
                        )
                    }

                    composable(ROUTE_PHONE) {
                        PhoneActionsScreen(
                            uiState = uiState,
                            onExecuteShortcut = { viewModel.executeShortcut(it) },
                            onAddNote = { title, detail, isRem, time ->
                                viewModel.addSavedNote(title, detail, isRem, time)
                            },
                            onToggleNote = { viewModel.toggleSavedNote(it) },
                            onDeleteNote = { viewModel.deleteSavedNote(it) },
                            onUpdateProfile = { name, city, note ->
                                viewModel.updateSavedPersonalInfo(name, city, note)
                            }
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            hasMicPermission = hasMicPermission,
                            onSelectLanguage = { viewModel.setPreferredLanguage(it) },
                            onToggleAutoSpeak = { viewModel.setAutoSpeakReplies(it) },
                            onChangeSpeechRate = { viewModel.setSpeechRate(it) },
                            onToggleForceOffline = { viewModel.setForceOfflineMode(it) },
                            onRequestMicPermission = { requestMicAndListen(startListening = false) },
                            onClearHistory = { viewModel.clearChatHistory() }
                        )
                    }
                }
            }
        }
    }
}
