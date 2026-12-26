package fr.annuairebatiment.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.data.displayRgeSpecialty
import fr.annuairebatiment.util.expiryStatus
import fr.annuairebatiment.util.formatEpochDay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyDetailScreen(companyId: Long, viewModel: AnnuaireViewModel) {
    val details by remember(companyId) {
        viewModel.observeCompany(companyId)
    }.collectAsState(initial = null)
    var qualificationDialogVisible by remember { mutableStateOf(false) }
    var editedQualification by remember { mutableStateOf<QualificationEntity?>(null) }
    var qualificationToDelete by remember { mutableStateOf<QualificationEntity?>(null) }
    var insuranceDialogVisible by remember { mutableStateOf(false) }
    var editedInsurance by remember { mutableStateOf<InsuranceEntity?>(null) }
    var insuranceToDelete by remember { mutableStateOf<InsuranceEntity?>(null) }

    BackHandler(onBack = viewModel::showList)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(details?.company?.name ?: "Entreprise") },
                navigationIcon = {
                    TextButton(onClick = viewModel::showList) { Text("Retour") }
                },
                actions = {
                    if (details != null) {
                        TextButton(onClick = { viewModel.openEdit(companyId) }) {
                            Text("Modifier")
                        }
                    }
                }
            )
        }
    ) { padding ->
        val currentDetails = details
        if (currentDetails == null) {
            Text(
                text = "Chargement…",
                modifier = Modifier.padding(padding).padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = currentDetails.company.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            InfoRow("SIREN", currentDetails.company.siren)
                            InfoRow("SIRET", currentDetails.company.siret)
                            InfoRow("Contact", currentDetails.company.contactName)
                            InfoRow("E-mail", currentDetails.company.email)
                            InfoRow("Téléphone", currentDetails.company.phone)
                            InfoRow(
                                "Adresse",
                                listOf(
                                    currentDetails.company.address,
                                    currentDetails.company.postalCode,
                                    currentDetails.company.city
                                ).filter { it.isNotBlank() }.joinToString(", ")
                            )
                            InfoRow("Département", currentDetails.company.department)
                            InfoRow("Activités", currentDetails.company.activities)
                            InfoRow("Source", currentDetails.company.source)
                            InfoRow(
                                "Dernière vérification",
                                formatEpochDay(currentDetails.company.lastVerifiedEpochDay)
                            )
                        }
                    }
                }
                item {
                    SectionTitle(
                        title = "Qualifications",
                        actionLabel = "Ajouter",
                        onAction = {
                            editedQualification = null
                            qualificationDialogVisible = true
                        }
                    )
                }
                if (currentDetails.qualifications.isEmpty()) {
                    item { Text("Aucune qualification renseignée.") }
                }
                items(currentDetails.qualifications, key = { it.id }) { qualification ->
                    QualificationCard(
                        qualification = qualification,
                        onEdit = {
                            editedQualification = qualification
                            qualificationDialogVisible = true
                        },
                        onDelete = { qualificationToDelete = qualification }
                    )
                }
                item {
                    SectionTitle(
                        title = "Assurances",
                        actionLabel = "Ajouter",
                        onAction = {
                            editedInsurance = null
                            insuranceDialogVisible = true
                        }
                    )
                }
                if (currentDetails.insurances.isEmpty()) {
                    item { Text("Aucune assurance renseignée.") }
                }
                items(currentDetails.insurances, key = { it.id }) { insurance ->
                    InsuranceCard(
                        insurance = insurance,
                        onEdit = {
                            editedInsurance = insurance
                            insuranceDialogVisible = true
                        },
                        onDelete = { insuranceToDelete = insurance }
                    )
                }
            }
        }
    }

    if (qualificationDialogVisible) {
        QualificationEditorDialog(
            existing = editedQualification,
            onDismiss = { qualificationDialogVisible = false },
            onSave = { form ->
                viewModel.saveQualification(companyId, form, editedQualification?.id)
                qualificationDialogVisible = false
            }
        )
    }
    qualificationToDelete?.let { qualification ->
        ConfirmDialog(
            title = "Supprimer la qualification",
            text = "Supprimer la qualification ${qualification.organism} ?",
            onConfirm = {
                viewModel.deleteQualification(qualification)
                qualificationToDelete = null
            },
            onDismiss = { qualificationToDelete = null }
        )
    }
    if (insuranceDialogVisible) {
        InsuranceEditorDialog(
            existing = editedInsurance,
            onDismiss = { insuranceDialogVisible = false },
            onSave = { form ->
                viewModel.saveInsurance(companyId, form, editedInsurance?.id)
                insuranceDialogVisible = false
            }
        )
    }
    insuranceToDelete?.let { insurance ->
        ConfirmDialog(
            title = "Supprimer l'assurance",
            text = "Supprimer l'assurance ${insurance.insurer} ?",
            onConfirm = {
                viewModel.deleteInsurance(insurance)
                insuranceToDelete = null
            },
            onDismiss = { insuranceToDelete = null }
        )
    }
}

@Composable
private fun QualificationCard(
    qualification: QualificationEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = qualification.organism,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(status = expiryStatus(qualification.expiryEpochDay))
            }
            InfoRow("Spécialité", qualification.displayRgeSpecialty())
            InfoRow("Référence", qualification.reference)
            InfoRow("Expiration", formatEpochDay(qualification.expiryEpochDay))
            InfoRow("Source", qualification.source)
            InfoRow(
                "Dernière vérification",
                formatEpochDay(qualification.lastVerifiedEpochDay)
            )
            Row {
                TextButton(onClick = onEdit) { Text("Modifier") }
                TextButton(onClick = onDelete) { Text("Supprimer") }
            }
        }
    }
}

@Composable
private fun InsuranceCard(
    insurance: InsuranceEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = insurance.insurer,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(status = expiryStatus(insurance.expiryEpochDay))
            }
            InfoRow("Contrat", insurance.contractReference)
            InfoRow("Garanties", insurance.guarantees)
            InfoRow("Expiration", formatEpochDay(insurance.expiryEpochDay))
            InfoRow("Source", insurance.source)
            InfoRow(
                "Dernière vérification",
                formatEpochDay(insurance.lastVerifiedEpochDay)
            )
            InfoRow(
                "Justificatif",
                if (insurance.documentAvailable) "Disponible" else "Non indiqué"
            )
            Row {
                TextButton(onClick = onEdit) { Text("Modifier") }
                TextButton(onClick = onDelete) { Text("Supprimer") }
            }
        }
    }
}
