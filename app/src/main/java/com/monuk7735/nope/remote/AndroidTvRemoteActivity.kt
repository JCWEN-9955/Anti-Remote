package com.monuk7735.nope.remote

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.monuk7735.nope.remote.ui.library.AndroidTvScreen
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.AndroidTvViewModel

/** A Wi-Fi TV from the library. Expects [AndroidTvViewModel.EXTRA_HOST]. */
class AndroidTvRemoteActivity : ComponentActivity() {
    private val viewModel: AndroidTvViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (viewModel.host.isEmpty()) {
            finish()
            return
        }
        setContent { AntiRemoteTheme { AndroidTvScreen(viewModel, onClose = ::finish) } }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onStart()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean =
        (event.isVolumeKey && viewModel.onVolumeKey(event)) || super.onKeyDown(keyCode, event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        (event.isVolumeKey && viewModel.onVolumeKey(event)) || super.onKeyUp(keyCode, event)
}
