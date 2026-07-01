package dev.ben.billtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.ben.billtracker.ui.BillViewModel
import dev.ben.billtracker.ui.navigation.AppNavigation
import dev.ben.billtracker.ui.theme.BillTrackerTheme

/**
 * Single-activity app. Compose + Navigation handle every screen; the ViewModel
 * is scoped to this activity and shared across all destinations so state (and
 * the on-launch cycle-reset check) survives navigation between screens.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BillTrackerApp()
        }
    }
}

@Composable
private fun BillTrackerApp() {
    BillTrackerTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val vm: BillViewModel = viewModel()
            AppNavigation(vm)
        }
    }
}
