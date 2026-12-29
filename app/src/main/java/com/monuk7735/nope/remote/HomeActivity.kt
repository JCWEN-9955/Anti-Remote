package com.monuk7735.nope.remote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.monuk7735.nope.remote.ui.library.LibraryScreen
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.LibraryViewModel

/** The library with infrared remotes, Wi-Fi TVs and macros. */
class HomeActivity : ComponentActivity() {
    private val viewModel: LibraryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AntiRemoteTheme { LibraryScreen(viewModel, onBack = ::finish) } }
    }
}
