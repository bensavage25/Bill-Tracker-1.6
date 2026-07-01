package dev.ben.billtracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.ben.billtracker.data.Bill
import dev.ben.billtracker.ui.BillViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBillScreen(vm: BillViewModel, nav: NavController, billId: Long) {
    val isEditing = billId != 0L

    var existing by remember { mutableStateOf<Bill?>(null) }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDay by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    // For a new bill there's nothing to load, so the form is ready immediately.
    // For an edit, the form isn't ready until the existing bill has loaded — this
    // gates the Save button below so a fast tap can never race the load and
    // accidentally insert a duplicate instead of updating (see the button's
    // enabled condition).
    var isReady by remember { mutableStateOf(!isEditing) }

    // Load the existing bill once when editing.
    androidx.compose.runtime.LaunchedEffect(billId) {
        if (isEditing) {
            vm.loadBill(billId)?.let { b ->
                existing = b
                name = b.name
                amount = String.format(Locale.UK, "%.2f", b.amount)
                dueDay = b.dueDay.toString()
                notes = b.notes
                isActive = b.isActive
            }
            isReady = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit bill" else "Add bill") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bill name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (£)") },
                prefix = { Text("£") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = dueDay,
                onValueChange = { input -> dueDay = input.filter { it.isDigit() }.take(2) },
                label = { Text("Due day of month (1–31)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Active", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Inactive bills are hidden and excluded from totals",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val amt = amount.replace(",", "").trim().toDoubleOrNull()
                    val day = dueDay.toIntOrNull()
                    error = when {
                        name.isBlank() -> "Please enter a bill name"
                        amt == null || amt < 0 -> "Please enter a valid amount"
                        day == null || day !in 1..31 -> "Due day must be between 1 and 31"
                        else -> null
                    }
                    if (error == null && amt != null && day != null) {
                        // Preserve id/createdDate/paid/lastReset when editing; new otherwise.
                        val bill = (existing ?: Bill(name = "", amount = 0.0, dueDay = 1)).copy(
                            name = name.trim(),
                            amount = amt,
                            dueDay = day,
                            notes = notes.trim(),
                            isActive = isActive
                        )
                        vm.saveBill(bill)
                        nav.popBackStack()
                    }
                },
                enabled = isReady,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        !isReady -> "Loading…"
                        isEditing -> "Save changes"
                        else -> "Add bill"
                    }
                )
            }
        }
    }
}
