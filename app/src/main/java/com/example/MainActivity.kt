package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.ArrowMindApp
import com.example.ui.viewmodel.ArrowMindViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ArrowMindViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Non-blocking UMP consent + Google Mobile Ads initialization (offline safe)
        viewModel.adManager.gatherConsentAndInitialize(this)

        setContent {
            ArrowMindApp(viewModel = viewModel)
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onForegroundChanged(true)
    }

    override fun onStop() {
        viewModel.onForegroundChanged(false)
        super.onStop()
    }
}
