package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.VoxPrefs
import com.example.data.database.TtsDatabase
import com.example.data.repository.TtsRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VoxViewModel
import com.example.ui.viewmodel.VoxViewModelFactory

class MainActivity : ComponentActivity() {
    
    private val database by lazy { TtsDatabase.getDatabase(applicationContext) }
    private val prefs by lazy { VoxPrefs(applicationContext) }
    private val repository by lazy { TtsRepository(database.ttsHistoryDao(), prefs) }
    
    private val viewModel by lazy {
        ViewModelProvider(
            this,
            VoxViewModelFactory(application, repository)
        )[VoxViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(
                    viewModel = viewModel,
                    onExitApp = { finish() }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop audio when activity finishes
        viewModel.stopAudio()
    }
}
