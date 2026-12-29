package com.monuk7735.nope.remote

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.integrated.RefreshRateOption
import com.monuk7735.nope.remote.ui.remote.RemoteScreen
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.RemoteViewModel
import kotlin.math.abs

/** The main remote for a TV box and a TV. */
class IntegratedRemoteActivity : ComponentActivity() {

    private val viewModel: RemoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) openRequestedDevice(intent)
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            LaunchedEffect(settings.refreshRate) { applyRefreshRate(settings.refreshRate) }
            AntiRemoteTheme(settings) { RemoteScreen(viewModel) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openRequestedDevice(intent)
    }

    private fun openRequestedDevice(intent: Intent) {
        val name = intent.getStringExtra(EXTRA_DEVICE) ?: return
        viewModel.requestDevice(DeviceRole.entries.find { it.name == name })
    }

    override fun onStart() {
        super.onStart()
        viewModel.onStart()
    }

    override fun onStop() {
        super.onStop()
        viewModel.onStop()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean =
        (event.isVolumeKey && viewModel.onVolumeKey(event)) || super.onKeyDown(keyCode, event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        (event.isVolumeKey && viewModel.onVolumeKey(event)) || super.onKeyUp(keyCode, event)

    private fun applyRefreshRate(option: RefreshRateOption) {
        val modeId = if (option == RefreshRateOption.DEFAULT) 0 else findDisplayMode(option)
        val attributes = window.attributes
        if (attributes.preferredDisplayModeId != modeId) {
            attributes.preferredDisplayModeId = modeId
            window.attributes = attributes
        }
    }

    /** Returns 0, which lets the system decide, when the display does not offer the rate. */
    private fun findDisplayMode(option: RefreshRateOption): Int {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        } ?: return 0
        val current = display.mode
        return display.supportedModes
            .filter {
                it.physicalWidth == current.physicalWidth &&
                    it.physicalHeight == current.physicalHeight
            }
            .minByOrNull { abs(it.refreshRate - option.targetHz) }
            ?.takeIf { abs(it.refreshRate - option.targetHz) <= 3f }
            ?.modeId ?: 0
    }

    companion object {
        private const val EXTRA_DEVICE = "device"

        /** Returns to the remote and opens the setup of a device. */
        fun deviceIntent(context: Context, device: DeviceRole): Intent =
            Intent(context, IntegratedRemoteActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(EXTRA_DEVICE, device.name)
    }
}

internal val KeyEvent.isVolumeKey: Boolean
    get() = keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
