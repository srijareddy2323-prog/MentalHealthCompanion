package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import srijareddy.s3612607.mentalhealthcompanion.appdata.JournalEntity
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(repository: WellnessRepository) {
    val entries by repository.journalEntries.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var entryBeingEdited by rememberSaveable { mutableStateOf<JournalEntity?>(null) }
    var showEditor by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFF6F7F3),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    entryBeingEdited = null
                    showEditor = true
                },
                containerColor = Color(0xFF789786),
                contentColor = Color.White
            ) {
                Text("+")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Your journal",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "A private space for your thoughts and feelings.",
                color = Color(0xFF78827C)
            )
            Spacer(Modifier.height(18.dp))

            if (entries.isEmpty()) {
                Text(
                    text = "No entries yet. Tap + to write your first journal entry.",
                    color = Color(0xFF78827C)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            onEdit = {
                                entryBeingEdited = entry
                                showEditor = true
                            },
                            onDelete = {
                                scope.launch {
                                    repository.deleteJournalEntry(entry)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        JournalEditorDialog(
            entry = entryBeingEdited,
            onDismiss = {
                showEditor = false
                entryBeingEdited = null
            },
            onSave = { title, body ->
                val existingEntry = entryBeingEdited

                scope.launch {
                    repository.saveJournalEntry(
                        JournalEntity(
                            id = existingEntry?.id ?: 0L,
                            title = title,
                            body = body,
                            timestampMillis = System.currentTimeMillis()
                        )
                    )
                }

                showEditor = false
                entryBeingEdited = null
            }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF25332D)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatJournalDate(entry.timestampMillis),
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF789786)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = entry.body,
                color = Color(0xFF606B64),
                maxLines = 3
            )
            Row {
                TextButton(onClick = onEdit) {
                    Text("Edit", color = Color(0xFF567562))
                }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun JournalEditorDialog(
    entry: JournalEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String) -> Unit
) {
    var title by rememberSaveable(entry?.id) {
        mutableStateOf(entry?.title.orEmpty())
    }
    var body by rememberSaveable(entry?.id) {
        mutableStateOf(entry?.body.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (entry == null) "New journal entry" else "Edit journal entry")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Your thoughts") },
                    minLines = 5,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && body.isNotBlank(),
                onClick = {
                    onSave(title.trim(), body.trim())
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun formatJournalDate(timestampMillis: Long): String {
    return SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
        .format(Date(timestampMillis))
}