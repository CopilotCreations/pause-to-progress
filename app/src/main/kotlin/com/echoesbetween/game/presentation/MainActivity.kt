package com.echoesbetween.game.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.echoesbetween.game.EchoesApplication
import com.echoesbetween.game.ads.AdManager
import com.echoesbetween.game.presentation.ui.screens.*
import com.echoesbetween.game.presentation.ui.theme.EchoesBetweenTheme
import com.echoesbetween.game.presentation.viewmodel.GameViewModel
import com.echoesbetween.game.presentation.viewmodel.NavigationEvent
import kotlinx.coroutines.flow.collectLatest

/**
 * Main activity for the Echoes Between Notifications game.
 */
class MainActivity : ComponentActivity() {
    
    private lateinit var adManager: AdManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val app = application as EchoesApplication
        adManager = app.adManager
        
        setContent {
            EchoesBetweenTheme {
                val viewModel: GameViewModel = viewModel(
                    factory = GameViewModel.Factory(
                        repository = app.repository,
                        roomMutationUseCase = app.roomMutationUseCase,
                        lifecycleObserver = app.lifecycleObserver,
                        accessibilityManager = app.accessibilityManager
                    )
                )
                
                EchoesGameApp(
                    viewModel = viewModel,
                    adManager = adManager,
                    activity = this
                )
            }
        }
    }
}

/**
 * Main composable for the game app.
 */
@Composable
fun EchoesGameApp(
    viewModel: GameViewModel,
    adManager: AdManager,
    activity: ComponentActivity
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    
    // Handle navigation events
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateToGame -> {
                    navController.navigate("game") {
                        popUpTo("menu") { inclusive = false }
                    }
                }
                is NavigationEvent.NavigateToMenu -> {
                    navController.navigate("menu") {
                        popUpTo("menu") { inclusive = true }
                    }
                }
                is NavigationEvent.NavigateToSettings -> {
                    navController.navigate("settings")
                }
                is NavigationEvent.ShowLevelComplete -> {
                    // Show ad on level complete
                    adManager.showInterstitialAd(activity) {
                        navController.navigate("level_complete") {
                            popUpTo("game") { inclusive = true }
                        }
                    }
                }
            }
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = "menu",
        modifier = Modifier.fillMaxSize()
    ) {
        composable("menu") {
            MainMenuScreen(
                hasSavedGame = uiState.hasSavedGame,
                onStartNewGame = { 
                    viewModel.buttonHaptic()
                    viewModel.startNewGame() 
                },
                onContinueGame = { 
                    viewModel.buttonHaptic()
                    viewModel.continueGame() 
                },
                onSettings = { 
                    viewModel.buttonHaptic()
                    navController.navigate("settings") 
                },
                onAbout = { 
                    viewModel.buttonHaptic()
                    navController.navigate("about") 
                }
            )
        }
        
        composable("game") {
            GameScreen(
                uiState = uiState,
                reduceMotion = settings.reduceMotion,
                onObjectTapped = { objectId ->
                    viewModel.onObjectTapped(objectId)
                },
                onRevealChanges = {
                    viewModel.buttonHaptic()
                    viewModel.revealChanges()
                },
                onNextLevel = {
                    viewModel.buttonHaptic()
                    viewModel.nextLevel()
                },
                onReturnToMenu = {
                    viewModel.buttonHaptic()
                    viewModel.returnToMenu()
                }
            )
        }
        
        composable("level_complete") {
            LevelCompleteScreen(
                level = uiState.currentLevel,
                levelScore = uiState.levelScore,
                totalScore = uiState.totalScore,
                attempts = uiState.attempts,
                changeDescriptions = uiState.changeDescriptions,
                reduceMotion = settings.reduceMotion,
                onNextLevel = {
                    viewModel.buttonHaptic()
                    viewModel.nextLevel()
                    navController.navigate("game") {
                        popUpTo("menu") { inclusive = false }
                    }
                },
                onReturnToMenu = {
                    viewModel.buttonHaptic()
                    viewModel.returnToMenu()
                }
            )
        }
        
        composable("settings") {
            SettingsScreen(
                settings = settings,
                onReduceMotionChanged = { viewModel.setReduceMotion(it) },
                onHapticFeedbackChanged = { viewModel.setHapticFeedback(it) },
                onSoundEnabledChanged = { viewModel.setSoundEnabled(it) },
                onBack = { 
                    viewModel.buttonHaptic()
                    navController.popBackStack() 
                }
            )
        }
        
        composable("about") {
            AboutScreen(
                onBack = { 
                    viewModel.buttonHaptic()
                    navController.popBackStack() 
                },
                onPrivacyPolicy = {
                    viewModel.buttonHaptic()
                    // Could open a WebView or external browser
                }
            )
        }
    }
}
