package com.pradumcodes.moneko.ui.app

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavHostController
import com.pradumcodes.moneko.navigation.MainNavHost

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppScaffold(
    navController: NavHostController,
    onNavigateToAddTransaction: () -> Unit
) {

    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            BottomBar(
                currentDestination = destination,
                onDestinationSelected = {
                    navController.navigate(it) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                    }
                }
            )
        }

    ) { innerPadding ->
        MainNavHost(
            navController = navController,
            onNavigateToAddTransaction = onNavigateToAddTransaction,
            modifier = Modifier.padding(innerPadding)
        )
    }
}