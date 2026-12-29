package com.monuk7735.nope.remote

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.monuk7735.nope.remote.ui.settings.SettingsScreen
import com.monuk7735.nope.remote.ui.theme.AntiRemoteTheme
import com.monuk7735.nope.remote.viewmodels.LinkMonitor

class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val showsDatabases = intent.getBooleanExtra(EXTRA_DATABASES, false)
        setContent { AntiRemoteTheme { SettingsScreen(showsDatabases, onBack = ::finish) } }
    }

    override fun onStart() {
        super.onStart()
        LinkMonitor.setWatched(true)
    }

    override fun onStop() {
        super.onStop()
        LinkMonitor.setWatched(false)
    }

    companion object {
        private const val EXTRA_DATABASES = "databases"

        /** Opens the settings at the list of infrared databases. */
        fun databasesIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java).putExtra(EXTRA_DATABASES, true)
    }
}
