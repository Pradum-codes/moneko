package com.pradumcodes.moneko

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.lifecycleScope
import com.pradumcodes.moneko.data.repository.category.CategoryRepository
import com.pradumcodes.moneko.navigation.RootNavHost
import com.pradumcodes.moneko.ui.theme.MonekoTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var categoryRepository: CategoryRepository

    @RequiresApi(Build.VERSION_CODES.O)
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                categoryRepository.seedDefaultCategories()
            }
        }

        enableEdgeToEdge()

        setContent {
            MonekoTheme {
                val navController = rememberNavController()
                RootNavHost(
                    navController = navController
                )
            }
        }
    }
}