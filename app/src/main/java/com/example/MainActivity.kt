package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.MutableSharedFlow
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RewardAdScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodels.MainViewModel

class MainActivity : ComponentActivity() {
    
    val intentFlow = MutableSharedFlow<Intent>(replay = 1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        intent?.let { intentFlow.tryEmit(it) }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UltraTimeApp(intentFlow)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intentFlow.tryEmit(intent)
    }
}

@Composable
fun UltraTimeApp(intentFlow: MutableSharedFlow<Intent>) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()

    LaunchedEffect(Unit) {
        intentFlow.collect { intent ->
            // Removed
        }
    }

    NavHost(navController = navController, startDestination = LoginRoute) {
        composable<LoginRoute> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                }
            )
        }

        composable<HomeRoute> {
            val wallet by viewModel.wallet.collectAsState()
            val selectedApps by viewModel.selectedApps.collectAsState()
            val context = androidx.compose.ui.platform.LocalContext.current

            HomeScreen(
                wallet = wallet,
                selectedApps = selectedApps,
                onAddAppClick = {
                    navController.navigate(AddAppRoute)
                },
                onWalletClick = {
                    navController.navigate(WalletRoute)
                },
                onSimulateRewardClick = { pkg, name ->
                    val intent = Intent(context, AdActivity::class.java).apply {
                        putExtra("reward_package", pkg)
                        putExtra("reward_app_name", name)
                    }
                    context.startActivity(intent)
                },
                onRemoveApp = { pkg, name ->
                    viewModel.toggleApp(pkg, name, false)
                }
            )
        }

        composable<AddAppRoute> {
            val selectedApps by viewModel.selectedApps.collectAsState()
            
            com.example.ui.screens.AddAppScreen(
                selectedApps = selectedApps,
                onToggleApp = { pkg, name, isSelected ->
                    viewModel.toggleApp(pkg, name, isSelected)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable<WalletRoute> {
            val wallet by viewModel.wallet.collectAsState()
            val history by viewModel.rewardHistory.collectAsState()
            
            WalletScreen(
                wallet = wallet,
                history = history,
                onBack = { navController.popBackStack() }
            )
        }

    }
}
