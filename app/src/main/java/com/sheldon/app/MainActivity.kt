package com.sheldon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.sheldon.app.ui.navigation.SheldonNavGraph
import com.sheldon.app.ui.theme.SheldonTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SheldonTheme {
                val navController = rememberNavController()
                SheldonNavGraph(navController = navController)
            }
        }
    }
}
