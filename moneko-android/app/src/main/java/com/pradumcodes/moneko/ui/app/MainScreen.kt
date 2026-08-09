package com.pradumcodes.moneko.ui.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController

@Composable
fun MainScreen(
    onNavigateToAddTransaction: () -> Unit
) {
    val navController = rememberNavController()
    AppScaffold(
        navController = navController,
        onNavigateToAddTransaction = onNavigateToAddTransaction
    )
}
