package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PortfolioViewModel
import com.example.viewmodel.PortfolioViewModelFactory
import com.example.data.model.PortfolioEntity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Access the custom application instance DI Container
        val app = application as StressTestApplication
        val repository = app.container.repository

        setContent {
            MyApplicationTheme {
                val viewModel: PortfolioViewModel = viewModel(
                    factory = PortfolioViewModelFactory(application, repository)
                )

                // Observe major state flows
                val portfolioState by viewModel.portfolio.collectAsState()
                val portfolio = portfolioState ?: PortfolioEntity()
                val latestIndicator by viewModel.latestIndicator.collectAsState()
                val isEnglish by viewModel.isEnglish.collectAsState()
                val isLoading by viewModel.isLoading.collectAsState()
                val errorMsg by viewModel.errorMsg.collectAsState()
                val showOnboarding by viewModel.showOnboarding.collectAsState()

                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    if (showOnboarding) {
                        OnboardingScreen(
                            isEnglish = isEnglish,
                            onDismissOnboarding = { viewModel.dismissOnboarding() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("home") {
                                HomeScreen(
                                    portfolio = portfolio,
                                    latestIndicator = latestIndicator,
                                    isEnglish = isEnglish,
                                    isLoading = isLoading,
                                    errorMsg = errorMsg,
                                    onToggleLanguage = { viewModel.toggleLanguage() },
                                    onRefreshRates = { viewModel.refreshMarketRates() },
                                    onNavigateToPortfolioInput = { navController.navigate("portfolio_input") },
                                    onNavigateToScenarioSelection = { navController.navigate("scenario_selection") },
                                    onNavigateToHistoricalPlayback = { navController.navigate("historical_playback") },
                                    onUpdateManualRates = { ihsg, idr, biRate ->
                                        viewModel.updateManualRates(ihsg, idr, biRate)
                                    },
                                    onShowOnboarding = { viewModel.showOnboardingGuide() },
                                    onClearError = { viewModel.clearError() }
                                )
                            }

                            composable("portfolio_input") {
                                PortfolioInputScreen(
                                    portfolio = portfolio,
                                    isEnglish = isEnglish,
                                    onSavePortfolio = { eq, bo, fx, ca, eqB, boB, fxB, initVal ->
                                        viewModel.updatePortfolio(eq, bo, fx, ca, eqB, boB, fxB, initVal)
                                        navController.popBackStack()
                                    },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable("scenario_selection") {
                                val currentSelected by viewModel.selectedScenario.collectAsState()
                                val customScenario by viewModel.customScenarioState.collectAsState()

                                ScenarioSelectionScreen(
                                    currentSelected = currentSelected,
                                    customScenario = customScenario,
                                    isEnglish = isEnglish,
                                    onSelectScenario = { viewModel.selectScenario(it) },
                                    onUpdateCustomScenario = { ihsg, idr, biBps ->
                                        viewModel.updateCustomScenario(ihsg, idr, biBps)
                                    },
                                    onNavigateToResults = { navController.navigate("results") },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable("results") {
                                val currentSelected by viewModel.selectedScenario.collectAsState()

                                ResultsScreen(
                                    portfolio = portfolio,
                                    scenario = currentSelected,
                                    isEnglish = isEnglish,
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable("historical_playback") {
                                HistoricalPlaybackScreen(
                                    portfolio = portfolio,
                                    isEnglish = isEnglish,
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
