package com.pradumcodes.moneko.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pradumcodes.moneko.screens.transaction.add.AddTransactionScreen
import com.pradumcodes.moneko.ui.app.MainScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RootNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Main,
        modifier = modifier
    ) {
        composable<Main>(
            enterTransition = { fadeIn(animationSpec = tween(500)) },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None }
        ) {
            MainScreen(
                onNavigateToAddTransaction = {
                    navController.navigate(AddTransaction)
                }
            )
        }
        composable<AddTransaction>(
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(600)
                )
            },
            exitTransition = {
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(600)
                )
            },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(600)
                )
            }
        ) {
            AddTransactionScreen {
                navController.popBackStack()
            }
        }
    }
}
