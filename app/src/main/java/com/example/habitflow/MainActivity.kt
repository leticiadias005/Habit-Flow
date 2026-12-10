package com.example.habitflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.habitflow.navigation.HabitFlowApp
import com.example.habitflow.ui.theme.HabitFlowTheme

/** Única Activity do app: toda a navegação acontece dentro do Compose (Navigation 3). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitFlowTheme {
                HabitFlowApp()
            }
        }
    }
}
