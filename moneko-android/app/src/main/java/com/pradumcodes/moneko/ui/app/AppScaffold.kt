package com.pradumcodes.moneko.ui.app

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavHostController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.pradumcodes.moneko.navigation.Home
import com.pradumcodes.moneko.navigation.Loan
import com.pradumcodes.moneko.navigation.MonekoNavHost
import com.pradumcodes.moneko.navigation.Report
import com.pradumcodes.moneko.navigation.Transaction

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppScaffold(
    navController: NavHostController
) {

    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val showBottomBar =
        destination?.hasRoute<Home>() == true ||
                destination?.hasRoute<Transaction>() == true ||
                destination?.hasRoute<Loan>() == true ||
                destination?.hasRoute<Report>() == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it }
                ) {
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
            }
        }

    ) { innerPadding ->
        MonekoNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}