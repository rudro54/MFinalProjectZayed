package com.example.finalprojectzayed

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finalprojectzayed.ui.theme.FinalProjectZayedTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.compose.rememberNavController
import com.example.finalprojectzayed.presentation.navigation.AppNavHost
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.example.finalprojectzayed.presentation.DebugWorkManagerPanel

// WorkManager imports
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.finalprojectzayed.work.ReminderWorker
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request runtime notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                val launcher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (granted) {
                        Log.i("MainActivity", "POST_NOTIFICATIONS granted")
                    } else {
                        Log.i("MainActivity", "POST_NOTIFICATIONS denied")
                    }
                }
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Schedule a daily reminder WorkManager job. Use KEEP so we don't enqueue duplicates across restarts.
        try {
            val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .build()
            WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
                "tm_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        } catch (t: Throwable) {
            // Don't crash the app if WorkManager scheduling fails; log instead.
            t.printStackTrace()
        }

        setContent {
            FinalProjectZayedTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    // Debug panel toggle
                    val showDebug = remember { mutableStateOf(false) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavHost(navController = navController)

                        if (showDebug.value) {
                            DebugWorkManagerPanel(onClose = { showDebug.value = false })
                        }

                        FloatingActionButton(
                            onClick = { showDebug.value = !showDebug.value },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = "Debug WorkManager")
                        }
                    }
                }
            }
        }
    }
}
