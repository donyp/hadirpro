package com.hadirpro.app.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hadirpro.app.R
import com.hadirpro.app.core.notification.ReminderScheduler
import com.hadirpro.app.feature.approval.presentation.ApprovalRoute
import com.hadirpro.app.feature.attendance.presentation.CameraLivenessScreen
import com.hadirpro.app.feature.attendance.presentation.HomeRoute
import com.hadirpro.app.feature.auth.domain.AuthRepository
import com.hadirpro.app.feature.auth.domain.UserRole
import com.hadirpro.app.feature.auth.domain.UserSession
import com.hadirpro.app.feature.auth.presentation.LoginRoute
import com.hadirpro.app.feature.auth.presentation.SplashLoadingScreen
import com.hadirpro.app.feature.profile.presentation.ProfileScreen
import com.hadirpro.app.feature.request.presentation.RequestRoute
import com.hadirpro.app.feature.schedule.presentation.ScheduleRoute
import com.hadirpro.app.feature.visit.presentation.FieldVisitRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object HomeDestination

@Serializable
data object ScheduleDestination

@Serializable
data object RequestDestination

@Serializable
data object ApprovalDestination

@Serializable
data object ProfileDestination

@Serializable
data class CameraLivenessDestination(
    val latitude: Double,
    val longitude: Double
)

@Serializable
data object FieldVisitDestination

private data class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val icon: ImageVector
)

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val session: StateFlow<UserSession?> = authRepository.observeSession()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun toggleManagerRole(enabled: Boolean) {
        viewModelScope.launch {
            authRepository.switchRoleForPreview(
                if (enabled) UserRole.MANAGER else UserRole.EMPLOYEE
            )
        }
    }

    fun toggleDailyReminder(enabled: Boolean) {
        reminderScheduler.setDailyReminderEnabled(enabled)
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

@Composable
fun HadirProAppShell(
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    sessionViewModel: SessionViewModel = hiltViewModel()
) {
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }

    AnimatedContent(
        targetState = Triple(showSplash, session == null, session),
        transitionSpec = {
            fadeIn(animationSpec = tween(380, easing = FastOutSlowInEasing)) togetherWith
                fadeOut(animationSpec = tween(320, easing = FastOutSlowInEasing))
        },
        label = "appEntryTransition"
    ) { (splashing, isLoggedOut, currentSession) ->
        when {
            splashing -> {
                SplashLoadingScreen(onFinished = { showSplash = false })
            }
            isLoggedOut -> {
                LoginRoute()
            }
            else -> {
                HadirProMainContent(
                    session = currentSession,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    sessionViewModel = sessionViewModel
                )
            }
        }
    }
}

@Composable
private fun HadirProMainContent(
    session: UserSession?,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    sessionViewModel: SessionViewModel
) {

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var capturedPhotoPath by remember { mutableStateOf<String?>(null) }

    val isManager = session?.role == UserRole.MANAGER
    val destinations = remember(isManager) {
        buildList {
            add(TopLevelDestination(HomeDestination, R.string.nav_home, Icons.Outlined.Home))
            add(TopLevelDestination(ScheduleDestination, R.string.nav_schedule, Icons.Outlined.CalendarMonth))
            add(TopLevelDestination(RequestDestination, R.string.nav_request, Icons.Outlined.Description))
            if (isManager) {
                add(TopLevelDestination(ApprovalDestination, R.string.nav_approval, Icons.AutoMirrored.Outlined.FactCheck))
            }
            add(TopLevelDestination(ProfileDestination, R.string.nav_profile, Icons.Outlined.Person))
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val hideBottomBar = currentDestination?.hasRoute(CameraLivenessDestination::class) == true ||
        currentDestination?.hasRoute(FieldVisitDestination::class) == true

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!hideBottomBar) {
                NavigationBar {
                    destinations.forEach { item ->
                        val selected = currentDestination?.hasRoute(item.route::class) == true
                        val label = stringResource(item.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = item.icon, contentDescription = label) },
                            label = { Text(text = label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeDestination,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(animationSpec = tween(250, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(250, easing = FastOutSlowInEasing))
            }
        ) {
            composable<HomeDestination> {
                HomeRoute(
                    snackbarHostState = snackbarHostState,
                    onOpenCamera = { lat, lng ->
                        navController.navigate(CameraLivenessDestination(lat, lng))
                    },
                    onOpenFieldVisit = {
                        navController.navigate(FieldVisitDestination)
                    },
                    capturedPhotoPath = capturedPhotoPath,
                    onCapturedPhotoConsumed = { capturedPhotoPath = null }
                )
            }
            composable<FieldVisitDestination> {
                FieldVisitRoute(
                    onBack = { navController.popBackStack() }
                )
            }
            composable<CameraLivenessDestination> { backStackEntry ->
                val route = backStackEntry.toRoute<CameraLivenessDestination>()
                CameraLivenessScreen(
                    latitude = route.latitude,
                    longitude = route.longitude,
                    onCaptured = { path ->
                        capturedPhotoPath = path
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable<ScheduleDestination> {
                ScheduleRoute()
            }
            composable<RequestDestination> {
                RequestRoute()
            }
            composable<ApprovalDestination> {
                ApprovalRoute()
            }
            composable<ProfileDestination> {
                ProfileScreen(
                    session = session,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme,
                    onToggleReminder = sessionViewModel::toggleDailyReminder,
                    onToggleManagerRole = sessionViewModel::toggleManagerRole,
                    onLogout = sessionViewModel::logout
                )
            }
        }
    }
}
