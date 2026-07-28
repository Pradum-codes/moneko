package com.pradumcodes.moneko.ui.app

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController

@RequiresApi(Build.VERSION_CODES.O)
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
