package fr.annuairebatiment.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.annuairebatiment.data.RgeQualification
import fr.annuairebatiment.data.parseRgeDate
import fr.annuairebatiment.util.expiryStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RgeSearchScreen(viewModel: AnnuaireViewModel) {
    val state by viewModel.rgeSearch.collectAsState()
    val department by viewModel.rgeDepartment.collectAsState()
    val departmentPending = department.pendingTotal != null && department.result == null
    val busy = state.loading || state.importing || department.loading || department.importing || departmentPending
    val pendingTotal = department.pendingTotal
    val importResult = department.result

    BackHandler(onBack = viewModel::closeRgeSearch)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import RGE ADEME") },
                navigationIcon = {
                    TextButton(onClick = viewModel::closeRgeSearch) { Text("Retour") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionTitle(title = "Import RGE en volume")
            }
            item {
                Text(
                    text = "Importe les qualifications RGE publiées pour un département ou un code postal. Le volume est affiché avant ta confirmation.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            item {
                FormField(
                    value = department.location,
                    onValueChange = viewModel::updateRgeDepartmentLocation,
                    label = "Département (ex. 73) ou code postal (ex. 73000)",
                    enabled = !busy
                )
            }
            item {
                Button(
                    onClick = viewModel::prepareRgeDepartmentImport,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy
                ) {
                    Text(if (department.loading) "Comptage…" else "Vérifier le volume")
                }
            }
            item {
                OutlinedButton(
                    onClick = viewModel::prepareRgeNationalImport,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy
                ) {
                    Text("Préparer l’import France entière")
                }
            }
            item {
                Text(
                    text = "Le volume national sera affiché avant confirmation. Prévois du stockage, du réseau et du temps.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (department.loading) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            if (pendingTotal != null && importResult == null && !department.importing) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "$pendingTotal qualifications publiques trouvées",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Les entreprises existantes ne seront pas écrasées. Les qualifications déjà présentes seront ignorées. Les échéances dépassées conserveront leur statut.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            if (department.location == "France entière") {
                                Text(
                                    text = "Import long et volumineux : plusieurs dizaines de Mo. Les pages déjà traitées sont conservées si tu annules.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            Text(
                                text = "Source : ADEME · Licence Ouverte 2.0. Import local uniquement ; aucune fiche locale n’est envoyée.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Button(
                                onClick = viewModel::confirmRgeDepartmentImport,
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                            ) {
                                Text("Confirmer l’import")
                            }
                            TextButton(onClick = viewModel::cancelRgeDepartmentImport) {
                                Text("Annuler")
                            }
                        }
                    }
                }
            }
            if (department.importing) {
                item {
                    Column {
                        LinearProgressIndicator(
                            progress = {
                                if (department.total > 0) {
                                    department.processed.toFloat() / department.total.toFloat()
                                } else {
                                    0f
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "${department.processed}/${department.total} qualifications traitées",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        OutlinedButton(
                            onClick = viewModel::cancelRgeDepartmentImport,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Annuler l’import")
                        }
                    }
                }
            }
            if (importResult != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Import départemental terminé",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${importResult.companiesAdded} entreprise(s) créée(s) · " +
                                    "${importResult.qualificationsAdded} qualification(s) ajoutée(s) · " +
                                    "${importResult.duplicates} doublon(s) ignoré(s)",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Button(
                                onClick = viewModel::showList,
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                            ) {
                                Text("Voir les entreprises")
                            }
                        }
                    }
                }
            }
            item {
                SectionTitle(title = "Recherche unitaire")
            }
            item {
                Text(
                    text = "Recherchez des qualifications RGE dans la base ouverte ADEME, puis cochez uniquement celles à importer. Les entreprises absentes seront créées et les doublons ignorés.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            item {
                Text(
                    text = "Les critères saisis sont transmis à l'API ADEME. Aucune fiche locale n'est envoyée. Un RGE ne prouve pas la validité de l'assurance décennale.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                FormField(
                    value = state.text,
                    onValueChange = viewModel::updateRgeText,
                    label = "Nom de l'entreprise ou domaine",
                    enabled = !busy
                )
            }
            item {
                FormField(
                    value = state.siret,
                    onValueChange = viewModel::updateRgeSiret,
                    label = "SIREN (9 chiffres) ou SIRET (14 chiffres)",
                    enabled = !busy
                )
            }
            item {
                FormField(
                    value = state.location,
                    onValueChange = viewModel::updateRgeLocation,
                    label = "Code postal ou département numérique (ex. 73000, 75, 973)",
                    enabled = !busy
                )
            }
            item {
                Button(
                    onClick = viewModel::searchRge,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy
                ) {
                    Text(if (state.loading) "Recherche…" else "Rechercher des RGE")
                }
            }
            if (busy) {
                item {
                    Column {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = if (state.importing) "Import en cours…" else "Recherche en cours…",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            if (state.searched && !state.loading) {
                item {
                    Text(
                        text = "${state.total} qualification(s) · page ${state.page}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            if (state.searched && !state.loading && state.results.isEmpty()) {
                item { Text("Aucun résultat ne correspond à ces critères.") }
            }
            items(state.results, key = { it.id }) { qualification ->
                RgeQualificationCard(
                    qualification = qualification,
                    selected = qualification.id in state.selectedIds,
                    enabled = !busy,
                    onToggle = { viewModel.toggleRgeQualification(qualification.id) }
                )
            }
            if (state.results.isNotEmpty()) {
                item {
                    Button(
                        onClick = viewModel::importSelectedRge,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy && state.selectedIds.isNotEmpty()
                    ) {
                        Text(
                            if (state.importing) {
                                "Import…"
                            } else {
                                "Importer la sélection (${state.selectedIds.size})"
                            }
                        )
                    }
                }
            }
            if (state.nextUrl != null) {
                item {
                    OutlinedButton(
                        onClick = viewModel::loadNextRgePage,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy
                    ) {
                        Text("Charger la page suivante")
                    }
                }
            }
        }
    }
}

@Composable
private fun RgeQualificationCard(
    qualification: RgeQualification,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                enabled = enabled
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = qualification.companyName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(
                        status = expiryStatus(parseRgeDate(qualification.endDate)),
                        unknownLabel = "Échéance inconnue",
                        validLabel = "RGE valide selon la source",
                        expiringLabel = "RGE : échéance proche",
                        expiredLabel = "RGE expiré selon la source"
                    )
                }
                InfoRow("SIRET", qualification.siret)
                InfoRow(
                    "Localisation",
                    listOf(qualification.postalCode, qualification.city, qualification.department)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                )
                InfoRow("Qualification", qualification.qualificationName)
                InfoRow(
                    "Organisme et certificat",
                    listOf(qualification.organism, qualification.certificateName, qualification.qualificationCode)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                )
                InfoRow(
                    "Domaine",
                    listOf(qualification.activity, qualification.domain)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString(" · ")
                )
                val startDate = qualification.startDate.ifBlank { "Début non renseigné" }
                val endDate = qualification.endDate.ifBlank { "Fin non renseignée" }
                InfoRow("Validité", "$startDate → $endDate")
                InfoRow("Lien de vérification", qualification.qualificationUrl)
            }
        }
    }
}
