package fr.annuairebatiment.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.util.ExpiryStatus
import fr.annuairebatiment.util.expiryStatus
import fr.annuairebatiment.util.formatEpochDay
import fr.annuairebatiment.util.overallExpiryStatus

@Composable
fun CompanyDetailScreen(companyId: Long, viewModel: AnnuaireViewModel) {
    WarmHomeTheme {
        CompanyDetailContent(companyId, viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CompanyDetailContent(companyId: Long, viewModel: AnnuaireViewModel) {
    val details by remember(companyId) {
        viewModel.observeCompany(companyId)
    }.collectAsState(initial = null)
    val context = LocalContext.current
    var qualificationDialogVisible by remember { mutableStateOf(false) }
    var editedQualification by remember { mutableStateOf<QualificationEntity?>(null) }
    var qualificationToDelete by remember { mutableStateOf<QualificationEntity?>(null) }
    var insuranceDialogVisible by remember { mutableStateOf(false) }
    var editedInsurance by remember { mutableStateOf<InsuranceEntity?>(null) }
    var insuranceToDelete by remember { mutableStateOf<InsuranceEntity?>(null) }
    var qualificationsExpanded by rememberSaveable { mutableStateOf(false) }
    var officialExpanded by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = viewModel::showList)

    Scaffold(
        containerColor = WarmColors.Background,
        contentColor = WarmColors.Ink,
        topBar = {
            TopAppBar(
                title = { Text("Fiche entreprise") },
                navigationIcon = {
                    TextButton(onClick = viewModel::showList) { Text("← Retour") }
                },
                actions = {
                    if (details != null) {
                        TextButton(onClick = { viewModel.openEdit(companyId) }) {
                            Text("Modifier")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmColors.Background,
                    titleContentColor = WarmColors.Ink
                )
            )
        }
    ) { padding ->
        val currentDetails = details
        if (currentDetails == null) {
            Text(
                text = "Chargement…",
                modifier = Modifier.padding(padding).padding(16.dp),
                color = WarmColors.Muted
            )
        } else {
            DetailContent(
                details = currentDetails,
                modifier = Modifier.padding(padding),
                qualificationsExpanded = qualificationsExpanded,
                onQualificationsExpandedChange = { qualificationsExpanded = it },
                officialExpanded = officialExpanded,
                onOfficialExpandedChange = { officialExpanded = it },
                onAddQualification = {
                    editedQualification = null
                    qualificationDialogVisible = true
                },
                onEditQualification = {
                    editedQualification = it
                    qualificationDialogVisible = true
                },
                onDeleteQualification = { qualificationToDelete = it },
                onAddInsurance = {
                    editedInsurance = null
                    insuranceDialogVisible = true
                },
                onEditInsurance = {
                    editedInsurance = it
                    insuranceDialogVisible = true
                },
                onDeleteInsurance = { insuranceToDelete = it },
                onCall = {
                    try {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_DIAL,
                                Uri.fromParts("tel", currentDetails.company.phone, null)
                            )
                        )
                    } catch (error: ActivityNotFoundException) {
                        viewModel.showMessage("Aucune application de téléphonie n’est disponible.")
                    }
                },
                onEmail = {
                    try {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_SENDTO,
                                Uri.fromParts("mailto", currentDetails.company.email, null)
                            )
                        )
                    } catch (error: ActivityNotFoundException) {
                        viewModel.showMessage("Aucune application e-mail n’est disponible.")
                    }
                },
                onCopySiret = {
                    val siret = currentDetails.company.siret
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    if (siret.isNotBlank() && clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("SIRET", siret))
                        viewModel.showMessage("SIRET copié. Collez-le dans l’annuaire Qualibat.")
                    } else {
                        viewModel.showMessage("Le SIRET ne peut pas être copié.")
                    }
                },
                onOpenQualibat = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(QUALIBAT_DIRECTORY_URL))
                        )
                    } catch (error: ActivityNotFoundException) {
                        viewModel.showMessage("Aucun navigateur n’est disponible pour ouvrir Qualibat.")
                    }
                }
            )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    details: CompanyWithDetails,
    modifier: Modifier = Modifier,
    qualificationsExpanded: Boolean,
    onQualificationsExpandedChange: (Boolean) -> Unit,
    officialExpanded: Boolean,
    onOfficialExpandedChange: (Boolean) -> Unit,
    onAddQualification: () -> Unit,
    onEditQualification: (QualificationEntity) -> Unit,
    onDeleteQualification: (QualificationEntity) -> Unit,
    onAddInsurance: () -> Unit,
    onEditInsurance: (InsuranceEntity) -> Unit,
    onDeleteInsurance: (InsuranceEntity) -> Unit,
    onCall: () -> Unit,
    onEmail: () -> Unit,
    onCopySiret: () -> Unit,
    onOpenQualibat: () -> Unit
) {
    val company = details.company
    val qualificationStatus = overallExpiryStatus(details.qualifications.map { it.expiryEpochDay })
    val insuranceStatus = overallExpiryStatus(details.insurances.map { it.expiryEpochDay })
    val rgeOnly = details.qualifications.isNotEmpty() && details.qualifications.all {
        it.organism.contains("RGE", ignoreCase = true)
    }
    val location = listOf(company.postalCode, company.city, company.department)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    val address = listOf(company.address, company.postalCode, company.city)
        .filter { it.isNotBlank() }
        .joinToString(", ")
    val visibleQualifications = if (qualificationsExpanded) {
        details.qualifications
    } else {
        details.qualifications.take(3)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            WarmCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CompanyAvatar(name = company.name, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = company.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = WarmColors.Ink
                        )
                        if (location.isNotBlank()) {
                            Text(
                                text = location,
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmColors.Muted
                            )
                        }
                    }
                }
                if (company.activities.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = company.activities,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmColors.Ink
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (details.qualifications.isNotEmpty()) {
                        HomeStatusChip(
                            status = qualificationStatus,
                            label = homeQualificationLabel(qualificationStatus, rgeOnly)
                        )
                    }
                    HomeStatusChip(
                        status = insuranceStatus,
                        label = homeInsuranceLabel(insuranceStatus)
                    )
                }
                if (company.phone.isNotBlank() || company.email.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (company.phone.isNotBlank()) {
                            Button(
                                onClick = onCall,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmColors.Terracotta,
                                    contentColor = WarmColors.White
                                )
                            ) {
                                Text("Appeler")
                            }
                        }
                        if (company.email.isNotBlank()) {
                            OutlinedButton(
                                onClick = onEmail,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, WarmColors.Terracotta),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = WarmColors.Terracotta
                                )
                            ) {
                                Text("E-mail")
                            }
                        }
                    }
                }
            }
        }
        item {
            WarmCard {
                Text(
                    text = "Coordonnées",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmColors.Ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                DetailInfoRow("Contact", company.contactName)
                DetailInfoRow("Téléphone", company.phone)
                DetailInfoRow("E-mail", company.email)
                DetailInfoRow("Adresse", address)
                DetailInfoRow("Département", company.department)
            }
        }
        item {
            SectionTitle(
                title = "Compétences et labels",
                actionLabel = "Ajouter",
                onAction = onAddQualification
            )
        }
        if (details.qualifications.isEmpty()) {
            item {
                WarmCard {
                    Text(
                        text = "Aucune qualification renseignée.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmColors.Muted
                    )
                }
            }
        }
        items(visibleQualifications, key = { it.id }) { qualification ->
            QualificationCard(
                qualification = qualification,
                onEdit = { onEditQualification(qualification) },
                onDelete = { onDeleteQualification(qualification) }
            )
        }
        if (details.qualifications.size > 3) {
            item {
                TextButton(
                    onClick = { onQualificationsExpandedChange(!qualificationsExpanded) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (qualificationsExpanded) {
                            "Réduire la liste"
                        } else {
                            "Voir les ${details.qualifications.size} qualifications"
                        }
                    )
                }
            }
        }
        item {
            WarmCard {
                Text(
                    text = "Qualibat — vérification externe",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmColors.Ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = qualibatVerificationInstructions(company.siret.isNotBlank()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmColors.Muted
                )
                if (company.siret.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailInfoRow("SIRET à rechercher", company.siret)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onCopySiret,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, WarmColors.Terracotta),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = WarmColors.Terracotta
                        )
                    ) {
                        Text("Copier le SIRET")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenQualibat,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmColors.Terracotta,
                        contentColor = WarmColors.White
                    )
                ) {
                    Text(
                        text = QUALIBAT_VERIFY_LABEL,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Une qualification Qualibat ne garantit ni l’assurance ni la qualité de chaque chantier.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmColors.Muted
                )
            }
        }
        item {
            Column {
                SectionTitle(
                    title = "Assurances",
                    actionLabel = "Ajouter",
                    onAction = onAddInsurance
                )
                Text(
                    text = "Vérifie les garanties et la date auprès de l’assureur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmColors.Muted
                )
            }
        }
        if (details.insurances.isEmpty()) {
            item {
                WarmCard {
                    Text(
                        text = "Aucune assurance renseignée.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmColors.Muted
                    )
                }
            }
        }
        items(details.insurances, key = { it.id }) { insurance ->
            InsuranceCard(
                insurance = insurance,
                onEdit = { onEditInsurance(insurance) },
                onDelete = { onDeleteInsurance(insurance) }
            )
        }
        item {
            WarmCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOfficialExpandedChange(!officialExpanded) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Informations officielles",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmColors.Ink,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (officialExpanded) "▴" else "▾",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmColors.Terracotta
                    )
                }
                if (officialExpanded) {
                    Spacer(modifier = Modifier.height(12.dp))
                    DetailInfoRow("SIREN", company.siren)
                    DetailInfoRow("SIRET", company.siret)
                    DetailInfoRow("Source", company.source)
                    DetailInfoRow(
                        "Dernière vérification",
                        formatEpochDay(company.lastVerifiedEpochDay)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Les sources publiques ne remplacent pas la vérification des justificatifs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmColors.Muted
                    )
                }
            }
        }
    }
}

@Composable
private fun QualificationCard(
    qualification: QualificationEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by rememberSaveable(qualification.id) { mutableStateOf(false) }
    val status = expiryStatus(qualification.expiryEpochDay)
    WarmCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = qualification.organism,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmColors.Ink
                )
                if (qualification.reference.isNotBlank()) {
                    Text(
                        text = qualification.reference,
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmColors.Muted
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            HomeStatusChip(status = status, label = detailExpiryLabel(status))
        }
        if (qualification.specialty.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = qualification.specialty,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmColors.Ink
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Date limite : ${formatEpochDay(qualification.expiryEpochDay)}",
            style = MaterialTheme.typography.labelLarge,
            color = detailStatusColor(status)
        )
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Masquer la source" else "Détails et source")
        }
        if (expanded) {
            DetailInfoRow("Source", qualification.source)
            DetailInfoRow(
                "Dernière vérification",
                formatEpochDay(qualification.lastVerifiedEpochDay)
            )
            Row {
                TextButton(onClick = onEdit) { Text("Modifier") }
                TextButton(onClick = onDelete) {
                    Text("Supprimer", color = WarmColors.Red)
                }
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
    var expanded by rememberSaveable(insurance.id) { mutableStateOf(false) }
    val status = expiryStatus(insurance.expiryEpochDay)
    WarmCard {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = insurance.insurer,
                style = MaterialTheme.typography.titleMedium,
                color = WarmColors.Ink,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            HomeStatusChip(status = status, label = detailExpiryLabel(status))
        }
        if (insurance.contractReference.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            DetailInfoRow("Contrat", insurance.contractReference)
        }
        if (insurance.guarantees.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = insurance.guarantees,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmColors.Ink
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Date limite : ${formatEpochDay(insurance.expiryEpochDay)}",
            style = MaterialTheme.typography.labelLarge,
            color = detailStatusColor(status)
        )
        DetailInfoRow(
            "Justificatif",
            if (insurance.documentAvailable) "Déclaré disponible" else "Non indiqué"
        )
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Masquer la source" else "Source et vérification")
        }
        if (expanded) {
            DetailInfoRow("Source", insurance.source)
            DetailInfoRow(
                "Dernière vérification",
                formatEpochDay(insurance.lastVerifiedEpochDay)
            )
        }
        Row {
            TextButton(onClick = onEdit) { Text("Modifier") }
            TextButton(onClick = onDelete) {
                Text("Supprimer", color = WarmColors.Red)
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = WarmColors.Muted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = WarmColors.Ink
        )
    }
}

private fun detailExpiryLabel(status: ExpiryStatus): String = when (status) {
    ExpiryStatus.VALID -> "À jour"
    ExpiryStatus.EXPIRING_SOON -> "Bientôt"
    ExpiryStatus.EXPIRED -> "Expiré"
    ExpiryStatus.UNKNOWN -> "À vérifier"
}

private fun detailStatusColor(status: ExpiryStatus) = when (status) {
    ExpiryStatus.VALID -> WarmColors.Sage
    ExpiryStatus.EXPIRING_SOON -> WarmColors.Amber
    ExpiryStatus.EXPIRED -> WarmColors.Red
    ExpiryStatus.UNKNOWN -> WarmColors.Muted
}
