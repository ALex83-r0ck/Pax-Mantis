package com.alexander.paxmentis.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.alexander.paxmentis.data.CrisisPlanItem
import com.alexander.paxmentis.domain.PanicPlanSection
import com.alexander.paxmentis.ui.viewmodels.PanicPlanViewModel

/**
 * Panik-Plan ausfüllen – am besten in einer ruhigen Minute. Angezeigt wird er im Panik-Screen.
 * Bewusst NICHT hinter der Sperre: Er muss in der Attacke ohne Fingerabdruck erreichbar sein,
 * und die Vertrauensperson soll ihn auf dem Handy lesen können.
 */
@Composable
fun PanicPlanScreen(
    viewModel: PanicPlanViewModel = hiltViewModel()
) {
    val plan by viewModel.plan.collectAsState()
    val unavailable by viewModel.unavailable.collectAsState()
    val context = LocalContext.current

    // Abschnitt, zu dem gerade ein Eintrag hinzugefügt wird, bzw. Eintrag, der bearbeitet wird.
    var addingTo by remember { mutableStateOf<PanicPlanSection?>(null) }
    var editing by remember { mutableStateOf<CrisisPlanItem?>(null) }
    var deleteCandidate by remember { mutableStateOf<CrisisPlanItem?>(null) }

    val notSaved = { saved: Boolean ->
        if (!saved) Toast.makeText(context, "Konnte gerade nicht gespeichert werden.", Toast.LENGTH_LONG).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                    )
                )
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mein Panik-Plan",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Füll ihn in einer ruhigen Minute aus. In einer Attacke zeigt dir die App genau das an – " +
                "in deinen eigenen Worten. Und der Mensch neben dir weiß, was er tun kann.",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (unavailable) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    "Dein Plan kann gerade nicht geladen werden. Er ist nicht verloren.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        val current = plan
        if (current != null) {
            PanicPlanSection.entries.forEach { section ->
                PanicPlanSectionCard(
                    section = section,
                    items = current[section].orEmpty(),
                    onAdd = { addingTo = section },
                    onEdit = { editing = it },
                    onDelete = { deleteCandidate = it }
                )
            }

            val hasEntries = current.values.any { it.isNotEmpty() }
            Button(
                onClick = {
                    viewModel.shareText()?.let { text ->
                        val send = Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_SUBJECT, "Mein Panik-Plan")
                            .putExtra(Intent.EXTRA_TEXT, text)
                        context.startActivity(Intent.createChooser(send, "Panik-Plan teilen"))
                    }
                },
                enabled = hasEntries,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Mit meiner Vertrauensperson teilen")
            }
            Text(
                "Tipp: Schickt euch eure Pläne gegenseitig. Dann weiß jeder von euch, was der andere braucht – " +
                    "auch wenn er selbst gerade nicht sprechen kann.",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (!unavailable) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    addingTo?.let { section ->
        PanicPlanItemDialog(
            section = section,
            initialText = "",
            onSave = { text ->
                viewModel.addItem(section, text, notSaved)
                addingTo = null
            },
            onDismiss = { addingTo = null }
        )
    }

    editing?.let { item ->
        val section = PanicPlanSection.fromStored(item.section)
        if (section != null) {
            PanicPlanItemDialog(
                section = section,
                initialText = item.text,
                onSave = { text ->
                    viewModel.updateItem(item, text, notSaved)
                    editing = null
                },
                onDismiss = { editing = null }
            )
        }
    }

    deleteCandidate?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Eintrag löschen?") },
            text = { Text("„${item.text}“ wird aus deinem Panik-Plan entfernt.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteItem(item)
                    deleteCandidate = null
                }) { Text("Löschen", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Behalten") }
            }
        )
    }
}

@Composable
private fun PanicPlanSectionCard(
    section: PanicPlanSection,
    items: List<CrisisPlanItem>,
    onAdd: () -> Unit,
    onEdit: (CrisisPlanItem) -> Unit,
    onDelete: (CrisisPlanItem) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(section.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(section.question, fontSize = 14.sp)

            if (items.isEmpty()) {
                Text(
                    section.example,
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("• ${item.text}", fontSize = 16.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onEdit(item) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Bearbeiten", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Löschen", modifier = Modifier.size(18.dp))
                    }
                }
            }

            TextButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Eintrag hinzufügen")
            }
        }
    }
}

@Composable
private fun PanicPlanItemDialog(
    section: PanicPlanSection,
    initialText: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(section.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(section.question, fontSize = 14.sp)
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(section.example, fontSize = 13.sp) },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }, enabled = text.isNotBlank()) { Text("Speichern") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        }
    )
}
