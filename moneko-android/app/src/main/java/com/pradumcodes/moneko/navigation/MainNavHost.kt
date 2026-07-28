package com.pradumcodes.moneko.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pradumcodes.moneko.screens.home.HomeScreen
import com.pradumcodes.moneko.screens.home.HomeScreenEvent
import com.pradumcodes.moneko.screens.loan.LoanScreen
import com.pradumcodes.moneko.screens.report.ReportsScreen
import com.pradumcodes.moneko.screens.transaction.view.TransactionScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainNavHost(
    navController: NavHostController,
    onNavigateToAddTransaction: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier,
        enterTransition = { fadeIn(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) },
        popEnterTransition = { fadeIn(animationSpec = tween(300)) },
        popExitTransition = { fadeOut(animationSpec = tween(300)) }
    ) {

        composable<Home> {
            HomeScreen(
                onAddTransactionEvent = { event ->
                    when (event) {
                        HomeScreenEvent.TransactionClicked -> onNavigateToAddTransaction()
                    }
                }
            )
        }


        composable<Transaction> {
            TransactionScreen()
        }

        composable<Loan> {
            LoanScreen()
        }

        composable<Report> {
            ReportsScreen()
        }
    }
}