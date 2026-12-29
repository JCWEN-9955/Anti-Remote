package com.monuk7735.nope.remote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.monuk7735.nope.remote.ui.library.AddRemoteScreen
import com.monuk7735.nope.remote.ui.library.openIrRemote
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.AddRemoteViewModel

class AddRemoteActivity : ComponentActivity() {
    private val viewModel: AddRemoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AntiRemoteTheme {
                AddRemoteScreen(
                    viewModel,
                    onSaved = { id ->
                        openIrRemote(id)
                        finish()
                    },
                    onClose = ::finish,
                )
            }
        }
    }
}
