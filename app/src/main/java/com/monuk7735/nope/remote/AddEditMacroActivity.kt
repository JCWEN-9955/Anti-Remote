package com.monuk7735.nope.remote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.monuk7735.nope.remote.ui.library.MacroScreen
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.MacroViewModel

/** Creates a macro, or edits the one given by [MacroViewModel.EXTRA_MACRO_ID]. */
class AddEditMacroActivity : ComponentActivity() {
    private val viewModel: MacroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AntiRemoteTheme { MacroScreen(viewModel, onClose = ::finish) } }
    }
}
