package com.monuk7735.nope.remote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.monuk7735.nope.remote.ui.library.IrRemoteScreen
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.IrRemoteViewModel

/** One infrared remote. Expects [IrRemoteViewModel.EXTRA_REMOTE_ID]. */
class RemoteControlActivity : ComponentActivity() {
    private val viewModel: IrRemoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { AntiRemoteTheme { IrRemoteScreen(viewModel, onClose = ::finish) } }
    }
}
