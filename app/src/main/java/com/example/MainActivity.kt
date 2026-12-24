package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StudyXDatabase
import com.example.data.StudyXRepository
import com.example.data.UserPreferencesRepository
import com.example.ui.StudyXApp
import com.example.ui.StudyXViewModel
import com.example.ui.theme.StudyXTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = StudyXDatabase.getDatabase(applicationContext)
        val prefs = UserPreferencesRepository(applicationContext)
        val repository = StudyXRepository(database.studyXDao(), prefs)

        setContent {
            val viewModel: StudyXViewModel = viewModel(
                factory = StudyXViewModel.Factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            StudyXTheme(
                themeMode = uiState.settings.themeMode,
                accent = uiState.settings.accent
            ) {
                StudyXApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}
