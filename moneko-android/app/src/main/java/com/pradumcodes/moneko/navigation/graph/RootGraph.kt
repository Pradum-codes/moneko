package com.pradumcodes.moneko.navigation.graph

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.pradumcodes.moneko.navigation.AddTransaction
import com.pradumcodes.moneko.navigation.Home
import com.pradumcodes.moneko.navigation.Loan
import com.pradumcodes.moneko.navigation.Report
import com.pradumcodes.moneko.navigation.Transaction
import com.pradumcodes.moneko.screens.home.HomeScreen
import com.pradumcodes.moneko.screens.home.HomeScreenEvent
import com.pradumcodes.moneko.screens.loan.LoanScreen
import com.pradumcodes.moneko.screens.report.ReportsScreen
import com.pradumcodes.moneko.screens.transaction.add.AddTransactionScreen
import com.pradumcodes.moneko.screens.transaction.view.TransactionScreen

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.mainGraph(
    navController: NavHostController
) {

    composable<Home> {

        HomeScreen(
            onAddTransactionEvent = { event ->

                when (event) {

                    HomeScreenEvent.TransactionClicked ->
                        navController.navigate(AddTransaction)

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

    composable<AddTransaction> {

        AddTransactionScreen {
            navController.popBackStack()
        }
    }
}