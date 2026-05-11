package com.example.focusquest.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusquest.ui.screens.auth.LoginScreen
import com.example.focusquest.ui.screens.auth.RegisterScreen
import com.example.focusquest.ui.screens.profile.CreateProfileScreen
import com.example.focusquest.ui.screens.profile.PickHobbyScreen
import com.example.focusquest.ui.screens.camera.CameraScreen
import com.example.focusquest.ui.screens.game.GameScreen
import com.example.focusquest.ui.screens.game.GameResultScreen
import com.example.focusquest.ui.screens.dashboard.DashboardScreen
import com.example.focusquest.ui.screens.settings.SettingsScreen
import com.example.focusquest.ui.screens.splash.SplashScreen
import com.example.focusquest.ui.viewmodels.AuthViewModel
import com.example.focusquest.ui.viewmodels.SettingsViewModel

enum class Screen {
    SPLASH,
    LOGIN,
    REGISTER,
    CREATE_PROFILE,
    PICK_HOBBY,
    CAMERA,
    GAME,
    RESULT,
    DASHBOARD,
    SETTINGS
}

@Composable
fun FocusQuestApp() {
    val authViewModel: AuthViewModel         = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()

    var currentScreen by remember { mutableStateOf(Screen.SPLASH) }

    var userId        by remember { mutableStateOf("") }
    var userName      by remember { mutableStateOf("") }
    var userHobby     by remember { mutableStateOf("Soccer") }
    var userGrade     by remember { mutableIntStateOf(0) }
    var gameScore     by remember { mutableIntStateOf(0) }
    var gameTotal     by remember { mutableIntStateOf(0) }
    var totalXp       by remember { mutableIntStateOf(0) }
    var extractedText by remember { mutableStateOf("") }

    /**
     * Try to load the user's data from Room, falling back to Firestore.
     * If data is found → go to Dashboard.
     * If nothing found anywhere → go to Create Profile.
     */
    fun restoreSession(uid: String) {
        // loadUserData in SettingsViewModel already:
        //   1. Checks Room first
        //   2. Falls back to Firestore if Room is empty
        //   3. Restores sessions from Firestore into Room
        //   4. Only calls onResult if a profile was found
        settingsViewModel.loadUserData(uid) { name, hobby, grade, xp ->
            userName      = name
            userHobby     = hobby
            userGrade     = grade
            totalXp       = xp
            currentScreen = Screen.DASHBOARD
        }

        // Separately check if profile exists anywhere (Room or Firestore).
        // If not found after loadUserData runs, go to Create Profile.
        // loadProfile in SettingsViewModel also checks Firestore as fallback.
        settingsViewModel.loadProfile(uid) { profile ->
            if (profile == null) {
                // No profile in Room or Firestore — brand new user on this device
                currentScreen = Screen.CREATE_PROFILE
            }
            // If profile != null, loadUserData callback already handled navigation
        }
    }

    when (currentScreen) {

        Screen.SPLASH -> {
            SplashScreen(
                onFinished = {
                    if (authViewModel.isLoggedIn) {
                        userId = authViewModel.userId
                        restoreSession(userId)
                    } else {
                        currentScreen = Screen.LOGIN
                    }
                }
            )
        }

        Screen.LOGIN -> {
            LoginScreen(
                authViewModel  = authViewModel,
                onLoginSuccess = {
                    userId = authViewModel.userId
                    restoreSession(userId)
                },
                onGoToRegister = { currentScreen = Screen.REGISTER }
            )
        }

        Screen.REGISTER -> {
            RegisterScreen(
                authViewModel     = authViewModel,
                onRegisterSuccess = { currentScreen = Screen.CREATE_PROFILE },
                onGoToLogin       = { currentScreen = Screen.LOGIN }
            )
        }

        Screen.CREATE_PROFILE -> {
            CreateProfileScreen(
                userId           = authViewModel.userId,
                onProfileCreated = { name, hobby ->
                    userId        = authViewModel.userId
                    userName      = name
                    userHobby     = hobby
                    currentScreen = Screen.PICK_HOBBY
                }
            )
        }

        Screen.PICK_HOBBY -> {
            PickHobbyScreen(
                onHobbySelected = { hobby ->
                    userHobby = hobby
                    settingsViewModel.updateProfile(userId, userName, hobby, userGrade)
                    currentScreen = Screen.CAMERA
                }
            )
        }

        Screen.CAMERA -> {
            CameraScreen(
                onTextExtracted = { text ->
                    extractedText = text
                    currentScreen = Screen.GAME
                }
            )
        }

        Screen.GAME -> {
            GameScreen(
                extractedText  = extractedText,
                hobby          = userHobby,
                onGameFinished = { score, total ->
                    gameScore     = score
                    gameTotal     = total
                    totalXp      += score * 50
                    currentScreen = Screen.RESULT
                }
            )
        }

        Screen.RESULT -> {
            GameResultScreen(
                score           = gameScore,
                total           = gameTotal,
                totalXp         = totalXp,
                hobby           = userHobby,
                userId          = userId,
                onPlayAgain     = { currentScreen = Screen.CAMERA },
                onViewDashboard = { currentScreen = Screen.DASHBOARD }
            )
        }

        Screen.DASHBOARD -> {
            DashboardScreen(
                userName    = userName,
                totalXp     = totalXp,
                hobby       = userHobby,
                onPlayAgain = { currentScreen = Screen.CAMERA },
                onSettings  = { currentScreen = Screen.SETTINGS }
            )
        }

        Screen.SETTINGS -> {
            SettingsScreen(
                userId           = userId,
                currentName      = userName,
                currentHobby     = userHobby,
                currentGrade     = userGrade,
                onBack           = { currentScreen = Screen.DASHBOARD },
                onPickHobby      = { currentScreen = Screen.PICK_HOBBY },
                onLogout         = {
                    userId    = ""
                    userName  = ""
                    userHobby = "Soccer"
                    userGrade = 0
                    totalXp   = 0
                    currentScreen = Screen.LOGIN
                },
                onAccountDeleted = {
                    userId    = ""
                    userName  = ""
                    userHobby = "Soccer"
                    userGrade = 0
                    totalXp   = 0
                    currentScreen = Screen.LOGIN
                },
                onProfileSaved   = { name, grade ->
                    userName  = name
                    userGrade = grade
                }
            )
        }
    }
}