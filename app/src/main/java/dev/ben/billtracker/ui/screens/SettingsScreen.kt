package dev.ben.billtracker.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.ben.billtracker.domain.BillingCycle
import dev.ben.billtracker.ui.BillViewModel
import dev.ben.billtracker.ui.UiFormat
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: BillViewModel, nav: NavController) {
    val (cycleStart, cycleEnd) = vm.currentCycle()
    var showResetConfirm by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // --- Current cycle ---
            SectionCard(title = "Current billing cycle") {
                InfoLine("Starts", UiFormat.date(cycleStart))
                InfoLine("Ends", UiFormat.date(cycleEnd))
                InfoLine("Resets on", "${UiFormat.ordinal(BillingCycle.RESET_DAY)} of each month")
            }

            Spacer(Modifier.height(16.dp))

            // --- Testing ---
            SectionCard(title = "Testing") {
                Text(
                    "Manually start a new cycle now: this marks every bill as unpaid. " +
                        "Useful for checking the reset behaviour without waiting for the 25th.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Reset all bills to unpaid") }
            }

            Spacer(Modifier.height(16.dp))

            // --- About ---
            SectionCard(title = "About") {
                InfoLine("App", "Bill Tracker")
                InfoLine("Version", "1.0")
                InfoLine("Storage", "On this device only (offline)")
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset all bills?") },
            text = { Text("Every bill will be marked unpaid for the current cycle.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.manualReset()
                    showResetConfirm = false
                    scope.launch { snackbar.showMessage("All bills reset to unpaid") }
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

// Small helper so the confirm handler reads cleanly.
private suspend fun SnackbarHostState.showMessage(msg: String) {
    showSnackbar(msg)
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
