package fr.annuairebatiment.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.util.isValidIsoDate

@Composable
fun QualificationEditorDialog(
    existing: QualificationEntity?,
    onDismiss: () -> Unit,
    onSave: (QualificationForm) -> Unit
) {
    var form by remember(existing?.id) {
        mutableStateOf(QualificationForm.from(existing))
    }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Ajouter une qualification" else "Modifier la qualification")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormField(
                    value = form.organism,
                    onValueChange = { form = form.copy(organism = it) },
                    label = "Organisme *"
                )
                FormField(
                    value = form.reference,
                    onValueChange = { form = form.copy(reference = it) },
                    label = "Référence"
                )
                FormField(
                    value = form.specialty,
                    onValueChange = { form = form.copy(specialty = it) },
                    label = "Spécialité"
                )
                FormField(
                    value = form.expiry,
                    onValueChange = { form = form.copy(expiry = it) },
                    label = "Date d'expiration",
                    placeholder = "AAAA-MM-JJ"
                )
                FormField(
                    value = form.source,
                    onValueChange = { form = form.copy(source = it) },
                    label = "Source"
                )
                FormField(
                    value = form.lastVerified,
                    onValueChange = { form = form.copy(lastVerified = it) },
                    label = "Dernière vérification",
                    placeholder = "AAAA-MM-JJ"
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    error = when {
                        form.organism.isBlank() -> "L'organisme est obligatoire."
                        !isValidIsoDate(form.expiry) -> "Date d'expiration invalide."
                        !isValidIsoDate(form.lastVerified) -> "Date de vérification invalide."
                        else -> null
                    }
                    if (error == null) onSave(form)
                }
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun InsuranceEditorDialog(
    existing: InsuranceEntity?,
    onDismiss: () -> Unit,
    onSave: (InsuranceForm) -> Unit
) {
    var form by remember(existing?.id) {
        mutableStateOf(InsuranceForm.from(existing))
    }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "Ajouter une assurance" else "Modifier l'assurance")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormField(
                    value = form.insurer,
                    onValueChange = { form = form.copy(insurer = it) },
                    label = "Assureur *"
                )
                FormField(
                    value = form.contractReference,
                    onValueChange = { form = form.copy(contractReference = it) },
                    label = "Référence du contrat"
                )
                FormField(
                    value = form.guarantees,
                    onValueChange = { form = form.copy(guarantees = it) },
                    label = "Garanties",
                    singleLine = false,
                    minLines = 3
                )
                FormField(
                    value = form.expiry,
                    onValueChange = { form = form.copy(expiry = it) },
                    label = "Date d'expiration",
                    placeholder = "AAAA-MM-JJ"
                )
                FormField(
                    value = form.source,
                    onValueChange = { form = form.copy(source = it) },
                    label = "Source"
                )
                FormField(
                    value = form.lastVerified,
                    onValueChange = { form = form.copy(lastVerified = it) },
                    label = "Dernière vérification",
                    placeholder = "AAAA-MM-JJ"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = form.documentAvailable,
                        onCheckedChange = { form = form.copy(documentAvailable = it) }
                    )
                    Text(
                        text = "Justificatif disponible",
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    error = when {
                        form.insurer.isBlank() -> "L'assureur est obligatoire."
                        !isValidIsoDate(form.expiry) -> "Date d'expiration invalide."
                        !isValidIsoDate(form.lastVerified) -> "Date de vérification invalide."
                        else -> null
                    }
                    if (error == null) onSave(form)
                }
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
