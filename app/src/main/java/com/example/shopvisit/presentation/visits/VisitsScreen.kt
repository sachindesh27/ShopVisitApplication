package com.example.shopvisit.presentation.visits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shopvisit.domain.model.ShopVisit
import java.text.DateFormat
import java.util.Date

private val visitOutcomes = listOf("Successful", "Shop closed", "Unavailable", "Follow-up", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitsScreen(viewModel: VisitsViewModel) {
    val visits by viewModel.visits.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (showForm) "New visit" else "Today's visits") },
                navigationIcon = {
                    if (showForm) {
                        IconButton(onClick = { showForm = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to visits")
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (!showForm) {
                FloatingActionButton(onClick = { showForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add a shop visit")
                }
            }
        },
    ) { padding ->
        if (showForm) {
            VisitForm(
                modifier = Modifier.padding(padding),
                onSave = { shopName, outcome, notes ->
                    viewModel.addVisit(shopName, outcome, notes)
                    showForm = false
                },
            )
        } else if (visits.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No visits yet. Tap + to add one.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visits, key = ShopVisit::id) { visit -> VisitCard(visit) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VisitForm(
    modifier: Modifier = Modifier,
    onSave: (shopName: String, outcome: String, notes: String?) -> Unit,
) {
    var shopName by rememberSaveable { mutableStateOf("") }
    var outcome by rememberSaveable { mutableStateOf<String?>(null) }
    var notes by rememberSaveable { mutableStateOf("") }
    var outcomeMenuExpanded by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    val shopNameMissing = submitted && shopName.isBlank()
    val outcomeMissing = submitted && outcome == null

    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        OutlinedTextField(
            value = shopName,
            onValueChange = { shopName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Shop name *") },
            singleLine = true,
            isError = shopNameMissing,
            supportingText = if (shopNameMissing) ({ Text("Shop name is required") }) else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            )
        )

        ExposedDropdownMenuBox(
            expanded = outcomeMenuExpanded,
            onExpandedChange = { outcomeMenuExpanded = !outcomeMenuExpanded },
        ) {
            OutlinedTextField(
                value = outcome.orEmpty(),
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                readOnly = true,
                label = { Text("Outcome *") },
                placeholder = { Text("Select an outcome") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = outcomeMenuExpanded) },
                isError = outcomeMissing,
                supportingText = if (outcomeMissing) ({ Text("Choose an outcome") }) else null,
            )
            ExposedDropdownMenu(
                expanded = outcomeMenuExpanded,
                onDismissRequest = { outcomeMenuExpanded = false },
            ) {
                visitOutcomes.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            outcome = option
                            outcomeMenuExpanded = false
                        },
                    )
                }
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Notes (optional)") },
            minLines = 3,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            )
        )

        Spacer(Modifier.height(2.dp))
        Button(
            onClick = {
                submitted = true
                if (shopName.isNotBlank() && outcome != null) {
                    onSave(shopName.trim(), outcome!!, notes.trim().takeIf(String::isNotEmpty))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Save visit")
        }
    }
}

@Composable
private fun VisitCard(visit: ShopVisit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(visit.shopName, style = MaterialTheme.typography.titleMedium)
            Text("Outcome: ${visit.outcome}", style = MaterialTheme.typography.bodyMedium)
            visit.notes?.let { Text("Notes: $it", style = MaterialTheme.typography.bodyMedium) }
            Text(
                "Visited: ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(visit.visitTimeStamp))}",
                style = MaterialTheme.typography.bodySmall,
            )
            Text("Sync: ${visit.syncStatus} · Retries: ${visit.retryCount}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
