package com.example.ethioserve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.ethioserve.core.data.local.UserPreferences
import com.example.ethioserve.core.ui.theme.EthioServeTheme
import com.example.ethioserve.navigation.EthioServeNavHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val userDarkMode by userPreferences.isDarkMode.collectAsState(initial = null)
            val useDarkTheme = userDarkMode ?: isSystemInDarkTheme()

            EthioServeTheme(darkTheme = useDarkTheme) {
                val navController = rememberNavController()
                EthioServeNavHost(
                    navController = navController,
                    userPreferences = userPreferences
                )
            }
        }
    }
}
