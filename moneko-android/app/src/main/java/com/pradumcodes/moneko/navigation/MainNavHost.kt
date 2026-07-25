package com.pradumcodes.moneko.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pradumcodes.moneko.screens.home.HomeScreen
import com.pradumcodes.moneko.screens.loan.LoanScreen
import com.pradumcodes.moneko.screens.report.ReportsScreen
import com.pradumcodes.moneko.screens.transaction.view.TransactionScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Home,
        modifier = modifier
    ) {

        composable<Home> {
            HomeScreen(
                onAddTransactionEvent = {
                    navController.navigate(AddTransaction)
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